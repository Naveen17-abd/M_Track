package com.example.emped.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "employees")
data class Employee(
    @PrimaryKey
    val employeeId: String,
    val name: String,
    val email: String,
    val position: String,
    val department: String,
    val phone: String? = null
)