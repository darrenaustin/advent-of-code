;; https://adventofcode.com/2026/day/3
(ns aoc2026.day03
  (:require
   [aoc.day :as d]
   [aoc.util.grid :as g]
   [aoc.util.math :as m]))

(defn input [] (d/day-input 2026 3))

(defn- parse-forest [input]
  (let [grid (g/->grid input #{\#})]
    {:tree? (set (map first (filter (fn [[_ v]] v) grid)))
     :width (g/width grid)
     :height (g/height grid)}))

(defn- square? [trees? top-left top-right]
  (let [[x1 y1] top-left, [x2 y2] top-right
        dx (- x2 x1), dy (- y2 y1)
        bottom-left [(- x1 dy) (+ y1 dx)]
        bottom-right [(- x2 dy) (+ y2 dx)]]
    (every? trees? [top-left top-right bottom-left bottom-right])))

(defn- squares-from [forest top-left]
  (let [{:keys [tree? width]} forest [x0 y0] top-left]
    (m/sum
     (for [x (range (inc x0) width)
           :let [top-right [x y0]]
           :when (square? tree? top-left top-right)]
       1))))

(defn- rotated-squares-from [forest top-left]
  (let [{:keys [tree? width]} forest [x0 y0] top-left]
    (m/sum
     (for [x (range (inc x0) width)
           y (range y0 (inc (+ y0 x0)))
           :let [top-right [x y]]
           :when (square? tree? top-left top-right)]
       1))))

(defn- forest-squares [input count-fn]
  (let [forest (parse-forest input)]
    (m/sum
     (for [tree (:tree? forest)]
       (count-fn forest tree)))))

(defn part1 [input] (forest-squares input squares-from))

(defn part2 [input] (forest-squares input rotated-squares-from))
