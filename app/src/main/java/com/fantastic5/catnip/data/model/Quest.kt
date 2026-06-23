package com.fantastic5.catnip.data.model

enum class QuestEventType {
    ADD_EXPENSE,
    ADD_CATEGORY,
    STAY_UNDER_BUDGET,
    SET_BUDGET
}

enum class QuestPeriod {
    DAILY,
    WEEKLY,
    PERMANENT
}

data class Quest(
    val questId: String = "",
    val title: String = "",
    val description: String = "",
    val target: Int = 0,
    val rewardCatnip: Int = 0,
    val eventType: String = "",
    val period: String = ""
)