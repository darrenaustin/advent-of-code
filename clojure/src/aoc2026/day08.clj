;; https://adventofcode.com/2026/day/8
(ns aoc2026.day08
  (:require
   [aoc.day :as d]
   [aoc.util.string :as s]
   [clojure.math :as math]
   [clojure.string :as str]))

(defn input [] (d/day-input 2026 8))

(defn- password-char-at [seed pos]
  (let [seed-length (count seed)]
    (loop [p pos]
      (if (< p seed-length)
        (get seed p)
        (let [;; idx => position in generated part of string
              idx (- p seed-length)
              ;; which block does p represent? (inverse triangular number)
              block (quot (dec (int (math/sqrt (inc (* 8 idx))))) 2)
              ;; which letter in the block?
              offset (- idx (quot (* block (inc block)) 2))]
          (recur (- (* 2 block) offset)))))))

(defn- password [input start-offset]
  (let [[_ seed] (re-find #"Seed: (.*)" input)
        [start length] (s/ints input)
        start-idx (+ start-offset start -1)]
    (str/join (map #(password-char-at seed %) (range start-idx (+ start-idx length))))))

(defn part1 [input] (password input 0))

(defn part2 [input] (password input 100000000000000))
