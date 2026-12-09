# Problem Statement and Understanding

**Case Study No. 119 — Campus Walking Distance**  
**Student:** Mohammed Saif Salmani  
**Subject:** Data Structures and Algorithms - III  
**Course outcome:** CO5 — Tree distance queries and LCA

## 1. Official statement

A campus map modeled as a tree needs to answer shortest walking distances in edge counts.

Develop a Java program using tree distance queries and LCA to solve the modeled problem. Justify the choice of algorithm.

### Objectives

1. Input: accept an unweighted tree and endpoint queries.
2. Precompute parent and depth.
3. Find the lowest common ancestor.
4. Apply the depth-based distance formula.

### Outcomes

1. Generate the distance for each endpoint pair.
2. Demonstrate correct results for normal and boundary cases.
3. Explain the time and space complexity and compare the method with a straightforward traversal.

## 2. Real-world reading of the problem

Locations on the campus — the main gate, the library, hostels, laboratories, canteens — are vertices. A walking path that joins two locations directly, without passing another listed location, is an edge. The question a student asks is: “If I start at location `u` and walk to location `v`, how many of these paths do I use?”

The college models that map as a **tree**. In a tree there is exactly one simple route between any pair, so “the walking distance” is unambiguous: it is the number of edges on that unique route. The paths are unweighted. One edge counts as one, whether the real path is a short corridor or a longer footpath. The program therefore reports an edge count, not metres or minutes.

Example. Location 4 is a classroom and location 7 is a hostel. In the sample campus the unique walk is classroom → block → junction → hostel, three paths. The program prints 3.

## 3. Why a tree is the right model for this case study

Four properties make the LCA formula valid:

1. The map is **connected**. Every location can be reached from every other location.
2. There are exactly **N − 1** paths for N locations.
3. There is **no cycle**. Adding any extra path would create a second route.
4. The unique simple path is therefore the shortest walk, because there is no other simple walk to compare it with.

Parent and depth are well defined once any location is chosen as the root. If `w` is the lowest common ancestor of `u` and `v`, the route from `u` to `v` goes up from `u` to `w` and then down from `w` to `v`. Those two pieces share only `w`, so:

```text
distance(u, v) = (depth[u] - depth[w]) + (depth[v] - depth[w])
               = depth[u] + depth[v] - 2 * depth[w]
```

A campus with two different routes between the same buildings is not a tree. The formula would describe one route, not necessarily the shortest. That map would need breadth-first search on a general unweighted graph, or Dijkstra’s algorithm if paths had different lengths. The problem statement removes that case by requiring a tree. The program checks the requirement and refuses to answer when the input has a cycle or a disconnected location.

## 4. Input

| Item | Meaning | Constraints |
| --- | --- | --- |
| N | Number of locations | Integer, 1 ≤ N ≤ 200000 |
| N − 1 edges | Undirected walking paths | Endpoints in 1..N, no self-loop, no duplicate |
| Q | Number of queries | Integer, 0 ≤ Q ≤ 200000 |
| Q pairs | Endpoints of the walks | Each endpoint in 1..N; the two ends may be equal |

Numbering is **1-based**. Location 1 is the first location, not location 0. Array index 0 is left unused so that a location number and its array index are the same. This is easier to check during a demonstration.

Edges are undirected. Entering `1 2` is the same path as entering `2 1`.

## 5. Output

For a valid tree the program prints:

- the adjacency list
- the parent and depth of every location (for trees of at most 20 locations)
- the binary-lifting ancestor table
- for each query: the LCA, the three depths, the formula with numbers substituted, and the distance
- a one-line summary, `Pair (u, v) -> distance`
- the time and space complexity of the method used

For an input that is not a tree it prints why (disconnected locations and/or a cycle) and stops before any distance is reported. Exit status is 0 after a successful answer and 1 when the map is rejected or the input ends early.

## 6. Assumptions

- The distance required by the case study is an **edge count**.
- Every path can be walked in either direction.
- The tree does not change while the queries are answered. If a path were added or removed, the program would be run again.
- Location 1 is used as the root when parent and depth are computed. Another root would change those two arrays and would not change any distance.
- N and Q are capped at 200000 so the ancestor table stays within ordinary memory.
- The user, or a redirected file, supplies the whole input. There is no file format inside the algorithm itself; the console reads lines.

## 7. What “tree distance query” means here

A tree distance query is a pair `(u, v)` together with the request for the number of edges on the unique `u`–`v` path. The program does not search that path from scratch each time. It precomputes enough information (depth, and enough ancestors to find the LCA) to evaluate the formula above.

Boundary queries are ordinary cases of the same formula, not special code:

- `u = v`: the LCA is `u`, and the formula returns 0.
- `u` is an ancestor of `v`: the LCA is `u`, and the distance is `depth[v] - depth[u]`.
- `u` and `v` are in different branches: the LCA is a location strictly above both, and both climbs are counted.
- The same pair asked twice returns the same number. Nothing is stored per query that would change the second answer.

## 8. Worked picture

```text
            1  Main gate          depth 0
           / \
          2   3                   depth 1
         / \   \
        4   5   6                 depth 2
           /
          7                       depth 3
```

The walk from 4 to 7 is `4 — 2 — 5 — 7`. The LCA is 2.  
`distance(4, 7) = 2 + 3 - 2 * 1 = 3`.

That substitution is repeated, with the program’s own numbers, in `Manual_Dry_Run.md` and in the captured output of `test1_normal.txt`.
