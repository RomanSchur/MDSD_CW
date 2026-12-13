package com.example.coursework_23.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.coursework_23.data.local.entity.OrderWithItems
import com.example.coursework_23.domain.OrderStatus
import com.example.coursework_23.ui.theme.StatusCancelledColor
import com.example.coursework_23.ui.theme.StatusDeliveredColor
import com.example.coursework_23.ui.theme.StatusDeliveringColor
import com.example.coursework_23.ui.theme.StatusNewColor
import com.example.coursework_23.ui.theme.StatusPreparingColor
import com.example.coursework_23.ui.viewmodel.FoodDeliveryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrdersScreen(
    viewModel: FoodDeliveryViewModel,
    onNavigateToCart: () -> Unit
) {
    val orders by viewModel.orders.collectAsState()
    val stats by viewModel.localStats.collectAsState()
    val statusFilter by viewModel.selectedOrderStatusFilter.collectAsState()

    val filterOptions = listOf(
        "ALL" to "Усі",
        OrderStatus.NEW.code to "Нові",
        OrderStatus.PREPARING.code to "Готуються",
        OrderStatus.DELIVERING.code to "У дорозі",
        OrderStatus.DELIVERED.code to "Доставлено",
        OrderStatus.CANCELLED.code to "Скасовано"
    )

    val filteredOrders = remember(orders, statusFilter) {
        if (statusFilter == "ALL") orders else orders.filter { it.order.status == statusFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Мої замовлення",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatColumn("Усього", stats.totalOrders.toString())
                StatColumn("Активних", stats.activeOrders.toString())
                StatColumn("Витрачено", formatUah(stats.totalSpentUah))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filterOptions) { (code, label) ->
                FilterChip(
                    selected = statusFilter == code,
                    onClick = { viewModel.onOrderStatusFilterSelected(code) },
                    label = { Text(label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredOrders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Замовлень у цій категорії немає",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredOrders, key = { it.order.id }) { orderWithItems ->
                    OrderCard(
                        orderWithItems = orderWithItems,
                        onAdvanceStatus = { viewModel.advanceOrderStatus(orderWithItems.order) },
                        onCancel = { viewModel.cancelOrder(orderWithItems.order) },
                        onReorder = {
                            viewModel.reorderToCart(orderWithItems)
                            onNavigateToCart()
                        },
                        onDelete = { viewModel.deleteOrder(orderWithItems.order.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun OrderCard(
    orderWithItems: OrderWithItems,
    onAdvanceStatus: () -> Unit,
    onCancel: () -> Unit,
    onReorder: () -> Unit,
    onDelete: () -> Unit
) {
    val order = orderWithItems.order
    val status = OrderStatus.fromCode(order.status)
    val badgeColor = when (status) {
        OrderStatus.NEW -> StatusNewColor
        OrderStatus.PREPARING -> StatusPreparingColor
        OrderStatus.DELIVERING -> StatusDeliveringColor
        OrderStatus.DELIVERED -> StatusDeliveredColor
        OrderStatus.CANCELLED -> StatusCancelledColor
    }
    val dateFormatter = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Замовлення №${order.id}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = dateFormatter.format(Date(order.createdAt)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = badgeColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = status.labelUk,
                        color = badgeColor,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Адреса: ${order.deliveryAddressText}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))
            orderWithItems.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${item.dishName} × ${item.quantity}", style = MaterialTheme.typography.bodyMedium)
                    Text(formatUah(item.unitPriceUah * item.quantity), style = MaterialTheme.typography.bodyMedium)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (order.promoCode != null) "Промокод: ${order.promoCode}" else "Час доставки: ${order.estimatedMinutes} хв",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatUah(order.totalUah),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val nextStatus = status.nextActiveStatus()
                if (nextStatus != null) {
                    Button(
                        onClick = onAdvanceStatus,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Етап: ${nextStatus.labelUk}")
                    }
                } else {
                    OutlinedButton(
                        onClick = onReorder,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Повторити")
                    }
                }

                if (status.canBeCancelled()) {
                    OutlinedButton(
                        onClick = onCancel,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Скасувати")
                    }
                } else if (status == OrderStatus.CANCELLED) {
                    TextButton(onClick = onDelete) {
                        Text("Видалити", color = Color(0xFFC62828))
                    }
                }
            }
        }
    }
}
