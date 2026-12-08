package com.sweetmesoft.kmpbase.tools

import com.sweetmesoft.kmpbase.controls.alerts.PopupHandler
import com.sweetmesoft.kmpbase.objects.ApiContentType
import com.sweetmesoft.kmpbase.objects.ErrorResponse
import com.sweetmesoft.kmpbase.objects.GenericResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.onDownload
import io.ktor.client.plugins.timeout
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.delete
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsBytes
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.Parameters
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.http.setCookie
import io.ktor.utils.io.ByteReadChannel
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.Json

expect fun createHttpClient(timeout: Long = 30000): HttpClient

class NetworkException(
    val statusCode: Int,
    val title: String,
    val detail: String,
    val rawBody: String = "",
    cause: Throwable? = null
) : IllegalStateException(
    buildString {
        append("HTTP ")
        append(statusCode)
        if (title.isNotBlank()) {
            append(" (")
            append(title)
            append(")")
        }
        if (detail.isNotBlank()) {
            append(": ")
            append(detail)
        }
    },
    cause
)

object NetworkUtils {
    @PublishedApi
    internal val sharedHttpClient: HttpClient by lazy {
        createHttpClient(30000)
    }

    @PublishedApi
    internal val errorJson: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
    }

    @PublishedApi
    internal fun HttpRequestBuilder.applyStandardConfig(
        timeout: Long,
        contentType: ApiContentType,
        bearer: String,
        headers: Map<String, String>
    ) {
        timeout {
            requestTimeoutMillis = timeout
            connectTimeoutMillis = timeout
            socketTimeoutMillis = timeout
        }
        contentType(contentType.contentType)
        this.headers.append(
            "CurrentDate",
            Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).toString()
        )
        this.headers.append("Language", getCurrentLanguage())
        if (bearer.isNotEmpty()) {
            this.headers.append("Authorization", "Bearer $bearer")
        }
        headers.forEach { (key, value) ->
            this.headers.append(key, value)
        }
    }

    @PublishedApi
    internal fun HttpRequestBuilder.applyRequestBody(
        body: Any?,
        contentType: ApiContentType
    ) {
        if (contentType == ApiContentType.FormUrlEncoded) {
            val formParams = when (body) {
                null -> Parameters.Empty
                is Parameters -> body
                is Map<*, *> -> Parameters.build {
                    body.forEach { (key, value) ->
                        if (key != null && value != null) {
                            append(key.toString(), value.toString())
                        }
                    }
                }
                else -> throw IllegalArgumentException(
                    "For ApiContentType.FormUrlEncoded, request body must be a Map or io.ktor.http.Parameters (got ${body::class.simpleName})."
                )
            }
            setBody(FormDataContent(formParams))
        } else if (body != null) {
            setBody(body)
        }
    }

    suspend inline fun <reified T> get(
        url: String,
        showLoading: Boolean = true,
        bearer: String = "",
        headers: Map<String, String> = emptyMap(),
        timeout: Long = 30000,
        contentType: ApiContentType = ApiContentType.Json
    ): Result<GenericResponse<T>> {
        var loadingActive = false
        try {
            if (showLoading) {
                PopupHandler.showLoading()
                loadingActive = true
            }
            val response = sharedHttpClient.get(url) {
                applyStandardConfig(timeout, contentType, bearer, headers)
            }
            if (loadingActive) {
                PopupHandler.hideLoading()
                loadingActive = false
            }
            return handleResponse(false, response)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Result.failure(e)
        } finally {
            if (loadingActive) {
                PopupHandler.hideLoading()
            }
        }
    }

    suspend inline fun <reified T> post(
        url: String,
        body: Any? = null,
        showLoading: Boolean = true,
        bearer: String = "",
        headers: Map<String, String> = emptyMap(),
        timeout: Long = 30000,
        contentType: ApiContentType = ApiContentType.Json
    ): Result<GenericResponse<T>> {
        var loadingActive = false
        try {
            if (showLoading) {
                PopupHandler.showLoading()
                loadingActive = true
            }
            val response = sharedHttpClient.post(url) {
                applyStandardConfig(timeout, contentType, bearer, headers)
                applyRequestBody(body, contentType)
            }
            if (loadingActive) {
                PopupHandler.hideLoading()
                loadingActive = false
            }
            return handleResponse(false, response)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Result.failure(e)
        } finally {
            if (loadingActive) {
                PopupHandler.hideLoading()
            }
        }
    }

    suspend inline fun <reified T> put(
        url: String,
        body: Any? = null,
        showLoading: Boolean = true,
        bearer: String = "",
        headers: Map<String, String> = emptyMap(),
        timeout: Long = 30000,
        contentType: ApiContentType = ApiContentType.Json
    ): Result<GenericResponse<T>> {
        var loadingActive = false
        try {
            if (showLoading) {
                PopupHandler.showLoading()
                loadingActive = true
            }
            val response = sharedHttpClient.put(url) {
                applyStandardConfig(timeout, contentType, bearer, headers)
                applyRequestBody(body, contentType)
            }
            if (loadingActive) {
                PopupHandler.hideLoading()
                loadingActive = false
            }
            return handleResponse(false, response)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Result.failure(e)
        } finally {
            if (loadingActive) {
                PopupHandler.hideLoading()
            }
        }
    }

    suspend inline fun <reified T> patch(
        url: String,
        body: Any? = null,
        showLoading: Boolean = true,
        customHeaders: Map<String, String> = emptyMap(),
        bearer: String = "",
        timeout: Long = 30000,
        contentType: ApiContentType = ApiContentType.Json
    ): Result<GenericResponse<T>> {
        var loadingActive = false
        try {
            if (showLoading) {
                PopupHandler.showLoading()
                loadingActive = true
            }
            val response = sharedHttpClient.patch(url) {
                applyStandardConfig(timeout, contentType, bearer, customHeaders)
                applyRequestBody(body, contentType)
            }
            if (loadingActive) {
                PopupHandler.hideLoading()
                loadingActive = false
            }
            return handleResponse(false, response)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Result.failure(e)
        } finally {
            if (loadingActive) {
                PopupHandler.hideLoading()
            }
        }
    }

    suspend inline fun <reified T> delete(
        url: String,
        showLoading: Boolean = true,
        bearer: String = "",
        headers: Map<String, String> = emptyMap(),
        timeout: Long = 30000,
        contentType: ApiContentType = ApiContentType.Json
    ): Result<GenericResponse<T>> {
        var loadingActive = false
        try {
            if (showLoading) {
                PopupHandler.showLoading()
                loadingActive = true
            }
            val response = sharedHttpClient.delete(url) {
                applyStandardConfig(timeout, contentType, bearer, headers)
            }
            if (loadingActive) {
                PopupHandler.hideLoading()
                loadingActive = false
            }
            return handleResponse(false, response)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Result.failure(e)
        } finally {
            if (loadingActive) {
                PopupHandler.hideLoading()
            }
        }
    }

    suspend fun downloadFileBytes(
        url: String,
        timeout: Long = 30000,
        showProgress: Boolean = true
    ): Result<ByteArray> {
        var progressActive = false
        try {
            if (showProgress) {
                PopupHandler.displayProgress()
                progressActive = true
            }
            val response = sharedHttpClient.get(url) {
                timeout {
                    requestTimeoutMillis = timeout
                    connectTimeoutMillis = timeout
                    socketTimeoutMillis = timeout
                }
                onDownload { bytesSentTotal, contentLength ->
                    if (showProgress && contentLength != null && contentLength > 0L) {
                        PopupHandler.updateProgress(
                            (bytesSentTotal.toFloat() / contentLength.toFloat()).coerceIn(0f, 1f)
                        )
                    }
                }
            }
            if (!response.status.isSuccess()) {
                val rawError = runCatching { response.bodyAsText() }.getOrDefault("")
                return Result.failure(
                    NetworkException(
                        statusCode = response.status.value,
                        title = response.status.description,
                        detail = rawError.ifBlank { "File download failed with HTTP ${response.status.value}." },
                        rawBody = rawError
                    )
                )
            }
            return Result.success(response.bodyAsBytes())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Result.failure(e)
        } finally {
            if (progressActive) {
                PopupHandler.hideProgress()
            }
        }
    }

    suspend fun downloadFile(url: String, timeout: Long = 30000): ByteReadChannel {
        val bytes = downloadFileBytes(url = url, timeout = timeout, showProgress = true)
            .getOrElse { throw it }
        return ByteReadChannel(bytes)
    }

    suspend fun downloadJsonResult(url: String, timeout: Long = 30000): Result<String> {
        try {
            val response = sharedHttpClient.get(url) {
                timeout {
                    requestTimeoutMillis = timeout
                    connectTimeoutMillis = timeout
                    socketTimeoutMillis = timeout
                }
            }
            val text = response.bodyAsText()
            if (!response.status.isSuccess()) {
                return Result.failure(
                    NetworkException(
                        statusCode = response.status.value,
                        title = response.status.description,
                        detail = text.ifBlank { "JSON download failed with HTTP ${response.status.value}." },
                        rawBody = text
                    )
                )
            }
            return Result.success(text)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    suspend fun downloadJson(url: String, timeout: Long = 30000): String {
        return downloadJsonResult(url = url, timeout = timeout)
            .getOrElse { throw it }
    }

    suspend inline fun <reified T> handleResponse(
        showLoading: Boolean,
        response: HttpResponse
    ): Result<GenericResponse<T>> {
        if (showLoading) {
            PopupHandler.hideLoading()
        }

        if (!response.status.isSuccess()) {
            val rawBody = try {
                response.bodyAsText()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ""
            }

            val parsedError = if (rawBody.isNotBlank()) {
                try {
                    errorJson.decodeFromString<ErrorResponse>(rawBody)
                } catch (_: Exception) {
                    null
                }
            } else {
                null
            }

            val title = parsedError?.title?.takeIf { it.isNotBlank() }
                ?: "HTTP ${response.status.value} ${response.status.description}".trim()
            val detail = parsedError?.detail?.takeIf { it.isNotBlank() }
                ?: rawBody.takeIf { it.isNotBlank() }?.take(500)
                ?: "Request failed with status ${response.status.value} (${response.status.description})."

            PopupHandler.displayAlert(title, detail)
            return Result.failure(
                NetworkException(
                    statusCode = response.status.value,
                    title = title,
                    detail = detail,
                    rawBody = rawBody
                )
            )
        }

        val parsedObj: T = if (T::class == Unit::class) {
            Unit as T
        } else if (
            T::class == String::class &&
            (response.status == HttpStatusCode.NoContent || response.status == HttpStatusCode.ResetContent)
        ) {
            "" as T
        } else {
            response.body<T>()
        }

        return Result.success(
            GenericResponse(
                obj = parsedObj,
                cookies = response.setCookie().map { "${it.name}:${it.value}" },
                status = response.status.value,
                headers = response.headers.entries().associate { entry ->
                    entry.key to entry.value
                }
            )
        )
    }
}
