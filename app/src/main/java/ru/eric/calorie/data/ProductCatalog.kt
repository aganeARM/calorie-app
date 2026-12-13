package ru.eric.calorie.data

import ru.eric.calorie.domain.Product

/** Built-in food database. Values are per 100 g. */
object ProductCatalog {

    val products: List<Product> = listOf(
        Product("oatmeal", "Овсянка на молоке", 145.0, 5.2, 3.8, 21.0),
        Product("chicken_boiled", "Куриная грудка варёная", 165.0, 31.0, 3.6, 0.0),
        Product("chicken_fried", "Куриная грудка жареная", 210.0, 31.0, 8.0, 0.0),
        Product("egg", "Яйцо варёное", 155.0, 13.0, 11.0, 1.1),
        Product("rice", "Рис отварной", 130.0, 2.4, 0.2, 28.2),
        Product("buckwheat", "Гречка отварная", 110.0, 4.2, 1.1, 21.3),
        Product("pasta", "Макароны отварные", 131.0, 5.0, 1.1, 25.0),
        Product("potato", "Картофель отварной", 82.0, 2.0, 0.4, 17.0),
        Product("salad", "Салат овощной", 60.0, 1.5, 4.0, 4.0),
        Product("bread", "Хлеб белый", 265.0, 8.0, 3.2, 49.0),
        Product("cheese", "Сыр твёрдый", 364.0, 25.0, 29.0, 2.0),
        Product("curd", "Творог 5%", 121.0, 17.0, 5.0, 3.0),
        Product("milk", "Молоко 3.2%", 60.0, 3.0, 3.2, 4.7),
        Product("yogurt", "Йогурт натуральный", 66.0, 5.0, 3.5, 4.0),
        Product("apple", "Яблоко", 52.0, 0.4, 0.2, 14.0),
        Product("banana", "Банан", 89.0, 1.5, 0.2, 21.0),
        Product("orange", "Апельсин", 47.0, 0.9, 0.1, 12.0),
        Product("chocolate", "Шоколад молочный", 535.0, 7.6, 30.0, 59.0),
        Product("chips", "Чипсы", 536.0, 6.0, 34.0, 52.0),
        Product("cookie", "Печенье", 417.0, 6.0, 20.0, 63.0),
        Product("coffee", "Кофе с молоком", 40.0, 1.5, 1.5, 4.0)
    )

    fun search(query: String, custom: List<Product>): List<Product> {
        val all = products + custom
        if (query.isBlank()) return all
        val q = query.trim().lowercase()
        return all.filter { it.name.lowercase().contains(q) }
    }
}
