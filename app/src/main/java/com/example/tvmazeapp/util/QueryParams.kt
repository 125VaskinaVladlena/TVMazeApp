package com.example.tvmazeapp.util

import org.json.JSONObject

/**
 * Tiny helper for the JSON blob stored in search_history.query_params.
 * Avoids pulling in extra dependencies for one-off serialisation.
 */
object QueryParams {

    fun encode(query: String): String =
        JSONObject().put("query", query).toString()

    fun decode(json: String): String? = runCatching {
        JSONObject(json).optString("query").takeIf { it.isNotBlank() }
    }.getOrNull()
}
