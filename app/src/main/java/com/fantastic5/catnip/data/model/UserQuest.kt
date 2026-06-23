package com.fantastic5.catnip.data.model


data class UserQuest(
    val userId: String = "",
    val questId: String = "",
    val progress: Int = 0,
    val completed: Boolean = false,
    val rewardClaimed: Boolean = false
)