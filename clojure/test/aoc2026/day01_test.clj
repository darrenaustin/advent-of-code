;; Test for aoc2026.day1
(ns aoc2026.day01-test
  (:require
   [aoc.day :refer [day-answers]]
   [aoc2026.day01 :as d]
   [clojure.test :refer :all]))

(def example
  "57
57
55
57
76
78
57
45
43
78
43
76
43
78
57
45
57
76
43
43
76")

(deftest part1-example
  (is (= 186276 (d/part1 example))))

(deftest part2-example
  (is (= 193050 (d/part2 example))))

(def answers (delay (day-answers 2026 1)))
(def input (delay (d/input)))

(deftest part1-correct
  (is (= (:answer1 @answers) (d/part1 @input))))

(deftest part2-correct
  (is (= (:answer2 @answers) (d/part2 @input))))
