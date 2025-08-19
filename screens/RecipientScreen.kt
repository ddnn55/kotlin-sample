package screens

import co.dn5.snailjet.app.snailcore.*

class RecipientScreen(
    private val appState: AppState,
    val addressIndex: Int? = null
): Screen {
    override val name = "RecipientScreen"

    val address = if (addressIndex != null) appState.postcardOrder().toAddresses[addressIndex].copy() else AnnotatedPostalAddress()
//    var showAddressInput: Boolean = addressIndex != null
    var addressInput: AddressInput = AddressInput(address)

    override fun handleAndroidBackPressed(state: AppState): HandlerStatus {
        if(addressInput.modal != null) {
            addressInput.modal = null
        }
        else {
            if(addressIndex != null) {
                state.screen = HomeScreen(appState)
            }
            else {
                state.screen = ToScreen(appState)
            }
        }
        return HandlerStatus.DidHandle
    }

    override fun toProps(ps: PropsSerializer) {
        super.toProps(ps)
        ps.put("options", object : MakesProps {
            override fun toProps(ps: PropsSerializer) {
                ps.put("address", address)
//                ps.put("recentTos", appState.recentTos)
//                ps.put("showAddressInput", showAddressInput)
//                if(showAddressInput) {
                    ps.put("addressInput", addressInput)
//                }
            }
        })
    }
}
