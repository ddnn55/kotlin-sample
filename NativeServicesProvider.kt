package co.dn5.snailjet.app.snailcore

interface NativeServicesProvider {
    fun presentPhotoPicker()
    fun oopsError(title: String, message: String, systemLog: String)
    fun promptPositiveNegativeChoice(title: String, message: String, positive: Choice, negative: Choice)

    class Choice(val buttonText: String, val onPress: () -> Unit = {})

    fun randomUUID(): String
    fun whitePixel(): SnailcoreBitmap

    fun runJob(
        userId: String,
        userRelativePath: String,
        errorFirestorePath: String,
        historyEntryFirestorePath: String,
        text: String,
        onProgress: (Double) -> Unit,
        onFailure: (userErrorMessage: String, systemErrorMessage: String) -> Unit
    )
    fun runOnUiThread(action: () -> Unit)
    fun showPaymentOptionsUi(braintreeClientToken: String, completion: (Boolean) -> Unit)

    fun logError(tag: String, msg: String)
    fun logWarning(tag: String, msg: String)
    fun logInfo(tag: String, msg: String)
    fun logDebug(tag: String, msg: String)

    fun dismissKeyboard(completion: () -> Unit = {})
    fun getPricesJson(onSuccess: (String) -> Unit, onFailure: (Exception) -> Unit)

    fun showContactPicker()
    fun showContextMenu(items: List<ContextMenuItem>)
    fun attemptSignInIfNecessary()
    fun setActivePaymentMethodToAvailableNativePaymentMethod()
    fun confirmNativePayment(braintreeClientToken: String, type: String, quoteCents: Int, unitCount: Int, userId: String)

}

class ContextMenuItem(val label: String, val actionName: String)
