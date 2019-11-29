##### LLS Benchmark
[Here](src/main/java/com/github/owlcs/jmh/LoadListSaveBenchmark.java "Java Source File") is a simple load-list-save (LLS) benchmark, 
which demonstrates that the whole-cycle performance is almost identical for both ONT-API and OWL-API-impl 
(though, with a slight margin in favour of ONT-API):

    Benchmark                                             (data)   Mode  Cnt        Score        Error    Units
    LoadListSaveBenchmark.ONT_withoutTransformations       PIZZA  thrpt   25     2880,808 ±     10,390  ops/min
    LoadListSaveBenchmark.ONT_withTransformations          PIZZA  thrpt   25     2367,515 ±     27,375  ops/min
    LoadListSaveBenchmark.OWL                              PIZZA  thrpt   25     2032,284 ±     17,612  ops/min
    LoadListSaveBenchmark.ONT_withoutTransformations      FAMILY  thrpt   25     1130,058 ±      9,702  ops/min
    LoadListSaveBenchmark.ONT_withTransformations         FAMILY  thrpt   25     1000,395 ±      6,660  ops/min
    LoadListSaveBenchmark.OWL                             FAMILY  thrpt   25      902,237 ±      9,451  ops/min
    LoadListSaveBenchmark.ONT_withoutTransformations       GALEN  thrpt   25       14,325 ±      0,159  ops/min
    LoadListSaveBenchmark.ONT_withTransformations          GALEN  thrpt   25       12,260 ±      0,201  ops/min
    LoadListSaveBenchmark.OWL                              GALEN  thrpt   25       12,069 ±      0,727  ops/min    
    LoadListSaveBenchmark.ONT_withoutTransformations          PS  thrpt   25      111,698 ±      0,834  ops/min
    LoadListSaveBenchmark.ONT_withTransformations             PS  thrpt   25      103,213 ±      0,329  ops/min
    LoadListSaveBenchmark.OWL                                 PS  thrpt   25       60,836 ±      9,537  ops/min    
    LoadListSaveBenchmark.ONT_withoutTransformations          HP  thrpt   25       11,250 ±      0,307  ops/min
    LoadListSaveBenchmark.ONT_withTransformations             HP  thrpt   25       10,253 ±      0,155  ops/min
    LoadListSaveBenchmark.OWL                                 HP  thrpt   25       10,309 ±      0,071  ops/min    
    LoadListSaveBenchmark.ONT_withoutTransformations         TTO  thrpt   25        5,773 ±      0,188  ops/min
    LoadListSaveBenchmark.ONT_withTransformations            TTO  thrpt   25        5,570 ±      0,211  ops/min
    LoadListSaveBenchmark.OWL                                TTO  thrpt   25        5,260 ±      0,094  ops/min

##### LA Benchmark
[Here](src/main/java/com/github/owlcs/jmh/ListAxiomsBenchmark.java "Java Source File") is a simple list axioms (LA) benchmark: 
    
    Benchmark                                             (data)   Mode  Cnt        Score        Error    Units
    ListAxiomsBenchmark.listAxioms                     PIZZA_ONT  thrpt   25  8098198,855 ±  76340,336  ops/min
    ListAxiomsBenchmark.listAxioms                     PIZZA_OWL  thrpt   25  6748929,077 ± 157951,713  ops/min    
    ListAxiomsBenchmark.listAxioms                    FAMILY_ONT  thrpt   25  2911477,804 ±  85953,578  ops/min
    ListAxiomsBenchmark.listAxioms                    FAMILY_OWL  thrpt   25  2341684,357 ±  44758,190  ops/min    
    ListAxiomsBenchmark.listAxioms                     GALEN_ONT  thrpt   25    27151,853 ±   1315,142  ops/min
    ListAxiomsBenchmark.listAxioms                     GALEN_OWL  thrpt   25    23279,059 ±   1550,999  ops/min    
    ListAxiomsBenchmark.listAxioms                        PS_ONT  thrpt   25   177602,062 ±   4611,571  ops/min
    ListAxiomsBenchmark.listAxioms                        PS_OWL  thrpt   25   105446,668 ±   1514,300  ops/min    
    ListAxiomsBenchmark.listAxioms                        HP_ONT  thrpt   25    18905,737 ±   1532,249  ops/min
    ListAxiomsBenchmark.listAxioms                        HP_OWL  thrpt   25    12033,119 ±    218,133  ops/min    
    ListAxiomsBenchmark.listAxioms                       TTO_ONT  thrpt   25     7506,495 ±    586,333  ops/min
    ListAxiomsBenchmark.listAxioms                       TTO_OWL  thrpt   25     5179,256 ±    131,521  ops/min
 
##### The used configuration:
- [ONT-API:1.4.2](https://github.com/owlcs/ont-api/releases/tag/1.4.2) (with jena-arq 3.12.0), OWL-API:5.1.11 (owlapi-impl, owlapi-apibinding, owlapi-rio)
- JMH version: 1.21
- VM version: JDK 1.8.0_201, Java HotSpot(TM) 64-Bit Server VM, 25.201-b09
- Benchmark mode: Throughput, ops/time 
- Warmup: 5 iterations, 10 s each
- Measurement: 5 iterations, 10 s each
- Timeout: 10 min per iteration
- Threads: 1 thread, will synchronize iterations 
- The full output in a single [file](out/OWLv5111vsONTv142.LLS&LA.05082019.txt "Text File") (and [here](out/OWLv5111vsONTv141.LLS&LA.04062019.txt "Text File") is for previous release)
- The working benchmark code is available in this wiki itself. Just do `git clone` for the wiki.  
- Used ontologies:

| name   | triples | axioms | size     |
| :---   | ---:    | ---:   | ---:     |
| PIZZA  | 1937    | 945    | 107.40KB |
| FAMILY | 5017    | 2845   | 207.99KB |
| PS     | 38873   | 38872  | 4.04MB   |
| GALEN  | 281492  | 96463  | 32.91MB  |
| HP     | 367315  | 143855 | 37.15MB  |
| TTO    | 650339  | 336291 | 58.97MB  |

##### Notes, explanations and thoughts:

- TURTLE was taken as the input and output formats for all tests. 
Read/write operations are faster when using ONT-API, 
because the underlying Jena RIOT works faster (and, please note, it is significantly better - at least for TTL) then OWL-API parsers do.
This is due to the nature of these APIs: the original OWL-API (including default implementation and parsers/storers) is OWL centric, while Jena is RDF centric. 
Since all data is actually RDF, and OWL is just sub-language on the top of RDF, 
it is not surprising that Jena TTL works better. More about this see in the description of the method [com.github.owlcs.ontapi.config.LoadSettings#isUseOWLParsersToLoad()](https://github.com/owlcs/ont-api/blob/master/src/main/java/com/github/owlcs/ontapi/config/LoadSettings.java#L123)

- The LLS benchmark statistic above is taken both with enabled (default) and disabled graph-transformations, 
while the ontologies used do not require any tuning, since they are already good OWL2 ontologies.  
If the graph transformation option is turned off the benchmarks unequivocally shows that ONT-API is faster in all cases.
 
- The first iterating over axioms is faster when using OWL-API, since all objects there are already stored in memory in the same form as they are required. 
While in ONT-API there is only RDF graph, and to retrieve some axiom it is need to read it from a graph, and then, possibly, cache it. 
But the LA benchmark statistic above show the opposite, since a collecting a cache is performed in warmup iteration. 
Also, OWL-API impl currently (v5.1.11) uses [HPPC](https://github.com/carrotsearch/hppc), it seems, in order to reduce memory consumption, 
while ONT-API uses the standard Array to provide fast iterations, not taking care much about memory.
  
- How to deal with big ontologies? By default, the original OWL-API impl uses much less memory than ONT-API. 
But you can put your Graph inside Apache Jena [TBD](https://jena.apache.org/documentation/tdb/) or [TBD2](https://jena.apache.org/documentation/tdb2/).
Also you can disable whole cache or just part of it, for more details about this see the [com.github.owlcs.ontapi.config.CacheSettings](https://github.com/owlcs/ont-api/blob/master/src/main/java/com/github/owlcs/ontapi/config/CacheSettings.java) class.

- The good LLS and LA statistics demonstrate that the RDF-centric approach is not only more convenient, flexible and extendable. 
 It may also be fast. To make all the rest operations faster - is a main leitmotif of work on the subsequent releases.   
 
- JMH recalls: the numbers above are just data. Do not assume the numbers tell you what you want them to tell.