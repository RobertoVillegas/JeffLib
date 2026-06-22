/*
 * Copyright (c) 2023. JEFF Media GbR / mfnalex et al.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.jeff_media.jefflib.data;

import java.util.Objects;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

/**
 * Provides version comparing methods
 */

public class McVersion implements Comparable<McVersion> {

    private static final McVersion CURRENT_VERSION;
    private static final McVersion v1_17 = new McVersion(1, 17);

    static {
        CURRENT_VERSION = fromString(Bukkit.getBukkitVersion());
    }

    private final int major;
    private final int minor;
    private final int patch;

    public McVersion(final int major, final int minor) {
        this(major, minor, 0);
    }

    public McVersion(final int major, final int minor, final int patch) {
        this.major = major;
        this.minor = minor;
        this.patch = patch;
    }

    @NotNull
    public static McVersion fromString(@NotNull final String bukkitVersion) {
        String version = bukkitVersion.split("-", 2)[0];

        final int paperBuildMetadataIndex = version.indexOf(".build.");
        if (paperBuildMetadataIndex != -1) {
            version = version.substring(0, paperBuildMetadataIndex);
        }

        final String[] versionParts = version.split("\\.");
        final int major = parseVersionPart(versionParts, 0);
        final int minor = parseVersionPart(versionParts, 1);
        final int patch = parseVersionPart(versionParts, 2);

        return new McVersion(major, minor, patch);
    }

    private static int parseVersionPart(@NotNull final String[] versionParts, final int index) {
        if (versionParts.length <= index) {
            return 0;
        }

        final StringBuilder digits = new StringBuilder();
        for (final char character : versionParts[index].toCharArray()) {
            if (!Character.isDigit(character)) {
                break;
            }
            digits.append(character);
        }

        if (digits.length() == 0) {
            return 0;
        }

        return Integer.parseInt(digits.toString());
    }

    /**
     * Gets the currently running McVersion
     */
    public static McVersion current() {
        return CURRENT_VERSION;
    }

    public boolean hasVersionInNmsPackageName() {
        return !this.isAtLeast(v1_17);
    }

    public boolean isAtLeast(final McVersion other) {
        return this.compareTo(other) >= 0;
    }

    @Override
    public int compareTo(@NotNull final McVersion other) {
        if (this.major > other.major) return 3;
        if (other.major > this.major) return -3;
        if (this.minor > other.minor) return 2;
        if (other.minor > this.minor) return -2;
        return Integer.compare(this.patch, other.patch);
    }

    /**
     * Gets the "major" part of this McVersion. For 1.16.5, this would be 1
     */
    public int getMajor() {
        return major;
    }

    /**
     * Gets the "minor" part of this McVersion. For 1.16.5, this would be 16
     */
    public int getMinor() {
        return minor;
    }

    /**
     * Gets the "patch" part of this McVersion. For 1.16.5, this would be 5.
     */
    public int getPatch() {
        return patch;
    }

    @Override
    public int hashCode() {
        return Objects.hash(major, minor, patch);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        final McVersion mcVersion = (McVersion) o;
        return major == mcVersion.major && minor == mcVersion.minor && patch == mcVersion.patch;
    }

    @Override
    public String toString() {
        return getName();
    }

    public String getName() {
        if (patch == 0) {
            return major + "." + minor;
        } else {
            return major + "." + minor + "." + patch;
        }
    }

    public boolean isAtLeast(final int major, final int minor, final int patch) {
        return this.isAtLeast(new McVersion(major, minor, patch));
    }

    public boolean isAtLeast(final int major, final int minor) {
        return this.isAtLeast(new McVersion(major, minor));
    }

}
