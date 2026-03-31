package com.example.smartlaundry.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartlaundry.LaundryEvent
import com.example.smartlaundry.LaundryOrder
import com.example.smartlaundry.LaundryStatus
import com.example.smartlaundry.LaundryUiState
import com.example.smartlaundry.LaundryViewModel
import com.example.smartlaundry.label
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartLaundryApp(viewModel: LaundryViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("UB-SmartLaundry")
                        Text(
                            "Demo Android Studio untuk PSI",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        when (val state = uiState) {
            is LaundryUiState.Idle -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) { Text("Memuat data...") }
            }
            is LaundryUiState.Loaded -> {
                SmartLaundryContent(
                    state = state,
                    onEvent = viewModel::onEvent,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
fun SmartLaundryContent(
    state: LaundryUiState.Loaded,
    onEvent: (LaundryEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    var customerName by remember { mutableStateOf("") }
    var serviceType by remember { mutableStateOf("Cuci Setrika") }
    var weightText by remember { mutableStateOf("3") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SummaryCard(state)

        AddOrderCard(
            customerName = customerName,
            onCustomerNameChange = { customerName = it },
            serviceType = serviceType,
            onServiceTypeChange = { serviceType = it },
            weightText = weightText,
            onWeightTextChange = { weightText = it },
            onAdd = {
                val weight = weightText.toDoubleOrNull() ?: 0.0
                onEvent(LaundryEvent.AddOrder(customerName, serviceType, weight))
                customerName = ""
                weightText = "3"
            }
        )

        Text(
            text = "Pesan Sistem: ${state.message}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Button(onClick = { onEvent(LaundryEvent.SimulateProgress) }, modifier = Modifier.fillMaxWidth()) {
            Text("Simulasi Progress Sekarang")
        }

        Text("Daftar Order", style = MaterialTheme.typography.titleLarge)

        state.orders.forEach { order ->
            LaundryOrderCard(
                order = order,
                isSelected = state.selectedOrderId == order.id,
                onSelect = { onEvent(LaundryEvent.SelectOrder(order.id)) },
                onAdvance = { onEvent(LaundryEvent.AdvanceStatus(order.id)) },
                onCancel = { onEvent(LaundryEvent.CancelOrder(order.id)) },
                onPickUp = { onEvent(LaundryEvent.PickUpOrder(order.id)) },
                onExpire = { onEvent(LaundryEvent.ExpireOrder(order.id)) } // PERUBAHAN: Inject event expire
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "Konsep PSI yang ditunjukkan: event-driven UI, state transition, pembatasan cancel, dan expired state.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun SummaryCard(state: LaundryUiState.Loaded) {
    val total = state.orders.size
    // PERUBAHAN: Hitung IRONING sebagai active process
    val active = state.orders.count { it.status in listOf(LaundryStatus.QUEUED, LaundryStatus.WASHING, LaundryStatus.DRYING, LaundryStatus.IRONING) }
    val ready = state.orders.count { it.status == LaundryStatus.READY }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SummaryItem("Total", total.toString())
            SummaryItem("Proses", active.toString())
            SummaryItem("Siap", ready.toString())
        }
    }
}

@Composable
fun SummaryItem(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.labelLarge)
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class) // <- Tambahkan baris ini
@Composable
fun AddOrderCard(
    customerName: String,
    onCustomerNameChange: (String) -> Unit,
    serviceType: String,
    onServiceTypeChange: (String) -> Unit,
    weightText: String,
    onWeightTextChange: (String) -> Unit,
    onAdd: () -> Unit
) {
    // State untuk mengontrol terbuka/tertutupnya dropdown
    var expanded by remember { mutableStateOf(false) }
    // SmartLaundryApp.kt -> di dalam AddOrderCard
    val serviceOptions = listOf("Cuci Kering", "Cuci Kering Setrika", "Setrika Saja")

    // Pastikan nilai awal sesuai dengan opsi jika kosong
    LaunchedEffect(Unit) {
        if (serviceType.isBlank() || serviceType !in serviceOptions) {
            onServiceTypeChange(serviceOptions[0])
        }
    }

    Card(shape = RoundedCornerShape(20.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Tambah Order Laundry", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = customerName,
                onValueChange = onCustomerNameChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nama pelanggan") }
            )

            // PERUBAHAN: Implementasi Dropdown Menu
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = serviceType,
                    onValueChange = {}, // Read-only, diubah lewat menu
                    readOnly = true,
                    label = { Text("Jenis layanan") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    serviceOptions.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                onServiceTypeChange(selectionOption)
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = weightText,
                onValueChange = onWeightTextChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Berat (kg)") }
            )

            Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) {
                Text("Tambah Order")
            }
        }
    }
}

@Composable
fun LaundryOrderCard(
    order: LaundryOrder,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onAdvance: () -> Unit,
    onCancel: () -> Unit,
    onPickUp: () -> Unit,
    onExpire: () -> Unit // PERUBAHAN: Param baru untuk trigger Expired
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(order.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${order.serviceType} • ${order.weightKg} kg")
                }
                StatusBadge(
                    text = order.status.label(),
                    isDanger = order.status == LaundryStatus.CANCELLED || order.status == LaundryStatus.UNCLAIMED
                )
            }

            LinearProgressIndicator(progress = { order.progress }, modifier = Modifier.fillMaxWidth())
            Text("Estimasi selesai: ${order.etaMinutes} menit")
            Text("ID Order: #${order.id}")

            // Baris Tombol Atas
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onSelect) { Text("Pilih") }
                Button(
                    onClick = onAdvance,
                    // PERUBAHAN: Disable next status kalau sudah diambil, batal, atau hangus
                    enabled = order.status !in listOf(LaundryStatus.PICKED_UP, LaundryStatus.CANCELLED, LaundryStatus.UNCLAIMED)
                ) { Text("Next State") }
            }

            // Baris Tombol Bawah
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPickUp,
                    enabled = order.status == LaundryStatus.READY
                ) { Text("Ambil") }

                Button(
                    onClick = onCancel,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    // PERUBAHAN: Batalkan order HANYA bisa diklik di status QUEUED
                    enabled = order.status == LaundryStatus.QUEUED
                ) { Text("Batalkan") }
            }

            // PERUBAHAN: Tombol khusus presentasi untuk mensimulasikan waktu lewat 1 bulan
            if (order.status == LaundryStatus.READY) {
                OutlinedButton(
                    onClick = onExpire,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Simulasi: Lewat 1 Bulan (Hangus)") }
            }
        }
    }
}

@Composable
fun StatusBadge(text: String, isDanger: Boolean = false) {
    val bgColor = if (isDanger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val contentColor = if (isDanger) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(999.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text = text, color = contentColor, style = MaterialTheme.typography.labelSmall)
    }
}