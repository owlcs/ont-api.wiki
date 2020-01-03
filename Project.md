* The root of project (package __[com.github.owlcs.ontapi](https://github.com/owlcs/ont-api/tree/master/src/main/java/com/github/owlcs/ontapi)__) contains the core classes. 
Some of them are:
    * _OntManagers_ - the factory access point to the ONT-API `OWLOntologyManager` and also to the default OWL-API-impl, if it is present in dependencies.
    * _OntologyManager_ is an extended __org.semanticweb.owlapi.model.OWLOntologyManager__ with access to overridden _OWLOntology_  - _Ontology_. 
    * _Ontology_ is an extended __org.semanticweb.owlapi.model.OWLOntology__ with the method to get [RDF Graph Model](https://github.com/apache/jena/blob/master/jena-core/src/main/java/org/apache/jena/rdf/model/Model.java) shadow and the methods to manage axioms cache.
    * _OntologyFactory_ is an extended __org.semanticweb.owlapi.model.OWLOntologyFactory__, the point to create and load (read) ontologies from a source.
    * _DataFactory_ is an extended __org.semanticweb.owlapi.model.OWLDataFactory__, the point to create OWL components (`OWLObject`s and `OWLAxiom`s).
    * _OntFormat_ - is the bridge between __org.apache.jena.riot.Lang__ and __org.semanticweb.owlapi.model.OWLDocumentFormat__, an enum containing 22 constants reflecting supported syntaxes. 
* Package __[com.github.owlcs.ontapi.internal](https://github.com/owlcs/ont-api/tree/master/src/main/java/com/github/owlcs/ontapi/internal)__ contains Axiom Translators (a collection of triples-to-axioms and axiom-to-triples mappings), technical interfaces and some helpers. Some of the important classes are:
    * _AxiomTranslator_ - it is the base for any axiom translator. There are 39 axiom translators, each of them corresponds to the particular axiom-type.
    * _AxiomParserProvider_ - factory to produce `AxiomTranslator`
    * _InternalModel_ - it is the buffer model between graph-triple and structural representation.
* Package __[com.github.owlcs.ontapi.config](https://github.com/owlcs/ont-api/tree/master/src/main/java/com/github/owlcs/ontapi/config)__ contains classes to work with project settings. Main classes:
    * _OntConfig_ - it is overridden __org.semanticweb.owlapi.model.OntologyConfigurator__, global manager config and builder 
for _OntLoaderConfiguration_ and _OntWriterConfiguration_.
    * _OntLoaderConfiguration_ - overridden __org.semanticweb.owlapi.model.OWLOntologyLoaderConfiguration__ with new ONT-API options to manage axiom reading and loading behaviour.
    * _OntWriterConfiguration_ - overridden __org.semanticweb.owlapi.model.OWLOntologyWriterConfiguration__ with new ONT-API options to manage axiom whiting.
* Package __[com.github.owlcs.ontapi.jena](https://github.com/owlcs/ont-api/tree/master/src/main/java/com/github/owlcs/ontapi/jena)__ is a separated subsystem with a main class __[com.github.owlcs.ontapi.jena.model.OntModel](https://github.com/owlcs/ont-api/blob/master/src/main/java/com/github/owlcs/ontapi/jena/model/OntModel.java)__ 
which is analogue of __[org.apache.jena.ontology.OntModel](https://github.com/apache/jena/blob/master/jena-core/src/main/java/org/apache/jena/ontology/OntModel.java)__, but for OWL-2-DL. 
This subsystem is a core of ONT-API and can be used autonomously. 
Some of the basic components are:
    * _com.github.owlcs.ontapi.jena.model.OntModel_ is a main class of this subsystem. It is an extended __org.apache.jena.rdf.model.Model__, the facade and wrapper to the Graph (see also _UnionGraph_).
    * _com.github.owlcs.ontapi.jena.model.OntStatement_ is an extended __org.apache.jena.rdf.model.Statement__, which is linked to the ont-graph-model. 
    * _com.github.owlcs.ontapi.jena.model.OntObject_. It is our analogue of __org.apache.jena.ontology.OntResource__, 
    the basis of any OWL (jena) objects, which are also contained in _model_ package.
    * _com.github.owlcs.ontapi.jena.model.OntEntity_. It is an _OntObject_ for named resources (OWL-entities): class, datatype, 
    annotation property, data property, object property and named individual.
    * _com.github.owlcs.ontapi.jena.impl.conf.OntPersonality_ is an extended __org.apache.jena.enhanced.Personality__, 
    the interface/implementation mapping, which provides a kind of polymorphism on Jena resources. This mechanism can be used to regulate behaviour on 'illegal punnings'.
    * _com.github.owlcs.ontapi.jena.UnionGraph_ is our analogue of __org.apache.jena.graph.compose.MultiUnion__, a hierarchical graph, which underlies any ontology.
* Package __[com.github.owlcs.ontapi.transforms](https://github.com/owlcs/ont-api/tree/master/src/main/java/com/github/owlcs/ontapi/transforms)__ is another small subsystem, which can be used separately. 
It puts in order any ontological graph (RDFS, OWL1, etc) before using the main API. There are two significant classes:
    * _Transform_ - it is an abstract superclass for any rdf-graph-transformer. 
    * _GraphTransformers_ - it is the transforms storage and a point to access to any of them.
* Package __[com.github.owlcs.ontapi.owlapi](https://github.com/owlcs/ont-api/tree/master/src/main/java/com/github/owlcs/ontapi/owlapi)__ contains OWL-component implementations (`OWLObject`s), developed originally for owlapi-impl by its contributors. The factory __[com.github.owlcs.ontapi.DataFactory](https://github.com/owlcs/ont-api/blob/master/src/main/java/com/github/owlcs/ontapi/DataFactory.java)__ is an accessor to them.    
