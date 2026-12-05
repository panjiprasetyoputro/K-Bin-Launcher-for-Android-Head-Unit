package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FilterDrama
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.model.SmartTileCategory
import com.example.model.WeatherConditionType

fun iconForCategory(category: SmartTileCategory): ImageVector = when (category) {
    SmartTileCategory.NAVIGATION -> Icons.Rounded.Navigation
    SmartTileCategory.MUSIC -> Icons.Rounded.LibraryMusic
    SmartTileCategory.RADIO -> Icons.Rounded.Radio
    SmartTileCategory.BLUETOOTH -> Icons.Rounded.Bluetooth
    SmartTileCategory.CARLINK -> Icons.Rounded.Smartphone
    SmartTileCategory.DSP -> Icons.Rounded.Equalizer
    SmartTileCategory.CAR_SETTINGS -> Icons.Rounded.DirectionsCar
}

fun iconForWeatherCondition(type: WeatherConditionType): ImageVector = when (type) {
    WeatherConditionType.CLEAR -> Icons.Rounded.WbSunny
    WeatherConditionType.PARTLY_CLOUDY -> Icons.Rounded.WbCloudy
    WeatherConditionType.CLOUDY -> Icons.Rounded.Cloud
    WeatherConditionType.FOG -> Icons.Rounded.FilterDrama
    WeatherConditionType.DRIZZLE -> Icons.Rounded.Grain
    WeatherConditionType.RAIN -> Icons.Rounded.WaterDrop
    WeatherConditionType.HEAVY_RAIN -> Icons.Rounded.WaterDrop
    WeatherConditionType.THUNDERSTORM -> Icons.Rounded.Thunderstorm
    WeatherConditionType.UNKNOWN -> Icons.Rounded.WbCloudy
}
