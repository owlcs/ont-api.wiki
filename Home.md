# Welcome to the ONT-API wiki!
**ONT-API** is a Jena based OWL-API, thus, in addition to the OWL-API interfaces, there is also jena-way to interact with ontology graph directly. 
Please refer to the **[examples](Examples)** page. 
How to include ONT-API into your project see **[maven](Maven)** page.

## Motivation
Pure [Apache Jena](https://github.com/apache/jena) does _NOT_ support [OWL-2 specification](https://www.w3.org/TR/owl2-overview/) 
and pure [OWL-API](https://github.com/owlcs/owlapi) does _NOT_ provide an adequate opportunity to work with an ontological [RDF Graph](https://www.w3.org/TR/rdf11-concepts/). 
ONT-API is an implementation of the OWL-API interfaces on Jena, 
thus, in addition to the structural representation of ontology (axioms), it is possible also to work with underlying graph directly. 
It can be useful to the Jena-users since it allows to use API that meets the modern OWL specification along with other Jena-compatible products (such as topbraid-spin, d2rq, etc). 
It may also be useful to the OWL-API users because the Graph-based solution is more flexible and universal, which allowed solving a number of OWL-API typical problems, 
such as troubles with custom rdf:List, poor compatibility with rdfs-ontologies, unexpected behaviour of different owlapi-parsers and owlapi-storers, etc. 
The downside of this approach is, perhaps, more memory consumption and different **[performance](Performance)**,
so ONT-API may not be always a direct and better replacement of the original OWL-API implementation.

## Concept
The principle of ONT-API is that all information is kept and remains in the very graph (which are not necessarily stored in memory), 
and if a set of triples from this graph corresponds to the axiom, then we can read them in the form of this axiom (i.e. in the structural view). 
Similarly, the writing of axioms goes in triplet form only: axioms are not stored in separately (if not to taking into account caches).
In the ONT-API reading and writing an ontology from a file or a stream happen through Jena RIOT,
however, the original OWL-API mechanisms to read/write also remain working, 
and even are used explicitly if the data format is not supported by Jena (e.g. Functional Syntax, Manchester Syntax, OWL/RDF, etc).
ONT-API supports all OWL-API features and options, but they are somewhat expanded. 
Instead of the original OWL-API interfaces in ONT-API there are the overridden ones with several additional methods to access to Jena-API.
Also, there are new configuration options and the policy with exceptions has been changed a little.
Nevertheless, it is always possible to use the original OWL-API or its parts in conjunction with ONT-API, 
for example, you can just copy an ontology from the ONT-API manager to the OWL-API-impl manager and vice versa.

## IS-A Relation
ONT-API **IS** OWL-API, and can be used in all places where OWL-API is used. 
If you don't understand this, you're, probably, don't need ONT-API at all.

The only factory to access the system is [com.github.owlcs.ontapi.OntManagers](https://github.com/owlcs/ont-api/blob/master/src/main/java/com/github/owlcs/ontapi/OntManagers.java). 
The native OWL-API factory [org.semanticweb.owlapi.apibinding.OWLManager](https://github.com/owlcs/owlapi/blob/version5/apibinding/src/main/java/org/semanticweb/owlapi/apibinding/OWLManager.java) (located in OWL-API-apibinding module) cannot provide ONT-API.
ONT-API does not support injections (`javax.inject.Inject`), 
and, therefore, `org.semanticweb.owlapi.apibinding.OWLManager` cannot return our Jena-based implementation, 
but the opposite is true: `com.github.owlcs.ontapi.OntManagers` provides both implementations - the default reference impl (OWL-API-impl) and this RDF based impl (ONT-API).

## Test coverage
The project contains tests obtained from the OWL-API-contract (an modified copy-paste of the version 5.0.4), which show the working capacity of ONT-API. 
Also, there are a lot of ONT-API specific tests. 
Currently, there are about 5300 test-cases.

## Supported input/output syntaxes.
ONT-API supports format syntax languages of both Apache Jena and OWL-API. 
By default, when loading and saving ontology, the Jena mechanisms have more priority than OWL-API ones. 
For additional details see **[formats](Formats)** page. 

## Project structure
The main class and point to access the system is [com.github.owlcs.ontapi.OntManagers](https://github.com/owlcs/ont-api/blob/master/src/main/java/com/github/owlcs/ontapi/OntManagers.java).
A brief info with descriptions of packages and project parts is available on the **[structure](Project)** page.

## Related projects
See **[references](Links)** page for more info.