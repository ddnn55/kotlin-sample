package screens

import co.dn5.snailjet.app.snailcore.*

class HomeScreen(
    private val appState: AppState
): Screen {
    override val name = "HomeScreen"

    var sendSheet: SendSheet? = null

    override fun handleAndroidBackPressed(state: AppState): HandlerStatus {
        if(sendSheet != null) {
            sendSheet = null
        }
        return HandlerStatus.DidHandle
    }

    override fun toProps(ps: PropsSerializer) {
        super.toProps(ps)
        ps.put("options", object : MakesProps {
            override fun toProps(ps: PropsSerializer) {
                ps.put("showSendButton", appState.readyToConfirmSend())
                ps.putStrings("shortToAddresses", appState.postcardOrder().abbreviatedToAddresses() )
                ps.put("toAddresses", appState.postcardOrder().toAddresses)
                ps.put("postcardOrder", appState.postcardOrder())
                ps.put("showFrontPreview", appState.postcardOrder().frontImage() != null)
                ps.put("showBackPreview", appState.postcardOrder().noteIsNotEmpty())
                ps.put("sendSheet", sendSheet)
            }
        })

    }
}