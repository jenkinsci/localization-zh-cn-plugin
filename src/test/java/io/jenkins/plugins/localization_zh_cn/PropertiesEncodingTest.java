package io.jenkins.plugins.localization_zh_cn;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PropertiesEncodingTest {

    private static final Pattern ESCAPE = Pattern.compile("(?<!\\\\)(?:\\\\\\\\)*\\\\u([0-9a-fA-F]{4})");

    // Translations are stored as UTF-8 so reviewers can read them; only invisible characters may stay escaped.
    @Test
    void translationsAreNotUnicodeEscaped() throws IOException {
        List<String> problems = new ArrayList<>();
        for (String dir : new String[] {"core", "plugins", "src/main/resources"}) {
            try (Stream<Path> files = Files.walk(Path.of(dir))) {
                for (Path file : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".properties"))::iterator) {
                    Matcher m = ESCAPE.matcher(Files.readString(file, StandardCharsets.UTF_8));
                    while (m.find()) {
                        int c = Integer.parseInt(m.group(1), 16);
                        if (c > 0x7F && !Character.isWhitespace(c) && !Character.isISOControl(c)
                                && Character.getType(c) != Character.FORMAT
                                && Character.getType(c) != Character.SPACE_SEPARATOR
                                && !Character.isSurrogate((char) c)) {
                            problems.add(file + ": " + m.group());
                        }
                    }
                }
            }
        }
        assertEquals(List.of(), problems, "Write these characters directly in UTF-8");
    }
}
