# Complexity Analysis

**Case Study No. 119 — Campus Walking Distance**  
**Student:** Mohammed Saif Salmani

N is the number of locations. Q is the number of queries. `log N` in the table widths means the base-2 logarithm: the program stores jumps of size 1, 2, 4, 8, and so on. In big-O notation the base of the logarithm does not change the class. The sample run with N = 7 prints 3 lifting columns. A campus of 100000 locations needs about 17 columns.

## 1. Binary lifting, as implemented

| Stage | What is done | Time | Extra space |
| --- | --- | --- | --- |
| Tree construction | Read N − 1 edges and append them to two neighbour lists | O(N) | O(N) |
| Duplicate check | One hash-set insertion per accepted edge | O(N) expected | O(N) |
| Parent and depth | Iterative BFS, each location once and each edge twice | O(N) | O(N) for the queue and the visited array |
| Binary lifting | Fill N rows and O(log N) columns | O(N log N) | O(N log N) |
| One LCA | At most two loops of O(log N) jumps | O(log N) | O(1) |
| One distance | One LCA plus a fixed arithmetic formula | O(log N) | O(1) |
| Q distances | Q independent queries after one preprocessing pass | O(Q log N) | O(Q) if the answers are stored for the summary |
| Complete run | Preprocessing plus queries | O(N log N + Q log N) | O(N log N) |

The adjacency list stores `2(N − 1)` integers. Parent and depth store N integers each. Those terms are absorbed by the ancestor table, which has N · O(log N) integers. **Space is O(N log N).**

Construction of the edge list really is linear: each of the N − 1 edges is inserted a constant number of times. The O(N log N) term comes only from filling the ancestor table, not from reading the tree.

## 2. Straightforward traversal

For one query `(u, v)`, start BFS at `u` and stop when `v` is dequeued. On a tree the distance found is the same number the LCA formula returns.

| Stage | Time | Space |
| --- | --- | --- |
| Build the adjacency list once | O(N) | O(N) |
| One query | O(N) in the worst case, because the walk may cross the whole tree | O(N) for the visited array, reused for the next query |
| Q queries | O(N · Q) | O(N) |

DFS from `u` until `v` has the same worst-case bound. Climbing parent pointers one edge at a time, after a single O(N) preprocessing pass, is also O(N) per query on a long path:

```text
while depth[u] > depth[v]: u ← parent[u]
while depth[v] > depth[u]: v ← parent[v]
while u ≠ v: u ← parent[u]; v ← parent[v]
```

Binary lifting replaces each of those one-step loops with a binary expansion of the same climb.

## 3. Why preprocessing helps when there are many queries

The tree never changes between queries. Parent, depth, and the ancestor jumps stay valid for the whole batch. The program pays O(N log N) once. After that, query 1 and query 100000 cost the same, O(log N), including a repeated pair and a same-vertex pair.

Without the table, every query may walk O(N) edges. The costs cross as soon as Q is larger than about log N, and they diverge sharply when both N and Q are large.

Concrete sizes, counted as ancestor jumps or edge inspections, using `log2(100000) ≈ 17`:

| N | Q | Binary lifting, about | Fresh BFS per query, about |
| --- | --- | --- | --- |
| 7 | 5 | 7 · 3 + 5 · 3 ≈ 40 jumps | at most 7 · 5 = 35 inspections |
| 1 | 1 | a handful of operations | a handful of operations |
| 100000 | 1 | about 100000 · 17 jumps of preprocessing for one answer | about 100000 inspections |
| 100000 | 100000 | about 100000 · 17 preprocessing plus 100000 · 17 query jumps, near 3 · 10^6 | up to 100000 · 100000 = 10^10 inspections |

On the tiny sample, both methods are instant, and the fresh BFS can even do less work. The case study still asks for a method that stays correct when many pairs are submitted. Binary lifting is chosen for that batch, not because a 7-location demo is too slow for BFS.

The memory trade is real. The straightforward search stores O(N). Binary lifting stores O(N log N). For N = 100000 and 17 columns of 4-byte integers, the ancestor table is about 7 megabytes. That is the cost of making every later query logarithmic.

## 4. Where the bounds come from

**BFS is O(N).** A tree has N locations and N − 1 edges. Each location is enqueued once. Each neighbour entry is scanned once. There are `2(N − 1)` neighbour entries.

**The table is O(N log N).** The inner statement `up[v][k] = up[up[v][k - 1]][k - 1]` is O(1). It runs once per location per column, and the column count is Θ(log N) because the largest jump must be able to cover a depth of up to N − 1.

**One query is O(log N).** The depth gap is at most N − 1 and has O(log N) bits. The second loop also runs once per column. The formula `depth[u] + depth[v] - 2 * depth[LCA]` does not grow with N.

**Input validation does not change the class.** Rejected lines are not part of N or Q. Each accepted edge is hashed once. Each accepted query calls the LCA once.

## 5. What is not claimed

- The program is not O(1) per query. Binary lifting is O(log N). An Euler-tour method can be built to answer LCA in O(1) after similar preprocessing, at the cost of a harder implementation. That method is not required here.
- The bounds assume a static tree. An edge insertion would require the table to be rebuilt, or a different dynamic-tree structure.
- The bounds assume unit edge weights. Weighted paths need a different distance, and the plain depth formula does not apply.
- Hash-set operations are expected O(1), which is the standard model for this validation step. The distance algorithm itself does not depend on hashing.

## 6. Choice, in one paragraph

Preprocessing is beneficial exactly when the map is fixed and more than a few distances are required. The implementation spends O(N log N) time and space so that every endpoint pair, including repeated pairs and boundary pairs, is then answered in O(log N). The straightforward BFS answers the same mathematical question in O(N) per pair and O(N · Q) for the batch, with less memory. For this case study the faster queries are the better fit, and the parent array required by the objectives is the first column of the lifting table.
