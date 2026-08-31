package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AiConversationEntity
import com.example.data.model.AiMessageEntity
import com.example.data.model.AiSupportSettingsEntity
import com.example.data.model.BrandSettingsEntity
import com.example.data.model.ContactSettingsEntity
import com.example.data.model.FaqEntity
import com.example.data.model.SupportTicketEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AiConversationDao {
    @Query("SELECT * FROM ai_conversations WHERE user_id = :userId ORDER BY updated_at DESC")
    fun getConversationsForUser(userId: String): Flow<List<AiConversationEntity>>

    @Query("SELECT * FROM ai_conversations WHERE user_id = :userId ORDER BY updated_at DESC LIMIT 1")
    fun getLatestConversationForUser(userId: String): Flow<AiConversationEntity?>

    @Query("SELECT * FROM ai_conversations WHERE user_id = :userId ORDER BY updated_at DESC LIMIT 1")
    suspend fun getLatestConversationForUserDirect(userId: String): AiConversationEntity?

    @Query("SELECT * FROM ai_conversations WHERE id = :id LIMIT 1")
    fun getConversationById(id: String): Flow<AiConversationEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: AiConversationEntity)

    @Update
    suspend fun updateConversation(conversation: AiConversationEntity)

    @Query("UPDATE ai_conversations SET updated_at = :updatedAt WHERE id = :id")
    suspend fun touchConversation(id: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM ai_conversations WHERE id = :id")
    suspend fun deleteConversation(id: String)

    @Query("DELETE FROM ai_conversations WHERE user_id = :userId")
    suspend fun deleteConversationsForUser(userId: String)
}

@Dao
interface AiMessageDao {
    @Query("SELECT * FROM ai_messages WHERE conversation_id = :conversationId ORDER BY created_at ASC")
    fun getMessagesForConversation(conversationId: String): Flow<List<AiMessageEntity>>

    @Query("SELECT * FROM ai_messages WHERE conversation_id = :conversationId ORDER BY created_at ASC")
    suspend fun getMessagesForConversationDirect(conversationId: String): List<AiMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: AiMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<AiMessageEntity>)

    @Query("DELETE FROM ai_messages WHERE conversation_id = :conversationId")
    suspend fun deleteMessagesForConversation(conversationId: String)
}

@Dao
interface SupportTicketDao {
    @Query("SELECT * FROM support_tickets ORDER BY created_at DESC")
    fun getAllTickets(): Flow<List<SupportTicketEntity>>

    @Query("SELECT * FROM support_tickets ORDER BY created_at DESC")
    suspend fun getAllTicketsDirect(): List<SupportTicketEntity>

    @Query("SELECT * FROM support_tickets WHERE user_id = :userId ORDER BY created_at DESC")
    fun getTicketsForUser(userId: String): Flow<List<SupportTicketEntity>>

    @Query("SELECT * FROM support_tickets WHERE id = :id LIMIT 1")
    fun getTicketById(id: String): Flow<SupportTicketEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: SupportTicketEntity)

    @Update
    suspend fun updateTicket(ticket: SupportTicketEntity)

    @Query("UPDATE support_tickets SET status = :status, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateTicketStatus(id: String, status: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE support_tickets SET status = :status, admin_reply = :adminReply, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateTicketStatusAndReply(id: String, status: String, adminReply: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM support_tickets WHERE id = :id")
    suspend fun deleteTicket(id: String)
}

@Dao
interface FaqDao {
    @Query("SELECT * FROM faqs ORDER BY order_num ASC")
    fun getAllFaqs(): Flow<List<FaqEntity>>

    @Query("SELECT * FROM faqs WHERE is_active = 1 ORDER BY order_num ASC")
    fun getActiveFaqs(): Flow<List<FaqEntity>>

    @Query("SELECT * FROM faqs WHERE category = :category AND is_active = 1 ORDER BY order_num ASC")
    fun getFaqsByCategory(category: String): Flow<List<FaqEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFaq(faq: FaqEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFaqs(faqs: List<FaqEntity>)

    @Update
    suspend fun updateFaq(faq: FaqEntity)

    @Query("DELETE FROM faqs WHERE id = :id")
    suspend fun deleteFaq(id: String)
}

@Dao
interface ContactSettingsDao {
    @Query("SELECT * FROM contact_settings WHERE id = 'default_contact' LIMIT 1")
    fun getContactSettings(): Flow<ContactSettingsEntity?>

    @Query("SELECT * FROM contact_settings WHERE id = 'default_contact' LIMIT 1")
    suspend fun getContactSettingsDirect(): ContactSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(settings: ContactSettingsEntity)
}

@Dao
interface AiSupportSettingsDao {
    @Query("SELECT * FROM ai_support_settings WHERE id = 'default_ai_settings' LIMIT 1")
    fun getAiSettings(): Flow<AiSupportSettingsEntity?>

    @Query("SELECT * FROM ai_support_settings WHERE id = 'default_ai_settings' LIMIT 1")
    suspend fun getAiSettingsDirect(): AiSupportSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(settings: AiSupportSettingsEntity)
}

@Dao
interface BrandSettingsDao {
    @Query("SELECT * FROM brand_settings WHERE id = 'default_brand' LIMIT 1")
    fun getBrandSettings(): Flow<BrandSettingsEntity?>

    @Query("SELECT * FROM brand_settings WHERE id = 'default_brand' LIMIT 1")
    suspend fun getBrandSettingsDirect(): BrandSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(settings: BrandSettingsEntity)
}

