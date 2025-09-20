package com.tisawesomeness.forcewhitelist;

import javax.annotation.Nullable;
import java.util.UUID;
import java.util.regex.Pattern;

public final class Utils {
    private Utils() {}

    private static final Pattern SHORT_UUID_PATTERN = Pattern.compile(
            "^([0-9a-fA-F]{8})([0-9a-fA-F]{4})(4[0-9a-fA-F]{3})([89abAB][0-9a-fA-F]{3})([0-9a-fA-F]{12})$");
    private static final String SHORT_UUID_REPLACEMENT = "$1-$2-$3-$4-$5";

    public static @Nullable UUID parseUUID(String str) {
        try {
            String replaced = SHORT_UUID_PATTERN.matcher(str).replaceFirst(SHORT_UUID_REPLACEMENT);
            if (!replaced.equals(str)) {
                return UUID.fromString(replaced);
            }
            return UUID.fromString(str);
        } catch (IllegalArgumentException ignore) {
            return null;
        }
    }

}
