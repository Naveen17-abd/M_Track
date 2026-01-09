package com.example.emped

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Star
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

@Composable
fun EmployeePerformanceScreen(
    onBackClick: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(2) } // Performance selected by default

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
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color(0xFF0F172A),
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBackClick() }
            )
            Spacer(modifier = Modifier.width(16.dp))
            // Assuming this is part of an employee profile, title could be the employee name or "Employee Details"
            // For this specific screen build, we can leave it empty or generic as per screenshot clipping
            // The screenshot shows tabs immediately below a header.
        }

        Column(modifier = Modifier.padding(24.dp)) {
            // Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(Color(0xFFE2E8F0), RoundedCornerShape(24.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TabButton("Overview", selected = selectedTab == 0, modifier = Modifier.weight(1f)) { selectedTab = 0 }
                TabButton("Tasks", selected = selectedTab == 1, modifier = Modifier.weight(1f)) { selectedTab = 1 }
                TabButton("Performance", selected = selectedTab == 2, modifier = Modifier.weight(1f)) { selectedTab = 2 }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Performance Card
            if (selectedTab == 2) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = Color(0xFF4F46E5) // Icon color from previous screens
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Performance Evaluation",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Evaluate Priya Sharma's performance across multiple metrics",
                            fontSize = 14.sp,
                            color = Color(0xFF64748B)
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        EvaluationSlider("Quality of Work", 3)
                        EvaluationSlider("Timeliness", 3)
                        EvaluationSlider("Attendance", 3)
                        EvaluationSlider("Communication", 3)
                        EvaluationSlider("Innovation / Initiative", 3)
                    }
                }
            } else {
                // Placeholder for other tabs
                Box(
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Content for ${if (selectedTab == 0) "Overview" else "Tasks"}")
                }
            }
        }
    }
}

@Composable
private fun TabButton(
    text: String, 
    selected: Boolean, 
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Color.White else Color.Transparent,
            contentColor = if (selected) Color(0xFF0F172A) else Color(0xFF64748B)
        ),
        elevation = if (selected) ButtonDefaults.buttonElevation(defaultElevation = 2.dp) else ButtonDefaults.buttonElevation(0.dp),
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier.fillMaxHeight()
    ) {
        Text(text = text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EvaluationSlider(label: String, initialValue: Int) {
    var sliderValue by remember { mutableFloatStateOf(initialValue.toFloat()) }
    
    Column(modifier = Modifier.padding(bottom = 24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = sliderValue.toInt().toString(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        
        Slider(
            value = sliderValue,
            onValueChange = { sliderValue = it },
            valueRange = 1f..5f,
            steps = 3, // 1 to 5: 2, 3, 4 are steps (3 steps)
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color(0xFF0F172A), // Black track as in screenshot
                inactiveTrackColor = Color(0xFFE2E8F0),
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent
            ),
            modifier = Modifier.height(24.dp) // Adjust height if needed
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Poor", fontSize = 12.sp, color = Color(0xFF94A3B8))
            Text("Average", fontSize = 12.sp, color = Color(0xFF94A3B8))
            Text("Excellent", fontSize = 12.sp, color = Color(0xFF94A3B8))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EmployeePerformanceScreenPreview() {
    EmpEdTheme {
        EmployeePerformanceScreen()
    }
}