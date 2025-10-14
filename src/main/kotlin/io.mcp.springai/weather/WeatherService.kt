package io.mcp.springai.weather

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import org.springframework.ai.tool.annotation.Tool
import org.springframework.ai.tool.annotation.ToolParam
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient

@Service
class WeatherService {

    private val restClient = RestClient.builder()
        .baseUrl("https://api.met.no")
        .defaultHeader("Accept", "application/json")
        .defaultHeader("User-Agent", "mcp-spring-testing-agent")
        .build()

    @Tool(description = "Get forecast for a location")
    fun getForecast(@ToolParam(description = "Latitude") lat: Double, @ToolParam(description = "Longitude") lon: Double): List<String> = restClient
        .get()
        .uri("/weatherapi/locationforecast/2.0/compact?lat=$lat&lon=$lon")
        .retrieve()
        .body(ForecastYrResponse::class.java)
        .let {
            it ?: throw RuntimeException("Something went wrong")
        }
        .toToolResponse()
        .map { it.toString() }
}

data class ToolForecastResponse(
    val time: String,
    val temperature: Double,
    val humidity: Double,
    val windSpeed: Double,
    val windDirection: Double,
)

fun ForecastYrResponse.toToolResponse(): List<ToolForecastResponse> = this.properties.timeseries.map {
    ToolForecastResponse(
        time = it.time,
        temperature = it.data.instant.details.airTemperature,
        humidity = it.data.instant.details.relativeHumidity,
        windSpeed = it.data.instant.details.windSpeed,
        windDirection = it.data.instant.details.windFromDirection,
    )
}

@JsonIgnoreProperties(ignoreUnknown = true)
data class ForecastYrResponse(
    val properties: Forecast
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Forecast(
    val timeseries: List<ForecastTimeStep>
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class ForecastTimeStep(
    val time: String,
    val data: Data
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    data class Data(
        val instant: Instant
    ) {
        @JsonIgnoreProperties(ignoreUnknown = true)
        data class Instant(
            val details: Details
        ) {
            @JsonIgnoreProperties(ignoreUnknown = true)
            data class Details(
                @field:JsonProperty("air_temperature") val airTemperature: Double,
                @field:JsonProperty("relative_humidity") val relativeHumidity: Double,
                @field:JsonProperty("wind_speed") val windSpeed: Double,
                @field:JsonProperty("wind_from_direction") val windFromDirection: Double,
            )
        }
    }
}

