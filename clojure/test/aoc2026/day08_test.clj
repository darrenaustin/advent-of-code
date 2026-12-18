;; Test for aoc2026.day8
(ns aoc2026.day08-test
  (:require
   [aoc.day :refer [day-answers]]
   [aoc2026.day08 :as d]
   [clojure.test :refer :all]))

(def example
  "Seed: abcde
Password start: 60
Password length: 8")

(deftest part1-example
  (is (= "dceacbed" (d/part1 example))))

(deftest part2-example
  (is (= "edebcaac" (d/part2 example))))

(def answers (delay (day-answers 2026 8)))
(def input (delay (d/input)))

(deftest part1-correct
  (is (= (:answer1 @answers) (d/part1 @input))))

(deftest part2-correct
  (is (= (:answer2 @answers) (d/part2 @input))))
