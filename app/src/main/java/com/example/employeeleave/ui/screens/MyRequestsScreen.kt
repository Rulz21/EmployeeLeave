package com.example.employeeleave.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.employeeleave.models.LeaveRequest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyRequestsScreen(
    requests: List<LeaveRequest>,
    onBackClick: () -> Unit,
    onCancelRequest: (Int, String?) -> Unit = { _, _ -> }
) {
    // CR-001: the request waiting for the employee to confirm cancellation
    var requestToCancel by remember { mutableStateOf<LeaveRequest?>(null) }
    var cancelReason by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Requests", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (requests.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("No leave requests found", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(requests) { request ->
                    RequestCard(
                        request = request,
                        onCancel = { requestToCancel = request }
                    )
                }
            }
        }
    }

    requestToCancel?.let { request ->
        AlertDialog(
            onDismissRequest = {
                requestToCancel = null
                cancelReason = ""
            },
            title = { Text("Cancel this request?") },
            text = {
                Column {
                    Text("${request.leaveType}: ${request.startDate} - ${request.endDate}")
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = cancelReason,
                        onValueChange = { cancelReason = it },
                        label = { Text("Reason (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onCancelRequest(request.id, cancelReason.ifBlank { null })
                    requestToCancel = null
                    cancelReason = ""
                }) {
                    Text("Cancel request", color = Color(0xFFEF4444))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    requestToCancel = null
                    cancelReason = ""
                }) {
                    Text("Keep")
                }
            }
        )
    }
}
