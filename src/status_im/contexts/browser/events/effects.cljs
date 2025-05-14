(ns status-im.contexts.browser.events.effects
  (:require [cljs.pprint :as pprint]
            [re-frame.core :as rf]
            [react-native.webview :as webview]))

(rf/reg-fx :fx.browser/send-message
 (fn [[webview-ref message]]
   (println :send-response)
   (pprint/pprint message)
   (webview/post-message webview-ref message)))

