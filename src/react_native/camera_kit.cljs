(ns react-native.camera-kit
  (:require
    ["react-native-camera-kit" :refer (Camera CameraType)]
    [oops.core :as oops]
    [react-native-vision-camera :as vision-camera]
    [reagent.core :as reagent]
    [taoensso.timbre :as log]))

(def camera (reagent/adapt-react-class Camera))

(def camera-type-front (.-Front CameraType))
(def camera-type-back (.-Back CameraType))

(defn capture
  [^js camera-ref on-success]
  (-> (.capture camera-ref)
      (.then #(on-success (oops/oget % :uri)))
      (.catch #(log/warn "couldn't capture photo" {:error %}))))


;; NEW

(def camera-2 (reagent/adapt-react-class vision-camera/Camera))

(def use-code-scanner vision-camera/useCodeScanner)
(def use-camera-device vision-camera/useCameraDevice)

