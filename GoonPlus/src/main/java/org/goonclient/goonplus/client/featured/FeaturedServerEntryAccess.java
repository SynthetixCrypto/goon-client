package org.goonclient.goonplus.client.featured;

public interface FeaturedServerEntryAccess {
    FeaturedServerRowRegistry.Row goonplus$featuredRow();
    void goonplus$setFeaturedRow(FeaturedServerRowRegistry.Row row);
}
