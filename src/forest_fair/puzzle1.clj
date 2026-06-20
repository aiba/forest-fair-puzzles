(ns forest-fair.puzzle1
  "Mile 6: A Forest Fair #1 (puzzle by Daniel King).

  Divide the forest into four equal regions. Each region must be
  contiguous and must contain the same set of four trees.

  The forest is a flat-top hexagonal grid of 16 cells laid out in seven
  vertical columns (heights 1-2-3-4-3-2-1). Four tree types each appear
  exactly four times:

    :H  hatched rounded-square (maple)
    :B  solid dark blob (bush)
    :C  dotted circle (lollipop)
    :P  white outlined pine

  Cells are addressed with doubled hex coordinates [col k]: stepping down
  within a column is k+2, and the six edge-neighbors of [q k] are
  [q k+-2] and [q+-1 k+-1].")

;; --- The forest -------------------------------------------------------------
;; Each cell is [col k type], read directly off the puzzle image.
(def cells
  [[0 3 :H]
   [1 2 :B] [1 4 :B]
   [2 1 :H] [2 3 :C] [2 5 :P]
   [3 0 :P] [3 2 :C] [3 4 :H] [3 6 :P]
   [4 1 :C] [4 3 :P] [4 5 :B]
   [5 2 :C] [5 4 :B]
   [6 3 :H]])

(def coords (mapv (fn [[q k _]] [q k]) cells))
(def types  (mapv (fn [[_ _ t]] t) cells))

;; --- Hex adjacency ----------------------------------------------------------
(def hex-dirs [[0 2] [0 -2] [1 1] [1 -1] [-1 1] [-1 -1]])

(def adj
  "Map from cell coord to the set of its existing edge-neighbors."
  (let [present (set coords)]
    (into {} (for [c coords]
               [c (set (for [[dq dk] hex-dirs
                             :let [n [(+ (first c) dq) (+ (second c) dk)]]
                             :when (present n)]
                         n))]))))

(defn connected?
  "True if the cell indices in idx-coll form one connected region."
  [idx-coll]
  (let [cs (set (map coords idx-coll))]
    (if (empty? cs)
      true
      (loop [seen #{(first cs)} stack [(first cs)]]
        (if-let [c (peek stack)]
          (let [nbrs (filter #(and (cs %) (not (seen %))) (adj c))]
            (recur (into seen nbrs) (into (pop stack) nbrs)))
          (= seen cs))))))

;; --- Solver -----------------------------------------------------------------
(defn permutations [coll]
  (if (<= (count coll) 1)
    (list coll)
    (mapcat (fn [x] (map #(cons x %) (permutations (remove #{x} coll))))
            coll)))

(def by-type
  "Tree type -> vector of cell indices of that type."
  (reduce (fn [m i] (update m (types i) (fnil conj []) i))
          {} (range (count cells))))

(defn solve
  "Return every partition into four contiguous regions, each containing one
  of each tree type. The four :H cells are pinned to regions 0..3 to factor
  out region relabeling, so each distinct solution appears once."
  []
  (let [hs (by-type :H)]
    (for [bp (permutations (by-type :B))
          cp (permutations (by-type :C))
          pp (permutations (by-type :P))
          :let [regions (mapv (fn [r] [(nth hs r) (nth bp r) (nth cp r) (nth pp r)])
                              (range 4))]
          :when (every? connected? regions)]
      regions)))

;; --- Rendering --------------------------------------------------------------
(def region-ansi
  "ANSI SGR prefixes, one per region: black text on a distinct bright bg."
  ["[30;101m"    ; region 0 - red
   "[30;102m"    ; region 1 - green
   "[30;104m"    ; region 2 - blue
   "[30;103m"])  ; region 3 - yellow

(def ansi-reset "[0m")

(defn render
  "ASCII map of a solution: each cell shows its tree type and region number,
  positioned by [col k] (column across, k down). With color? true, each
  region is drawn in its own background color (region number kept as a
  fallback for terminals without color)."
  ([regions] (render regions false))
  ([regions color?]
   (let [cell->region (into {} (for [r (range (count regions)), i (nth regions r)] [i r]))
         kmax (reduce max (map second coords))
         qmax (reduce max (map first coords))
         rows (for [k (range (inc kmax))]
                (apply str
                  (for [q (range (inc qmax))
                        :let [i (first (for [j (range (count cells))
                                             :when (= [q k] (coords j))] j))]]
                    (if i
                      (let [label (format " %s%d " (name (types i)) (cell->region i))]
                        (if color?
                          (str (region-ansi (cell->region i)) label ansi-reset)
                          label))
                      "    "))))]
     (clojure.string/join "\n" (remove clojure.string/blank? rows)))))

(defn -main
  "Solve the puzzle and print the region assignment plus a colored ASCII map."
  [& _args]
  (let [sols (solve)]
    (printf "Found %d solution(s) (up to region relabeling).%n%n" (count sols))
    (doseq [regions sols]
      (doseq [r (range (count regions))]
        (printf "%s Region %d %s: %s%n"
                (region-ansi r) r ansi-reset
                (clojure.string/join "  "
                  (for [i (sort (nth regions r))]
                    (format "%s%s" (name (types i)) (coords i))))))
      (println)
      (println (render regions true))
      (println))))
