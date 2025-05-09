(ns react-native.webview
  (:require
    ["react-native-webview" :default rn-webview]
    [reagent.core :as reagent]))

(def view (reagent/adapt-react-class rn-webview))
