package co.dn5.snailjet.app.snailcore

import kotlinx.serialization.Serializable

class AddressProblems: MakesProps {
    var name: String? = null
    var line1: String? = null
    var line2: String? = null
    var city: String? = null
    var state: String? = null
    var postalCode: String? = null
    var country: String? = null

    override fun toProps(ps: PropsSerializer) {
        if(      name != null) { ps.put("name",       name) }
        if(     line1 != null) { ps.put("line1",      line1) }
        if(     line2 != null) { ps.put("line2",      line2) }
        if(      city != null) { ps.put("city",       city) }
        if(     state != null) { ps.put("state",      state) }
        if(postalCode != null) { ps.put("postalCode", postalCode) }
        if(   country != null) { ps.put("country",    country) }
    }

    fun count(): Int {
        var count = 0
        if(name != null) {
            count++
        }
        if(line1 != null) {
            count++
        }
        if(line2 != null) {
            count++
        }
        if(city != null) {
            count++
        }
        if(state != null) {
            count++
        }
        if(postalCode != null) {
            count++
        }
        if(country != null) {
            count++
        }
        return count
    }
}

@Serializable
data class PostalAddress(
    var name: String = "",
    var line1: String = "",
    var line2: String = "",
    var city: String = "",
    var state: String = "",
    var postalCode: String = "",
    var country: String = ""
): MakesProps {
    override fun toProps(ps: PropsSerializer) {
        ps.put("name",       name)
        ps.put("line1",      line1)
        ps.put("line2",      line2)
        ps.put("city",       city)
        ps.put("state",      state)
        ps.put("postalCode", postalCode)
        ps.put("country",    country)
    }

    fun shortText(): String {
        if (name.isNotEmpty()) {
            return name
        }
        else if(line1.isNotEmpty()) {
            return line1
        }
        else if(city.isNotEmpty()) {
            return city
        }
        else if(state.isNotEmpty()) {
            return state
        }
        else if(postalCode.isNotEmpty()) {
            return postalCode
        }
        else if(country.isNotEmpty()) {
            return country
        }
        else {
            return ""
        }
    }

    fun text(uppercase: Boolean = false, newlines: Boolean = true): String {
        val intermediate: String = arrayOf(

            name + "\n",
            line1 + "\n",
            line2 + "\n",

            arrayOf(
                city,
                state
            ).filter {
                it.isNotBlank()
            }.joinToString(", ")
                    + if (postalCode.isNotBlank()) " $postalCode" else "",

            "\n$country"

        ).filter {
            it.isNotBlank()
        }.joinToString("")
            .replace("\n", if(newlines) { "\n" } else { ", " })

        return if(uppercase) {
            intermediate.uppercase().trim()
        }
        else {
            intermediate.trim()
        }
    }
}

@Serializable
data class AnnotatedPostalAddress(
    var address: PostalAddress = PostalAddress(),
    var flagUserMightBeAndroidSingleStringAddress: Boolean = false
): MakesProps {

    fun copy() = AnnotatedPostalAddress(
        address.copy(),
        flagUserMightBeAndroidSingleStringAddress
    )

    override fun toProps(ps: PropsSerializer) {
        ps.put("address", address)
        ps.put("text", address.text(uppercase = false, newlines = false))

        ps.put("isValid", isValid())
        ps.put("problems", problems())

        ps.put("flagUserMightBeAndroidSingleStringAddress", flagUserMightBeAndroidSingleStringAddress)
    }

    fun isValid(): Boolean {
        return problems().count() == 0
    }

    fun problems(): AddressProblems {
        var problems = AddressProblems()

        if(address.name.isBlank()) {
            problems.name = "Required"
        }
        else if(address.name.length > 40) {
            problems.name = "Too long"
        }

        if(address.line1.isBlank()) {
            problems.line1 = "Required"
        }
        else if(address.line1.length > 64) {
            problems.line1 = "Too long"
        }

        if(address.city.isBlank()) {
            problems.city = "Required"
        }
        else if(address.city.length > 200) {
            problems.city = "Too long"
        }

        // Lob requires a return address for international mail.
        // we would need to implement return address in the UI and backend
        // to support international delivery of postcards.
        if(address.country != "US") {
            problems.country = "We only deliver to the US right now"
        }

        if(address.country == "US") {

            if(address.state.isBlank()) {
                problems.state = "US state required"
            }

            gentlyNormalizeUsPostalCode()
            if(address.postalCode.length != 5 && address.postalCode.length != 10) {
                problems.postalCode = "US zip must be 5 or 9 digits"
            }
        }
        else {
            if(address.postalCode.length > 40) {
                problems.postalCode = "Too long"
            }
        }

        if(address.country.isBlank()) {
            problems.country = "Required"
        }
        return problems
    }

    private fun gentlyNormalizeUsPostalCode() {
        var normalizedPostalCode = ""
        for (c in 0 until address.postalCode.length) {
            if(c == 5) {
                normalizedPostalCode = "$normalizedPostalCode-"
            }
            when (address.postalCode[c]) {
                '0', '1', '2', '3', '4', '5', '6', '7', '8', '9' ->
                    normalizedPostalCode = "$normalizedPostalCode${address.postalCode[c]}"
            }
        }
        address.postalCode = normalizedPostalCode
    }

    fun normalized(): AnnotatedPostalAddress {
        val stateObj = lookupUsState(address.state)
        if(stateObj != null && arrayOf(
                "",
                "us",
                "usa",
                "unitedstates",
                "theunitedstates",
                "unitedstatesofamerica",
                "theunitedstatesofamerica"
                // this is clearly redonculous.. actually iOS provides ISO country codes.
                // modern Android provides empty state and empty country.
                // older Android provides possibly non empty state(region), possibly non empty country, in what format?
                // wait, wow, the Android 7.0 device i'm on now collects separate address fields, but does not even
                // have a country field!?!?
            ).indexOf(stem(address.country)) > -1) {
            return AnnotatedPostalAddress(
                PostalAddress(address.name, address.line1, address.line2, address.city, stateObj.abbreviation, address.postalCode, "US")
            )
        }
        else {
            return AnnotatedPostalAddress(
                PostalAddress(address.name, address.line1, address.line2, address.city, address.state, address.postalCode, address.country),
                flagUserMightBeAndroidSingleStringAddress
            )
        }
    }

    fun clear() {
        address = PostalAddress()
        flagUserMightBeAndroidSingleStringAddress = false
    }
}

class LabeledPostalAddress(
    val label: String,
    val address: AnnotatedPostalAddress
): MakesProps {
    override fun toProps(ps: PropsSerializer) {
        ps.put("label", label)
        ps.put("addressText", address.address.text())
    }
}
