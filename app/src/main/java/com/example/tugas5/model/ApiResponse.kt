package com.example.tugas5.model

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T?
)