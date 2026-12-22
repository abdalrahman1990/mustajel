package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceDao {
  @Query("SELECT * FROM service_categories ORDER BY sortOrder ASC")
  fun observeAll(): Flow<List<ServiceCategoryEntity>>

  @Query("SELECT * FROM service_categories ORDER BY sortOrder ASC")
  suspend fun getAllOnce(): List<ServiceCategoryEntity>

  @Query("SELECT * FROM service_categories WHERE slug = :slug LIMIT 1")
  suspend fun findBySlug(slug: String): ServiceCategoryEntity?

  @Query("SELECT COUNT(*) FROM service_categories")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<ServiceCategoryEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(item: ServiceCategoryEntity)
}

@Dao
interface ProviderDao {
  @Query("SELECT * FROM provider_applications ORDER BY estimatedArrivalMins ASC")
  fun observeAll(): Flow<List<ProviderApplicationEntity>>

  @Query("SELECT * FROM provider_applications ORDER BY estimatedArrivalMins ASC")
  suspend fun getAllOnce(): List<ProviderApplicationEntity>

  @Query("SELECT * FROM provider_applications WHERE id = :id LIMIT 1")
  suspend fun findById(id: String): ProviderApplicationEntity?

  @Query("SELECT COUNT(*) FROM provider_applications")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<ProviderApplicationEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(item: ProviderApplicationEntity)
}

@Dao
interface DisputeDao {
  @Query("SELECT * FROM disputes ORDER BY isResolved ASC, id ASC")
  fun observeAll(): Flow<List<DisputeEntity>>

  @Query("SELECT * FROM disputes WHERE id = :id LIMIT 1")
  suspend fun findById(id: String): DisputeEntity?

  @Query("SELECT COUNT(*) FROM disputes")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<DisputeEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(item: DisputeEntity)
}

@Dao
interface AuditLogDao {
  @Query("SELECT * FROM audit_logs ORDER BY createdAtMillis DESC")
  fun observeAll(): Flow<List<AuditLogEntity>>

  @Query("SELECT COUNT(*) FROM audit_logs")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<AuditLogEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(item: AuditLogEntity)
}

@Dao
interface PlatformSettingsDao {
  @Query("SELECT * FROM platform_settings WHERE id = 1 LIMIT 1")
  fun observe(): Flow<PlatformSettingsEntity?>

  @Query("SELECT * FROM platform_settings WHERE id = 1 LIMIT 1")
  suspend fun getOnce(): PlatformSettingsEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(settings: PlatformSettingsEntity)
}

@Dao
interface WalletDao {
  @Query("SELECT * FROM wallet_account WHERE id = 1 LIMIT 1")
  fun observeAccount(): Flow<WalletAccountEntity?>

  @Query("SELECT * FROM wallet_account WHERE id = 1 LIMIT 1")
  suspend fun getAccountOnce(): WalletAccountEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAccount(account: WalletAccountEntity)

  @Query("SELECT * FROM wallet_transactions ORDER BY createdAtMillis DESC")
  fun observeTransactions(): Flow<List<WalletTxEntity>>

  @Query("SELECT COUNT(*) FROM wallet_transactions")
  suspend fun countTransactions(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTransactions(items: List<WalletTxEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTransaction(item: WalletTxEntity)
}

@Dao
interface UserAccountDao {
  @Query("SELECT * FROM user_accounts ORDER BY isActiveSession DESC, updatedAtMillis DESC")
  fun observeAll(): Flow<List<UserAccountEntity>>

  @Query("SELECT * FROM user_accounts WHERE isActiveSession = 1 LIMIT 1")
  fun observeActiveSession(): Flow<UserAccountEntity?>

  @Query("SELECT * FROM user_accounts WHERE isActiveSession = 1 LIMIT 1")
  suspend fun getActiveSessionOnce(): UserAccountEntity?

  @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
  suspend fun findById(id: String): UserAccountEntity?

  @Query("SELECT * FROM user_accounts WHERE phoneE164 = :phoneE164 AND accountType = :accountType LIMIT 1")
  suspend fun findByPhoneAndType(phoneE164: String, accountType: String): UserAccountEntity?

  @Query("SELECT * FROM user_accounts WHERE linkedProviderId = :providerId LIMIT 1")
  suspend fun findByLinkedProviderId(providerId: String): UserAccountEntity?

  @Query("SELECT COUNT(*) FROM user_accounts")
  suspend fun count(): Int

  @Query("UPDATE user_accounts SET isActiveSession = 0")
  suspend fun clearAllActiveFlags()

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(account: UserAccountEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(accounts: List<UserAccountEntity>)
}

@Dao
interface RatingDao {
  @Query("SELECT * FROM order_ratings ORDER BY createdAtMillis DESC")
  fun observeAll(): Flow<List<OrderRatingEntity>>

  @Query("SELECT * FROM order_ratings WHERE orderCode = :orderCode LIMIT 1")
  suspend fun findByOrderCode(orderCode: String): OrderRatingEntity?

  @Query("SELECT * FROM order_ratings WHERE providerId = :providerId")
  suspend fun findByProviderId(providerId: String): List<OrderRatingEntity>

  @Query("SELECT COUNT(*) FROM order_ratings")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(rating: OrderRatingEntity)
}

@Dao
interface EscrowHoldDao {
  @Query("SELECT * FROM escrow_holds ORDER BY updatedAtMillis DESC")
  fun observeAll(): Flow<List<EscrowHoldEntity>>

  @Query("SELECT * FROM escrow_holds WHERE orderCode = :orderCode LIMIT 1")
  suspend fun findByOrderCode(orderCode: String): EscrowHoldEntity?

  @Query("SELECT COUNT(*) FROM escrow_holds")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<EscrowHoldEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(item: EscrowHoldEntity)
}


