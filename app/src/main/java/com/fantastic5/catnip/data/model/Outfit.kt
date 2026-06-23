package com.fantastic5.catnip.data.model


// TODO: Implement Outfit storage in Firestore.
// Firestore path: outfits/{outfitId}
data class Outfit(
    val outfitId: String = "",
    val userId: String = "",
    val name: String = "",
    val imageUrl: String = "",
    val priceCatnip: Int = 0
)