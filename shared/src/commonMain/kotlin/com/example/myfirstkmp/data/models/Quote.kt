package com.example.myfirstkmp.data.models

import kotlinx.serialization.Serializable

@Serializable
data class Quote(
    val q: String,
    val a: String,
    val h: String? = null
)
