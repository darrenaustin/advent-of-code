;; https://adventofcode.com/2026/day/2
(ns aoc2026.day02
  (:require
   [aoc.day :as d]
   [clojure.string :as str]))

(defn input [] (d/day-input 2026 2))

(def waypoints "roygbv")
(def cycle-length (count waypoints))

(defn- distance [idx1 idx2]
  (if (= idx1 idx2)
    cycle-length
    (mod (- (str/index-of waypoints idx2) (str/index-of waypoints idx1)) cycle-length)))

(defn part1 [input]
  (:dist
   (reduce (fn [result next-wp]
             (-> result
                 (assoc :current next-wp)
                 (update :dist + (distance (:current result) next-wp))))
           {:current \r, :dist 0}
           input)))

(defn part2 [input]
  (let [point-freqs (frequencies input)]
    (:dist
     (reduce (fn [result next-wp]
               (if-let [num-nexts (point-freqs next-wp)]
                 (-> result
                     (assoc :current next-wp)
                     (update :dist + (distance (:current result) next-wp))
                     (update :dist + (* cycle-length (dec num-nexts))))
                 result))
             {:dist 0 :current \r}
             ;; Process waypoints in reverse order to maximize distance for repeated visits
             (conj (reverse (rest waypoints)) \r)))))
