package co.dn5.snailjet.app.snailcore

import kotlinx.serialization.Serializable

@Serializable
data class TypedString(val type: String, val value: String)
