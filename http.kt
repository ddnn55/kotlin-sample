package co.dn5.snailjet.app.snailcore.http


class HttpRetryPolicy(val initialTimeoutMs: Int, val numRetries: Int, val backoffMultiplier: Float)
typealias HttpRequestCanceller = () -> Unit
class HttpResponse(val body: String)
class HttpError()

typealias HttpResponseHandler = (HttpError?, HttpResponse?) -> Unit





