package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "restaurants")
data class RestaurantEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val rating: Double,
    val distance: Double, // in km
    val deliveryFee: Double, // in R$
    val deliveryTime: String, // e.g. "30-40 min"
    val imageUrl: String,
    val isFavorite: Boolean = false,
    val bannerUrl: String = ""
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: String,
    val productName: String,
    val productDescription: String,
    val productPrice: Double,
    val quantity: Int,
    val restaurantId: String,
    val restaurantName: String,
    val imageUrl: String
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val restaurantId: String,
    val restaurantName: String,
    val restaurantImageUrl: String,
    val totalValue: Double,
    val itemsSummary: String, // comma-separated items like "2x Big Mac, 1x Fritas"
    val timestamp: Long,
    val status: String // "Entregue", "Em andamento", "Preparando", "Confirmado"
)
