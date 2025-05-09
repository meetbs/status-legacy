(ns react-native.webview
  (:require
    ["react-native-webview" :default rn-webview]
    [reagent.core :as reagent]))

(def view (reagent/adapt-react-class rn-webview))

;; TODO: doesn't exist pretty sure, remove
(defn set-active
  [webview-ref active?]
  (some-> ^js webview-ref
          (.setActive active?)))

(defn go-back
  [webview-ref]
  (some-> ^js webview-ref
          (.goBack)))

(defn go-forward
  [webview-ref]
  (some-> ^js webview-ref
          (.goForward)))

(defn inject-js
  [webview-ref js-script]
  (some-> ^js webview-ref
          (.injectJavaScript js-script)))
