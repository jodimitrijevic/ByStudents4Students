package com.example.bystudents4students.ui.meeting_statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.bystudents4students.ui.navigation.BottomBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    viewModel: StatisticsViewModel = hiltViewModel(),
    navController: NavController,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Statistika", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nazad")
                    }
                }
            )
        },
        bottomBar = {
            BottomBar(navController = navController)
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (uiState.error != null) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Došlo je do greške: ${uiState.error}")
            }
        } else {
            LazyColumn(
                contentPadding = paddingValues,
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    TypeStatisticsChart(uiState.typeStats)
                }
                item {
                    SubjectStatisticsChart(uiState.subjectStats)
                }

                item {
                    MonthlyStatisticsChart(uiState.monthlyStats)
                }
            }
        }
    }
}
@Composable
fun SubjectStatisticsChart(stats: List<SubjectStatistic>) {
    val totalCount = stats.sumOf { it.count }.toFloat()

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Najčešći predmeti",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        stats.forEach { stat ->
            HorizontalBarItem(
                label = stat.subjectName,
                count = stat.count,
                percentage = if (totalCount > 0) stat.count / totalCount else 0f
            )
        }

        if (stats.isEmpty()) {
            Text("Nema podataka o predmetima.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
@Composable
fun TypeStatisticsChart(stats: List<TypeStatistic>) {
    val totalCount = stats.sumOf { it.count }.toFloat()

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Najčešći tipovi aktivnosti",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        stats.forEach { stat ->
            HorizontalBarItem(
                label = stat.typeName,
                count = stat.count,
                percentage = if (totalCount > 0) stat.count / totalCount else 0f
            )
        }

        if (stats.isEmpty()) {
            Text("Nema podataka o tipovima aktivnosti.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun HorizontalBarItem(label: String?, count: Int, percentage: Float) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (label != null) {
            Text(
                text = label,
                modifier = Modifier.width(100.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .height(20.dp)
                .background(Color.LightGray)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = percentage)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = count.toString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun MonthlyStatisticsChart(monthlyStats: List<MonthlyStatistic>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Statistika sastanaka",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Pregled grupnih i individualnih sastanaka tokom godine.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        FakeStackedBarChart(monthlyStats)

        Spacer(modifier = Modifier.height(16.dp))

        ChartLegend(
            groupColor = MaterialTheme.colorScheme.primary,
            individualColor = MaterialTheme.colorScheme.tertiary
        )

        if (monthlyStats.isEmpty()) {
            Text("Nema podataka o mesečnim sastancima.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun FakeStackedBarChart(stats: List<MonthlyStatistic>) {
    if (stats.isEmpty()) return

    val totalMax = stats.maxOf { it.groupCount + it.individualCount }.toFloat().coerceAtLeast(1f)
    val maxLabel = (totalMax.toInt() + 3).coerceAtLeast(10)

    val individualColor = MaterialTheme.colorScheme.tertiary
    val groupColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(top = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(start = 20.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.Bottom
        ) {
            stats.forEach { stat ->
                val total = stat.groupCount + stat.individualCount

                val totalHeightFraction = total / totalMax
                val individualHeightFraction = stat.individualCount / total.toFloat().coerceAtLeast(1f)

                Column(
                    modifier = Modifier.fillMaxHeight(fraction = totalHeightFraction)
                        .width(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(
                        modifier = Modifier
                            .weight(1f - individualHeightFraction)
                            .fillMaxWidth()
                            .background(groupColor)
                    )
                    Spacer(
                        modifier = Modifier
                            .weight(individualHeightFraction)
                            .fillMaxWidth()
                            .background(individualColor)
                    )
                }
            }
        }
        Canvas(modifier = Modifier.fillMaxSize().padding(end = 10.dp, bottom = 20.dp)) {
            val paddingStart = 16.dp.toPx()
            val paddingBottom = 20.dp.toPx()
            val chartHeight = size.height - paddingBottom

            val numLines = 4
            for (i in 0..numLines) {
                val y = chartHeight - (i.toFloat() / numLines) * chartHeight
                drawLine(
                    color = Color.Gray.copy(alpha = 0.3f),
                    start = Offset(paddingStart, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f,
                    cap = StrokeCap.Round
                )
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        stats.forEach { stat ->
            Text(text = stat.monthName, style = MaterialTheme.typography.labelSmall)
        }
    }
}


@Composable
fun ChartLegend(groupColor: Color, individualColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendItem(color = groupColor, label = "Grupni")
        Spacer(modifier = Modifier.width(16.dp))
        LegendItem(color = individualColor, label = "Individualni")
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = Color.Gray)
    }
}


@Preview(showBackground = true)
@Composable
fun PreviewStatisticsScreen() {
    val fakeTypeStats = listOf(
        TypeStatistic("Grupni rad", 10),
        TypeStatistic("Individualni rad", 8),
        TypeStatistic("Konsultacije", 4)
    )
    val fakeMonthlyStats = listOf(
        MonthlyStatistic("Feb", 5, 2),
        MonthlyStatistic("Apr", 3, 5),
        MonthlyStatistic("Jun", 2, 4),
        MonthlyStatistic("Avg", 6, 1),
        MonthlyStatistic("Okt", 4, 3),
        MonthlyStatistic("Dec", 5, 5)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            TypeStatisticsChart(fakeTypeStats)
        }

        item {
            MonthlyStatisticsChart(fakeMonthlyStats)
        }
    }
}