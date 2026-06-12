package com.vireon.customs.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.vireon.customs.core.database.converter.TypeConverters as CustomTypeConverters
import com.vireon.customs.core.database.dao.*
import com.vireon.customs.core.database.entity.*

@Database(
    entities = [
        DeclarationEntity::class,
        DeclarationItemEntity::class,
        HsCommodityEntity::class,
        FxRateEntity::class,
        DocumentEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(CustomTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun declarationDao(): DeclarationDao
    abstract fun hsCommodityDao(): HsCommodityDao
    abstract fun fxRateDao(): FxRateDao
    abstract fun documentDao(): DocumentDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        const val DATABASE_NAME = "customs_pro.db"
    }
}