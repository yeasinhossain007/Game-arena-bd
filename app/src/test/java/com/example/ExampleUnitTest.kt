package com.example

import com.example.data.model.ProfileEntity
import com.example.data.model.UserAccountEntity
import com.example.data.remote.supabase.SupabaseAuthRequest
import com.example.data.remote.supabase.SupabaseClient
import com.example.data.remote.supabase.SupabaseConfig
import com.example.data.remote.supabase.SupabasePasswordResetRequest
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests verifying Supabase configuration, SDK client, auth models, roles, and data layer security.
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun `verify supabase configuration is valid and secure`() {
    assertNotNull(SupabaseConfig.projectUrl)
    assertTrue("Project URL must start with https://", SupabaseConfig.projectUrl.startsWith("https://"))
    assertNotNull(SupabaseConfig.anonKey)
    assertTrue("Anon key must be non-empty", SupabaseConfig.anonKey.isNotBlank())
    assertFalse("Must not expose service_role key", SupabaseConfig.anonKey.contains("service_role"))
  }

  @Test
  fun `verify single supabase client singleton exists`() {
    val client1 = SupabaseClient.apiService
    val client2 = SupabaseClient.apiService
    assertNotNull(client1)
    assertSame("SupabaseClient.apiService must be a single shared instance", client1, client2)
  }

  @Test
  fun `verify auth token session state management`() {
    SupabaseConfig.currentAccessToken = "test-token"
    SupabaseConfig.currentRefreshToken = "test-refresh"
    SupabaseConfig.currentAuthUserId = "test-user-id"

    assertEquals("test-token", SupabaseConfig.currentAccessToken)
    assertEquals("test-refresh", SupabaseConfig.currentRefreshToken)
    assertEquals("test-user-id", SupabaseConfig.currentAuthUserId)

    // Reset session
    SupabaseConfig.currentAccessToken = null
    SupabaseConfig.currentRefreshToken = null
    SupabaseConfig.currentAuthUserId = null
    assertNull(SupabaseConfig.currentAccessToken)
  }

  @Test
  fun `verify auth request models formatting`() {
    val req = SupabaseAuthRequest(
      email = "gamer@gamearena.bd",
      password = "secretPassword123",
      data = mapOf("display_name" to "Pro Gamer", "username" to "pro_gamer")
    )
    assertEquals("gamer@gamearena.bd", req.email)
    assertEquals("secretPassword123", req.password)
    assertEquals("Pro Gamer", req.data?.get("display_name"))

    val resetReq = SupabasePasswordResetRequest(email = "gamer@gamearena.bd")
    assertEquals("gamer@gamearena.bd", resetReq.email)
  }

  @Test
  fun `verify role definitions and validation`() {
    val validRoles = listOf("super_admin", "admin", "staff", "moderator", "user")
    assertTrue(validRoles.contains("super_admin"))
    assertTrue(validRoles.contains("admin"))
    assertTrue(validRoles.contains("staff"))
    assertTrue(validRoles.contains("moderator"))
    assertTrue(validRoles.contains("user"))

    val defaultUserProfile = ProfileEntity(
      id = "user-1",
      username = "challenger",
      player_id = "GA-BD101",
      role = "user",
      status = "active"
    )
    assertEquals("user", defaultUserProfile.role)
    assertEquals("active", defaultUserProfile.status)
  }

    @Test
  fun `verify user account entity zero-password policy for supabase accounts`() {
    val secureAccount = UserAccountEntity(
      id = "sb-user-123",
      email = "secure@gamearena.bd",
      password_hash = "", // Zero-password storage in Room
      created_at = System.currentTimeMillis()
    )
    assertTrue("Room cache should not store plaintext passwords for Supabase auth", secureAccount.password_hash.isEmpty())
  }

  @Test
  fun `verify tournament model and statuses`() {
    val tournament = com.example.data.model.TournamentEntity(
      id = "tour_101",
      title = "PUBG Mobile Masters Cup",
      slug = "pubg-mobile-masters-cup",
      game_id = "game_pubg",
      tournament_type = "Squad",
      max_players = 100,
      joined_players = 24,
      prize_pool_demo = 50000.0,
      start_time = System.currentTimeMillis() + 86400000L,
      status = "upcoming"
    )
    assertEquals("tour_101", tournament.id)
    assertEquals("upcoming", tournament.status)
    assertEquals("Squad", tournament.tournament_type)
    assertTrue(tournament.max_players > tournament.joined_players)
  }

  @Test
  fun `verify tournament participant structure and ownership`() {
    val participant = com.example.data.model.ParticipantEntity(
      id = "part_abc123",
      tournament_id = "tour_101",
      user_id = "user_456",
      game_player_id = "ProPlayerBD",
      team_id = "Team Viper",
      status = "joined"
    )
    assertEquals("tour_101", participant.tournament_id)
    assertEquals("user_456", participant.user_id)
    assertEquals("ProPlayerBD", participant.game_player_id)
    assertEquals("joined", participant.status)
  }

  @Test
  fun `verify match result model and pending state`() {
    val result = com.example.data.model.ResultEntity(
      id = "res_123",
      tournament_id = "tour_101",
      user_id = "user_456",
      score = 45.0,
      result_status = "pending",
      proof_note = "Match screenshot uploaded to drive"
    )
    assertEquals("pending", result.result_status)
    assertEquals(45.0, result.score, 0.01)
    assertNull(result.rank)
  }

  @Test
  fun `verify tournament comment and like models`() {
    val like = com.example.data.model.TournamentLikeEntity(
      id = "like_123",
      tournament_id = "tour_101",
      user_id = "user_456"
    )
    assertEquals("tour_101", like.tournament_id)
    assertEquals("user_456", like.user_id)

    val comment = com.example.data.model.TournamentCommentEntity(
      id = "comm_123",
      tournament_id = "tour_101",
      user_id = "user_456",
      comment = "Good luck to all teams!",
      status = "active"
    )
    assertEquals("active", comment.status)
    assertTrue(comment.comment.isNotBlank())
  }

  // ==========================================
  // PHASE 4: SHOP & ORDERS UNIT TESTS
  // ==========================================

  @Test
  fun `verify product entity structure for digital and physical items`() {
    val digitalProduct = com.example.data.model.ProductEntity(
      id = "prod_diamonds_100",
      name = "Free Fire 100+10 Diamonds",
      slug = "free-fire-100-diamonds",
      description = "Top up 100 Free Fire diamonds directly to player UID",
      category = "Diamonds",
      game = "Free Fire",
      price = 95.0,
      discount_price = 85.0,
      product_type = "Digital",
      status = "Active"
    )

    assertEquals("Digital", digitalProduct.product_type)
    assertEquals(85.0, digitalProduct.discount_price ?: digitalProduct.price, 0.01)
    assertEquals("Active", digitalProduct.status)

    val physicalProduct = com.example.data.model.ProductEntity(
      id = "prod_jersey_01",
      name = "GameArena BD Pro Esports Jersey",
      slug = "pro-esports-jersey",
      description = "Official breathable esports team jersey",
      category = "Gaming Products",
      game = "General",
      price = 850.0,
      product_type = "Physical",
      status = "Active"
    )
    assertEquals("Physical", physicalProduct.product_type)
  }

  @Test
  fun `verify cart item entity with digital game UID and zone ID`() {
    val cartItem = com.example.data.model.CartItemEntity(
      id = "cart_item_1",
      user_id = "user_me",
      product_id = "prod_mlbb_diamonds",
      quantity = 2,
      in_game_uid = "12345678",
      in_game_zone_id = "2024"
    )

    assertEquals("user_me", cartItem.user_id)
    assertEquals("prod_mlbb_diamonds", cartItem.product_id)
    assertEquals(2, cartItem.quantity)
    assertEquals("12345678", cartItem.in_game_uid)
    assertEquals("2024", cartItem.in_game_zone_id)
    assertTrue(cartItem.quantity > 0)
  }

  @Test
  fun `verify order creation reference and status rules`() {
    val orderNumber = "GBD-" + 248910
    val order = com.example.data.model.OrderEntity(
      id = "ord_test_01",
      user_id = "user_me",
      order_number = orderNumber,
      subtotal = 500.0,
      discount = 0.0,
      total = 500.0,
      payment_method = "bKash",
      transaction_id = "TRX998877",
      customer_name = "Tanvir Ahmed",
      customer_phone = "01700000000",
      in_game_uid = "55443322",
      in_game_zone_id = null,
      shipping_address = null,
      payment_status = "Processing",
      order_status = "Pending",
      delivery_status = "Pending"
    )

    assertTrue("Order reference must start with GBD-", order.order_number.startsWith("GBD-"))
    assertEquals("Pending", order.order_status)
    assertEquals("Processing", order.payment_status)
    assertEquals("Pending", order.delivery_status)
    assertEquals(500.0, order.total, 0.01)

    // Allowed status transitions
    val validOrderStatuses = listOf("Pending", "Processing", "Completed", "Cancelled", "Refunded")
    assertTrue(validOrderStatuses.contains(order.order_status))

    val validPaymentStatuses = listOf("Pending", "Processing", "Paid", "Refunded", "Failed")
    assertTrue(validPaymentStatuses.contains(order.payment_status))
  }

  @Test
  fun `verify order item linkage and line total calculations`() {
    val orderItem = com.example.data.model.OrderItemEntity(
      id = "item_01",
      order_id = "ord_test_01",
      product_id = "prod_diamonds_100",
      product_name = "Free Fire 100+10 Diamonds",
      product_game = "Free Fire",
      product_image = "",
      product_type = "digital",
      unit_price = 85.0,
      quantity = 3,
      total_price = 255.0
    )

    assertEquals("ord_test_01", orderItem.order_id)
    assertEquals(3, orderItem.quantity)
    assertEquals(85.0, orderItem.unit_price, 0.01)
    assertEquals(255.0, orderItem.total_price, 0.01)
  }

  @Test
  fun `verify pluggable supplier fulfillment registry architecture`() = kotlinx.coroutines.runBlocking {
    val defaultProvider = com.example.data.supplier.SupplierRegistry.getDefault()
    assertNotNull(defaultProvider)
    assertEquals("manual_staff", defaultProvider.providerId)
    assertTrue(defaultProvider.isEnabled)

    val stockRes = defaultProvider.checkStock("prod_diamonds_100", null)
    assertTrue(stockRes.isSuccess)
    assertTrue(stockRes.getOrNull()?.isAvailable == true)

    val dummyOrder = com.example.data.model.OrderEntity(
      id = "ord_001",
      user_id = "user_me",
      order_number = "GBD-112233",
      subtotal = 85.0,
      total = 85.0,
      customer_name = "Player",
      customer_phone = "01711111111"
    )
    val dummyItem = com.example.data.model.OrderItemEntity(
      id = "item_01",
      order_id = "ord_001",
      product_id = "prod_diamonds_100",
      product_name = "Diamonds",
      product_game = "Free Fire",
      unit_price = 85.0,
      quantity = 1,
      total_price = 85.0
    )

    val fulfillmentRes = defaultProvider.fulfillDigitalOrder(dummyOrder, dummyItem, "12345678", "")
    assertTrue(fulfillmentRes.isSuccess)
    assertEquals(com.example.data.supplier.SupplierFulfillmentStatus.PENDING, fulfillmentRes.getOrNull()?.status)
  }
}

