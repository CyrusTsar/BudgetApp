package com.fantastic5.catnip.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fantastic5.catnip.R
import com.fantastic5.catnip.ui.viewModel.OwnedOutfitViewModel
import com.fantastic5.catnip.ui.viewModel.WalletViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@Composable
fun DressUpScreen(
    userId: String?,
    walletViewModel: WalletViewModel,
    ownedOutfitViewModel: OwnedOutfitViewModel,
    onContinue: () -> Unit
) {
    //Trigger setUserId whenever the passed userId changes or initializes
    LaunchedEffect(userId) {
        if (!userId.isNullOrBlank()) {
            ownedOutfitViewModel.setUserId(userId)
            ownedOutfitViewModel.loadSavedOutfit(userId)
        }
    }

    val balance by walletViewModel.catnipBalance.collectAsState()
    val savedOutfitState by ownedOutfitViewModel.savedOutfit.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize(),

        ) {
        Text(
            text = "Cat Dressup",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 16.dp)
        )
        ImageChangeButton(
            userId = userId,
            balance = balance,
            savedOutfitState = savedOutfitState,
            walletViewModel = walletViewModel,
            ownedOutfitViewModel = ownedOutfitViewModel
        )
    }
}


@Composable
fun ImageChangeButton(
    userId: String?,
    balance: Int,
    savedOutfitState: Map<String, Any>,
    walletViewModel: WalletViewModel,
    ownedOutfitViewModel: OwnedOutfitViewModel
) {
    var isPurchasing by remember { mutableStateOf(false) }

    val glassesCost = 5
    val incognitoCost = 10

    //Track which item is being purchased (null means dialog is closed)
    var activePurchaseItem by remember { mutableStateOf<String?>(null) }

    val ownedOutfits by ownedOutfitViewModel.ownedOutfits.collectAsState()
    val ownedGlasses = ownedOutfits.any { it.outfitId == "glasses" }
    val ownedIncognito = ownedOutfits.any { it.outfitId == "incognito" }

    //Outfit Equipment State
    var hasGlitterShirt by remember { mutableStateOf(false) }
    var hasGreenShirt by remember { mutableStateOf(false) }
    var equippedGlasses by remember { mutableStateOf(false) }
    var hasBow by remember { mutableStateOf(false) }
    var hasHat by remember { mutableStateOf(false) }
    var equippedIncognito by remember { mutableStateOf(false) }

    //Sync UI state whenever savedOutfitState updates from database
    LaunchedEffect(savedOutfitState) {
        if (savedOutfitState.isNotEmpty()) {
            hasGlitterShirt = savedOutfitState["hasGlitterShirt"] as? Boolean ?: false
            hasGreenShirt = savedOutfitState["hasGreenShirt"] as? Boolean ?: false
            equippedGlasses = savedOutfitState["equippedGlasses"] as? Boolean ?: false
            hasBow = savedOutfitState["hasBow"] as? Boolean ?: false
            hasHat = savedOutfitState["hasHat"] as? Boolean ?: false
            equippedIncognito = savedOutfitState["equippedIncognito"] as? Boolean ?: false
        }
    }
    val selectedOutfit = when {
        //Combos
        //Green
        hasGreenShirt && equippedGlasses && hasHat -> R.drawable.cat_green_glasses_hat
        hasGreenShirt && equippedGlasses && hasBow -> R.drawable.cat_green_glasses_bow
        equippedGlasses && hasGreenShirt -> R.drawable.cat_green_glasses
        hasGreenShirt && hasBow -> R.drawable.cat_green_bow
        hasGreenShirt && hasHat -> R.drawable.cat_green_hat

        //Glitter
        hasGlitterShirt && equippedGlasses && hasHat -> R.drawable.cat_glitter_glasses_hat
        hasGlitterShirt && equippedGlasses && hasBow -> R.drawable.cat_glitter_glasses_bow
        equippedGlasses && hasGlitterShirt -> R.drawable.cat_glitter_glasses
        hasGlitterShirt && hasBow -> R.drawable.cat_glitter_bow
        hasGlitterShirt && hasHat -> R.drawable.cat_glitter_hat

        //Hat, Glasses, bow
        hasBow && equippedGlasses -> R.drawable.cat_glasses_bow
        equippedGlasses && hasHat -> R.drawable.cat_glasses_hat

        //Single
        hasGlitterShirt -> R.drawable.catglitter
        hasGreenShirt -> R.drawable.catgreen
        equippedGlasses -> R.drawable.catglasses
        hasBow -> R.drawable.catbow
        hasHat -> R.drawable.cathat
        equippedIncognito -> R.drawable.catincognito
        else -> R.drawable.catdressup
    }

    //Purchase confirmation popup
    activePurchaseItem?.let { itemId ->
        //This determines the cost and display name based on what was clicked
        val itemCost = if (itemId == "glasses") glassesCost else incognitoCost
        val displayName = if (itemId == "glasses") "Glasses" else "Incognito Outfit"
        val hasEnoughFunds = balance >= itemCost

        AlertDialog(
            onDismissRequest = { activePurchaseItem = null },
            title = {
                Text(if (hasEnoughFunds) "Unlock Clothes" else "Insufficient Funds")
            },
            text = {
                if (hasEnoughFunds) {
                    Text("Buy $displayName for $itemCost CatNip?")
                } else {
                    Text("You don't have enough CatNip to buy this item!\nCost: $itemCost 🐾\nYour Balance: $balance 🐾")
                }
            },
            confirmButton = {
                if (hasEnoughFunds) {
                    TextButton(onClick = {
                        activePurchaseItem = null
                        if (balance >= itemCost) {
                            isPurchasing = true
                            ownedOutfitViewModel.unlock(itemId)
                            walletViewModel.spendCatnip(itemCost)

                            // Equip the item immediately after buying
                            if (itemId == "glasses") equippedGlasses = true
                            if (itemId == "incognito") equippedIncognito = true

                            isPurchasing = false
                        }
                    }) {
                        Text("Buy")
                    }
                } else {
                    TextButton(onClick = { activePurchaseItem = null }) {
                        Text("Understood!")
                    }
                }
            },
            dismissButton = {
                if (hasEnoughFunds) {
                    TextButton(onClick = { activePurchaseItem = null }) {
                        Text("Cancel")
                    }
                }
            }
        )
    }

    var isSaved by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var showBackground by remember { mutableStateOf(true) }



    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        //Main Display Area
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(400.dp)
                .padding(top = 40.dp)
        ) {
            if (showBackground) {
                Image(
                    painter = painterResource(id = R.drawable.bg_dressup),
                    contentDescription = "Background",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Image(
                painter = painterResource(id = selectedOutfit),
                contentDescription = "Selected Cat",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }


        Spacer(modifier = Modifier.height(49.dp))

        //Horizontal Scroll Selection Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            //Reset Button
            Image(
                painter = painterResource(id = R.drawable.none),
                contentDescription = null,
                modifier = Modifier
                    .size(150.dp)
                    .clickable {
                        equippedGlasses = false
                        hasGlitterShirt = false
                        hasGreenShirt = false
                        hasBow = false
                        hasHat = false
                        equippedIncognito = false
                    }
            )

            //Glasses
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(150.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.glasses),
                    contentDescription = null,
                    modifier = Modifier
                        .size(150.dp)
                        .clickable(enabled = !isPurchasing) {
                            if (ownedGlasses) {
                                equippedGlasses = !equippedGlasses
                            } else {
                                activePurchaseItem = "glasses"
                            }
                        }
                )

                if (!ownedGlasses) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$glassesCost \uD83D\uDC3E",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Owned",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            //Pink shirt button
            Image(
                painter = painterResource(id = R.drawable.pinkshirt),
                contentDescription = null,
                modifier = Modifier
                    .size(150.dp)
                    .clickable { hasGlitterShirt = !hasGlitterShirt }
            )

            //Bow button
            Image(
                painter = painterResource(id = R.drawable.bow),
                contentDescription = null,
                modifier = Modifier
                    .size(150.dp)
                    .clickable { hasBow = !hasBow }
            )

            //Hat button
            Image(
                painter = painterResource(id = R.drawable.hat),
                contentDescription = null,
                modifier = Modifier
                    .size(150.dp)
                    .clickable { hasHat = !hasHat }
            )

            //Green shirt button
            Image(
                painter = painterResource(id = R.drawable.greenshirt),
                contentDescription = null,
                modifier = Modifier
                    .size(150.dp)
                    .clickable { hasGreenShirt = !hasGreenShirt }
            )

            //Incognito button
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(150.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.incognito),
                    contentDescription = null,
                    modifier = Modifier
                        .size(150.dp)
                        .clickable(enabled = !isPurchasing) {
                            if (ownedIncognito) {
                                equippedIncognito = !equippedIncognito
                            } else {
                                activePurchaseItem = "incognito"
                            }
                        }
                )

                if (!ownedIncognito) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$incognitoCost \uD83D\uDC3E",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Owned",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }


        Spacer(modifier = Modifier.height(100.dp))


        Button(
            onClick = {
                if (!userId.isNullOrBlank()) {
                    val currentOutfitMap = mapOf(
                        "hasGlitterShirt" to hasGlitterShirt,
                        "hasGreenShirt" to hasGreenShirt,
                        "equippedGlasses" to equippedGlasses,
                        "hasBow" to hasBow,
                        "hasHat" to hasHat,
                        "equippedIncognito" to equippedIncognito
                    )

                    ownedOutfitViewModel.saveOutfit(userId, currentOutfitMap)
                    isSaved = true

                    scope.launch {
                        delay(2000)
                        isSaved = false
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isSaved) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                if (isSaved) Icons.Default.CheckCircle else Icons.Default.Check,
                contentDescription = null
            )

            Text(
                if (isSaved) "Saved!" else "Save Current Outfit",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }
        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = {
                showBackground = !showBackground
            },
            modifier = Modifier
                .width(180.dp)
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xfffff4ea),
                contentColor = Color.Black
            )
        ) {
            Text(
                if (showBackground)
                    "Hide Background"
                else
                    "Show Background"
            )
        }


    }
}



// Source - https://stackoverflow.com/a/69532371
// Posted by Francesc, modified by community. See post 'Timeline' for change history
// Retrieved 2026-04-23, License - CC BY-SA 4.0

//OpenAI, 2026. ChatGPT [online] Available at:<chatgpt.com> [Accessed 23 April 2026]