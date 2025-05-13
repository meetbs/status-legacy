(ns status-im.contexts.browser.constants
  (:require [react-native.core :as rn]))

(def browser-width (-> (rn/get-window) :width))
(def browser-height "100%")
