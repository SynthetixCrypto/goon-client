package org.goonclient.compose.minecraft;

import java.util.List;

public class GoonComposeOptionalMixinPlugin extends GoonComposeMixinPlugin {
    @Override
    protected boolean isOptional() {
        return true;
    }

    @Override
    public List<String> getMixins() {
        return optionalMixins();
    }
}
