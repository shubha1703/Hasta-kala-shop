package com.shubha.hastakalashop.ui

import android.app.Application
import androidx.lifecycle.*
import com.shubha.hastakalashop.data.AppDatabase
import com.shubha.hastakalashop.data.Sale
import com.shubha.hastakalashop.data.SaleRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel to manage sales data and UI state.
 */
class SaleViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SaleRepository
    val allSales: StateFlow<List<Sale>>
    val lowStockSales: StateFlow<List<Sale>>
    val totalIncome: StateFlow<Double?>

    init {
        val saleDao = AppDatabase.getDatabase(application).saleDao()
        repository = SaleRepository(saleDao)
        
        allSales = repository.allSales.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        
        lowStockSales = repository.lowStockSales.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        
        totalIncome = repository.totalIncome.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )
    }

    fun addSale(name: String, color: String, qty: Int, price: Double, stockRemaining: Int) {
        viewModelScope.launch {
            repository.insertSale(
                Sale(
                    productName = name,
                    color = color,
                    quantity = qty,
                    price = price,
                    date = System.currentTimeMillis(),
                    stockLeft = stockRemaining
                )
            )
        }
    }

    fun restock(id: Int, newStock: Int) {
        viewModelScope.launch {
            repository.updateStock(id, newStock)
        }
    }

    fun deleteSale(sale: Sale) {
        viewModelScope.launch {
            repository.deleteSale(sale)
        }
    }
}
