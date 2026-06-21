# Mile 19: A Forest Fair #2 — Solution Memo

*Puzzle by Daniel King. Solver in [`src/forest_fair/puzzle2.clj`](src/forest_fair/puzzle2.clj).*

## The puzzle

> Divide the forest into five equal regions. Each region must be contiguous and
> must contain the same set of five trees. Pay attention — some trees may share a
> shape but have a different leaf texture.

The board is a hexagonal grid of **25 cells**, with **five tree types**, each
appearing exactly five times. The texture hint matters: circles come in two
textures, which are *different* trees.

| Code | Tree | Count |
|------|------|-------|
| `B`  | solid dark blob (bush) | 5 |
| `P`  | white outlined pine | 5 |
| `CH` | hatched circle | 5 |
| `CD` | dotted circle | 5 |
| `SH` | hatched square | 5 |

The transcribed board — flat-top hexagons in a diamond of nine columns
(heights 1-2-3-4-5-4-3-2-1):

![board](assets/puzzle2/board.svg)

## Modeling the board

Each cell gets a **doubled hex coordinate** `[q k]` — `q` is the column (0–8) and
`k` steps down by 2 within a column. The six edge-neighbors of `[q k]` are
`[q k±2]` (up/down) and `[q±1 k±1]` (the four diagonals):

```
        [q, k-2]
  [q-1,k-1]   [q+1,k-1]
  [q-1,k+1]   [q+1,k+1]
        [q, k+2]
```

Two cells are adjacent iff one is in this neighbor set of the other and both
exist on the board.

## Technique: exact cover

Brute force is hopeless — pinning one type and permuting the other four is
`(5!)⁴ ≈ 2×10⁸` assignments. Instead the solver uses **exact cover**:

1. **Enumerate candidate regions.** Generate every connected 5-cell subset
   (grown level by level with de-duplication — there are **1,284**), then keep
   only those containing one of each of the five types (**121** survive).
2. **Tile the board.** Find every way to choose five of those 121 regions that
   exactly partition all 25 cells. The search always branches on the lowest
   uncovered cell, so each distinct partition is produced once.

```clojure
;; candidate regions: connected, one of each type
(def valid-regions
  (filterv #(= 5 (count (set (map types %))))
           (connected-regions 5)))

;; exact cover: branch on the lowest uncovered cell
(for [ri (by-cell c) :let [r (regions ri)]
      :when (empty? (clojure.set/intersection r covered))
      sol (go (clojure.set/union covered r) (conj chosen r))]
  sol)
```

## Key result: this puzzle is **not** uniquely solvable

The exact cover finds **7 distinct valid partitions**. Only 5 of the 25 cells
land in the same region across all 7 — the board is genuinely loose. (Puzzle 1,
on a smaller 16-cell board, had exactly one solution.)

**Region colors:** 🟥 0 · 🟩 1 · 🟦 2 · 🟧 3 · 🟪 4. Each hex is tagged with its
region (`R0`–`R4`) and tree type, so every region visibly holds one of each type.
Region numbers/colors are internal labels and are **not** comparable across
solutions (region 0 is always anchored at the far-left blob).

## All seven solutions

<table>
<tr>
<td align="center"><b>Solution 1</b><br><img src="assets/puzzle2/solution-1.svg" width="330" alt="solution 1"></td>
<td align="center"><b>Solution 2</b><br><img src="assets/puzzle2/solution-2.svg" width="330" alt="solution 2"></td>
</tr>
<tr>
<td align="center"><b>Solution 3</b> (matches the colored overlay)<br><img src="assets/puzzle2/solution-3.svg" width="330" alt="solution 3"></td>
<td align="center"><b>Solution 4</b><br><img src="assets/puzzle2/solution-4.svg" width="330" alt="solution 4"></td>
</tr>
<tr>
<td align="center"><b>Solution 5</b><br><img src="assets/puzzle2/solution-5.svg" width="330" alt="solution 5"></td>
<td align="center"><b>Solution 6</b><br><img src="assets/puzzle2/solution-6.svg" width="330" alt="solution 6"></td>
</tr>
<tr>
<td align="center"><b>Solution 7</b><br><img src="assets/puzzle2/solution-7.svg" width="330" alt="solution 7"></td>
<td></td>
</tr>
</table>

Run `clojure -M -m forest-fair.puzzle2` to print all seven solutions
color-coded in the terminal.

## Why it really is multi-solution (not a misread)

The whole puzzle hinges on reading texture correctly, so the board was verified
several independent ways before trusting the count:

- **Cell by cell.** Every cell was cropped and identified at high zoom.
  Dots-vs-hatching is unambiguous; all five blobs and all five pines are uniform
  (no hidden texture variants); the only genuinely hard call is hatched *circle*
  vs hatched *square*.
- **Geometry, independently.** The actual tree centroids were detected from the
  image — they confirm nine columns (1-2-3-4-5-4-3-2-1 = 25) with the correct
  half-step offsets, and the Y-connectors sit at all six vertices of each cell,
  confirming full six-neighbor hex adjacency.
- **The clincher.** Holding the certain classes fixed (blob, pine, dotted) and
  trying *every* possible hatched circle/square split, the minimum number of
  solutions is **2** — never 1. So no reading consistent with the legible cells
  makes the puzzle unique. The multiplicity is a property of the board, not an
  error in transcription.

Interestingly, the entire freedom routes through a single edge: if the
`[2 4]`–`[3 5]` border is treated as a region boundary, the seven solutions
collapse to one (Solution 3 above).

## Caveat

The exact cover is airtight given the inputs. The one eyeball-based link is
reading the board from a 592-px image. The reading was checked exhaustively, but
if the published puzzle was intended to be unique, the discrepancy would live in
a circle/square call too fine to resolve at that resolution — and even then, no
such call yields a unique solution. The honest conclusion is that this board
admits multiple valid divisions.
