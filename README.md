# Railway Logistics

A third-semester team project at ISEP (2025–26) covering freight operations, railway network analysis and hardware signalling.

## Two questions about the network

| Question | Implementation | Tests |
| --- | --- | --- |
| Which links connect all stations at the lowest total weight? | [Minimum spanning tree](src/main/java/graph/MinimalBackboneNetwork.java) | [Backbone tests](src/test/java/graph/MinimalBackboneNetworkTest.java) |
| Which stations play a central role in the network? | [Hub centrality](src/main/java/graph/HubCentralityAnalysis.java) | [Centrality tests](src/test/java/graph/HubCentralityTest.java) |

I implemented these analyses, integrated them into the interface and wrote their tests. I also worked on [Arduino light signals](freightMngt/sprint3/LIGHTSIGNS) and validation for new electric locomotive models.

## Explore the code

The [graph package](src/main/java/graph) includes station and line data. With JDK 22 and Maven, run the focused tests from the project root.

```sh
mvn "-Dtest=MinimalBackboneNetworkTest,HubCentralityTest" test
```

The [embedded component](freightMngt/sprint3) contains the final sprint’s C and assembly sources. Hardware tests require the target board and Unity test framework. Database features require an Oracle instance configured with `RAIL_DB_URL`, `RAIL_DB_USER` and `RAIL_DB_PASSWORD`.

## Credits and scope

Developed by group G102. The contributions described above are Daniel Semenyuk’s. This source snapshot excludes private configuration, assignment documents, historical sprint copies, vendored test libraries and some data fixtures. It is intended for code review and focused testing.
