package com.example.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ArtifactDescriptorTest {

    @Test
    void shouldReturnArtifactCoordinates() {
        ArtifactDescriptor artifact = new ArtifactDescriptor(
                "com.example",
                "security-library",
                "1.0.0"
        );

        assertEquals(
                "com.example:security-library:1.0.0",
                artifact.getCoordinates()
        );
    }

    @Test
    void shouldRejectNullGroupId() {
        assertThrows(
                NullPointerException.class,
                () -> new ArtifactDescriptor(null, "security-library", "1.0.0")
        );
    }

    @Test
    void shouldRejectNullArtifactId() {
        assertThrows(
                NullPointerException.class,
                () -> new ArtifactDescriptor("com.example", null, "1.0.0")
        );
    }

    @Test
    void shouldRejectNullVersion() {
        assertThrows(
                NullPointerException.class,
                () -> new ArtifactDescriptor("com.example", "security-library", null)
        );
    }
}
