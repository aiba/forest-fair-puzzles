(ns forest-fair.puzzle2
  "Mile 19: A Forest Fair #2 (puzzle by Daniel King).

  Divide the forest into five equal regions. Each region must be contiguous
  and must contain the same set of five trees. Some trees share a shape but
  have a different leaf texture, so texture matters.

  The forest is a flat-top hexagonal grid of 25 cells laid out as a diamond
  of nine columns (heights 1-2-3-4-5-4-3-2-1). Five tree types each appear
  exactly five times:

    :B   solid dark blob (bush)
    :P   white outlined pine
    :CH  hatched circle      \\
    :CD  dotted circle        > same shape, different texture
    :SH  hatched square

  Cells use doubled hex coordinates [col k]: stepping down within a column is
  k+2, and the six edge-neighbors of [q k] are [q k+-2] and [q+-1 k+-1].

  NOTE ON UNIQUENESS: unlike puzzle 1, this board is NOT uniquely solvable -
  it admits 7 distinct valid partitions. The reading was verified cell by
  cell (texture included) and the geometry by detecting the actual tree
  centroids; the multiplicity is a real property of the board. See `solve`
  and the puzzle2.html writeup."
  (:require [clojure.set]))

;; --- The forest -------------------------------------------------------------
;; Each cell is [col k type], read (and texture-checked) off the puzzle image.
(def cells
  [[0 4 :B]
   [1 3 :CH] [1 5 :CD]
   [2 2 :SH] [2 4 :B] [2 6 :P]
   [3 1 :CD] [3 3 :SH] [3 5 :CD] [3 7 :SH]
   [4 0 :CH] [4 2 :SH] [4 4 :CH] [4 6 :P] [4 8 :CH]
   [5 1 :CD] [5 3 :P] [5 5 :B] [5 7 :CD]
   [6 2 :B] [6 4 :P] [6 6 :SH]
   [7 3 :B] [7 5 :CH]
   [8 4 :P]])

(def coords (mapv (fn [[q k _]] [q k]) cells))
(def types  (mapv (fn [[_ _ t]] t) cells))
(def N (count cells))

;; --- Hex adjacency (by cell index) ------------------------------------------
(def hex-dirs [[0 2] [0 -2] [1 1] [1 -1] [-1 1] [-1 -1]])

(def adj
  "Vector: cell index -> set of neighbouring cell indices."
  (let [idx (into {} (map-indexed (fn [i c] [c i]) coords))]
    (mapv (fn [[q k]]
            (set (for [[dq dk] hex-dirs
                       :let [j (idx [(+ q dq) (+ k dk)])]
                       :when j] j)))
          coords)))

;; --- Candidate regions ------------------------------------------------------
(defn connected-regions
  "All connected subsets of exactly `size` cells, grown level by level with
  de-duplication at each size."
  [size]
  (loop [n 1, subs (set (map hash-set (range N)))]
    (if (= n size)
      subs
      (recur (inc n)
             (set (for [s subs, c s, nb (adj c) :when (not (s nb))]
                    (conj s nb)))))))

(def valid-regions
  "Connected 5-cell regions that contain one of each of the five tree types."
  (filterv (fn [s] (= 5 (count (set (map types s)))))
           (connected-regions 5)))

;; --- Exact cover ------------------------------------------------------------
(defn solve
  "Every partition of the 25 cells into five contiguous regions, each holding
  one of each tree type. Always branches on the lowest uncovered cell, so each
  distinct partition is produced exactly once. Returns a seq of partitions
  (each a vector of five regions; a region is a set of cell indices)."
  []
  (let [regions (vec valid-regions)
        by-cell (reduce (fn [m i]
                          (reduce (fn [m c] (update m c (fnil conj []) i))
                                  m (regions i)))
                        {} (range (count regions)))
        all (set (range N))]
    (letfn [(go [covered chosen]
              (if (= covered all)
                [chosen]
                (let [c (first (remove covered (range N)))]
                  (for [ri (by-cell c)
                        :let [r (regions ri)]
                        :when (empty? (clojure.set/intersection r covered))
                        sol (go (clojure.set/union covered r) (conj chosen r))]
                    sol))))]
      (go #{} []))))

;; --- Rendering --------------------------------------------------------------
(def ^:private esc (str (char 27)))
(def region-ansi
  "ANSI SGR prefixes, one per region: black text on a distinct bright bg."
  (mapv #(str esc "[" % "m") ["30;101" "30;102" "30;104" "30;103" "30;105"]))
(def ansi-reset (str esc "[0m"))

(defn render
  "ASCII map of a partition: rows k = 0..8, columns q = 0..8. Each cell shows
  its region number and tree type, positioned by [col k]. With color? true,
  each region is drawn in its own background color."
  ([partition] (render partition false))
  ([partition color?]
   (let [cell->region (into {} (for [r (range (count partition)), i (nth partition r)] [i r]))
         idx-at (into {} (map-indexed (fn [i c] [c i]) coords))
         kmax (reduce max (map second coords))
         qmax (reduce max (map first coords))]
     (clojure.string/join "\n"
       (for [k (range (inc kmax))]
         (clojure.string/join
           (for [q (range (inc qmax))]
             (if-let [i (idx-at [q k])]
               (let [r (cell->region i)
                     label (format "%d%-3s" r (name (types i)))]
                 (if color? (str (region-ansi r) label ansi-reset) label))
               "    "))))))))

(defn -main
  "Solve the puzzle and print every solution with an ASCII map."
  [& _args]
  (let [sols (solve)]
    (printf "Found %d solution(s).%n" (count sols))
    (println "(This puzzle is NOT uniquely solvable; all listed partitions are valid.)")
    (doseq [[n partition] (map-indexed vector sols)]
      (printf "%n===== Solution %d =====%n" (inc n))
      (doseq [r (range (count partition))]
        (printf "%s Region %d %s: %s%n"
                (region-ansi r) r ansi-reset
                (clojure.string/join "  "
                  (for [i (sort (nth partition r))]
                    (format "%s%s" (name (types i)) (coords i))))))
      (println)
      (println (render partition true)))))
