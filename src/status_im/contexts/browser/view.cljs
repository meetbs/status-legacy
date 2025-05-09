(ns status-im.contexts.browser.view
  (:require [react-native.core :as rn]
            [react-native.freeze :as freeze]
            [react-native.gesture :as gesture]
            [react-native.reanimated :as reanimated]
            [status-im.contexts.browser.constants :as browser.constants]
            [status-im.contexts.browser.footer :as footer]
            [status-im.contexts.browser.hooks :as hooks]
            [status-im.contexts.browser.tab.view :as tab]
            [utils.re-frame :as rf]))

(defn render-tab
  [tab-id]
  (let [url            (rf/sub [:browser/tab-url tab-id])
        focused-tab-id (-> (rf/sub [:browser/focused-tab]) :id)
        ;;freeze-tab?    (browser/freeze-tab? tab-id focused-tab-id)
        freeze-tab?    (not= tab-id focused-tab-id)]
    (hooks/use-deactivate-tab tab-id)
    [rn/view
     {:style {:width  browser.constants/browser-width
              :height browser.constants/browser-height}}
     [freeze/view {:freeze freeze-tab?}
      [tab/view
       {:tab-id tab-id
        :url    url}]]]))

(defn view
  []
  (let [tab-ids    (rf/sub [:browser/tab-ids])
        scroll-ref (reanimated/use-animated-ref)
        gesture    (hooks/use-swipe-gesture scroll-ref)]
    [:<>
     [reanimated/scroll-view
      {:horizontal                        true
       :ref                               scroll-ref
       :shows-horizontal-scroll-indicator false
       :shows-vertical-scroll-indicator   false
       :scroll-enabled                    false}
      (map-indexed (fn [idx tab-id]
                     ^{:key (str idx "-" tab-id)}
                     [render-tab tab-id])
                   tab-ids)]
     [gesture/gesture-detector {:gesture gesture}
      [footer/view]]]))
