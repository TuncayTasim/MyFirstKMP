package com.example.myfirstkmp.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("categories")
data class Category(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String
)