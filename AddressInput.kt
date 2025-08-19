package co.dn5.snailjet.app.snailcore

class AddressInput(
    var address: AnnotatedPostalAddress = AnnotatedPostalAddress(),
    var pickedAndroidSingleStringAddress: PostalAddress? = null,
    var shouldShowProblems: Boolean = false,
    var modal: String? = null
): MakesProps {

    override fun toProps(ps: PropsSerializer) {
        ps.put("address", address)
        ps.put("pickedAndroidSingleStringAddress", pickedAndroidSingleStringAddress)
        ps.put("shouldShowProblems", shouldShowProblems)
        ps.put("modal", modal)
    }
}
