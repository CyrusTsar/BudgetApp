package com.fantastic5.catnip.data.model


// TODO: Implement owned outfits in Firestore.
// Firestore path: users/{userId}/owned_outfits/{outfitId}
// Also update users/{userId}/wallet/main when purchasing.
data class OwnedOutfit(
    val outfitId: String = "",
    val userId: String = "",
    val equipped: Boolean = false
)