;; https://adventofcode.com/2026/day/7
(ns aoc2026.day07
  (:require
   [aoc.day :as d]
   [aoc.util.linear :as lin]
   [aoc.util.string :as s]
   [clojure.string :as str]))

(defn input [] (d/day-input 2026 7))

(defn- parse-instructions [input]
  ;; Encode each instruction as an equation with {:coeffs and :rhs values}
  ;; that can be used by the linear solver in aoc.util.linear.
  (map (fn [line]
         (let [[_ name constraint] (re-find #"([A-Z]+) is (.*)" line)]
           (cond
             (str/starts-with? constraint "at ")
             {:coeffs {name 1} :rhs (s/ints constraint)}

             (str/starts-with? constraint "between ")
             (let [[_ a b] (re-find #"between (.*) and (.*)" constraint)]
               {:coeffs (merge-with + {name 2} {a -1} {b -1}) :rhs [0 0]})

             :else
             (let [[_ other] (re-find #"from (.*)" constraint)]
               {:coeffs (merge-with + {name 1} {other -1}) :rhs (s/ints constraint)}))))
       (s/lines input)))

(defn- light-position [input light]
  (let [pos (get (lin/solve-sparse (parse-instructions input)) light)]
    (assert pos (str "Position of " light " is not determined"))
    (str/join "," pos)))

(defn part1 [input] (light-position input "SHOVEL"))

(defn part2 [input] (light-position input "X"))
