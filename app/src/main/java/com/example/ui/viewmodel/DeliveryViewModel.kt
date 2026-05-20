package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class Screen {
    object Home : Screen()
    data class RestaurantDetail(val restaurantId: String) : Screen()
    data class ProductDetail(val productId: String, val restaurantId: String) : Screen()
    object Cart : Screen()
    object Orders : Screen()
    data class OrderTracking(val orderId: String) : Screen()
    object Profile : Screen()
}

class DeliveryViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = DeliveryRepository(
        db.restaurantDao(),
        db.cartItemDao(),
        db.orderDao()
    )

    // Navigation Stack for robust back navigation
    private val _navigationStack = MutableStateFlow<List<Screen>>(listOf(Screen.Home))
    val currentScreen: StateFlow<Screen> = _navigationStack
        .map { it.lastOrNull() ?: Screen.Home }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Screen.Home)

    val navigationHistorySize: StateFlow<Int> = _navigationStack
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    fun navigateTo(screen: Screen) {
        val current = _navigationStack.value.toMutableList()
        // Avoid duplicate consecutive screens
        if (current.lastOrNull() != screen) {
            current.add(screen)
            _navigationStack.value = current
        }
    }

    fun navigateBack(): Boolean {
        val current = _navigationStack.value.toMutableList()
        if (current.size > 1) {
            current.removeAt(current.size - 1)
            _navigationStack.value = current
            return true // Pop succeeded
        }
        return false // Can't pop, at root
    }

    // Active Delivery Address
    private val _deliveryAddress = MutableStateFlow("Ruan das Flores, 123 - Centro")
    val deliveryAddress: StateFlow<String> = _deliveryAddress.asStateFlow()

    fun updateAddress(newAddress: String) {
        if (newAddress.isNotBlank()) {
            _deliveryAddress.value = newAddress
        }
    }

    // Filters & Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _filterFreeDelivery = MutableStateFlow(false)
    val filterFreeDelivery: StateFlow<Boolean> = _filterFreeDelivery.asStateFlow()

    private val _filterRatingOver45 = MutableStateFlow(false)
    val filterRatingOver45: StateFlow<Boolean> = _filterRatingOver45.asStateFlow()

    // Combined filtered restaurants list
    val restaurants: StateFlow<List<RestaurantEntity>> = combine(
        repository.allRestaurants,
        _searchQuery,
        _selectedCategory,
        _filterFreeDelivery,
        _filterRatingOver45
    ) { all, query, category, freeDel, ratingHigh ->
        all.filter { rest ->
            val matchesQuery = query.isBlank() || 
                    rest.name.contains(query, ignoreCase = true) || 
                    rest.category.contains(query, ignoreCase = true)
            
            val matchesCategory = category == null || 
                    rest.category.equals(category, ignoreCase = true)
            
            val matchesFreeDelivery = !freeDel || rest.deliveryFee == 0.0
            
            val matchesRating = !ratingHigh || rest.rating >= 4.5

            matchesQuery && matchesCategory && matchesFreeDelivery && matchesRating
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteRestaurants: StateFlow<List<RestaurantEntity>> = repository.favoriteRestaurants
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItems: StateFlow<List<CartItemEntity>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<OrderEntity>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Coupons
    private val _availableCoupons = MutableStateFlow(listOf("DEZOFF", "ENTREGAGRATIS", "IFOOD5"))
    val availableCoupons: StateFlow<List<String>> = _availableCoupons.asStateFlow()

    private val _appliedCoupon = MutableStateFlow<String?>(null)
    val appliedCoupon: StateFlow<String?> = _appliedCoupon.asStateFlow()

    fun applyCoupon(code: String): Boolean {
        return if (_availableCoupons.value.contains(code.uppercase())) {
            _appliedCoupon.value = code.uppercase()
            true
        } else {
            false
        }
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
    }

    // Current selected item detail helper
    fun getProduct(restaurantId: String, productId: String): Product? {
        return repository.getMenuForRestaurant(restaurantId).find { it.id == productId }
    }

    fun getRestaurantMenu(restaurantId: String): List<Product> {
        return repository.getMenuForRestaurant(restaurantId)
    }

    fun getRestaurantById(restaurantId: String): RestaurantEntity? {
        return restaurants.value.find { it.id == restaurantId }
    }

    // User actions
    fun toggleFavorite(restaurant: RestaurantEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(restaurant.id, restaurant.isFavorite)
        }
    }

    fun addToCart(product: Product, restaurantId: String, restaurantName: String, quantity: Int) {
        viewModelScope.launch {
            repository.addToCart(product, restaurantId, restaurantName, quantity)
        }
    }

    fun updateCartQuantity(itemId: Int, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(itemId, quantity)
        }
    }

    fun removeCartItem(item: CartItemEntity) {
        viewModelScope.launch {
            repository.removeCartItem(item)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    fun checkout(paymentMethod: String) {
        viewModelScope.launch {
            repository.checkout(paymentMethod)
            // Navigate to tracking of the newest order
            val currentOrders = repository.allOrders.first()
            val latest = currentOrders.maxByOrNull { it.timestamp }
            if (latest != null) {
                // Navigate to order history or order tracking
                navigateTo(Screen.OrderTracking(latest.orderId))
            } else {
                navigateTo(Screen.Orders)
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun setFilterFreeDelivery(enabled: Boolean) {
        _filterFreeDelivery.value = enabled
    }

    fun setFilterRatingOver45(enabled: Boolean) {
        _filterRatingOver45.value = enabled
    }

    // Interactive details
    private val _selectedPaymentMethod = MutableStateFlow("Pix")
    val selectedPaymentMethod: StateFlow<String> = _selectedPaymentMethod.asStateFlow()

    fun selectPaymentMethod(method: String) {
        _selectedPaymentMethod.value = method
    }

    // Balance/Cards for Profile screen
    private val _walletBalance = MutableStateFlow(48.50) // R$ 48,50 in iFood Wallet
    val walletBalance: StateFlow<Double> = _walletBalance.asStateFlow()

    fun addBalance(amount: Double) {
        _walletBalance.value += amount
    }
}
