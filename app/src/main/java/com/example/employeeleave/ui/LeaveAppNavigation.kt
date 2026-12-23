package com.example.employeeleave.ui

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.employeeleave.ui.screens.*

@Composable
fun LeaveAppNavigation(viewModel: LeaveViewModel = viewModel()) {
    val navController = rememberNavController()

    val signOut: () -> Unit = {
        viewModel.signOut()
        navController.navigate("login") {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(navController = navController, startDestination = "login") {

        composable("login") {
            LoginScreen(
                onLoginClick = { enteredEmail, enteredPassword, onError ->
                    viewModel.login(
                        enteredEmail,
                        enteredPassword,
                        onSuccess = { user ->
                            val destination =
                                if (user.role == "ADMIN") "admin_home" else "employee_home/${user.email}"
                            navController.navigate(destination) {
                                popUpTo("login") { inclusive = true }
                            }
                        },
                        onError = onError
                    )
                },
                onSignUpClick = {
                    navController.navigate("sign_up")
                }
            )
        }

        composable("sign_up") {
            LaunchedEffect(Unit) {
                viewModel.checkAdminExists()
            }

            SignUpScreen(
                allowAdmin = !viewModel.adminExists,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onRegisterSuccess = { enteredName, enteredEmail, enteredPassword, enteredRole, onError ->
                    viewModel.register(
                        enteredName,
                        enteredEmail,
                        enteredPassword,
                        enteredRole,
                        onDone = { navController.popBackStack() },
                        onError = onError
                    )
                }
            )
        }

        composable("employee_home/{email}") { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""

            LaunchedEffect(email) {
                viewModel.loadEmployee(email)
            }

            viewModel.currentUser?.let { user ->
                HomeScreen(
                    userName = user.name,
                    annualBalance = user.annualBalance,
                    sickBalance = user.sickBalance,
                    personalBalance = user.personalBalance,
                    recentRequests = viewModel.userRequests.take(3),
                    onApplyLeaveClick = { navController.navigate("apply_leave") },
                    onMyRequestsClick = { navController.navigate("my_requests") },
                    onCalendarClick = { navController.navigate("calendar") },
                    onProfileClick = { navController.navigate("profile") },
                    onSignOutClick = signOut
                )
            }
        }

        composable("my_requests") {
            MyRequestsScreen(
                requests = viewModel.userRequests,
                onBackClick = { navController.popBackStack() },
                onCancelRequest = { requestId, reason ->
                    viewModel.cancelRequest(requestId, reason)
                }
            )
        }

        composable("calendar") {
            CalendarScreen(
                requests = viewModel.userRequests,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("profile") {
            ProfileScreen(
                user = viewModel.currentUser,
                onSignOutClick = signOut,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("apply_leave") {
            ApplyLeaveScreen(
                user = viewModel.currentUser,
                onSubmit = { type, start, end, reason ->
                    viewModel.submitLeave(type, start, end, reason) {
                        navController.popBackStack()
                    }
                },
                onCalendarClick = { navController.navigate("calendar") },
                onProfileClick = { navController.navigate("profile") },
                onCancel = { navController.popBackStack() }
            )
        }

        composable("admin_home") {
            LaunchedEffect(Unit) {
                viewModel.loadAdminData()
            }

            AdminScreen(
                allRequests = viewModel.allRequests,
                users = viewModel.allUsers,
                onApprove = { requestId -> viewModel.decideRequest(requestId, "APPROVED") },
                onReject = { requestId -> viewModel.decideRequest(requestId, "REJECTED") },
                onEditBalance = { email, annual, sick, personal ->
                    viewModel.editBalance(email, annual, sick, personal)
                },
                onProfileClick = { navController.navigate("profile") },
                onSignOutClick = signOut
            )
        }
    }
}
