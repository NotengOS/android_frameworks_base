/*
 * Copyright (C) 2024 The Nothing Project
 *
 * Ported from stock NothingOS SystemUI decompilation.
 */
package com.nothing.quicklook.weather

data class WeatherData(
    var lastUpdateTime: Long = 0L,
    var phrase: String? = null,
    var iconType: Int = 0,
    var lowTemp: Int = 0,
    var highTemp: Int = 0,
    var temp: Int = 0,
    var locationKey: String? = null,
    var locationType: Int = 0,
    var useCelsius: Boolean? = null,
)
