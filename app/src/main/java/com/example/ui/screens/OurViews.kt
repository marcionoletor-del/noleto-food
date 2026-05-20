package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.*
import com.example.ui.theme.IFoodCharcoal
import com.example.ui.theme.IFoodDarkGray
import com.example.ui.theme.IFoodGold
import com.example.ui.theme.IFoodGray
import com.example.ui.theme.IFoodLightRed
import com.example.ui.theme.IFoodRed
import com.example.ui.viewmodel.DeliveryViewModel
import com.example.ui.viewmodel.Screen
import java.text.SimpleDateFormat
import java.util.*

import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBottomNavigation(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    cartItemCount: Int
) {
    NavigationBar(
        containerColor = MinimalistSearchBg,
        tonalElevation = 0.dp,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        NavigationBarItem(
            selected = currentScreen is Screen.Home,
            onClick = { onNavigate(Screen.Home) },
            icon = {
                Icon(
                    imageVector = if (currentScreen is Screen.Home) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = "Início"
                )
            },
            label = { Text("Início", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MinimalistTextDark,
                selectedTextColor = MinimalistTextDark,
                indicatorColor = MinimalistSelectedPill,
                unselectedIconColor = MinimalistSlate500,
                unselectedTextColor = MinimalistSlate500
            )
        )

        NavigationBarItem(
            selected = currentScreen is Screen.Cart,
            onClick = { onNavigate(Screen.Cart) },
            icon = {
                BadgedBox(badge = {
                    if (cartItemCount > 0) {
                        Badge(containerColor = IFoodRed) {
                            Text(cartItemCount.toString(), color = Color.White)
                        }
                    }
                }) {
                    Icon(
                        imageVector = if (currentScreen is Screen.Cart) Icons.Filled.ShoppingBag else Icons.Outlined.ShoppingBag,
                        contentDescription = "Carrinho"
                    )
                }
            },
            label = { Text("Sacola", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MinimalistTextDark,
                selectedTextColor = MinimalistTextDark,
                indicatorColor = MinimalistSelectedPill,
                unselectedIconColor = MinimalistSlate500,
                unselectedTextColor = MinimalistSlate500
            )
        )

        NavigationBarItem(
            selected = currentScreen is Screen.Orders || currentScreen is Screen.OrderTracking,
            onClick = { onNavigate(Screen.Orders) },
            icon = {
                Icon(
                    imageVector = if (currentScreen is Screen.Orders) Icons.Filled.Assignment else Icons.Outlined.Assignment,
                    contentDescription = "Pedidos"
                )
            },
            label = { Text("Pedidos", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MinimalistTextDark,
                selectedTextColor = MinimalistTextDark,
                indicatorColor = MinimalistSelectedPill,
                unselectedIconColor = MinimalistSlate500,
                unselectedTextColor = MinimalistSlate500
            )
        )

        NavigationBarItem(
            selected = currentScreen is Screen.Profile,
            onClick = { onNavigate(Screen.Profile) },
            icon = {
                Icon(
                    imageVector = if (currentScreen is Screen.Profile) Icons.Filled.Person else Icons.Outlined.Person,
                    contentDescription = "Perfil"
                )
            },
            label = { Text("Perfil", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MinimalistTextDark,
                selectedTextColor = MinimalistTextDark,
                indicatorColor = MinimalistSelectedPill,
                unselectedIconColor = MinimalistSlate500,
                unselectedTextColor = MinimalistSlate500
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: DeliveryViewModel,
    restaurants: List<RestaurantEntity>,
    onNavigate: (Screen) -> Unit
) {
    val address by viewModel.deliveryAddress.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val filterFreeDelivery by viewModel.filterFreeDelivery.collectAsState()
    val filterRatingHigh by viewModel.filterRatingOver45.collectAsState()

    var showAddressDialog by remember { mutableStateOf(false) }
    var addressInput by remember { mutableStateOf("") }

    if (showAddressDialog) {
        AlertDialog(
            onDismissRequest = { showAddressDialog = false },
            title = { Text("Alterar Endereço", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = addressInput,
                    onValueChange = { addressInput = it },
                    placeholder = { Text("Digite o endereço completo...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = IFoodRed
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateAddress(addressInput)
                        showAddressDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IFoodRed)
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddressDialog = false }) {
                    Text("Cancelar", color = IFoodDarkGray)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // Header Address row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                addressInput = address
                                showAddressDialog = true
                            }
                    ) {
                        Text(
                            text = "ENTREGAR EM",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = MinimalistSlate500
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = address,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = MinimalistTextDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Mudar endereço",
                                tint = IFoodRed,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Profile avatar shortcut styled exactly like HTML
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MinimalistSearchBg)
                            .border(1.5.dp, Color.White, CircleShape)
                            .clickable { onNavigate(Screen.Profile) }
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data("https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&h=150&q=80")
                                .crossfade(true)
                                .build(),
                            contentDescription = "Perfil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Clean Minimalism Search capsule styled exactly like HTML
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { 
                        Text(
                            "Busque por item ou loja", 
                            color = MinimalistSlate500,
                            fontSize = 14.sp
                        ) 
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar",
                            tint = MinimalistSlate500,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Limpar busca",
                                    tint = MinimalistSlate500,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_bar"),
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MinimalistSearchBg,
                        unfocusedContainerColor = MinimalistSearchBg,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = MinimalistTextDark,
                        unfocusedTextColor = MinimalistTextDark
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { /* Execute search */ })
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // Hot Promotions Banner Carousel
            item {
                PromotionalBanners()
            }

            // Quick Categories Grid
            item {
                Text(
                    text = "Categorias",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                CategoryGrid(
                    selectedCategory = selectedCategory,
                    onSelect = { viewModel.selectCategory(it) }
                )
            }

            // Filter Row (Sticky-like or regular row)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = filterFreeDelivery,
                        onClick = { viewModel.setFilterFreeDelivery(!filterFreeDelivery) },
                        label = { Text("Entrega Grátis") },
                        leadingIcon = if (filterFreeDelivery) {
                            { Icon(Icons.Default.Check, "Ativo", modifier = Modifier.size(16.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IFoodLightRed,
                            selectedLabelColor = IFoodRed
                        )
                    )

                    FilterChip(
                        selected = filterRatingHigh,
                        onClick = { viewModel.setFilterRatingOver45(!filterRatingHigh) },
                        label = { Text("Famosos (★ 4.5+)") },
                        leadingIcon = if (filterRatingHigh) {
                            { Icon(Icons.Default.Check, "Ativo", modifier = Modifier.size(16.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IFoodLightRed,
                            selectedLabelColor = IFoodRed
                        )
                    )

                    if (selectedCategory != null) {
                        FilterChip(
                            selected = true,
                            onClick = { viewModel.selectCategory(null) },
                            label = { Text("Limpar Filtro: $selectedCategory") },
                            trailingIcon = { Icon(Icons.Default.Close, "Limpar", modifier = Modifier.size(14.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = IFoodLightRed,
                                selectedLabelColor = IFoodRed
                            )
                        )
                    }
                }
            }

            // Restaurant feeds List
            item {
                Text(
                    text = "Restaurantes Disponíveis",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            if (restaurants.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = "Nenhum resultado",
                            tint = IFoodDarkGray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Nenhum restaurante encontrado",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tente alterar os filtros ou pesquisar por outro termo.",
                            fontSize = 14.sp,
                            color = IFoodDarkGray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(restaurants) { restaurant ->
                    RestaurantCardItem(
                        restaurant = restaurant,
                        onOnClick = { onNavigate(Screen.RestaurantDetail(restaurant.id)) },
                        onToggleFavorite = { viewModel.toggleFavorite(restaurant) }
                    )
                }
            }
        }
    }
}

@Composable
fun PromotionalBanners() {
    val banners = listOf(
        Triple("Oferta Relâmpago", "Frete Grátis em toda a categoria burger", Icons.Default.LunchDining),
        Triple("Cupom Ativo", "R$ 10 OFF • cupom DEZOFF em compras de pratos", Icons.Default.LocalOffer),
        Triple("Almoço Especial", "Compre 1 e Leve 2 em lojas selecionadas", Icons.Default.Restaurant)
    )
    
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(banners) { (tag, title, icon) ->
            Box(
                modifier = Modifier
                    .width(310.dp)
                    .height(145.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(IFoodRed, Color(0xFFB01621))
                        )
                    )
                    .padding(16.dp)
            ) {
                // Large styled watermark icon on the background
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier
                        .size(120.dp)
                        .align(Alignment.CenterEnd)
                        .offset(x = 10.dp, y = 15.dp)
                )

                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = tag.uppercase(),
                            color = Color.White.copy(alpha = 0.9f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = title,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            lineHeight = 22.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.width(200.dp)
                        )
                    }

                    // CTA button matching HTML: button class="mt-3 bg-white text-[#EA1D2C] px-4 py-2 rounded-full..."
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color.White)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Aproveitar agora",
                            color = IFoodRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryGrid(selectedCategory: String?, onSelect: (String?) -> Unit) {
    val categories = listOf(
        // Triple(Name, Icon, CategoryFilterKey, Pair(Background, IconTint))
        Quad("Restaurantes", Icons.Default.Restaurant, "Restaurante", Pair(IFoodRed, Color.White)),
        Quad("Mercado", Icons.Default.LocalGroceryStore, "Mercado", Pair(MinimalistEmeraldLight, Color(0xFF111F0E))),
        Quad("Lanches", Icons.Default.LunchDining, "Lanches", Pair(MinimalistWarmGold, MinimalistWarmGoldText)),
        Quad("Pizza", Icons.Default.LocalPizza, "Pizza", Pair(MinimalistPetBlue, MinimalistPetBlueText)),
        Quad("Japonesa", Icons.Default.DinnerDining, "Japonesa", Pair(MinimalistEmeraldLight, Color(0xFF111F0E))),
        Quad("Italiana", Icons.Default.Cookie, "Italiana", Pair(MinimalistWarmGold, MinimalistWarmGoldText)),
        Quad("Doces", Icons.Default.Cake, "Doces", Pair(MinimalistPetBlue, MinimalistPetBlueText))
    )

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(categories) { category ->
            val isSelected = selectedCategory?.equals(category.filterTag, ignoreCase = true) == true
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable {
                        if (isSelected) onSelect(null) else onSelect(category.filterTag)
                    }
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) category.colors.first else category.colors.first.copy(alpha = 0.85f))
                        .then(
                            if (isSelected) {
                                Modifier.border(2.5.dp, MinimalistTextDark, RoundedCornerShape(16.dp))
                            } else {
                                Modifier
                            }
                        )
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = category.name,
                        tint = category.colors.second,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = category.name,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) IFoodRed else MinimalistSlate700
                )
            }
        }
    }
}

// Simple helper class for category presentation
data class Quad<A, B, C, D>(
    val name: A,
    val icon: B,
    val filterTag: C,
    val colors: D
)

@Composable
fun RestaurantCardItem(
    restaurant: RestaurantEntity,
    onOnClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onOnClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF1F5F9))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Elegant image container matching w-14 h-14 bg-slate-100 rounded-xl
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(restaurant.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = restaurant.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MinimalistSearchBg)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = restaurant.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MinimalistTextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Avaliação",
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = restaurant.rating.toString(),
                            color = Color(0xFFD97706),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(2.dp))
                
                Text(
                    text = "${restaurant.category} • ${restaurant.distance} km",
                    color = MinimalistSlate500,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                
                Spacer(modifier = Modifier.height(6.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isFreeDelivery = restaurant.deliveryFee == 0.0
                    Text(
                        text = if (isFreeDelivery) "FRETE GRÁTIS" else "R$ ${String.format(Locale.US, "%.2f", restaurant.deliveryFee)}",
                        color = if (isFreeDelivery) MinimalistEmeraldGreen else MinimalistTextDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFCBD5E1))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = restaurant.deliveryTime,
                        color = MinimalistSlate500,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (restaurant.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favorito",
                    tint = if (restaurant.isFavorite) IFoodRed else MinimalistSlate500,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun RestaurantDetailScreen(
    viewModel: DeliveryViewModel,
    restaurantId: String,
    onNavigate: (Screen) -> Unit,
    onBack: () -> Unit
) {
    val restaurant = remember(restaurantId) { viewModel.getRestaurantById(restaurantId) }
    val menu = remember(restaurantId) { viewModel.getRestaurantMenu(restaurantId) }
    val cart by viewModel.cartItems.collectAsState()

    if (restaurant == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Restaurante não encontrado", fontWeight = FontWeight.Bold)
        }
        return
    }

    var activeTab by remember { mutableStateOf("Mais Pedidos") }
    val tabs = listOf("Mais Pedidos", "Acompanhamentos", "Sobremesas", "Bebidas")

    Scaffold(
        bottomBar = {
            if (cart.isNotEmpty() && cart[0].restaurantId == restaurantId) {
                val subtotal = cart.sumOf { it.productPrice * it.quantity }
                val count = cart.sumOf { it.quantity }
                Surface(
                    onClick = { onNavigate(Screen.Cart) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(16.dp)
                        .background(MaterialTheme.colorScheme.background),
                    color = IFoodRed
                ) {
                    Row(
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    count.toString(),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ver Sacola", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Text(
                            "R$ ${String.format(Locale.US, "%.2f", subtotal)}",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Hero Restaurant Header Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(restaurant.bannerUrl.ifEmpty { restaurant.imageUrl })
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Black.copy(alpha = 0.3f), Color.Black.copy(alpha = 0.7f))
                                )
                            )
                    )
                    // Back button overlay
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                            .align(Alignment.TopStart)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = Color.White
                        )
                    }

                    // Floating Card with Details inside Banner
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = restaurant.name,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = IFoodGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(restaurant.rating.toString(), color = IFoodGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("•", color = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(restaurant.category, color = Color.White, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("•", color = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(restaurant.deliveryTime, color = Color.White, fontSize = 14.sp)
                        }
                    }
                }
            }

            // Tabs indicator
            item {
                ScrollableTabRow(
                    selectedTabIndex = tabs.indexOf(activeTab).coerceAtLeast(0),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = IFoodRed,
                    edgePadding = 16.dp,
                    divider = { HorizontalDivider(thickness = 0.5.dp, color = IFoodGray) }
                ) {
                    tabs.forEach { tab ->
                        Tab(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            text = { Text(tab, fontSize = 14.sp, fontWeight = FontWeight.Bold) },
                            unselectedContentColor = IFoodDarkGray,
                            selectedContentColor = IFoodRed
                        )
                    }
                }
            }

            // Products under active category tab
            val filteredProducts = menu.filter { it.category.equals(activeTab, ignoreCase = true) }
            if (filteredProducts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Nenhum item disponível nesta seção.", color = IFoodDarkGray)
                    }
                }
            } else {
                items(filteredProducts) { item ->
                    ProductItemRow(
                        product = item,
                        onClick = { onNavigate(Screen.ProductDetail(item.id, restaurantId)) }
                    )
                }
            }
        }
    }
}

@Composable
fun ProductItemRow(product: Product, onClick: () -> Unit) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    product.description,
                    color = IFoodDarkGray,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "R$ ${String.format(Locale.US, "%.2f", product.price)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = IFoodCharcoal
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(product.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(0.5.dp, IFoodGray, RoundedCornerShape(8.dp))
            )
        }
        HorizontalDivider(thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp), color = IFoodGray)
    }
}

@Composable
fun ProductDetailScreen(
    viewModel: DeliveryViewModel,
    productId: String,
    restaurantId: String,
    onBack: () -> Unit
) {
    val product = remember(productId, restaurantId) { viewModel.getProduct(restaurantId, productId) }
    val restaurant = remember(restaurantId) { viewModel.getRestaurantById(restaurantId) }

    if (product == null || restaurant == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Produto não encontrado", fontWeight = FontWeight.Bold)
        }
        return
    }

    var quantity by remember { mutableStateOf(1) }

    Scaffold(
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Stepper quantity selector
                    Row(
                        modifier = Modifier
                            .border(1.dp, IFoodGray, RoundedCornerShape(12.dp))
                            .background(IFoodGray, RoundedCornerShape(12.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { if (quantity > 1) quantity-- }) {
                            Icon(Icons.Default.Remove, "Diminuir", tint = IFoodRed)
                        }
                        Text(
                            quantity.toString(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        IconButton(onClick = { quantity++ }) {
                            Icon(Icons.Default.Add, "Aumentar", tint = IFoodRed)
                        }
                    }

                    // Add to Bag Button
                    Button(
                        onClick = {
                            viewModel.addToCart(product, restaurantId, restaurant.name, quantity)
                            onBack()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("add_to_cart_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = IFoodRed),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "Adicionar • R$ ${String.format(Locale.US, "%.2f", product.price * quantity)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Product Hero Image Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(product.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(16.dp)
                        .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                        .align(Alignment.TopStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = Color.White
                    )
                }
            }

            // Info Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Restaurant reference indicator
                Text(
                    text = restaurant.name,
                    color = IFoodRed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = product.name,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = product.description,
                    color = IFoodDarkGray,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(thickness = 0.5.dp, color = IFoodGray)
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Preço Unitário", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = IFoodCharcoal)
                    Text(
                        "R$ ${String.format(Locale.US, "%.2f", product.price)}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = IFoodRed
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: DeliveryViewModel,
    onNavigate: (Screen) -> Unit
) {
    val cart by viewModel.cartItems.collectAsState()
    val appliedCoupon by viewModel.appliedCoupon.collectAsState()

    var showCouponDialog by remember { mutableStateOf(false) }
    var couponInput by remember { mutableStateOf("") }
    var couponError by remember { mutableStateOf(false) }

    val subtotal = cart.sumOf { it.productPrice * it.quantity }
    val deliveryFee = if (cart.isNotEmpty()) {
        when (cart[0].restaurantId) {
            "1" -> 5.90
            "2" -> 0.0
            "3" -> 8.00
            "4" -> 4.50
            "5" -> 3.90
            "6" -> 7.90
            else -> 0.0
        }
    } else 0.0

    val discount = when (appliedCoupon) {
        "DEZOFF" -> 10.00
        "IFOOD5" -> 5.00
        "ENTREGAGRATIS" -> deliveryFee
        else -> 0.0
    }

    val total = (subtotal + deliveryFee - discount).coerceAtLeast(0.0)

    if (showCouponDialog) {
        AlertDialog(
            onDismissRequest = { 
                showCouponDialog = false
                couponError = false
            },
            title = { Text("Adicionar Cupom", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = couponInput,
                        onValueChange = { 
                            couponInput = it
                            couponError = false
                        },
                        placeholder = { Text("Dica: DEZOFF, IFOOD5") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = couponError,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedIndicatorColor = IFoodRed
                        )
                    )
                    if (couponError) {
                        Text(
                            text = "Cupom inválido. Tente DEZOFF ou IFOOD5",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val success = viewModel.applyCoupon(couponInput)
                        if (success) {
                            showCouponDialog = false
                            couponInput = ""
                        } else {
                            couponError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IFoodRed)
                ) {
                    Text("Aplicar")
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showCouponDialog = false
                    couponError = false
                }) {
                    Text("Cancelar", color = IFoodDarkGray)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Minha Sacola", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        if (cart.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.ShoppingBag,
                    contentDescription = "Sacola vazia",
                    tint = IFoodDarkGray,
                    modifier = Modifier.size(80.dp)
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Sua sacola está vazia",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Adicione pratos deliciosos de um de nossos restaurantes para fazer seu pedido sair do papel!",
                    fontSize = 14.sp,
                    color = IFoodDarkGray,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { onNavigate(Screen.Home) },
                    colors = ButtonDefaults.buttonColors(containerColor = IFoodRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Ver Restaurantes", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    // Restaurant Header Line
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = IFoodLightRed)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Storefront, null, tint = IFoodRed)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Fazendo pedido em: ${cart[0].restaurantName}",
                                    fontWeight = FontWeight.Bold,
                                    color = IFoodRed,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    // Cart Items list
                    items(cart) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.productName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "R$ ${String.format(Locale.US, "%.2f", item.productPrice)}",
                                    color = IFoodDarkGray,
                                    fontSize = 13.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // Action Stepper inside Row
                            Row(
                                modifier = Modifier
                                    .border(1.dp, IFoodGray, RoundedCornerShape(8.dp))
                                    .background(IFoodGray, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 2.dp, vertical = 1.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { viewModel.updateCartQuantity(item.id, item.quantity - 1) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (item.quantity == 1) Icons.Default.Delete else Icons.Default.Remove,
                                        contentDescription = "Diminuir",
                                        tint = IFoodRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    item.quantity.toString(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                IconButton(
                                    onClick = { viewModel.updateCartQuantity(item.id, item.quantity + 1) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Add, "Aumentar", tint = IFoodRed, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = IFoodGray)
                    }

                    // Simulated Payment selector Section
                    item {
                        Text(
                            "Forma de Pagamento",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                        )
                        PaymentMethodRow(viewModel)
                    }

                    // Coupons active card trigger
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .clickable { showCouponDialog = true },
                            colors = CardDefaults.cardColors(containerColor = IFoodGray),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocalOffer, null, tint = IFoodRed, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (appliedCoupon != null) "Cupom: $appliedCoupon" else "Aplicar Cupom de Desconto",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (appliedCoupon != null) IFoodRed else IFoodCharcoal
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (appliedCoupon != null) {
                                        TextButton(onClick = { viewModel.removeCoupon() }) {
                                            Text("Remover", color = IFoodDarkGray, fontSize = 12.sp)
                                        }
                                    } else {
                                        Icon(Icons.Default.ChevronRight, null, tint = IFoodDarkGray)
                                    }
                                }
                            }
                        }
                    }

                    // Delivery Fees and total pricing sums
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Subtotal", color = IFoodDarkGray)
                                Text("R$ ${String.format(Locale.US, "%.2f", subtotal)}")
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Taxa de Entrega", color = IFoodDarkGray)
                                Text(if (deliveryFee == 0.0) "Grátis" else "R$ ${String.format(Locale.US, "%.2f", deliveryFee)}")
                            }
                            if (appliedCoupon != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Desconto", color = IFoodRed, fontWeight = FontWeight.Bold)
                                    Text("- R$ ${String.format(Locale.US, "%.2f", discount)}", color = IFoodRed, fontWeight = FontWeight.Bold)
                                }
                            }
                            HorizontalDivider(thickness = 0.5.dp, modifier = Modifier.padding(vertical = 8.dp), color = IFoodGray)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Total", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text(
                                    "R$ ${String.format(Locale.US, "%.2f", total)}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = IFoodCharcoal
                                )
                            }
                        }
                    }
                }

                // Confirm checkout button
                val currentPaymentMethod by viewModel.selectedPaymentMethod.collectAsState()
                Button(
                    onClick = { viewModel.checkout(currentPaymentMethod) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(54.dp)
                        .testTag("checkout_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = IFoodRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "Fazer Pedido • R$ ${String.format(Locale.US, "%.2f", total)}",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun PaymentMethodRow(viewModel: DeliveryViewModel) {
    val selected by viewModel.selectedPaymentMethod.collectAsState()
    val methods = listOf("Pix", "Cartão de Crédito", "Vale Refeição")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        methods.forEach { method ->
            val isSelected = selected == method
            Card(
                modifier = Modifier
                    .clickable { viewModel.selectPaymentMethod(method) }
                    .border(
                        width = 1.dp,
                        color = if (isSelected) IFoodRed else IFoodGray,
                        shape = RoundedCornerShape(10.dp)
                    ),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) IFoodLightRed else MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when (method) {
                            "Pix" -> Icons.Default.QrCode
                            "Cartão de Crédito" -> Icons.Default.CreditCard
                            else -> Icons.Default.MonetizationOn
                        },
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (isSelected) IFoodRed else IFoodDarkGray
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = method,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) IFoodRed else IFoodCharcoal
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    viewModel: DeliveryViewModel,
    onNavigate: (Screen) -> Unit
) {
    val orders by viewModel.allOrders.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Meus Pedidos", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        if (orders.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ReceiptLong,
                    contentDescription = "Sem pedidos",
                    tint = IFoodDarkGray,
                    modifier = Modifier.size(80.dp)
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Nenhum histórico de pedidos",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Ainda não fez nenhum pedido no clone iFood. Escolha uma das lojas parceiras na tela inicial e experimente já!",
                    fontSize = 14.sp,
                    color = IFoodDarkGray,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(orders) { order ->
                    OrderHistoryCardRow(order, onOnClick = {
                        // Succeeded checkout redirects tracking dashboard immediately
                        if (order.status != "Entregue") {
                            onNavigate(Screen.OrderTracking(order.orderId))
                        } else {
                            // Can reorder
                            onNavigate(Screen.RestaurantDetail(order.restaurantId))
                        }
                    })
                }
            }
        }
    }
}

@Composable
fun OrderHistoryCardRow(order: OrderEntity, onOnClick: () -> Unit) {
    val dateString = remember(order.timestamp) {
        val sdf = SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.getDefault())
        sdf.format(Date(order.timestamp))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOnClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, IFoodGray)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(order.restaurantImageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = order.restaurantName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(6.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(order.restaurantName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(dateString, color = IFoodDarkGray, fontSize = 11.sp)
                }

                // Delivery indicator badge
                val badgeColor = when (order.status) {
                    "Entregue" -> Color(0xFFE8F5E9)
                    else -> IFoodLightRed
                }
                val badgeTextColor = when (order.status) {
                    "Entregue" -> Color(0xFF2E7D32)
                    else -> IFoodRed
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        order.status,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = badgeTextColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 0.5.dp, color = IFoodGray)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = order.itemsSummary,
                fontSize = 13.sp,
                color = IFoodCharcoal,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total R$ ${String.format(Locale.US, "%.2f", order.totalValue)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )

                TextButton(
                    onClick = onOnClick,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    val label = if (order.status != "Entregue") "Acompanhar Pedido" else "Refazer Pedido"
                    Text(
                        label,
                        fontWeight = FontWeight.Bold,
                        color = IFoodRed,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        Icons.Default.ChevronRight,
                        null,
                        tint = IFoodRed,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderTrackingScreen(
    viewModel: DeliveryViewModel,
    orderId: String,
    onBack: () -> Unit
) {
    val orders by viewModel.allOrders.collectAsState()
    val order = remember(orders) { orders.find { it.orderId == orderId } }

    if (order == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Pedido não encontrado", fontWeight = FontWeight.Bold)
        }
        return
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Acompanhar Pedido", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Dynamic Custom Map Drawing on Canvas!
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(Color(0xFFE3F2FD))
            ) {
                DeliveryLocationCanvas(order.status)
                
                // Overlay Card with Estimated Delivery info
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Previsão de Entrega", color = IFoodDarkGray, fontSize = 12.sp)
                                val estTime = when (order.status) {
                                    "Confirmado" -> "25 a 35 min"
                                    "Preparando" -> "15 a 25 min"
                                    "A caminho" -> "5 a 15 min"
                                    else -> "Entregue!"
                                }
                                Text(
                                    text = estTime,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = IFoodRed
                                )
                            }
                            Icon(
                                imageVector = if (order.status == "A caminho") Icons.Default.DirectionsBike else Icons.Default.Restaurant,
                                contentDescription = null,
                                tint = IFoodRed,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            // Status Stepper layout
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    "Status do Pedido: ${order.orderId}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = IFoodCharcoal
                )
                Spacer(modifier = Modifier.height(16.dp))

                val steps = listOf(
                    Triple("Confirmado", "O restaurante aceitou seu pedido.", "Confirmado"),
                    Triple("Em Preparação", "O chef está preparando seu alimento.", "Preparando"),
                    Triple("A caminho", "O motoboy retirou seu pedido e está de saída.", "A caminho"),
                    Triple("Entregue", "Bom apetite!", "Entregue")
                )

                val activeIndex = when (order.status) {
                    "Confirmado" -> 0
                    "Preparando" -> 1
                    "A caminho" -> 2
                    "Entregue" -> 3
                    else -> 0
                }

                steps.forEachIndexed { i, step ->
                    val isDone = i <= activeIndex
                    val isActive = i == activeIndex

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Drawing line
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(32.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(if (isDone) IFoodRed else IFoodGray)
                                    .border(
                                        width = 1.dp,
                                        color = if (isActive) IFoodRed else Color.Transparent,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDone) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                }
                            }

                            if (i < steps.size - 1) {
                                val lineColor = if (i < activeIndex) IFoodRed else IFoodGray
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(48.dp)
                                        .background(lineColor)
                                )
                            }
                        }

                        // Text fields of Status
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = step.first,
                                fontWeight = FontWeight.Bold,
                                color = if (isDone) IFoodCharcoal else IFoodDarkGray,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = step.second,
                                color = IFoodDarkGray,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }

                HorizontalDivider(thickness = 0.5.dp, color = IFoodGray, modifier = Modifier.padding(vertical = 12.dp))

                // Detail of active order summary
                Text("Resumo do Pedido", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(order.restaurantName, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    Text("Total R$ ${String.format(Locale.US, "%.2f", order.totalValue)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = IFoodRed)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    order.itemsSummary,
                    fontSize = 12.sp,
                    color = IFoodDarkGray
                )
            }
        }
    }
}

@Composable
fun DeliveryLocationCanvas(status: String) {
    val infiniteTransition = rememberInfiniteTransition()
    
    // Smooth bike movement along a visual path
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        
        // Define winding road points
        val startX = width * 0.15f
        val startY = height * 0.7f
        val cp1X = width * 0.4f
        val cp1Y = height * 0.2f
        val cp2X = width * 0.6f
        val cp2Y = height * 0.8f
        val endX = width * 0.85f
        val endY = height * 0.3f
        
        // Build path
        val roadPath = Path().apply {
            moveTo(startX, startY)
            cubicTo(cp1X, cp1Y, cp2X, cp2Y, endX, endY)
        }
        
        // Draw main backup shadow road
        drawPath(
            path = roadPath,
            color = Color(0xFFB0BEC5),
            style = Stroke(width = 10f, cap = StrokeCap.Round)
        )

        // Draw partially completed path if order progress is ongoing
        val activeSegment = when (status) {
            "Confirmado" -> 0.15f
            "Preparando" -> 0.45f
            "A caminho" -> progress // Dynamic motorbike movement
            "Entregue" -> 1.0f
            else -> 0.1f
        }

        // Segment representation on Canvas
        val pathMeasure = PathMeasure()
        pathMeasure.setPath(roadPath, false)
        val activePath = Path()
        pathMeasure.getSegment(0f, pathMeasure.length * activeSegment, activePath, true)
        
        drawPath(
            path = activePath,
            color = IFoodRed,
            style = Stroke(width = 12f, cap = StrokeCap.Round)
        )

        // Draw Start Pin (Restaurant)
        drawCircle(
            color = Color(0xFFEF5350),
            radius = 20f,
            center = Offset(startX, startY)
        )
        drawCircle(
            color = Color.White,
            radius = 8f,
            center = Offset(startX, startY)
        )

        // Draw End Pin (Customer House)
        drawCircle(
            color = Color(0xFF4CAF50),
            radius = 20f,
            center = Offset(endX, endY)
        )
        drawCircle(
            color = Color.White,
            radius = 8f,
            center = Offset(endX, endY)
        )

        // Draw moving bike indicator pin
        val bikePosition = pathMeasure.getPosition(pathMeasure.length * activeSegment)
        val riderX = bikePosition.x
        val riderY = bikePosition.y

        // Shadow
        drawCircle(
            color = Color.Black.copy(alpha = 0.2f),
            radius = 24f,
            center = Offset(riderX, riderY + 4f)
        )

        // Dynamic Rider Pin Circle
        drawCircle(
            color = IFoodRed,
            radius = 22f,
            center = Offset(riderX, riderY)
        )
        drawCircle(
            color = Color.White,
            radius = 16f,
            center = Offset(riderX, riderY)
        )
        drawCircle(
            color = IFoodRed,
            radius = 10f,
            center = Offset(riderX, riderY)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: DeliveryViewModel,
    onNavigate: (Screen) -> Unit
) {
    val address by viewModel.deliveryAddress.collectAsState()
    val balance by viewModel.walletBalance.collectAsState()
    val favorites by viewModel.favoriteRestaurants.collectAsState()

    var showBalanceDialog by remember { mutableStateOf(false) }
    var balanceInput by remember { mutableStateOf("") }

    if (showBalanceDialog) {
        AlertDialog(
            onDismissRequest = { showBalanceDialog = false },
            title = { Text("Adicionar Saldo Carteira iFood", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = balanceInput,
                    onValueChange = { balanceInput = it },
                    placeholder = { Text("Digite o valor, ex: 50.00") },
                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = IFoodRed
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = balanceInput.toDoubleOrNull() ?: 0.0
                        if (amt > 0) {
                            viewModel.addBalance(amt)
                            showBalanceDialog = false
                            balanceInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IFoodRed)
                ) {
                    Text("Adicionar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBalanceDialog = false }) {
                    Text("Cancelar", color = IFoodDarkGray)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Perfil", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // User Brief Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MinimalistSearchBg)
                            .border(1.5.dp, Color.White, CircleShape)
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data("https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&h=150&q=80")
                                .crossfade(true)
                                .build(),
                            contentDescription = "Perfil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Marcio Noleto", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MinimalistTextDark)
                        Text("marcionoleto@gmail.com", color = MinimalistSlate500, fontSize = 13.sp)
                    }
                }
            }

            // Wallet card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = IFoodCharcoal)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AccountBalanceWallet, null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("iFood Carteira", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                            Text(
                                "R$ ${String.format(Locale.US, "%.2f", balance)}",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { showBalanceDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = IFoodRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Recarregar Carteira", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            // Delivery details summary line items
            item {
                Text("Configurações", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(top = 8.dp))
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(1.dp, RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                ) {
                    ProfileMenuRow("Localização de Entrega", address, Icons.Default.LocationOn) {}
                    HorizontalDivider(thickness = 0.5.dp, color = IFoodGray, modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuRow("Cupons Ativos", "Disponíveis para uso", Icons.Default.LocalOffer) {}
                    HorizontalDivider(thickness = 0.5.dp, color = IFoodGray, modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuRow("Prêmios e Indique", "Ganhe cupons grátis", Icons.Default.CardGiftcard) {}
                }
            }

            // Favorite restaurants Header
            item {
                Text("Meus Favoritos", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(top = 8.dp))
            }

            if (favorites.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Nenhum restaurante favoritado de momento.",
                            color = IFoodDarkGray,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(favorites) { fav ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate(Screen.RestaurantDetail(fav.id)) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.5.dp, IFoodGray)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(fav.imageUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = fav.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(fav.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Star, null, tint = IFoodGold, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(fav.rating.toString(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = IFoodGold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("•  ${fav.category}", fontSize = 11.sp, color = IFoodDarkGray)
                                }
                            }
                            Icon(Icons.Default.ChevronRight, "Abrir", tint = IFoodDarkGray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileMenuRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = IFoodRed, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, color = IFoodDarkGray, fontSize = 12.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = IFoodDarkGray)
    }
}
