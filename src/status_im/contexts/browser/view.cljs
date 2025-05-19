(ns status-im.contexts.browser.view
  (:require [quo.context :as quo.context]
            [quo.foundations.colors :as colors]
            [react-native.core :as rn]
            [react-native.freeze :as freeze]
            [react-native.gesture :as gesture]
            [react-native.reanimated :as reanimated]
            [react-native.safe-area :as safe-area]
            [status-im.contexts.browser.components.footer :as footer]
            [status-im.contexts.browser.components.webview-tab :as webview-tab]
            [status-im.contexts.browser.constants :as browser.constants]
            [status-im.contexts.browser.core :as browser]
            [status-im.contexts.browser.hooks :as hooks]
            [status-im.contexts.browser.native-dapps :as native-dapps]
            [utils.re-frame :as rf]))

(defn interpolate-x-position
  [x-value tab-idx output-values]
  (let [x-tab      (browser/tab-position tab-idx)
        x-tab-prev (browser/tab-position (dec tab-idx))
        x-tab-next (browser/tab-position (inc tab-idx))]
    (reanimated/interpolate x-value
                            [x-tab-prev x-tab x-tab-next]
                            output-values
                            {:extrapolateLeft  "clamp"
                             :extrapolateRight "clamp"})))

(defn tab-container
  [{:keys [idx x-translation-value]} & children]
  (let [theme             (quo.context/use-theme)
        scale-down-amount 0.9]
    (into [reanimated/view
           {:style
            [{:transform [{:scale (interpolate-x-position x-translation-value
                                                          idx
                                                          [scale-down-amount 1
                                                           scale-down-amount])}]}
             {:width            browser.constants/browser-width
              :transform-origin :bottom
              :border-radius    20
              :overflow         :hidden
              :background-color (colors/theme-colors colors/white colors/neutral-95 theme)
              :height           browser.constants/browser-height}]}]
          children)))

(defn render-tab
  [tab-id idx x-translation-value]
  (let [url             (rf/sub [:browser/tab-url tab-id])
        tab-type        (rf/sub [:browser/tab-type tab-id])
        focused-tab-idx (rf/sub [:browser/focused-tab-idx])
        freeze-tab?     (browser/freeze-tab? idx focused-tab-idx)
        ;;freeze-tab?     (not= idx focused-tab-idx)
       ]
    [tab-container
     {:idx                 idx
      :x-translation-value x-translation-value}
     [freeze/view {:freeze freeze-tab?}
      (if (= :tab/native tab-type)
        [rn/view
         {:style {:margin-top (- 10 safe-area/top)
                  :z-index    5
                  :flex       1}}
         (get native-dapps/views url)]
        [webview-tab/view
         {:tab-id tab-id
          :url    url}])]]))

(defn view
  []
  (let [tab-ids                               (rf/sub [:browser/tab-ids])
        scroll-ref                            (reanimated/use-animated-ref)
        {:keys [gesture x-translation-value]} (hooks/use-swipe-gesture scroll-ref)]
    [:<>
     [reanimated/scroll-view
      {:horizontal                        true
       :ref                               scroll-ref
       :content-container-style           {:background-color colors/neutral-100
                                           :padding-top      safe-area/top}
       :shows-horizontal-scroll-indicator false
       :shows-vertical-scroll-indicator   false
       :scroll-enabled                    false}
      (map-indexed (fn [idx tab-id]
                     ^{:key (str idx "-" tab-id)}
                     [render-tab tab-id idx x-translation-value])
                   tab-ids)]

     [gesture/gesture-detector {:gesture gesture}
      [footer/view]]]))

(comment
  (rf/dispatch [:browser/add-tab "wallet.status" :tab/native]))
