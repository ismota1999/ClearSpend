package com.example.clearspend

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.LifecycleOwner
import com.example.clearspend.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ClearSpendApp(state: DashboardUiState, vm: DashboardViewModel) {
    var page by rememberSaveable { mutableStateOf("home") }
    var categoryName by rememberSaveable { mutableStateOf(ExpenseCategory.MUSIC.name) }
    var editorOpen by rememberSaveable { mutableStateOf(false) }
    var editId by rememberSaveable { mutableStateOf<Long?>(null) }
    var budgetOpen by rememberSaveable { mutableStateOf(false) }
    var deleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    val category = ExpenseCategory.valueOf(categoryName)
    val lifecycle = LocalContext.current as? LifecycleOwner
    // Refresh the displayed month when the application returns to the foreground.
    DisposableEffect(lifecycle, vm) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) vm.refreshMonth() }
        lifecycle?.lifecycle?.addObserver(observer)
        onDispose { lifecycle?.lifecycle?.removeObserver(observer) }
    }
    BackHandler(enabled = page != "home") { page = "home" }
    Scaffold(containerColor = ForestDeep, bottomBar = {
        if (state.snapshot != null) {
            Surface(color = ForestDeep) {
                Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 10.dp)) {
                    Button(onClick = { editId = null; editorOpen = true }, enabled = !state.isBusy,
                        shape = CircleShape, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        Text("＋  Add expense", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }) { insets ->
        Box(Modifier.fillMaxSize().padding(insets).background(Brush.verticalGradient(listOf(Forest, ForestDeep)))) {
            if (state.snapshot == null) {
                Column(Modifier.align(Alignment.Center).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (state.isBusy) CircularProgressIndicator()
                    else { Text(state.error ?: "Unable to load your dashboard"); Button(onClick = vm::load) { Text("Retry") } }
                }
            } else {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    item { BrandHeader(state.isBalanceVisible, vm::toggleBalanceVisibility, if (page != "home") ({ page = "home" }) else null) }
                    if (state.error != null || state.message != null || state.canUndo) item {
                        Surface(color = ForestLight, shape = RoundedCornerShape(14.dp)) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(state.error ?: state.message ?: "Last change", Modifier.weight(1f),
                                    color = if (state.error != null) MaterialTheme.colorScheme.error else Mint)
                                if (state.canUndo) TextButton(onClick = vm::undo, enabled = !state.isBusy) { Text("Undo") }
                                TextButton(onClick = vm::clearMessage, enabled = !state.isBusy) { Text("Dismiss") }
                            }
                        }
                    }
                    if (state.isBusy) item { LinearProgressIndicator(Modifier.fillMaxWidth(), color = Mint) }
                    when (page) {
                        "detail" -> {
                            item { BudgetDetail(state, category, onEditBudget = { budgetOpen = true },
                                onEditExpense = { editId = it.id; editorOpen = true }) }
                            item { Text("Category activity", color = Cream, style = MaterialTheme.typography.titleLarge) }
                            val filtered = state.expenses.filter { it.category == category && java.time.YearMonth.from(it.date) == state.month }
                            if (filtered.isEmpty()) item { Text("No expenses this month", color = MutedMint) }
                            items(filtered, key = { it.id }) { expense -> ExpenseRow(expense) { editId = expense.id; editorOpen = true } }
                        }
                        "history" -> {
                            item { Text("All transactions", color = Cream, style = MaterialTheme.typography.headlineSmall) }
                            if (state.expenses.isEmpty()) item { Text("No transactions yet", color = MutedMint) }
                            items(state.expenses, key = { it.id }) { expense -> ExpenseRow(expense) { editId = expense.id; editorOpen = true } }
                        }
                        else -> {
                            item { Text("Your money, in focus.", style = MaterialTheme.typography.headlineSmall, color = Cream, fontWeight = FontWeight.Medium) }
                            item { BalanceStrip(state) }
                            item { MusicHero(state.budget(ExpenseCategory.MUSIC)) { categoryName = ExpenseCategory.MUSIC.name; page = "detail" } }
                            item {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("Recent activity", style = MaterialTheme.typography.titleLarge, color = Cream, modifier = Modifier.weight(1f))
                                    TextButton(onClick = { page = "history" }) { Text("See all") }
                                }
                            }
                            if (state.expenses.isEmpty()) item { Text("Add your first expense", color = MutedMint) }
                            items(state.expenses.take(3), key = { it.id }) { expense -> ExpenseRow(expense) { editId = expense.id; editorOpen = true } }
                            item { Text("Monthly budgets", style = MaterialTheme.typography.titleLarge, color = Cream) }
                            items(ExpenseCategory.entries.filter { it != ExpenseCategory.MUSIC }, key = { it.name }) { c ->
                                SmallBudget(state.budget(c)) { categoryName = c.name; page = "detail" }
                            }
                            item { Text("Independent demo · Sample account · Stored on this device", color = MutedMint, fontSize = 12.sp) }
                        }
                    }
                }
            }
        }
    }
    if (editorOpen && state.snapshot != null) {
        val expense = state.expenses.firstOrNull { it.id == editId }
        if (editId == null || expense != null) {
            ExpenseDialog(expense, category = if (page == "detail") category else ExpenseCategory.MUSIC,
                onDismiss = { editorOpen = false }, onSave = { name, cat, cents, date ->
                    vm.saveExpense(editId, name, cat, cents, date); editorOpen = false
                }, onDelete = if (expense != null) ({ deleteId = expense.id; editorOpen = false }) else null)
        }
    }
    if (budgetOpen) BudgetDialog(state.budget(category), onDismiss = { budgetOpen = false }, onSave = { cents ->
        vm.setBudget(category, cents); budgetOpen = false
    })
    if (deleteId != null) AlertDialog(onDismissRequest = { deleteId = null }, title = { Text("Delete expense?") },
        text = { Text("This updates your balance and category budget. You can undo the change afterwards.") },
        confirmButton = { TextButton(onClick = { deleteId?.let(vm::deleteExpense); deleteId = null }) { Text("Delete") } },
        dismissButton = { TextButton(onClick = { deleteId = null }) { Text("Cancel") } })
}

@Composable
private fun BrandHeader(visible: Boolean, toggle: () -> Unit, back: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (back != null) TextButton(onClick = back, contentPadding = PaddingValues(4.dp)) { Text("‹ Back") }
        else Canvas(Modifier.size(33.dp, 23.dp)) {
            val width = size.width / 4.1f
            repeat(3) { i -> drawLine(Mint, Offset(i * width + width * .4f, size.height),
                Offset(i * width + width * 1.4f, 0f), strokeWidth = width * .65f, cap = StrokeCap.Butt) }
        }
        Spacer(Modifier.width(10.dp))
        Text("ClearSpend", color = Cream, fontSize = 23.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Surface(shape = CircleShape, color = ForestLight, modifier = Modifier.size(48.dp)
            .semantics { contentDescription = if (visible) "Hide balance" else "Show balance" }
            .clickable(role = Role.Button, onClick = toggle)) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(25.dp)) {
                    val w = size.width; val h = size.height
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(w * .05f, h * .5f); quadraticBezierTo(w * .5f, -h * .18f, w * .95f, h * .5f)
                        quadraticBezierTo(w * .5f, h * 1.18f, w * .05f, h * .5f); close()
                    }
                    drawPath(path, Mint, style = Stroke(width = 1.8.dp.toPx()))
                    drawCircle(Mint, w * .105f, center)
                    if (!visible) drawLine(Mint, Offset(w * .12f, h * .9f), Offset(w * .9f, h * .1f), 2.dp.toPx())
                }
            }
        }
    }
}

@Composable
private fun BalanceStrip(state: DashboardUiState) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Account balance", color = MutedMint, modifier = Modifier.weight(1f))
        Text(if (state.isBalanceVisible) FinanceRules.money(state.balanceCents) else "••••••",
            color = Cream, fontWeight = FontWeight.SemiBold, fontSize = 20.sp,
            modifier = Modifier.semantics { if (!state.isBalanceVisible) contentDescription = "Balance hidden" })
    }
}

@Composable
private fun ProgressBar(summary: BudgetSummary, light: Boolean = false) {
    val progress by animateFloatAsState(summary.progress, label = "Budget progress")
    Box(Modifier.fillMaxWidth().height(13.dp).clip(CircleShape)
        .background(if (light) Color(0xFFC9DACF) else Color(0xFF3B6557))
        .semantics { stateDescription = "${(summary.progress * 100).toInt()} percent of budget used" }) {
        Box(Modifier.fillMaxWidth(progress).fillMaxHeight().clip(CircleShape)
            .background(if (summary.remainingCents < 0) Color(0xFFCB795A) else if (light) Color(0xFF14785B) else Mint))
    }
}

@Composable
private fun MusicHero(summary: BudgetSummary, open: () -> Unit) {
    Surface(color = ForestLight, shape = RoundedCornerShape(26.dp), onClick = open) {
        Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("♫", color = Gold, fontSize = 32.sp)
                Spacer(Modifier.width(10.dp)); Text("Music budget", color = Cream, fontSize = 20.sp, modifier = Modifier.weight(1f))
                Text("›", color = Mint, fontSize = 26.sp)
            }
            val over = summary.remainingCents < 0
            Text("${FinanceRules.money(kotlin.math.abs(summary.remainingCents), true)} ${if (over) "over" else "left"}",
                fontSize = 43.sp, lineHeight = 48.sp, fontWeight = FontWeight.Bold, color = if (over) Gold else Cream)
            ProgressBar(summary)
            Row(Modifier.fillMaxWidth()) {
                Text("${FinanceRules.money(summary.spentCents, true)} spent", color = Mint, modifier = Modifier.weight(1f))
                Text("${FinanceRules.money(summary.limitCents, true)} limit", color = MutedMint)
            }
            Text("This month · View budget", color = MutedMint, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ExpenseRow(expense: Expense, light: Boolean = false, onClick: () -> Unit) {
    val foreground = if (light) Ink else Cream
    val muted = if (light) DetailMuted else MutedMint
    Column(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(45.dp).clip(RoundedCornerShape(14.dp)).background(if (light) PaleGreen else ForestLight),
                contentAlignment = Alignment.Center) { Text(expense.category.symbol, color = if (light) Ink else Gold, fontSize = 25.sp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(expense.name, color = foreground, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                Text("${expense.category.title} · ${if (expense.date == LocalDate.now()) "Today" else expense.date.format(DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH))}",
                    color = muted, fontSize = 13.sp)
            }
            Text(FinanceRules.money(-expense.cents, true), color = foreground, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        }
        HorizontalDivider(color = if (light) PaleGreen else Color(0xFF355C4F))
    }
}

@Composable
private fun SmallBudget(summary: BudgetSummary, open: () -> Unit) {
    Surface(color = Forest, shape = RoundedCornerShape(16.dp), onClick = open) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("${summary.category.symbol}  ${summary.category.title}", color = Cream, modifier = Modifier.weight(1f))
                Text("${FinanceRules.money(kotlin.math.abs(summary.remainingCents), true)} ${if (summary.remainingCents < 0) "over" else "left"}", color = if (summary.remainingCents < 0) Gold else Mint)
            }
            ProgressBar(summary)
        }
    }
}

@Composable
private fun BudgetDetail(state: DashboardUiState, category: ExpenseCategory, onEditBudget: () -> Unit, onEditExpense: (Expense) -> Unit) {
    val summary = state.budget(category)
    val latest = state.expenses.firstOrNull { it.category == category && java.time.YearMonth.from(it.date) == state.month }
    Surface(color = Cream, contentColor = Ink, shape = RoundedCornerShape(26.dp)) {
        Column {
            Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("///  ClearSpend", fontWeight = FontWeight.Bold, fontSize = 22.sp, modifier = Modifier.weight(1f), color = Ink)
                Text("Budget", color = DetailMuted)
            }
            if (category == ExpenseCategory.MUSIC) RecordArtwork()
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(category.title, color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("This month", color = DetailMuted)
                }
                Text("${FinanceRules.money(kotlin.math.abs(summary.remainingCents), true)} ${if (summary.remainingCents < 0) "over budget" else "left"}",
                    fontSize = 34.sp, lineHeight = 39.sp, color = Ink, fontWeight = FontWeight.Bold)
                ProgressBar(summary, light = true)
                Row(Modifier.fillMaxWidth()) {
                    Text("${FinanceRules.money(summary.spentCents, true)} spent", color = Ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text("${FinanceRules.money(summary.limitCents, true)} limit", color = DetailMuted)
                }
                HorizontalDivider(color = PaleGreen)
                if (latest != null) ExpenseRow(latest, light = true) { onEditExpense(latest) }
                Row(Modifier.fillMaxWidth()) {
                    Text("Account balance", color = DetailMuted, modifier = Modifier.weight(1f))
                    Text(if (state.isBalanceVisible) FinanceRules.money(state.balanceCents) else "••••••", color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { if (!state.isBalanceVisible) contentDescription = "Balance hidden" })
                }
                OutlinedButton(onClick = onEditBudget, enabled = !state.isBusy, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink)) { Text("Edit monthly limit") }
            }
        }
    }
}

/** Native vector interpretation of the record in the README, not a copied screenshot. */
@Composable
private fun RecordArtwork() {
    Canvas(Modifier.fillMaxWidth().height(156.dp).clipToBounds()) {
        drawRect(Brush.linearGradient(listOf(ForestDeep, Color(0xFF2D7054))))
        val c = Offset(size.width * .73f, size.height * .57f)
        val r = size.height * .74f
        drawCircle(Brush.radialGradient(listOf(Color(0xFF35332F), Color(0xFF101210), Color(0xFF050706)), center = c, radius = r), r, c)
        repeat(24) { i -> drawCircle(Color(0xFF72746A).copy(alpha = .22f), r * (.40f + i * .025f), c, style = Stroke(1f)) }
        drawCircle(Brush.linearGradient(listOf(Color(0xFFB88C43), Gold, Color(0xFFC59A58))), r * .34f, c)
        drawCircle(ForestDeep, r * .035f, c)
    }
}

@Composable
private fun ExpenseDialog(expense: Expense?, category: ExpenseCategory, onDismiss: () -> Unit,
                          onSave: (String, ExpenseCategory, Long, LocalDate) -> Unit, onDelete: (() -> Unit)?) {
    var name by rememberSaveable(expense?.id) { mutableStateOf(expense?.name ?: "") }
    var amount by rememberSaveable(expense?.id) { mutableStateOf(expense?.let { FinanceRules.inputAmount(it.cents) } ?: "") }
    var selected by rememberSaveable(expense?.id) { mutableStateOf((expense?.category ?: category).name) }
    var date by rememberSaveable(expense?.id) { mutableStateOf((expense?.date ?: LocalDate.now()).toString()) }
    var menu by remember { mutableStateOf(false) }
    val cents = FinanceRules.parseAmount(amount)
    val parsedDate = runCatching { LocalDate.parse(date) }.getOrNull()?.takeIf { it <= LocalDate.now() }
    val valid = name.isNotBlank() && name.trim().length <= 80 && cents != null && parsedDate != null
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (expense == null) "Add expense" else "Edit expense") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Expense name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), isError = name.length > 80)
                OutlinedTextField(amount, { amount = it }, label = { Text("Amount (€)") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), isError = amount.isNotBlank() && cents == null,
                    supportingText = { Text("Positive amount, up to 2 decimal places") })
                Box {
                    OutlinedButton(onClick = { menu = true }, modifier = Modifier.fillMaxWidth()) { Text("Category: ${ExpenseCategory.valueOf(selected).title}  ▾") }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        ExpenseCategory.entries.forEach { c -> DropdownMenuItem(text = { Text(c.title) }, onClick = { selected = c.name; menu = false }) }
                    }
                }
                OutlinedTextField(date, { date = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), isError = parsedDate == null)
                if (onDelete != null) TextButton(onClick = onDelete) { Text("Delete expense", color = MaterialTheme.colorScheme.error) }
            }
        }, confirmButton = { Button(onClick = { if (cents != null && parsedDate != null) onSave(name, ExpenseCategory.valueOf(selected), cents, parsedDate) }, enabled = valid) { Text("Save expense") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Composable
private fun BudgetDialog(summary: BudgetSummary, onDismiss: () -> Unit, onSave: (Long) -> Unit) {
    var limit by rememberSaveable(summary.category.name) { mutableStateOf(FinanceRules.inputAmount(summary.limitCents)) }
    val cents = FinanceRules.parseAmount(limit)
    AlertDialog(onDismissRequest = onDismiss, title = { Text("${summary.category.title} budget") },
        text = { OutlinedTextField(limit, { limit = it }, label = { Text("Monthly limit (€)") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), isError = cents == null) },
        confirmButton = { Button(onClick = { cents?.let(onSave) }, enabled = cents != null) { Text("Save limit") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}
