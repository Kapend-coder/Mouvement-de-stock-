package com.arsene.stockcaisse.data.local

import androidx.room.*
import com.arsene.stockcaisse.data.model.Article
import com.arsene.stockcaisse.data.model.Sale
import kotlinx.coroutines.flow.Flow

@Dao
interface StockDao {

    // --- ARTICLES ---
    @Query("SELECT * FROM articles ORDER BY code ASC")
    fun getAllArticlesFlow(): Flow<List<Article>>

    @Query("SELECT * FROM articles WHERE code = :code LIMIT 1")
    suspend fun getArticleByCode(code: String): Article?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticle(article: Article)

    @Update
    suspend fun updateArticle(article: Article)

    @Delete
    suspend fun deleteArticle(article: Article)

    @Query("DELETE FROM articles WHERE code = :code")
    suspend fun deleteArticleByCode(code: String)

    // --- SALES ---
    @Query("SELECT * FROM sales ORDER BY date DESC")
    fun getAllSalesFlow(): Flow<List<Sale>>

    @Query("SELECT * FROM sales WHERE articleCode = :code")
    suspend fun getSalesForArticle(code: String): List<Sale>

    @Query("SELECT COALESCE(SUM(quantitySold), 0) FROM sales WHERE articleCode = :code")
    fun getTotalSoldForArticleFlow(code: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(quantitySold), 0) FROM sales WHERE articleCode = :code")
    suspend fun getTotalSoldForArticle(code: String): Int

    @Insert
    suspend fun insertSale(sale: Sale)

    @Query("DELETE FROM sales WHERE id = :saleId")
    suspend fun deleteSaleById(saleId: Long)

    // --- CYCLE HEBDOMADAIRE (CLÔTURE) ---
    /**
     * Clôture de semaine : reporte le stock restant comme nouveau stock initial et réinitialise les ventes
     */
    @Transaction
    suspend fun resetWeeklyCycle() {
        // Supprime toutes les ventes pour démarrer la nouvelle semaine
        clearAllSales()
    }

    @Query("DELETE FROM sales")
    suspend fun clearAllSales()

    @Query("DELETE FROM articles")
    suspend fun clearAllArticles()

    @Transaction
    suspend fun clearAllData() {
        clearAllSales()
        clearAllArticles()
    }
}
