package co.dn5.snailjet.app.snailcore

class Bounds(var left: Double, var top: Double, var right: Double, var bottom: Double) {

    val width
        get() = right - left

    val height
        get() = bottom - top

    fun scaled(factor: Double) = Bounds(
        left * factor,
        top * factor,
        right * factor,
        bottom * factor
    )
}
