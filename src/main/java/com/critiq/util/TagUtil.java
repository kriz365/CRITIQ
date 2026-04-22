package com.critiq.util;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TagUtil {
    private static final Pattern HASHTAG_PATTERN = Pattern.compile("#([A-Za-z0-9_]+)");

    private TagUtil() {
    }

    public static List<String> extractTags(String rawTags, String genre) {
        Set<String> tags = new LinkedHashSet<>();
        if (genre != null && !genre.isBlank()) {
            tags.add(normalize(genre));
        }

        if (rawTags != null) {
            Matcher matcher = HASHTAG_PATTERN.matcher(rawTags);
            while (matcher.find()) {
                tags.add(normalize(matcher.group(1)));
            }

            if (tags.isEmpty()) {
                String[] parts = rawTags.split(",");
                for (String part : parts) {
                    if (!part.isBlank()) {
                        tags.add(normalize(part));
                    }
                }
            }
        }
        return new ArrayList<>(tags);
    }

    private static String normalize(String value) {
        return value.trim()
                .replace("#", "")
                .replace(" ", "_")
                .toLowerCase(Locale.ROOT);
    }
}
