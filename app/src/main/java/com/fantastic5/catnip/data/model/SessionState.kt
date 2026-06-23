package com.fantastic5.catnip.data.model

data class SessionState(
    val isLoggedIn: Boolean = false,
    val userId: String = "",
    val username: String = "",
    val email: String = "",
    val joinedDate: String = ""
)