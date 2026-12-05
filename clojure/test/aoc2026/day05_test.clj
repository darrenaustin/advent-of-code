;; Test for aoc2026.day5
(ns aoc2026.day05-test
  (:require
   [aoc.day :refer [day-answers]]
   [aoc2026.day05 :as d]
   [clojure.test :refer :all]))

(def example
  "[9] [*9] [/2] [1->9] [oct] [bksp]")

(deftest part1-example
  (is (= 4268 (d/part1 example))))

(deftest part2-example
  (is (= 35332647 (d/part2 example))))

(def answers (delay (day-answers 2026 5)))
(def input (delay (d/input)))

(deftest part1-correct
  (is (= (:answer1 @answers) (d/part1 @input))))

(deftest part2-correct
  (is (= (:answer2 @answers) (d/part2 @input))))
