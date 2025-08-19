package co.dn5.snailjet.app.snailcore

import kotlinx.coroutines.CancellationException

class SignInFailed : CancellationException("SignInFailed CancellationException") {

}
