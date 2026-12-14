package app.gagafinance.android.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletRecordDao {
    @Query(
        "SELECT * FROM wallet_records " +
            "WHERE ownerUid = :ownerUid AND collectionName = :collectionName " +
            "ORDER BY updatedAt DESC"
    )
    fun observeRecords(ownerUid: String, collectionName: String): Flow<List<WalletRecordEntity>>

    @Query(
        "SELECT * FROM wallet_records " +
            "WHERE ownerUid = :ownerUid AND collectionName = :collectionName " +
            "ORDER BY updatedAt DESC"
    )
    suspend fun getRecords(ownerUid: String, collectionName: String): List<WalletRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: WalletRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<WalletRecordEntity>)

    @Query(
        "DELETE FROM wallet_records " +
            "WHERE ownerUid = :ownerUid AND collectionName = :collectionName AND documentId = :documentId"
    )
    suspend fun delete(ownerUid: String, collectionName: String, documentId: String)

    @Query("DELETE FROM wallet_records WHERE ownerUid = :ownerUid")
    suspend fun deleteAllForUser(ownerUid: String)
}
