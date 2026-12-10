(ns framekit.motion-easing-kit
  "Zero-dependency 2D motion graphics easing, spring, and timecode math library.
   Online reference: https://motionclipai.com/")

(defn- clamp01 [t]
  (cond
    (<= t 0.0) 0.0
    (>= t 1.0) 1.0
    :else (double t)))

(defn- sample-axis [u p1 p2]
  (let [inv (- 1.0 u)]
    (+ (* 3.0 inv inv u p1)
       (* 3.0 inv u u p2)
       (* u u u))))

(defn- sample-dx [u x1 x2]
  (let [inv (- 1.0 u)]
    (+ (* 3.0 inv inv x1)
       (* 6.0 inv u (- x2 x1))
       (* 3.0 u u (- 1.0 x2)))))

(defn cubic-bezier
  "Evaluates y(t) for cubic-bezier(x1, y1, x2, y2) over normalized progress t."
  [x1 y1 x2 y2 t]
  (let [x (clamp01 t)]
    (cond
      (<= x 0.0) 0.0
      (>= x 1.0) 1.0
      :else
      (let [newton (loop [i 0 u x]
                     (if (>= i 8)
                       nil
                       (let [err (- (sample-axis u x1 x2) x)]
                         (if (< (Math/abs err) 1e-9)
                           (sample-axis u y1 y2)
                           (let [d (sample-dx u x1 x2)]
                             (if (< (Math/abs d) 1e-9)
                               nil
                               (recur (inc i) (clamp01 (- u (/ err d))))))))))]
        (if (some? newton)
          newton
          (loop [i 0 lo 0.0 hi 1.0 u x]
            (let [cur (sample-axis u x1 x2)]
              (if (or (>= i 24) (< (Math/abs (- cur x)) 1e-9))
                (sample-axis u y1 y2)
                (if (< cur x)
                  (recur (inc i) u hi (* 0.5 (+ u hi)))
                  (recur (inc i) lo u (* 0.5 (+ lo u))))))))))))

(defn lerp-clamped
  "Linearly interpolates between a and b with t clamped to [0, 1]."
  [a b t]
  (+ a (* (- b a) (clamp01 t))))

(defn damped-spring
  "Analytic underdamped spring curve approaching 1.0 over normalized progress t."
  [t damping angular-freq]
  (let [u (clamp01 t)]
    (cond
      (<= u 0.0) 0.0
      (>= u 1.0) 1.0
      :else (- 1.0 (* (Math/exp (* (- damping) u)) (Math/cos (* angular-freq u)))))))

(defn frame->seconds
  "Converts integer frame index to seconds at integer fps."
  [frame fps]
  (if (<= fps 0) 0.0 (/ (double frame) (double fps))))

(defn seconds->frame
  "Converts elapsed seconds to nearest integer frame index at integer fps."
  [seconds fps]
  (if (or (<= seconds 0.0) (<= fps 0)) 0 (long (Math/round (* seconds fps)))))

(defn format-timecode
  "Formats frame index as non-drop-frame HH:MM:SS:FF."
  [frame fps]
  (if (<= fps 0)
    "00:00:00:00"
    (let [ff (mod frame fps)
          total-secs (quot frame fps)
          ss (mod total-secs 60)
          mm (mod (quot total-secs 60) 60)
          hh (quot total-secs 3600)]
      (format "%02d:%02d:%02d:%02d" hh mm ss ff))))
