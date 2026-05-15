package com.shubha.hastakalashop.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shubha.hastakalashop.data.Sale
import com.shubha.hastakalashop.ui.SaleViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncomeLogScreen(viewModel: SaleViewModel, onBack: () -> Unit) {
    val allSales by viewModel.allSales.collectAsState()
    val totalIncome by viewModel.totalIncome.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Income Log") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Total Revenue", fontSize = 16.sp)
                    Text("₹${totalIncome ?: 0.0}", fontSize = 32.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Recent Sales", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allSales) { sale ->
                    SaleLogItem(sale)
                }
            }
        }
    }
}

@Composable
fun SaleLogItem(sale: Sale) {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val dateString = sdf.format(Date(sale.date))

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(sale.productName, fontWeight = FontWeight.Bold)
                Text("${sale.color} | Qty: ${sale.quantity}", fontSize = 12.sp)
            }
            Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                Text("₹${sale.price * sale.quantity}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(dateString, fontSize = 10.sp, color = androidx.compose.ui.graphics.Color.Gray)
            }
        }
    }
}
