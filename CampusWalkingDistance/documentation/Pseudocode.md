# Pseudocode

**Case Study No. 119 — Campus Walking Distance**  
**Student:** Mohammed Saif Salmani

The pseudocode matches `src/CampusWalkingDistance.java`. Locations are numbered from 1 to N. Index 0 is unused.

## 1. Main program

```text
program CampusWalkingDistance
    print welcome, case study number, and the distance formula

    if not readAndValidateTree() then
        print the reason and stop
    end if

    buildBinaryLifting()
    print adjacency list, parent, depth, and the ancestor table
    answer every query
    print the complexity note
    print the closing message
end program
```

## 2. Read and validate the tree

```text
function readAndValidateTree() → true or false
    N ← read one integer in the range 1 to 200000
        (ask again on blank, non-integer, or out-of-range input)

    create an empty neighbour list for each location 1 to N

    if N > 1 then
        repeat exactly N - 1 times
            read a line
            if the line is not exactly two integers then
                explain the error and read this path again
            else if either endpoint is outside 1 to N then
                explain the error and read this path again
            else if the two endpoints are equal then
                reject the self-loop and read this path again
            else if this undirected pair was already stored then
                reject the duplicate and read this path again
            else
                append v to the neighbour list of u
                append u to the neighbour list of v
            end if
        end repeat
    end if

    return breadthFirstValidation()
end function
```

## 3. Iterative BFS: parent, depth, connectivity, cycles

```text
function breadthFirstValidation() → true or false
    create visited[1..N], all false
    cycle ← false

    BFS starting at 1, recording parent and depth
    unreached ← every location from 2 to N that is still unvisited

    for each unvisited start in unreached do
        BFS starting at that location, without recording depth
    end for

    if unreached is not empty or cycle is true then
        print "Not a tree"
        print the unreached locations when there are any
        print that a cycle was found when cycle is true
        return false
    end if
    return true
end function

procedure BFS(start, recordDepth)
    queue ← empty queue
    mark start visited
    searchParent[start] ← start
    if recordDepth then
        parent[start] ← start
        depth[start] ← 0
    end if
    enqueue start

    while queue is not empty do
        current ← dequeue
        for each neighbour next of current do
            if next = current then
                cycle ← true
            else if next is not visited then
                mark next visited
                searchParent[next] ← current
                if recordDepth then
                    parent[next] ← current
                    depth[next] ← depth[current] + 1
                end if
                enqueue next
            else if next ≠ searchParent[current] then
                cycle ← true          // back edge, not the parent link
            end if
        end for
    end while
end procedure
```

The parent link is not a cycle. Each undirected edge sits in two neighbour lists, so the search always sees the parent a second time.

## 4. Binary lifting table

```text
procedure buildBinaryLifting()
    maxLog ← 1
    while maxLog < 30 and 2^maxLog ≤ N do
        maxLog ← maxLog + 1
    end while

    for location ← 1 to N do
        up[location][0] ← parent[location]
    end for

    for level ← 1 to maxLog - 1 do
        for location ← 1 to N do
            mid ← up[location][level - 1]
            up[location][level] ← up[mid][level - 1]
        end for
    end for
end procedure
```

`up[v][k]` is the ancestor of `v` that is `2^k` edges closer to the root.

## 5. Lowest common ancestor

```text
function lowestCommonAncestor(u, v) → location
    if depth[u] < depth[v] then
        swap u and v
    end if

    gap ← depth[u] - depth[v]
    for level ← 0 to maxLog - 1 do
        if bit level of gap is 1 then
            u ← up[u][level]
        end if
    end for

    if u = v then
        return u                     // same location, or ancestor of the other
    end if

    for level ← maxLog - 1 down to 0 do
        if up[u][level] ≠ up[v][level] then
            u ← up[u][level]
            v ← up[v][level]
        end if
    end for

    return up[u][0]                  // parent of u, which is the LCA
end function
```

## 6. Distance query

```text
function walkingDistance(u, v) → integer
    ancestor ← lowestCommonAncestor(u, v)
    distance ← depth[u] + depth[v] - 2 * depth[ancestor]
    return distance
end function

procedure answerQueries()
    Q ← read one integer in the range 0 to 200000
    repeat Q times
        read a pair u, v
        if the line is malformed, or u or v is outside 1 to N then
            explain the error and read this query again
        else
            ancestor ← lowestCommonAncestor(u, v)
            distance ← depth[u] + depth[v] - 2 * depth[ancestor]
            print ancestor, the three depths, the substituted formula, and distance
        end if
    end repeat
    print one summary line for each pair
end procedure
```

## 7. Straightforward method, for comparison

```text
function naiveDistance(u, v) → integer
    run BFS starting at u
    return the number of edges BFS needed to reach v
end function
```

On a tree this answer equals `walkingDistance(u, v)`. One call can inspect O(N) locations. Q calls can take O(N · Q). The implemented program pays O(N log N) once and then O(log N) per query.
