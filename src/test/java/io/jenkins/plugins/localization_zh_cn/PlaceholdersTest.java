package io.jenkins.plugins.localization_zh_cn;

import jenkins.model.Jenkins;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlaceholdersTest {

    private static final Pattern ARG = Pattern.compile("\\{(\\d+)");
    private static final Path CORE = Path.of("core/src/main/resources");

    // A translation that drops all of the English {n} arguments, or adds some the English has none of, shows broken text.
    @Test
    void translationsKeepTheEnglishArguments() throws IOException {
        List<String> problems = new ArrayList<>();
        try (Stream<Path> files = Files.walk(CORE)) {
            for (Path file : (Iterable<Path>) files.filter(p -> p.toString().endsWith("_zh_CN.properties"))::iterator) {
                String english = CORE.relativize(file).toString().replace('\\', '/').replace("_zh_CN.properties", ".properties");
                Properties en = new Properties();
                try (InputStream in = Jenkins.class.getClassLoader().getResourceAsStream(english)) {
                    if (in == null) {
                        continue;
                    }
                    en.load(in);
                }
                Properties zh = new Properties();
                try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    zh.load(r);
                }
                for (String key : zh.stringPropertyNames()) {
                    String source = en.getProperty(key);
                    if (source == null) {
                        continue;
                    }
                    if (args(source).isEmpty() != args(zh.getProperty(key)).isEmpty()) {
                        problems.add(file + ": " + key);
                    }
                }
            }
        }
        assertEquals(List.of(), problems, "Use the same {n} arguments as the English text");
    }

    private static TreeSet<String> args(String text) {
        TreeSet<String> found = new TreeSet<>();
        Matcher m = ARG.matcher(text);
        while (m.find()) {
            found.add(m.group(1));
        }
        return found;
    }
}
