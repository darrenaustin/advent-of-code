;; https://adventofcode.com/2026/day/1
(ns aoc2026.day01
  (:require
   [aoc.day :as d]
   [aoc.util.string :as s]))

(defn input [] (d/day-input 2026 1))

(defn- top-ids [input comp-fn n]
  (->> (s/ints input)
       frequencies
       (sort-by second comp-fn)
       (take n)
       (map first)
       (reduce *)))

(defn part1 [input] (top-ids input > 3))

(defn part2 [input] (top-ids input < 3))
