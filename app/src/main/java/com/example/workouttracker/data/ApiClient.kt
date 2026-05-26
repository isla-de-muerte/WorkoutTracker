package com.example.workouttracker.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.RedirectResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.statement.bodyAsText
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class ApiException(
    message: String
) : RuntimeException(message)

object ApiClient {
    const val BASE_URL = "http://10.0.2.2:8080"

    private val jsonParser = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    val client = HttpClient(Android) {
        expectSuccess = true

        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    prettyPrint = true
                }
            )
        }

        install(Logging) {
            logger = Logger.DEFAULT
            level = LogLevel.BODY
        }

        HttpResponseValidator {
            handleResponseExceptionWithRequest { exception, _ ->
                val message = when (exception) {
                    is ClientRequestException -> {
                        parseErrorMessage(exception.response.bodyAsText())
                    }

                    is ServerResponseException -> {
                        parseErrorMessage(exception.response.bodyAsText())
                    }

                    is RedirectResponseException -> {
                        "Ошибка перенаправления запроса"
                    }

                    else -> {
                        exception.message ?: "Ошибка запроса"
                    }
                }

                throw ApiException(message)
            }
        }
    }

    private fun parseErrorMessage(body: String): String {
        return try {
            val element = jsonParser.parseToJsonElement(body)
            val error = element.jsonObject["error"]?.jsonPrimitive?.content

            if (error.isNullOrBlank()) {
                "Ошибка запроса"
            } else {
                error
            }
        } catch (_: Exception) {
            body.ifBlank {
                "Ошибка запроса"
            }
        }
    }
}