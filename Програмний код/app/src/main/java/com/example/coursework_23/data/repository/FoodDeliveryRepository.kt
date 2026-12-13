package com.example.coursework_23.data.repository

import com.example.coursework_23.data.local.AppDatabase
import com.example.coursework_23.data.local.DatabaseSeeder
import com.example.coursework_23.data.local.entity.AddressEntity
import com.example.coursework_23.data.local.entity.CartItemEntity
import com.example.coursework_23.data.local.entity.CartItemWithDish
import com.example.coursework_23.data.local.entity.DishEntity
import com.example.coursework_23.data.local.entity.LocalOrderStats
import com.example.coursework_23.data.local.entity.OrderEntity
import com.example.coursework_23.data.local.entity.OrderItemEntity
import com.example.coursework_23.data.local.entity.OrderWithItems
import com.example.coursework_23.data.prefs.UserPreferences
import com.example.coursework_23.data.prefs.UserProfilePrefs
import com.example.coursework_23.data.remote.MealDbApiService
import com.example.coursework_23.data.remote.RetrofitClient
import com.example.coursework_23.data.remote.dto.ExternalMealDto
import com.example.coursework_23.data.remote.dto.HealthResponseDto
import com.example.coursework_23.data.remote.dto.ServerAnalyticsDto
import com.example.coursework_23.data.remote.dto.SyncAddressPayload
import com.example.coursework_23.data.remote.dto.SyncDishPayload
import com.example.coursework_23.data.remote.dto.SyncOrderItemPayload
import com.example.coursework_23.data.remote.dto.SyncOrderPayload
import com.example.coursework_23.data.remote.dto.SyncRequestPayload
import com.example.coursework_23.data.remote.dto.SyncResponseDto
import com.example.coursework_23.domain.MealMapper
import com.example.coursework_23.domain.OrderPricingCalculator
import com.example.coursework_23.domain.OrderStatus
import com.example.coursework_23.domain.PricingLineItem
import kotlinx.coroutines.flow.Flow

class FoodDeliveryRepository(
    private val db: AppDatabase,
    private val preferences: UserPreferences,
    private val mealDbService: MealDbApiService = RetrofitClient.mealDbService
) {
    val dishesFlow: Flow<List<DishEntity>> = db.dishDao().observeAllDishes()
    val addressesFlow: Flow<List<AddressEntity>> = db.addressDao().observeAllAddresses()
    val cartFlow: Flow<List<CartItemWithDish>> = db.cartDao().observeCartItemsWithDish()
    val ordersFlow: Flow<List<OrderWithItems>> = db.orderDao().observeOrdersWithItems()
    val orderStatsFlow: Flow<LocalOrderStats> = db.orderDao().observeOrderStats()

    suspend fun ensureSeeded() {
        DatabaseSeeder.seedIfEmpty(db)
    }

    fun loadProfilePrefs(): UserProfilePrefs = preferences.load()

    fun saveProfilePrefs(
        name: String,
        phone: String,
        serverBaseUrl: String,
        autoSync: Boolean
    ): UserProfilePrefs = preferences.saveProfile(name, phone, serverBaseUrl, autoSync)

    suspend fun toggleDishFavorite(dish: DishEntity) {
        db.dishDao().setFavorite(dish.id, !dish.isFavorite)
    }

    suspend fun addCustomDish(
        name: String,
        category: String,
        restaurantName: String,
        description: String,
        priceUah: Double,
        weightGrams: Int,
        prepTimeMin: Int,
        calories: Int
    ): Long {
        return db.dishDao().insertDish(
            DishEntity(
                name = name.trim(),
                category = category.trim(),
                restaurantName = restaurantName.trim().ifBlank { "Авторська кухня" },
                description = description.trim().ifBlank { "Власна страва користувача" },
                priceUah = priceUah,
                weightGrams = weightGrams,
                prepTimeMin = prepTimeMin,
                calories = calories
            )
        )
    }

    suspend fun incrementCartDish(dishId: Long) {
        val current = db.cartDao().getCartItem(dishId)
        val nextQty = (current?.quantity ?: 0) + 1
        db.cartDao().upsertCartItem(CartItemEntity(dishId = dishId, quantity = nextQty))
    }

    suspend fun decrementCartDish(dishId: Long) {
        val current = db.cartDao().getCartItem(dishId) ?: return
        if (current.quantity <= 1) {
            db.cartDao().removeCartItem(dishId)
        } else {
            db.cartDao().upsertCartItem(current.copy(quantity = current.quantity - 1))
        }
    }

    suspend fun removeCartDish(dishId: Long) {
        db.cartDao().removeCartItem(dishId)
    }

    suspend fun clearCart() {
        db.cartDao().clearCart()
    }

    suspend fun saveAddress(address: AddressEntity) {
        if (address.id == 0L) {
            val newId = db.addressDao().insertAddress(address)
            if (address.isDefault) {
                db.addressDao().setDefaultAddress(newId)
            }
        } else {
            db.addressDao().updateAddress(address.copy(updatedAt = System.currentTimeMillis()))
            if (address.isDefault) {
                db.addressDao().setDefaultAddress(address.id)
            }
        }
    }

    suspend fun setDefaultAddress(addressId: Long) {
        db.addressDao().setDefaultAddress(addressId)
    }

    suspend fun deleteAddress(address: AddressEntity) {
        db.addressDao().deleteAddress(address)
    }

    suspend fun placeOrder(address: AddressEntity, promoCode: String?): Result<Long> {
        val cartItems = db.cartDao().getCartItemsWithDishOnce()
        if (cartItems.isEmpty()) {
            return Result.failure(IllegalStateException("Кошик порожній"))
        }
        val pricing = OrderPricingCalculator.calculate(
            items = cartItems.map {
                PricingLineItem(
                    unitPriceUah = it.dish.priceUah,
                    quantity = it.cartItem.quantity,
                    prepTimeMin = it.dish.prepTimeMin
                )
            },
            rawPromoCode = promoCode
        )
        val now = System.currentTimeMillis()
        val order = OrderEntity(
            addressId = address.id,
            deliveryAddressText = address.formatFullAddress(),
            status = OrderStatus.NEW.code,
            promoCode = pricing.appliedPromoCode,
            subtotalUah = pricing.subtotalUah,
            discountUah = pricing.discountUah,
            deliveryFeeUah = pricing.deliveryFeeUah,
            totalUah = pricing.totalUah,
            estimatedMinutes = pricing.estimatedMinutes,
            createdAt = now,
            updatedAt = now
        )
        val orderItems = cartItems.map {
            OrderItemEntity(
                orderId = 0L,
                dishId = it.dish.id,
                dishName = it.dish.name,
                unitPriceUah = it.dish.priceUah,
                quantity = it.cartItem.quantity
            )
        }
        val orderId = db.orderDao().createOrderWithItems(order, orderItems)
        db.cartDao().clearCart()
        return Result.success(orderId)
    }

    suspend fun advanceOrderStatus(order: OrderEntity): OrderStatus? {
        val next = OrderStatus.fromCode(order.status).nextActiveStatus() ?: return null
        db.orderDao().updateOrderStatus(order.id, next.code)
        return next
    }

    suspend fun cancelOrder(order: OrderEntity): Boolean {
        val current = OrderStatus.fromCode(order.status)
        if (!current.canBeCancelled()) return false
        db.orderDao().updateOrderStatus(order.id, OrderStatus.CANCELLED.code)
        return true
    }

    suspend fun deleteOrder(orderId: Long) {
        db.orderDao().deleteOrderById(orderId)
    }

    suspend fun reorderToCart(orderWithItems: OrderWithItems) {
        for (item in orderWithItems.items) {
            val dishId = item.dishId ?: continue
            val existing = db.cartDao().getCartItem(dishId)
            val newQty = (existing?.quantity ?: 0) + item.quantity
            db.cartDao().upsertCartItem(CartItemEntity(dishId = dishId, quantity = newQty))
        }
    }

    suspend fun searchExternalMeals(query: String): Result<List<ExternalMealDto>> = runCatching {
        val response = mealDbService.searchMeals(query.trim())
        response.meals.orEmpty().take(12)
    }

    suspend fun loadExternalMealsByCategory(category: String): Result<List<ExternalMealDto>> = runCatching {
        val response = mealDbService.filterByCategory(category)
        response.meals.orEmpty().take(12).map { it.copy(strCategory = category) }
    }

    suspend fun loadRandomExternalMeal(): Result<ExternalMealDto?> = runCatching {
        mealDbService.getRandomMeal().meals?.firstOrNull()
    }

    suspend fun importExternalMealToMenu(meal: ExternalMealDto): Long {
        val localDish = MealMapper.toLocalDish(meal)
        return db.dishDao().insertDish(localDish)
    }

    suspend fun checkServerHealth(): Result<HealthResponseDto> = runCatching {
        val prefs = preferences.load()
        RetrofitClient.createSyncService(prefs.serverBaseUrl).checkHealth()
    }

    suspend fun syncWithServer(): Result<Pair<SyncResponseDto, ServerAnalyticsDto>> = runCatching {
        val prefs = preferences.load()
        val api = RetrofitClient.createSyncService(prefs.serverBaseUrl)
        val addresses = db.addressDao().getAllAddressesOnce().map {
            SyncAddressPayload(
                id = it.id,
                label = it.label,
                streetAddress = it.streetAddress,
                apartment = it.apartment,
                entrance = it.entrance,
                comment = it.comment,
                isDefault = it.isDefault,
                updatedAt = it.updatedAt
            )
        }
        val dishes = db.dishDao().getAllDishesOnce().map {
            SyncDishPayload(
                id = it.id,
                name = it.name,
                category = it.category,
                restaurantName = it.restaurantName,
                description = it.description,
                priceUah = it.priceUah,
                weightGrams = it.weightGrams,
                prepTimeMin = it.prepTimeMin,
                calories = it.calories,
                isFavorite = it.isFavorite,
                isExternalImport = it.isExternalImport,
                updatedAt = it.updatedAt
            )
        }
        val orders = db.orderDao().getOrdersWithItemsOnce().map { ow ->
            SyncOrderPayload(
                id = ow.order.id,
                addressId = ow.order.addressId,
                deliveryAddressText = ow.order.deliveryAddressText,
                status = ow.order.status,
                promoCode = ow.order.promoCode,
                subtotalUah = ow.order.subtotalUah,
                discountUah = ow.order.discountUah,
                deliveryFeeUah = ow.order.deliveryFeeUah,
                totalUah = ow.order.totalUah,
                estimatedMinutes = ow.order.estimatedMinutes,
                createdAt = ow.order.createdAt,
                updatedAt = ow.order.updatedAt,
                items = ow.items.map { item ->
                    SyncOrderItemPayload(
                        id = item.id,
                        orderId = item.orderId,
                        dishId = item.dishId,
                        dishName = item.dishName,
                        unitPriceUah = item.unitPriceUah,
                        quantity = item.quantity
                    )
                }
            )
        }
        val payload = SyncRequestPayload(
            deviceId = prefs.deviceId,
            customerName = prefs.customerName,
            addresses = addresses,
            dishes = dishes,
            orders = orders
        )
        val syncResp = api.syncDevice(payload)
        preferences.updateLastSyncTimestamp(syncResp.serverTimestamp)
        val analytics = api.getAnalytics(prefs.deviceId)
        syncResp to analytics
    }
}
