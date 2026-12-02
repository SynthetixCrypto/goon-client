package org.goonclient.goonweather.client

import org.goonclient.goonconfig.api.config.v1.Config
import org.goonclient.goonconfig.api.config.v1.Property
import org.goonclient.goonconfig.api.config.v1.annotations.Checkbox
import org.goonclient.goonconfig.api.config.v1.annotations.Dropdown
import org.goonclient.goonconfig.api.config.v1.annotations.Slider
import org.goonclient.goonconfig.api.config.v1.annotations.Switch
import org.goonclient.goonweather.GoonWeatherConstants
import org.goonclient.goonweather.util.WeatherType

object GoonWeatherConfig : Config("${GoonWeatherConstants.ID}.json", "/assets/goonweather/goonweather_dark.svg", GoonWeatherConstants.NAME, Category.QOL) {
    @Switch(
        title = "Enable GoonWeather",
        description = "Master switch to enable/disable the mod",
        category = "Weather"
    ) @JvmStatic var isEnabled = false

    @Dropdown(
        title = "Weather",
        options = ["Clear", "Rain", "Storm", "Snow"],
        category = "Weather"
    ) var weather = 0

    val weatherType: WeatherType
        get() = WeatherType.from(weather)

    @Checkbox(
        title = "Use IRL weather",
        category = "Weather"
    ) var isIrlWeather = false

    @Switch(
        title = "Enable Sounds",
        description = "Play weather sounds matching the visual weather",
        category = "Weather"
    ) @JvmStatic var enableSounds = true

    @Slider(
        title = "Rain intensity",
        min = 0f, max = 1f, step = 0.1f,
        category = "Weather"
    ) var rainStrength = 1f

    @Slider(
        title = "Snow intensity",
        min = 0f, max = 1f, step = 0.1f,
        category = "Weather"
    ) var snowStrength = 1f

    @Slider(
        title = "Thunder intensity",
        min = 0f, max = 1f, step = 0.1f,
        category = "Weather"
    ) var thunderStrength = 1f

    init {
        addDependency("weather", "IRL Weather") { if (isIrlWeather) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("rainStrength", "Not Snowing") { if (ClientWeatherManager.isRainy && !ClientWeatherManager.isSnowy) Property.Display.SHOWN else Property.Display.DISABLED }
        addDependency("snowStrength", "Snowing") { if (ClientWeatherManager.isSnowy) Property.Display.SHOWN else Property.Display.DISABLED }
        addDependency("thunderStrength", "Thundering") { if (ClientWeatherManager.isStormy) Property.Display.SHOWN else Property.Display.DISABLED }
    }
}
