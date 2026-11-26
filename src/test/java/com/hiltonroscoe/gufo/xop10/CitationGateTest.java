package com.hiltonroscoe.gufo.xop10;

import com.hiltonroscoe.gufo.harness.Bundled;
import com.hiltonroscoe.gufo.harness.gate.CqCatalog;
import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import com.hiltonroscoe.gufo.harness.gate.Gate;
import com.hiltonroscoe.gufo.harness.gate.ReferenceAudit;
import com.hiltonroscoe.gufo.harness.gate.SupportOntology;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Citation record. Loaded on its own so a differing edition is not an import
 * of the reasoned spine. The citation document IRI is xop#citations.
 */
class CitationGateTest {

    private static final String NS = "https://hiltonroscoe.com/ns/gufo/xop#";
    private static final String MARKUP = "https://hiltonroscoe.com/ns/gufo/markup#";
    private static final String CITATION = "https://hiltonroscoe.com/ns/gufo/citation#";
    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();

    @Test
    void citationsRecordTheEditionGap() throws Exception {
        Path file = ROOT.resolve("ontology/citations.ttl");
        String text = Files.readString(file, StandardCharsets.UTF_8);
        for (String iri : List.of(
                "https://hiltonroscoe.com/ns/gufo/infoset#",
                "https://hiltonroscoe.com/ns/gufo/infoset#information-items",
                "https://hiltonroscoe.com/ns/gufo/xml#",
                "https://hiltonroscoe.com/ns/gufo/xmlns#",
                "https://hiltonroscoe.com/ns/gufo/uri#",
                "https://hiltonroscoe.com/ns/gufo/xop#")) {
            assertFalse(text.contains("owl:imports <" + iri + ">"), iri);
        }
        assertTrue(text.contains("owl:imports <" + CITATION + ">"), text);

        var cqs = CqCatalog.read(ROOT.resolve("cq/citations-cq.ttl"));
        var openWorld = cqs.stream().filter(CqSpec::openWorldNegative).map(CqSpec::id).toList();
        assertTrue(openWorld.isEmpty(), "open-world negative does not count: " + openWorld);

        Path markup = sibling("gufo-markup", "ontology/foundational.ttl");
        Path citation = sibling("gufo-citation", "ontology/gufo-citation.ttl");
        Path infoset = sibling("gufo-infoset", "ontology/foundational.ttl");
        assertTrue(Files.isRegularFile(markup), "sibling ontology is required and was not found: " + markup);
        assertTrue(Files.isRegularFile(citation), "sibling ontology is required and was not found: " + citation);
        assertTrue(Files.isRegularFile(infoset), "sibling ontology is required and was not found: " + infoset);

        var support = List.of(
                new SupportOntology(Bundled.GUFO_IRI, Bundled.gufoOntology()),
                new SupportOntology(MARKUP, markup),
                new SupportOntology(CITATION, citation));
        var gate = new Gate(NS, List.of(file), support,
                List.of(Bundled.gufoShapes()), cqs, null);
        var result = gate.run();
        assertTrue(result.passed(), result.report());

        var editionFiles = List.of(ROOT.resolve("ontology/foundational.ttl"), file);
        var violations = ReferenceAudit.check(NS, editionFiles, List.of(
                new SupportOntology("https://hiltonroscoe.com/ns/gufo/infoset#", infoset)));
        assertTrue(violations.isEmpty(), violations.toString());
    }

    private static Path sibling(String repo, String relative) {
        return ROOT.resolve("..").resolve(repo).resolve(relative).normalize();
    }
}
