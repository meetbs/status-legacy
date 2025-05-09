(ns status-im.contexts.browser.constants
  (:require [react-native.core :as rn]
            [status-im.contexts.shell.utils :as shell.utils]))

(def browser-width (-> (rn/get-window) :width))
(def browser-height (-> (rn/get-window) :height (- (shell.utils/bottom-tabs-container-height) 80)))
