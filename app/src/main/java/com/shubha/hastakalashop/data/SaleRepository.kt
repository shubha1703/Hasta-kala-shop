package com.shubha.hastakalashop.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository to abstract data sources for the rest of the app.
 */
class SaleRepository(private val saleDao: SaleDao) {
    val allSales: Flow<List<Sale>> = saleDao.getAllSales()
    val lowStockSales: Flow<List<Sale>> = saleDao.getLowStockSales()
    val totalIncome: Flow<Double?> = saleDao.getTotalIncome()

    suspend fun insertSale(sale: Sale) {
        saleDao.insertSale(sale)
    }

    suspend fun updateStock(id: Int, newStock: Int) {
        saleDao.updateStock(id, newStock)
    }

    suspend fun deleteSale(sale: Sale) {
        saleDao.deleteSale(sale)
    }
}
