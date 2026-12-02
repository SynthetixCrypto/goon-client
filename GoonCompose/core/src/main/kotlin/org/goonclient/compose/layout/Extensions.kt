package org.goonclient.compose.layout

public val Float.px: GoonSize.Px get() = GoonSize.Px(this)
public val Int.px: GoonSize.Px get() = GoonSize.Px(this.toFloat())
public val Double.px: GoonSize.Px get() = GoonSize.Px(this.toFloat())

public val Float.pct: GoonSize.Percent get() = GoonSize.Percent(this / 100f)
public val Int.pct: GoonSize.Percent get() = GoonSize.Percent(this / 100f)
public val Double.pct: GoonSize.Percent get() = GoonSize.Percent(this.toFloat() / 100f)

public fun insets(all: Float): GoonInsets = GoonInsets(all, all, all, all)
public fun insets(horizontal: Float = 0f, vertical: Float = 0f): GoonInsets = GoonInsets(horizontal, vertical, horizontal, vertical)
