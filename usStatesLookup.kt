package co.dn5.snailjet.app.snailcore

private val stemRe = Regex("[^A-Za-z]")
fun stem(term: String) = stemRe.replace(term, "").lowercase()

fun lookupUsState(term: String) = usStatesLookup[stem(term)]
