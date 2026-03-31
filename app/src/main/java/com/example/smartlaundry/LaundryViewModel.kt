package com.example.smartlaundry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LaundryViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<LaundryUiState>(
        LaundryUiState.Loaded(
            orders = listOf(
                LaundryOrder(1, "Alya", "Cuci Kering", 3.0, LaundryStatus.QUEUED, 0.1f, 90),
                LaundryOrder(2, "Bima", "Cuci Setrika", 4.5, LaundryStatus.WASHING, 0.4f, 60),
                LaundryOrder(3, "Citra", "Express", 2.0, LaundryStatus.DRYING, 0.75f, 25)
            ),
            message = "Selamat datang di SmartLaundry"
        )
    )
    val uiState: StateFlow<LaundryUiState> = _uiState.asStateFlow()

    private var nextId = 4L
    private var simulatorJob: Job? = null

    init {
        startAutoSimulation()
    }

    fun onEvent(event: LaundryEvent) {
        when (event) {
            is LaundryEvent.AddOrder -> addOrder(event.customerName, event.serviceType, event.weightKg)
            is LaundryEvent.SelectOrder -> selectOrder(event.orderId)
            is LaundryEvent.AdvanceStatus -> advanceStatus(event.orderId)
            is LaundryEvent.CancelOrder -> cancelOrder(event.orderId)
            is LaundryEvent.PickUpOrder -> pickUpOrder(event.orderId)
            is LaundryEvent.ExpireOrder -> expireOrder(event.orderId) // PERUBAHAN: Handle event expired
            LaundryEvent.SimulateProgress -> simulateProgress()
        }
    }

    // ... (Fungsi addOrder & selectOrder tetap sama)
    private fun addOrder(customerName: String, serviceType: String, weightKg: Double) {
        val current = _uiState.value as? LaundryUiState.Loaded ?: return
        if (customerName.isBlank() || serviceType.isBlank() || weightKg <= 0.0) return

        val newOrder = LaundryOrder(
            id = nextId++,
            customerName = customerName.trim(),
            serviceType = serviceType.trim(),
            weightKg = weightKg,
            status = LaundryStatus.QUEUED,
            progress = 0f,
            // PERUBAHAN: ETA disesuaikan. Jika Cuci Kering (tanpa setrika), waktu lebih singkat.
            etaMinutes = if (serviceType == "Cuci Kering") 130 else 150
        )

        _uiState.value = current.copy(
            orders = listOf(newOrder) + current.orders,
            selectedOrderId = newOrder.id,
            message = "Order ${newOrder.customerName} berhasil ditambahkan"
        )
    }

    private fun selectOrder(orderId: Long) {
        val current = _uiState.value as? LaundryUiState.Loaded ?: return
        _uiState.value = current.copy(selectedOrderId = orderId, message = "Order #$orderId dipilih")
    }

    private fun advanceStatus(orderId: Long) {
        val current = _uiState.value as? LaundryUiState.Loaded ?: return
        val updated = current.orders.map { order ->
            if (order.id == orderId && order.status !in listOf(LaundryStatus.PICKED_UP, LaundryStatus.CANCELLED, LaundryStatus.UNCLAIMED)) {
                // PERUBAHAN: Passing serviceType ke nextStatus
                val next = order.status.nextStatus(order.serviceType)
                order.copy(
                    status = next,
                    progress = when (next) {
                        LaundryStatus.QUEUED -> 0.1f
                        LaundryStatus.WASHING -> 0.35f
                        LaundryStatus.DRYING -> 0.60f
                        LaundryStatus.IRONING -> 0.85f
                        LaundryStatus.READY -> 1f
                        else -> order.progress
                    },
                    etaMinutes = when (next) {
                        LaundryStatus.QUEUED -> if (order.serviceType == "Cuci Kering") 130 else 150
                        LaundryStatus.WASHING -> 90
                        LaundryStatus.DRYING -> 45
                        LaundryStatus.IRONING -> 20
                        LaundryStatus.READY -> 0
                        else -> order.etaMinutes
                    }
                )
            } else order
        }
        _uiState.value = current.copy(orders = updated, message = "Status order #$orderId diperbarui")
    }

    private fun cancelOrder(orderId: Long) {
        val current = _uiState.value as? LaundryUiState.Loaded ?: return
        val updated = current.orders.map { order ->
            // PERUBAHAN: Membatasi Cancel HANYA saat status QUEUED
            if (order.id == orderId && order.status == LaundryStatus.QUEUED) {
                order.copy(status = LaundryStatus.CANCELLED, etaMinutes = 0, progress = 0f)
            } else order
        }
        _uiState.value = current.copy(orders = updated, message = "Cek: Order #$orderId dibatalkan (jika antri)")
    }

    private fun pickUpOrder(orderId: Long) {
        val current = _uiState.value as? LaundryUiState.Loaded ?: return
        val updated = current.orders.map { order ->
            if (order.id == orderId && order.status == LaundryStatus.READY) {
                order.copy(status = LaundryStatus.PICKED_UP, progress = 1f, etaMinutes = 0)
            } else order
        }
        _uiState.value = current.copy(orders = updated, message = "Laundry order #$orderId sudah diambil")
    }

    // PERUBAHAN: Fungsi baru untuk mengubah order menjadi Unclaimed (Lewat 1 Bulan)
    private fun expireOrder(orderId: Long) {
        val current = _uiState.value as? LaundryUiState.Loaded ?: return
        val updated = current.orders.map { order ->
            if (order.id == orderId && order.status == LaundryStatus.READY) {
                order.copy(status = LaundryStatus.UNCLAIMED, etaMinutes = 0)
            } else order
        }
        _uiState.value = current.copy(orders = updated, message = "Order #$orderId tidak diambil lebih dari 1 bulan (Hangus)")
    }

    private fun simulateProgress() {
        val current = _uiState.value as? LaundryUiState.Loaded ?: return
        val updated = current.orders.map { order ->
            when (order.status) {
                LaundryStatus.QUEUED -> {
                    val p = minOf(0.25f, order.progress + 0.05f)
                    if (p >= 0.25f) {
                        if (order.serviceType == "Setrika Saja") {
                            // Langsung ke Setrika, progress disesuaikan (misal 0.8f)
                            order.copy(status = LaundryStatus.IRONING, progress = 0.8f, etaMinutes = 20)
                        } else {
                            order.copy(status = LaundryStatus.WASHING, progress = 0.3f, etaMinutes = 90)
                        }
                    } else {
                        order.copy(progress = p, etaMinutes = maxOf(80, order.etaMinutes - 5))
                    }
                }
                LaundryStatus.WASHING -> {
                    val p = minOf(0.5f, order.progress + 0.1f)
                    if (p >= 0.5f) order.copy(status = LaundryStatus.DRYING, progress = 0.55f, etaMinutes = 45)
                    else order.copy(progress = p, etaMinutes = maxOf(30, order.etaMinutes - 10))
                }
                LaundryStatus.DRYING -> {
                    val p = minOf(0.8f, order.progress + 0.12f)
                    if (p >= 0.8f) {
                        // PERUBAHAN: Cabang logika saat simulasi selesai mengeringkan
                        if (order.serviceType == "Cuci Kering") {
                            order.copy(status = LaundryStatus.READY, progress = 1f, etaMinutes = 0)
                        } else {
                            order.copy(status = LaundryStatus.IRONING, progress = 0.85f, etaMinutes = 20)
                        }
                    }
                    else order.copy(progress = p, etaMinutes = maxOf(20, order.etaMinutes - 8))
                }
                LaundryStatus.IRONING -> {
                    val p = minOf(1f, order.progress + 0.05f)
                    if (p >= 1f) order.copy(status = LaundryStatus.READY, progress = 1f, etaMinutes = 0)
                    else order.copy(progress = p, etaMinutes = maxOf(5, order.etaMinutes - 5))
                }
                LaundryStatus.READY,
                LaundryStatus.PICKED_UP,
                LaundryStatus.CANCELLED,
                LaundryStatus.UNCLAIMED -> order
            }
        }
        _uiState.value = current.copy(orders = updated, message = "Simulasi progress diperbarui otomatis")
    }

    private fun startAutoSimulation() {
        simulatorJob?.cancel()
        simulatorJob = viewModelScope.launch {
            while (true) {
                delay(5000)
                simulateProgress()
            }
        }
    }

    override fun onCleared() {
        simulatorJob?.cancel()
        super.onCleared()
    }
}