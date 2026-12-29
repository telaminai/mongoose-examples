package com.telamin.mongoose.example.fivemin;

import org.junit.jupiter.api.Test;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;

class DocsMarkersTest {
    @Test void everyRunnableHasBalancedUniqueIndexedDocumentation() throws Exception {
        Path root = Path.of("").toAbsolutePath();
        while (root != null && !Files.isRegularFile(root.resolve("EXAMPLES.md"))) root = root.getParent();
        assertNotNull(root, "repository catalogue must exist");
        String catalogue = Files.readString(root.resolve("EXAMPLES.md"));
        List<Path> sources = new ArrayList<>();
        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override public FileVisitResult preVisitDirectory(Path path, BasicFileAttributes attrs) {
                return Set.of("target", ".git", ".idea").contains(path.getFileName().toString())
                        ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
            }
            @Override public FileVisitResult visitFile(Path path, BasicFileAttributes attrs) {
                if (path.toString().replace('\\', '/').contains("/src/main/java/") && path.toString().endsWith(".java")) sources.add(path);
                return FileVisitResult.CONTINUE;
            }
        });
        sources.add(root.resolve("getting-started/five-minute-yaml-tutorial/run/appConfig.yml"));
        sources.add(root.resolve("gym-audit-story/host/src/main/resources/gym/server.yml"));
        var marker = Pattern.compile("\\s*(?://|#) docs:(start|end) ([a-z][a-z0-9-]*)\\s*");
        var main = Pattern.compile("public\\s+static\\s+void\\s+main\\s*\\(");
        Set<String> names = new HashSet<>();
        int runnable = 0;
        for (Path source : sources) {
            String text = Files.readString(source);
            Deque<String> open = new ArrayDeque<>();
            int starts = 0;
            for (String line : text.lines().toList()) {
                if (!line.contains("// docs:") && !line.contains("# docs:")) continue;
                var match = marker.matcher(line);
                assertTrue(match.matches(), "malformed marker in " + source);
                String name = match.group(2);
                if (match.group(1).equals("start")) {
                    starts++;
                    assertTrue(names.add(name), "duplicate documentation name: " + name);
                    assertTrue(catalogue.contains("`" + name + "`"), "unindexed name: " + name);
                    open.push(name);
                } else {
                    assertFalse(open.isEmpty(), "end without start: " + name);
                    assertEquals(open.pop(), name, "mismatched end in " + source);
                }
            }
            assertTrue(open.isEmpty(), "unclosed docs marker in " + source);
            if (main.matcher(text).find()) {
                runnable++;
                assertTrue(starts > 0, "runnable lacks docs range: " + source);
            }
        }
        assertEquals(24, runnable, "update the catalogue when entry points change");
        assertEquals(32, names.size(), "all expected documentation ranges remain present");
    }
}
