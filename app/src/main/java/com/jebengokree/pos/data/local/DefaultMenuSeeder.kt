package com.jebengokree.pos.data.local

import com.jebengokree.pos.data.local.entity.CategoryEntity
import com.jebengokree.pos.data.local.entity.ProductEntity

/**
 * Mengisi daftar menu resmi Warung Jebeng Okree secara idempoten (tidak menduplikasi
 * dan tidak menghapus produk yang sudah dibuat sendiri oleh pemilik).
 */
object DefaultMenuSeeder {
    private val catalog: Map<String, List<Pair<String, Long>>> = linkedMapOf(
        "Menu Nasi" to listOf(
            "Nasi Betutu Kampung" to 35_000L,
            "Nasi Betutu Bakar Kampung" to 32_000L,
            "Nasi Betutu Bakar Horn" to 20_000L,
            "Nasi Ayam Bacem Bakar Kampung" to 32_000L,
            "Nasi Ayam Bacem Goreng" to 30_000L,
            "Nasi Ayam Bacem Bakar Horn" to 18_000L,
            "Nasi + Ayam Bacem Sambal Gami" to 20_000L,
            "Nasi Koloke" to 25_000L
        ),
        "Ayam & Lauk" to listOf(
            "Ayam Betutu Kampung" to 35_000L,
            "Ayam Betutu Horn" to 25_000L,
            "Ayam Bacem Sambal Gami" to 20_000L,
            "Ayam Bacem Bakar" to 18_000L,
            "Ayam Bacem Goreng" to 18_000L,
            "Ayam Laos" to 18_000L,
            "Ayam Goreng Sambal Pencit" to 22_000L,
            "Paru Sambal Gami" to 20_000L
        ),
        "Soto, Rawon & Kesrut" to listOf(
            "Soto Mini" to 8_000L,
            "Soto Babat" to 18_000L,
            "Soto Daging" to 20_000L,
            "Rawon" to 20_000L,
            "Kesrut Kampung" to 25_000L,
            "Kesrut Horn" to 20_000L,
            "Kesrut Kikil" to 22_000L
        ),
        "Seblak" to listOf(
            "Seblak Biasa" to 15_000L,
            "Seblak Rambak" to 18_000L,
            "Seblak Telur Orak Arik" to 18_000L,
            "Seblak Pentol Mercon" to 20_000L,
            "Seblak Pentol Urat" to 20_000L,
            "Seblak Pentol Jamur" to 20_000L,
            "Seblak Spagety" to 20_000L,
            "Seblak Siomay" to 20_000L,
            "Seblak Jumbo" to 25_000L,
            "Seblak Kerang" to 25_000L
        ),
        "Level Pedas Seblak" to listOf(
            "Seblak Level 1 (Gratis)" to 0L,
            "Seblak Level 2" to 1_000L,
            "Seblak Level 3" to 2_000L
        ),
        "Topping Seblak" to listOf(
            "Bakso Ikan" to 1_000L,
            "Shrimp Tail" to 2_000L,
            "Chicken Wings" to 3_000L,
            "Snow Strip" to 1_000L,
            "Dumpling Keju" to 2_000L,
            "Sosis" to 2_000L,
            "Odeng" to 1_500L,
            "Scallop" to 2_000L,
            "Ceker" to 2_000L,
            "Telur" to 3_000L,
            "Enoki" to 2_000L,
            "Squid Flower" to 3_000L,
            "Bakso Udang" to 1_000L,
            "Selada" to 1_000L
        ),
        "Teh & Jeruk" to listOf(
            "Teh (Panas/Es)" to 4_000L,
            "Teh Tawar (Panas/Es)" to 3_000L,
            "Jeruk Manis (Panas/Es)" to 6_000L,
            "Jeruk Nipis (Panas/Es)" to 5_000L
        ),
        "Minuman Sachet" to listOf(
            "Good Day (Panas/Es)" to 7_000L,
            "Milo (Panas/Es)" to 8_000L,
            "Es Nutrisari" to 5_000L
        ),
        "Minuman Segar" to listOf(
            "Es Dawet" to 8_000L,
            "Es Kuwut" to 8_000L,
            "Sirup Markisa" to 6_000L,
            "Sirup Kopi" to 6_000L,
            "Sirup Limau" to 7_000L,
            "Sirup Cincau" to 7_000L
        ),
        "Minuman Tradisional" to listOf(
            "Beras Kencur" to 8_000L,
            "Temulawak" to 8_000L,
            "Gula Asem" to 8_000L,
            "Wedang Jahe" to 8_000L,
            "Wedang Jahe Gula Aren" to 10_000L
        ),
        "Kopi" to listOf(
            "Kopi Susu" to 6_000L,
            "Kopi Hitam" to 4_000L,
            "White Coffee" to 5_000L
        ),
        "Air Mineral" to listOf(
            "Air Mineral 600 ml" to 4_000L,
            "Air Mineral 220 ml" to 1_500L
        )
    )

    suspend fun seedIfNeeded(db: AppDatabase) {
        val catDao = db.categoryDao()
        val prodDao = db.productDao()
        for ((catName, items) in catalog) {
            val catId = catDao.findByName(catName)?.id ?: catDao.insert(CategoryEntity(name = catName))
            for ((itemName, price) in items) {
                if (prodDao.findByName(itemName) == null) {
                    prodDao.insert(
                        ProductEntity(
                            categoryId = catId,
                            name = itemName,
                            price = price,
                            stock = 50,
                            minStock = 5,
                            isActive = true
                        )
                    )
                }
            }
        }
    }
}
