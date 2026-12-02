package org.goonclient.spice.platform

import org.goonclient.spice.Spice
import org.goonclient.spice.platform.api.Platform

fun bootstrap(platform: Platform) {
    Spice.initialize(platform)
}
