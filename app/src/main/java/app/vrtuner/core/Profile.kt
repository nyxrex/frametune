package app.vrtuner.core

import kotlinx.serialization.Serializable

/** `values`: key without the `debug.oculus.` prefix → value. A missing key = "keep". */
@Serializable
data class Profile(val id: String, val name: String, val builtIn: Boolean, val values: Map<String, String>)
