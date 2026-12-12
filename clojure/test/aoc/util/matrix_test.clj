(ns aoc.util.matrix-test
  (:require
   [aoc.util.matrix :as mat]
   [clojure.test :refer :all]))

(deftest transpose-test
  (testing "transpose swaps rows and columns"
    (is (= [[1 3] [2 4]]
           (mat/transpose [[1 2] [3 4]])))
    (is (= [[1 4 7] [2 5 8] [3 6 9]]
           (mat/transpose [[1 2 3] [4 5 6] [7 8 9]])))
    (is (= [[1] [2] [3]]
           (mat/transpose [[1 2 3]]))))

  (testing "jagged transpose with padding"
    (is (= [[1 4] [2 nil] [3 nil]] (mat/transpose [[1 2 3] [4]] nil)))
    (is (= [[1 4] [2 0] [3 0]] (mat/transpose [[1 2 3] [4]] 0)))
    (is (= [[1 4] [2 5] [3 0]] (mat/transpose [[1 2 3] [4 5]] 0)))))

(deftest flip-horizontal-test
  (testing "flip-horizontal reverses each row"
    (is (= [[2 1] [4 3]]
           (mat/flip-horizontal [[1 2] [3 4]])))
    (is (= [[3 2 1] [6 5 4]]
           (mat/flip-horizontal [[1 2 3] [4 5 6]])))
    (is (= [] (mat/flip-horizontal [])))
    (is (= [[1]] (mat/flip-horizontal [[1]])))))

(deftest rotate-right-test
  (testing "rotate-right rotates 90 degrees clockwise"
    (is (= [[3 1] [4 2]]
           (mat/rotate-right [[1 2] [3 4]])))
    (is (= [[7 4 1] [8 5 2] [9 6 3]]
           (mat/rotate-right [[1 2 3] [4 5 6] [7 8 9]])))
    (is (= [[1]] (mat/rotate-right [[1]])))))

(deftest multiply-test
  (testing "multiply multiplies matrices"
    (is (= [[19 22] [43 50]]
           (mat/multiply [[1 2] [3 4]] [[5 6] [7 8]])))
    (is (= [[1 0] [0 1]]
           (mat/multiply [[1 0] [0 1]] [[1 0] [0 1]])))
    (is (= [[4 5] [8 11]]
           (mat/multiply [[1 2] [3 4]] [[0 1] [2 2]]))))

  (testing "non-square matrices"
    (is (= [[14] [32]]
           (mat/multiply [[1 2 3] [4 5 6]] [[1] [2] [3]])))))

(deftest multiply-vector-test
  (testing "multiply-vector applies a matrix to a vector"
    (is (= [17 39] (mat/multiply-vector [[1 2] [3 4]] [5 6])))
    (is (= [5 6] (mat/multiply-vector [[1 0] [0 1]] [5 6])))
    (is (= [-6 5] (mat/multiply-vector [[0 -1] [1 0]] [5 6])))))

(deftest inverse-2x2-test
  (testing "inverse-2x2 inverts with exact arithmetic"
    (is (= [[-2 1] [3/2 -1/2]] (mat/inverse-2x2 [[1 2] [3 4]])))
    (is (= [[1 0] [0 1]] (mat/inverse-2x2 [[1 0] [0 1]])))
    (is (= [[0 1] [-1 0]] (mat/inverse-2x2 [[0 -1] [1 0]]))))

  (testing "a matrix times its inverse is the identity"
    (let [m [[2 3] [5 7]]]
      (is (= [[1 0] [0 1]] (mat/multiply m (mat/inverse-2x2 m))))
      (is (= [[1 0] [0 1]] (mat/multiply (mat/inverse-2x2 m) m)))))

  (testing "singular matrices throw"
    (is (thrown? clojure.lang.ExceptionInfo (mat/inverse-2x2 [[1 2] [2 4]])))))
