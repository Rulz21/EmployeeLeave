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
            } else if (email == "admin@company.com" && password == "admin") {
                // Behaviour kept from v1.0; scheduled for removal by CR-003
                dbManager.createUserProfile("Admin", "admin@company.com", "admin", "ADMIN")
                val admin = dbManager.getUserProfile("admin@company.com")
                currentUser = admin
                if (admin != null) onSuccess(admin)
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
                dbManager.createUserProfile(name = name, email = email, password = password, role = role)
                onDone()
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
