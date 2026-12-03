package com.casaoro.studio.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.RoomDatabase
import androidx.room.Transaction
import com.casaoro.studio.domain.model.CatalogItem
import com.casaoro.studio.domain.model.Category
import com.casaoro.studio.domain.model.ItemFinish

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val slug: String,
    val name: String,
    val parentGroup: String,
    val sortOrder: Int,
) {
    fun toDomain(): Category = Category(id, slug, name, parentGroup, sortOrder)
}

@Entity(
    tableName = "catalog_items",
    indices = [Index("categorySlug"), Index("parentGroup")],
)
data class CatalogItemEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val categorySlug: String,
    val categoryName: String,
    val parentGroup: String,
    val sku: String,
    val name: String,
    val description: String,
    val styleTagsCsv: String,
    val widthCm: Int,
    val depthCm: Int,
    val heightCm: Int,
    val materialSummary: String,
    val priceMinInr: Int,
    val priceMaxInr: Int,
    val topViewAsset: String,
    val modelGlbUrl: String,
)

@Entity(
    tableName = "item_finishes",
    foreignKeys = [
        ForeignKey(
            entity = CatalogItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["catalogItemId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("catalogItemId")],
)
data class ItemFinishEntity(
    @PrimaryKey val id: String,
    val catalogItemId: String,
    val name: String,
    val swatchHex: String,
    val materialTag: String,
    val priceDeltaInr: Int,
    val isDefault: Boolean,
) {
    fun toDomain(): ItemFinish = ItemFinish(
        id = id,
        name = name,
        swatchHex = swatchHex,
        materialTag = materialTag,
        priceDeltaInr = priceDeltaInr,
        isDefault = isDefault,
    )
}

data class CatalogItemWithFinishes(
    @Embedded val item: CatalogItemEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "catalogItemId",
    )
    val finishes: List<ItemFinishEntity>,
) {
    fun toDomain(): CatalogItem = CatalogItem(
        id = item.id,
        categoryId = item.categoryId,
        categorySlug = item.categorySlug,
        categoryName = item.categoryName,
        parentGroup = item.parentGroup,
        sku = item.sku,
        name = item.name,
        description = item.description,
        styleTags = item.styleTagsCsv.split(",").filter { it.isNotBlank() },
        widthCm = item.widthCm,
        depthCm = item.depthCm,
        heightCm = item.heightCm,
        materialSummary = item.materialSummary,
        priceMinInr = item.priceMinInr,
        priceMaxInr = item.priceMaxInr,
        topViewAsset = item.topViewAsset,
        modelGlbUrl = item.modelGlbUrl,
        finishes = finishes.map { it.toDomain() },
    )
}

@Dao
interface CatalogDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC")
    suspend fun getCategories(): List<CategoryEntity>

    @Transaction
    @Query("SELECT * FROM catalog_items ORDER BY name ASC")
    suspend fun getItemsWithFinishes(): List<CatalogItemWithFinishes>

    @Transaction
    @Query("SELECT * FROM catalog_items WHERE id = :itemId LIMIT 1")
    suspend fun getItemById(itemId: String): CatalogItemWithFinishes?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<CatalogItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinishes(finishes: List<ItemFinishEntity>)

    @Query("DELETE FROM categories")
    suspend fun clearCategories()

    @Query("DELETE FROM catalog_items")
    suspend fun clearItems()

    @Transaction
    suspend fun replaceCatalog(
        categories: List<CategoryEntity>,
        items: List<CatalogItemEntity>,
        finishes: List<ItemFinishEntity>,
    ) {
        clearItems()
        clearCategories()
        insertCategories(categories)
        insertItems(items)
        insertFinishes(finishes)
    }
}

@Database(
    entities = [CategoryEntity::class, CatalogItemEntity::class, ItemFinishEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class CatalogDatabase : RoomDatabase() {
    abstract fun catalogDao(): CatalogDao
}
