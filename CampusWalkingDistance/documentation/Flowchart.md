# Flowchart

**Case Study No. 119 — Campus Walking Distance**  
**Student:** Mohammed Saif Salmani

The diagram is the complete run, from the welcome screen to the printed distances. A rejected line returns to the same prompt. A map that is not a tree stops before any query is read.

```mermaid
flowchart TD
    A[Start] --> B[Show title, instructions, and distance formula]
    B --> C[Read N]
    C --> D{N is an integer from 1 to 200000?}
    D -->|No| C
    D -->|Yes| E[Create an adjacency list for locations 1 to N]
    E --> F{N equals 1?}
    F -->|Yes| H[Iterative BFS from location 1]
    F -->|No| G[Read the next path]
    G --> I{Two endpoints in range, no self-loop, no duplicate?}
    I -->|No, ask again| G
    I -->|Yes| J[Store the undirected edge in both neighbour lists]
    J --> K{Exactly N minus 1 paths stored?}
    K -->|No| G
    K -->|Yes| H
    H --> L{Every location was reached and no cycle exists?}
    L -->|No| M[Print the disconnection and cycle details]
    M --> Z[Stop without distances]
    L -->|Yes| N[Parent and depth are complete]
    N --> O[Build the binary lifting table]
    O --> P[Print the lists and the ancestor table]
    P --> Q[Read Q]
    Q --> R{Q is an integer from 0 to 200000?}
    R -->|No| Q
    R -->|Yes| S{Queries remaining?}
    S -->|No| W[Print the complexity note]
    W --> Y[Print the closing message and finish]
    S -->|Yes| T[Read locations u and v]
    T --> U{Both endpoints are between 1 and N?}
    U -->|No, ask again| T
    U -->|Yes| V[Find LCA by binary lifting]
    V --> X["distance = depth u + depth v - 2 times depth of LCA"]
    X --> AA[Print the LCA, the formula, and the distance]
    AA --> S
```

## The same flow in numbered steps

1. Print the case study title and the distance formula.
2. Read N. Repeat the prompt until N is a legal location count.
3. Allocate the adjacency list. Index 0 stays empty.
4. Read N − 1 paths, or none when N is 1. Repeat a path prompt when the line is illegal.
5. Run iterative BFS from location 1. Fill parent and depth. Record any back edge.
6. Search any component that location 1 did not reach, so a cycle away from the root is still found.
7. If the map is disconnected or has a cycle, print the reason and stop.
8. Fill `up[v][k]` from the parent array.
9. Print the structure for a small tree.
10. Read Q, then read each pair. Repeat a query prompt when the pair is illegal.
11. For each pair, compute the LCA, substitute the formula, and print the distance.
12. Print the complexity note and the closing line.

## Where a boundary case leaves the diagram

| Case | Path through the diagram |
| --- | --- |
| Single location | Step 4 adds no edges. BFS visits location 1 only. The tree is accepted. |
| Query with `u = v` | The LCA step finds that the two ends are already the same location. The formula prints 0. |
| Ancestor and descendant | After the deeper location is lifted, the two ends match. The LCA is the ancestor. |
| Same pair asked twice | Each query is independent. Both pass through the LCA step and print the same distance. |
| Self-loop, duplicate, or bad vertex | The path prompt repeats. Nothing is stored for that line. |
| Text such as `abc`, or a blank line | The same prompt repeats. |
| Triangle plus an isolated location | BFS reports a cycle and at least one unreached location. The run stops at step 7. |
