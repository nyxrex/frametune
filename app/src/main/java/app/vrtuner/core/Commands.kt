package app.vrtuner.core

/** Builds shell commands. The only door to the shell: everything goes through here, validated. */
object Commands {
    const val PREFIX = "debug.oculus."
    private val KEY = Regex("^[A-Za-z0-9_.]+$")
    private val VALUE = Regex("^[A-Za-z0-9_.,:-]{0,64}$")
    private val BLOCKED = listOf("guardian", "boundary")

    fun isAllowedKey(key: String): Boolean =
        KEY.matches(key) && !key.startsWith(".") && ".." !in key && BLOCKED.none { key.contains(it, ignoreCase = true) }

    fun isSafeValue(v: String): Boolean = VALUE.matches(v)

    /** One command: sets `values` and clears the keys from `previouslySet` that are gone. */
    fun apply(values: Map<String, String>, previouslySet: Set<String>): String {
        values.forEach { (k, v) ->
            require(isAllowedKey(k)) { "Clave no permitida: $k" }
            require(isSafeValue(v)) { "Value not allowed for $k" }
        }
        val dropped = (previouslySet - values.keys).sorted()
        return (values.map { (k, v) -> "setprop $PREFIX$k $v" } + dropped.map(::clear)).joinToString("; ")
    }

    fun reset(keys: Set<String>): String = keys.sorted().joinToString("; ") { clear(it) }

    private fun clear(key: String): String {
        require(isAllowedKey(key)) { "Clave no permitida: $key" }
        return "setprop $PREFIX$key ''"
    }
}
