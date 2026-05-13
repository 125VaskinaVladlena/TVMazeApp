package com.example.tvmazeapp.domain.usecase

import javax.inject.Inject

/**
 * Validates and sanitises a query string before it is dispatched.
 * Used for both manual user input AND data arriving from share / deep links.
 */
class ValidateQueryUseCase @Inject constructor() {

    sealed class Result {
        data class Valid(val query: String) : Result()
        data class Invalid(val reason: String) : Result()
    }

    operator fun invoke(rawInput: String?): Result {
        if (rawInput.isNullOrBlank()) return Result.Invalid("Empty query")
        val trimmed = rawInput.trim()
        if (trimmed.length > MAX_LEN) return Result.Invalid("Query too long")

        // Block obvious junk / control characters
        if (trimmed.any { it.isISOControl() }) {
            return Result.Invalid("Query contains control characters")
        }

        // If a URL is given, try extracting a meaningful term from it
        val maybeQuery = extractFromUrl(trimmed) ?: trimmed
        if (maybeQuery.isBlank()) return Result.Invalid("Empty query")
        if (maybeQuery.length < MIN_LEN) return Result.Invalid("Query too short")

        return Result.Valid(maybeQuery)
    }

    /**
     * If the input is a URL we try to extract either a `q=` query parameter
     * or the last path segment.  This makes the share-target use-case work
     * cleanly when other apps share a link.
     */
    private fun extractFromUrl(input: String): String? {
        if (!input.startsWith("http://") && !input.startsWith("https://") && !input.startsWith("myapp://")) {
            return null
        }
        return runCatching {
            val withoutScheme = input.substringAfter("://", input)
            // Try to find ?q=
            val queryPart = withoutScheme.substringAfter('?', "")
            if (queryPart.isNotEmpty()) {
                queryPart.split('&')
                    .map { it.split('=', limit = 2) }
                    .firstOrNull { it.size == 2 && (it[0] == "q" || it[0] == "query") }
                    ?.get(1)
                    ?.let { return@runCatching java.net.URLDecoder.decode(it, "UTF-8") }
            }
            // Otherwise: last path segment
            val pathOnly = withoutScheme.substringBefore('?')
            pathOnly.substringAfterLast('/').takeIf { it.isNotBlank() }
                ?.let { java.net.URLDecoder.decode(it, "UTF-8") }
        }.getOrNull()
    }

    companion object {
        const val MIN_LEN = 1
        const val MAX_LEN = 100
    }
}
