# CS448 Spring 2026 — Project 3: Relational Operators & Query Execution

A mini relational query engine built on top of the Minibase storage layer. We implemented a pipeline of relational operators that can be composed together to evaluate SQL-style queries.

---

## Overview

The project is split into four main parts:

1. **Scan Operators** — reading tuples from heap files and indexes
2. **Primitive Operators** — selection, projection, and nested loop join
3. **Sort-Merge Join** — a more efficient join using sorting
4. **Query Execution Plans (QEP)** — composing operators to answer real queries

All operators extend a common `Iterator` base class, so they're fully composable — you can pipe the output of one directly into the next.

---

## Part 1 & 2 — Scan Ops + Primitive Ops


- **FileScan** — sequential scan over a heap file
- **IndexScan / KeyScan** — index-based access using a hash index
- **Selection** — filters tuples by a predicate (supports column-to-constant and column-to-column comparisons)
- **Projection** — picks specific columns and builds a new schema
- **SimpleJoin** — basic nested loop join, just a cartesian product with a predicate filter


---

## Part 3 — Sort-Merge Join

`SortMergeJoin.java`

instead of doing a nested loop (O(n²)), we sort both inputs on the join key first, then do a linear merge pass. Much better for larger datasets.

**How it works:**

1. **Materialize** — drain both input iterators into in-memory lists
2. **Sort** — sort each list by the join column using a comparator (we normalize integers and floats to `float` so numeric comparisons work cleanly across types)
3. **Merge** — standard two-pointer merge with a `mark` pointer on the right side to handle duplicate keys

We also use the same prefetch/cache pattern as the other operators — `findNext()` computes the next valid joined tuple and stores it, so `getNext()` is just a hand-off.

---

## Parts 4–8 — Query Execution Plans (QEPTest)

`QEPTest.java` has 8 queries (q1–q8 + a sort-merge variant of q5) run over an Employee/Department dataset. This is where everything gets wired together.

The queries go roughly from simple to complex:

| Query | What it does |
|-------|-------------|
| `q5` | Join Employee and Department using SimpleJoin, then project |
| `q6` | Single-table filter — essentially a repeat of q2/q3 style |
| `q7` | Filter one table first, then join — better than joining everything then filtering |
| `q8` | Join first, then apply a filter on the joined result |
| `q5_join` | Same as q5 but using **SortMergeJoin** instead of SimpleJoin |

The plan for each query is just manually constructed by nesting operator constructors — no query optimizer. `q7` vs `q8` is a nice illustration of why predicate pushdown matters: `q7` filters before joining (cheaper), while `q8` joins first then filters (more work).

---

## Building & Running

```bash
cd cs448p3-SKELETON
mvn test
```
---

## Dependencies

The storage layer (heap files, buffer manager, disk manager, hash indexes) comes pre-compiled as JARs in `lib/`. We just built the operator layer on top.
