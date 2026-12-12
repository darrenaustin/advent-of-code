;; https://adventofcode.com/2026/day/6
(ns aoc2026.day06
  (:require
   [aoc.day :as d]
   [aoc.util.grid :as g]
   [aoc.util.matrix :as mat]
   [aoc.util.pos :as p]
   [aoc.util.string :as s]
   [clojure.set :as set]
   [clojure.string :as str]))

(defn input [] (d/day-input 2026 6))

(defn- parse-lights [input]
  (let [wires (reduce
               (fn [net line]
                 (let [[a & bs] (s/pos-ints line)]
                   (reduce (fn [n b]
                             (-> n
                                 (update a (fnil conj #{}) b)
                                 (update b (fnil conj #{}) a)))
                           net bs)))
               {}
               (s/lines input))
        types (let [groups (group-by (fn [[_ bs]] (count bs)) wires)]
                {:corners (set (map first (groups 2)))
                 :edges (set (map first (groups 3)))
                 :middles (set (map first (groups 4)))})]
    {:wires wires
     :types types}))

(defn- fill-border [lights start direction]
  (let [{:keys [wires types grid placed] :as lights} lights
        edge-corners (set/union (:corners types) (:edges types))]
    (loop [pos start, grid grid, placed placed]
      (let [prev-light (grid pos)
            pos' (p/pos+ pos direction)]
        (if (grid pos')
          (assoc lights :grid grid :placed placed)
          (let [light (first (remove placed (filter edge-corners (wires prev-light))))
                grid' (assoc grid pos' light)
                placed' (conj placed light)]
            (assert light)
            (if ((:corners types) light)
              (assoc lights :grid grid' :placed placed')
              (recur pos' grid' placed'))))))))

(defn- fill-edges [lights]
  (let [{:keys [wires grid placed] :as lights} lights]
    (loop [[pos & ps] (for [x (range 1 (dec (g/width grid)))
                            y (range 1 (dec (g/height grid)))]
                        [x y])
           grid grid
           placed placed]
      (if (nil? pos)
        (assoc lights :grid grid :placed placed)
        (let [left-light (grid (p/pos+ pos p/dir-left))
              up-light (grid (p/pos+ pos p/dir-up))
              light (first (remove placed (set/intersection (wires left-light) (wires up-light))))
              grid' (assoc grid pos light)
              placed' (conj placed light)]
          (assert light)
          (recur ps grid' placed'))))))

(defn- light-grid [input]
  (let [lights (parse-lights input)
        top-left (first (:corners (:types lights)))
        lights (assoc lights :grid (g/->sparse-grid) :placed #{})]
    (as-> lights lights
      (assoc lights :grid (g/->sparse-grid {[0 0] top-left}))
      (assoc lights :placed #{top-left})
      (fill-border lights [0 0] p/dir-right)
      (fill-border lights [0 0] p/dir-down)
      (fill-border lights (g/top-right (:grid lights)) p/dir-down)
      (fill-border lights (g/bottom-left (:grid lights)) p/dir-right)
      (fill-edges lights)
      (:grid lights))))

(defn- coordinate-transform [source-points target-points]
  (let [[s1 & ss] source-points
        [t1 & ts] target-points
        offsets (fn [origin pts] (mat/transpose (map #(mapv - % origin) pts)))
        ;; M * S = T, where the columns of S and T are the offsets from the first point.
        m (mat/multiply (offsets t1 ts) (mat/inverse-2x2 (offsets s1 ss)))]
    (fn [pos]
      (mapv + t1 (mat/multiply-vector m (mapv - pos s1))))))

(defn part1 [input]
  (let [grid (light-grid input)
        center [(/ (dec (g/width grid)) 2) (/ (dec (g/height grid)) 2)]]
    (grid center)))

(defn part2
  ([input] (part2 input {[47 30] 1, [29 59] 2, [56 35] 3} 2026))
  ([input init-map target-light]
   (let [grid (light-grid input)
         light-pos (set/map-invert grid)
         sources (map light-pos (vals init-map))
         targets (map first init-map)
         transform (coordinate-transform sources targets)
         target-pos (transform (light-pos target-light))]
     (str/join "," target-pos))))
