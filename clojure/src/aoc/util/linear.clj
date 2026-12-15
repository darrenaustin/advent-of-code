(ns aoc.util.linear
  "Exact solving of systems of linear equations using Gauss-Jordan elimination.
   Works with Clojure's exact numeric tower, so integer inputs produce ratios
   rather than rounding errors.")

(defn- scale-row [{:keys [coeffs rhs]} k]
  {:coeffs (update-vals coeffs #(* % k))
   :rhs (mapv #(* % k) rhs)})

(defn- add-scaled
  "Returns `row` + k * `other`, dropping any coefficients that cancel to zero."
  [row other k]
  {:coeffs (reduce-kv (fn [m v c]
                        (let [n (+ (get m v 0) (* k c))]
                          (if (zero? n) (dissoc m v) (assoc m v n))))
                      (:coeffs row)
                      (:coeffs other))
   :rhs (mapv (fn [a b] (+ a (* k b))) (:rhs row) (:rhs other))})

(defn- add-equation
  "Folds `row` into `pivots`, a map of {var row} where each row has a coefficient
   of 1 for its own var and no other pivot vars."
  [pivots row]
  (let [row (reduce (fn [row v]
                      (if-let [pivot (pivots v)]
                        (add-scaled row pivot (- (get-in row [:coeffs v])))
                        row))
                    row
                    (keys (:coeffs row)))]
    (if (empty? (:coeffs row))
      (if (every? zero? (:rhs row))
        pivots
        (throw (ex-info "Inconsistent system of equations" {:equation row})))
      (let [pivot-var (key (first (:coeffs row)))
            row (scale-row row (/ 1 (get-in row [:coeffs pivot-var])))
            pivots (update-vals pivots
                                (fn [p]
                                  (if (contains? (:coeffs p) pivot-var)
                                    (add-scaled p row (- (get-in p [:coeffs pivot-var])))
                                    p)))]
        (assoc pivots pivot-var row)))))

(defn solve-sparse
  "Solves a system of linear equations given in sparse form.

   Each equation is a map {:coeffs {var coefficient} :rhs value}, meaning
   sum(coefficient * var) = value. Variables can be any hashable value.
   `:rhs` can be a number, or a vector of numbers to solve for several
   right-hand sides (e.g. the x and y of a position) at once. The `:rhs` of
   every equation must have the same shape as the first.

   Coefficients and right-hand sides must be exact numbers (integers or ratios).
   Floating point values can leave rounding residue that is mistaken for an
   inconsistent system.

   Returns a map of {var value} containing only the variables that are uniquely
   determined by the system. Variables left free are omitted. Values are a number
   or vector to match the form of `:rhs` in the first equation. Throws if the
   system is inconsistent or the `:rhs` shapes do not match.

   Example:
     (solve-sparse [{:coeffs {:a 1 :b 1} :rhs 3}
                    {:coeffs {:a 1 :b -1} :rhs 1}
                    {:coeffs {:c 1 :d 1} :rhs 5}])
     => {:a 2, :b 1}"
  [equations]
  (let [scalar? (number? (:rhs (first equations)))
        width (if scalar? 1 (count (:rhs (first equations))))
        ->rhs (fn [rhs]
                (let [v (cond
                          scalar? (when (number? rhs) [rhs])
                          (sequential? rhs) (vec rhs))]
                  (when-not (= width (count v))
                    (throw (ex-info "Mismatched :rhs shape in equations"
                                    {:expected-width width :rhs rhs})))
                  v))
        rows (map (fn [{:keys [coeffs rhs]}]
                    {:coeffs (into {} (remove (comp zero? val)) coeffs)
                     :rhs (->rhs rhs)})
                  equations)
        pivots (reduce add-equation {} rows)]

    (into {}
          (comp (filter (fn [[_ p]] (= 1 (count (:coeffs p)))))
                (map (fn [[v p]] [v (if scalar? (first (:rhs p)) (:rhs p))])))
          pivots)))

(defn solve
  "Solves A x = b for a coefficient matrix `a` (a vector of row vectors) and a
   vector `b` of constants. Returns the solution as a vector of x values, or nil
   if the solution is not unique. Throws if the system is inconsistent.

   Example:
     (solve [[2 1] [1 3]] [5 10]) => [1 3]"
  [a b]
  (let [n (count (first a))
        solved (solve-sparse
                (map (fn [row c]
                       {:coeffs (into {} (keep-indexed (fn [i x] [i x])) row)
                        :rhs c})
                     a b))]
    (when (= n (count solved))
      (mapv solved (range n)))))
