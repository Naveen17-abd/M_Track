package com.example.emped.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.emped.data.Employee
import com.example.emped.data.EmployeeDatabase
import com.example.emped.data.EmployeeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EmployeeProfileViewModel(private val repository: EmployeeRepository) : ViewModel() {

    private val _employee = MutableStateFlow<Employee?>(null)
    val employee: StateFlow<Employee?> = _employee.asStateFlow()

    fun loadEmployee(employeeId: String) {
        viewModelScope.launch {
            repository.getEmployeeById(employeeId).collect {
                _employee.value = it
            }
        }
    }

    fun updateEmployee(
        name: String,
        email: String,
        phone: String,
        position: String,
        department: String
    ) {
        val currentEmployee = _employee.value
        if (currentEmployee != null) {
            val updatedEmployee = currentEmployee.copy(
                name = name,
                email = email,
                phone = phone,
                position = position,
                department = department
            )
            viewModelScope.launch {
                repository.updateEmployee(updatedEmployee)
            }
        }
    }
}

class EmployeeProfileViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EmployeeProfileViewModel::class.java)) {
            val database = EmployeeDatabase.getDatabase(application)
            val repository = EmployeeRepository(database.employeeDao())
            @Suppress("UNCHECKED_CAST")
            return EmployeeProfileViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}