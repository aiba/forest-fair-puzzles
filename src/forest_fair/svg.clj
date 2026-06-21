(ns forest-fair.svg
  "Render a hex board (optionally a region partition) as a standalone SVG
  string. Used to generate the board images embedded in the markdown writeups,
  because GitHub's markdown sanitizer strips CSS/`style`, so colored + aligned
  diagrams must be committed images rather than inline styled HTML."
  (:require [clojure.string :as str]))

;; Per-region fill colors (match the writeup legend): red, green, blue, orange,
;; purple. Index by region number.
(def region-fills ["#f3c5c0" "#c4e7c6" "#bcd9fb" "#f7d8a8" "#ddc9ec"])
(def empty-fill "#ececec")

(def ^:private s 26.0)                          ; hex size (center to vertex)
(def ^:private dx (* 1.5 s))                    ; column spacing
(def ^:private hh (* (/ (Math/sqrt 3) 2) s))   ; half-height = per-k spacing
(def ^:private pad 8.0)

(defn- hex-points
  "Six vertices of a flat-top hexagon centered at (cx,cy)."
  [cx cy]
  (->> [[s 0] [(* 0.5 s) hh] [(* -0.5 s) hh] [(- s) 0] [(* -0.5 s) (- hh)] [(* 0.5 s) (- hh)]]
       (map (fn [[ox oy]] (format "%.1f,%.1f" (+ cx ox) (+ cy oy))))
       (str/join " ")))

(defn board-svg
  "Build a complete SVG document string for a flat-top hex board.

  - coords:    vector of [q k] doubled-hex coordinates, one per cell
  - labels:    vector of label strings (e.g. tree-type names), one per cell
  - region-of: optional map {cell-index -> region-int}; when present each cell
               is filled by region color and tagged with its region number."
  [coords labels region-of]
  (let [qmax (reduce max (map first coords))
        kmax (reduce max (map second coords))
        ox (+ s pad), oy (+ hh pad)
        W (+ ox (* qmax dx) s pad)
        H (+ oy (* kmax hh) hh pad)
        cell (fn [i [q k]]
               (let [cx (+ ox (* q dx)), cy (+ oy (* k hh))
                     fill (if region-of (region-fills (region-of i)) empty-fill)]
                 (str
                   (format "<polygon points=\"%s\" fill=\"%s\" stroke=\"#3a3a3a\" stroke-width=\"1.5\"/>"
                           (hex-points cx cy) fill)
                   (when region-of
                     (format "<text x=\"%.1f\" y=\"%.1f\" text-anchor=\"middle\" font-size=\"8\" fill=\"#555\">R%d</text>"
                             cx (- cy 8.0) (region-of i)))
                   (format "<text x=\"%.1f\" y=\"%.1f\" text-anchor=\"middle\" font-size=\"13\" font-weight=\"bold\" fill=\"#1a1a1a\">%s</text>"
                           cx (+ cy (if region-of 7.0 4.5)) (nth labels i)))))]
    (str (format "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 %.0f %.0f\" width=\"%.0f\" height=\"%.0f\" font-family=\"-apple-system,Segoe UI,Helvetica,Arial,sans-serif\">"
                 W H W H)
         "<rect width=\"100%\" height=\"100%\" fill=\"white\"/>"
         (apply str (map-indexed cell coords))
         "</svg>")))

(defn region-of-partition
  "Convert a partition (seq of regions, each a coll of cell indices) into a
  {cell-index -> region-int} map."
  [partition]
  (into {} (for [r (range (count partition)), i (nth partition r)] [i r])))
