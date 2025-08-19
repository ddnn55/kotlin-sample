package co.dn5.snailjet.app.snailcore

expect fun platformName(): String

enum class HandlerStatus {
    DidHandle, DidNotHandle
}

interface PropsSerializer {
    fun put(key: String, value: Boolean)
    fun put(key: String, value: String?)
    fun put(key: String, value: Double)
    fun put(key: String, value: Int?)
    fun put(key: String, value: MakesProps?)
    fun put(key: String, value: List<MakesProps>)
    fun putStrings(key: String, value: Array<String>)
    fun put(key: String, value: Set<String>)
    fun putNull(key: String)
}

interface MakesProps {
    fun toProps(ps: PropsSerializer)
}

interface Screen: MakesProps {
    val name: String

    fun handleEvent(eventName: String) {}
    fun handleAndroidBackPressed(state: AppState): HandlerStatus

    override fun toProps(ps: PropsSerializer) {
        ps.put("name", name)
    }
}

data class UnitStatus(val success: Boolean): MakesProps {
    override fun toProps(ps: PropsSerializer) {
        ps.put("success", success)
    }
}

data class RecipientDoc(
    var success: Boolean? = null,
    var toAddress: PostalAddress? = null
)

class RecentToDoc {
    var addresses: List<PostalAddress>? = null
}
class RecipientsDoc {
    var recipients: List<RecipientDoc>? = null
}

data class AddressList(val addresses: List<PostalAddress> = listOf()) : MakesProps {
    override fun toProps(ps: PropsSerializer) {
        ps.put("addresses", addresses)
    }

    fun plus(address: PostalAddress): AddressList {
        return AddressList(addresses.plus(address))
    }

    fun count(): Int {
        return addresses.count()
    }
}

data class Recipient(val status: UnitStatus, val toAddress: PostalAddress): MakesProps {
    override fun toProps(ps: PropsSerializer) {
        ps.put("status", status)
        ps.put("toAddress", toAddress)
    }
}

data class HistoryEntry(
    val id: String,
    val date: String,
    val note: String,
    val thumbnailLocator: FirebaseStorageLocator?,
    val recipients: List<Recipient>
) : MakesProps {
    override fun toProps(ps: PropsSerializer) {
        ps.put("id", id)
        ps.put("date", date)
        ps.put("note", note)
        ps.put("thumbnailLocator", thumbnailLocator)
        ps.put("recipients", recipients)
    }
}

data class FirebaseStorageLocator(val bucketName: String, val path: String): MakesProps {
    override fun toProps(ps: PropsSerializer) {
        ps.put("bucketName", bucketName)
        ps.put("path", path)
    }
}

interface CommonFirebaseUser {
    val uid: String
}
