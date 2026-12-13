package ru.eric.calorie.domain

/** Sex is needed by the Mifflin-St Jeor formula. */
enum class Sex(val key: String) {
    MALE("male"),
    FEMALE("female");

    companion object {
        fun fromKey(key: String?): Sex = entries.firstOrNull { it.key == key } ?: MALE
    }
}
