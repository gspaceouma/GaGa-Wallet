package app.gagafinance.android.data.local

import androidx.room.Entity
import androidx.room.Index

/**
 * A locally cached record owned by one authenticated Firebase UID.
 *
 * payloadJson is the original record payload; it is not a source of truth for balances
 * or money movement. Only server-confirmed ledger state may authorize those operations.
 */
@Entity(
    tableName = "wallet_records",
    primaryKeys = ["ownerUid", "collectionName", "documentId"],
    indices = [Index(value = ["ownerUid", "collectionName", "updatedAt"])]
)
data class WalletRecordEntity(
    val ownerUid: String,
    val collectionName: String,
    val documentId: String,
    val payloadJson: String,
    val updatedAt: Long,
    val syncState: String = SYNCED
) {
    companion object {
        const val SYNCED = "synced"
        const val PENDING = "pending"
        const val FAILED = "failed"
    }
}
