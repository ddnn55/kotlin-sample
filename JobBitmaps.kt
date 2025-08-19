package co.dn5.snailjet.app.snailcore

import kotlinx.serialization.Serializable

@Serializable
data class JobBitmaps(val front: TypedString, val back: TypedString)
