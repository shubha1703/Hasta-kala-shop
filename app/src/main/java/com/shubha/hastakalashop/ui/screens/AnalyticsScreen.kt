package com.shubha.hastakalashop.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.utils.ColorTemplate
import com.shubha.hastakalashop.ui.SaleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(viewModel: SaleViewModel, onBack: () -> Unit) {
    val allSales by viewModel.allSales.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sales Analytics") },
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
                .verticalScroll(rememberScrollState())
        ) {
            if (allSales.isEmpty()) {
                Text("No data available for charts. Add some sales first!")
            } else {
                Text("Product Distribution (Pie Chart)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                
                // Pie Chart for Product Distribution
                Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
                    AndroidView(
                        factory = { context ->
                            PieChart(context).apply {
                                description.isEnabled = false
                                isDrawHoleEnabled = true
                                setHoleColor(android.graphics.Color.TRANSPARENT)
                                legend.isEnabled = true
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                        update = { chart ->
                            val entries = allSales.groupBy { it.productName }
                                .map { PieEntry(it.value.size.toFloat(), it.key) }

                            val dataSet = PieDataSet(entries, "Products").apply {
                                colors = ColorTemplate.MATERIAL_COLORS.toList()
                                valueTextColor = android.graphics.Color.BLACK
                                valueTextSize = 12f
                            }

                            chart.data = PieData(dataSet)
                            chart.invalidate()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
                Text("Sales Comparison (Bar Chart)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))

                // Bar Chart for Sales Comparison
                Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
                    AndroidView(
                        factory = { context ->
                            BarChart(context).apply {
                                description.isEnabled = false
                                setDrawGridBackground(false)
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                        update = { chart ->
                            val entries = allSales.groupBy { it.productName }
                                .entries.mapIndexed { index, entry ->
                                    BarEntry(index.toFloat(), entry.value.sumOf { it.price * it.quantity }.toFloat())
                                }

                            val dataSet = BarDataSet(entries, "Revenue by Product").apply {
                                colors = ColorTemplate.JOYFUL_COLORS.toList()
                            }

                            chart.data = BarData(dataSet)
                            chart.invalidate()
                        }
                    )
                }
            }
        }
    }
}
