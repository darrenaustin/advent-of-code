(ns aoc.util.string-test
  (:require
   [aoc.util.string :as s]
   [clojure.string :as str]
   [clojure.test :refer :all]))

(deftest alphabet-test
  (testing "alphabets match"
    (is (= s/alphabet-upper (str/upper-case s/alphabet-lower)))))

(deftest blocks-test
  (testing "blocks splits on double newlines"
    (is (= ["a" "b"] (s/blocks "a\n\nb")))
    (is (= ["a" "b"] (s/blocks "a\n  \nb")))
    (is (= ["a" "b" "c"] (s/blocks "a\n\nb\n\nc")))))

(deftest lines-test
  (testing "lines splits on newlines"
    (is (= ["a" "b"] (s/lines "a\nb")))
    (is (= ["a" "b" "c"] (s/lines "a\nb\nc")))
    (is (= ["a" "" "b"] (s/lines "a\n\nb")))))

(deftest parse-blocks-test
  (testing "parse-blocks applies parsers to blocks returning a sequence"
    (let [input "10\n\n20"]
      (is (= [10 20] (s/parse-blocks input [s/int s/int])))
      (is (= [10 21] (s/parse-blocks input [s/int #(inc (s/int %))])))))
  (testing "parse-blocks can return different types"
    (let [input "123\n\nhello"]
      (is (= [123 "HELLO"]
             (s/parse-blocks input [s/int str/upper-case]))))))

(deftest parse-blocks-map-test
  (testing "parse-blocks-map applies parsers to blocks"
    (let [input "10\n\n20\n\nfoo"]
      (is (= {:a 10 :b 20 :c "foo"}
             (s/parse-blocks-map input
                                 [[:a s/int]
                                  [:b s/int]
                                  [:c identity]]))))))

(deftest ints-test
  (testing "ints extracts all integers from a string"
    (is (= [1 2 3] (s/ints "1 2 3")))
    (is (= [1 2 3] (s/ints "1, 2, 3")))
    (is (= [-1 -2 -3] (s/ints "-1 -2 -3")))
    (is (= [123 -456] (s/ints "foo 123 bar -456")))
    (is (= [] (s/ints "no numbers here"))))
  (testing "ints supports radix"
    (is (= [3 5] (s/ints "11 101" 2)))
    (is (= [16 32] (s/ints "10 20" 16)))))

(deftest int-test
  (testing "int extracts the first integer from a string"
    (is (= 123 (s/int "123")))
    (is (= 123 (s/int "foo 123")))
    (is (= -123 (s/int "-123")))
    (is (nil? (s/int "no numbers here"))))
  (testing "int supports radix"
    (is (= 5 (s/int "101" 2)))
    (is (= 16 (s/int "10" 16)))))

(deftest pos-ints-test
  (testing "pos-ints extracts all sequences of digits as integers"
    (is (= [1 2 3] (s/pos-ints "1 2 3")))
    (is (= [1 2 3] (s/pos-ints "-1 -2 -3")))
    (is (= [123 456] (s/pos-ints "123-456")))
    (is (= [] (s/pos-ints "no digits here"))))
  (testing "pos-ints supports radix"
    (is (= [3 5] (s/pos-ints "11 101" 2)))
    (is (= [16 32] (s/pos-ints "10 20" 16)))))

(deftest digits-test
  (testing "digits converts string to vector of digits"
    (is (= [1 2 3] (s/digits "123")))
    (is (= [0 4 5 6] (s/digits "0456")))))

(deftest ascii-test
  (testing "ascii? predicates"
    (is (true? (s/ascii? 0)))
    (is (true? (s/ascii? 127)))
    (is (false? (s/ascii? -1)))
    (is (false? (s/ascii? 128))))

  (testing "str->ascii conversion"
    (is (= [97 98 99] (s/str->ascii "abc")))
    (is (= [65 66 67] (s/str->ascii "ABC")))
    (is (= [] (s/str->ascii ""))))

  (testing "ascii->str conversion"
    (is (= "abc" (s/ascii->str [97 98 99])))
    (is (= "ABC" (s/ascii->str [65 66 67])))
    (is (= "" (s/ascii->str []))))

  (testing "round trip"
    (let [input "Hello, World!"]
      (is (= input (s/ascii->str (s/str->ascii input)))))))

(deftest re-seq-pos-test
  (testing "re-seq-pos finds matches with start/end indices"
    (let [s "foo 123 bar 456"]
      (is (= [{:start 4, :end 7, :match "123"}
              {:start 12, :end 15, :match "456"}]
             (s/re-seq-pos #"\d+" s)))))
  (testing "re-seq-pos works with no matches"
    (is (empty? (s/re-seq-pos #"\d+" "foo")))))

(deftest re-indices-test
  (testing "re-indices returns [start end] pairs"
    (let [s "foo 123 bar 456"]
      (is (= [[4 7] [12 15]]
             (s/re-indices #"\d+" s)))
      (is (= [[4 7] [12 15]]
             (s/re-indices "\\d+" s))))) ; pattern can also be a string
  (testing "re-indices works with no matches"
    (is (empty? (s/re-indices #"\d+" "foo")))))

(deftest re-seq-overlapping-test
  (testing "re-seq-overlapping finds overlapping matches"
    (is (= ["one" "eight"] (s/re-seq-overlapping #"one|eight" "oneight")))
    (is (= ["ana" "ana"] (s/re-seq-overlapping #"ana" "banana")))
    (is (= ["foo" "bar"] (s/re-seq-overlapping #"foo|bar|foob" "foobar"))
        "Eager alternation limitation: 'foob' is skipped because 'foo' matches first"))
  (testing "re-seq-overlapping handles no matches"
    (is (= [] (s/re-seq-overlapping #"foo" "bar"))))
  (testing "re-seq-overlapping handles single match"
    (is (= ["foo"] (s/re-seq-overlapping #"foo" "foo"))))
  (testing "re-seq-overlapping handles multiple non-overlapping matches"
    (is (= ["foo" "foo"] (s/re-seq-overlapping #"foo" "foofoo")))))

(deftest substring-replace-test
  (testing "substring-replace replaces substring with replacement string"
    (is (= "bar" (s/substring-replace "foobar" [0 3] "")))
    (is (= "fou" (s/substring-replace "foo" [2 3] "u")))
    (is (= "foobarbaz" (s/substring-replace "foobaz" [3 3] "bar"))))
  (testing "substring-replace handles empty replacements"
    (is (= "foobaz" (s/substring-replace "foobarbaz" [3 6] ""))))
  (testing "substring-replace handles boundaries"
    (is (= "bar" (s/substring-replace "foo" [0 3] "bar")))
    (is (= "foobar" (s/substring-replace "foo" [3 3] "bar")))))

(deftest to-hex-test
  (testing "to-hex converts numbers to hex strings"
    (is (= "ff" (s/to-hex 255)))
    (is (= "0" (s/to-hex 0)))
    (is (= "a" (s/to-hex 10))))

  (testing "to-hex supports padding"
    (is (= "0a" (s/to-hex 10 2)))
    (is (= "00ff" (s/to-hex 255 4)))
    (is (= "ff" (s/to-hex 255 2))))

  (testing "to-hex supports custom padding character"
    (is (= " a" (s/to-hex 10 2 \space)))
    (is (= "__a" (s/to-hex 10 3 \_)))))

(deftest to-binary-test
  (testing "to-binary converts numbers to binary strings"
    (is (= "101" (s/to-binary 5)))
    (is (= "0" (s/to-binary 0)))
    (is (= "1111" (s/to-binary 15))))

  (testing "to-binary supports padding"
    (is (= "0101" (s/to-binary 5 4)))
    (is (= "00000101" (s/to-binary 5 8)))
    (is (= "101" (s/to-binary 5 2))))

  (testing "to-binary supports custom padding character"
    (is (= " 101" (s/to-binary 5 4 \space)))
    (is (= "_101" (s/to-binary 5 4 \_)))))

(deftest to-octal-test
  (testing "to-octal converts numbers to octal strings"
    (is (= "7" (s/to-octal 7)))
    (is (= "10" (s/to-octal 8)))
    (is (= "77" (s/to-octal 63)))
    (is (= "0" (s/to-octal 0))))

  (testing "to-octal supports padding"
    (is (= "007" (s/to-octal 7 3)))
    (is (= "0077" (s/to-octal 63 4)))
    (is (= "77" (s/to-octal 63 2))))

  (testing "to-octal supports custom padding character"
    (is (= "  7" (s/to-octal 7 3 \space)))
    (is (= "__7" (s/to-octal 7 3 \_)))))

(deftest string<-test
  (testing "string< checks for monotonically increasing order"
    (is (true? (s/string< "a" "b")))
    (is (true? (s/string< "a" "b" "c")))
    (is (false? (s/string< "b" "a")))
    (is (false? (s/string< "a" "a")))
    (is (false? (s/string< "a" "c" "b")))))

(deftest string>-test
  (testing "string> checks for monotonically decreasing order"
    (is (true? (s/string> "b" "a")))
    (is (true? (s/string> "c" "b" "a")))
    (is (false? (s/string> "a" "b")))
    (is (false? (s/string> "a" "a")))
    (is (false? (s/string> "c" "a" "b")))))


