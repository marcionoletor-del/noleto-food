package com.example.data

data class Product(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val category: String // e.g. "Mais Pedidos", "Acompanhamentos", "Sobremesas", "Bebidas"
)
