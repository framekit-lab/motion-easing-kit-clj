(ns framekit.motion-easing-kit-test
  (:require [clojure.test :refer [deftest is testing]]
            [framekit.motion-easing-kit :as mk]))

(deftest bezier-and-timecode-test
  (testing "cubic-bezier ease-in-out midpoint and bounds"
    (is (= 0.0 (mk/cubic-bezier 0.42 0.0 0.58 1.0 0.0)))
    (is (= 1.0 (mk/cubic-bezier 0.42 0.0 0.58 1.0 1.0)))
    (is (< (Math/abs (- (mk/cubic-bezier 0.42 0.0 0.58 1.0 0.5) 0.5)) 1e-6)))
  (testing "timecode formatting"
    (is (= "00:00:03:00" (mk/format-timecode 90 30)))
    (is (= 75 (mk/seconds->frame (mk/frame->seconds 75 30) 30)))))
