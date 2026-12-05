;; Test for aoc2026.day2
(ns aoc2026.day02-test
  (:require
   [aoc.day :refer [day-answers]]
   [aoc2026.day02 :as d]
   [clojure.test :refer :all]))

(deftest part1-examples
  (are [expected input]
       (= expected (d/part1 input))
    16 "obbvb"
    11 "roygbv"
    30 "vbgyor"
    35 "vvvvvv"))

(deftest part2-examples
  (are [expected input]
       (= expected (d/part2 input))
    32 "rybryb"
    33 "rvvvbg"
    55 "groovyyoyo"
    103 "roygbvroygbvroygbv"))

(def answers (delay (day-answers 2026 2)))
(def input (delay (d/input)))

(deftest part1-correct
  (is (= (:answer1 @answers) (d/part1 @input))))

(deftest part2-correct
  (is (= (:answer2 @answers) (d/part2 @input))))
