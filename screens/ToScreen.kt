package screens

import co.dn5.snailjet.app.snailcore.*



class ToScreen(
    private val appState: AppState,
    var addressOptions: List<LabeledPostalAddress>? = null
): Screen {
    override val name = "ToScreen"

    override fun handleAndroidBackPressed(state: AppState): HandlerStatus {
        state.screen = HomeScreen(appState)
        return HandlerStatus.DidHandle
    }

    override fun toProps(ps: PropsSerializer) {
        super.toProps(ps)
        ps.put("options", object : MakesProps {
            override fun toProps(ps: PropsSerializer) {
                ps.put("recentTos", subtract(appState.recentTos, appState.postcardOrder().toAddresses))
                ps.put("toAddresses", appState.postcardOrder().toAddresses)
                val mAddressOptions = addressOptions
                if(mAddressOptions != null) {
                    ps.put("addressOptions", mAddressOptions)
                }
            }
        })
    }

    private fun subtract(
        a: List<AddressList>,
        b: ArrayList<AnnotatedPostalAddress>
    ): List<AddressList> {
        var bSet: Set<PostalAddress> = setOf()
        b.forEach { address ->
            bSet = bSet.plus(address.address)
        }
        var subtracted: ArrayList<AddressList> = arrayListOf()
        var subtractedSet: Set<AddressList> = setOf()
        a.forEach { recentTo ->
            var recentToSubtracted = AddressList()
            recentTo.addresses.forEach { address ->
                if(!bSet.contains(address)) {
                    recentToSubtracted = recentToSubtracted.plus(address)
                }
            }
            if(recentToSubtracted.count() > 0 && !subtractedSet.contains(recentToSubtracted)) {
                subtracted.add(recentToSubtracted)
                subtractedSet = subtractedSet.plus(listOf(recentToSubtracted))
            }
        }
        return subtracted
    }
}
