package com.example.data.repository

import com.example.data.ai.AiSupportProvider
import com.example.data.ai.GeminiAiSupportProvider
import com.example.data.database.GameArenaDatabase
import com.example.data.model.AiConversationEntity
import com.example.data.model.AiMessageEntity
import com.example.data.model.AiSupportSettingsEntity
import com.example.data.model.BrandSettingsEntity
import com.example.data.model.ContactSettingsEntity
import com.example.data.model.FaqEntity
import com.example.data.model.SupportTicketEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

class HelpSupportRepository(
    private val database: GameArenaDatabase,
    private val aiProvider: AiSupportProvider = GeminiAiSupportProvider()
) {
    private val aiConversationDao = database.aiConversationDao()
    private val aiMessageDao = database.aiMessageDao()
    private val supportTicketDao = database.supportTicketDao()
    private val faqDao = database.faqDao()
    private val contactSettingsDao = database.contactSettingsDao()
    private val aiSupportSettingsDao = database.aiSupportSettingsDao()
    private val brandSettingsDao = database.brandSettingsDao()

    // --- AI Support Operations ---
    fun getConversationsForUser(userId: String): Flow<List<AiConversationEntity>> =
        aiConversationDao.getConversationsForUser(userId)

    fun getLatestConversationForUser(userId: String): Flow<AiConversationEntity?> =
        aiConversationDao.getLatestConversationForUser(userId)

    fun getMessagesForConversation(conversationId: String): Flow<List<AiMessageEntity>> =
        aiMessageDao.getMessagesForConversation(conversationId)

    fun getAiSettings(): Flow<AiSupportSettingsEntity?> =
        aiSupportSettingsDao.getAiSettings()

    suspend fun getOrCreateConversation(userId: String, defaultWelcomeMessage: String? = null): AiConversationEntity = withContext(Dispatchers.IO) {
        val existing = aiConversationDao.getLatestConversationForUserDirect(userId)
        if (existing != null) {
            return@withContext existing
        }

        val newConversation = AiConversationEntity(
            id = "conv_${UUID.randomUUID().toString().take(8)}",
            user_id = userId,
            title = "AI Support Chat",
            created_at = System.currentTimeMillis(),
            updated_at = System.currentTimeMillis()
        )
        aiConversationDao.insertConversation(newConversation)

        // Seed initial greeting message
        val welcomeText = defaultWelcomeMessage
            ?: "👋 Hello! I'm GameArena AI Support.\n\nHow can I help you today?\n\nYou can ask me about tournaments, wallet payments, rankings, rules, or account queries."
        val welcomeMsg = AiMessageEntity(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            conversation_id = newConversation.id,
            role = "assistant",
            content = welcomeText,
            created_at = System.currentTimeMillis()
        )
        aiMessageDao.insertMessage(welcomeMsg)

        return@withContext newConversation
    }

    suspend fun startNewConversation(userId: String, welcomeMessage: String? = null): AiConversationEntity = withContext(Dispatchers.IO) {
        val newConversation = AiConversationEntity(
            id = "conv_${UUID.randomUUID().toString().take(8)}",
            user_id = userId,
            title = "AI Support Chat",
            created_at = System.currentTimeMillis(),
            updated_at = System.currentTimeMillis()
        )
        aiConversationDao.insertConversation(newConversation)

        val welcomeText = welcomeMessage
            ?: "👋 Hello! I'm GameArena AI Support.\n\nHow can I help you today?"
        val welcomeMsg = AiMessageEntity(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            conversation_id = newConversation.id,
            role = "assistant",
            content = welcomeText,
            created_at = System.currentTimeMillis()
        )
        aiMessageDao.insertMessage(welcomeMsg)

        return@withContext newConversation
    }

    suspend fun clearConversation(conversationId: String, welcomeMessage: String? = null) = withContext(Dispatchers.IO) {
        aiMessageDao.deleteMessagesForConversation(conversationId)
        val welcomeText = welcomeMessage
            ?: "👋 Hello! I'm GameArena AI Support.\n\nHow can I help you today?"
        val welcomeMsg = AiMessageEntity(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            conversation_id = conversationId,
            role = "assistant",
            content = welcomeText,
            created_at = System.currentTimeMillis()
        )
        aiMessageDao.insertMessage(welcomeMsg)
        aiConversationDao.touchConversation(conversationId)
    }

    suspend fun sendUserMessageAndGetAiReply(
        conversationId: String,
        userQuery: String,
        userContextInfo: String = ""
    ): Result<AiMessageEntity> = withContext(Dispatchers.IO) {
        val query = userQuery.trim()
        if (query.isBlank()) {
            return@withContext Result.failure(Exception("Message cannot be empty."))
        }

        // 1. Save user message to database
        val userMsg = AiMessageEntity(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            conversation_id = conversationId,
            role = "user",
            content = query,
            created_at = System.currentTimeMillis()
        )
        aiMessageDao.insertMessage(userMsg)
        aiConversationDao.touchConversation(conversationId)

        // 2. Fetch conversation history
        val history = aiMessageDao.getMessagesForConversationDirect(conversationId)

        // 3. Fetch custom AI settings (if any)
        val aiSettings = aiSupportSettingsDao.getAiSettingsDirect()
        if (aiSettings != null && !aiSettings.is_ai_enabled) {
            val disabledReply = AiMessageEntity(
                id = "msg_${UUID.randomUUID().toString().take(8)}",
                conversation_id = conversationId,
                role = "assistant",
                content = "AI Support is currently under maintenance. Please create a Support Ticket or contact our team via the Help Center.",
                created_at = System.currentTimeMillis()
            )
            aiMessageDao.insertMessage(disabledReply)
            return@withContext Result.success(disabledReply)
        }

        // 4. Generate AI response
        val aiResult = aiProvider.generateSupportResponse(
            messages = history,
            userQuery = query,
            systemInstructionOverride = aiSettings?.system_instruction,
            userContext = userContextInfo
        )

        return@withContext if (aiResult.isSuccess) {
            val responseText = aiResult.getOrNull() ?: "I am here to help! Please ask any question about GameArena BD."
            val aiMsg = AiMessageEntity(
                id = "msg_${UUID.randomUUID().toString().take(8)}",
                conversation_id = conversationId,
                role = "assistant",
                content = responseText,
                created_at = System.currentTimeMillis()
            )
            aiMessageDao.insertMessage(aiMsg)
            aiConversationDao.touchConversation(conversationId)
            Result.success(aiMsg)
        } else {
            val error = aiResult.exceptionOrNull() ?: Exception("AI Support is temporarily unavailable.")
            Result.failure(error)
        }
    }

    // --- Support Tickets Operations ---
    fun getAllTickets(): Flow<List<SupportTicketEntity>> =
        supportTicketDao.getAllTickets()

    fun getTicketsForUser(userId: String): Flow<List<SupportTicketEntity>> =
        supportTicketDao.getTicketsForUser(userId)

    suspend fun createSupportTicket(
        userId: String,
        userName: String,
        userEmail: String,
        subject: String,
        category: String,
        message: String,
        attachmentUrl: String? = null
    ): Result<SupportTicketEntity> = withContext(Dispatchers.IO) {
        val trimmedSubject = subject.trim()
        val trimmedMsg = message.trim()
        if (trimmedSubject.isBlank() || trimmedMsg.isBlank()) {
            return@withContext Result.failure(Exception("Subject and message are required."))
        }

        val ticket = SupportTicketEntity(
            id = "ticket_${UUID.randomUUID().toString().take(8)}",
            user_id = userId,
            user_name = userName,
            user_email = userEmail,
            subject = trimmedSubject,
            category = category,
            message = trimmedMsg,
            attachment_url = attachmentUrl,
            status = "Open",
            admin_reply = null,
            created_at = System.currentTimeMillis(),
            updated_at = System.currentTimeMillis()
        )
        supportTicketDao.insertTicket(ticket)
        Result.success(ticket)
    }

    suspend fun updateTicketStatus(
        ticketId: String,
        newStatus: String,
        adminReply: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        supportTicketDao.updateTicketStatusAndReply(
            id = ticketId,
            status = newStatus,
            adminReply = adminReply.trim(),
            updatedAt = System.currentTimeMillis()
        )
        Result.success(Unit)
    }

    suspend fun deleteTicket(ticketId: String): Result<Unit> = withContext(Dispatchers.IO) {
        supportTicketDao.deleteTicket(ticketId)
        Result.success(Unit)
    }

    // --- FAQ Operations ---
    fun getAllFaqs(): Flow<List<FaqEntity>> = faqDao.getAllFaqs()
    fun getActiveFaqs(): Flow<List<FaqEntity>> = faqDao.getActiveFaqs()
    fun getFaqsByCategory(category: String): Flow<List<FaqEntity>> = faqDao.getFaqsByCategory(category)

    suspend fun addOrUpdateFaq(faq: FaqEntity): Result<Unit> = withContext(Dispatchers.IO) {
        faqDao.insertFaq(faq)
        Result.success(Unit)
    }

    suspend fun deleteFaq(faqId: String): Result<Unit> = withContext(Dispatchers.IO) {
        faqDao.deleteFaq(faqId)
        Result.success(Unit)
    }

    // --- Contact Settings Operations ---
    fun getContactSettings(): Flow<ContactSettingsEntity?> = contactSettingsDao.getContactSettings()

    suspend fun updateContactSettings(settings: ContactSettingsEntity): Result<Unit> = withContext(Dispatchers.IO) {
        contactSettingsDao.insertOrUpdate(settings.copy(updated_at = System.currentTimeMillis()))
        Result.success(Unit)
    }

    // --- AI Settings Operations ---
    suspend fun updateAiSettings(settings: AiSupportSettingsEntity): Result<Unit> = withContext(Dispatchers.IO) {
        aiSupportSettingsDao.insertOrUpdate(settings.copy(updated_at = System.currentTimeMillis()))
        Result.success(Unit)
    }

    // --- Brand & Footer Settings Operations ---
    fun getBrandSettings(): Flow<BrandSettingsEntity?> = brandSettingsDao.getBrandSettings()

    suspend fun getBrandSettingsDirect(): BrandSettingsEntity = withContext(Dispatchers.IO) {
        brandSettingsDao.getBrandSettingsDirect() ?: BrandSettingsEntity().also {
            brandSettingsDao.insertOrUpdate(it)
        }
    }

    suspend fun updateBrandSettings(settings: BrandSettingsEntity): Result<Unit> = withContext(Dispatchers.IO) {
        brandSettingsDao.insertOrUpdate(settings.copy(updated_at = System.currentTimeMillis()))
        Result.success(Unit)
    }
}
