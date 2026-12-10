package com.arsene.stockcaisse.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entité Article représentant les approvisionnements et articles en stock.
 */
@Entity(tableName = "articles")
data class Article(
    @PrimaryKey
    val code: String, // Ex: "2530"
    val description: String, // Ex: "T-shirt Noir Taille L"
    val initialStock: Int, // Quantité initiale entrée
    val priceFC: Double, // Prix unitaire de vente en Francs Congolais (FC)
    val createdAt: Long = System.currentTimeMillis()
)
