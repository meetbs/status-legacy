(ns status-im.contexts.browser.footer
  (:require [react-native.fast-image :as fast-image]
            [react-native.reanimated :as reanimated]
            [status-im.contexts.browser.constants :as browser.constants]
            [utils.re-frame :as rf]))

(defn view
  []
  (let [tab-id   (rf/sub [:browser/focused-tab-id])
        metadata (rf/sub [:browser/tab-metadata tab-id])]
    [reanimated/view
     {:style {:width           browser.constants/browser-width
              :align-items     :center
              :justify-content :center
              :height          80}}
     [fast-image/fast-image
      {:source (:logo-url metadata)
       :style  {:width 44 :height 44 :border-radius 12}}]]))
