package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BankAccountEntity
import com.example.data.model.PaymentGatewayLogEntity
import com.example.data.model.PaymentMethodEntity
import com.example.data.model.PaymentProofEntity
import com.example.data.model.PaymentRequestEntity
import com.example.data.model.WalletEntity
import com.example.data.model.WalletTransactionEntity
import com.example.data.model.WithdrawalRequestEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentMethodDao {
    @Query("SELECT * FROM payment_methods ORDER BY is_enabled DESC, name ASC")
    fun getAllPaymentMethods(): Flow<List<PaymentMethodEntity>>

    @Query("SELECT * FROM payment_methods WHERE is_enabled = 1 ORDER BY name ASC")
    fun getAllEnabledPaymentMethods(): Flow<List<PaymentMethodEntity>>

    @Query("SELECT * FROM payment_methods WHERE slug = :slug LIMIT 1")
    suspend fun getMethodBySlug(slug: String): PaymentMethodEntity?

    @Query("SELECT * FROM payment_methods WHERE id = :id LIMIT 1")
    suspend fun getMethodById(id: String): PaymentMethodEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentMethod(method: PaymentMethodEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentMethods(methods: List<PaymentMethodEntity>)

    @Update
    suspend fun updatePaymentMethod(method: PaymentMethodEntity)

    @Query("UPDATE payment_methods SET is_enabled = :isEnabled, updated_at = :now WHERE id = :id")
    suspend fun updateEnabledStatus(id: String, isEnabled: Boolean, now: Long = System.currentTimeMillis())

    @Query("UPDATE payment_methods SET is_configured = :isConfigured, updated_at = :now WHERE id = :id")
    suspend fun updateConfigStatus(id: String, isConfigured: Boolean, now: Long = System.currentTimeMillis())
}

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallets WHERE user_id = :userId LIMIT 1")
    fun getWalletForUser(userId: String): Flow<WalletEntity?>

    @Query("SELECT * FROM wallets WHERE user_id = :userId LIMIT 1")
    suspend fun getWalletForUserDirect(userId: String): WalletEntity?

    @Query("SELECT * FROM wallets WHERE id = :walletId LIMIT 1")
    suspend fun getWalletById(walletId: String): WalletEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallet(wallet: WalletEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallets(wallets: List<WalletEntity>)

    @Update
    suspend fun updateWallet(wallet: WalletEntity)

    @Query("UPDATE wallets SET balance = :newBalance, updated_at = :now WHERE id = :walletId")
    suspend fun updateBalance(walletId: String, newBalance: Double, now: Long = System.currentTimeMillis())

    @Query("UPDATE wallets SET balance = balance + :delta, updated_at = :now WHERE id = :walletId")
    suspend fun adjustBalance(walletId: String, delta: Double, now: Long = System.currentTimeMillis())

    @Query("UPDATE wallets SET balance = balance - :amount, pending_balance = pending_balance + :amount, updated_at = :now WHERE id = :walletId")
    suspend fun holdFundsForWithdrawal(walletId: String, amount: Double, now: Long = System.currentTimeMillis())

    @Query("UPDATE wallets SET pending_balance = CASE WHEN pending_balance >= :amount THEN pending_balance - :amount ELSE 0 END, updated_at = :now WHERE id = :walletId")
    suspend fun releasePendingFunds(walletId: String, amount: Double, now: Long = System.currentTimeMillis())

    @Query("UPDATE wallets SET balance = balance + :amount, pending_balance = CASE WHEN pending_balance >= :amount THEN pending_balance - :amount ELSE 0 END, updated_at = :now WHERE id = :walletId")
    suspend fun refundPendingFundsToBalance(walletId: String, amount: Double, now: Long = System.currentTimeMillis())
}

@Dao
interface WalletTransactionDao {
    @Query("SELECT * FROM wallet_transactions WHERE user_id = :userId ORDER BY created_at DESC")
    fun getTransactionsForUser(userId: String): Flow<List<WalletTransactionEntity>>

    @Query("SELECT * FROM wallet_transactions ORDER BY created_at DESC")
    fun getAllTransactions(): Flow<List<WalletTransactionEntity>>

    @Query("SELECT * FROM wallet_transactions WHERE idempotency_key = :key LIMIT 1")
    suspend fun getByIdempotencyKey(key: String): WalletTransactionEntity?

    @Query("SELECT * FROM wallet_transactions WHERE reference_id = :refId LIMIT 1")
    suspend fun getByReferenceId(refId: String): WalletTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransaction(transaction: WalletTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<WalletTransactionEntity>)
}

@Dao
interface PaymentRequestDao {
    @Query("SELECT * FROM payment_requests WHERE user_id = :userId ORDER BY created_at DESC")
    fun getPaymentRequestsForUser(userId: String): Flow<List<PaymentRequestEntity>>

    @Query("SELECT * FROM payment_requests ORDER BY created_at DESC")
    fun getAllPaymentRequests(): Flow<List<PaymentRequestEntity>>

    @Query("SELECT * FROM payment_requests WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PaymentRequestEntity?

    @Query("SELECT * FROM payment_requests WHERE internal_transaction_id = :txId LIMIT 1")
    suspend fun getByInternalTransactionId(txId: String): PaymentRequestEntity?

    @Query("SELECT * FROM payment_requests WHERE idempotency_key = :key LIMIT 1")
    suspend fun getByIdempotencyKey(key: String): PaymentRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentRequest(request: PaymentRequestEntity)

    @Update
    suspend fun updatePaymentRequest(request: PaymentRequestEntity)

    @Query("UPDATE payment_requests SET status = :status, provider_transaction_id = :providerTxId, failure_reason = :reason, completed_at = :completedAt, updated_at = :now WHERE internal_transaction_id = :internalTxId")
    suspend fun updateStatus(
        internalTxId: String,
        status: String,
        providerTxId: String?,
        reason: String?,
        completedAt: Long?,
        now: Long = System.currentTimeMillis()
    )
}

@Dao
interface PaymentProofDao {
    @Query("SELECT * FROM payment_proofs WHERE user_id = :userId ORDER BY created_at DESC")
    fun getProofsForUser(userId: String): Flow<List<PaymentProofEntity>>

    @Query("SELECT * FROM payment_proofs ORDER BY created_at DESC")
    fun getAllProofs(): Flow<List<PaymentProofEntity>>

    @Query("SELECT * FROM payment_proofs WHERE verification_status = 'pending' ORDER BY created_at ASC")
    fun getPendingProofs(): Flow<List<PaymentProofEntity>>

    @Query("SELECT * FROM payment_proofs WHERE id = :id LIMIT 1")
    suspend fun getProofById(id: String): PaymentProofEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProof(proof: PaymentProofEntity)

    @Query("UPDATE payment_proofs SET verification_status = :status, verified_by = :verifier, rejection_reason = :rejectionReason WHERE id = :id")
    suspend fun updateVerificationStatus(id: String, status: String, verifier: String?, rejectionReason: String?)
}

@Dao
interface BankAccountDao {
    @Query("SELECT * FROM bank_accounts WHERE user_id = :userId ORDER BY is_default DESC, created_at DESC")
    fun getBankAccountsForUser(userId: String): Flow<List<BankAccountEntity>>

    @Query("SELECT * FROM bank_accounts ORDER BY created_at DESC")
    fun getAllBankAccounts(): Flow<List<BankAccountEntity>>

    @Query("SELECT * FROM bank_accounts WHERE id = :id LIMIT 1")
    suspend fun getBankAccountById(id: String): BankAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBankAccount(account: BankAccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBankAccounts(accounts: List<BankAccountEntity>)

    @Query("DELETE FROM bank_accounts WHERE id = :id")
    suspend fun deleteBankAccount(id: String)
}

@Dao
interface WithdrawalRequestDao {
    @Query("SELECT * FROM withdrawal_requests WHERE user_id = :userId ORDER BY created_at DESC")
    fun getWithdrawalsForUser(userId: String): Flow<List<WithdrawalRequestEntity>>

    @Query("SELECT * FROM withdrawal_requests ORDER BY created_at DESC")
    fun getAllWithdrawals(): Flow<List<WithdrawalRequestEntity>>

    @Query("SELECT * FROM withdrawal_requests WHERE status IN ('pending', 'reviewing', 'approved') ORDER BY created_at ASC")
    fun getPendingWithdrawals(): Flow<List<WithdrawalRequestEntity>>

    @Query("SELECT * FROM withdrawal_requests WHERE id = :id LIMIT 1")
    suspend fun getWithdrawalById(id: String): WithdrawalRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWithdrawal(withdrawal: WithdrawalRequestEntity)

    @Update
    suspend fun updateWithdrawal(withdrawal: WithdrawalRequestEntity)

    @Query("UPDATE withdrawal_requests SET status = :status, rejection_reason = :rejectionReason, provider_reference = :providerRef, updated_at = :now WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, rejectionReason: String?, providerRef: String?, now: Long = System.currentTimeMillis())
}

@Dao
interface PaymentGatewayLogDao {
    @Query("SELECT * FROM payment_gateway_logs ORDER BY timestamp DESC LIMIT 200")
    fun getAllLogs(): Flow<List<PaymentGatewayLogEntity>>

    @Query("SELECT * FROM payment_gateway_logs WHERE provider = :provider ORDER BY timestamp DESC LIMIT 100")
    fun getLogsForProvider(provider: String): Flow<List<PaymentGatewayLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: PaymentGatewayLogEntity)
}
