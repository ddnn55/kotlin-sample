package co.dn5.snailjet.app.snailcore

//import io.ktor.client.HttpClient
//import io.ktor.client.request.get
import co.dn5.snailjet.app.snailcore.http.HttpRequestCanceller
//import kotlinx.io.core.String
import kotlinx.serialization.*
import kotlinx.serialization.json.Json


const val POSTCARD_PRICING_URL = "https://snailjet-pricing.storage.googleapis.com/v1.json"



class Pricing(private val nativeServices: NativeServicesProvider, private val onDidUpdatePriceList: () -> Unit) {

    interface Product {
        val key: String
    }
    class FourBySix: Product {
        override val key = "4x6"
    }

    @Serializable
    data class PriceList(val by_product_and_country: Map<String, Map<String, Int>>)

    private var cancel: HttpRequestCanceller? = null

    private var priceList: PriceList? = null

    fun update(onSuccess: () -> Unit = {}) {
        cancel?.invoke()

        nativeServices.getPricesJson(
            onSuccess = { jsonString ->
                try {
                    nativeServices.logInfo("Pricing", "did get jsonString of length ${jsonString.length}")
                    priceList = Json.decodeFromString(PriceList.serializer(), jsonString)
                    onDidUpdatePriceList()
                    onSuccess()
                }
                catch (e: Exception) {
                    nativeServices.logError("Pricing", "exception while trying to GET, parse, or signal update of pricing JSON: $e")
                }
            },
            onFailure = {
                nativeServices.logWarning("Pricing", "exception while trying to GET, parse, or signal update of pricing JSON: $it")
            }
        )

    }

    fun getQuote(postcardOrder: PostcardOrder): Int? {
        val eachRecipientQuote = postcardOrder.toAddresses.map { toAddress ->
            getQuote(postcardOrder.product, toAddress.address.country)
        }
        var totalQuote = 0
        for (quote in eachRecipientQuote) {
            if (quote == null) {
                return null
            }
            else {
                totalQuote = totalQuote + quote
            }
        }
        return totalQuote
    }

    fun getQuote(product: Product, country: String): Int? {
        val priceList = priceList
        return if(priceList != null) {
            val priceByCountry = priceList.by_product_and_country[product.key]
            if (priceByCountry != null) {
                priceByCountry[country]
            }
            else {
                null
            }
        } else {
            null
        }
    }
}
