package org.goonclient.goonweather.client

import org.goonclient.goonweather.client.realtime.RealWeatherHandler
import org.goonclient.goonweather.util.WeatherType

object ClientWeatherManager {
    @JvmStatic val isRainy: Boolean get() = if (GoonWeatherConfig.isIrlWeather) RealWeatherHandler.isRainy else GoonWeatherConfig.weatherType != WeatherType.CLEAR
    @JvmStatic val isStormy: Boolean get() = if (GoonWeatherConfig.isIrlWeather) RealWeatherHandler.isStormy else GoonWeatherConfig.weatherType == WeatherType.STORM
    @JvmStatic val isSnowy: Boolean get() = if (GoonWeatherConfig.isIrlWeather) RealWeatherHandler.isSnowy else GoonWeatherConfig.weatherType == WeatherType.SNOW

    private val rainStrength: Float get() = if (GoonWeatherConfig.isIrlWeather) RealWeatherHandler.rainStrength else GoonWeatherConfig.rainStrength
    private val snowStrength: Float get() = if (GoonWeatherConfig.isIrlWeather) RealWeatherHandler.rainStrength else GoonWeatherConfig.snowStrength
    private val stormStrength: Float get() = if (GoonWeatherConfig.isIrlWeather) RealWeatherHandler.thunderStrength else GoonWeatherConfig.thunderStrength

    private var prevRainStrength = 0f
    private var prevSnowStrength = 0f
    private var prevStormStrength = 0f

    @JvmStatic
    fun getRainStrength(delta: Float): Float {
        if (!isRainy) {
            prevRainStrength = 0f
            return 0f
        }

        prevRainStrength = lerp(prevRainStrength, rainStrength, delta)
        return prevRainStrength
    }

    @JvmStatic
    fun getSnowStrength(delta: Float): Float {
        if (!isSnowy) {
            prevSnowStrength = 0f
            return 0f
        }

        prevSnowStrength = lerp(prevSnowStrength, snowStrength, delta)
        return prevSnowStrength
    }

    @JvmStatic
    fun getPrecipitationStrength(delta: Float): Float {
        return when {
            isSnowy -> getSnowStrength(delta)
            isRainy -> getRainStrength(delta)
            else -> 0f
        }
    }

    @JvmStatic
    fun getStormStrength(delta: Float): Float {
        if (!isStormy) {
            prevStormStrength = 0f
            return 0f
        }

        prevStormStrength = lerp(prevStormStrength, stormStrength, delta)
        return prevStormStrength
    }

    private fun lerp(a: Float, b: Float, delta: Float): Float {
        return a + (b - a) * delta
    }
}
