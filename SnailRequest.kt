package co.dn5.snailjet.app.snailcore

import kotlinx.serialization.Serializable

@Serializable
data class BraintreePaymentNonce(val braintreeNonce: String)

enum class AppPlatform(val platform: String) {
    IOS("ios"),
    ANDROID("android")
}

@Serializable
data class Demographics(
    val appPlatform: AppPlatform,
    val appVersion: String,
    val appBuild: String
)

@Serializable
data class SnailRequest(
    val product: String,
    val bitmaps: JobBitmaps,
    val note: String,
    val toAddresses: Array<PostalAddress>,

    val quoteSeen: Int,

    val payment: BraintreePaymentNonce,

//    val demographics: Demographics,

    val live: Boolean,
    val overrideTransactionAmount: String?
)
