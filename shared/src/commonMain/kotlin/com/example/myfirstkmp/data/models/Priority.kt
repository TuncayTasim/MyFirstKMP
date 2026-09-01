package com.example.myfirstkmp.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("priorities")
data class Priority(
    @PrimaryKey
    val id: Long = 0,
    val name: String
)