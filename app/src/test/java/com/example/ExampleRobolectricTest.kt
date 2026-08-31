package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AuditLogEntity
import com.example.data.model.OrderEntity
import com.example.data.model.ProfileEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("GameArena BD", appName)
  }

  @Test
  fun `audit log entity creation and field verification`() {
    val log = AuditLogEntity(
      actor_id = "user-123",
      actor_name = "Admin Commander",
      actor_role = "super_admin",
      action = "USER_STATUS_CHANGE",
      target = "user-456",
      details = "Account suspended due to tournament violation",
      result = "SUCCESS"
    )
    assertNotNull(log.id)
    assertEquals("super_admin", log.actor_role)
    assertEquals("USER_STATUS_CHANGE", log.action)
    assertTrue(log.timestamp > 0)
  }

  @Test
  fun `order entity calculation verification`() {
    val order = OrderEntity(
      id = "order-123",
      order_number = "GBD-2026-001",
      user_id = "user_me",
      customer_name = "Rafiqul Islam",
      customer_phone = "01711223344",
      subtotal = 500.0,
      discount = 50.0,
      total = 450.0,
      payment_method = "bkash",
      payment_status = "paid",
      order_status = "completed"
    )
    assertEquals(450.0, order.total, 0.001)
    assertEquals("bkash", order.payment_method)
    assertEquals("completed", order.order_status)
  }

  @Test
  fun `profile entity role permission check`() {
    val admin = ProfileEntity(
      id = "admin-1",
      username = "commander",
      player_id = "STAFF-777",
      role = "admin"
    )
    val regular = ProfileEntity(
      id = "gamer-1",
      username = "pro_player",
      player_id = "BD-123",
      role = "user"
    )
    assertTrue(admin.role in listOf("admin", "super_admin", "staff", "moderator"))
    assertTrue(regular.role !in listOf("admin", "super_admin", "staff", "moderator"))
  }

  @Test
  fun `tournament media entity verification`() {
    val media = com.example.data.model.TournamentMediaEntity(
      id = "media-test-1",
      tournament_id = "tourney-101",
      uploader_id = "admin-1",
      uploader_name = "Chief Referee",
      media_type = "HIGHLIGHT_REEL",
      media_url = "/storage/emulated/0/Pictures/clip.jpg",
      caption = "Championship final round clutch kill",
      tag = "CLUTCH_MOMENT",
      likes_count = 12,
      is_pinned = true
    )
    assertEquals("tourney-101", media.tournament_id)
    assertEquals("HIGHLIGHT_REEL", media.media_type)
    assertEquals("CLUTCH_MOMENT", media.tag)
    assertTrue(media.is_pinned)
    assertEquals(12, media.likes_count)
  }
}
