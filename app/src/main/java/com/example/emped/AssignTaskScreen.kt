package com.example.emped

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emped.ui.theme.EmpEdTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignTaskScreen(
    onBackClick: () -> Unit = {},
    onAssignTaskClick: (String, String, String, String, String) -> Unit = { _, _, _, _, _ -> }
) {
    var selectedEmployee by remember { mutableStateOf("John Doe (Engineering)") }
    var taskTitle by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf("dd-mm-yyyy") }
    var priority by remember { mutableStateOf("Medium") }

    // Dropdown states
    var employeeExpanded by remember { mutableStateOf(false) }
    var priorityExpanded by remember { mutableStateOf(false) }

    val employees = listOf("John Doe (Engineering)", "Alice Johnson (Marketing)", "Emily Davis (Design)")
    val priorities = listOf("High", "Medium", "Low")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FE))
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Dashboard",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Exit",
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(24.dp)
            )
        }

        HorizontalDivider(color = Color(0xFFE2E8F0))

        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxSize() 
        ) {
             // Header with Icon
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Assignment,
                    contentDescription = null,
                    tint = Color(0xFF4F46E5),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Assign New Task",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Spacer(modifier = Modifier.weight(1f))
                
                // Close Button Circle
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.size(32.dp),
                    onClick = onBackClick
                ) {
                    Box(contentAlignment = Alignment.Center) {
                         Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // SELECT EMPLOYEE
            LabelText("SELECT EMPLOYEE")
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedEmployee,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        Icon(Icons.Default.KeyboardArrowDown, "Dropdown", Modifier.clickable { employeeExpanded = true })
                    },
                    colors = inputColors()
                )
                DropdownMenu(
                    expanded = employeeExpanded,
                    onDismissRequest = { employeeExpanded = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    employees.forEach { employee ->
                        DropdownMenuItem(
                            text = { Text(employee) },
                            onClick = {
                                selectedEmployee = employee
                                employeeExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // TASK TITLE
            LabelText("TASK TITLE")
            OutlinedTextField(
                value = taskTitle,
                onValueChange = { taskTitle = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = inputColors(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            // DESCRIPTION
            LabelText("DESCRIPTION")
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                shape = RoundedCornerShape(12.dp),
                colors = inputColors(),
                maxLines = 5
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ROW: DEADLINE AND PRIORITY
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Deadline
                Column(modifier = Modifier.weight(1f)) {
                    LabelText("DEADLINE")
                    OutlinedTextField(
                        value = deadline,
                        onValueChange = { deadline = it }, 
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = {
                            Icon(Icons.Default.CalendarToday, null, tint = Color(0xFF64748B), modifier = Modifier.size(16.dp))
                        },
                        colors = inputColors(),
                        singleLine = true
                    )
                }

                // Priority
                Column(modifier = Modifier.weight(1f)) {
                    LabelText("PRIORITY")
                    Box {
                         OutlinedTextField(
                            value = priority,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = {
                                Icon(Icons.Default.KeyboardArrowDown, "Dropdown", Modifier.clickable { priorityExpanded = true })
                            },
                            colors = inputColors()
                        )
                        DropdownMenu(
                            expanded = priorityExpanded,
                            onDismissRequest = { priorityExpanded = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            priorities.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text(p) },
                                    onClick = {
                                        priority = p
                                        priorityExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { onAssignTaskClick(selectedEmployee, taskTitle, description, deadline, priority) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5))
            ) {
                Text("Assign Task", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun LabelText(text: String) {
    Text(
        text = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF94A3B8),
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun inputColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedBorderColor = Color(0xFFE2E8F0),
    unfocusedBorderColor = Color(0xFFE2E8F0)
)

@Preview(showBackground = true)
@Composable
fun AssignTaskScreenPreview() {
    EmpEdTheme {
        AssignTaskScreen()
    }
}