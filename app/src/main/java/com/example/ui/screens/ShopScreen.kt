package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.CartItemWithProduct
import com.example.data.model.OrderEntity
import com.example.data.model.OrderItemEntity
import com.example.data.model.OrderWithItems
import com.example.data.model.PaymentMethodEntity
import com.example.data.model.ProductEntity
import com.example.data.model.ProfileEntity
import com.example.ui.components.ModernCartIcon
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaDarkBg
import com.example.ui.theme.ArenaSurfaceCard
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberVolt
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(
    products: List<ProductEntity>,
    cartItems: List<CartItemWithProduct>,
    cartCount: Int,
    orders: List<OrderWithItems>,
    currentProfile: ProfileEntity?,
    paymentMethods: List<PaymentMethodEntity>,
    onBack: () -> Unit,
    onAddToCart: (productId: String, qty: Int, uid: String?, zoneId: String?) -> Unit,
    onRemoveFromCart: (cartItemId: String) -> Unit,
    onClearCart: () -> Unit,
    onPlaceOrder: (name: String, phone: String, method: String, txId: String?, uid: String?, zone: String?, addr: String?, items: List<Pair<String, Int>>, onSuccess: (OrderEntity) -> Unit) -> Unit,
    onSaveProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpdateOrderStatus: (orderId: String, orderStatus: String, paymentStatus: String, deliveryStatus: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryIndex by remember { mutableIntStateOf(0) }
    val categories = listOf("All & Featured", "Diamonds & UC", "Gaming Products", "Offers", "My Orders")

    var selectedSort by remember { mutableStateOf("Popular") }
    var showSortMenu by remember { mutableStateOf(false) }

    // Dialog States
    var selectedProductForDetail by remember { mutableStateOf<ProductEntity?>(null) }
    var showCartDialog by remember { mutableStateOf(false) }
    var showCheckoutDialog by remember { mutableStateOf(false) }
    var directBuyProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var selectedOrderForDetail by remember { mutableStateOf<OrderWithItems?>(null) }
    var showAdminShopDialog by remember { mutableStateOf(false) }

    val isAdmin = currentProfile?.role.equals("admin", ignoreCase = true) || currentProfile?.username == "admin"

    // Filter products
    val activeProducts = products.filter { it.status == "Active" }
    val filteredProducts = activeProducts.filter { prod ->
        val matchesCategory = when (selectedCategoryIndex) {
            0 -> true
            1 -> prod.category.contains("Diamonds", ignoreCase = true) || prod.category.contains("UC", ignoreCase = true) || prod.category.contains("Game", ignoreCase = true)
            2 -> prod.category.contains("Gaming Products", ignoreCase = true) || prod.product_type.equals("Physical", ignoreCase = true)
            3 -> (prod.discount_price != null && prod.discount_price < prod.price) || prod.category.contains("Offer", ignoreCase = true)
            else -> true
        }

        val matchesSearch = searchQuery.isBlank() ||
                prod.name.contains(searchQuery, ignoreCase = true) ||
                prod.game.contains(searchQuery, ignoreCase = true) ||
                prod.description.contains(searchQuery, ignoreCase = true)

        matchesCategory && matchesSearch
    }.let { list ->
        when (selectedSort) {
            "Price Low → High" -> list.sortedBy { it.discount_price ?: it.price }
            "Price High → Low" -> list.sortedByDescending { it.discount_price ?: it.price }
            "Newest" -> list.sortedByDescending { it.created_at }
            else -> list.sortedByDescending { it.is_featured }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaDarkBg)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // TOP HEADER
            Surface(
                color = ArenaSurfaceElevated.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, ArenaBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = TextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "GAMEARENA SHOP",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.5.sp
                                    ),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Gaming Products & Digital Essentials",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NeonCyan
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isAdmin) {
                                IconButton(
                                    onClick = { showAdminShopDialog = true },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(Color(0xFF8B5CF6).copy(alpha = 0.2f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AdminPanelSettings,
                                        contentDescription = "Admin Shop",
                                        tint = Color(0xFFA78BFA),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                            }

                            // Shopping Bag with Badge
                            IconButton(
                                onClick = { showCartDialog = true },
                                modifier = Modifier
                                    .size(42.dp)
                                    .shadow(8.dp, CircleShape, spotColor = NeonCyan)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color(0xFF00E5FF).copy(alpha = 0.25f), Color(0xFF0F172A))
                                        ),
                                        CircleShape
                                    )
                                    .border(1.dp, NeonCyan.copy(alpha = 0.5f), CircleShape)
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (cartCount > 0) {
                                            Badge(
                                                containerColor = CyberVolt,
                                                contentColor = Color.Black
                                            ) {
                                                Text(
                                                    text = if (cartCount > 99) "99+" else cartCount.toString(),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    ModernCartIcon(
                                        contentDescription = "Shopping Cart",
                                        tint = NeonCyan,
                                        size = 22.dp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Search Bar & Sort
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search Diamonds, UC, Gear...", fontSize = 13.sp, color = TextMuted) },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                            },
                            trailingIcon = {
                                if (searchQuery.isNotBlank()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted, modifier = Modifier.size(16.dp))
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = ArenaBorder,
                                focusedContainerColor = ArenaDarkBg,
                                unfocusedContainerColor = ArenaDarkBg,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        Surface(
                            onClick = {
                                selectedSort = when (selectedSort) {
                                    "Popular" -> "Price Low → High"
                                    "Price Low → High" -> "Price High → Low"
                                    "Price High → Low" -> "Newest"
                                    else -> "Popular"
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = ArenaDarkBg,
                            border = BorderStroke(1.dp, ArenaBorder),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.FilterList, contentDescription = "Sort", tint = CyberVolt, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = when (selectedSort) {
                                        "Price Low → High" -> "Low-High"
                                        "Price High → Low" -> "High-Low"
                                        "Newest" -> "New"
                                        else -> "Popular"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // CATEGORY TABS
            ScrollableTabRow(
                selectedTabIndex = selectedCategoryIndex,
                containerColor = ArenaDarkBg,
                contentColor = NeonCyan,
                edgePadding = 12.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedCategoryIndex]),
                        color = NeonCyan,
                        height = 3.dp
                    )
                },
                divider = {
                    HorizontalDivider(color = ArenaBorder)
                }
            ) {
                categories.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedCategoryIndex == index,
                        onClick = { selectedCategoryIndex = index },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (selectedCategoryIndex == index) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (selectedCategoryIndex == index) NeonCyan else TextSecondary
                            )
                        }
                    )
                }
            }

            // MAIN CONTENT
            if (selectedCategoryIndex == 4) {
                // MY ORDERS VIEW
                UserOrdersList(
                    orders = orders,
                    onOrderClick = { selectedOrderForDetail = it },
                    modifier = Modifier.weight(1f)
                )
            } else {
                // PRODUCT CATALOG
                if (filteredProducts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ModernCartIcon(
                                contentDescription = null,
                                tint = TextMuted,
                                size = 56.dp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No products found in this category",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Try searching for a different game or product",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        // Hero Feature Banner on First Tab
                        if (selectedCategoryIndex == 0 && searchQuery.isBlank()) {
                            item(span = { GridItemSpan(2) }) {
                                ShopHeroBanner(
                                    onDirectDiamondClick = {
                                        val diamondProd = products.firstOrNull { it.game.contains("Free Fire", ignoreCase = true) }
                                        if (diamondProd != null) {
                                            selectedProductForDetail = diamondProd
                                        }
                                    },
                                    onDirectPubgClick = {
                                        val pubgProd = products.firstOrNull { it.game.contains("PUBG", ignoreCase = true) }
                                        if (pubgProd != null) {
                                            selectedProductForDetail = pubgProd
                                        }
                                    }
                                )
                            }
                        }

                        items(filteredProducts, key = { it.id }) { product ->
                            ProductCard(
                                product = product,
                                onClick = { selectedProductForDetail = product },
                                onAddToCart = {
                                    onAddToCart(product.id, 1, null, null)
                                },
                                onBuyNow = {
                                    directBuyProduct = product
                                    showCheckoutDialog = true
                                }
                            )
                        }

                        // Bottom spacer
                        item(span = { GridItemSpan(2) }) {
                            Spacer(modifier = Modifier.height(60.dp))
                        }
                    }
                }
            }
        }

        // ==========================================
        // DIALOGS & MODALS
        // ==========================================

        // 1. PRODUCT DETAIL DIALOG
        selectedProductForDetail?.let { product ->
            ProductDetailDialog(
                product = product,
                onDismiss = { selectedProductForDetail = null },
                onAddToCart = { qty, uid, zone ->
                    onAddToCart(product.id, qty, uid, zone)
                    selectedProductForDetail = null
                },
                onBuyNow = { uid, zone ->
                    selectedProductForDetail = null
                    directBuyProduct = product
                    showCheckoutDialog = true
                }
            )
        }

        // 2. CART DIALOG
        if (showCartDialog) {
            CartDialog(
                cartItems = cartItems,
                onDismiss = { showCartDialog = false },
                onRemoveItem = onRemoveFromCart,
                onClearCart = onClearCart,
                onProceedCheckout = {
                    showCartDialog = false
                    directBuyProduct = null
                    showCheckoutDialog = true
                }
            )
        }

        // 3. CHECKOUT DIALOG
        if (showCheckoutDialog) {
            val itemsToBuy: List<Pair<ProductEntity, Int>> = if (directBuyProduct != null) {
                listOf(directBuyProduct!! to 1)
            } else {
                cartItems.map { it.product to it.cartItem.quantity }
            }

            CheckoutDialog(
                itemsToBuy = itemsToBuy,
                currentProfile = currentProfile,
                paymentMethods = paymentMethods,
                onDismiss = {
                    showCheckoutDialog = false
                    directBuyProduct = null
                },
                onPlaceOrder = { name, phone, method, txId, uid, zone, addr ->
                    val pairList = itemsToBuy.map { it.first.id to it.second }
                    onPlaceOrder(name, phone, method, txId, uid, zone, addr, pairList) {
                        showCheckoutDialog = false
                        directBuyProduct = null
                        selectedCategoryIndex = 4 // switch to My Orders tab
                    }
                }
            )
        }

        // 4. ORDER DETAIL DIALOG
        selectedOrderForDetail?.let { orderWithItems ->
            OrderDetailDialog(
                orderWithItems = orderWithItems,
                onDismiss = { selectedOrderForDetail = null }
            )
        }

        // 5. ADMIN SHOP DIALOG
        if (showAdminShopDialog && isAdmin) {
            AdminShopManagementDialog(
                products = products,
                orders = orders,
                onDismiss = { showAdminShopDialog = false },
                onSaveProduct = onSaveProduct,
                onDeleteProduct = onDeleteProduct,
                onUpdateOrderStatus = onUpdateOrderStatus
            )
        }
    }
}

// ==========================================
// SHOP PRODUCT CARD
// ==========================================
@Composable
private fun ProductCard(
    product: ProductEntity,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    onBuyNow: () -> Unit
) {
    val sellingPrice = product.discount_price ?: product.price
    val hasDiscount = product.discount_price != null && product.discount_price < product.price
    val discountPercent = if (hasDiscount) {
        (((product.price - sellingPrice) / product.price) * 100).toInt()
    } else 0

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ArenaBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Product Image Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.2f)
                    .background(Color(0xFF0B132B))
            ) {
                ProductThumbnailImage(
                    imageName = product.image_url,
                    game = product.game,
                    modifier = Modifier.fillMaxSize()
                )

                // Discount Badge
                if (hasDiscount && discountPercent > 0) {
                    Surface(
                        shape = RoundedCornerShape(bottomEnd = 10.dp, topStart = 14.dp),
                        color = CyberVolt,
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "-$discountPercent%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            color = Color.Black,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                // Digital / Physical Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.75f),
                    border = BorderStroke(0.5.dp, Color(0xFF334155)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = product.product_type,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (product.product_type == "Digital") NeonCyan else Color(0xFFF59E0B),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 10.sp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                // Game Tag
                Text(
                    text = product.game.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = NeonCyan,
                    fontSize = 10.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Product Name
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.height(38.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Price Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "৳${sellingPrice.toInt()}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = CyberVolt
                    )

                    if (hasDiscount) {
                        Text(
                            text = "৳${product.price.toInt()}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = onAddToCart,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                    ) {
                        Icon(
                            Icons.Default.AddShoppingCart,
                            contentDescription = "Add",
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Button(
                        onClick = onBuyNow,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .weight(1.8f)
                            .height(34.dp)
                    ) {
                        Text(
                            text = "Buy Now",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// HERO BANNER
// ==========================================
@Composable
private fun ShopHeroBanner(
    onDirectDiamondClick: () -> Unit,
    onDirectPubgClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF0F172A), Color(0xFF0B132B), Color(0xFF1E1B4B))
                    )
                )
                .padding(16.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.FlashOn, contentDescription = null, tint = CyberVolt, modifier = Modifier.size(18.dp))
                    Text(
                        text = "INSTANT IN-GAME TOP-UP",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = CyberVolt
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Fast UID Delivery for BD Gamers",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = TextPrimary
                )

                Text(
                    text = "Top-up Free Fire Diamonds & PUBG UC with bKash / Nagad in 5-15 mins.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onDirectDiamondClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.Default.Diamond, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("FF Diamonds", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onDirectPubgClick,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberVolt),
                        border = BorderStroke(1.dp, CyberVolt.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.Default.SportsEsports, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PUBG UC", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// PRODUCT DETAIL DIALOG
// ==========================================
@Composable
private fun ProductDetailDialog(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onAddToCart: (qty: Int, uid: String?, zone: String?) -> Unit,
    onBuyNow: (uid: String?, zone: String?) -> Unit
) {
    var quantity by remember { mutableIntStateOf(1) }
    var inGameUid by remember { mutableStateOf("") }
    var inGameZone by remember { mutableStateOf("") }

    val sellingPrice = product.discount_price ?: product.price
    val isDigital = product.product_type == "Digital"

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp),
            color = ArenaSurfaceElevated,
            border = BorderStroke(1.dp, ArenaBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = product.game.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = NeonCyan
                        )
                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = TextPrimary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = ArenaBorder)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Image banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF0B132B))
                    ) {
                        ProductThumbnailImage(
                            imageName = product.image_url,
                            game = product.game,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Price & Stock Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "৳${sellingPrice.toInt()}",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                                color = CyberVolt
                            )
                            if (product.discount_price != null && product.discount_price < product.price) {
                                Text(
                                    text = "৳${product.price.toInt()}",
                                    style = MaterialTheme.typography.titleMedium.copy(textDecoration = TextDecoration.LineThrough),
                                    color = TextMuted
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = NeonEmerald.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "In Stock (${product.stock})",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = NeonEmerald,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Description
                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    // Delivery Guarantee Box
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ArenaBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Delivery Information",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = product.delivery_info,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }

                    // If Digital product, ask for in-game UID
                    if (isDigital) {
                        Text(
                            text = "Game Player Details (Required for Direct Delivery)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = NeonCyan
                        )

                        OutlinedTextField(
                            value = inGameUid,
                            onValueChange = { inGameUid = it },
                            label = { Text("Player UID / Account ID") },
                            placeholder = { Text("e.g. 1234567890") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = shopFieldColors()
                        )

                        if (product.game.contains("Mobile Legends", ignoreCase = true) || product.game.contains("PUBG", ignoreCase = true)) {
                            OutlinedTextField(
                                value = inGameZone,
                                onValueChange = { inGameZone = it },
                                label = { Text("Zone ID / Server (Optional)") },
                                placeholder = { Text("e.g. 2024") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                colors = shopFieldColors()
                            )
                        }
                    }

                    // Quantity Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Quantity",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = { if (quantity > 1) quantity-- },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(ArenaDarkBg, CircleShape)
                                    .border(1.dp, ArenaBorder, CircleShape)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = TextPrimary, modifier = Modifier.size(16.dp))
                            }

                            Text(
                                text = quantity.toString(),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )

                            IconButton(
                                onClick = { quantity++ },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(ArenaDarkBg, CircleShape)
                                    .border(1.dp, ArenaBorder, CircleShape)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase", tint = TextPrimary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onAddToCart(quantity, inGameUid.ifBlank { null }, inGameZone.ifBlank { null })
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                        border = BorderStroke(1.dp, NeonCyan),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add to Cart", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            onBuyNow(inGameUid.ifBlank { null }, inGameZone.ifBlank { null })
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberVolt,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.FlashOn, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Instant Buy (৳${(sellingPrice * quantity).toInt()})", fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

// ==========================================
// CART DIALOG
// ==========================================
@Composable
private fun CartDialog(
    cartItems: List<CartItemWithProduct>,
    onDismiss: () -> Unit,
    onRemoveItem: (cartItemId: String) -> Unit,
    onClearCart: () -> Unit,
    onProceedCheckout: () -> Unit
) {
    val totalAmount = cartItems.sumOf {
        val price = it.product.discount_price ?: it.product.price
        price * it.cartItem.quantity
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp),
            color = ArenaSurfaceElevated,
            border = BorderStroke(1.dp, ArenaBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ModernCartIcon(contentDescription = null, tint = NeonCyan, size = 22.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Gaming Cart (${cartItems.size})",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }

                    Row {
                        if (cartItems.isNotEmpty()) {
                            IconButton(onClick = onClearCart) {
                                Icon(Icons.Default.Delete, contentDescription = "Clear", tint = NeonRose)
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = ArenaBorder)

                if (cartItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.ShoppingCart,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Your cart is empty", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Add Free Fire diamonds, PUBG UC, or gear to begin.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(cartItems, key = { it.cartItem.id }) { item ->
                            val itemPrice = (item.product.discount_price ?: item.product.price) * item.cartItem.quantity

                            Card(
                                colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ArenaBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF0B132B))
                                    ) {
                                        ProductThumbnailImage(
                                            imageName = item.product.image_url,
                                            game = item.product.game,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.product.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Qty: ${item.cartItem.quantity} × ৳${(item.product.discount_price ?: item.product.price).toInt()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                        if (!item.cartItem.in_game_uid.isNullOrBlank()) {
                                            Text(
                                                text = "UID: ${item.cartItem.in_game_uid}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = NeonCyan
                                            )
                                        }
                                    }

                                    Text(
                                        text = "৳${itemPrice.toInt()}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                        color = CyberVolt
                                    )

                                    IconButton(onClick = { onRemoveItem(item.cartItem.id) }) {
                                        Icon(Icons.Default.Close, contentDescription = "Remove", tint = TextMuted, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Total & Checkout
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ArenaBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Amount", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    "৳${totalAmount.toInt()}",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                    color = CyberVolt
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = onProceedCheckout,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Proceed to Checkout", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

// ==========================================
// CHECKOUT DIALOG
// ==========================================
@Composable
private fun CheckoutDialog(
    itemsToBuy: List<Pair<ProductEntity, Int>>,
    currentProfile: ProfileEntity?,
    paymentMethods: List<PaymentMethodEntity>,
    onDismiss: () -> Unit,
    onPlaceOrder: (name: String, phone: String, method: String, txId: String?, uid: String?, zone: String?, addr: String?) -> Unit
) {
    var customerName by remember { mutableStateOf(currentProfile?.display_name ?: "") }
    var customerPhone by remember { mutableStateOf(currentProfile?.phone ?: "") }
    var inGameUid by remember { mutableStateOf(currentProfile?.in_game_name ?: "") }
    var inGameZone by remember { mutableStateOf("") }
    var shippingAddress by remember { mutableStateOf("") }
    var selectedPaymentMethod by remember { mutableStateOf("bKash") }
    var transactionId by remember { mutableStateOf("") }

    val hasPhysicalItem = itemsToBuy.any { it.first.product_type == "Physical" }
    val hasDigitalItem = itemsToBuy.any { it.first.product_type == "Digital" }

    // Server-side price calculation
    val subtotal = itemsToBuy.sumOf { (prod, qty) ->
        (prod.discount_price ?: prod.price) * qty
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f),
            shape = RoundedCornerShape(24.dp),
            color = ArenaSurfaceElevated,
            border = BorderStroke(1.dp, ArenaBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = CyberVolt)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Checkout & Payment",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = ArenaBorder)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Order Summary Box
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ArenaBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Order Items (${itemsToBuy.size})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = NeonCyan
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            itemsToBuy.forEach { (prod, qty) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${prod.name} × $qty",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "৳${((prod.discount_price ?: prod.price) * qty).toInt()}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = CyberVolt
                                    )
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = ArenaBorder)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Amount", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                Text("৳${subtotal.toInt()}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = CyberVolt)
                            }
                        }
                    }

                    // 1. Customer Information
                    Text(
                        text = "1. Customer Information",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )

                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = shopFieldColors()
                    )

                    OutlinedTextField(
                        value = customerPhone,
                        onValueChange = { customerPhone = it },
                        label = { Text("Phone Number (bKash/Nagad)") },
                        placeholder = { Text("01XXXXXXXXX") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = shopFieldColors()
                    )

                    // 2. Digital Player Delivery Info
                    if (hasDigitalItem) {
                        Text(
                            text = "2. Player In-Game UID (For Direct Top-up)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = NeonCyan
                        )

                        OutlinedTextField(
                            value = inGameUid,
                            onValueChange = { inGameUid = it },
                            label = { Text("Player UID / Free Fire ID / PUBG Character ID") },
                            placeholder = { Text("e.g. 5182947291") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = shopFieldColors()
                        )

                        OutlinedTextField(
                            value = inGameZone,
                            onValueChange = { inGameZone = it },
                            label = { Text("Zone ID / Server (If applicable)") },
                            placeholder = { Text("Optional for standard BD top-ups") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = shopFieldColors()
                        )
                    }

                    // 3. Physical Shipping Info
                    if (hasPhysicalItem) {
                        Text(
                            text = "Shipping Address (For Physical Hardware)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFF59E0B)
                        )

                        OutlinedTextField(
                            value = shippingAddress,
                            onValueChange = { shippingAddress = it },
                            label = { Text("Courier Delivery Address") },
                            placeholder = { Text("House, Road, Area, District (e.g. Dhaka/Chittagong)") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth(),
                            colors = shopFieldColors()
                        )
                    }

                    // 4. Payment Method
                    Text(
                        text = "3. Payment Method",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )

                    val paymentOptions = listOf("bKash", "Nagad", "Rocket", "Upay", "Bank Transfer", "GameArena Wallet")

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        paymentOptions.forEach { method ->
                            Card(
                                onClick = { selectedPaymentMethod = method },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selectedPaymentMethod == method) NeonCyan.copy(alpha = 0.12f) else ArenaDarkBg
                                ),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (selectedPaymentMethod == method) NeonCyan else ArenaBorder
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedPaymentMethod == method,
                                        onClick = { selectedPaymentMethod = method },
                                        colors = RadioButtonDefaults.colors(selectedColor = NeonCyan)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = method,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    // Transaction Reference
                    if (selectedPaymentMethod != "GameArena Wallet") {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ArenaBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Send ৳${subtotal.toInt()} via $selectedPaymentMethod to official merchant numbers:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "01811-000222 (Personal / Merchant)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CyberVolt
                                )
                            }
                        }

                        OutlinedTextField(
                            value = transactionId,
                            onValueChange = { transactionId = it },
                            label = { Text("Transaction ID / TrxID") },
                            placeholder = { Text("e.g. 9J83KL4P") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = shopFieldColors()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        onPlaceOrder(
                            customerName.trim().ifBlank { "BD Gamer" },
                            customerPhone.trim(),
                            selectedPaymentMethod,
                            transactionId.trim().ifBlank { null },
                            inGameUid.trim().ifBlank { null },
                            inGameZone.trim().ifBlank { null },
                            shippingAddress.trim().ifBlank { null }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberVolt, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Confirm & Place Order (৳${subtotal.toInt()})", fontWeight = FontWeight.Black, fontSize = 15.sp)
                }
            }
        }
    }
}

// ==========================================
// MY ORDERS LIST VIEW
// ==========================================
@Composable
private fun UserOrdersList(
    orders: List<OrderWithItems>,
    onOrderClick: (OrderWithItems) -> Unit,
    modifier: Modifier = Modifier
) {
    if (orders.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.ReceiptLong,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(54.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("No orders placed yet", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Your top-up and gaming gear orders will appear here.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(orders, key = { it.order.id }) { orderWithItems ->
                val order = orderWithItems.order
                val items = orderWithItems.items
                val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(order.created_at))

                Card(
                    onClick = { onOrderClick(orderWithItems) },
                    colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ArenaBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Order #${order.order_number}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            OrderStatusBadge(status = order.order_status)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = dateStr,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Items summary
                        items.forEach { item ->
                            Text(
                                text = "• ${item.product_name} × ${item.quantity}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (!order.in_game_uid.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "UID: ${order.in_game_uid}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = ArenaBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Delivery: ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                Text(
                                    text = order.delivery_status,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (order.delivery_status == "Delivered") NeonEmerald else CyberVolt
                                )
                            }

                            Text(
                                text = "৳${order.total.toInt()}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = CyberVolt
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// ORDER DETAIL DIALOG
// ==========================================
@Composable
private fun OrderDetailDialog(
    orderWithItems: OrderWithItems,
    onDismiss: () -> Unit
) {
    val order = orderWithItems.order
    val items = orderWithItems.items
    val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(order.created_at))

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.8f),
            shape = RoundedCornerShape(24.dp),
            color = ArenaSurfaceElevated,
            border = BorderStroke(1.dp, ArenaBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ORDER DETAILS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = NeonCyan
                        )
                        Text(
                            text = "#${order.order_number}",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = TextPrimary
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = ArenaBorder)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Status summary cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusSummaryCard(title = "Order", status = order.order_status, modifier = Modifier.weight(1f))
                        StatusSummaryCard(title = "Payment", status = order.payment_status, modifier = Modifier.weight(1f))
                        StatusSummaryCard(title = "Delivery", status = order.delivery_status, modifier = Modifier.weight(1f))
                    }

                    Text(
                        text = "Placed on: $dateStr",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )

                    // Customer details
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ArenaBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Customer Information", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = NeonCyan)
                            Text("Name: ${order.customer_name}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            Text("Phone: ${order.customer_phone}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            if (!order.in_game_uid.isNullOrBlank()) {
                                Text("In-Game UID: ${order.in_game_uid}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = CyberVolt)
                            }
                            if (!order.payment_method.isNullOrBlank()) {
                                Text("Payment Method: ${order.payment_method}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            if (!order.transaction_id.isNullOrBlank()) {
                                Text("Transaction ID: ${order.transaction_id}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            if (!order.shipping_address.isNullOrBlank()) {
                                Text("Shipping Address: ${order.shipping_address}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }

                    // Order items breakdown
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ArenaBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Purchased Items", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = NeonCyan)

                            items.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${item.product_name} × ${item.quantity}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "৳${item.total_price.toInt()}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = CyberVolt
                                    )
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = ArenaBorder)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Grand Total", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                Text("৳${order.total.toInt()}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = CyberVolt)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// ADMIN SHOP MANAGEMENT DIALOG
// ==========================================
@Composable
private fun AdminShopManagementDialog(
    products: List<ProductEntity>,
    orders: List<OrderWithItems>,
    onDismiss: () -> Unit,
    onSaveProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpdateOrderStatus: (orderId: String, orderStatus: String, paymentStatus: String, deliveryStatus: String) -> Unit
) {
    var adminTab by remember { mutableIntStateOf(0) }
    val adminTabs = listOf("Dashboard", "Products (${products.size})", "Orders (${orders.size})", "Settings")

    var productToEdit by remember { mutableStateOf<ProductEntity?>(null) }
    var showProductEditor by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.98f)
                .fillMaxHeight(0.92f),
            shape = RoundedCornerShape(24.dp),
            color = ArenaSurfaceElevated,
            border = BorderStroke(1.dp, ArenaBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = Color(0xFFA78BFA))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Admin Shop Management",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                // Admin Tabs
                ScrollableTabRow(
                    selectedTabIndex = adminTab,
                    containerColor = ArenaDarkBg,
                    contentColor = NeonCyan,
                    edgePadding = 8.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[adminTab]),
                            color = NeonCyan,
                            height = 3.dp
                        )
                    }
                ) {
                    adminTabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = adminTab == idx,
                            onClick = { adminTab = idx },
                            text = {
                                Text(
                                    text = title,
                                    fontSize = 12.sp,
                                    fontWeight = if (adminTab == idx) FontWeight.Bold else FontWeight.Normal,
                                    color = if (adminTab == idx) NeonCyan else TextSecondary
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Content
                when (adminTab) {
                    0 -> {
                        // DASHBOARD
                        AdminShopDashboard(products = products, orders = orders, modifier = Modifier.weight(1f))
                    }
                    1 -> {
                        // PRODUCTS LIST & ADD
                        AdminProductListTab(
                            products = products,
                            onAddNew = {
                                productToEdit = null
                                showProductEditor = true
                            },
                            onEdit = {
                                productToEdit = it
                                showProductEditor = true
                            },
                            onDelete = onDeleteProduct,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    2 -> {
                        // ORDERS LIST & STATUS CONTROLS
                        AdminOrderListTab(
                            orders = orders,
                            onUpdateStatus = onUpdateOrderStatus,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    3 -> {
                        // SUPPLIER & SHOP SETTINGS
                        AdminShopSettingsTab(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Product Editor Sub-Dialog
        if (showProductEditor) {
            AdminProductEditorDialog(
                product = productToEdit,
                onDismiss = { showProductEditor = false },
                onSave = {
                    onSaveProduct(it)
                    showProductEditor = false
                }
            )
        }
    }
}

// ==========================================
// ADMIN DASHBOARD TAB
// ==========================================
@Composable
private fun AdminShopDashboard(
    products: List<ProductEntity>,
    orders: List<OrderWithItems>,
    modifier: Modifier = Modifier
) {
    val totalSales = orders.filter { it.order.payment_status == "Paid" || it.order.order_status == "Completed" }.sumOf { it.order.total }
    val pendingOrdersCount = orders.count { it.order.order_status == "Pending" }
    val completedOrdersCount = orders.count { it.order.order_status == "Completed" }
    val outOfStockCount = products.count { it.stock <= 0 || it.status == "Out of Stock" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardMetricCard("Total Products", products.size.toString(), NeonCyan, Modifier.weight(1f))
            DashboardMetricCard("Active", products.count { it.status == "Active" }.toString(), NeonEmerald, Modifier.weight(1f))
            DashboardMetricCard("Out of Stock", outOfStockCount.toString(), NeonRose, Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardMetricCard("Total Orders", orders.size.toString(), Color(0xFFA78BFA), Modifier.weight(1f))
            DashboardMetricCard("Pending", pendingOrdersCount.toString(), CyberVolt, Modifier.weight(1f))
            DashboardMetricCard("Completed", completedOrdersCount.toString(), NeonEmerald, Modifier.weight(1f))
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, ArenaBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Total Shop Revenue (Verified)", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "৳${totalSales.toInt()}",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
                    color = CyberVolt
                )
            }
        }
    }
}

// ==========================================
// ADMIN PRODUCT LIST TAB
// ==========================================
@Composable
private fun AdminProductListTab(
    products: List<ProductEntity>,
    onAddNew: () -> Unit,
    onEdit: (ProductEntity) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        Button(
            onClick = onAddNew,
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add New Product / Game Package", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(products, key = { it.id }) { product ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ArenaBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = product.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "${product.game} • ${product.category} • ৳${(product.discount_price ?: product.price).toInt()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                            Text(
                                text = "Stock: ${product.stock} • Status: ${product.status}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (product.status == "Active") NeonEmerald else NeonRose
                            )
                        }

                        IconButton(onClick = { onEdit(product) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = NeonCyan, modifier = Modifier.size(18.dp))
                        }

                        IconButton(onClick = { onDelete(product.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = NeonRose, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// ADMIN ORDER LIST TAB
// ==========================================
@Composable
private fun AdminOrderListTab(
    orders: List<OrderWithItems>,
    onUpdateStatus: (orderId: String, orderStatus: String, paymentStatus: String, deliveryStatus: String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(orders, key = { it.order.id }) { orderWithItems ->
            val order = orderWithItems.order
            var currentOrderStatus by remember { mutableStateOf(order.order_status) }
            var currentPaymentStatus by remember { mutableStateOf(order.payment_status) }
            var currentDeliveryStatus by remember { mutableStateOf(order.delivery_status) }

            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ArenaBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "#${order.order_number}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "৳${order.total.toInt()}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = CyberVolt
                        )
                    }

                    Text("Customer: ${order.customer_name} (${order.customer_phone})", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    if (!order.in_game_uid.isNullOrBlank()) {
                        Text("In-Game UID: ${order.in_game_uid}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = NeonCyan)
                    }
                    if (!order.transaction_id.isNullOrBlank()) {
                        Text("TrxID: ${order.transaction_id} (${order.payment_method})", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Status Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = {
                                onUpdateStatus(order.id, "Processing", "Processing", "Processing")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6), contentColor = Color.White),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                        ) {
                            Text("Process", fontSize = 10.sp)
                        }

                        Button(
                            onClick = {
                                onUpdateStatus(order.id, "Completed", "Paid", "Delivered")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                        ) {
                            Text("Deliver", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                onUpdateStatus(order.id, "Cancelled", "Refunded", "Failed")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonRose, contentColor = Color.White),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                        ) {
                            Text("Cancel", fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// ADMIN SETTINGS TAB
// ==========================================
@Composable
private fun AdminShopSettingsTab(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ArenaBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Supplier Integration Architecture", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NeonCyan)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Mode: Manual Admin Fulfillment (Secure Production Mode)\n" +
                            "Third-party direct supplier API hooks are provisioned and remain dormant until official provider agreements and server-side webhook endpoints are validated.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ArenaBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Payment Gateway Configuration", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CyberVolt)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Supported: bKash, Nagad, Rocket, Upay, Bank Transfer, Wallet Balance.\n" +
                            "All transactions are validated with server-side price snapshots.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

// ==========================================
// ADMIN PRODUCT EDITOR DIALOG
// ==========================================
@Composable
private fun AdminProductEditorDialog(
    product: ProductEntity?,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    var name by remember { mutableStateOf(product?.name ?: "") }
    var game by remember { mutableStateOf(product?.game ?: "Free Fire") }
    var category by remember { mutableStateOf(product?.category ?: "Diamonds") }
    var priceStr by remember { mutableStateOf((product?.price ?: 100.0).toString()) }
    var discountPriceStr by remember { mutableStateOf((product?.discount_price ?: 90.0).toString()) }
    var stockStr by remember { mutableStateOf((product?.stock ?: 999).toString()) }
    var productType by remember { mutableStateOf(product?.product_type ?: "Digital") }
    var status by remember { mutableStateOf(product?.status ?: "Active") }
    var isFeatured by remember { mutableStateOf(product?.is_featured ?: false) }
    var description by remember { mutableStateOf(product?.description ?: "") }
    var deliveryInfo by remember { mutableStateOf(product?.delivery_info ?: "Instant Delivery via Player UID (5-15 minutes)") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f),
            shape = RoundedCornerShape(24.dp),
            color = ArenaSurfaceElevated,
            border = BorderStroke(1.dp, ArenaBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (product == null) "Add New Product" else "Edit Product",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = ArenaBorder)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Product Name") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = shopFieldColors()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = game,
                            onValueChange = { game = it },
                            label = { Text("Game") },
                            modifier = Modifier.weight(1f),
                            colors = shopFieldColors()
                        )
                        OutlinedTextField(
                            value = category,
                            onValueChange = { category = it },
                            label = { Text("Category") },
                            modifier = Modifier.weight(1f),
                            colors = shopFieldColors()
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = priceStr,
                            onValueChange = { priceStr = it },
                            label = { Text("Original Price (৳)") },
                            modifier = Modifier.weight(1f),
                            colors = shopFieldColors()
                        )
                        OutlinedTextField(
                            value = discountPriceStr,
                            onValueChange = { discountPriceStr = it },
                            label = { Text("Discount Price (৳)") },
                            modifier = Modifier.weight(1f),
                            colors = shopFieldColors()
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = stockStr,
                            onValueChange = { stockStr = it },
                            label = { Text("Stock Qty") },
                            modifier = Modifier.weight(1f),
                            colors = shopFieldColors()
                        )
                        OutlinedTextField(
                            value = productType,
                            onValueChange = { productType = it },
                            label = { Text("Type (Digital/Physical)") },
                            modifier = Modifier.weight(1f),
                            colors = shopFieldColors()
                        )
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Product Description") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        colors = shopFieldColors()
                    )

                    OutlinedTextField(
                        value = deliveryInfo,
                        onValueChange = { deliveryInfo = it },
                        label = { Text("Delivery Instructions") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = shopFieldColors()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Featured Product", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Switch(
                            checked = isFeatured,
                            onCheckedChange = { isFeatured = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = NeonCyan)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val parsedPrice = priceStr.toDoubleOrNull() ?: 100.0
                        val parsedDiscount = discountPriceStr.toDoubleOrNull()
                        val parsedStock = stockStr.toIntOrNull() ?: 999
                        val entity = (product ?: ProductEntity(
                            id = "prod_" + UUID.randomUUID().toString().take(8),
                            name = name,
                            slug = name.lowercase().replace(" ", "-"),
                            description = description,
                            category = category,
                            game = game,
                            price = parsedPrice,
                            discount_price = parsedDiscount,
                            stock = parsedStock,
                            product_type = productType,
                            status = status,
                            is_featured = isFeatured,
                            delivery_info = deliveryInfo
                        )).copy(
                            name = name,
                            game = game,
                            category = category,
                            price = parsedPrice,
                            discount_price = parsedDiscount,
                            stock = parsedStock,
                            product_type = productType,
                            status = status,
                            is_featured = isFeatured,
                            description = description,
                            delivery_info = deliveryInfo,
                            updated_at = System.currentTimeMillis()
                        )
                        onSave(entity)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Product", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==========================================
// HELPER COMPOSABLES
// ==========================================
@Composable
private fun ProductThumbnailImage(imageName: String, game: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    if (imageName.startsWith("http://") || imageName.startsWith("https://")) {
        AsyncImage(
            model = ImageRequest.Builder(context).data(imageName).crossfade(true).build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        val drawableRes = when {
            imageName.contains("ff") || game.contains("Free Fire", ignoreCase = true) -> R.drawable.shop_ff_diamonds_1787047258293
            imageName.contains("pubg") || game.contains("PUBG", ignoreCase = true) -> R.drawable.shop_pubg_uc_1787047271799
            imageName.contains("gear") || game.contains("Hardware", ignoreCase = true) -> R.drawable.shop_gaming_gear_1787047283812
            else -> R.drawable.hero_banner_1786987008659
        }
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Composable
private fun OrderStatusBadge(status: String) {
    val (bg, fg) = when (status) {
        "Completed" -> NeonEmerald.copy(alpha = 0.15f) to NeonEmerald
        "Processing" -> Color(0xFF3B82F6).copy(alpha = 0.15f) to Color(0xFF60A5FA)
        "Cancelled", "Refunded" -> NeonRose.copy(alpha = 0.15f) to NeonRose
        else -> CyberVolt.copy(alpha = 0.15f) to CyberVolt
    }

    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun StatusSummaryCard(title: String, status: String, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, ArenaBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(modifier = Modifier.height(2.dp))
            Text(status, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
        }
    }
}

@Composable
private fun DashboardMetricCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ArenaBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = color)
        }
    }
}

@Composable
private fun shopFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NeonCyan,
    unfocusedBorderColor = ArenaBorder,
    focusedContainerColor = ArenaDarkBg,
    unfocusedContainerColor = ArenaDarkBg,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = NeonCyan,
    unfocusedLabelColor = TextMuted
)
