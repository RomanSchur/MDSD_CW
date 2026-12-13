package com.example.coursework_23.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.coursework_23.data.local.entity.AddressEntity
import com.example.coursework_23.ui.viewmodel.FoodDeliveryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(viewModel: FoodDeliveryViewModel) {
    val prefs by viewModel.profilePrefs.collectAsState()
    val addresses by viewModel.addresses.collectAsState()
    val syncState by viewModel.syncState.collectAsState()

    var nameInput by remember(prefs.customerName) { mutableStateOf(prefs.customerName) }
    var phoneInput by remember(prefs.customerPhone) { mutableStateOf(prefs.customerPhone) }
    var urlInput by remember(prefs.serverBaseUrl) { mutableStateOf(prefs.serverBaseUrl) }
    var autoSyncInput by remember(prefs.autoSyncEnabled) { mutableStateOf(prefs.autoSyncEnabled) }

    var editingAddress by remember { mutableStateOf<AddressEntity?>(null) }
    var showAddressDialog by remember { mutableStateOf(false) }

    val dateFormatter = remember { SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Text(
                text = "Профіль та синхронізація",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Ідентифікатор пристрою: ${prefs.deviceId}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Синхронізація із сервером Ktor", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Стан сервера: ${syncState.serverHealthText}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = when (syncState.isServerOnline) {
                            true -> MaterialTheme.colorScheme.secondary
                            false -> MaterialTheme.colorScheme.error
                            null -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    if (prefs.lastSyncTimestamp > 0L) {
                        Text(
                            text = "Остання синхронізація: ${dateFormatter.format(Date(prefs.lastSyncTimestamp))}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    syncState.lastSyncMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = viewModel::checkServerHealth,
                            enabled = !syncState.isCheckingHealth,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Filled.HealthAndSafety, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Перевірити", maxLines = 1)
                        }
                        Button(
                            onClick = { viewModel.syncWithServer() },
                            enabled = !syncState.isSyncing,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            if (syncState.isSyncing) {
                                CircularProgressIndicator(strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Filled.CloudSync, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Синхронізація", maxLines = 1)
                            }
                        }
                    }

                    syncState.serverAnalytics?.let { analytics ->
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                        Text("Серверна аналітика замовлень", style = MaterialTheme.typography.titleMedium)
                        Text("Усього замовлень: ${analytics.totalOrders} · Активних: ${analytics.activeOrders} · Доставлено: ${analytics.deliveredOrders}")
                        Text("Загальна сума: ${formatUah(analytics.totalSpentUah)} · Середній чек: ${formatUah(analytics.averageCheckUah)}")
                        Text("Економія за промокодами: ${formatUah(analytics.totalDiscountSavedUah)}")
                        Text(
                            text = "Найпопулярніша страва: ${analytics.topDishName}",
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Адреси доставки", style = MaterialTheme.typography.titleLarge)
                OutlinedButton(
                    onClick = {
                        editingAddress = null
                        showAddressDialog = true
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.AddLocationAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Додати")
                }
            }
        }

        items(addresses, key = { it.id }) { addr ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (addr.isDefault) "${addr.label} — основна" else addr.label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(addr.formatFullAddress(), style = MaterialTheme.typography.bodyMedium)
                        if (addr.comment.isNotBlank()) {
                            Text(
                                text = addr.comment,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row {
                        if (!addr.isDefault) {
                            IconButton(onClick = { viewModel.setDefaultAddress(addr.id) }) {
                                Icon(Icons.Filled.Star, contentDescription = "Зробити основною")
                            }
                        }
                        IconButton(onClick = {
                            editingAddress = addr
                            showAddressDialog = true
                        }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Редагувати")
                        }
                        IconButton(onClick = { viewModel.deleteAddress(addr) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Видалити")
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Налаштування користувача", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Ім'я отримувача") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("Телефон") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("Адреса сервера Ktor") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Автосинхронізація після замовлення", style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = autoSyncInput, onCheckedChange = { autoSyncInput = it })
                    }
                    Button(
                        onClick = {
                            viewModel.saveProfileSettings(nameInput, phoneInput, urlInput, autoSyncInput)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Зберегти налаштування")
                    }
                }
            }
        }
    }

    if (showAddressDialog) {
        AddressEditDialog(
            initial = editingAddress,
            onDismiss = { showAddressDialog = false },
            onSave = { updated ->
                viewModel.saveAddress(updated)
                showAddressDialog = false
            }
        )
    }
}

@Composable
private fun AddressEditDialog(
    initial: AddressEntity?,
    onDismiss: () -> Unit,
    onSave: (AddressEntity) -> Unit
) {
    var label by remember { mutableStateOf(initial?.label ?: "") }
    var street by remember { mutableStateOf(initial?.streetAddress ?: "") }
    var apartment by remember { mutableStateOf(initial?.apartment ?: "") }
    var entrance by remember { mutableStateOf(initial?.entrance ?: "") }
    var comment by remember { mutableStateOf(initial?.comment ?: "") }
    var isDefault by remember { mutableStateOf(initial?.isDefault ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Нова адреса доставки" else "Редагувати адресу") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Назва, наприклад Дім або Офіс") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = street,
                    onValueChange = { street = it },
                    label = { Text("Вулиця та будинок") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = apartment,
                        onValueChange = { apartment = it },
                        label = { Text("Квартира") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = entrance,
                        onValueChange = { entrance = it },
                        label = { Text("Під'їзд") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Коментар кур'єру") },
                    maxLines = 2
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isDefault, onCheckedChange = { isDefault = it })
                    Text("Використовувати як основну")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (label.isNotBlank() && street.isNotBlank()) {
                        onSave(
                            AddressEntity(
                                id = initial?.id ?: 0L,
                                label = label.trim(),
                                streetAddress = street.trim(),
                                apartment = apartment.trim(),
                                entrance = entrance.trim(),
                                comment = comment.trim(),
                                isDefault = isDefault
                            )
                        )
                    }
                }
            ) {
                Text("Зберегти")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Скасувати") }
        }
    )
}
