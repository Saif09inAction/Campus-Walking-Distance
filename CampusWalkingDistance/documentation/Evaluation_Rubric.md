# Evaluation Rubric Checklist

**Case Study No. 119 — Campus Walking Distance**  
**Student:** Mohammed Saif Salmani  
**Subject:** Data Structures and Algorithms - III  
**Total:** 20 marks

Each official criterion is listed with the file or program section that satisfies it. “Satisfied” means the item is present in the project and was checked against an actual run where the item is executable.

## A. Problem definition and understanding — 5 marks

| Criterion | Where it is satisfied | Status |
| --- | --- | --- |
| Real-world problem: campus walks measured in paths | `documentation/Problem_Statement.md`, sections 2 and 3. Also the welcome text in `src/CampusWalkingDistance.java` | Satisfied |
| Inputs and outputs defined | `Problem_Statement.md`, sections 4 and 5. `README.md`, Input format and Sample output | Satisfied |
| Assumptions and constraints | `Problem_Statement.md`, section 6. Closing “Algorithm note” printed by the program | Satisfied |
| Understanding of tree distance queries | `Problem_Statement.md`, section 7. Formula derived from the unique path through the LCA | Satisfied |

## B. Implementation of the algorithm — 5 marks

| Criterion | Where it is satisfied | Status |
| --- | --- | --- |
| Adjacency-list construction | `CampusWalkingDistance.java`, `tryAddEdge` and `allocateGraph`. Printed under “Adjacency list” for small trees | Satisfied |
| Parent and depth preprocessing | `computeParentAndDepthByBfs` and `bfsComponent`. Printed under “Parent and depth” | Satisfied |
| LCA implementation | `lowestCommonAncestor`, binary lifting. Table printed under “Binary lifting table” | Satisfied |
| Distance formula | `ancestorAndDistance`: `depth[u] + depth[v] - 2 * depth[ancestor]`. Every result line substitutes the numbers | Satisfied |
| Clean, commented Java | `src/CampusWalkingDistance.java`. Header states the formula, the root, and why BFS is iterative. Methods match the four objectives | Satisfied |

The program is console-only. It uses no external library.

## C. Data structure and complexity analysis — 5 marks

| Criterion | Where it is satisfied | Status |
| --- | --- | --- |
| Selected data structures explained | `documentation/Algorithm_Design.md`, section 2: adjacency list, parent, depth, lifting table, and the validation set | Satisfied |
| Algorithm selection explained | `Algorithm_Design.md`, section 1. Compared with per-query BFS, one-step parent climbing, and Euler-tour LCA | Satisfied |
| Time complexity | `documentation/Complexity_Analysis.md`, section 1. Also printed at the end of every successful run | Satisfied |
| Space complexity | `Complexity_Analysis.md`, section 1. Dominant term O(N log N) from the ancestor table | Satisfied |
| Comparison with straightforward traversal | `Complexity_Analysis.md`, sections 2 and 3, including the N = Q = 100000 comparison. Pseudocode of the naive BFS is in `Pseudocode.md`, section 7 | Satisfied |

## D. Implementation, testing, and validation — 5 marks

| Criterion | Where it is satisfied | Status |
| --- | --- | --- |
| Runnable Java application | Compiled with `javac 25.0.2`. Run with `java -cp out CampusWalkingDistance` | Satisfied |
| Three or more input/output examples | `test-cases/test1_normal.txt`, `test2_same_vertex.txt`, `test3_ancestor_descendant.txt`. Actual stdout in `reports/outputs/` | Satisfied |
| Boundary-case validation | Same vertex (test 2), ancestor-descendant (test 3), single node (test 4), root-to-leaf and repeated query (test 1), invalid input, disconnection, and cycles (tests 5–13, 6, 6b) | Satisfied |
| Manual dry run | `documentation/Manual_Dry_Run.md`. Pair `(4, 7)` gives LCA 2 and distance 3, matching the program | Satisfied |
| Actual execution and results | `reports/Test_Report.md`. All 14 tests were executed. Distances were checked against an independent BFS | Satisfied |

## File map

| Deliverable asked for by the case study | File |
| --- | --- |
| Java source, runnable, commented | `src/CampusWalkingDistance.java` |
| Pseudocode | `documentation/Pseudocode.md` |
| Diagram | `documentation/Flowchart.md` |
| At least three input/output examples, one boundary, one dry run | `reports/Test_Report.md`, `documentation/Manual_Dry_Run.md`, `test-cases/` |
| Justification, complexity, assumptions, and the distances | `documentation/Complexity_Analysis.md`, `documentation/Algorithm_Design.md`, and the “Results” plus “Algorithm note” sections of the program output |

## Marks covered

| Part | Marks | Coverage |
| --- | --- | --- |
| A. Problem definition and understanding | 5 | Problem statement, campus scenario, input, output, assumptions, formula |
| B. Implementation of the algorithm | 5 | Adjacency list, BFS parent and depth, binary-lifting LCA, formula, comments |
| C. Data structure and complexity analysis | 5 | Structures, justification, time, space, comparison with BFS per query |
| D. Implementation, testing, and validation | 5 | Compiled and executed program, three main tests, boundaries, dry run, saved output |
| **Total** | **20** |  |
