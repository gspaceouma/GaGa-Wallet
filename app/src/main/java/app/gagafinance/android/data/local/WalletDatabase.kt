package app.gagafinance.android.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WalletRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class WalletDatabase : RoomDatabase() {
    abstract fun walletRecordDao(): WalletRecordDao

    companion object {
        @Volatile
        private var instance: WalletDatabase? = null

        fun getInstance(context: Context): WalletDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    WalletDatabase::class.java,
                    "gaga_wallet.db"
                ).build().also { instance = it }
            }
    }
}
