package com.example.tvmazeapp.presentation.navigation

/**
 * Centralised route definitions.
 *
 * The custom `myapp://` and `https://tvmazeapp.example.com` deep links resolve to:
 *  - myapp://search?q=<query>           → SearchRoute with prefilled query
 *  - myapp://show/<id>                  → DetailRoute
 *  - https://tvmazeapp.example.com/...  → SearchRoute (parsing handled in MainActivity)
 */
object Routes {
    const val SEARCH = "search"
    const val DETAIL = "detail"
    const val HISTORY = "history"

    const val ARG_SHOW_ID = "showId"
    const val ARG_INITIAL_QUERY = "initialQuery"

    fun searchWithQuery(query: String): String =
        "$SEARCH?$ARG_INITIAL_QUERY=" + java.net.URLEncoder.encode(query, "UTF-8")

    fun detail(showId: Int): String = "$DETAIL/$showId"
}
