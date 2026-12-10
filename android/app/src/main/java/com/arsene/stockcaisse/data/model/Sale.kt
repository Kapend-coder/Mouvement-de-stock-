package com.arsene.stockcaisse.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entité Vente représentant chaque enregistrement de vente d'un article.
 */
@Entity(
    tableName = "sales",
    foreignKeys = [
        ForeignKey(
            entity = Article::class,
            parentColumns = ["code"],
            childColumns = ["articleCode"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["articleCode"])]
)
data class Sale(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val articleCode: String,
    val quantitySold: Int,
    val salePriceFC: Double,
    val date: Long = System.currentTimeMillis()
)

/**
 * Modèle combiné pour l'affichage dans le Dashboard & Clôture
 */
data class ArticleStockSummary(
    val code: String,
    val description: String,
    val initialStock: Int,
    val totalSold: Int,
    val remainingStock: Int,
    val unitPriceFC: Double,
    val totalSalesFC: Double,
    val remainingValueFC: Double
)
