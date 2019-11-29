To use ONT-API-__2.0.0__ use `git clone` and `mvn install` commands, then update your pom. For 2.x there is no maven release still.
To use ONT-API-__1.4.2__ insert into your pom.xml the following [maven](https://search.maven.org/#search%7Cga%7C1%7Cg%3A%22ru.avicomp%22%20a%3A%22ontapi%22) dependency: 

    <dependency>
         <groupId>ru.avicomp</groupId>
         <artifactId>ontapi</artifactId>
         <version>1.4.2</version>
    </dependency>

or

    <repositories>
        <repository>
            <id>snapshots-repo</id>
            <url>https://oss.sonatype.org/content/repositories/snapshots</url>
            <releases>
                <enabled>false</enabled>
            </releases>
            <snapshots>
                <enabled>true</enabled>
            </snapshots>
        </repository>
    </repositories>
    <dependency>
         <groupId>ru.avicomp</groupId>
         <artifactId>ontapi</artifactId>
         <version>1.4.3-SNAPSHOT</version>
    </dependency>
    
The last snippet is for ongoing snapshot version (from the repository: [sonatype/snapshots](https://oss.sonatype.org/content/repositories/snapshots/com/github/owlcs/ontapi/)). 
Also, the builds are available through https://jitpack.io/ repo.


**History and release notes:**
* _1.4.2_
    * Dependencies: jena-arq 3.12.0, owlapi-api 5.1.11
    * Changes in `OntGraphModel` and `jena` package: [avc#78](https://github.com/owlcs/ont-api/issues/78) (utils), [avc#85](https://github.com/avicomp/ont-api/issues/85) (stream-api), [avc#86](https://github.com/avicomp/ont-api/issues/86) (usability)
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
    * Remove owlapi-impl dependency ([issue #10](https://github.com/avicomp/ont-api/issues/10))
    * Bugfixing and minor features
* _1.1.0_
    * Basic dependencies: jena 3.6.0 (jena-arq), owl-api 5.1.4 (owlapi-api, owlapi-impl)    
    * Remove other OWL-API dependencies ([issue #9](https://github.com/avicomp/ont-api/issues/9)): _To enable that OWL-API features you need to insert corresponding dependencies to your pom.xml. E.g.: to have possibility to read/write in OWL/RDF syntax, the maven dependency net.sourceforge.owlapi:owlapi-parsers:5.X.X should be spelled out._
    * Refactoring internal mechanisms and interfaces, add cache (caffeine)
    * Other minor bugfixing and features.
* _1.0.1_ 
    * Possibility to pass graph directly to manager ([issue #3](https://github.com/avicomp/ont-api/issues/3))
    * Other bugfixing and minor features
* _1.0.0_ 
    * Initial release. 
    * Basic dependencies: jena 3.0.1, owl-api 5.0.1