package org.goonclient.compose.layout

public sealed class GoonSize {

    public object Wrap : GoonSize()

    public data class Px(val value: Float) : GoonSize()

    public data class Percent(val value: Float) : GoonSize()

    public object Fill : GoonSize()

}
