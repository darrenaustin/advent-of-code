;; Test for aoc2026.day7
(ns aoc2026.day07-test
  (:require
   [aoc.day :refer [day-answers]]
   [aoc2026.day07 :as d]
   [clojure.test :refer :all]))

(def example
  "A is at 10606,13707
B is +17,-161 from A
C is -91,+60 from D
E is at 10379,13888
G is +0,-0 from H
SHOVEL is between F and C
F is at 9960,13817
D is between E and B")

(deftest part1-example
  (is (= "10185,13797" (d/part1 example))))

(deftest undetermined-light
  (is (thrown? AssertionError (#'d/light-position example "G")))
  (is (thrown? AssertionError (#'d/light-position example "NOPE"))))

(def answers (delay (day-answers 2026 7)))
(def input (delay (d/input)))

(deftest part1-correct
  (is (= (:answer1 @answers) (d/part1 @input))))

(deftest part2-correct
  (is (= (:answer2 @answers) (d/part2 @input))))
