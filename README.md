# Social Network Analyzer

Data Structures, Individual Term Project (Project 2)
Student: Muhammed Eren Gençay, 1009820
GitHub repository: https://github.com/MuhammedErenGencay/SocialNetworkAnalyzer

A console application that stores users and friendships as a graph. It finds friends, mutual friends, shortest connection paths and separate communities, and compares BFS with DFS.

## Requirements
- Java 17 or newer (JDK)
- Maven, only for the unit tests

## Run
Windows: double-click `run.bat`, or type `run.bat` in this folder.
macOS / Linux: `sh run.sh`

Both scripts compile the code and start the menu. No internet connection is needed because `lib/algs4.jar` is included.

| Task | Command |
|---|---|
| Menu | `run.bat` / `sh run.sh` |
| Benchmark | `run.bat socialnetwork.tools.Benchmark` / `sh run.sh socialnetwork.tools.Benchmark` |
| Recreate the dataset | `run.bat socialnetwork.tools.DatasetGenerator` / `sh run.sh socialnetwork.tools.DatasetGenerator` |
| Unit tests | `mvn test` |

## Structure
- `src/main/java/socialnetwork/ui`: console menu
- `src/main/java/socialnetwork/model`: `SocialNetwork`, users and friendships
- `src/main/java/socialnetwork/algorithms`: BFS, DFS and connected components, implemented without the library versions
- `src/main/java/socialnetwork/tools`: dataset generator and benchmark
- `src/test/java`: 14 JUnit tests
- `data/network.csv`: 32 users, 63 friendships (simulated)
- `lib/algs4.jar`: Princeton algs4 library (GPLv3), built from https://github.com/kevin-wayne/algs4
- `report/Technical_Report.docx`: technical report

## Library code and sources
`Graph` and `SeparateChainingHashST` come from algs4. The tests also use `BreadthFirstPaths` and `CC` to check the results. The project started from the "Social Network Analyzer, Complete Reference" implementation, which is listed in the report references.
