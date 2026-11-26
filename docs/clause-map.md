# XML-binary Optimized Packaging, 25 January 2005

Pinned copy: `references/REC-xop10-20050125.html`. This is the W3C Recommendation of 25 January 2005. The errata page is an erratum that `markup:amends` the recommendation. It is not a second pinned file. SOAP Message Transmission Optimization Mechanism is not this ontology.

Extractor section ids are the clause numbers. Four ids are the last anchor before the next heading, because the recommendation puts the anchor inside the heading: `xop_package_svg_sample` is 1.3, `tabnsprefixes` is section 2, `RFC2732` is B.2, and `W3C.soap-part2` is the acknowledgements.

## Incorporated documents

The modeled edition of `https://hiltonroscoe.com/ns/gufo/infoset#` at gufo-infoset `79df01ee3c2f90f9bda295dac64bb0a4145d7ff6` is `XML Information Set (Second Edition), 4 February 2004`. That string is the recommendation label and the clause-map title of that ontology. The XOP bibliography names XML Information Set (Second Edition), 04 Feb 2004, and gives the undated latest-version address beside that dated entry. The address is not a different edition. The strings name the same document, the same edition, and the same date. The entry is not an implementation-defined alternative.

No owner axiom of the information set is false of an original infoset, a XOP infoset, a reconstituted infoset, an `Include` element information item, or an `href` attribute information item. Each of those is an abstract individual of the owner class. The spine imports `https://hiltonroscoe.com/ns/gufo/infoset#` and `https://hiltonroscoe.com/ns/gufo/infoset#information-items`. This ontology does not redeclare an information item.

The package is not an information set. This owner axiom is false of a package: `infoset:InformationSet` is an abstract data set of information items. A package is a functional complex of parts. It is not a subclass, and it does not `markup:alignsWith` the information set.

| Document | Cited edition | Modeled edition | Row |
|---|---|---|---|
| XML Information Set | XML Information Set (Second Edition), 4 February 2004 | the same string | T5, same construct and narrowing. Import. No owner axiom is false of the infoset classes below. |
| XML | XML 1.0 (Third Edition), 4 February 2004, or XML 1.1, 4 February 2004 | XML 1.0 (Fifth Edition, 26 November 2008) | T2. Citation. Not an import. Not a subclass. `xop:XopDocument` `markup:alignsWith` the Fifth Edition document class. The cited edition is not the modeled edition. |
| Namespaces | Namespaces in XML, 14 January 1999, or Namespaces in XML 1.1, 4 February 2004 | Namespaces in XML 1.0 (Third Edition, 8 December 2009) | T2. Citation. Not an import. Not a subclass. |
| URI | RFC 2396, August 1998, as amended by RFC 2732, December 1999 | RFC 3986, STD 66, January 2005 | T2. Citation. Not an import. No URI class is declared. |
| XML Schema, media types, RFC 2119, RFC 2387, RFC 2392, RFC 2557, RFC 3023 | the dated entries in B.1 | none | T4. Citation. No schema type and no media-type class from those documents. |
| SOAP MTOM, the representation header, SOAP 1.2, XML Encryption, canonicalization | the dated entries in B.1 and B.2 | none | T4. SOAP MTOM is not this ontology. No SOAP class. |

## Modules

| Phase | Module | What it holds |
|---|---|---|
| P1 | `ontology/foundational.ttl` | Spine. Imports gUFO, markup, and the information set. No domain class. |
| P2 | `ontology/packaging.ttl` | The XOP infoset, the package, the `Include` item, and the MIME mechanism. |
| P2 | `ontology/alignment.ttl` | `markup:alignsWith` for the XML document, element, and attribute. |
| P2 | `ontology/citations.ttl` | Citation records. Not in the reasoned spine. |

`xop:PackagingMechanism` is a `gufo:Type` and `gufo:categorizes` `xop:XopPackage`. `xop:MimeMultipartRelatedPackage` is an instance of that type and a subclass of the package. `xop:XopMediaType` categorizes `xop:XopDocument` the same way. There is no local classifies property.

A XOP document is not an XML element and not a document information item. The cited edition is XML 1.0 Third Edition or XML 1.1 and the modeled edition is the Fifth Edition of 26 November 2008, so `xop:XopDocument` is not a subclass and the XML ontology is not imported. It `markup:alignsWith` the Fifth Edition document class. The false owner axiom of `xml1:Element` is `rdfs:subClassOf gufo:FunctionalComplex`. An include element information item is an abstract individual. The false owner axiom of `xml1:Attribute` is `rdfs:subClassOf gufo:IntrinsicMode`. An href attribute information item is an abstract individual.
