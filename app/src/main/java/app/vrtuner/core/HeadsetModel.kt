package app.vrtuner.core

/** `rates`: Hz accepted by `debug.oculus.refreshRate`, measured on the headset (Android's Display does not report them all). Empty = use the Display's. */
enum class HeadsetModel(val label: String, val rates: List<Int> = emptyList()) {
    QUEST_2("Quest 2", listOf(72, 80, 90, 120)),
    QUEST_3("Quest 3"),
    QUEST_3S("Quest 3S", listOf(72, 80, 90, 96, 100, 120)),
    QUEST_PRO("Quest Pro"),
    UNKNOWN("Desconocido");

    companion object {
        /** `product` = Build.PRODUCT / ro.product.name. */
        fun fromProduct(product: String): HeadsetModel = when (product.lowercase()) {
            "hollywood" -> QUEST_2
            "eureka" -> QUEST_3
            "panther" -> QUEST_3S
            "seacliff" -> QUEST_PRO
            else -> UNKNOWN
        }
    }
}
