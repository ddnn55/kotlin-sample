package co.dn5.snailjet.app.snailcore

import kotlinx.serialization.builtins.ListSerializer
import screens.*

// import kotlinx.serialization.ImplicitReflectionSerializer
// import kotlinx.serialization.UnstableDefault
import kotlinx.serialization.json.Json
// import kotlinx.serialization.list

expect fun unixTime(): Double
expect fun <T>freeze(x: T): T
expect fun appPlatform(): AppPlatform

// TODO make this an interface instead because not implementing
// an abstract method in Swift does not cause a build error, it causes
// a runtime error you try to call the method. not implementing an interface,
// on the other hand, causes a build time error.
abstract class SnailJetApp(
    val nativeServices: NativeServicesProvider,
    private val functions: CommonFirebaseFunctions,
    val livePayment: Boolean
) {

    interface ChangeListener {
        fun newState(state: AppState)
    }

    abstract fun state(): AppState
    abstract fun tryRefreshBraintreeLastPaymentMethod()

    private var listeners = setOf<ChangeListener>()
    fun subscribe(listener: ChangeListener): () -> Unit {
        listeners = listeners.plus(listener)
        return {
            listeners = listeners.minus(listener)
        }
    }

    private val pricing = Pricing(nativeServices, onDidUpdatePriceList = {
        updateQuote(state().postcardOrder())
    })

    private fun updateQuote(postcardOrder: PostcardOrder) {
        state().postcardOrder().quoteCents = pricing.getQuote(postcardOrder)
        notifyListeners()
    }


    protected fun notifyListeners() {
        listeners.forEach { it.newState(state()) }
    }

    private val voidActions = hashMapOf(
        "ActionAppStarted" to {

            /**** normal *******/
            pricing.update()
        },
        "ActionNetworkBecameReachable" to {
            state().networkIsReachable = true
            pricing.update()
            if(state().userId != null) {
                tryRefreshBraintreeClientTokenAndLastPaymentMethod()
            }
            else {
                nativeServices.attemptSignInIfNecessary()
            }

            notifyListeners()
        },
        "ActionNetworkBecameUnreachable" to {
            state().networkIsReachable = false
            notifyListeners()
        },
        "userPressedMenuOpen" to {
            state().menu = MenuState(state().history)
            notifyListeners()
        },
        "userPressedMenuClose" to {
            state().menu = null
            notifyListeners()
        },
        "goToHomeScreen" to {
            state().screen = HomeScreen(state())
            notifyListeners()
        },
        "userPressedTo" to {
            state().screen = ToScreen(state())
            notifyListeners()
        },
        "userPressedPhoto" to {
            if(state().postcardOrder().frontImage() == null) {
                nativeServices.presentPhotoPicker()
            }
            else {
                state().screen = PhotoScreen(state())
                notifyListeners()
            }
        },
        "userPressedFrontEditorPreview" to {
            if(state().postcardOrder().frontImage() == null) {
                nativeServices.presentPhotoPicker()
            }
            else {
                state().screen = PhotoScreen(state())
                notifyListeners()
            }
        },
        "userPressedChangePhoto" to {
            nativeServices.presentPhotoPicker()
        },
        "userPressedNote" to {
            state().screen = NoteScreen(state())
            notifyListeners()
        },
        "userPressedRecipientScreenDone" to {
            state().screen = ToScreen(state())
            notifyListeners()
        },
        "userPressedAddressInputCancel" to {
            nativeServices.dismissKeyboard {
//                state().ifRecipientScreen { recipientScreen ->
//                    if(recipientScreen.addressIndex != null) {
//                        // editing already added address
//                        state().screen = ToScreen(state())
//                    }
//                    else {
//                        // editing new address
//                        recipientScreen.showAddressInput = false
//                    }
//                    notifyListeners()
//                }
                state().screen = HomeScreen(state())
                notifyListeners()
            }
        },
        "userPressedAddressInputDone" to {
            nativeServices.dismissKeyboard {
                state().ifRecipientScreen { recipientScreen ->
                    val addressInput = recipientScreen.addressInput
                    if(addressInput != null) {
                        if(addressInput.address.problems().count() > 0) {
                            addressInput.shouldShowProblems = true
                        }
                        else {
                            val newAddress = addressInput.address.copy()
                            if(recipientScreen.addressIndex != null) {
                                state().postcardOrder().toAddresses[recipientScreen.addressIndex] = newAddress
                            }
                            else {
                                state().postcardOrder().toAddresses.add(newAddress)
                            }
                            state().screen = HomeScreen(state())
                        }
                    }
                    else {
                        // shouldn't be here, but just in case, at least allow user to
                        // change the UI state, maybe they can recover.
                        state().screen = HomeScreen(state())
                    }
                    notifyListeners()
                }
            }
        },
        "setAddressInputModalNull" to fun () {
            state().ifRecipientScreen { recipientScreen ->
                recipientScreen.addressInput?.modal = null
                notifyListeners()
            }
        },
        "userPressedAddressListNew" to {
//            state().ifRecipientScreen {recipientScreen ->
//                recipientScreen.addressInput = AddressInput()
//                recipientScreen.showAddressInput = true
//                notifyListeners()
//            }
            val recipientScreen = RecipientScreen(state())
//            recipientScreen.addressInput =
//            recipientScreen.showAddressInput = true
            state().screen = recipientScreen
            notifyListeners()
        },
        "userPressedImportContact" to {
            nativeServices.showContactPicker()
        },
        "userPressedSingleStringAddressWarningOk" to {
            state().ifRecipientScreen { recipientScreen ->
                recipientScreen.address.flagUserMightBeAndroidSingleStringAddress = false
                notifyListeners()
            }
        },
        "userPressedAssignedAddress" to {
            nativeServices.showContextMenu(listOf(
                ContextMenuItem("Edit", "userPressedAssignedAddressContextMenuEdit"),
                ContextMenuItem("Clear", "userPressedAssignedAddressContextMenuClear")
            ))
        },
        "userPressedPreview" to {
            nativeServices.dismissKeyboard {
                prepareAndShowSendSheet()
            }
        },
        "userPressedSend1" to {
            prepareAndShowSendSheet()
        },
        "hideSendSheet" to {
            state().ifHomeScreen { homeScreen ->
                homeScreen.sendSheet = null
                notifyListeners()
            }
        },
        "userPressedNew" to  {
            state().goFromSuccessScreenToHomeScreen()
            notifyListeners()
        }
    )

    fun prepareAndShowSendSheet() {
        state().ifHomeScreen { homeScreen ->
            homeScreen.sendSheet = SendSheet(state())
            //        state().postcardOrder().renderFront()
            updateQuote(state().postcardOrder())
            if(state().activePaymentMethod() == null) {
                nativeServices.setActivePaymentMethodToAvailableNativePaymentMethod()
            }
            notifyListeners()
            nativeServices.attemptSignInIfNecessary()
        }
    }

    fun tryRefreshBraintreeClientTokenAndLastPaymentMethod(/*user: CommonFirebaseUser*/) {

        nativeServices.logInfo("SnailJetApp", "will call get-braintree-client-token-v1 to fetch braintreeClientToken")
        functions
            .getHttpsCallable("get-braintree-client-token-v1")
            .call(freeze(hashMapOf("live" to livePayment))) { result ->
                val braintreeClientToken = result?.data() as? String
                if(braintreeClientToken != null) {
                    state().braintreeClientToken = braintreeClientToken
                    notifyListeners()
                    nativeServices.logInfo("SnailJetApp", "did get braintreeClientToken")
                }
                else {
                    nativeServices.logError("SnailJetApp", "unable to get braintreeClientToken")
                }
                tryRefreshBraintreeLastPaymentMethod()
            }
    }

    private val intStringStringStringActions = hashMapOf(
        "userPressedSend" to fun(quoteCents: Int, paymentNonce: String, userId: String, braintreeClientToken: String) {

            val activePaymentMethod = state().activePaymentMethod()
            if(activePaymentMethod != null && activePaymentMethod.isNativePaymentMethod) {
                nativeServices.confirmNativePayment(
                    braintreeClientToken,
                    activePaymentMethod.type,
                    quoteCents,
                    state().postcardOrder().toAddresses.size,
                    userId
                )
            }
            else {
                submitJob(quoteCents, paymentNonce, userId)
            }

        }
    )

    fun setInitialFrontImageTransform(imageSize: SnailcoreBitmapSize) {
        val canvasSize = state().postcardOrder().frontPixelSize()

        // tall image is full width and centered vertically
        if(imageSize.aspect() < canvasSize.aspect()) {
            state().postcardOrder().frontImageTransform.scale = canvasSize.width.toFloat() / imageSize.width.toFloat()

            val postcardMiddleY = state().postcardOrder().frontPixelSize().height / 2.0
            val halfImageRenderHeight = imageSize.height * state().postcardOrder().frontImageTransform.scale / 2.0

            state().postcardOrder().frontImageTransform.upperLeft.x = 0F
            state().postcardOrder().frontImageTransform.upperLeft.y = (postcardMiddleY - halfImageRenderHeight).toFloat()
        }
        //wide image is full height and centered horizontally
        else {
            state().postcardOrder().frontImageTransform.scale = canvasSize.height.toFloat() / imageSize.height.toFloat()

            val postcardMiddleX = state().postcardOrder().frontPixelSize().width / 2.0
            val halfImageRenderWidth = imageSize.width * state().postcardOrder().frontImageTransform.scale / 2.0

            state().postcardOrder().frontImageTransform.upperLeft.y = 0F
            state().postcardOrder().frontImageTransform.upperLeft.x = (postcardMiddleX - halfImageRenderWidth).toFloat()
        }
    }

    fun submitJob(quoteCents: Int, paymentNonce: String, userId: String) {
//        state().ifHomeScreen { homeScreen ->
            state().screen = SendingScreen(state(), 0.0)
            notifyListeners()

            startJobSubmission(userId, quoteCents, paymentNonce, state().postcardOrder()) { error ->
                if(error != null) {
                    state().screen = HomeScreen(state())
                    notifyListeners()
                    oopsTryAgainOrDelete(
                        "Oops",
                        "Something went wrong. You were not charged.",
                        "startJobSubmission() failed: $error"
                    )
                }
            }
//        }
    }

    private val booleanActions = hashMapOf(
        "ActionLearnedInitialNetworkReachability" to fun (networkIsReachable: Boolean) {
            state().networkIsReachable = networkIsReachable
            notifyListeners()
        }
    )

    // 2025 this is not available at least at its old import path. do we need it?
    // @UnstableDefault
    private val stringActions = hashMapOf(
        "userPressedOrientationOption" to fun (orientationOptionKey: String) {
            state().postcardOrder().frontOrientation = orientationOptionKey
            val frontImageSize = state().postcardOrder().frontImage()?.size()
            if(frontImageSize != null) {
                setInitialFrontImageTransform(frontImageSize)
            }
            notifyListeners()
        },
        "userPressedHistoryEntry" to fun(id: String) {
            val mMenu = state().menu
            if(mMenu != null) {
                if (mMenu.expandedEntries.contains(id)) {
                    mMenu.expandedEntries = mMenu.expandedEntries.minus(id)
                }
                else {
                    mMenu.expandedEntries = mMenu.expandedEntries.plus(id)
                }
                notifyListeners()
            }
        },
        "userPressedRecentTo" to fun (toJson: String) {
            val postalAddresses: List<PostalAddress> = Json.decodeFromString(ListSerializer(PostalAddress.serializer()), toJson)
//            state().ifRecipientScreen { recipientScreen ->
            postalAddresses.forEach { postalAddress ->
                state().postcardOrder().toAddresses.add(AnnotatedPostalAddress(postalAddress))
            }

                state().screen = HomeScreen(state())
                notifyListeners()
//            }
        },
        "setToAddresses" to fun(toAddressesJson: String) {
            val toAddresses: List<PostalAddress> = Json.decodeFromString(ListSerializer(PostalAddress.serializer()), toAddressesJson)
            state().postcardOrder().toAddresses = ArrayList(toAddresses.map { AnnotatedPostalAddress(it) })
            notifyListeners()
        },
        "setAddressInputModal" to fun (value: String) {
            state().ifRecipientScreen { recipientScreen ->
                recipientScreen.addressInput?.modal = value
                notifyListeners()
            }
        },
        "ActionUserChangedNoteText" to fun (newNoteText: String) {
            state().postcardOrder().note = newNoteText
            notifyListeners()
        },
        "screenEvent" to fun(eventName: String) {
            state().screen?.handleEvent(eventName)
            notifyListeners()
        },
        "userPressedChoosePaymentMethod" to fun (braintreeClientToken: String) {
            nativeServices.showPaymentOptionsUi(braintreeClientToken) { success ->
                if(!success) {
                    tryRefreshBraintreeClientTokenAndLastPaymentMethod()
                    nativeServices.oopsError(
                        "Oops",
                        "Something went wrong. Please try again or contact support@dn5.co.",
                        "SnailJetApp: nativeServices.showPaymentOptionsUi() returned success = false"
                    )
                }
            }
        }
    )

    private val intActions = hashMapOf(
        "userPickedPostalAddressOption" to fun(addressOption: Int) {
            state().ifToScreen { toScreen ->
                val addressOptions = toScreen.addressOptions
                toScreen.addressOptions = null
                if(addressOptions != null && addressOption < addressOptions.size) {
                    proposeAddress(addressOptions[addressOption].address)
                }
                notifyListeners()
            }
        },
        "userPressedRecipientAddress" to fun(recipientAddressIndex: Int) {
            state().screen = RecipientScreen(state(), recipientAddressIndex)
            notifyListeners()
        },
        "userPressedRemoveRecipientAddress" to fun(recipientAddressIndex: Int) {
            val address = state().postcardOrder().toAddresses[recipientAddressIndex]
            if(address != null) {
                nativeServices.promptPositiveNegativeChoice(
                    "Remove ${address.address.name}?",
                    "${address.address.name} will be removed from this order, but not from your heart.",
                    NativeServicesProvider.Choice("Cancel") {
                    },
                    NativeServicesProvider.Choice("Remove") {
                        state().postcardOrder().toAddresses.removeAt(recipientAddressIndex)
                        notifyListeners()
                    }
                )

            }
        }
    )

    private val stringStringActions = hashMapOf(
        "userChangedToAddressField" to fun (key: String, value: String) {
            state().ifRecipientScreen { recipientScreen ->
                val addressInput = recipientScreen.addressInput
                if(addressInput != null) {
                    when(key) {
                        "name" -> addressInput.address.address.name = value
                        "line1" -> {
                            addressInput.address.address.line1 = value
                            addressInput.address.flagUserMightBeAndroidSingleStringAddress = false
                        }
                        "line2" -> addressInput.address.address.line2 = value
                        "city" -> addressInput.address.address.city = value
                        "state" -> addressInput.address.address.state = value
                        "postalCode" -> addressInput.address.address.postalCode = value
                        "country" -> {
                            if ((value == "US" || addressInput.address.address.country == "US") && value != addressInput.address.address.country) {
                                addressInput.address.address.state = ""
                            }
                            addressInput.address.address.country = value
                        }
                    }
                    notifyListeners()
                }
                else {
                    nativeServices.logWarning("userChangedToAddressField", "state().addressInput is null! cannot handle user's action")
                }
            }
        }
    )

    private val doubleDoubleDoubleActions = hashMapOf(
        "setFrontImageTransform" to fun (scale: Double, upperLeftX: Double, upperLeftY: Double) {
            state().postcardOrder().frontImageTransform.scale = scale.toFloat()
            state().postcardOrder().frontImageTransform.upperLeft.x = upperLeftX.toFloat()
            state().postcardOrder().frontImageTransform.upperLeft.y = upperLeftY.toFloat()
            notifyListeners()
        }
    )

    fun dispatch(actionName: String) {
        voidActions[actionName]?.invoke()
    }

    fun dispatch(actionName: String, boolean: Boolean) {
        booleanActions[actionName]?.invoke(boolean)
    }

    fun dispatch(actionName: String, a: String) {
        stringActions[actionName]?.invoke(a)
    }

    fun dispatch(actionName: String, a: Int) {
        nativeServices.logDebug("SnailJetApp", "dispatch($actionName, $a)")
        intActions[actionName]?.invoke(a)
    }

    fun dispatch(actionName: String, a: Int, b: String, c: String, d: String) {
        intStringStringStringActions[actionName]?.invoke(a, b, c, d)
    }

    fun dispatch(actionName: String, a: String, b: String) {
        stringStringActions[actionName]?.invoke(a, b)
    }

    fun dispatch(actionName: String, a: Double, b: Double, c: Double) {
        doubleDoubleDoubleActions[actionName]?.invoke(a, b, c)
    }

    fun onAuthChanged(userId: String?) {
        state().userId = userId
        notifyListeners()
    }

    fun onContactPickerResult(labeledAddresses: List<LabeledPostalAddress>) {
        when(labeledAddresses.size) {
            0 -> nativeServices.oopsError("No Mailing Address", "The contact you picked has no mailing address. Add a mailing address in Contacts, then try again.", "User picked contact with 0 postal addresses.")
            1 -> {
//                val mStep = Step2Address()
//                state().screen = mStep
//                if(labeledAddresses[0].address.flagUserMightBeAndroidSingleStringAddress) {
//                    val addressInput = AddressInput(
//                        labeledAddresses[0].address.copy(),
//                        labeledAddresses[0].address.address.copy(),
//                        false
//                    )
//                    addressInput.address.address.line1 = ""
//                    addressInput.address.flagUserMightBeAndroidSingleStringAddress = false
//
//                    mStep.addressInput = addressInput
//                    mStep.showAddressInput = true
//                    notifyListeners()
//                }
//                else {
                nativeServices.runOnUiThread {
                    proposeAddress(labeledAddresses[0].address)
                }
//            }
            }
            else -> {
                state().screen = ToScreen(state(), addressOptions = labeledAddresses)
                nativeServices.runOnUiThread {
                    notifyListeners()
                }
            }
        }
    }

    private fun proposeAddress(address: AnnotatedPostalAddress) {
        // simulate user entering address in order to surface
        // any validity issues and allow user to fix them
//        state().ifToScreen { toScreen ->
//            recipientScreen.addressInput = AddressInput(
//                address.copy().normalized()
//            )
//            recipientScreen.showAddressInput = true
//            dispatch("userPressedAddressInputDone")
//        }
        val recipientScreen = RecipientScreen(state())
        recipientScreen.addressInput = AddressInput(address.copy().normalized())
//        recipientScreen.showAddressInput = true
        state().screen = recipientScreen
        dispatch("userPressedAddressInputDone")
    }

    private var runningJobPostcardOrder: PostcardOrder? = null
    private var runningJobUserId: String? = null

    private val json = Json {
        encodeDefaults = true // Ensure default values are included in the JSON output
    }

    // 2025 this ImplicitReflectionSerializer is not available, at least not at its old import path. do we need it?
    // @UseExperimental(ImplicitReflectionSerializer::class)
    private fun startJobSubmission(userId: String, quoteCents: Int, braintreeNonce: String, postcardOrder: PostcardOrder, completion: (Error?) -> Unit) {

        val jobBitmaps = postcardOrder.jobBitmaps()
        if(jobBitmaps == null) {
            completion(Error("postcard.jobBitmaps() returned null"))
            return
        }
        var overrideTransactionAmount: String? = null
        val snailRequest = SnailRequest(

            postcardOrder.product.key,
            jobBitmaps,
            postcardOrder.note,
            postcardOrder.toAddresses.map { it.address }.toTypedArray(),

            quoteCents,

            BraintreePaymentNonce(braintreeNonce),

//            Demographics(appPlatform(), appVersion, appBuild),
            livePayment,
            overrideTransactionAmount
        )
        // must pass serializer explicitly or we get runtime "reflection not implemented"
        // error on iOS
        val requestString = json.encodeToString(SnailRequest.serializer(), snailRequest)

        runningJobUserId = userId
        runningJobPostcardOrder = postcardOrder

        nativeServices.runJob(
            userId,
            "${postcardOrder.id}.json",
            "users/${userId}/errors-v2/${postcardOrder.id}",
            "users/${userId}/sent-v2/${postcardOrder.id}",
            requestString,
            onProgress = { progress ->
                state().ifSendingScreen { sendingScreen ->
                    sendingScreen.progress = progress
                    notifyListeners()
                }
            },
            onFailure = { userErrorMessage, systemErrorMessage ->
                oopsTryAgainOrDelete(
                    "Oops",
                    userErrorMessage,
                    "runJob returned failure: $systemErrorMessage"
                )
            }
        )
    }

    fun onJobError(error: Map<String, Any>?) {
        if(error == null) {
            oopsTryAgainOrDelete(
                "Something went wrong",
                "Please try again. If the problem persists, please contact support@dn5.co",
                "cryptic something went wrong, jobResultSnapshotListener got snapshot.data == null"
            )
        }
        else {
                val errorToShowUser = (error["errorToShowUser"] as? String) ?: "Something went wrong."
                val quotePriceMismatch = error["quotePriceMismatch"] ?: false
                if (quotePriceMismatch == true) {
                    runningJobPostcardOrder?.quoteCents = null
                    notifyListeners()
                    pricing.update()
                    oopsTryAgainOrDelete(
                        "Send Failed",
                        errorToShowUser,
                        "'Send Failed', '$errorToShowUser', ${error["systemError"]}"
                    )
                }
                else {
                    val recoveryType = error["recoveryType"] as? String
                    val alertTitle = (error["errorToShowUserTitle"] as? String) ?: "Something went wrong"
                    if(recoveryType == "OK") {
                        state().postcardOrder().changeToNewId()
                        state().resetActivePaymentMethod()
//                        state().ifHomeScreen { homeScreen ->
//                            homeScreen.sendSheet = null
////                            state().screen = SendSheet(state(), executing = false)
//                        }
                        state().screen = HomeScreen(state())
                        notifyListeners()
                        tryRefreshBraintreeClientTokenAndLastPaymentMethod()
                        nativeServices.oopsError(
                            alertTitle,
                            errorToShowUser,
                            "${error["systemError"]}, user ${runningJobUserId}, postcard ${runningJobPostcardOrder?.id}"
                        )
                    }
                    else {
                        oopsTryAgainOrDelete(
                            alertTitle,
                            (error["errorToShowUser"] as? String) ?: "If this problem persists, please contact support@dn5.co",
                            "${error["systemError"]}, user ${runningJobUserId}, postcard ${runningJobPostcardOrder?.id}"
                        )
                    }
                }

            nativeServices.logDebug("jobErrorDocListener", "error is ${error}")
        }
        runningJobPostcardOrder = null
        runningJobUserId = null

    }

    fun onJobSent(historyEntry: HistoryEntry?) {

            state().resetActivePaymentMethod()
            state().resetPostcardOrder()
            state().screen = SentScreen(historyEntry)
            notifyListeners()
            tryRefreshBraintreeClientTokenAndLastPaymentMethod()

    }

    private fun oopsTryAgainOrDelete(title: String, message: String, systemLog: String) {

        state().postcardOrder().changeToNewId()
        state().resetActivePaymentMethod()
//        state().ifHomeScreen { homeScreen ->
//            homeScreen.sendSheet = null
            state().screen = HomeScreen(state())
//        }
        notifyListeners()
        tryRefreshBraintreeClientTokenAndLastPaymentMethod()

        nativeServices.promptPositiveNegativeChoice(title, message,
            NativeServicesProvider.Choice("Try Again") {

            },
            NativeServicesProvider.Choice("Delete") {
                nativeServices.logDebug("SnailJetApp", "will call startOver()")
                startOver()
            }
        )
        nativeServices.logError("oopsTryAgainOrDelete", "Showed Try Again or Delete, $systemLog, user saw $title: $message")
    }

    private fun startOver() {
        state().resetPostcardOrder()
        state().screen = HomeScreen(state())
        notifyListeners()
        tryRefreshBraintreeClientTokenAndLastPaymentMethod()
    }

    fun onRecentTosChange(recentTos: List<AddressList>) {
        state().recentTos = recentTos
        if (state().screen is RecipientScreen) {
            notifyListeners()
        }
    }

    fun onHistoryChange(history: List<HistoryEntry>) {
        state().history = history
        val mMenu = state().menu
        if (mMenu != null) {
            mMenu.history = history
            notifyListeners()
        }
    }

    fun userPickedPhotoCallerWillNotifyListeners() {
        if(state().screen is HomeScreen) {
            state().screen = PhotoScreen(state())
        }
    }
}

interface CommonFirebaseFunctions {
    fun getHttpsCallable(name: String): CommonHttpsCallable
}

interface CommonHttpsCallable {
    fun call(data: Any, completionHandler: (CommonHttpsCallableResult?) -> Unit)
    fun call(completionHandler: (CommonHttpsCallableResult?) -> Unit)
}

interface CommonHttpsCallableResult {
    fun data(): Any?
}

interface CommonFirebaseFirestore {
    fun document(path: String): CommonDocumentReference
}

typealias CommonDocumentSnapshotListener = (CommonDocumentSnapshot?, CommonFirestoreError?) -> Unit

interface CommonFirestoreError {

}

interface CommonDocumentSnapshot {
    fun exists(): Boolean
    fun data(): Map<String, Any>?
}

typealias CommonDocumentSnapshotListenerUnsubscriber = () -> Unit

interface CommonDocumentReference {
    fun collection(path: String): CommonCollectionReference
    fun addSnapshotListener(listener: CommonDocumentSnapshotListener): CommonDocumentSnapshotListenerUnsubscriber
}

interface CommonCollectionReference {
    fun document(path: String): CommonDocumentReference
}
