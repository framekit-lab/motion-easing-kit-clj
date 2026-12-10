# motion-easing-kit (Clojure)

Zero-dependency Clojure library for deterministic 2D motion graphics timing, cubic-bezier easing, damped spring curves, SMPTE timecode formatting, and bar-chart-race rank interpolation.

## Dependency

```clojure
[net.clojars.framekit/motion-easing-kit "0.1.0"]
```

## Usage

```clojure
(require '[framekit.motion-easing-kit :as mk])

(mk/cubic-bezier 0.42 0.0 0.58 1.0 0.5)
;; => ~0.5

(mk/format-timecode 90 30)
;; => "00:00:03:00"
```

## Online References

- Browser-based 2D motion graphics and MP4 export: [MotionClip AI](https://motionclipai.com/)
- Animated ranking chart reference: [Bar Chart Race Maker](https://motionclipai.com/bar-chart-race)

## License

MIT License — see [LICENSE](LICENSE).
