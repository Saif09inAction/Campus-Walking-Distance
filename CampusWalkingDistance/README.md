# Campus Walking Distance

**Case Study No. 119**  
**Subject:** Data Structures and Algorithms - III  
**Student:** Mohammed Saif Salmani  
**Program:** B.Tech CSE 2024-28, Semester V  
**Course outcome:** CO5 — Tree distance queries and Lowest Common Ancestor (LCA)

A console program that stores a campus map as an unweighted tree and answers shortest walking distances. The distance is the number of paths (edges) on the unique route between two locations.

## Official problem statement

A campus map modeled as a tree needs to answer shortest walking distances in edge counts.

Develop a Java program using tree distance queries and LCA to solve the modeled problem. Justify the choice of algorithm.

## Objectives

1. Accept an unweighted tree and endpoint queries.
2. Precompute parent and depth.
3. Find the lowest common ancestor.
4. Apply the depth-based distance formula.

The formula used by the program is:

```text
distance(u, v) = depth[u] + depth[v] - 2 * depth[LCA(u, v)]
```

Locations are numbered from **1 to N**. Location 1 is the root only for parent and depth. The walking distance does not depend on that choice.

## Features

- Welcome screen with the case study number, formula, and input instructions.
- Adjacency-list tree, iterative BFS, and binary lifting.
- Distance, LCA, and the substituted formula for every query.
- Validation for vertex count, exactly N − 1 edges, connectivity, cycles, self-loops, duplicate paths, bad endpoints, a single-location campus, a location queried with itself, ancestor-descendant pairs, and repeated queries.
- Malformed lines are rejected and the prompt is repeated. The program does not crash.
- A short complexity note is printed at the end of a successful run.
- No GUI, database, or external library. Only the Java standard library.

## Technologies

- Language: Java (source is compatible with Java 8 and newer)
- Verified compiler: OpenJDK 25.0.2 (`javac 25.0.2`)
- Application type: console

On this machine the macOS `/usr/bin/java` stub does not run Java. Homebrew OpenJDK is installed at the path used below. On a lab PC where `java` and `javac` already work, skip the `export` lines.

## Algorithm

The campus is a tree, so exactly one simple route joins any two locations. Breadth-first search from location 1 fills two arrays:

- `parent[v]` — the next location toward the root. `parent[1] = 1`.
- `depth[v]` — the number of edges from location 1 to `v`. `depth[1] = 0`.

Binary lifting then stores `up[v][k]`, the ancestor of `v` that is `2^k` edges closer to the root. Any distance up the tree is a sum of powers of two, so the lowest common ancestor is found with O(log N) jumps.

That preprocessing is worth doing because the tree stays fixed while many pairs are asked. Building the table is O(N log N). Each later query is O(log N). A fresh BFS for every query would be O(N) per query.

The search is an explicit queue, not recursion, so a long chain of locations cannot overflow the Java call stack.

Full explanation, pseudocode, a flowchart, a manual dry run, and the complexity comparison are in `documentation/`.

## Project structure

```text
CampusWalkingDistance/
├── src/
│   └── CampusWalkingDistance.java
├── documentation/
│   ├── Problem_Statement.md
│   ├── Algorithm_Design.md
│   ├── Pseudocode.md
│   ├── Flowchart.md
│   ├── Complexity_Analysis.md
│   ├── Manual_Dry_Run.md
│   ├── Evaluation_Rubric.md
│   └── Viva_Preparation.md
├── test-cases/
│   ├── test1_normal.txt
│   ├── test2_same_vertex.txt
│   ├── test3_ancestor_descendant.txt
│   └── further validation inputs
├── reports/
│   ├── Test_Report.md
│   └── outputs/                 captured stdout from the test run
├── compile.sh
├── run.sh
├── run_tests.sh
└── README.md
```

## Input format

```text
N
u1 v1
u2 v2
...
u(N-1) v(N-1)
Q
a1 b1
a2 b2
...
aQ bQ
```

- `N` is the number of locations, from 1 to 200000.
- The next `N - 1` lines are undirected paths. A single location has no path lines.
- `Q` is the number of queries, from 0 to 200000.
- Each query is two locations in the range 1 to N. The two ends may be equal.
- Type one value or one pair on its own line, after the prompt.

## Sample input

This is `test-cases/test1_normal.txt`. The tree is the one drawn in `documentation/Manual_Dry_Run.md`.

```text
7
1 2
1 3
2 4
2 5
3 6
5 7
5
4 6
4 7
6 7
1 7
4 6
```

## Sample output

The following lines are copied from the captured run of that input (`reports/outputs/test1_normal.out`). Prompts are printed by the program. The numbers above are what the user types on the following line.

Parent and depth computed by the program:

```text
  Location | Parent | Depth
  ---------+--------+------
         1 |      1 |     0
         2 |      1 |     1
         3 |      1 |     1
         4 |      2 |     2
         5 |      2 |     2
         6 |      3 |     2
         7 |      5 |     3
```

Distances printed by the program, copied from the Results section of that run:

```text
Query 1
  From location              : 4
  To location                : 6
  Lowest common ancestor     : 1
  depth[4] = 2, depth[6] = 2, depth[LCA] = 0
  distance(4, 6) = 2 + 2 - 2 * 0 = 4
  Shortest walking distance  : 4 paths

Query 2
  From location              : 4
  To location                : 7
  Lowest common ancestor     : 2
  depth[4] = 2, depth[7] = 3, depth[LCA] = 1
  distance(4, 7) = 2 + 3 - 2 * 1 = 3
  Shortest walking distance  : 3 paths

Query 3
  From location              : 6
  To location                : 7
  Lowest common ancestor     : 1
  depth[6] = 2, depth[7] = 3, depth[LCA] = 0
  distance(6, 7) = 2 + 3 - 2 * 0 = 5
  Shortest walking distance  : 5 paths

Query 4
  From location              : 1
  To location                : 7
  Lowest common ancestor     : 1
  depth[1] = 0, depth[7] = 3, depth[LCA] = 0
  distance(1, 7) = 0 + 3 - 2 * 0 = 3
  Shortest walking distance  : 3 paths

Query 5
  From location              : 4
  To location                : 6
  Lowest common ancestor     : 1
  depth[4] = 2, depth[6] = 2, depth[LCA] = 0
  distance(4, 6) = 2 + 2 - 2 * 0 = 4
  Shortest walking distance  : 4 paths

Distance summary
----------------
Pair (4, 6) -> 4
Pair (4, 7) -> 3
Pair (6, 7) -> 5
Pair (1, 7) -> 3
Pair (4, 6) -> 4
```

Query 4 is a root-to-leaf walk. Query 5 repeats query 1 and returns the same distance. The full screen, including the adjacency list and the binary-lifting table, is in the captured output file.

## Compilation

From the `CampusWalkingDistance` directory:

```bash
export JAVA_HOME="/opt/homebrew/opt/openjdk/libexec/openjdk.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"

javac -d out src/CampusWalkingDistance.java
```

If `javac -version` already prints a version, the two `export` lines are unnecessary. `compile.sh` sets Homebrew’s JDK only when that install is present.

## Execution

Keyboard input:

```bash
java -cp out CampusWalkingDistance
```

One prepared test file:

```bash
java -cp out CampusWalkingDistance < test-cases/test1_normal.txt
```

Every test file, with stdout saved under `reports/outputs/`:

```bash
./run_tests.sh
```

`./run.sh` compiles and then starts the program. `./run.sh test-cases/test1_normal.txt` feeds that file.

## Complexity analysis

Let N be the number of locations and Q the number of queries.

| Step | Time | Space |
| --- | --- | --- |
| Build the adjacency list | O(N) | O(N) |
| BFS for parent and depth | O(N) | O(N) |
| Binary lifting table | O(N log N) | O(N log N) |
| One LCA or one distance | O(log N) | O(1) extra |
| Whole run | O(N log N + Q log N) | O(N log N) |

A straightforward BFS or DFS for every query is O(N) time per query, so O(N · Q) for the batch. Preprocessing is beneficial once the same tree is queried many times: the expensive walk is done once, and each later answer is a few ancestor jumps. Details and a numeric comparison are in `documentation/Complexity_Analysis.md`.

## Testing summary

The program was compiled with `javac 25.0.2` and every file in `test-cases/` was executed. Expected distances were checked by hand and by a separate BFS that does not use this program’s LCA code. All 14 runs matched.

| Test | What it checks | Result |
| --- | --- | --- |
| test1_normal | Branches, root-to-leaf, repeated query | Pass. Distances 4, 3, 5, 3, 4 |
| test2_same_vertex | A location with itself | Pass. All distances 0 |
| test3_ancestor_descendant | Ancestor and descendant | Pass. Distances 3, 2, 1, 1 |
| test4_single_node | One location | Pass. Distance 0 |
| test5 to test13 | Invalid vertices, text, blank lines, self-loops, duplicate paths, bad queries, bad N | Pass. Bad line rejected, later valid input accepted |
| test6, test6b | Disconnected map and a cycle | Pass. Exit status 1, no distances |

The evidence, including actual stdout, is in `reports/Test_Report.md` and `reports/outputs/`.
