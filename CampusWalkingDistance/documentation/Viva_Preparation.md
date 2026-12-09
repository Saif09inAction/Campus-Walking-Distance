# Viva Preparation

**Case Study No. 119 — Campus Walking Distance**  
**Student:** Mohammed Saif Salmani

Short answers for the oral exam. Each answer matches the program in `src/CampusWalkingDistance.java`.

A two-sentence opening: “The campus is an unweighted tree. I root it at location 1 with breadth-first search, build a binary-lifting ancestor table, and answer each walk with `depth[u] + depth[v] - 2 * depth[LCA(u, v)]`. Preprocessing is O(N log N) and every query is O(log N).”

## 1. What is a tree?

A tree is an undirected graph that is connected and has no cycle. For N vertices it has exactly N − 1 edges, and there is exactly one simple path between any pair. The program refuses the input unless those properties hold.

## 2. Why is the campus modeled as a tree?

The case study defines the map that way so that the walking distance is the number of edges on the single route between two locations. If two routes existed, the LCA formula would describe one of them, not automatically the shortest. A cyclic campus would need BFS on a general graph, or Dijkstra if the paths had lengths.

## 3. How many edges does a tree with N vertices have?

Exactly N − 1. The program reads that many paths and no more. One location is a tree with zero paths.

## 4. What would go wrong if the campus had a cycle?

There would be two ways around the cycle, so “the” path would no longer be unique. With exactly N − 1 edges, a cycle also leaves some other location disconnected. The program detects both and prints no distances.

## 5. What is an adjacency list?

It is an array of lists. Index `v` holds the locations that share an edge with `v`. The sample location 2 is stored as `2 → 1, 4, 5`. Only real paths occupy memory, so the list is O(N) for a tree.

## 6. Why not an adjacency matrix?

A matrix is N by N. At the program’s limit of 200000 locations that is tens of billions of cells, almost all empty, because a tree has only N − 1 edges. The list stores each edge twice and nothing else. BFS only needs the neighbours of the current location, which the list gives directly.

## 7. Why is each edge stored twice?

The paths are undirected. From 1 you must be able to step to 2, and from 2 you must be able to step back to 1. The edge is therefore appended to both neighbour lists. During BFS the copy that points at the parent is ignored; it is not a cycle.

## 8. Are locations numbered from 0 or from 1?

From 1 to N, for easier input. Index 0 of every array is unused so that location 5 lives at index 5. A typed location outside 1..N is rejected.

## 9. What does the parent array store? What is the parent of the root?

`parent[v]` is the next location from `v` toward location 1. In the sample, `parent[7] = 5` and `parent[5] = 2`. The root’s parent is the root itself: `parent[1] = 1`. That sentinel keeps binary-lifting jumps inside the tree. There is no null parent.

## 10. What does depth mean?

`depth[v]` is the number of edges from the root (location 1) to `v`. The root has depth 0. Depth is not yet the distance between two arbitrary buildings. It becomes that distance only inside the LCA formula. In the sample, location 7 has depth 3, and the walk from the gate to location 7 is exactly those 3 edges.

## 11. Why does the distance not depend on the root?

Any location could be the root. Parent and depth would change, and so would the LCA, but the unique path between `u` and `v` would be the same set of edges. The formula always counts that set. Location 1 is only a convenient fixed root.

## 12. Why BFS, and why is it iterative?

BFS from the root discovers locations in order of increasing depth, so parent and depth are filled in one pass. The queue is an `ArrayDeque` on the heap. A recursive search on a single path of 200000 locations would nest 200000 calls and could overflow the Java stack. The loop cannot do that.

## 13. What is the difference between BFS and DFS for this preprocessing?

On a tree, both can assign a correct parent and a correct depth. BFS uses a queue and finishes one layer before the next. DFS uses a stack, or recursion, and walks down a branch first. The distances later do not care which one was used, provided depth really is the edge count from the same root. This program uses BFS because the layer order is easy to defend and the code stays iterative.

## 14. What is the lowest common ancestor?

`LCA(u, v)` is the deepest location that is an ancestor of both `u` and `v`, including a location being an ancestor of itself. In the sample, `LCA(4, 7) = 2`. The ancestors of 4 are 4, 2, 1. The ancestors of 7 are 7, 5, 2, 1. The deepest shared one is 2.

## 15. State the distance formula and name each term.

```text
distance(u, v) = depth[u] + depth[v] - 2 * depth[LCA(u, v)]
```

`depth[u] - depth[LCA]` is the climb from `u` up to the LCA. `depth[v] - depth[LCA]` is the climb from `v` up to the LCA. Adding them counts every edge on the unique path. The program prints this with the numbers filled in, for example `2 + 3 - 2 * 1 = 3`.

## 16. Why is the formula correct?

The path from `u` to `v` goes up to the LCA and then down to `v`. Those two pieces meet only at the LCA, so no edge is counted twice. A tree has no second simple path, so this count is the shortest walk. The dry run checks it: `4 — 2 — 5 — 7` has 3 edges, and the formula also gives 3.

## 17. What is the distance when u = v?

Zero. The LCA is that same location, so the formula is `depth + depth - 2 * depth = 0`. The program does not special-case it. Test 2 prints `1 + 1 - 2 * 1 = 0` for location 3, and the same 0 for the root and for a deeper location.

## 18. What is the distance when u is an ancestor of v?

The LCA is `u`, and the formula simplifies to `depth[v] - depth[u]`. The walk only goes downward. In test 3, location 2 is an ancestor of location 7: depths 1 and 3, LCA 2, distance `1 + 3 - 2 * 1 = 2`. The path is `2 — 5 — 7`.

## 19. What is binary lifting?

It is a table `up[v][k]` meaning “the ancestor of `v` that is `2^k` edges higher.” Column 0 is the parent. Each later column jumps twice as far as the previous one, because the `2^(k-1)`-th ancestor of the `2^(k-1)`-th ancestor is the `2^k`-th ancestor. Any climb of length `g` uses the binary digits of `g`, so it takes O(log N) jumps instead of `g` single steps.

## 20. Why is binary lifting suitable for many queries?

The campus does not change between questions. The table is built once in O(N log N). Every later pair, including a repeated pair, costs O(log N). One-step parent climbing and a fresh BFS are both O(N) per query. For one query on a tiny tree those are fine. For a large batch they repeat the same walk. Lifting does the walk once, in summarized form, and then reuses it.

## 21. What are the time and space complexities?

- Build the adjacency list: O(N) time, O(N) space.
- BFS for parent and depth: O(N) time, O(N) space.
- Binary lifting: O(N log N) time and O(N log N) space.
- One LCA and one distance: O(log N) time.
- Q queries: O(N log N + Q log N) time and O(N log N) space.

The ancestor table is the largest object. For the sample, N = 7 and the program uses 3 columns.

## 22. Compare this with BFS on every query.

A fresh BFS from `u` until `v` returns the same distance and needs no lifting table. One query is O(N). Q queries are O(N · Q). Space stays O(N). Binary lifting uses more memory, O(N log N), and answers each query in O(log N). At N = Q = 100000 the fresh search can perform about 10^10 inspections, while lifting performs a few million jumps.

## 23. When would the straightforward BFS be reasonable?

When Q is 1, or N is tiny, or the map is not a tree. BFS on a general unweighted graph is the correct shortest-path algorithm once cycles are allowed. It is also easier to implement. It is a weak choice for a large fixed tree with many pairs, which is the problem this case study sets.

## 24. How does the program detect a disconnected map and a cycle?

BFS from location 1 marks everything it can reach. Any unmarked location is disconnected; the program prints those location numbers. A cycle is a neighbour that is already marked and is not the parent of the current location. Components that location 1 never entered are searched too, otherwise a triangle away from the root would be missed. Test 6 is that case: edges `2—3`, `3—4`, `4—2`. The program reports that location 1 cannot reach 2, 3, and 4, and that a cycle was detected. Exit status is 1.

## 25. How are a self-loop, a duplicate edge, and an invalid vertex handled?

They are rejected while the edge is being read, and the same path number is requested again.

- A vertex outside 1..N produces “Location 5 is outside 1 to 3.”
- A self-loop produces “Location 1 cannot be connected to itself.”
- `1 2` followed by `2 1` produces “The path between 1 and 2 was entered more than once.” The pair is stored as an undirected key, so the order does not matter.

Duplicates and self-loops are caught before BFS on purpose. A second edge to the parent, or a self-loop at the root, would look like the ordinary parent link during the search.

## 26. What happens for a single-location campus?

N = 1 needs no edges. BFS sets `parent[1] = 1` and `depth[1] = 0`. The lifting table has one column, `up[1][0] = 1`. The query `1 1` prints `0 + 0 - 2 * 0 = 0`. Test 4 is this run.

## 27. What are the assumptions and the limits of the solution?

The distance is an edge count, not metres. Paths are bidirectional. The tree is static; a new path means running the program again. N and Q are capped at 200000. The root is fixed as location 1 only for the arrays. The method does not apply to a map with cycles or to edges of different lengths. Those are the limits I would state if asked what the program cannot do.
