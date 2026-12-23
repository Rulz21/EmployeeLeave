package com.example.employeeleave.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.employeeleave.data.DatabaseManager
import com.example.employeeleave.models.LeaveRequest
import com.example.employeeleave.models.User
import com.example.employeeleave.utils.HashUtils
import kotlinx.coroutines.launch

/**
 * Holds the app state that used to live inside LeaveAppNavigation (CR-002).
 * All data access goes through DatabaseManager; the UI never calls a DAO.
 */
class LeaveViewModel(application: Application) : AndroidViewModel(application) {

    private val dbManager = DatabaseManager(application)

    var currentUser by mutableStateOf<User?>(null)
        private set
    var userRequests by mutableStateOf<List<LeaveRequest>>(emptyList())
        private set
    var allRequests by mutableStateOf<List<LeaveRequest>>(emptyList())
        private set
    var allUsers by mutableStateOf<List<User>>(emptyList())
        private set

    /** CR-003: true once any admin account exists; hides the Admin option at sign-up. */
    var adminExists by mutableStateOf(true)
        private set

    fun checkAdminExists() {
        viewModelScope.launch { adminExists = dbManager.adminExists() }
    }

    fun login(
        email: String,
        password: String,
        onSuccess: (User) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val user = dbManager.getUserProfile(email)
            if (user != null && user.password == HashUtils.hashPassword(password)) {
                currentUser = user
                onSuccess(user)
            } else {
                onError("Invalid email or password")
            }
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        role: String,
        onDone: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            if (dbManager.getUserProfile(email) != null) {
                onError("User with this email already exists")
            } else {
                val created = dbManager.createUserProfile(name = name, email = email, password = password, role = role)
                if (created) onDone() else onError("An admin account already exists")
            }
        }
    }

    fun loadEmployee(email: String) {
        viewModelScope.launch {
            currentUser = dbManager.getUserProfile(email)
            userRequests = dbManager.getRequestsByUser(email)
        }
    }

    fun submitLeave(type: String, start: String, end: String, reason: String, onDone: () -> Unit) {
        val user = currentUser ?: return
        viewModelScope.launch {
            dbManager.submitLeaveRequest(
                LeaveRequest(
                    userEmail = user.email,
                    leaveType = type,
                    startDate = start,
                    endDate = end,
                    reason = reason,
                    status = "PENDING"
                )
            )
            userRequests = dbManager.getRequestsByUser(user.email)
            onDone()
        }
    }

    /** CR-001: cancel one of the signed-in employee's PENDING requests. */
    fun cancelRequest(requestId: Int, reason: String?) {
        val user = currentUser ?: return
        viewModelScope.launch {
            dbManager.cancelRequest(requestId, user.email, reason)
            userRequests = dbManager.getRequestsByUser(user.email)
        }
    }

    fun loadAdminData() {
        viewModelScope.launch { refreshAdminData() }
    }

    fun decideRequest(requestId: Int, newStatus: String) {
        viewModelScope.launch {
            dbManager.updateRequestStatus(requestId, newStatus)
            refreshAdminData()
        }
    }

    fun editBalance(email: String, annual: Int, sick: Int, personal: Int) {
        viewModelScope.launch {
            dbManager.updateUserBalances(email, annual, sick, personal)
            allUsers = dbManager.getAllUsers()
        }
    }

    fun signOut() {
        currentUser = null
        userRequests = emptyList()
    }

    private suspend fun refreshAdminData() {
        allRequests = dbManager.getAllRequests()
        allUsers = dbManager.getAllUsers()
    }
}
