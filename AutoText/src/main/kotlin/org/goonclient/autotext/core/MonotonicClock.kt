package org.goonclient.autotext.core

fun interface MonotonicClock {
    fun nowMillis(): Long
}
