;; https://adventofcode.com/2026/day/5
(ns aoc2026.day05
  (:require
   [aoc.day :as d]
   [aoc.util.collection :as c]
   [aoc.util.math :as m]
   [aoc.util.string :as s]
   [clojure.math.combinatorics :as combo]
   [clojure.set :as set]
   [clojure.string :as str]))

(defn input [] (d/day-input 2026 5))

(defn- number-button [n]
  (fn [s]
    (if (= s "0")
      (str n)
      (str s n))))

(defn- multiply-button [n]
  (fn [s]
    (str (* (s/int s) n))))

(defn- divide-button [n]
  (fn [s]
    (str (quot (s/int s) n))))

(defn- replace-button [a b]
  (fn [s]
    (str/replace s (str a) (str b))))

(defn- octal-button []
  (fn [s] (s/to-octal (s/int s))))

(defn- backspace-button []
  (fn [s]
    (if (= s "0")
      s
      (if (= 1 (count s))
        "0"
        (subs s 0 (dec (count s)))))))

(defn- button-for [name]
  (cond
    (= "oct" name) (octal-button)
    (= "bksp" name) (backspace-button)
    (= (get name 0) \*) (multiply-button (s/int (subs name 1)))
    (= (get name 0) \/) (divide-button (s/int (subs name 1)))
    (str/includes? name "->") (apply replace-button (s/ints name))
    :else (number-button (s/int name))))

(defn- parse-buttons [input]
  (map (comp button-for second) (re-seq #"\[([^\]]*)\]" input)))

(defn- eval-buttons [buttons]
  (s/int ((apply comp (reverse buttons)) "0")))

(defn- reachable-from [n buttons]
  (set
   (keep (fn [b]
           (let [next (s/int (b (str n)))]
             (when (<= next 9999) next)))
         buttons)))

(defn part1 [input]
  (let [buttons (parse-buttons input)]
    (m/sum
     (reduce (fn [nums button-combo] (conj nums (eval-buttons button-combo)))
             #{}
             (mapcat #(apply combo/cartesian-product (repeat % buttons)) [1 2 3])))))

(defn part2 [input]
  (let [buttons (parse-buttons input)]
    ;; BFS from 0, exploring all reachable numbers via button presses
    (loop [q (conj c/empty-queue 0) reachable #{}]
      (if (empty? q)
        (m/sum reachable)
        (let [new-nums (set/difference (reachable-from (peek q) buttons) reachable)]
          (recur (into (pop q) new-nums) (set/union reachable new-nums)))))))
