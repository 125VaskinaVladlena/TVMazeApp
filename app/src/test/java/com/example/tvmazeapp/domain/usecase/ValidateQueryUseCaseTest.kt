package com.example.tvmazeapp.domain.usecase

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ValidateQueryUseCaseTest {

    private val useCase = ValidateQueryUseCase()

    @Test
    fun `valid plain text returns Valid with trimmed query`() {
        val result = useCase("  Sherlock  ")
        assertThat(result).isEqualTo(ValidateQueryUseCase.Result.Valid("Sherlock"))
    }

    @Test
    fun `null input is rejected`() {
        val result = useCase(null)
        assertThat(result).isInstanceOf(ValidateQueryUseCase.Result.Invalid::class.java)
    }

    @Test
    fun `blank input is rejected`() {
        val result = useCase("    ")
        assertThat(result).isInstanceOf(ValidateQueryUseCase.Result.Invalid::class.java)
    }

    @Test
    fun `query with control characters is rejected`() {
        val result = useCase("foo\u0000bar")
        assertThat(result).isInstanceOf(ValidateQueryUseCase.Result.Invalid::class.java)
    }

    @Test
    fun `query exceeding max length is rejected`() {
        val long = "a".repeat(ValidateQueryUseCase.MAX_LEN + 1)
        val result = useCase(long)
        assertThat(result).isInstanceOf(ValidateQueryUseCase.Result.Invalid::class.java)
    }

    @Test
    fun `https url with q parameter extracts the query`() {
        val result = useCase("https://example.com/search?q=breaking%20bad&page=1")
        assertThat(result).isEqualTo(ValidateQueryUseCase.Result.Valid("breaking bad"))
    }

    @Test
    fun `https url without q parameter falls back to last path segment`() {
        val result = useCase("https://example.com/show/sherlock")
        assertThat(result).isEqualTo(ValidateQueryUseCase.Result.Valid("sherlock"))
    }

    @Test
    fun `myapp scheme url with q extracts the query`() {
        val result = useCase("myapp://search?q=Friends")
        assertThat(result).isEqualTo(ValidateQueryUseCase.Result.Valid("Friends"))
    }
}
