To use the latest ONT-API:__4.2.2__ release 
please insert into your pom.xml the following [maven](https://central.sonatype.com/artifact/com.github.owlcs/ontapi/4.2.2) sections: 
     
```xml 
<dependency>
    <groupId>com.github.owlcs</groupId>
    <artifactId>ontapi</artifactId>
    <version>4.2.2</version>
</dependency> 
```
and for dependencies (https://jitpack.io/#sszuev/concurrent-rdf-graph), since 3.0.4, need to use jitpack:
```xml                          
<repositories>
  <repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
  </repository>
</repositories>
```

**History and release notes:**

* _4.2.2_
  * dependencies: jena-ontapi 6.2.0
  * fix [#60](https://github.com/owlcs/ont-api/issues/60)

* _4.2.1_
  * dependencies: jena-ontapi 6.0.0
  * fix [#59](https://github.com/owlcs/ont-api/issues/59)

* _4.2.0_
  * dependencies: jena-ontapi 6.0.0
  * fix [#58](https://github.com/owlcs/ont-api/issues/58)

* _4.1.1_
  * dependencies: jena-ontapi 5.4.0
  * fix [#57](https://github.com/owlcs/ont-api/issues/57)

* _4.1.0_
  * dependencies: jena-ontapi 5.3.0, owlapi-api 5.5.0, caffeine 3.2.0
  * Native support OWL2 EL, QL, RL [#54](https://github.com/owlcs/ont-api/issues/54)
  * Support InfModel on axioms (OWLOntology) level [#55](https://github.com/owlcs/ont-api/issues/55)

* _4.0.0_
  * java17
  * dependencies: jena-ontapi 5.1.0, owlapi-api 5.5.0, caffeine 3.1.8
  * [#56] switch to use Jena's OntModel (jena-ontapi 5.1.0)
  
* _3.5.0_
  * dependencies: jena-arq 4.10.0, owlapi-api 5.5.0, caffeine 3.1.8
  * [#45] full support InfModel: switch to use [jena-owl2](https://github.com/sszuev/jena-owl2); related refactoring
  * [concurrent-rdf-graph:1.1.0-java](https://github.com/sszuev/concurrent-rdf-graph) instead of kotlin-version

* _3.0.5_
  * dependencies: jena-arq 4.10.0, owlapi-api 5.5.0, caffeine 3.1.8
  * [#50] return back to single-module schema
  * [#53] -- saveOntology: OutputStream should not be closed
  * another minor refactoring

* _3.0.4_
  * dependencies: jena-arq 4.7.0, owlapi-api 5.5.0, caffeine 3.1.5
  * single jar publishing, modules :jena-impl & :owlapi-impl & :distribution [#44]
  * replace RWLockedGraph with `:concurrent-rdf-graph` [#38]
  * use `OWLObject` instead of `ONTObject` in public api + add corresponding setting [#42]
  
* _3.0.1_
    * dependencies: jena-arq 4.5.0, owlapi-api 5.1.20, caffeine 3.1.1
    * some minor refactoring and optimizations 
    * fix writing mechanism
    * `OntGraphDocumentSource` as interface
* _3.0.0_
    * Java 11+
    * Dependencies: jena-arq 4.2.0, owlapi-api 5.1.19, caffeine 3.0.4
    * optimization and bugfix

* _2.1.0_
    * Dependencies: jena-arq 3.16.0, owlapi-api 5.1.14, caffeine 2.8.6
    * Optimization (AxiomTranslator: [#20](https://github.com/owlcs/ont-api/issues/20), 
    [#26](https://github.com/owlcs/ont-api/issues/26), 
    Signature: [#15](https://github.com/owlcs/ont-api/issues/15), 
    ReferencingAxioms: [#11](https://github.com/owlcs/ont-api/issues/11), 
    SearchByObject: [#12](https://github.com/owlcs/ont-api/issues/12))
    * New functionality (DirectManager: [#25](https://github.com/owlcs/ont-api/issues/25), 
    Config: [#22](https://github.com/owlcs/ont-api/issues/22), Changes in `OntManagers`, etc)
    * Minor enhancements [#27](https://github.com/owlcs/ont-api/issues/27), [#14](https://github.com/owlcs/ont-api/issues/14), [#10](https://github.com/owlcs/ont-api/issues/10)
    * Minor bugfix [#17](https://github.com/owlcs/ont-api/issues/17), [#16](https://github.com/owlcs/ont-api/issues/16), [#13](https://github.com/owlcs/ont-api/issues/13), [#9](https://github.com/owlcs/ont-api/issues/9)

* _2.0.0_
    * Dependencies: jena-arq 3.13.1, owlapi-api 5.1.11, caffeine 2.8.0
    * Total refactoring ([#1](https://github.com/owlcs/ont-api/issues/1), [#4](https://github.com/owlcs/ont-api/issues/4) , [#8](https://github.com/owlcs/ont-api/issues/8), etc) - changing namespaces, renaming, removing, re-licensing, etc
    * Changing internals - improving performance and memory consumption ([#2](https://github.com/owlcs/ont-api/issues/2) , etc)    
    * Minor bug-fixing ([#3](https://github.com/owlcs/ont-api/issues/3), [#5](https://github.com/owlcs/ont-api/issues/5), [#6](https://github.com/owlcs/ont-api/issues/6))    
    
* _1.4.2_
    * Dependencies: jena-arq 3.12.0, owlapi-api 5.1.11
    * Changes in `OntGraphModel` and `jena` package: [avc#78](https://github.com/avicomp/ont-api/issues/78) (utils), [avc#85](https://github.com/avicomp/ont-api/issues/85) (stream-api), [avc#86](https://github.com/avicomp/ont-api/issues/86) (usability)
    * Major changes in internals related to `CacheSettings` ([avc#95](https://github.com/avicomp/ont-api/issues/95), 
    [avc#96](https://github.com/avicomp/ont-api/issues/96)), 
    removing ontology content operations ([avc#90](https://github.com/avicomp/ont-api/issues/90)), 
    ontology factory ([avc#81](https://github.com/avicomp/ont-api/issues/81), 
    [avc#77](https://github.com/avicomp/ont-api/issues/77), [avc#89](https://github.com/avicomp/ont-api/issues/89)), etc
    * other bugfixing and minor features: [avc#84](https://github.com/avicomp/ont-api/issues/84) (list individuals), 
    [avc#80](https://github.com/avicomp/ont-api/issues/80) (creation `UnionGraph`), 
    [avc#88](https://github.com/avicomp/ont-api/issues/88) (internals, cache),
    [avc#89](https://github.com/avicomp/ont-api/issues/89) & 
    [avc#92](https://github.com/avicomp/ont-api/issues/92) (working with native OWL-API parsers, cache settings), 
    [avc#93](https://github.com/avicomp/ont-api/issues/93) (bug with bulk annotations), 
    [avc#96](https://github.com/avicomp/ont-api/issues/96) (missed cache settings), 
    [avc#97](https://github.com/avicomp/ont-api/issues/97) (n-ary data-property restrictions), 
    [avc#99](https://github.com/avicomp/ont-api/issues/99) (internals, add content object), etc

* _1.4.1_
    * Dependencies: jena-arq 3.12.0, owlapi-api 5.1.11
    * fix [avc#71](https://github.com/avicomp/ont-api/issues/71) - the major optimization regression that affects working with concurrent manager/ontology. 
    If you still want _1.4.0_ release, either do not use a [concurrent manager](https://github.com/avicomp/ont-api/blob/1.4.0/src/main/java/com/github/avicomp/ontapi/OntManagers.java#L109), 
    or, as a workaround, disable [nodes cache](https://github.com/avicomp/ont-api/blob/1.4.0/src/main/java/com/github/avicomp/ontapi/config/CacheControl.java#L36) for it (e.g. `manager.getOntologyConfigurator().setLoadNodesCacheSize(-1)`). 
    * other minor bugfixing and features: [avc#73](https://github.com/avicomp/ont-api/issues/73) - do not require `owl:NamedIndividuals`; [avc#74](https://github.com/avicomp/ont-api/issues/74) - fix `OntologyManager#copyOntology(..)`; [avc#75](https://github.com/avicomp/ont-api/issues/75) - add ignore imports load config parameter; [avc#77](https://github.com/avicomp/ont-api/issues/77) - changes in `OntologyFactory` interface
    
* _1.4.0_
    * Dependencies: jena-arq 3.11.0, owlapi-api 5.1.9
    * Improve load performance & cache control options
    * Refactoring of RDF Model ([avc#32](https://github.com/avicomp/ont-api/issues/32), [avc#66](https://github.com/avicomp/ont-api/issues/66) , [avc#69](https://github.com/avicomp/ont-api/issues/69))
    * bugfixing, refactoring, some other minor features ([avc#65](https://github.com/avicomp/ont-api/issues/65) , [avc#52](https://github.com/avicomp/ont-api/issues/52), etc)

* _1.4.0-SNAPSHOT_
    * Dependencies: jena-arq 3.10.0, owlapi-api 5.1.9
    * working

* _1.3.2_
    * Dependencies: jena 3.9.0, owl-api 5.1.8
    * Bugfixing and minor features

* _1.3.1_
    * Dependencies: jena 3.8.0, owl-api 5.1.6-5.1.7
* _1.3.0_
    * Dependencies: jena 3.7.0, owl-api 5.1.5
    * New functionality (related to OntConfig, OntGraphModel), changes in internal mechanisms
    * Bugfixing, improving performance

* _1.2.1-SNAPSHOT_
    * Basic dependencies: jena 3.7.0 (jena-arq), owl-api 5.1.4 (owlapi-api)   
* _1.2.0_
    * Basic dependencies: jena 3.6.0 (jena-arq), owl-api 5.1.4 (owlapi-api)    
    * Remove owlapi-impl dependency ([avc#10](https://github.com/avicomp/ont-api/issues/10))
    * Bugfixing and minor features
* _1.1.0_
    * Basic dependencies: jena 3.6.0 (jena-arq), owl-api 5.1.4 (owlapi-api, owlapi-impl)    
    * Remove other OWL-API dependencies ([avc#9](https://github.com/avicomp/ont-api/issues/9)): _To enable that OWL-API features you need to insert corresponding dependencies to your pom.xml. E.g.: to have possibility to read/write in OWL/RDF syntax, the maven dependency net.sourceforge.owlapi:owlapi-parsers:5.X.X should be spelled out._
    * Refactoring internal mechanisms and interfaces, add cache (caffeine)
    * Other minor bugfixing and features.
* _1.0.1_ 
    * Possibility to pass graph directly to manager ([avc#3](https://github.com/avicomp/ont-api/issues/3))
    * Other bugfixing and minor features
* _1.0.0_ 
    * Initial release. 
    * Basic dependencies: jena 3.0.1, owl-api 5.0.1