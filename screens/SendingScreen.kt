package screens

import co.dn5.snailjet.app.snailcore.*

class SendingScreen(private val appState: AppState, var progress: Double) : Screen {
    override val name = "SendingScreen"

//    override fun handleEvent(eventName: String) {
//        when (eventName) {
//            "userPressedBack" -> {
//                appState.screen = HomeScreen(appState)
//            }
//            else -> {
//                // should not be here
//            }
//        }
//    }
//
    override fun handleAndroidBackPressed(state: AppState): HandlerStatus {
        return HandlerStatus.DidHandle
    }

    override fun toProps(ps: PropsSerializer) {
        super.toProps(ps)
        ps.put("options", object : MakesProps {
            override fun toProps(ps: PropsSerializer) {
                    ps.put("progress", progress)
            }
        })
    }
}