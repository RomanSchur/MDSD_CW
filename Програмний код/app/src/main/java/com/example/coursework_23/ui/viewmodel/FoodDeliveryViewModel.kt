package com.example.coursework_23.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.coursework_23.data.local.AppDatabase
import com.example.coursework_23.data.local.entity.AddressEntity
import com.example.coursework_23.data.local.entity.CartItemWithDish
import com.example.coursework_23.data.local.entity.DishEntity
import com.example.coursework_23.data.local.entity.LocalOrderStats
import com.example.coursework_23.data.local.entity.OrderEntity
import com.example.coursework_23.data.local.entity.OrderWithItems
import com.example.coursework_23.data.prefs.UserPreferences
import com.example.coursework_23.data.prefs.UserProfilePrefs
import com.example.coursework_23.data.remote.dto.ExternalMealDto
import com.example.coursework_23.data.remote.dto.ServerAnalyticsDto
import com.example.coursework_23.data.repository.FoodDeliveryRepository
import com.example.coursework_23.domain.OrderPricingBreakdown
import com.example.coursework_23.domain.OrderPricingCalculator
import com.example.coursework_23.domain.PricingLineItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class DishSortMode(val labelUk: String) {
    POPULAR("За замовчуванням"),
    PRICE_ASC("Дешевші"),
    PRICE_DESC("Дорожчі"),
    FASTEST("Найшвидші")
}

data class DiscoverUiState(
    val query: String = "",
    val selectedCategory: String = "Pasta",
    val meals: List<ExternalMealDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class SyncUiState(
    val isCheckingHealth: Boolean = false,
    val isSyncing: Boolean = false,
    val serverHealthText: String = "Не перевірялось",
    val isServerOnline: Boolean? = null,
    val lastSyncMessage: String? = null,
    val serverAnalytics: ServerAnalyticsDto? = null
)

class FoodDeliveryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FoodDeliveryRepository(
        db = AppDatabase.getInstance(application),
        preferences = UserPreferences(application)
    )

    val dishes: StateFlow<List<DishEntity>> = repository.dishesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val addresses: StateFlow<List<AddressEntity>> = repository.addressesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val cartItems: StateFlow<List<CartItemWithDish>> = repository.cartFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val orders: StateFlow<List<OrderWithItems>> = repository.ordersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val localStats: StateFlow<LocalOrderStats> = repository.orderStatsFlow
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            LocalOrderStats(0, 0, 0.0, 0.0)
        )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Усі")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _onlyFavorites = MutableStateFlow(false)
    val onlyFavorites: StateFlow<Boolean> = _onlyFavorites.asStateFlow()

    private val _sortMode = MutableStateFlow(DishSortMode.POPULAR)
    val sortMode: StateFlow<DishSortMode> = _sortMode.asStateFlow()

    private val _promoInput = MutableStateFlow("")
    val promoInput: StateFlow<String> = _promoInput.asStateFlow()

    private val _selectedOrderStatusFilter = MutableStateFlow("ALL")
    val selectedOrderStatusFilter: StateFlow<String> = _selectedOrderStatusFilter.asStateFlow()

    private val _profilePrefs = MutableStateFlow(repository.loadProfilePrefs())
    val profilePrefs: StateFlow<UserProfilePrefs> = _profilePrefs.asStateFlow()

    private val _discoverState = MutableStateFlow(DiscoverUiState())
    val discoverState: StateFlow<DiscoverUiState> = _discoverState.asStateFlow()

    private val _syncState = MutableStateFlow(SyncUiState())
    val syncState: StateFlow<SyncUiState> = _syncState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val cartPricing: StateFlow<OrderPricingBreakdown> = combine(cartItems, promoInput) { items, promo ->
        OrderPricingCalculator.calculate(
            items = items.map {
                PricingLineItem(
                    unitPriceUah = it.dish.priceUah,
                    quantity = it.cartItem.quantity,
                    prepTimeMin = it.dish.prepTimeMin
                )
            },
            rawPromoCode = promo
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        OrderPricingCalculator.calculate(emptyList(), null)
    )

    val cartBadgeCount: StateFlow<Int> = combine(cartItems) { arr ->
        arr.first().sumOf { it.cartItem.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        loadDiscoverCategory("Pasta")
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun onToggleFavoritesFilter() {
        _onlyFavorites.update { !it }
    }

    fun onSortModeChanged(mode: DishSortMode) {
        _sortMode.value = mode
    }

    fun onPromoInputChanged(code: String) {
        _promoInput.value = code
    }

    fun onOrderStatusFilterSelected(status: String) {
        _selectedOrderStatusFilter.value = status
    }

    fun toggleDishFavorite(dish: DishEntity) {
        viewModelScope.launch {
            repository.toggleDishFavorite(dish)
        }
    }

    fun addCustomDish(
        name: String,
        category: String,
        restaurantName: String,
        description: String,
        priceUah: Double,
        weightGrams: Int,
        prepTimeMin: Int,
        calories: Int
    ) {
        viewModelScope.launch {
            repository.addCustomDish(
                name = name,
                category = category,
                restaurantName = restaurantName,
                description = description,
                priceUah = priceUah,
                weightGrams = weightGrams,
                prepTimeMin = prepTimeMin,
                calories = calories
            )
            _snackbarMessage.value = "Страву «$name» додано до меню"
        }
    }

    fun addToCart(dish: DishEntity) {
        viewModelScope.launch {
            repository.incrementCartDish(dish.id)
            _snackbarMessage.value = "Додано в кошик: ${dish.name}"
        }
    }

    fun incrementCart(dishId: Long) {
        viewModelScope.launch { repository.incrementCartDish(dishId) }
    }

    fun decrementCart(dishId: Long) {
        viewModelScope.launch { repository.decrementCartDish(dishId) }
    }

    fun removeFromCart(dishId: Long) {
        viewModelScope.launch { repository.removeCartDish(dishId) }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
            _promoInput.value = ""
        }
    }

    fun placeOrder(address: AddressEntity) {
        viewModelScope.launch {
            val result = repository.placeOrder(address, _promoInput.value)
            result.onSuccess { orderId ->
                _promoInput.value = ""
                _snackbarMessage.value = "Замовлення №$orderId оформлено успішно"
                if (_profilePrefs.value.autoSyncEnabled) {
                    syncWithServer(silentOnFailure = true)
                }
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Помилка оформлення замовлення"
            }
        }
    }

    fun advanceOrderStatus(order: OrderEntity) {
        viewModelScope.launch {
            val next = repository.advanceOrderStatus(order)
            if (next != null) {
                _snackbarMessage.value = "Замовлення №${order.id} — статус «${next.labelUk}»"
            }
        }
    }

    fun cancelOrder(order: OrderEntity) {
        viewModelScope.launch {
            val ok = repository.cancelOrder(order)
            if (ok) {
                _snackbarMessage.value = "Замовлення №${order.id} скасовано"
            }
        }
    }

    fun deleteOrder(orderId: Long) {
        viewModelScope.launch {
            repository.deleteOrder(orderId)
            _snackbarMessage.value = "Замовлення №$orderId видалено"
        }
    }

    fun reorderToCart(orderWithItems: OrderWithItems) {
        viewModelScope.launch {
            repository.reorderToCart(orderWithItems)
            _snackbarMessage.value = "Страви з замовлення №${orderWithItems.order.id} додано в кошик"
        }
    }

    fun saveAddress(address: AddressEntity) {
        viewModelScope.launch {
            repository.saveAddress(address)
            _snackbarMessage.value = "Адресу «${address.label}» збережено"
        }
    }

    fun setDefaultAddress(addressId: Long) {
        viewModelScope.launch {
            repository.setDefaultAddress(addressId)
            _snackbarMessage.value = "Основну адресу оновлено"
        }
    }

    fun deleteAddress(address: AddressEntity) {
        viewModelScope.launch {
            repository.deleteAddress(address)
            _snackbarMessage.value = "Адресу «${address.label}» видалено"
        }
    }

    fun saveProfileSettings(name: String, phone: String, serverBaseUrl: String, autoSync: Boolean) {
        _profilePrefs.value = repository.saveProfilePrefs(name, phone, serverBaseUrl, autoSync)
        _snackbarMessage.value = "Налаштування профілю збережено"
    }

    fun onDiscoverQueryChanged(query: String) {
        _discoverState.update { it.copy(query = query) }
    }

    fun searchDiscoverMeals() {
        val query = _discoverState.value.query.trim()
        if (query.isEmpty()) {
            loadDiscoverCategory(_discoverState.value.selectedCategory)
            return
        }
        viewModelScope.launch {
            _discoverState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.searchExternalMeals(query)
                .onSuccess { list ->
                    _discoverState.update {
                        it.copy(
                            meals = list,
                            isLoading = false,
                            errorMessage = if (list.isEmpty()) "За запитом «$query» страв не знайдено" else null
                        )
                    }
                }
                .onFailure { err ->
                    _discoverState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Не вдалося завантажити дані TheMealDB: ${err.localizedMessage ?: "перевірте інтернет"}"
                        )
                    }
                }
        }
    }

    fun loadDiscoverCategory(category: String) {
        viewModelScope.launch {
            _discoverState.update {
                it.copy(selectedCategory = category, isLoading = true, errorMessage = null)
            }
            repository.loadExternalMealsByCategory(category)
                .onSuccess { list ->
                    _discoverState.update { it.copy(meals = list, isLoading = false) }
                }
                .onFailure { err ->
                    _discoverState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Помилка з'єднання із TheMealDB: ${err.localizedMessage ?: "немає мережі"}"
                        )
                    }
                }
        }
    }

    fun loadRandomDiscoverMeal() {
        viewModelScope.launch {
            _discoverState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.loadRandomExternalMeal()
                .onSuccess { meal ->
                    _discoverState.update {
                        it.copy(
                            meals = listOfNotNull(meal),
                            isLoading = false,
                            errorMessage = if (meal == null) "Випадкову страву не отримано" else null
                        )
                    }
                }
                .onFailure { err ->
                    _discoverState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Помилка запиту випадкової страви: ${err.localizedMessage ?: "немає мережі"}"
                        )
                    }
                }
        }
    }

    fun importExternalMeal(meal: ExternalMealDto) {
        viewModelScope.launch {
            repository.importExternalMealToMenu(meal)
            _snackbarMessage.value = "Імпортовано до локального меню: ${meal.strMeal}"
        }
    }

    fun checkServerHealth() {
        viewModelScope.launch {
            _syncState.update { it.copy(isCheckingHealth = true) }
            repository.checkServerHealth()
                .onSuccess { health ->
                    _syncState.update {
                        it.copy(
                            isCheckingHealth = false,
                            isServerOnline = health.status == "UP",
                            serverHealthText = "Онлайн — ${health.database}"
                        )
                    }
                }
                .onFailure { err ->
                    _syncState.update {
                        it.copy(
                            isCheckingHealth = false,
                            isServerOnline = false,
                            serverHealthText = "Недоступний — ${err.localizedMessage ?: "помилка з'єднання"}"
                        )
                    }
                }
        }
    }

    fun syncWithServer(silentOnFailure: Boolean = false) {
        viewModelScope.launch {
            _syncState.update { it.copy(isSyncing = true) }
            repository.syncWithServer()
                .onSuccess { (syncResp, analytics) ->
                    _profilePrefs.value = repository.loadProfilePrefs()
                    _syncState.update {
                        it.copy(
                            isSyncing = false,
                            isServerOnline = true,
                            serverHealthText = "Онлайн — SQLite OK",
                            lastSyncMessage = "Синхронізовано: адрес — ${syncResp.syncedAddresses}, страв — ${syncResp.syncedDishes}, замовлень — ${syncResp.syncedOrders}",
                            serverAnalytics = analytics
                        )
                    }
                    if (!silentOnFailure) {
                        _snackbarMessage.value = "Дані успішно синхронізовано із сервером"
                    }
                }
                .onFailure { err ->
                    _syncState.update {
                        it.copy(
                            isSyncing = false,
                            isServerOnline = false,
                            lastSyncMessage = "Помилка синхронізації: ${err.localizedMessage ?: "сервер недоступний"}"
                        )
                    }
                    if (!silentOnFailure) {
                        _snackbarMessage.value = "Не вдалося виконати синхронізацію із сервером"
                    }
                }
        }
    }
}
