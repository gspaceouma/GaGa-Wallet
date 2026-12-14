package app.gagafinance.android.data.local

import kotlinx.coroutines.flow.Flow

/**
 * Offline cache boundary. Callers must pass the currently authenticated UID.
 * The allowlist mirrors the existing website collections; arbitrary collection names
 * and cross-account reads are rejected before touching the database.
 */
class WalletLocalRepository(
    private val dao: WalletRecordDao
) {
    private val allowedCollections = setOf(
        "transactions",
        "budgets",
        "loans",
        "assets",
        "goals",
        "bills",
        "wallet_txns",
        "people",
        "people_txns"
    )

    fun observe(uid: String, collection: String): Flow<List<WalletRecordEntity>> {
        require(uid.isNotBlank()) { "A signed-in user is required." }
        require(collection in allowedCollections) { "Unsupported wallet collection." }
        return dao.observeRecords(uid, collection)
    }

    suspend fun read(uid: String, collection: String): List<WalletRecordEntity> {
        require(uid.isNotBlank()) { "A signed-in user is required." }
        require(collection in allowedCollections) { "Unsupported wallet collection." }
        return dao.getRecords(uid, collection)
    }

    suspend fun cache(record: WalletRecordEntity) {
        require(record.ownerUid.isNotBlank()) { "A signed-in user is required." }
        require(record.collectionName in allowedCollections) { "Unsupported wallet collection." }
        require(record.documentId.isNotBlank()) { "A record ID is required." }
        dao.upsert(record)
    }

    suspend fun cacheAll(records: List<WalletRecordEntity>) {
        records.forEach {
            require(it.ownerUid.isNotBlank()) { "A signed-in user is required." }
            require(it.collectionName in allowedCollections) { "Unsupported wallet collection." }
            require(it.documentId.isNotBlank()) { "A record ID is required." }
        }
        dao.upsertAll(records)
    }

    suspend fun clearUser(uid: String) {
        require(uid.isNotBlank()) { "A signed-in user is required." }
        dao.deleteAllForUser(uid)
    }
}
