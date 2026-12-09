# Test Report

**Case Study No. 119 — Campus Walking Distance**  
**Student:** Mohammed Saif Salmani  
**Subject:** Data Structures and Algorithms - III  
**Date of execution:** 9 December 2026

## 1. Environment

| Item | Value |
| --- | --- |
| Source | `src/CampusWalkingDistance.java` |
| Compiler | `javac 25.0.2` (OpenJDK 25.0.2, Homebrew) |
| Runner | `java -cp out CampusWalkingDistance` |
| Operating system | macOS |
| Input | Standard input, redirected from `test-cases/` |
| Saved output | `reports/outputs/<test-name>.out` |
| Saved exit status | `reports/outputs/<test-name>.exit` |

The macOS command `/usr/bin/java` is a stub and does not start a JVM. The tests were run with Homebrew OpenJDK:

```bash
export JAVA_HOME="/opt/homebrew/opt/openjdk/libexec/openjdk.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"
javac -d out src/CampusWalkingDistance.java
./run_tests.sh
```

`run_tests.sh` compiles the source and feeds every file in `test-cases/` to the program. A rejected tree is expected to exit with status 1. Every other test is expected to exit with status 0.

Captured stdout does not repeat the characters that were typed. The terminal shows those characters on the line after each prompt. The input blocks below are exactly the files that were redirected. The result lines below are copied from the captured stdout.

## 2. How the expected distances were checked

Two checks were used, and they agree.

1. **Hand calculation** for the three official cases, using the path in the tree and the formula `depth[u] + depth[v] - 2 * depth[LCA]`. The arithmetic is written under each of those tests. The same pair `(4, 7)` is expanded step by step in `documentation/Manual_Dry_Run.md`.
2. **An independent BFS**, written only as a checker and not part of the submitted program. For every accepted tree it computed the edge count from `u` to `v` by searching the adjacency list. It does not call the program’s LCA. Every `Pair (u, v) -> d` line printed by Java matched that BFS distance.

Rejected maps were checked differently: the process exit status is 1, the output contains `Not a tree`, it reports both the disconnection and the cycle, and it contains no `Pair` line.

## 3. Summary

| Test file | Case | Expected | Actual | Exit | Result |
| --- | --- | --- | --- | --- | --- |
| test1_normal.txt | Several branches, root to leaf, repeated pair | 4, 3, 5, 3, 4 | 4, 3, 5, 3, 4 | 0 | Pass |
| test2_same_vertex.txt | A location queried with itself | 0, 0, 0 | 0, 0, 0 | 0 | Pass |
| test3_ancestor_descendant.txt | Ancestor and descendant | 3, 2, 1, 1 | 3, 2, 1, 1 | 0 | Pass |
| test4_single_node.txt | One location | 0 | 0 | 0 | Pass |
| test5_invalid_vertex.txt | Vertex 5 in a 3-location map, then a legal edge | Distance 2 after the retry | `Pair (1, 3) -> 2` | 0 | Pass |
| test6_disconnected_cycle.txt | Triangle not touching location 1 | Reject, no distance | Disconnected and cycle | 1 | Pass |
| test6b_cycle_with_root.txt | Triangle on locations 1, 2, 3; location 4 isolated | Reject, no distance | Disconnected and cycle | 1 | Pass |
| test7_malformed_input.txt | The word `abc` before a legal tree | Distance 2 | `Pair (1, 3) -> 2` | 0 | Pass |
| test8_self_loop.txt | Edge `1 1`, then a legal tree | Distance 2 | `Pair (1, 3) -> 2` | 0 | Pass |
| test9_duplicate_edge.txt | `1 2` and then `2 1` | Distance 2 | `Pair (1, 3) -> 2` | 0 | Pass |
| test10_invalid_query.txt | Query `1 9`, then legal queries | 3 and 0 | 3 and 0 | 0 | Pass |
| test11_invalid_n.txt | N = −5 and N = 0, then a legal tree | Distance 1 | `Pair (1, 2) -> 1` | 0 | Pass |
| test12_malformed_query.txt | A query line with one integer | Distance 2 | `Pair (1, 3) -> 2` | 0 | Pass |
| test13_blank_line.txt | A blank line where an edge was expected | Distance 2 | `Pair (1, 3) -> 2` | 0 | Pass |

Fourteen tests were executed. Fourteen passed. No distance disagreed with the independent BFS, and no test crashed.

## 4. Test 1 — normal case

**File:** `test-cases/test1_normal.txt`  
**Purpose:** locations in different branches, a root-to-leaf walk, and the same pair asked twice.

```text
        1
       / \
      2   3
     / \   \
    4   5   6
       /
      7
```

**Input:**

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

**Expected, by hand:**

| Pair | Path | Edges | Formula |
| --- | --- | --- | --- |
| (4, 6) | 4—2—1—3—6 | 4 | 2 + 2 − 2 · 0 = 4 |
| (4, 7) | 4—2—5—7 | 3 | 2 + 3 − 2 · 1 = 3 |
| (6, 7) | 6—3—1—2—5—7 | 5 | 2 + 3 − 2 · 0 = 5 |
| (1, 7) | 1—2—5—7 | 3 | 0 + 3 − 2 · 0 = 3 |
| (4, 6) again | same path as the first query | 4 | 4 |

**Actual output** from `reports/outputs/test1_normal.out`:

```text
distance(4, 6) = 2 + 2 - 2 * 0 = 4
distance(4, 7) = 2 + 3 - 2 * 1 = 3
distance(6, 7) = 2 + 3 - 2 * 0 = 5
distance(1, 7) = 0 + 3 - 2 * 0 = 3
distance(4, 6) = 2 + 2 - 2 * 0 = 4

Pair (4, 6) -> 4
Pair (4, 7) -> 3
Pair (6, 7) -> 5
Pair (1, 7) -> 3
Pair (4, 6) -> 4
```

The program also printed LCA 1 for (4, 6), LCA 2 for (4, 7), LCA 1 for (6, 7), and LCA 1 for (1, 7). Those are the ancestors used in the formulas above. The parent, depth, and lifting tables in the same file match `documentation/Manual_Dry_Run.md`.

**Result:** Pass. Exit status 0.

## 5. Test 2 — same vertex (boundary)

**File:** `test-cases/test2_same_vertex.txt`  
**Purpose:** the distance from a location to itself is 0 at the root, at depth 1, and at depth 2. Edges are entered in reverse order (`2 1` rather than `1 2`) to show that paths are undirected.

**Input:**

```text
5
2 1
3 1
4 2
5 2
3
3 3
1 1
5 5
```

**Expected:** 0, 0, 0. For location 5, depth 2, the formula is `2 + 2 - 2 * 2 = 0`.

**Actual output:**

```text
distance(3, 3) = 1 + 1 - 2 * 1 = 0
distance(1, 1) = 0 + 0 - 2 * 0 = 0
distance(5, 5) = 2 + 2 - 2 * 2 = 0

Pair (3, 3) -> 0
Pair (1, 1) -> 0
Pair (5, 5) -> 0
```

**Result:** Pass. Exit status 0.

## 6. Test 3 — ancestor and descendant (boundary)

**File:** `test-cases/test3_ancestor_descendant.txt`  
**Purpose:** one endpoint is an ancestor of the other, including the root and a direct parent.

The tree is the same shape as test 1.

**Input:**

```text
7
1 2
1 3
2 4
2 5
3 6
5 7
4
1 7
2 7
2 4
5 7
```

**Expected:**

| Pair | Why | Formula | Distance |
| --- | --- | --- | --- |
| (1, 7) | Root is an ancestor of 7 | 0 + 3 − 2 · 0 | 3 |
| (2, 7) | 2 is an ancestor of 7 | 1 + 3 − 2 · 1 | 2 |
| (2, 4) | Direct parent | 1 + 2 − 2 · 1 | 1 |
| (5, 7) | Direct parent | 2 + 3 − 2 · 2 | 1 |

**Actual output:**

```text
distance(1, 7) = 0 + 3 - 2 * 0 = 3
distance(2, 7) = 1 + 3 - 2 * 1 = 2
distance(2, 4) = 1 + 2 - 2 * 1 = 1
distance(5, 7) = 2 + 3 - 2 * 2 = 1

Pair (1, 7) -> 3
Pair (2, 7) -> 2
Pair (2, 4) -> 1
Pair (5, 7) -> 1
```

The printed LCA values are 1, 2, 2, and 5. Each LCA is the ancestor endpoint, which is what the definition requires.

**Result:** Pass. Exit status 0.

## 7. Test 4 — single-node tree

**Input:**

```text
1
1
1 1
```

**Expected:** a tree with 0 edges, depth 0, distance 0.

**Actual output:**

```text
A single location needs no paths. This is a valid tree.
  Locations : 1
  Paths     : 0
  Check     : 0 edges, 1 component, no cycle.
Ancestor table columns         : 1  (jump of 2^0)
distance(1, 1) = 0 + 0 - 2 * 0 = 0
Pair (1, 1) -> 0
```

**Result:** Pass. Exit status 0.

## 8. Test 5 — invalid vertex, then recovery

**Input:**

```text
3
1 2
2 5
2 3
1
1 3
```

**Expected:** location 5 is rejected because N is 3. The next line, `2 3`, is accepted. The path 1—2—3 has length 2.

**Actual output:**

```text
Location 5 is outside 1 to 3. Enter this path again.
Pair (1, 3) -> 2
```

**Result:** Pass. Exit status 0.

## 9. Test 6 — disconnected graph and a cycle away from the root

**Input:**

```text
4
2 3
3 4
4 2
```

N = 4 requires 3 edges. Those edges form a triangle on {2, 3, 4}. Location 1 is isolated. This is the case that forces a second BFS: the search from location 1 sees no edge at all, so the cycle has to be found in the other component.

**Expected:** no distances. Report both the disconnection and the cycle. Exit status 1.

**Actual output:**

```text
Not a tree: distances were not calculated.
The map is disconnected. Location 1 cannot reach: 2, 3, 4.
Components found: 2.
A cycle was detected while searching the map.
```

There is no `Pair` line. **Result:** Pass. Exit status 1.

## 10. Test 6b — cycle in the root component

**Input:**

```text
4
1 2
2 3
1 3
```

Locations 1, 2, and 3 form a triangle. Location 4 is isolated.

**Actual output:**

```text
Not a tree: distances were not calculated.
The map is disconnected. Location 1 cannot reach: 4.
Components found: 2.
A cycle was detected while searching the map.
```

**Result:** Pass. Exit status 1. Together with test 6, both places a cycle can hide are covered.

## 11. Test 7 — malformed text

**Input:**

```text
abc
3
1 2
2 3
1
1 3
```

**Actual output:**

```text
"abc" is not an integer. Enter an integer for N.
Pair (1, 3) -> 2
```

The program asks for N again, then accepts the path of length 2. **Result:** Pass. Exit status 0.

## 12. Test 8 — self-loop

**Input:**

```text
3
1 1
1 2
2 3
1
1 3
```

**Actual output:**

```text
Location 1 cannot be connected to itself. A tree has no self-loop.
Pair (1, 3) -> 2
```

**Result:** Pass. Exit status 0.

## 13. Test 9 — duplicate undirected edge

**Input:**

```text
3
1 2
2 1
2 3
1
1 3
```

`2 1` is the same path as `1 2`.

**Actual output:**

```text
The path between 1 and 2 was entered more than once. A tree has no duplicate path.
Pair (1, 3) -> 2
```

**Result:** Pass. Exit status 0.

## 14. Test 10 — query endpoint out of range, root-to-leaf on a path

The tree is the path `1—2—3—4`.

**Input:**

```text
4
1 2
2 3
3 4
2
1 9
1 4
2 2
```

**Expected:** `1 9` is rejected and query 1 is read again as `1 4`. Distance from the root to the leaf is 3. Distance from 2 to 2 is 0.

**Actual output:**

```text
Both locations must be between 1 and 4.
This query was rejected. Enter it again.
distance(1, 4) = 0 + 3 - 2 * 0 = 3
distance(2, 2) = 1 + 1 - 2 * 1 = 0
Pair (1, 4) -> 3
Pair (2, 2) -> 0
```

**Result:** Pass. Exit status 0. This run also covers a root-to-leaf distance on a straight path and a same-vertex query after a rejected line.

## 15. Test 11 — invalid N

**Input:**

```text
-5
0
2
1 2
1
1 2
```

**Actual output:**

```text
N must be between 1 and 200000. You entered -5.
N must be between 1 and 200000. You entered 0.
Pair (1, 2) -> 1
```

**Result:** Pass. Exit status 0.

## 16. Test 12 — malformed query line

**Input:**

```text
3
1 2
2 3
1
1
1 3
```

The line `1` is not a pair.

**Actual output:**

```text
Enter exactly two integers, for example: 4 7
Pair (1, 3) -> 2
```

**Result:** Pass. Exit status 0.

## 17. Test 13 — blank line

**Input:** a blank line between N and the first edge.

```text
3

1 2
2 3
1
1 3
```

**Actual output:**

```text
Enter exactly two integers, for example: 1 2
Pair (1, 3) -> 2
```

**Result:** Pass. Exit status 0.

## 18. Cases required by the brief

| Required case | Test that executed it | Observed result |
| --- | --- | --- |
| Normal, different branches | Test 1, pairs (4, 6), (4, 7), (6, 7) | 4, 3, 5 |
| Same vertex | Test 2, and also test 10 pair (2, 2) | 0 |
| Ancestor and descendant | Test 3 | 3, 2, 1, 1 |
| Root to leaf | Test 1 pair (1, 7), and test 10 pair (1, 4) | 3 and 3 |
| Repeated query | Test 1, pair (4, 6) twice | 4 and 4 |
| Single-node tree | Test 4 | 0 |
| Invalid input | Tests 5, 7, 10, 11, 12, 13 | Rejected line, then a correct distance |
| Disconnected graph | Tests 6 and 6b | Exit 1, unreached locations printed |
| Cycle | Tests 6 and 6b | “A cycle was detected” |
| Manual dry run | `documentation/Manual_Dry_Run.md`, pair (4, 7) | Hand result 3, program result 3 |

## 19. Conclusion

The compiled program produced the expected distance for every accepted query, including the boundary queries, and it stopped cleanly on both maps that are not trees. The full unmodified console output of each run is stored in `reports/outputs/`.
