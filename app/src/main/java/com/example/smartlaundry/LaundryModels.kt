package com.example.smartlaundry

enum class LaundryStatus {
    QUEUED,
    WASHING,
    DRYING,
    IRONING,    // PERUBAHAN: Tambahan state Setrika
    READY,
    PICKED_UP,
    CANCELLED,
    UNCLAIMED   // PERUBAHAN: Tambahan state untuk order expired
}

data class LaundryOrder(
    val id: Long,
    val customerName: String,
    val serviceType: String,
    val weightKg: Double,
    val status: LaundryStatus,
    val progress: Float,
    val etaMinutes: Int
)

sealed class LaundryUiState {
    data object Idle : LaundryUiState()
    data class Loaded(
        val orders: List<LaundryOrder>,
        val selectedOrderId: Long? = null,
        val message: String = ""
    ) : LaundryUiState()
}

sealed class LaundryEvent {
    data class AddOrder(
        val customerName: String,
        val serviceType: String,
        val weightKg: Double
    ) : LaundryEvent()

    data class SelectOrder(val orderId: Long) : LaundryEvent()
    data class AdvanceStatus(val orderId: Long) : LaundryEvent()
    data class CancelOrder(val orderId: Long) : LaundryEvent()
    data class PickUpOrder(val orderId: Long) : LaundryEvent()
    data class ExpireOrder(val orderId: Long) : LaundryEvent() // PERUBAHAN: Event simulasi lewat 1 bulan
    data object SimulateProgress : LaundryEvent()
}

fun LaundryStatus.nextStatus(serviceType: String): LaundryStatus = when (this) {
    LaundryStatus.QUEUED -> {
        // Jika hanya setrika, langsung ke tahap IRONING
        if (serviceType == "Setrika Saja") LaundryStatus.IRONING else LaundryStatus.WASHING
    }
    LaundryStatus.WASHING -> LaundryStatus.DRYING
    LaundryStatus.DRYING -> {
        // PERUBAHAN: Jika Cuci Kering, langsung READY. Jika tidak, masuk ke IRONING.
        if (serviceType == "Cuci Kering") LaundryStatus.READY else LaundryStatus.IRONING
    }
    LaundryStatus.IRONING -> LaundryStatus.READY
    LaundryStatus.READY -> LaundryStatus.PICKED_UP
    LaundryStatus.PICKED_UP -> LaundryStatus.PICKED_UP
    LaundryStatus.CANCELLED -> LaundryStatus.CANCELLED
    LaundryStatus.UNCLAIMED -> LaundryStatus.UNCLAIMED
}

fun LaundryStatus.label(): String = when (this) {
    LaundryStatus.QUEUED -> "Antri"
    LaundryStatus.WASHING -> "Dicuci"
    LaundryStatus.DRYING -> "Dikeringkan"
    LaundryStatus.IRONING -> "Disetrika"       // PERUBAHAN: Label Setrika
    LaundryStatus.READY -> "Siap Ambil"
    LaundryStatus.PICKED_UP -> "Sudah Diambil"
    LaundryStatus.CANCELLED -> "Dibatalkan"
    LaundryStatus.UNCLAIMED -> "Hangus (Expired)" // PERUBAHAN: Label Unclaimed
}