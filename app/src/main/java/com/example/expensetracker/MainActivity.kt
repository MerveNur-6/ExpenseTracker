package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.*
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme
import kotlinx.coroutines.launch
import java.math.RoundingMode
import java.text.DecimalFormat
import java.time.LocalDate
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

/* ------------------------------ Main Activity ------------------------------ */

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var isDark by rememberSaveable { mutableStateOf(false) }

            ExpenseTrackerTheme(darkTheme = isDark) {
                val nav = rememberNavController()
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                val repo = remember { com.example.expensetracker.data.ExpenseRepository() }

                Scaffold(
                    topBar = {
                        var showMenu by remember { mutableStateOf(false) }

                        TopAppBar(
                            title = { Text("Expense Tracker") },
                            actions = {
                                val currentRoute =
                                    nav.currentBackStackEntryAsState().value?.destination?.route

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.LightMode,
                                        contentDescription = "Light"
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Switch(
                                        checked = isDark,
                                        onCheckedChange = { isDark = it },
                                        thumbContent = {
                                            Icon(
                                                imageVector = if (isDark)
                                                    Icons.Outlined.DarkMode
                                                else Icons.Outlined.LightMode,
                                                contentDescription = null
                                            )
                                        }
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.Outlined.DarkMode,
                                        contentDescription = "Dark"
                                    )
                                }

                                // UPDATED: give the IconButton a semantics contentDescription
                                IconButton(
                                    onClick = { showMenu = !showMenu },
                                    modifier = Modifier.semantics {
                                        contentDescription = "More menu"
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.MoreVert,
                                        contentDescription = "Menu"
                                    )
                                }

                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Home") },
                                        onClick = {
                                            showMenu = false
                                            val popped = nav.popBackStack("home", inclusive = false)
                                            if (!popped && currentRoute != "home")
                                                nav.navigate("home")
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Stats") },
                                        onClick = {
                                            showMenu = false
                                            if (currentRoute != "stats") nav.navigate("stats")
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Trends") },
                                        onClick = {
                                            showMenu = false
                                            if (currentRoute != "trends") nav.navigate("trends")
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Author") },
                                        onClick = {
                                            showMenu = false
                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    "Merve Nur Tosun — Group Mkdfu-22"
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        )
                    },

                    floatingActionButton = {
                        SimpleAddFab(
                            text = "Add expense",
                            onClick = { nav.navigate("editor") }
                        )
                    },

                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { padding ->
                    NavHost(
                        navController = nav,
                        startDestination = "home",
                        modifier = Modifier.padding(padding)
                    ) {
                        /* ------------------------------ HOME ------------------------------ */
                        composable("home") {
                            val items by repo.items.collectAsState()
                            val total = items.sumOf { it.amount }

                            val grouped = items.groupBy { it.category }
                            val chartLabels: List<String> = grouped.keys.map { it.name }
                            val chartValues: List<Float> =
                                grouped.values.map { list ->
                                    list.sumOf { it.amount }.toFloat()
                                }

                            // Pie palettes based on theme
                            val cs = MaterialTheme.colorScheme
                            val palettes: List<List<Color>> = remember(isDark) {
                                listOf(
                                    listOf(
                                        cs.primary,
                                        cs.secondary,
                                        cs.tertiary,
                                        cs.primaryContainer,
                                        cs.secondaryContainer,
                                        cs.tertiaryContainer,
                                        cs.error
                                    ),
                                    listOf(
                                        Color(0xFFEF5350),
                                        Color(0xFFAB47BC),
                                        Color(0xFF5C6BC0),
                                        Color(0xFF29B6F6),
                                        Color(0xFF66BB6A),
                                        Color(0xFFFFCA28),
                                        Color(0xFFFFA726)
                                    ),
                                    listOf(
                                        Color(0xFFD81B60),
                                        Color(0xFF8E24AA),
                                        Color(0xFF3949AB),
                                        Color(0xFF039BE5),
                                        Color(0xFF43A047),
                                        Color(0xFFFDD835),
                                        Color(0xFFFB8C00)
                                    )
                                )
                            }
                            var paletteIndex by rememberSaveable { mutableStateOf(0) }
                            val activeColors = palettes[paletteIndex]

                            Column(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Total spent: €%.2f".format(total),
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "By Category",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    FilledTonalButton(
                                        onClick = {
                                            paletteIndex =
                                                (paletteIndex + 1) % palettes.size
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Palette,
                                            contentDescription = null
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("Change palette")
                                    }
                                }

                                PieChart(
                                    values = chartValues,
                                    labels = chartLabels,
                                    sliceColors = activeColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .padding(vertical = 8.dp)
                                )

                                if (items.isEmpty()) {
                                    Text("No expenses yet. Tap “Add expense” to create one.")
                                } else {
                                    LazyColumn(
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(items, key = { it.id }) { e ->
                                            var expanded by remember(e.id) {
                                                mutableStateOf(false)
                                            }

                                            ElevatedCard {
                                                Column {
                                                    ListItem(
                                                        headlineContent = { Text(e.title) },
                                                        supportingContent = {
                                                            Text("${e.category} • ${e.date}")
                                                        },
                                                        trailingContent = {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Text("€%.2f".format(e.amount))
                                                                IconButton(
                                                                    onClick = {
                                                                        expanded = !expanded
                                                                    }
                                                                ) {
                                                                    Icon(
                                                                        imageVector = if (expanded)
                                                                            Icons.Default.ExpandLess
                                                                        else
                                                                            Icons.Default.ExpandMore,
                                                                        contentDescription = if (expanded)
                                                                            "Collapse"
                                                                        else
                                                                            "Expand"
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    )
                                                    AnimatedVisibility(
                                                        visible = expanded,
                                                        enter = expandVertically(),
                                                        exit = shrinkVertically()
                                                    ) {
                                                        Column(
                                                            Modifier.padding(
                                                                horizontal = 16.dp,
                                                                vertical = 8.dp
                                                            )
                                                        ) {
                                                            Divider()
                                                            Spacer(Modifier.height(8.dp))

                                                            val noteText =
                                                                (e.notes ?: "")
                                                                    .ifBlank { "No notes" }
                                                            Text(
                                                                text = noteText,
                                                                style = MaterialTheme.typography.bodyMedium
                                                            )
                                                        }
                                                    }
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(
                                                                end = 8.dp,
                                                                bottom = 8.dp
                                                            ),
                                                        horizontalArrangement = Arrangement.End
                                                    ) {
                                                        TextButton(onClick = {
                                                            val deleted = e
                                                            repo.delete(e.id)
                                                            scope.launch {
                                                                val res =
                                                                    snackbarHostState.showSnackbar(
                                                                        message = "Deleted ${deleted.title}",
                                                                        actionLabel = "Undo",
                                                                        withDismissAction = true,
                                                                        duration = SnackbarDuration.Short
                                                                    )
                                                                if (res == SnackbarResult.ActionPerformed) {
                                                                    repo.add(deleted)
                                                                }
                                                            }
                                                        }) {
                                                            Icon(
                                                                Icons.Default.Delete,
                                                                contentDescription = null
                                                            )
                                                            Spacer(Modifier.width(4.dp))
                                                            Text("Delete")
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(16.dp))
                                Text("Author: Merve Nur Tosun")
                                Text("Group: Mkdfu-22")
                            }
                        }

                        /* ---------------------------- EDITOR ---------------------------- */
                        composable("editor") {
                            var title by remember { mutableStateOf("") }
                            var amountText by remember { mutableStateOf("") }
                            var notes by remember { mutableStateOf("") }

                            val categories =
                                com.example.expensetracker.data.Category.values().toList()
                            var category by remember { mutableStateOf(categories.first()) }

                            var selectedDate by remember { mutableStateOf(LocalDate.now()) }
                            var showDatePicker by remember { mutableStateOf(false) }
                            val uiFormatter =
                                remember {
                                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")
                                }

                            val initialMillis = remember(selectedDate) {
                                selectedDate
                                    .atStartOfDay(java.time.ZoneId.systemDefault())
                                    .toInstant()
                                    .toEpochMilli()
                            }

                            val datePickerState = rememberDatePickerState(
                                initialSelectedDateMillis = initialMillis
                            )

                            val amount = amountText.toDoubleOrNull()
                            val canSave =
                                title.isNotBlank() && amount != null && amount > 0

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Add Expense",
                                    style = MaterialTheme.typography.titleLarge
                                )

                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = { Text("Title *") },
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = amountText,
                                    onValueChange = {
                                        amountText = it.filter { ch ->
                                            ch.isDigit() || ch == '.'
                                        }
                                    },
                                    label = { Text("Amount *") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number
                                    )
                                )

                                var menuOpen by remember { mutableStateOf(false) }
                                ExposedDropdownMenuBox(
                                    expanded = menuOpen,
                                    onExpandedChange = { menuOpen = !menuOpen }
                                ) {
                                    OutlinedTextField(
                                        modifier = Modifier.menuAnchor(),
                                        value = category.name,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Category *") }
                                    )
                                    DropdownMenu(
                                        expanded = menuOpen,
                                        onDismissRequest = { menuOpen = false }
                                    ) {
                                        categories.forEach { c ->
                                            DropdownMenuItem(
                                                text = { Text(c.name) },
                                                onClick = {
                                                    category = c
                                                    menuOpen = false
                                                }
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = selectedDate.format(uiFormatter),
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Date *") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showDatePicker = true },
                                    trailingIcon = {
                                        IconButton(onClick = { showDatePicker = true }) {
                                            Icon(
                                                imageVector = Icons.Default.DateRange,
                                                contentDescription = "Pick date"
                                            )
                                        }
                                    }
                                )

                                if (showDatePicker) {
                                    DatePickerDialog(
                                        onDismissRequest = {
                                            showDatePicker = false
                                        },
                                        confirmButton = {
                                            TextButton(onClick = {
                                                datePickerState.selectedDateMillis?.let { millis ->
                                                    selectedDate =
                                                        java.time.Instant.ofEpochMilli(
                                                            millis
                                                        )
                                                            .atZone(
                                                                java.time.ZoneId.systemDefault()
                                                            )
                                                            .toLocalDate()
                                                }
                                                showDatePicker = false
                                            }) { Text("OK") }
                                        },
                                        dismissButton = {
                                            TextButton(onClick = {
                                                showDatePicker = false
                                            }) {
                                                Text("Cancel")
                                            }
                                        }
                                    ) {
                                        DatePicker(state = datePickerState)
                                    }
                                }

                                OutlinedTextField(
                                    value = notes,
                                    onValueChange = { notes = it },
                                    label = { Text("Notes (optional)") },
                                    minLines = 2
                                )

                                Button(
                                    onClick = {
                                        val amt = amountText.toDoubleOrNull()
                                        if (!title.isBlank() && amt != null && amt > 0) {
                                            repo.add(
                                                com.example.expensetracker.data.Expense(
                                                    title = title.trim(),
                                                    amount = amt,
                                                    category = category,
                                                    notes = notes.trim(),
                                                    date = selectedDate
                                                )
                                            )
                                            nav.popBackStack()
                                        }
                                    },
                                    enabled = canSave,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Save")
                                }

                                if (!canSave) {
                                    Text(
                                        text = "Please enter a valid title and amount.",
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        /* ----------------------------- STATS ---------------------------- */
                        composable("stats") {
                            StatsScreen(
                                items = repo.items.collectAsState().value,
                                onBack = { nav.popBackStack() }
                            )
                        }

                        /* ---------------------------- TRENDS ---------------------------- */
                        composable("trends") {
                            TrendsScreen(
                                items = repo.items.collectAsState().value,
                                onBack = { nav.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}

/* ----------------------------- Simple Extended FAB ------------------------- */

@Composable
fun SimpleAddFab(
    text: String,
    onClick: () -> Unit,
) {
    val shape = FloatingActionButtonDefaults.extendedFabShape
    ExtendedFloatingActionButton(
        onClick = onClick,
        text = { Text(text) },
        icon = { Icon(Icons.Default.Add, contentDescription = null) },
        shape = shape,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    )
}

/* -------------------------------- Previews -------------------------------- */

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ExpenseTrackerTheme { Greeting("Android") }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreviewAlt() {
    ExpenseTrackerTheme { Greeting("Android") }
}

/* -------------------------------- Pie Chart -------------------------------- */

@Composable
fun PieChart(
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    strokeWidth: Float = 0f,
    sliceColors: List<Color>? = null
) {
    if (values.isEmpty() || values.all { it == 0f }) {
        Text("No data for chart")
        return
    }

    val total = values.sum()
    val sweepAngles = values.map { v ->
        if (total == 0f) 0f else (v / total) * 360f
    }

    val defaultColors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.primaryContainer,
        MaterialTheme.colorScheme.secondaryContainer,
        MaterialTheme.colorScheme.tertiaryContainer,
        MaterialTheme.colorScheme.error
    )
    val colors = sliceColors ?: defaultColors

    Canvas(modifier = modifier) {
        var start = -90f
        sweepAngles.forEachIndexed { i, sweep ->
            drawArc(
                color = colors[i % colors.size],
                startAngle = start,
                sweepAngle = sweep,
                useCenter = strokeWidth == 0f,
                style = if (strokeWidth == 0f)
                    androidx.compose.ui.graphics.drawscope.Fill
                else
                    Stroke(width = strokeWidth)
            )
            start += sweep
        }
    }

    Spacer(Modifier.height(8.dp))

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        labels.zip(values).forEachIndexed { i, (label, v) ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier
                        .size(12.dp)
                        .background(
                            colors[i % colors.size],
                            shape = MaterialTheme.shapes.small
                        )
                )
                Text("$label — €%.2f".format(v))
            }
        }
    }
}

/* ------------------------------- Stats Screen ------------------------------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    items: List<com.example.expensetracker.data.Expense>,
    onBack: () -> Unit
) {
    val total = items.sumOf { it.amount }
    val grouped = items.groupBy { it.category }
    val labels: List<String> = grouped.keys.map { it.name }
    val values: List<Float> =
        grouped.values.map { list -> list.sumOf { it.amount }.toFloat() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Stats") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Total spent: €%.2f".format(total),
                style = MaterialTheme.typography.titleLarge
            )

            if (items.isEmpty()) {
                Text("No expenses yet.")
            } else {
                Text(
                    "By Category",
                    style = MaterialTheme.typography.titleMedium
                )

                PieChart(
                    values = values,
                    labels = labels,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .padding(vertical = 8.dp)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(grouped.toList(), key = { it.first.name }) { (cat, list) ->
                        val catTotal = list.sumOf { it.amount }
                        ElevatedCard {
                            ListItem(
                                headlineContent = { Text(cat.name) },
                                supportingContent = {
                                    Text("${list.size} item(s)")
                                },
                                trailingContent = {
                                    Text("€%.2f".format(catTotal))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/* ----------------------------- Category Bar Chart -------------------------- */

@Composable
fun CategoryBarChart(
    categories: List<String>,
    values: List<Float>,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 240.dp,
    barSpacingDp: Dp = 10.dp,
    yTicksDesired: Int = 4
) {
    if (categories.isEmpty() || values.isEmpty()) {
        Text("No data for chart")
        return
    }

    val maxVal = values.maxOrNull() ?: 0f
    if (maxVal <= 0f) {
        Text("No data for chart")
        return
    }

    fun niceNum(x: Float, round: Boolean): Float {
        if (x <= 0f) return 1f
        val exp = floor(log10(x.toDouble())).toInt()
        val f = (x / 10f.pow(exp)).toDouble()
        val nf = when {
            round && f < 1.5 -> 1.0
            round && f < 3.0 -> 2.0
            round && f < 7.0 -> 5.0
            !round && f <= 1.0 -> 1.0
            !round && f <= 2.0 -> 2.0
            !round && f <= 5.0 -> 5.0
            else -> 10.0
        }
        return (nf * 10.0.pow(exp)).toFloat()
    }

    val step = niceNum(maxVal / yTicksDesired, round = true)
    val yMax = ceil(maxVal / step) * step
    val ticks = (0..(yMax / step).toInt()).map { it * step }

    val barSpacingPx = with(LocalDensity.current) { barSpacingDp.toPx() }

    val df = remember {
        DecimalFormat("#,##0.##").apply {
            roundingMode = RoundingMode.HALF_UP
        }
    }

    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom
    ) {
        Column(
            modifier = Modifier
                .height(chartHeight)
                .widthIn(min = 40.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            ticks.reversed().forEach { t ->
                Text(
                    "€${df.format(t)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        Column(Modifier.weight(1f)) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(chartHeight)
                    .padding(end = 6.dp)
            ) {
                val n = values.size
                val totalSpacing = barSpacingPx * (n - 1)
                val barWidth = (size.width - totalSpacing) / n

                // grid lines
                ticks.forEach { t ->
                    val y = size.height * (1f - (t / yMax))
                    drawLine(
                        color = gridColor,
                        start = androidx.compose.ui.geometry.Offset(0f, y),
                        end = androidx.compose.ui.geometry.Offset(size.width, y),
                        strokeWidth = 1f
                    )
                }

                // bars
                values.forEachIndexed { i, v ->
                    val hRatio = (v / yMax).coerceIn(0f, 1f)
                    val barHeight = size.height * hRatio
                    val left = i * (barWidth + barSpacingPx)
                    val top = size.height - barHeight

                    drawRoundRect(
                        color = colors[i % colors.size],
                        topLeft = androidx.compose.ui.geometry.Offset(left, top),
                        size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                categories.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }
        }
    }
}

/* ------------------------------- Trends Screen ------------------------------ */

enum class TrendRange { DAY, WEEK, MONTH }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrendsScreen(
    items: List<com.example.expensetracker.data.Expense>,
    onBack: () -> Unit
) {
    val today = remember { LocalDate.now() }
    var range by remember { mutableStateOf(TrendRange.WEEK) }

    val cs = MaterialTheme.colorScheme
    val palettes: List<List<Color>> = remember {
        listOf(
            listOf(
                cs.primary,
                cs.secondary,
                cs.tertiary,
                cs.primaryContainer,
                cs.secondaryContainer,
                cs.tertiaryContainer,
                cs.error
            ),
            listOf(
                Color(0xFFEF5350), Color(0xFFAB47BC), Color(0xFF5C6BC0),
                Color(0xFF29B6F6), Color(0xFF66BB6A), Color(0xFFFFCA28),
                Color(0xFFFFA726)
            ),
            listOf(
                Color(0xFFD81B60), Color(0xFF8E24AA), Color(0xFF3949AB),
                Color(0xFF039BE5), Color(0xFF43A047), Color(0xFFFDD835),
                Color(0xFFFB8C00)
            )
        )
    }
    var paletteIndex by rememberSaveable { mutableStateOf(0) }
    val activeColors = palettes[paletteIndex]

    fun expenseDate(e: com.example.expensetracker.data.Expense): LocalDate {
        return try {
            when (val d = e.date) {
                is LocalDate -> d
                is String -> LocalDate.parse(d)
                else -> today
            }
        } catch (_: Throwable) {
            today
        }
    }

    val (startDate, _) = when (range) {
        TrendRange.DAY -> today to 1
        TrendRange.WEEK -> today.minusDays(6) to 7
        TrendRange.MONTH -> today.minusDays(29) to 30
    }

    val categories = com.example.expensetracker.data.Category.values().toList()
    val categoryLabels = categories.map { it.name }
    val totalsByCategory: List<Float> = categories.map { cat ->
        items.asSequence()
            .filter {
                val d = expenseDate(it)
                !d.isBefore(startDate) && !d.isAfter(today)
            }
            .filter { it.category == cat }
            .sumOf { it.amount }
            .toFloat()
    }
    val totalRangeSum = totalsByCategory.sum()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trends") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    FilledTonalButton(
                        onClick = {
                            paletteIndex = (paletteIndex + 1) % palettes.size
                        },
                        contentPadding = PaddingValues(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        )
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Palette")
                    }
                    Spacer(Modifier.width(8.dp))
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = range == TrendRange.DAY,
                    onClick = { range = TrendRange.DAY },
                    label = { Text("1 Day") }
                )
                FilterChip(
                    selected = range == TrendRange.WEEK,
                    onClick = { range = TrendRange.WEEK },
                    label = { Text("7 Days") }
                )
                FilterChip(
                    selected = range == TrendRange.MONTH,
                    onClick = { range = TrendRange.MONTH },
                    label = { Text("30 Days") }
                )
            }

            Text(
                text = when (range) {
                    TrendRange.DAY -> "Today total: €%.2f".format(totalRangeSum)
                    TrendRange.WEEK -> "Last 7 days total: €%.2f".format(totalRangeSum)
                    TrendRange.MONTH -> "Last 30 days total: €%.2f".format(totalRangeSum)
                },
                style = MaterialTheme.typography.titleMedium
            )

            CategoryBarChart(
                categories = categoryLabels,
                values = totalsByCategory,
                colors = activeColors,
                modifier = Modifier.fillMaxWidth()
            )

            if (totalsByCategory.all { it == 0f }) {
                Text("No spending in this range.")
            }
        }
    }
}
