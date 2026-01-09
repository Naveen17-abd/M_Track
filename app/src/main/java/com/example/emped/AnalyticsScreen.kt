package com.example.emped

import androidx.compose.runtime.Composable

@Composable
fun AnalyticsScreen(
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onTeamsClick: () -> Unit = {}
) {
    AdminChartsScreen()
}