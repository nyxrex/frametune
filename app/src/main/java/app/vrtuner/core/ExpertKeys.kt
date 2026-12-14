package app.vrtuner.core

object ExpertKeys {
    // toybox grep -a on the APK only finds ~22; strings finds all 917.
    const val SOURCE_CMD = "strings /apex/com.meta.xr/priv-app/VrDriver/VrDriver.apk | grep -o 'debug\\.oculus\\.[A-Za-z0-9_.]*' | sort -u"

    /** grep output → keys without prefix, unique, sorted and allowed (no Guardian). */
    fun parse(grepOutput: String): List<String> = grepOutput.lineSequence()
        .map { it.trim().removePrefix(Commands.PREFIX).trimEnd('.') }
        .filter { it.isNotEmpty() && Commands.isAllowedKey(it) }
        .distinct().sorted().toList()
}
