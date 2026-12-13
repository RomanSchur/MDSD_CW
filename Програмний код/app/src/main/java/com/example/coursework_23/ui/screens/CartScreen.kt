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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.coursework_23.domain.OrderPricingCalculator
import com.example.coursework_23.ui.viewmodel.FoodDeliveryViewModel

@Composable
fun CartScreen(
    viewModel: FoodDeliveryViewModel,
    onOrderPlaced: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val addresses by viewModel.addresses.collectAsState()
    val promoInput by viewModel.promoInput.collectAsState()
    val pricing by viewModel.cartPricing.collectAsState()

    var selectedAddressId by remember(addresses) {
        mutableStateOf(addresses.firstOrNull { it.isDefault }?.id ?: addresses.firstOrNull()?.id)
    }

    val selectedAddress = addresses.firstOrNull { it.id == selectedAddressId } ?: addresses.firstOrNull()
    val promoValidation = remember(promoInput) { OrderPricingCalculator.validatePromoCode(promoInput) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Кошик",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            if (cartItems.isNotEmpty()) {
                TextButton(onClick = viewModel::clearCart) {
                    Text("Очистити")
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Ваш кошик порожній",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Оберіть страви у вкладці «Меню» або «Ідеї»",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(cartItems, key = { it.cartItem.dishId }) { item ->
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
                                Text(item.dish.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${formatUah(item.dish.priceUah)} за порцію",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { viewModel.decrementCart(item.dish.id) }) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Зменшити")
                                }
                                Text(
                                    text = item.cartItem.quantity.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { viewModel.incrementCart(item.dish.id) }) {
                                    Icon(Icons.Filled.Add, contentDescription = "Збільшити")
                                }
                                IconButton(onClick = { viewModel.removeFromCart(item.dish.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Видалити")
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Промокод", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = promoInput,
                                onValueChange = viewModel::onPromoInputChanged,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                placeholder = { Text("Введіть код, наприклад SMAK10") },
                                supportingText = {
                                    Text(
                                        text = promoValidation.descriptionUk,
                                        color = if (promoValidation.isValid) {
                                            MaterialTheme.colorScheme.secondary
                                        } else {
                                            MaterialTheme.colorScheme.error
                                        }
                                    )
                                }
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf("SMAK10", "WELCOME15", "FREE50")) { code ->
                                    AssistChip(
                                        onClick = { viewModel.onPromoInputChanged(code) },
                                        label = { Text(code) }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Адреса доставки", style = MaterialTheme.typography.titleMedium)
                                TextButton(onClick = onOpenProfile) {
                                    Text("Керувати")
                                }
                            }
                            if (addresses.isEmpty()) {
                                OutlinedButton(onClick = onOpenProfile, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Filled.LocationOn, contentDescription = null)
                                    Text("Додати адресу доставки")
                                }
                            } else {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(addresses, key = { it.id }) { addr ->
                                        FilterChip(
                                            selected = selectedAddress?.id == addr.id,
                                            onClick = { selectedAddressId = addr.id },
                                            label = { Text(addr.label) }
                                        )
                                    }
                                }
                                if (selectedAddress != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = selectedAddress.formatFullAddress(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Розрахунок вартості", style = MaterialTheme.typography.titleMedium)
                            SummaryRow("Сума страв", formatUah(pricing.subtotalUah))
                            if (pricing.discountUah > 0.0) {
                                SummaryRow("Знижка за промокодом", "-${formatUah(pricing.discountUah)}")
                            }
                            SummaryRow(
                                label = "Доставка",
                                value = if (pricing.deliveryFeeUah == 0.0) "Безкоштовно" else formatUah(pricing.deliveryFeeUah)
                            )
                            SummaryRow("Орієнтовний час", "${pricing.estimatedMinutes} хв")
                            if (pricing.freeDeliveryRemainingUah > 0.0 && pricing.deliveryFeeUah > 0.0) {
                                Text(
                                    text = "До безкоштовної доставки залишилось ${formatUah(pricing.freeDeliveryRemainingUah)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "До сплати",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = formatUah(pricing.totalUah),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    if (selectedAddress != null) {
                                        viewModel.placeOrder(selectedAddress)
                                        onOrderPlaced()
                                    }
                                },
                                enabled = selectedAddress != null,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Оформити замовлення")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}
