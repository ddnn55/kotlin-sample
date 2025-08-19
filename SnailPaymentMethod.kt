package co.dn5.snailjet.app.snailcore

abstract class SnailPaymentMethod(
    val nonce: String,
    val type: String,
    val isNativePaymentMethod: Boolean
): MakesProps {
    override fun toProps(ps: PropsSerializer) {
        ps.put("nonce", nonce)
        ps.put("type", type)
    }
}
