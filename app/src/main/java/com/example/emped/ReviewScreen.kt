package com.example.emped

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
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
fun ReviewScreen(
    onBackClick: () -> Unit = {},
    onSubmitReviewClick: (String, Map<String, Int>, String) -> Unit = { _, _, _ -> }
) {
    var selectedEmployee by remember { mutableStateOf("John Doe (Engineering)") }
    var employeeExpanded by remember { mutableStateOf(false) }
    
    // Ratings
    var quality by remember { mutableIntStateOf(3) }
    var timeliness by remember { mutableIntStateOf(3) }
    var attendance by remember { mutableIntStateOf(3) }
    var communication by remember { mutableIntStateOf(5) }
    var innovation by remember { mutableIntStateOf(3) }
    
    var feedback by remember { mutableStateOf("") }

    val employees = listOf("John Doe (Engineering)", "Alice Johnson (Marketing)", "Emily Davis (Design)")

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                contentColor = Color(0xFF64748B)
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Outlined.Home, contentDescription = "Home") },
                    label = { Text("HOME") },
                    selected = true,
                    onClick = { },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF4F46E5),
                        selectedTextColor = Color(0xFF4F46E5),
                        indicatorColor = Color.Transparent
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Outlined.Groups, contentDescription = "Teams") },
                    label = { Text("TEAMS") },
                    selected = false,
                    onClick = { },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF4F46E5),
                        selectedTextColor = Color(0xFF4F46E5),
                        indicatorColor = Color.Transparent
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Outlined.BarChart, contentDescription = "Charts") },
                    label = { Text("CHARTS") },
                    selected = false,
                    onClick = { },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF4F46E5),
                        selectedTextColor = Color(0xFF4F46E5),
                        indicatorColor = Color.Transparent
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Outlined.Person, contentDescription = "Me") },
                    label = { Text("ME") },
                    selected = false,
                    onClick = { },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF4F46E5),
                        selectedTextColor = Color(0xFF4F46E5),
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F9FE))
                .padding(innerPadding)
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
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onBackClick() }
                )
            }

            HorizontalDivider(color = Color(0xFFE2E8F0))

            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                 // Header with Icon
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = Color(0xFF4F46E5),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "New Performance Review",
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
                ReviewLabelText("SELECT EMPLOYEE")
                
                ExposedDropdownMenuBox(
                    expanded = employeeExpanded,
                    onExpandedChange = { employeeExpanded = !employeeExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedEmployee,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = employeeExpanded)
                        },
                        colors = reviewInputColors()
                    )
                    ExposedDropdownMenu(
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
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Ratings
                RatingSlider("QUALITY OF WORK", quality) { quality = it }
                RatingSlider("TIMELINESS", timeliness) { timeliness = it }
                RatingSlider("ATTENDANCE", attendance) { attendance = it }
                RatingSlider("COMMUNICATION", communication) { communication = it }
                RatingSlider("INNOVATION", innovation) { innovation = it }

                Spacer(modifier = Modifier.height(24.dp))

                // FEEDBACK COMMENTS
                ReviewLabelText("FEEDBACK COMMENTS")
                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    placeholder = { Text("Describe their performance...", color = Color(0xFF94A3B8)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = reviewInputColors(),
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { 
                        val ratings = mapOf(
                            "Quality" to quality,
                            "Timeliness" to timeliness,
                            "Attendance" to attendance,
                            "Communication" to communication,
                            "Innovation" to innovation
                        )
                        onSubmitReviewClick(selectedEmployee, ratings, feedback) 
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5))
                ) {
                    Text("Submit Review", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                
                // Bottom padding for scroll
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun RatingSlider(label: String, value: Int, onValueChange: (Int) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ReviewLabelText(label)
            Text(
                text = "$value/5",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4F46E5)
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = 1f..5f,
            steps = 3, // 1 to 5 has 3 steps in between (2, 3, 4)
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFF4F46E5),
                activeTrackColor = Color(0xFF4F46E5),
                inactiveTrackColor = Color(0xFFE2E8F0)
            )
        )
    }
}

@Composable
private fun ReviewLabelText(text: String) {
    Text(
        text = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF94A3B8),
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun reviewInputColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedBorderColor = Color(0xFFE2E8F0),
    unfocusedBorderColor = Color(0xFFE2E8F0)
)

@Preview(showBackground = true)
@Composable
fun ReviewScreenPreview() {
    EmpEdTheme {
        ReviewScreen()
    }
}