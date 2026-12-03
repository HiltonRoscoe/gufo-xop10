# gUFO-XOP 1.0

A gUFO specification ontology of XML-binary Optimized Packaging, W3C Recommendation 25 January 2005. Namespace `https://hiltonroscoe.com/ns/gufo/xop#`. Turtle prefix `xop`.

Pinned edition: `references/REC-xop10-20050125.html`. The errata amend that recommendation and are not a second pinned file. SOAP Message Transmission Optimization Mechanism is not this ontology.

The modeled edition of the information set at gufo-infoset `79df01ee3c2f90f9bda295dac64bb0a4145d7ff6` is `XML Information Set (Second Edition), 4 February 2004`. The XOP bibliography names that document, that edition, and that date. No owner axiom of the information set is false of a XOP infoset, an Include element information item, or an href attribute information item, so the spine imports it. The package is not an information set. XML 1.0 Third Edition or XML 1.1, Namespaces 1999 or Namespaces 1.1, and RFC 2396 are cited and not imported.

The gate is `com.hiltonroscoe.gufo:gufo-harness`. This repository does not vendor gUFO or the gUFO shapes. `Bundled.gufoOntology()` and `Bundled.gufoShapes()` supply them. Manifest and registry terms are `https://hiltonroscoe.com/ns/gufo/coverage#`, prefix `cov`, from `com.hiltonroscoe.gufo:gufo-coverage`. Clause and coverage individuals stay in this namespace. The spine declares `cov:clauseNumber` and does not import the vocabulary. Glossary generation, content-model automata, and infoset lowering are not part of the harness. Add them here only when this specification needs them.


The gate re-extracts each `.html`, `.htm`, `.xhtml`, `.xml`, and `.txt` file in `references/` and compares it with `ontology/extracted-manifest.txt` and `ontology/provisions.tsv`. `gufo-harness-html` is already a test dependency. A PDF edition adds `com.hiltonroscoe.gufo:gufo-harness-pdf` and is not part of that comparison.


```powershell
.\ci\gate.ps1
```

The gate is the OWL 2 DL profile, HermiT consistency and coherence, gUFO SHACL, the competency catalog, and a coverage entry for every leaf. `cq/foundational-cq.ttl` is the question list. A negative is an inconsistency probe or an asserted `owl:disjointWith`. A phase passes only when all of them pass. The sibling checkout `../gufo-markup` supplies the markup import.

Definitions in the Turtle are original wording. `xop:specQuote` is declared and unused.

When the gate fails, use `skills/ontology-inconsistency-triage/`. Fix a modeling error. Stop when the specification text does not force the reading.


```
references/                    pinned edition (PDF files are gitignored)
ontology/foundational.ttl      Phase 1 spine. Imports gUFO, markup, and the information set
ontology/foundational-abox.ttl Phase 1 examples. Empty
ontology/packaging.ttl         Phase 2. The XOP infoset, the Include item, and the package
ontology/packaging-abox.ttl    one original infoset, one XOP infoset, and one package
ontology/alignment.ttl         markup:alignsWith for the XML document, element, and attribute
ontology/citations.ttl         citation records. Not imported by the spine
ontology/clauses.ttl           leaf manifest
ontology/coverage.ttl          one Coverage- entry per leaf
ontology/extracted-manifest.txt  re-extraction of references/
ontology/provisions.tsv        requirement rows from that extraction
cq/                            competency-question catalogs the gate executes
docs/clause-map.md             clause to phase map, written before any class
eventb/                        Camille text and the Event-B registry. Not imported
tests are under src/test/java
skills/ontology-inconsistency-triage/
ci/gate.ps1
```

Write the clause map before adding a class. Generation declares no domain class. Do not fill the empty spine with a `gufo:Kind` of `gufo:Object`. For each construct that also exists in another ontology, record import, subclass, alignment, citation, or a shared third ontology in the module comment before the axiom. Modules of this specification import one another. Do not add classes to another specification's namespace.

Each later phase is one module, one A-box, one catalog, and one gate test. A normative production is encoded, or recorded with a rationale that names an expressivity limit.
