;; https://adventofcode.com/2026/day/4
(ns aoc2026.day04
  (:require
   [aoc.day :as d]
   [aoc.util.collection :as c]
   [aoc.util.math :as m]
   [aoc.util.string :as s]
   [clojure.string :as str]))

(defn input [] (d/day-input 2026 4))

(defn- valid-instructions-length? [length barcode]
  ;; Try to match barcode against a repeating instruction pattern.
  ;; Assign unknown positions (?) as we encounter required letters.
  (loop [idx 0, instructions (vec (repeat length \?)), [code & barcode] barcode]
    (let [instruction (get instructions (mod idx length))]
      (cond
        ;; Made it to the end of the barcode matching all the way
        (nil? code) true

        ;; Current instruction works for the current code
        (or (= code \?) (= code instruction)) (recur (inc idx) instructions barcode)

        ;; Instruction would need to be the current code to match
        (= instruction \?) (recur (inc idx) (assoc instructions (mod idx length) code) barcode)

        ;; There is no instructions of length that matches the barcode
        :else false))))

(defn- min-instructions [barcode]
  (let [required-letters (set (str/replace barcode "?" ""))
        min-letters (count required-letters)]
    (if (<= min-letters 1)
      1
      (c/first-where #(valid-instructions-length? % barcode) (iterate inc min-letters)))))

(defn part1 [input]
  (m/sum (map min-instructions (s/lines input))))

(defn part2 [input]
  (min-instructions (str/replace input "\n" "")))
