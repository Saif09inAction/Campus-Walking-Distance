# Manual Dry Run

**Case Study No. 119 — Campus Walking Distance**  
**Student:** Mohammed Saif Salmani

This dry run uses the tree in `test-cases/test1_normal.txt`. The parent, depth, and ancestor tables below are the ones the program prints for that file. The query worked by hand is the pair `(4, 7)`. The captured run prints the same distance, 3.

## 1. Tree

Locations are buildings. Edges are walking paths of length 1. Location 1 is the root used to define parent and depth.

```text
            1
           / \
          2   3
         / \   \
        4   5   6
           /
          7
```

Edges, in the order entered:

```text
1 — 2
1 — 3
2 — 4
2 — 5
3 — 6
5 — 7
```

N = 7, so a tree must have 6 edges. It does. Every location is reachable from 1, and there is no cycle.

## 2. Adjacency list

Each undirected edge is stored at both ends. This is the list the program prints.

```text
1 → 2, 3
2 → 1, 4, 5
3 → 1, 6
4 → 2
5 → 2, 7
6 → 3
7 → 5
```

## 3. BFS from location 1

The queue starts as `[1]`. `parent[1] = 1`, `depth[1] = 0`.

| Dequeued | New locations discovered | Parent | Depth |
| --- | --- | --- | --- |
| 1 | 2, then 3 | parent[2] = 1, parent[3] = 1 | 1, 1 |
| 2 | 4, then 5. The neighbour 1 is the parent, so it is ignored | parent[4] = 2, parent[5] = 2 | 2, 2 |
| 3 | 6. The neighbour 1 is the parent | parent[6] = 3 | 2 |
| 4 | none. The only neighbour is the parent |  |  |
| 5 | 7. The neighbour 2 is the parent | parent[7] = 5 | 3 |
| 6 | none |  |  |
| 7 | none |  |  |

All 7 locations are visited. No neighbour of a dequeued location was already visited except its parent, so there is no cycle.

Final parent and depth, identical to the program output:

| Location | Parent | Depth |
| --- | --- | --- |
| 1 | 1 | 0 |
| 2 | 1 | 1 |
| 3 | 1 | 1 |
| 4 | 2 | 2 |
| 5 | 2 | 2 |
| 6 | 3 | 2 |
| 7 | 5 | 3 |

## 4. Binary lifting table

`maxLog = 3` because `2^1 = 2 ≤ 7`, `2^2 = 4 ≤ 7`, and `2^3 = 8 > 7`. The columns are jumps of 1, 2, and 4 edges.

Column `2^0` is the parent array.

Column `2^1` is the parent of the parent:

```text
up[v][1] = parent[parent[v]]
```

| v | parent[parent[v]] |
| --- | --- |
| 1 | parent[1] = 1 |
| 2 | parent[1] = 1 |
| 3 | parent[1] = 1 |
| 4 | parent[2] = 1 |
| 5 | parent[2] = 1 |
| 6 | parent[3] = 1 |
| 7 | parent[5] = 2 |

Column `2^2` applies a 2-edge jump to the result of the previous column:

```text
up[v][2] = up[ up[v][1] ][1]
```

For every location except 7, `up[v][1]` is already 1, and `up[1][1] = 1`. For location 7, `up[2][1] = 1`. So the whole column is 1.

The table the program prints:

```text
Location | 2^0 | 2^1 | 2^2
       1 |   1 |   1 |   1
       2 |   1 |   1 |   1
       3 |   1 |   1 |   1
       4 |   2 |   1 |   1
       5 |   2 |   1 |   1
       6 |   3 |   1 |   1
       7 |   5 |   2 |   1
```

## 5. Selected query: locations 4 and 7

**Selected vertices:** `u = 4`, `v = 7`.

**Depths:** `depth[4] = 2`, `depth[7] = 3`.

**Step A — put the deeper location in `u`.**  
Location 7 is deeper, so the working pair is `u = 7`, `v = 4`.

**Step B — climb the depth gap.**  
`gap = 3 - 2 = 1`. In binary, 1 has only bit 0 set.

```text
u = up[7][0] = 5
```

Now `u = 5` and `v = 4`. Both have depth 2. They are not the same location.

**Step C — climb both while the jumps stay below the LCA.**

| Jump | up[5][k] | up[4][k] | Action |
| --- | --- | --- | --- |
| 2^2 | 1 | 1 | equal, do not jump |
| 2^1 | 1 | 1 | equal, do not jump |
| 2^0 | 2 | 2 | equal, do not jump |

**Step D — the LCA is the parent of the first location.**

```text
LCA(4, 7) = up[5][0] = 2
```

Location 2 is the first shared location on the walks from 4 and from 7 back to the gate. Location 4’s ancestors are 4, 2, 1. Location 7’s ancestors are 7, 5, 2, 1. The deepest shared ancestor is 2.

**Step E — substitute the formula.**

```text
distance(4, 7) = depth[4] + depth[7] - 2 * depth[LCA]
               = 2 + 3 - 2 * depth[2]
               = 2 + 3 - 2 * 1
               = 3
```

**Step F — check the path by hand.**

```text
4 — 2 — 5 — 7
```

That route has 3 edges. There is no other simple route. The distance is 3.

## 6. What the program printed for this pair

From `reports/outputs/test1_normal.out`, query 2 of the same input:

```text
Query 2
  From location              : 4
  To location                : 7
  Lowest common ancestor     : 2
  depth[4] = 2, depth[7] = 3, depth[LCA] = 1
  distance(4, 7) = 2 + 3 - 2 * 1 = 3
  Shortest walking distance  : 3 paths
```

The hand calculation and the program agree.

## 7. Two more pairs from the same run

**Different branches, locations 4 and 6.**

Ancestors of 4: 4, 2, 1. Ancestors of 6: 6, 3, 1. LCA = 1, depth 0.

```text
distance(4, 6) = 2 + 2 - 2 * 0 = 4
```

Path: `4 — 2 — 1 — 3 — 6`, four edges. The program prints 4. The same pair is asked again as query 5, and the program prints 4 again.

**Ancestor and descendant, locations 1 and 7.**

Location 1 is the root, so it is an ancestor of 7. LCA = 1.

```text
distance(1, 7) = 0 + 3 - 2 * 0 = 3
```

Path: `1 — 2 — 5 — 7`, three edges. This is the root-to-leaf case. The program prints 3.

**Same location, for the boundary formula.**  
On this tree, `distance(4, 4)` would be `2 + 2 - 2 * 2 = 0`. Test 2 executes that boundary on a real run and the program prints 0. The arithmetic is the same formula; there is no separate “if u equals v” shortcut.
