package com.hiltonroscoe.gufo.xop10;

import com.hiltonroscoe.gufo.harness.eventb.CamilleProject;
import com.hiltonroscoe.gufo.harness.eventb.EventBText;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Creation ends with a package, and interpretation ends with a reconstituted
 * infoset. Replacing a child set needs a union, which the checker rejects.
 */
class EventBXopTest {

    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final Pattern CLAUSE = Pattern.compile("(?:cov|ebcov):clauseNumber \"([^\"]+)\"");
    private static final Pattern STATUS = Pattern.compile("ebcov:status \"([^\"]+)\"");
    private static final Pattern RATIONALE = Pattern.compile("ebcov:rationale \"([^\"]*)\"");
    private static final Pattern PREFIX = Pattern.compile(
            "event: .+; carrier: .+; class: .+; claim: .+\\..*");
    private static final String REJECTED_UNION = "children \u2254 kept \u222A {include}";
    private static final List<String> REASONED = List.of(
            "ontology/foundational.ttl",
            "ontology/foundational-abox.ttl",
            "ontology/packaging.ttl",
            "ontology/packaging-abox.ttl",
            "ontology/alignment.ttl");

    private static Path create;
    private static Path interpret;

    @BeforeAll
    static void translate() throws Exception {
        create = CamilleProject.generate(ROOT.resolve("eventb/create-package"));
        interpret = CamilleProject.generate(ROOT.resolve("eventb/interpret-package"));
    }

    @Test
    void everyManifestLeafIsInAnEventBRegistry() throws Exception {
        Set<String> leaves = clauses(Files.readString(ROOT.resolve("ontology/coverage.ttl"), StandardCharsets.UTF_8));
        List<Path> registries = List.of(
                ROOT.resolve("eventb/obligations-coverage.ttl"),
                ROOT.resolve("eventb/create-package-coverage.ttl"),
                ROOT.resolve("eventb/interpret-package-coverage.ttl"));
        Set<String> covered = new LinkedHashSet<>();
        for (Path registry : registries) {
            String text = Files.readString(registry, StandardCharsets.UTF_8);
            assertTrue(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/eventb-coverage#>"),
                    registry.toString());
            assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xop#"), registry.toString());
            covered.addAll(clauses(text));
            Matcher rationales = RATIONALE.matcher(text);
            while (rationales.find()) {
                assertTrue(PREFIX.matcher(rationales.group(1)).matches(), rationales.group(1));
            }
        }
        String obligations = Files.readString(registries.get(0), StandardCharsets.UTF_8);
        Matcher statuses = STATUS.matcher(obligations);
        while (statuses.find()) {
            String status = statuses.group(1);
            assertTrue(status.equals("recorded") || status.equals("left-in-owl"), status);
        }
        Set<String> missing = new LinkedHashSet<>(leaves);
        missing.removeAll(covered);
        assertEquals(Set.of(), missing);
        for (String relative : REASONED) {
            String text = Files.readString(ROOT.resolve(relative), StandardCharsets.UTF_8);
            assertFalse(text.contains("https://hiltonroscoe.com/ns/gufo/eventb-coverage#"), relative);
        }
    }

    @Test
    void creationEndsWithAPackage() throws Exception {
        String registry = Files.readString(ROOT.resolve("eventb/create-package-coverage.ttl"), StandardCharsets.UTF_8);
        Set<String> ids = EventBText.check(create, registry, "xop:EventB-");
        assertTrue(ids.contains("xop:EventB-create"));
        assertTrue(ids.contains("xop:EventB-create-made"));
        Map<String, EventSpec> concrete = events(create.resolve("CreatePackage_made.bum"));
        assertEquals("phase=packaged\u21d4made=TRUE", concrete.get("glue").predicate);
        assertEquals("create", concrete.get("create").refines);
        State start = apply(new State(null, null), concrete.get("INITIALISATION").actions);
        assertEquals(new State("pending", false), start);
        assertTrue(enabled(concrete.get("create"), start));
        State packaged = apply(start, concrete.get("create").actions);
        assertEquals(new State("packaged", true), packaged);
        assertFalse(enabled(concrete.get("create"), packaged));
        assertTrue(packaged.phase.equals("packaged") == packaged.flag);
    }

    @Test
    void interpretationEndsWithAReconstitutedInfoset() throws Exception {
        String registry = Files.readString(
                ROOT.resolve("eventb/interpret-package-coverage.ttl"), StandardCharsets.UTF_8);
        Set<String> ids = EventBText.check(interpret, registry, "xop:EventB-");
        assertTrue(ids.contains("xop:EventB-interpret"));
        assertTrue(ids.contains("xop:EventB-interpret-rebuilt"));
        Map<String, EventSpec> concrete = events(interpret.resolve("InterpretPackage_rebuilt.bum"));
        assertEquals("phase=reconstituted\u21d4rebuilt=TRUE", concrete.get("glue").predicate);
        assertEquals("interpret", concrete.get("interpret").refines);
        State start = apply(new State(null, null), concrete.get("INITIALISATION").actions);
        assertEquals(new State("received", false), start);
        assertTrue(enabled(concrete.get("interpret"), start));
        State reconstituted = apply(start, concrete.get("interpret").actions);
        assertEquals(new State("reconstituted", true), reconstituted);
        assertFalse(enabled(concrete.get("interpret"), reconstituted));
        assertTrue(reconstituted.phase.equals("reconstituted") == reconstituted.flag);
        String obligations = Files.readString(ROOT.resolve("eventb/obligations-coverage.ttl"), StandardCharsets.UTF_8);
        EventBText.check(interpret, obligations, "xop:EventB-");
    }

    @Test
    void childReplacementUnionIsRejected() {
        IllegalArgumentException rejected = assertThrows(
                IllegalArgumentException.class, () -> EventBText.parseAssignment(REJECTED_UNION));
        assertTrue(rejected.getMessage().contains("\u222A"), rejected.getMessage());
        assertTrue(Files.exists(ROOT.resolve("eventb/obligations-coverage.ttl")));
    }

    private static Set<String> clauses(String turtle) {
        Set<String> found = new LinkedHashSet<>();
        Matcher matcher = CLAUSE.matcher(turtle);
        while (matcher.find()) {
            found.add(matcher.group(1));
        }
        return found;
    }

    private static boolean enabled(EventSpec event, State state) {
        for (String guard : event.guards) {
            if (guard.startsWith("phase=")) {
                if (!state.phase.equals(guard.substring("phase=".length()))) {
                    return false;
                }
            } else if (guard.contains("\u2208")) {
                continue;
            } else {
                throw new AssertionError("unparsed guard " + guard);
            }
        }
        return true;
    }

    private static State apply(State state, List<String> actions) {
        State current = state;
        for (String action : actions) {
            current = assign(current, action);
        }
        return current;
    }

    private static State assign(State state, String action) {
        if (action.startsWith("phase \u2254 ")) {
            return new State(action.substring("phase \u2254 ".length()), state.flag);
        }
        if (action.endsWith(" \u2254 FALSE")) {
            return new State(state.phase, false);
        }
        if (action.endsWith(" \u2254 TRUE")) {
            return new State(state.phase, true);
        }
        throw new AssertionError("unparsed action " + action);
    }

    private static Map<String, EventSpec> events(Path file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        Document document = factory.newDocumentBuilder().parse(file.toFile());
        Map<String, EventSpec> specs = new java.util.LinkedHashMap<>();
        collect(document.getDocumentElement(), specs);
        return specs;
    }

    private static void collect(Element element, Map<String, EventSpec> specs) {
        String label = element.getAttribute("org.eventb.core.label");
        String identifier = element.getAttribute("org.eventb.core.identifier");
        String name = !label.isBlank() ? label : identifier;
        if (!name.isBlank() && element.hasAttribute("org.eventb.core.predicate")) {
            specs.put(name, new EventSpec(
                    element.getAttribute("org.eventb.core.predicate"), List.of(), List.of(), ""));
        } else if (!name.isBlank() && element.getTagName().endsWith(".event")) {
            specs.put(name, eventSpec(element));
        }
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element nested) {
                collect(nested, specs);
            }
        }
    }

    private static EventSpec eventSpec(Element event) {
        List<String> guards = new ArrayList<>();
        List<String> actions = new ArrayList<>();
        String refines = "";
        NodeList children = event.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (!(child instanceof Element nested)) {
                continue;
            }
            if (nested.getTagName().endsWith(".guard")) {
                guards.add(nested.getAttribute("org.eventb.core.predicate"));
            } else if (nested.getTagName().endsWith(".action")) {
                actions.add(nested.getAttribute("org.eventb.core.assignment"));
            } else if (nested.getTagName().endsWith(".refinesEvent")) {
                refines = nested.getAttribute("org.eventb.core.target");
            }
        }
        return new EventSpec("", guards, actions, refines);
    }

    private record State(String phase, Boolean flag) {
    }

    private record EventSpec(String predicate, List<String> guards, List<String> actions, String refines) {
    }
}
