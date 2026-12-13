package com.example.walletview

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DashboardFinancieroScreen()
                }
            }
        }
    }
}

@Composable
fun DashboardFinancieroScreen() {
    var trimestreSeleccionado by remember { mutableIntStateOf(0) }

    val categorias = listOf("Vivienda", "Alimentos", "Transporte", "Servicios", "Ocio")

    val datosPastel = if (trimestreSeleccionado == 0) {
        listOf(4200f, 2850f, 1400f, 1150f, 900f)
    } else {
        listOf(4200f, 3400f, 1650f, 1300f, 1450f)
    }

    val meses = if (trimestreSeleccionado == 0) {
        listOf("Jul", "Ago", "Sep", "Oct")
    } else {
        listOf("Sep", "Oct", "Nov", "Dic")
    }

    val datosBarras = if (trimestreSeleccionado == 0) {
        listOf(9800f, 10200f, 9500f, 10500f)
    } else {
        listOf(9500f, 10500f, 11200f, 12000f)
    }

    val totalGastado = datosPastel.sum().toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "WalletView - Dashboard Financiero",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Gasto Total Mensual", fontSize = 13.sp)
                    Text(
                        text = "$$totalGastado.00 MXN",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column {
                    Text(text = "Periodo Activo", fontSize = 13.sp)
                    Text(
                        text = if (trimestreSeleccionado == 0) "Jul - Oct" else "Sep - Dic",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Distribución de Gastos por Categoría",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                GraficaPastelView(categorias = categorias, valores = datosPastel)
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Comparativa de Gastos Mensuales",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                GraficaBarrasView(etiquetas = meses, valores = datosBarras)
            }
        }

        Button(
            onClick = {
                trimestreSeleccionado = if (trimestreSeleccionado == 0) 1 else 0
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Alternar Periodo Financiero (Actualizar Gráficas)")
        }
    }
}

@Composable
fun GraficaPastelView(categorias: List<String>, valores: List<Float>) {
    val colores = listOf(
        AndroidColor.parseColor("#1E88E5"),
        AndroidColor.parseColor("#43A047"),
        AndroidColor.parseColor("#FB8C00"),
        AndroidColor.parseColor("#8E24AA"),
        AndroidColor.parseColor("#E53935")
    )

    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(230.dp),
        factory = { context ->
            PieChart(context).apply {
                description.isEnabled = false
                isDrawHoleEnabled = true
                holeRadius = 42f
                transparentCircleRadius = 47f
                setEntryLabelColor(AndroidColor.BLACK)
                setEntryLabelTextSize(11f)
                legend.isWordWrapEnabled = true
            }
        },
        update = { pieChart ->
            val entradas = categorias.mapIndexed { index, nombre ->
                PieEntry(valores[index], nombre)
            }
            val dataSet = PieDataSet(entradas, "").apply {
                colors = colores
                valueTextColor = AndroidColor.WHITE
                valueTextSize = 12f
                sliceSpace = 2f
            }
            pieChart.data = PieData(dataSet)
            pieChart.centerText = "Gastos\nMensuales"
            pieChart.setCenterTextSize(13f)
            pieChart.animateY(600)
            pieChart.invalidate()
        }
    )
}

@Composable
fun GraficaBarrasView(etiquetas: List<String>, valores: List<Float>) {
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        factory = { context ->
            BarChart(context).apply {
                description.isEnabled = false
                setDrawGridBackground(false)
                axisRight.isEnabled = false
                xAxis.position = XAxis.XAxisPosition.BOTTOM
                xAxis.granularity = 1f
                xAxis.setDrawGridLines(false)
                legend.isEnabled = false
            }
        },
        update = { barChart ->
            val entradas = valores.mapIndexed { index, monto ->
                BarEntry(index.toFloat(), monto)
            }
            val dataSet = BarDataSet(entradas, "Gasto Mensual").apply {
                color = AndroidColor.parseColor("#1565C0")
                valueTextColor = AndroidColor.BLACK
                valueTextSize = 11f
            }
            barChart.xAxis.valueFormatter = IndexAxisValueFormatter(etiquetas)
            barChart.data = BarData(dataSet).apply {
                barWidth = 0.55f
            }
            barChart.animateY(600)
            barChart.invalidate()
        }
    )
}
