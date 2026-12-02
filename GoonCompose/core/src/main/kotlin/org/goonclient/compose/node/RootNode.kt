package org.goonclient.compose.node

public class RootNode : GoonNode() {
    override val tracksChanges: Boolean get() = true
}
