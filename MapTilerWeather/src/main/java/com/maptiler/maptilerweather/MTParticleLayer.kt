/*
 * Copyright (c) 2026, MapTiler
 * All rights reserved.
 * SPDX-License-Identifier: BSD 3-Clause
 */

package com.maptiler.maptilerweather

import com.maptiler.maptilersdk.bridge.MTCommand
import com.maptiler.maptilerweather.colorramp.MTWeatherColorRamp
import com.maptiler.maptilerweather.colorramp.MTWeatherColorRampPreset
import com.maptiler.maptilerweather.commands.AddWeatherLayer
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.serializer

/**
 * A layer that displays animated particles for directional weather data.
 *
 * This layer serves as the base for particle-based animations, such as wind or ocean currents.
 */
@Serializable
open class MTParticleLayer() : MTTileLayer("MapTiler ParticleLayer", "") {
    override val jsClassName: String
        get() = "ParticleLayer"

    init {
        this.colorRamp = MTWeatherColorRamp(MTWeatherColorRampPreset.WIND_VIRIDIS)
        this.opacity = 1.0
        this.smooth = true
    }

    constructor(
        identifier: String = "MapTiler ParticleLayer",
        customColorRamp: MTWeatherColorRamp = MTWeatherColorRamp(MTWeatherColorRampPreset.WIND_VIRIDIS),
        customOpacity: Double = 1.0,
        customSmooth: Boolean = true,
    ) : this() {
        this.identifier = identifier
        this.colorRamp = customColorRamp
        this.opacity = customOpacity
        this.smooth = customSmooth
    }

    /**
     * Color of the particle. RGBA 0-255.
     */
    var color: MTRGBAColor? = MTRGBAColor(255, 255, 255, 192)

    /**
     * Color of the particle when moving "fast". RGBA 0-255.
     */
    @SerialName("fastColor")
    var fastColor: MTRGBAColor? = null

    /**
     * Number of particles visible per 1000 px^2.
     */
    var density: Double? = 2.0

    /**
     * How much the particles fade over time.
     */
    @SerialName("fadeFactor")
    var fadeFactor: Double? = 0.1

    /**
     * What is considered "fast" (in px/sec) for coloring purposes.
     */
    @SerialName("fastSpeed")
    var fastSpeed: Double? = null

    /**
     * Quantity of particles to be created. Has to be a power of 2 and at least 4.
     */
    @SerialName("maxAmount")
    var maxAmount: Int? = 128

    /**
     * Use more pixels to make particles more smooth (especially when tilted).
     */
    @SerialName("pixelRatio")
    var pixelRatio: Double? = null

    /**
     * Time interval (in milliseconds) how often the particles are refreshed to avoid degradation.
     */
    @SerialName("refreshInterval")
    var refreshInterval: Double? = 800.0

    /**
     * Size of the particle.
     */
    var size: Double? = 1.5

    /**
     * Speed factor of the particles.
     */
    var speed: Double? = 0.001

    /**
     * If this is true, the particles gets slightly larger as they become faster.
     */
    @SerialName("fastIsLarger")
    var fastIsLarger: Boolean? = false

    /**
     * Whether the particles render trails. Turning it off is useful for debugging. Defaults to true.
     */
    @SerialName("renderTrails")
    var renderTrails: Boolean? = null

    /**
     * Backing field of [MTWindLayer.colorMinKph], declared here so it is part of the serialized options.
     */
    @SerialName("colorMinKph")
    internal var windColorMinKph: Double? = null

    /**
     * Backing field of [MTWindLayer.colorMaxKph], declared here so it is part of the serialized options.
     */
    @SerialName("colorMaxKph")
    internal var windColorMaxKph: Double? = null

    // MARK: - DSL Modifiers

    override fun opacity(value: Double): MTParticleLayer = super.opacity(value) as MTParticleLayer

    override fun smooth(value: Boolean): MTParticleLayer = super.smooth(value) as MTParticleLayer

    override fun timeInterpolation(value: Boolean): MTParticleLayer = super.timeInterpolation(value) as MTParticleLayer

    override fun colorRamp(value: MTWeatherColorRamp): MTParticleLayer = super.colorRamp(value) as MTParticleLayer

    override fun beforeId(value: String?): MTParticleLayer = super.beforeId(value) as MTParticleLayer

    /**
     * Modifier. Sets the color.
     */
    open fun color(value: MTRGBAColor): MTParticleLayer {
        this.color = value
        return this
    }

    /**
     * Modifier. Sets the fastColor.
     */
    open fun fastColor(value: MTRGBAColor): MTParticleLayer {
        this.fastColor = value
        return this
    }

    /**
     * Modifier. Sets the density.
     */
    open fun density(value: Double): MTParticleLayer {
        this.density = value
        return this
    }

    /**
     * Modifier. Sets the fadeFactor.
     */
    open fun fadeFactor(value: Double): MTParticleLayer {
        this.fadeFactor = value
        return this
    }

    /**
     * Modifier. Sets the fastSpeed.
     */
    open fun fastSpeed(value: Double): MTParticleLayer {
        this.fastSpeed = value
        return this
    }

    /**
     * Modifier. Sets the maxAmount.
     */
    open fun maxAmount(value: Int): MTParticleLayer {
        this.maxAmount = value
        return this
    }

    /**
     * Modifier. Sets the pixelRatio.
     */
    open fun pixelRatio(value: Double): MTParticleLayer {
        this.pixelRatio = value
        return this
    }

    /**
     * Modifier. Sets the refreshInterval.
     */
    open fun refreshInterval(value: Double): MTParticleLayer {
        this.refreshInterval = value
        return this
    }

    /**
     * Modifier. Sets the size.
     */
    open fun size(value: Double): MTParticleLayer {
        this.size = value
        return this
    }

    /**
     * Modifier. Sets the speed.
     */
    open fun speed(value: Double): MTParticleLayer {
        this.speed = value
        return this
    }

    /**
     * Modifier. Sets the fastIsLarger.
     */
    open fun fastIsLarger(value: Boolean): MTParticleLayer {
        this.fastIsLarger = value
        return this
    }

    /**
     * Modifier. Sets the renderTrails.
     */
    open fun renderTrails(value: Boolean): MTParticleLayer {
        this.renderTrails = value
        return this
    }

    // MARK: - Dynamic Update Methods

    /**
     * Updates all particle physics and visual configurations at once without recreating the layer.
     */
    fun updateParticleOptions() {
        val controller = this.controller ?: return
        controller.scope?.launch {
            val command =
                object : MTCommand {
                    override val isPrimitiveReturnType: Boolean = true

                    override fun toJS(): String {
                        val layerJSONString =
                            com.maptiler.maptilersdk.helpers.JsonConfig.json.encodeToString(
                                MTParticleLayer.serializer(),
                                this@MTParticleLayer,
                            )
                        return """
                            (function() {
                                var weatherNS = window.maptilerweather;
                                var styleLayer = map.getLayer("${this@MTParticleLayer.identifier}");
                                var layer = styleLayer ? (styleLayer.implementation || styleLayer) : null;
                                var currentTime = layer && typeof layer.getAnimationTime === 'function' ? layer.getAnimationTime() : null;
                                var currentSpeed = layer && typeof layer.getAnimationSpeed === 'function' ? layer.getAnimationSpeed() : null;
                                
                                if (styleLayer) {
                                    map.removeLayer("${this@MTParticleLayer.identifier}");
                                }
                                
                                var options = $layerJSONString;
                                if (options.colorramp) {
                                    options.colorramp = new weatherNS.ColorRamp(options.colorramp);
                                }
                                delete options.type;
                                delete options.source;
                                delete options.visibility;
                                
                                var newLayer = new weatherNS.${this@MTParticleLayer.jsClassName}(options);
                                
                                ${AddWeatherLayer.eventForwardingJS("newLayer", this@MTParticleLayer.identifier, onTick != null)}
                                ${AddWeatherLayer.bufferedPlaybackJS("newLayer")}
                                
                                var beforeId = ${if (beforeId != null) "'$beforeId'" else AddWeatherLayer.BEFORE_ID_JS_SNIPPET};
                                map.addLayer(newLayer, beforeId);
                                
                                if (currentTime !== null && typeof newLayer.setAnimationTime === 'function') {
                                    newLayer.setAnimationTime(currentTime);
                                }
                                if (currentSpeed !== null && typeof newLayer.animateByFactor === 'function') {
                                    newLayer.animateByFactor(currentSpeed);
                                }
                            })();
                            """.trimIndent()
                    }
                }
            controller.execute(command)
        }
    }
}
