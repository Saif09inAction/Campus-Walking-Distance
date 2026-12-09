# Algorithm Design

**Case Study No. 119 — Campus Walking Distance**  
**Student:** Mohammed Saif Salmani

This document explains the data structures, why binary lifting was chosen, and how each stage of the program works. Formal pseudocode is in `Pseudocode.md`. The execution diagram is in `Flowchart.md`.

## 1. Why this algorithm

The objectives ask for four things: build the tree, precompute parent and depth, find the LCA, and apply

```text
distance(u, v) = depth[u] + depth[v] - 2 * depth[LCA(u, v)]
```

Binary lifting is a direct way to do the third step from the parent array produced by the second step.

It is the suitable choice when **the tree is static and the number of queries may be large**.

- One breadth-first search learns parent and depth for every location in O(N).
- One extra table learns long ancestor jumps in O(N log N).
- Each query then costs O(log N), no matter how deep the campus is.

The straightforward alternative is a new BFS (or DFS) from `u` for every query, stopping at `v`. That needs no ancestor table and is easy to explain, but it can look at every location on every query. For N = Q = 100000 that is on the order of 10^10 steps. Binary lifting on the same input is on the order of a few million jumps. The case study asks for multiple endpoint pairs, so the preprocessing is the part that makes the batch practical.

Two other LCA methods were not used. Climbing parent pointers one step at a time is correct but O(N) on a long path, which removes the benefit of preprocessing. An Euler tour plus a range-minimum query also answers LCA quickly, but it hides the parent and depth relationship the objectives ask the program to show. Binary lifting keeps that relationship visible: column 0 of the table **is** the parent array.

The search that fills parent and depth is **iterative BFS**. A recursive DFS would also be O(N), but a campus that is a single path of length 200000 would nest 200000 calls. Java’s call stack is not sized for that. An `ArrayDeque` on the heap grows with the tree instead.

BFS and DFS compute the same parent and depth on a tree. BFS is used because the queue makes “the next location is one edge further from the root” obvious, and because the implementation stays iterative.

## 2. Data structures

All location arrays are size `N + 1`. Index 0 is unused. Location numbers and indexes therefore match.

### Adjacency list

```text
ArrayList<Integer>[] adjacency
```

`adjacency[v]` is the list of locations joined to `v` by one path. The tree is undirected, so the edge `{u, v}` is stored in both lists. A tree then occupies `2(N − 1)` neighbour entries, which is O(N).

An adjacency matrix would be N by N. At N = 200000 that is impossible, and almost every entry would be false because a tree has only N − 1 edges. The list stores only the edges that exist. Looking up the neighbours of one location, which is all BFS needs, is proportional to the degree of that location.

### Parent array

```text
int[] parent
```

`parent[v]` is the next location on the way from `v` to the root. The root is location 1, and `parent[1] = 1`. Pointing the root at itself means a binary-lifting jump never falls off the top of the tree and never needs a separate “no parent” value.

### Depth array

```text
int[] depth
```

`depth[v]` is the number of edges on the path from location 1 to `v`. `depth[1] = 0`. Depth is not the walking distance between two arbitrary locations. It becomes that distance only after the LCA formula is applied.

### Binary lifting table

```text
int[][] up     // up[v][k] = ancestor of v, 2^k edges above v
```

Column 0 is copied from `parent`. Column `k` is filled from column `k - 1`:

```text
up[v][k] = up[ up[v][k - 1] ][k - 1]
```

The number of columns is the smallest `maxLog` such that the jumps `2^0, 2^1, ..., 2^(maxLog-1)` can add up to any depth in the tree. Depth is at most `N - 1`, so `maxLog` is O(log N). For the 7-location sample the program prints 3 columns: jumps of 1, 2, and 4.

Space for this table is O(N log N). It dominates the memory of the program. Parent, depth, the adjacency list, and the BFS queue are all O(N).

### Structures used only to validate the input

- A `HashSet` of packed undirected keys rejects a repeated path in expected O(1) time. The key of `{u, v}` is `min(u, v) * (N + 1) + max(u, v)`, so `1 2` and `2 1` are the same path.
- The BFS queue (`ArrayDeque`) and a `visited` array explore the map.

These are not used when a distance is calculated. A duplicate must be rejected before BFS: a second copy of the edge back to the parent looks, during the search, exactly like the normal parent link. A self-loop at the root has the same problem, so self-loops are rejected while the edge is read.

## 3. Tree construction

1. Read N. Reject values outside 1..200000, blank lines, and non-integers, and ask again.
2. Create N empty neighbour lists.
3. If N is 1, there are no edges. This is a valid tree.
4. Otherwise read exactly N − 1 edges.
   - The line must contain exactly two integers.
   - Both integers must lie in 1..N.
   - The two ends must differ.
   - The undirected pair must not already be stored.
   - A rejected line does not count. The same path number is asked again.
5. Store each accepted edge at both ends of the adjacency list.

## 4. BFS preprocessing

Start at location 1.

- Mark 1 visited, set `parent[1] = 1` and `depth[1] = 0`, and place 1 in the queue.
- While the queue is not empty, take the front location `current`.
- For each neighbour `next`:
  - If `next` is `current`, the edge is a self-loop and the map has a cycle.
  - If `next` has not been visited, set its parent to `current`, set its depth to `depth[current] + 1`, mark it, and enqueue it.
  - If `next` has been visited and is not the parent of `current`, this edge closes a cycle.

Then scan locations 2..N. Any location still unvisited is in another component. Those components are searched with the same loop so a cycle that does **not** touch location 1 is still found. Test `test6_disconnected_cycle` is the triangle 2–3–4 with location 1 left alone. The first search sees no cycle. The second search finds the triangle.

The graph is accepted only when every location was reached from 1 and no cycle was found. With exactly N − 1 edges and no duplicate, a disconnected undirected graph and a cycle occur together. The program still reports both facts from the search, rather than inferring one from the other.

On a valid tree this BFS visits each location once and each edge twice (once from each end), so it is O(N).

## 5. Binary lifting preprocessing

```text
up[v][0] = parent[v]                         for every v
up[v][k] = up[ up[v][k - 1] ][k - 1]         for k = 1, 2, ..., maxLog - 1
```

Each cell is O(1) work. There are N rows and O(log N) columns, so this stage is O(N log N) time and O(N log N) space.

Because `parent[1] = 1`, every jump from the root stays at the root. No cell contains 0, and no jump needs a bounds check beyond the column loop.

## 6. LCA query

To find `LCA(u, v)`:

1. Swap the names so that `u` is at least as deep as `v`.
2. Let `gap = depth[u] - depth[v]`. Raise `u` by `gap` edges. If bit `j` of `gap` is 1, replace `u` with `up[u][j]`. After this loop, `u` and `v` are at the same depth.
3. If `u` and `v` are now the same location, that location is the LCA. This is the same-vertex case and the ancestor-descendant case.
4. Otherwise raise both locations together. From the largest jump down to a jump of 1, if `up[u][k]` and `up[v][k]` differ, both locations take that jump. The loop stops with `u` and `v` sitting on two different children of the LCA.
5. Return `up[u][0]`, which is the parent of `u` and is the LCA.

Each loop runs at most `maxLog` times, so one LCA is O(log N).

## 7. Distance

```text
ancestor = LCA(u, v)
distance = depth[u] + depth[v] - 2 * depth[ancestor]
```

The arithmetic is O(1). The query as a whole is O(log N) because of the LCA.

There is no separate branch for `u = v` or for an ancestor. Both fall out of step 3 above, and the same formula is printed. A negative result would mean the ancestor was wrong; the program treats that as an internal error. None of the executed tests produced one.

### Why the formula counts the path exactly once

Let `w = LCA(u, v)`.

- The rising part `u → w` has `depth[u] - depth[w]` edges.
- The falling part `w → v` has `depth[v] - depth[w]` edges.
- Those parts share only `w`, so no edge is added twice.
- A tree has no second simple path, so this total is the shortest walk.

If `w = u`, the rising part is empty and the distance simplifies to `depth[v] - depth[u]`.

## 8. What the user sees

After preprocessing, trees with at most 20 locations print the accepted edges, the adjacency list, the parent/depth table, and the lifting table. Larger trees print only the maximum depth, so a 200000-location map cannot flood the screen. Every query then prints the substituted formula. A closing note repeats the complexity for the N and Q of that run.

## 9. Justification summary

| Need | Choice |
| --- | --- |
| Represent a sparse tree | Adjacency list |
| Parent and depth without a deep call stack | Iterative BFS from location 1 |
| LCA for many queries on a fixed tree | Binary lifting, O(log N) per query |
| Shortest walk in edge counts | Depth formula above |
| Reject a map that is not a tree | Edge checks, then BFS for components and back edges |

The algorithm matches the four official objectives and stays fast for a large batch of queries. Its cost is the O(N log N) table. That trade, memory for faster queries, is the reason to preprocess.
