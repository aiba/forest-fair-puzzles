# Mile 6: A Forest Fair #1 — Solution Memo

*Puzzle by Daniel King. Solver in [`src/forest_fair/puzzle1.clj`](src/forest_fair/puzzle1.clj).*

## The puzzle

> Divide the forest into four equal regions. Each region must be contiguous and
> must contain the same set of four trees.

The board is a hexagonal grid of **16 cells**, with **four tree types**, each
appearing exactly four times.

| Code | Tree | Count |
|------|------|-------|
| `H`  | hatched rounded-square (maple) | 4 |
| `B`  | solid dark blob (bush) | 4 |
| `C`  | dotted circle (lollipop) | 4 |
| `P`  | white outlined pine | 4 |

The transcribed board — flat-top hexagons in a diamond of seven columns
(heights 1-2-3-4-3-2-1):

![board](assets/puzzle1/board.svg)

## Modeling the board

Each cell gets a **doubled hex coordinate** `[q k]` — `q` is the column (0–6) and
`k` steps down by 2 within a column. The six edge-neighbors of `[q k]` are
`[q k±2]` (up/down) and `[q±1 k±1]` (the four diagonals):

```
        [q, k-2]
  [q-1,k-1]   [q+1,k-1]
  [q-1,k+1]   [q+1,k+1]
        [q, k+2]
```

## Technique: exhaustive search over a tiny space

Because every region must contain **exactly one of each type**, a full partition
is completely determined by which `B`, which `C`, and which `P` joins each `H`.
That makes the entire candidate space just `4! × 4! × 4! = 13,824` matchings —
trivially small. The solver pins the four `H` cells to regions 0–3 (this factors
out the meaningless relabeling of regions, so each distinct partition is
generated once), permutes `B`/`C`/`P`, and keeps only assignments where all four
regions are contiguous.

```clojure
(for [bp (permutations (by-type :B))
      cp (permutations (by-type :C))
      pp (permutations (by-type :P))
      :let [regions (mapv (fn [r] [(nth hs r) (nth bp r) (nth cp r) (nth pp r)])
                          (range 4))]
      :when (every? connected? regions)]
  regions)
```

Visiting the whole space makes the result a **proof**, not a sample.

## Result: a unique solution

Exactly **one** partition survives. **Region colors:** 🟥 0 · 🟩 1 · 🟦 2 · 🟧 3.
Each hex is tagged with its region (`R0`–`R3`) and tree type.

![solution](assets/puzzle1/solution.svg)

| Region | Cells |
|--------|-------|
| 🟥 0 | `H[0 3]`  `B[1 4]`  `C[2 3]`  `P[2 5]` |
| 🟩 1 | `B[1 2]`  `H[2 1]`  `P[3 0]`  `C[4 1]` |
| 🟦 2 | `C[3 2]`  `H[3 4]`  `P[3 6]`  `B[4 5]` |
| 🟧 3 | `P[4 3]`  `C[5 2]`  `B[5 4]`  `H[6 3]` |

## Why it's unique (and how we know)

**Verified two ways.** The pinned search gives `13,824 candidates → 1
contiguous`. A second construction with no pin enumerates all *labeled* colorings
and finds **24** solutions that collapse to **1** distinct unlabeled partition
(24 = 4! relabelings of the same regions).

**Intuition.** The two corner maples carry the puzzle. `[0 3]` and `[6 3]` each
touch only two cells, so their regions are nearly forced — e.g. `[0 3]H` can only
reach a pine via `[2 5]`, which pulls in `[2 3]C`. Local forcing still leaves
branch points, so uniqueness is a *global* fact the rest of the tiling settles —
exactly what exhaustive search resolves cleanly. The layout is not left-right
symmetric, so the single answer is a genuine asymmetric property of the board.

Run `clojure -M -m forest-fair.puzzle1` to print the solution color-coded in the
terminal.

## Caveat

The search is airtight given the inputs. The one eyeball-based link is reading
the board (each cell's type and position) from the puzzle image. Everything
downstream of that transcription is exhaustive and machine-checked.
