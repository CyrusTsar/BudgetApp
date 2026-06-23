package com.fantastic5.catnip.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fantastic5.catnip.ui.components.QuestCard
import com.fantastic5.catnip.ui.viewModel.QuestUiState
import com.fantastic5.catnip.ui.viewModel.QuestViewModel

@Composable
fun QuestScreen(
    userId: String?,
    questVm: QuestViewModel,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    val uiState by questVm.uiState.collectAsStateWithLifecycle()
    val message by questVm.message.collectAsStateWithLifecycle()

    LaunchedEffect(userId) {
        questVm.setUserId(userId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Catnip Quests",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Complete quests to earn Catnip and unlock purrfect rewards!",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(20.dp))

        message?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        when (uiState) {
            is QuestUiState.Loading -> CircularProgressIndicator()

            is QuestUiState.Error -> Text(
                text = (uiState as QuestUiState.Error).message,
                color = MaterialTheme.colorScheme.error
            )

            is QuestUiState.Success -> {
                val quests = (uiState as QuestUiState.Success).quests

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(quests) { item ->
                        QuestCard(
                            item = item,
                            onClaimReward = {
                                questVm.claimReward(userId, item.quest)
                            }
                        )
                    }
                }
            }
        }
    }
}

