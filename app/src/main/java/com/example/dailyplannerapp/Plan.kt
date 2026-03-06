package com.example.dailyplannerapp

import java.io.Serializable

data class Plan(
    val title: String,
    val description: String,
    val executionTime: String,
    val creationTime: String
) : Serializable
