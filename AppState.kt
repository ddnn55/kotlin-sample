package co.dn5.snailjet.app.snailcore

import screens.*

abstract class AppState(val livePayment: Boolean): MakesProps {

    var menu: MenuState? = null
//    var uiTheme: String? = "dark"
    var uiTheme: String? = "light"

    var braintreeClientToken: String? = null
    var userId: String? = null

    var networkIsReachable: Boolean? = null
    var screen: Screen? = null
    var recentTos: List<AddressList> = listOf()
    var history: List<HistoryEntry> = listOf()

    fun readyToConfirmSend() = postcardOrder().frontImage() != null && postcardOrder().toAddresses.size > 0 && postcardOrder().toAddressesAreAllValid()

    fun handleAndroidBackPressed(): HandlerStatus {
        return if(menu != null) {
            menu = null
            HandlerStatus.DidHandle
        } else {
            val mScreen = screen
            return mScreen?.handleAndroidBackPressed(this) ?: HandlerStatus.DidHandle
        }
    }

    fun ifToScreen(doWithToScreen: (ToScreen) -> Unit) {
        val mScreen = screen
        if(mScreen is ToScreen) {
            doWithToScreen(mScreen)
        }
    }

    fun ifHomeScreen(doWithHomeScreen: (HomeScreen) -> Unit) {
        val mScreen = screen
        if(mScreen is HomeScreen) {
            doWithHomeScreen(mScreen)
        }
    }

    fun ifSendingScreen(doWithSendingScreen: (SendingScreen) -> Unit) {
        val mScreen = screen
        if(mScreen is SendingScreen) {
            doWithSendingScreen(mScreen)
        }
    }

    fun ifRecipientScreen(doWithRecipientScreen: (RecipientScreen) -> Unit) {
        val mScreen = screen
        if(mScreen is RecipientScreen) {
            doWithRecipientScreen(mScreen)
        }
    }

    abstract fun activePaymentMethod(): SnailPaymentMethod?
    abstract fun resetActivePaymentMethod()

    abstract fun postcardOrder(): PostcardOrder
    abstract fun resetPostcardOrder()

    override fun toProps(ps: PropsSerializer) {

        ps.put("uiTheme", uiTheme)

        when(networkIsReachable) {
            null  -> ps.putNull( "networkIsReachable")
            false -> ps.put("networkIsReachable", false)
            true  -> ps.put("networkIsReachable", true)
        }

        ps.put("activePaymentMethod", activePaymentMethod())
        ps.put("braintreeClientToken", braintreeClientToken)
        ps.put("userId", userId)

        ps.put("showMenu", menu != null)
        ps.put("menu", menu)

        ps.put("screen", screen)

        ps.put("postcardOrder", postcardOrder())

        ps.put("live", livePayment)
    }

    fun goFromSuccessScreenToHomeScreen() {
        screen = HomeScreen(this)
        resetPostcardOrder()
    }


}