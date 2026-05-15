package com.shubha.hastakalashop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shubha.hastakalashop.data.Sale
import com.shubha.hastakalashop.ui.SaleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockAlertScreen(viewModel: SaleViewModel, onBack: () -> Unit) {
    val lowStockSales by viewModel.lowStockSales.collectAsState()
    var showRestockDialog by remember { mutableStateOf(false) }
    var selectedSale by remember { mutableStateOf<Sale?>(null) }
    var restockAmount by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventory Alerts", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (lowStockSales.isEmpty()) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            Column(modifier = Modifier.fillMaxSize()) {
                // High Visibility Alert Banner
                Surface(
                    color = if (lowStockSales.isEmpty()) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (lowStockSales.isEmpty()) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (lowStockSales.isEmpty()) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (lowStockSales.isEmpty()) "All items are well stocked" 
                                   else "CRITICAL: ${lowStockSales.size} Items Need Restocking!",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = if (lowStockSales.isEmpty()) Color(0xFF1B5E20) else MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }

                if (lowStockSales.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("✅", fontSize = 80.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Inventory Safe", style = MaterialTheme.typography.headlineSmall, color = Color.Gray)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Text("Items below safety threshold (3 units):", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        }
                        items(lowStockSales) { sale ->
                            EnhancedStockItemCard(
                                sale = sale,
                                onRestockClick = {
                                    selectedSale = sale
                                    restockAmount = ""
                                    showRestockDialog = true
                                }
                            )
                        }
                    }
                }
            }

            // Restock Dialog
            if (showRestockDialog && selectedSale != null) {
                AlertDialog(
                    onDismissRequest = { showRestockDialog = false },
                    title = { Text("Restock ${selectedSale!!.productName}") },
                    text = {
                        Column {
                            Text("Enter the total new stock quantity:")
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = restockAmount,
                                onValueChange = { restockAmount = it },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                label = { Text("New Stock Quantity") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val amount = restockAmount.toIntOrNull()
                                if (amount != null) {
                                    viewModel.restock(selectedSale!!.id, amount)
                                    showRestockDialog = false
                                }
                            }
                        ) {
                            Text("Update Stock")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showRestockDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun EnhancedStockItemCard(sale: Sale, onRestockClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.error)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = sale.productName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    Text(text = "Requires immediate restock", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                }
                
                Box(
                    modifier = Modifier.size(60.dp).background(MaterialTheme.colorScheme.error, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = sale.stockLeft.toString(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 24.sp)
                        Text(text = "LEFT", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onRestockClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("ADD NEW STOCK")
            }
        }
    }
}
