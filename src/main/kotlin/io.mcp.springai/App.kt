package io.mcp.springai

import io.mcp.springai.weather.WeatherService
import org.springframework.ai.tool.ToolCallbackProvider
import org.springframework.ai.tool.method.MethodToolCallbackProvider
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean

@SpringBootApplication
class Application {
    @Bean
    fun weatherTools(weatherService: WeatherService): ToolCallbackProvider = MethodToolCallbackProvider.builder()
        .toolObjects(weatherService)
        .build()
}

fun main(args: Array<String>) {
    runApplication<Application>(*args)
}
