(ns aoc.util.linear-test
  (:require
   [aoc.util.linear :as lin]
   [clojure.test :refer :all]))

(deftest solve-test
  (testing "unique solutions"
    (is (= [1 3] (lin/solve [[2 1] [1 3]] [5 10])))
    (is (= [1 2 3] (lin/solve [[1 1 1] [0 2 5] [2 5 -1]] [6 19 9])))
    (is (= [5] (lin/solve [[1]] [5]))))

  (testing "solutions are exact ratios"
    (is (= [1/2 1/3] (lin/solve [[2 0] [0 3]] [1 1]))))

  (testing "rows that need reordering are handled"
    (is (= [3 4] (lin/solve [[0 1] [1 0]] [4 3]))))

  (testing "redundant but consistent equations are fine"
    (is (= [1 3] (lin/solve [[2 1] [1 3] [3 4]] [5 10 15]))))

  (testing "non-unique solutions return nil"
    (is (nil? (lin/solve [[1 1]] [2])))
    (is (nil? (lin/solve [[1 1] [2 2]] [2 4]))))

  (testing "inconsistent systems throw"
    (is (thrown? clojure.lang.ExceptionInfo
                 (lin/solve [[1 1] [1 1]] [2 3])))))

(deftest solve-sparse-test
  (testing "scalar right-hand sides"
    (is (= {:a 2 :b 1}
           (lin/solve-sparse [{:coeffs {:a 1 :b 1} :rhs 3}
                              {:coeffs {:a 1 :b -1} :rhs 1}]))))

  (testing "only determined variables are returned"
    (is (= {:a 1}
           (lin/solve-sparse [{:coeffs {:a 1} :rhs 1}
                              {:coeffs {:b 1 :c 1} :rhs 3}])))
    (is (= {} (lin/solve-sparse []))))

  (testing "a variable can be determined by a loop while others stay free"
    (is (= {:a 1 :b 2}
           (lin/solve-sparse [{:coeffs {:a 1 :b 1} :rhs 3}
                              {:coeffs {:a 1 :b -1} :rhs -1}
                              {:coeffs {:c 1 :d 1} :rhs 5}]))))

  (testing "vector right-hand sides solve each component"
    (is (= {:a [10 20] :b [11 18]}
           (lin/solve-sparse [{:coeffs {:a 1} :rhs [10 20]}
                              {:coeffs {:b 1 :a -1} :rhs [1 -2]}]))))

  (testing "midpoint style constraints"
    (is (= {:a [0 0] :c [4 6] :m [2 3]}
           (lin/solve-sparse [{:coeffs {:a 1} :rhs [0 0]}
                              {:coeffs {:c 1 :a -1} :rhs [4 6]}
                              {:coeffs {:m 2 :a -1 :c -1} :rhs [0 0]}]))))

  (testing "zero coefficients are ignored"
    (is (= {:a 5}
           (lin/solve-sparse [{:coeffs {:a 1 :b 0} :rhs 5}]))))

  (testing "inconsistent systems throw"
    (is (thrown? clojure.lang.ExceptionInfo
                 (lin/solve-sparse [{:coeffs {:a 1} :rhs 1}
                                    {:coeffs {:a 1} :rhs 2}]))))

  (testing "mismatched right-hand side shapes throw"
    (is (thrown? clojure.lang.ExceptionInfo
                 (lin/solve-sparse [{:coeffs {:a 1} :rhs 1}
                                    {:coeffs {:b 1} :rhs [1 2]}])))
    (is (thrown? clojure.lang.ExceptionInfo
                 (lin/solve-sparse [{:coeffs {:a 1} :rhs [1 2]}
                                    {:coeffs {:b 1} :rhs 3}])))
    (is (thrown? clojure.lang.ExceptionInfo
                 (lin/solve-sparse [{:coeffs {:a 1} :rhs [1 2]}
                                    {:coeffs {:b 1} :rhs [1 2 3]}])))))
