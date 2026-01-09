package com.example.emped.data

import kotlinx.coroutines.flow.Flow

class EmployeeRepository(private val employeeDao: EmployeeDao) {

    fun getEmployeeById(employeeId: String): Flow<Employee?> {
        return employeeDao.getEmployeeById(employeeId)
    }

    fun getAllEmployees(): Flow<List<Employee>> {
        return employeeDao.getAllEmployees()
    }

    suspend fun insertOrUpdateEmployee(employee: Employee) {
        employeeDao.insertOrUpdateEmployee(employee)
    }

    suspend fun updateEmployee(employee: Employee) {
        employeeDao.updateEmployee(employee)
    }
}