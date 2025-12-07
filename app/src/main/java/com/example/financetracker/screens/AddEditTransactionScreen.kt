package com.example.financetracker.screens

import android.app.DatePickerDialog
import android.widget.DatePicker
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.financetracker.data.Transaction
import com.example.financetracker.data.TransactionType
import com.example.financetracker.viewmodel.FinanceViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionScreen(navController: NavController, financeViewModel: FinanceViewModel) {
    val transactionId = navController.currentBackStackEntry?.arguments?.getLong("transactionId") ?: -1L
    val isEditMode = transactionId != -1L

    var transaction by remember { mutableStateOf<Transaction?>(null) }

    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var transactionType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var date by remember { mutableStateOf(System.currentTimeMillis()) }

    var descriptionError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf(false) }

    val isFormValid by derivedStateOf {
        description.isNotBlank() && amount.isNotBlank() && selectedCategoryId != null
    }

    if (isEditMode) {
        LaunchedEffect(transactionId) {
            transaction = financeViewModel.allTransactions.value.find { it.id == transactionId }
            transaction?.let {
                amount = it.amount.toString()
                description = it.description
                transactionType = it.type
                selectedCategoryId = it.categoryId
                date = it.date
            }
        }
    }

    LaunchedEffect(transactionType) {
        selectedCategoryId = null
    }

    val categories by financeViewModel.categories.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    fun saveTransaction() {
        descriptionError = if (description.isBlank()) "Description cannot be empty" else null
        amountError = if (amount.isBlank()) "Amount cannot be empty" else null
        categoryError = selectedCategoryId == null

        val amountDouble = amount.toDoubleOrNull()
        if (amountDouble == null || amountDouble <= 0) {
            amountError = "Please enter a valid amount"
        }

        if (descriptionError != null || amountError != null || categoryError) {
            return
        }

        val newTransaction = Transaction(
            id = if (isEditMode) transactionId else 0,
            amount = amountDouble!!,
            description = description,
            type = transactionType,
            categoryId = selectedCategoryId,
            date = date
        )

        coroutineScope.launch {
            if (isEditMode) {
                financeViewModel.updateTransaction(newTransaction)
            } else {
                financeViewModel.insertTransaction(newTransaction)
            }
            navController.popBackStack()
        }
    }

    val calendar = Calendar.getInstance()
    calendar.timeInMillis = date

    val datePickerDialog = DatePickerDialog(
        context,
        { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
            calendar.set(year, month, dayOfMonth)
            date = calendar.timeInMillis
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Transaction" else "Add Transaction") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = { saveTransaction() }) {
                        Text("Save")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Type", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            TransactionTypeToggle(transactionType) { newType -> transactionType = newType }

            Text("Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (categoryError) {
                Text("Please select a category", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories.filter { it.type == transactionType }) { category ->
                    FilterChip(
                        selected = selectedCategoryId == category.id,
                        onClick = { selectedCategoryId = category.id; categoryError = false },
                        label = { Text(category.name) })
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it; descriptionError = null },
                label = { Text("Description") },
                isError = descriptionError != null,
                supportingText = { descriptionError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it; amountError = null },
                label = { Text("Amount") },
                isError = amountError != null,
                supportingText = { amountError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Date", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { datePickerDialog.show() },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text(
                    text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(date)),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { saveTransaction() },
                modifier = Modifier.fillMaxWidth(),
                enabled = isFormValid,
                contentPadding = PaddingValues(16.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Save Transaction")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Transaction")
            }
        }
    }
}

@Composable
fun TransactionTypeToggle(selectedType: TransactionType, onTypeSelected: (TransactionType) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
    ) {
        val expenseSelected = selectedType == TransactionType.EXPENSE
        Surface(
            modifier = Modifier.weight(1f),
            color = if (expenseSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
            contentColor = if (expenseSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
        ) {
            Row(
                modifier = Modifier
                    .clickable { onTypeSelected(TransactionType.EXPENSE) }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (expenseSelected) {
                    Icon(Icons.Default.Check, contentDescription = "Selected")
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text("Expense", textAlign = TextAlign.Center)
            }
        }

        val incomeSelected = selectedType == TransactionType.INCOME
        Surface(
            modifier = Modifier.weight(1f),
            color = if (incomeSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
            contentColor = if (incomeSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
        ) {
            Row(
                modifier = Modifier
                    .clickable { onTypeSelected(TransactionType.INCOME) }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (incomeSelected) {
                    Icon(Icons.Default.Check, contentDescription = "Selected")
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text("Income", textAlign = TextAlign.Center)
            }
        }
    }
}
