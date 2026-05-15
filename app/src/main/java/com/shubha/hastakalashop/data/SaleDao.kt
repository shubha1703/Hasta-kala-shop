package com.shubha.hastakalashop.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: Sale)

    @Query("SELECT * FROM sales ORDER BY date DESC")
    fun getAllSales(): Flow<List<Sale>>

    // Gets the latest entry for each product to check current stock
    @Query("SELECT * FROM sales WHERE id IN (SELECT MAX(id) FROM sales GROUP BY productName) AND stockLeft < 3")
    fun getLowStockSales(): Flow<List<Sale>>

    @Query("SELECT SUM(price * quantity) FROM sales")
    fun getTotalIncome(): Flow<Double?>
    
    @Query("UPDATE sales SET stockLeft = :newStock WHERE id = :id")
    suspend fun updateStock(id: Int, newStock: Int)

    @Delete
    suspend fun deleteSale(sale: Sale)
}
