package io.github.amardeeplakshkar.graveclient.client.featured;

public interface FeaturedServerEntryAccess {
    FeaturedServerRowRegistry.Row graveclient$featuredRow();
    void graveclient$setFeaturedRow(FeaturedServerRowRegistry.Row row);
}
