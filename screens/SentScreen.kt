package screens

import co.dn5.snailjet.app.snailcore.*

class SentScreen(val historyEntry: HistoryEntry?): Screen {
    override val name: String = "SentScreen"

    override fun handleEvent(eventName: String) {

    }

    override fun handleAndroidBackPressed(state: AppState): HandlerStatus {
        state.goFromSuccessScreenToHomeScreen()
        return HandlerStatus.DidHandle
    }

    override fun toProps(ps: PropsSerializer) {
        super.toProps(ps)
        ps.put("options", object : MakesProps {
            override fun toProps(ps: PropsSerializer) {
                ps.put("maybeHistoryEntry", historyEntry)
            }
        })
    }
}