package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.NumberFormat
import java.util.Locale

@Entity(tableName = "products")
data class CosmeticProduct(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val priceCents: Long,
    val category: String,
    val description: String = "",
    val imageRef: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

object CosmeticCategories {
    const val ALL = "All"
    const val SKINCARE = "Skincare"
    const val LIPS = "Lips"
    const val FACE = "Face"
    const val FRAGRANCE = "Fragrance"
    const val EYES = "Eyes"

    val storefrontFilters = listOf(ALL, SKINCARE, LIPS, FACE, FRAGRANCE, EYES)
    val publishOptions = listOf(SKINCARE, LIPS, FACE, FRAGRANCE, EYES)
}

object BundledImages {
    const val PREFIX_DRAWABLE = "drawable://"
    const val SERUM = "${PREFIX_DRAWABLE}serum"
    const val LIPSTICK = "${PREFIX_DRAWABLE}lipstick"
    const val COMPACT = "${PREFIX_DRAWABLE}compact"
}

fun formatPrice(priceCents: Long): String {
    val format = NumberFormat.getCurrencyInstance(Locale.US)
    return format.format(priceCents / 100.0)
}
