package screens

import co.dn5.snailjet.app.snailcore.*

class PhotoScreen(
    private val appState: AppState
): Screen {
    override val name = "PhotoScreen"

    override fun handleAndroidBackPressed(state: AppState): HandlerStatus {
        state.screen = HomeScreen(state)
        return HandlerStatus.DidHandle
    }

    override fun toProps(ps: PropsSerializer) {
        super.toProps(ps)
        ps.put("options", object : MakesProps {
            override fun toProps(ps: PropsSerializer) {
                ps.put("postcardOrder", appState.postcardOrder())
            }
        })

    }
}