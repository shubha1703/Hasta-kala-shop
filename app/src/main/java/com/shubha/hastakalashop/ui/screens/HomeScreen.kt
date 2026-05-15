package com.shubha.hastakalashop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.shubha.hastakalashop.ui.SaleViewModel
import com.shubha.hastakalashop.ui.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: SaleViewModel, navController: NavHostController) {
    val allSales by viewModel.allSales.collectAsState()
    val lowStockSales by viewModel.lowStockSales.collectAsState()
    val totalIncome by viewModel.totalIncome.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hasta-Kala Dashboard", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Dashboard Cards
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardCard(
                    title = "Total Sales",
                    value = "${allSales.size}",
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
                DashboardCard(
                    title = "Total Income",
                    value = "₹${totalIncome ?: 0.0}",
                    modifier = Modifier.weight(1f),
                    containerColor = Color(0xFFE8F5E9) // Light Green
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // CRITICAL STOCK ALERTS - Now showing items directly on home
            if (lowStockSales.isNotEmpty()) {
                Text("⚠️ CRITICAL STOCK ALERTS", color = Color.Red, fontWeight = FontWeight.Black, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                lowStockSales.forEach { sale ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(sale.productName, fontWeight = FontWeight.Bold)
                                Text("Urgent restock needed", fontSize = 10.sp, color = Color.Red)
                            }
                            Text("${sale.stockLeft} LEFT", color = Color.Red, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                    }
                }
                Button(
                    onClick = { navController.navigate(Screen.StockAlert.route) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("View All Inventory Alerts")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Quick Actions", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            // Navigation Grid
            val actions = listOf(
                ActionItem("Add Sale", Icons.Default.Add, Screen.AddSale.route, MaterialTheme.colorScheme.primary),
                ActionItem("Analytics", Icons.Default.Info, Screen.Analytics.route, Color(0xFF673AB7)),
                ActionItem("Stock Alerts", Icons.Default.Warning, Screen.StockAlert.route, Color.Red),
                ActionItem("Income Log", Icons.Default.List, Screen.IncomeLog.route, Color(0xFF2E7D32))
            )

            // Using a simple Column/Row layout instead of LazyVerticalGrid inside a Scrollable column
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                actions.chunked(2).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        rowItems.forEach { item ->
                            ActionCard(item, Modifier.weight(1f)) {
                                navController.navigate(item.route)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardCard(title: String, value: String, modifier: Modifier, containerColor: Color) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ActionCard(item: ActionItem, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier
            .height(100.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(item.icon, contentDescription = null, modifier = Modifier.size(32.dp), tint = item.color)
            Spacer(modifier = Modifier.height(8.dp))
            Text(item.label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

data class ActionItem(val label: String, val icon: ImageVector, val route: String, val color: Color)
