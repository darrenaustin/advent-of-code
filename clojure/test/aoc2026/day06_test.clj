;; Test for aoc2026.day6
(ns aoc2026.day06-test
  (:require
   [aoc.day :refer [day-answers]]
   [aoc2026.day06 :as d]
   [clojure.test :refer :all]))

(def example
  "7-8
6-9,8
1-4,6
5-7,6,2
9-2,4
3-1
8-3")

(deftest part1-example
  (is (= 6 (d/part1 example))))

(deftest part2-example
  (is (= "12,22" (d/part2 example {[11 20] 1, [10 22] 2, [12 20] 3} 7))))

(def answers (delay (day-answers 2026 6)))
(def input (delay (d/input)))

(deftest part1-correct
  (is (= (:answer1 @answers) (d/part1 @input))))

(deftest part2-correct
  (is (= (:answer2 @answers) (d/part2 @input))))
