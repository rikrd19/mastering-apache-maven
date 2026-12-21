package com.example.security;

import java.util.Objects;

public class ArtifactDescriptor {

    private final String groupId;
    private final String artifactId;
    private final String version;

    public ArtifactDescriptor(String groupId, String artifactId, String version) {
        this.groupId = Objects.requireNonNull(groupId, "groupId cannot be null");
        this.artifactId = Objects.requireNonNull(artifactId, "artifactId cannot be null");
        this.version = Objects.requireNonNull(version, "version cannot be null");
    }

    public String getCoordinates() {
        return groupId + ":" + artifactId + ":" + version;
    }
}
