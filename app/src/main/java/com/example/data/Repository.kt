package com.example.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DeliveryRepository(
    private val restaurantDao: RestaurantDao,
    private val cartItemDao: CartItemDao,
    private val orderDao: OrderDao
) {
    val allRestaurants: Flow<List<RestaurantEntity>> = restaurantDao.getAllRestaurants()
    val favoriteRestaurants: Flow<List<RestaurantEntity>> = restaurantDao.getFavoriteRestaurants()
    val cartItems: Flow<List<CartItemEntity>> = cartItemDao.getCartItems()
    val allOrders: Flow<List<OrderEntity>> = orderDao.getAllOrders()

    init {
        // Seed default restaurants if the database is empty
        CoroutineScope(Dispatchers.IO).launch {
            seedDatabaseIfEmpty()
        }
    }

    private suspend fun seedDatabaseIfEmpty() {
        val currentRestaurants = restaurantDao.getAllRestaurants().first()
        if (currentRestaurants.isEmpty()) {
            val list = listOf(
                RestaurantEntity(
                    id = "1",
                    name = "Burger King - Centro",
                    category = "Lanches",
                    rating = 4.6,
                    distance = 1.4,
                    deliveryFee = 5.90,
                    deliveryTime = "25-35 min",
                    imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=500&auto=format&fit=crop&q=80",
                    bannerUrl = "https://images.unsplash.com/photo-1550547660-d9450f859349?w=800&auto=format&fit=crop&q=80",
                    isFavorite = false
                ),
                RestaurantEntity(
                    id = "2",
                    name = "Pizzaria Bella Italia",
                    category = "Pizza",
                    rating = 4.9,
                    distance = 2.1,
                    deliveryFee = 0.0, // Grátis
                    deliveryTime = "35-45 min",
                    imageUrl = "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=500&auto=format&fit=crop&q=80",
                    bannerUrl = "https://images.unsplash.com/photo-1590947132387-155cc02f3212?w=800&auto=format&fit=crop&q=80",
                    isFavorite = true
                ),
                RestaurantEntity(
                    id = "3",
                    name = "Sushi Sun Premium",
                    category = "Japonesa",
                    rating = 4.8,
                    distance = 3.5,
                    deliveryFee = 8.00,
                    deliveryTime = "40-50 min",
                    imageUrl = "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=500&auto=format&fit=crop&q=80",
                    bannerUrl = "https://images.unsplash.com/photo-1611143669185-af224c5e3252?w=800&auto=format&fit=crop&q=80",
                    isFavorite = false
                ),
                RestaurantEntity(
                    id = "4",
                    name = "Mamma Mia Trattoria",
                    category = "Italiana",
                    rating = 4.7,
                    distance = 1.8,
                    deliveryFee = 4.50,
                    deliveryTime = "30-40 min",
                    imageUrl = "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=500&auto=format&fit=crop&q=80",
                    bannerUrl = "https://images.unsplash.com/photo-1551183053-bf91a1d81141?w=800&auto=format&fit=crop&q=80",
                    isFavorite = false
                ),
                RestaurantEntity(
                    id = "5",
                    name = "Doce Deleite Doceria",
                    category = "Doces",
                    rating = 4.9,
                    distance = 0.9,
                    deliveryFee = 3.90,
                    deliveryTime = "15-25 min",
                    imageUrl = "https://images.unsplash.com/photo-1551024601-bec78aea704b?w=500&auto=format&fit=crop&q=80",
                    bannerUrl = "https://images.unsplash.com/photo-1587314168485-3236d6710814?w=800&auto=format&fit=crop&q=80",
                    isFavorite = false
                ),
                RestaurantEntity(
                    id = "6",
                    name = "Supermercado Express",
                    category = "Mercado",
                    rating = 4.4,
                    distance = 2.8,
                    deliveryFee = 7.90,
                    deliveryTime = "50-60 min",
                    imageUrl = "https://images.unsplash.com/photo-1542838132-92c53300491e?w=500&auto=format&fit=crop&q=80",
                    bannerUrl = "https://images.unsplash.com/photo-1604719312566-8912e9227c6a?w=800&auto=format&fit=crop&q=80",
                    isFavorite = false
                )
            )
            restaurantDao.insertRestaurants(list)
        }
    }

    suspend fun toggleFavorite(restaurantId: String, currentStatus: Boolean) {
        restaurantDao.updateFavoriteStatus(restaurantId, !currentStatus)
    }

    // Menu products (read-only simulated database mapped by restaurant ID)
    fun getMenuForRestaurant(restaurantId: String): List<Product> {
        return when (restaurantId) {
            "1" -> listOf(
                Product("101", "Whopper Duplo", "Dois hambúrgueres de carne grelhada, queijo derretido, tomate, alface e maionese.", 34.90, "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=500&auto=format&fit=crop&q=80", "Mais Pedidos"),
                Product("102", "Cheeseburger Duplo Bacon", "Hambúrguer com fatias crocantes de bacon, cheddar cremoso e pão com gergelim.", 29.90, "https://images.unsplash.com/photo-1553979459-d2229ba7433b?w=500&auto=format&fit=crop&q=80", "Mais Pedidos"),
                Product("103", "Batata Frita Suprema", "Nossa batata frita especial super crocante, com queijo derretido e pedaços de bacon.", 18.90, "https://images.unsplash.com/photo-1573080496219-bb080dd4f877?w=500&auto=format&fit=crop&q=80", "Acompanhamentos"),
                Product("104", "Onion Rings Crocantes", "Anéis de cebola empanados e super crocantes.", 14.90, "https://images.unsplash.com/photo-1639024471283-2bc7b3c6a267?w=500&auto=format&fit=crop&q=80", "Acompanhamentos"),
                Product("105", "Milkshake de Ovomaltine", "Shake cremoso de baunilha batido com creme de Ovomaltine crocante.", 16.50, "https://images.unsplash.com/photo-1579954115545-a95591f28bfc?w=500&auto=format&fit=crop&q=80", "Sobremesas"),
                Product("106", "Coca-Cola Lata", "Lata de refrigerante de 350ml bem gelado.", 6.50, "https://images.unsplash.com/photo-1622483767028-3f66f32aef97?w=500&auto=format&fit=crop&q=80", "Bebidas")
            )
            "2" -> listOf(
                Product("201", "Pizza Calabresa Especial", "Molho de tomate italiano, muçarela, calabresa fatiada selecionada, cebola e orégano.", 44.90, "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=500&auto=format&fit=crop&q=80", "Mais Pedidos"),
                Product("202", "Pizza Margherita Premium", "Muçarela, tomates frescos fatiados, manjericão fresco e azeite extravirgem.", 48.90, "https://images.unsplash.com/photo-1574071318508-1cdbab80d002?w=500&auto=format&fit=crop&q=80", "Mais Pedidos"),
                Product("203", "Pizza Quatro Queijos", "Deliciosa combinação de muçarela, provolone, gorgonzola e catupiry.", 52.90, "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=500&auto=format&fit=crop&q=80", "Pizzas"),
                Product("204", "Focaccia Aromática", "Pão típico italiano temperado com alecrim fresco, sal grosso e azeite.", 19.90, "https://images.unsplash.com/photo-1542528180-a1208c5169a5?w=500&auto=format&fit=crop&q=80", "Acompanhamentos"),
                Product("205", "Pizza de Nutella com Morango", "Pizza doce coberta com creme de avelã Nutella original e morangos frescos fatiados.", 54.90, "https://images.unsplash.com/photo-1534308983496-4fabb1a015ee?w=500&auto=format&fit=crop&q=80", "Sobremesas"),
                Product("206", "Guaraná Antarctica 2L", "Refrigerante Guaraná garrafa de 2 litros ideal para acompanhar sua pizza.", 11.90, "https://images.unsplash.com/photo-1622483767028-3f66f32aef97?w=500&auto=format&fit=crop&q=80", "Bebidas")
            )
            "3" -> listOf(
                Product("301", "Combo Festival 16 Peças", "Uma seleção incrível com 4 sushis de salmão, 4 uramakis filadélfia, 4 hossomakis e 4 hots crocantes.", 59.90, "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=500&auto=format&fit=crop&q=80", "Mais Pedidos"),
                Product("302", "Temaki Salmão Completo", "Cone de alga crocante recheado com salmão fresco batido, cream cheese de alta qualidade e cebolinha.", 24.90, "https://images.unsplash.com/photo-1611143669185-af224c5e3252?w=500&auto=format&fit=crop&q=80", "Mais Pedidos"),
                Product("303", "Hot Roll Salmão (10 unidades)", "Sushis fritos crocantes recheados com salmão e cream cheese, servidos com molho tarê especial.", 22.90, "https://images.unsplash.com/photo-1611143669185-af224c5e3252?w=500&auto=format&fit=crop&q=80", "Pratos Quentes"),
                Product("304", "Yakisoba Clássico de Carne", "Macarrão para yakisoba fresco com carne macia fatiada e mix de legumes ao molho oriental.", 38.00, "https://images.unsplash.com/photo-1541696440984-38585e87a412?w=500&auto=format&fit=crop&q=80", "Pratos Quentes"),
                Product("305", "Banana Flambada com Sorvete", "Banana cozida em calda de caramelo quente, servida com uma bola de sorvete de creme.", 17.90, "https://images.unsplash.com/photo-1551024601-bec78aea704b?w=500&auto=format&fit=crop&q=80", "Sobremesas"),
                Product("306", "Chá Verde Lipton Lata", "Chá verde sabor limão em lata bem gelado.", 7.00, "https://images.unsplash.com/photo-1622483767028-3f66f32aef97?w=500&auto=format&fit=crop&q=80", "Bebidas")
            )
            "4" -> listOf(
                Product("401", "Lasanha Bolonhesa da Mamma", "Lasanha caseira com massa fresca, presunto, queijo muçarela abundante e guisado de carne ao molho marinara.", 42.00, "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=500&auto=format&fit=crop&q=80", "Mais Pedidos"),
                Product("402", "Filé de Frango à Parmegiana", "Peito de frango empanado crocante, com queijo gratinado e molho de tomate fresco, acompanhado de arroz e fritas.", 39.90, "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=500&auto=format&fit=crop&q=80", "Mais Pedidos"),
                Product("403", "Penne Alfredo com Camarão", "Massa penne italiana com camarões grelhados envoltos em creme de leite fresco e parmesão.", 49.90, "https://images.unsplash.com/photo-1645112411341-6c4fd023714a?w=500&auto=format&fit=crop&q=80", "Massas"),
                Product("404", "Nhoque Especial Recheado", "Nhoque de batata macio recheado com queijo muçarela derretida ao molho pesto aromático.", 38.90, "https://images.unsplash.com/photo-1551183053-bf91a1d81141?w=500&auto=format&fit=crop&q=80", "Massas"),
                Product("405", "Panna Cotta com Frutas Vermelhas", "Deliciosa sobremesa de nata gelada com calda caseira de framboesa e morangos.", 14.90, "https://images.unsplash.com/photo-1551024601-bec78aea704b?w=500&auto=format&fit=crop&q=80", "Sobremesas"),
                Product("406", "Vinho Tinto Taça", "Excelente seleção de vinho tinto seco de mesa.", 15.00, "https://images.unsplash.com/photo-1510812431401-41d2bd2722f3?w=500&auto=format&fit=crop&q=80", "Bebidas")
            )
            "5" -> listOf(
                Product("501", "Copo da Felicidade de Morango", "Camadas de creme de Leite Ninho, Nutella pura, raspas de chocolate belga e morangos frescos.", 18.00, "https://images.unsplash.com/photo-1551024601-bec78aea704b?w=500&auto=format&fit=crop&q=80", "Mais Pedidos"),
                Product("502", "Bolo Red Velvet Fatia", "Massa de cacau aveludada, recheada com frosting à base de cream cheese suave.", 15.00, "https://images.unsplash.com/photo-1587314168485-3236d6710814?w=500&auto=format&fit=crop&q=80", "Mais Pedidos"),
                Product("503", "Caixa Gourmet Com 6 Brigadeiros", "Sempre frescos, confeccionados com o melhor chocolate belga e confeitos variados.", 12.00, "https://images.unsplash.com/photo-1551024601-bec78aea704b?w=500&auto=format&fit=crop&q=80", "Mini Doces"),
                Product("504", "Torta de Limão Desconstruída", "Fatia cremosa de torta de limão com base amanteigada crocante e merengue tostado.", 13.90, "https://images.unsplash.com/photo-1519869325930-281384150729?w=500&auto=format&fit=crop&q=80", "Fatias"),
                Product("505", "Chocolate Quente Cremoso", "Preparado com pedaços de chocolate meio amargo derretidos e leite integral.", 9.50, "https://images.unsplash.com/photo-1544787219-7f47ccb76574?w=500&auto=format&fit=crop&q=80", "Bebidas Quentes"),
                Product("506", "Espresso Carioca", "Café espresso forte curto, tirado na hora.", 6.00, "https://images.unsplash.com/photo-1510972527409-cef190317417?w=500&auto=format&fit=crop&q=80", "Bebidas Quentes")
            )
            "6" -> listOf(
                Product("601", "Chocolate Nestle Especialidades", "Caixa clássica de bombons sortidos Nestlé 250g.", 11.90, "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=500&auto=format&fit=crop&q=80", "Mais Pedidos"),
                Product("602", "Pão de Forma Integral Wickbold", "Para sanduíches saudáveis com sementes e grãos selecionados.", 7.50, "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=500&auto=format&fit=crop&q=80", "Mais Pedidos"),
                Product("603", "Leite Integral Piracanjuba 1L", "Caixa de leite UHT integral nutritivo para a família.", 5.90, "https://images.unsplash.com/photo-1563636619-e9143da7973b?w=500&auto=format&fit=crop&q=80", "Mercearia"),
                Product("604", "Café Melitta Vácuo 500g", "Pó de café torrado e moído extra forte tradicional em embalagem de vácuo.", 16.90, "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=500&auto=format&fit=crop&q=80", "Mercearia"),
                Product("605", "Refrigerante Fanta Laranja 2L", "Garrafa de 2 litros gelada de refrigerante sabor laranja com suco natural.", 9.90, "https://images.unsplash.com/photo-1622483767028-3f66f32aef97?w=500&auto=format&fit=crop&q=80", "Bebidas"),
                Product("606", "Amaciante Downy Brisa Verão 1L", "Frasco concentrado com perfume de longa duração.", 15.90, "https://images.unsplash.com/photo-1563453392-227e2a9bba9a?w=500&auto=format&fit=crop&q=80", "Limpeza")
            )
            else -> emptyList()
        }
    }

    // Shopping Cart logic
    suspend fun addToCart(
        product: Product,
        restaurantId: String,
        restaurantName: String,
        quantity: Int
    ) = withContext(Dispatchers.IO) {
        val currentCart = cartItemDao.getCartItems().first()
        // Check if item is from a different restaurant - if so, clear first! Just like iFood prompts
        if (currentCart.isNotEmpty() && currentCart[0].restaurantId != restaurantId) {
            cartItemDao.clearCart()
        }

        // Check if item exists
        val existingItem = currentCart.find { it.productId == product.id }
        if (existingItem != null) {
            val updated = existingItem.copy(quantity = existingItem.quantity + quantity)
            cartItemDao.updateCartItem(updated)
        } else {
            val newItem = CartItemEntity(
                productId = product.id,
                productName = product.name,
                productDescription = product.description,
                productPrice = product.price,
                quantity = quantity,
                restaurantId = restaurantId,
                restaurantName = restaurantName,
                imageUrl = product.imageUrl
            )
            cartItemDao.insertCartItem(newItem)
        }
    }

    suspend fun updateCartQuantity(itemId: Int, quantity: Int) = withContext(Dispatchers.IO) {
        if (quantity <= 0) {
            cartItemDao.deleteCartItemById(itemId)
        } else {
            val currentItems = cartItemDao.getCartItems().first()
            val item = currentItems.find { it.id == itemId }
            if (item != null) {
                cartItemDao.updateCartItem(item.copy(quantity = quantity))
            }
        }
    }

    suspend fun removeCartItem(item: CartItemEntity) = withContext(Dispatchers.IO) {
        cartItemDao.deleteCartItem(item)
    }

    suspend fun checkout(paymentMethod: String) = withContext(Dispatchers.IO) {
        val cart = cartItemDao.getCartItems().first()
        if (cart.isNotEmpty()) {
            val restaurantId = cart[0].restaurantId
            val restaurantName = cart[0].restaurantName
            val restaurantImageUrl = when (restaurantId) {
                "1" -> "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=500&auto=format&fit=crop&q=80"
                "2" -> "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=500&auto=format&fit=crop&q=80"
                "3" -> "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=500&auto=format&fit=crop&q=80"
                "4" -> "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=500&auto=format&fit=crop&q=80"
                "5" -> "https://images.unsplash.com/photo-1551024601-bec78aea704b?w=500&auto=format&fit=crop&q=80"
                "6" -> "https://images.unsplash.com/photo-1542838132-92c53300491e?w=500&auto=format&fit=crop&q=80"
                else -> ""
            }

            val deliveryFee = when (restaurantId) {
                "1" -> 5.90
                "2" -> 0.0
                "3" -> 8.00
                "4" -> 4.50
                "5" -> 3.90
                "6" -> 7.90
                else -> 0.0
            }

            val subtotal = cart.sumOf { it.productPrice * it.quantity }
            val total = subtotal + deliveryFee

            val summary = cart.joinToString(", ") { "${it.quantity}x ${it.productName}" }
            val orderId = "#" + (1000..9999).random().toString()

            val newOrder = OrderEntity(
                orderId = orderId,
                restaurantId = restaurantId,
                restaurantName = restaurantName,
                restaurantImageUrl = restaurantImageUrl,
                totalValue = total,
                itemsSummary = summary,
                timestamp = System.currentTimeMillis(),
                status = "Confirmado"
            )

            orderDao.insertOrder(newOrder)
            cartItemDao.clearCart()

            // Simulation of delivery progress!
            simulateOrderStatusUpdates(orderId)
        }
    }

    private fun simulateOrderStatusUpdates(orderId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            // Em 10 segundos: muda para "Preparando"
            kotlinx.coroutines.delay(10_000)
            orderDao.updateOrderStatus(orderId, "Preparando")

            // Em mais 15 segundos: muda para "Saiu para entrega"
            kotlinx.coroutines.delay(15_000)
            orderDao.updateOrderStatus(orderId, "A caminho")

            // Em mais 20 segundos: muda para "Entregue"
            kotlinx.coroutines.delay(20_000)
            orderDao.updateOrderStatus(orderId, "Entregue")
        }
    }

    suspend fun clearCart() = withContext(Dispatchers.IO) {
        cartItemDao.clearCart()
    }
}
