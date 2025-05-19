(ns status-im.contexts.browser.view
  (:require [quo.context :as quo.context]
            [quo.foundations.colors :as colors]
            [react-native.core :as rn]
            [react-native.freeze :as freeze]
            [react-native.gesture :as gesture]
            [react-native.reanimated :as reanimated]
            [status-im.contexts.browser.components.footer :as footer]
            [status-im.contexts.browser.components.webview-tab :as webview-tab]
            [status-im.contexts.browser.constants :as browser.constants]
            [status-im.contexts.browser.core :as browser]
            [status-im.contexts.browser.hooks :as hooks]
            [status-im.contexts.browser.native-dapps :as native-dapps]
            [utils.re-frame :as rf]))

(defn render-tab
  [tab-id idx]
  (let [theme           (quo.context/use-theme)
        url             (rf/sub [:browser/tab-url tab-id])
        tab-type        (rf/sub [:browser/tab-type tab-id])
        focused-tab-idx (rf/sub [:browser/focused-tab-idx])
        freeze-tab?     (browser/freeze-tab? idx focused-tab-idx)
        ;;freeze-tab?     (not= idx focused-tab-idx)
       ]
    [rn/view
     {:style {:width                      browser.constants/browser-width
              :border-bottom-left-radius  20
              :border-bottom-right-radius 20
              :background-color           (colors/theme-colors colors/white colors/neutral-95 theme)
              :height                     browser.constants/browser-height}}
     [freeze/view {:freeze freeze-tab?}
      (if (= :tab/native tab-type)
        (get native-dapps/views url)
        [webview-tab/view
         {:tab-id tab-id
          :url    url}])]]))

(defn view
  []
  (let [tab-ids    (rf/sub [:browser/tab-ids])
        scroll-ref (reanimated/use-animated-ref)
        gesture    (hooks/use-swipe-gesture scroll-ref)]
    [:<>
     [reanimated/scroll-view
      {:horizontal                        true
       :ref                               scroll-ref
       :content-container-style           {:background-color colors/neutral-100}
       :shows-horizontal-scroll-indicator false
       :shows-vertical-scroll-indicator   false
       :scroll-enabled                    false}
      (map-indexed (fn [idx tab-id]
                     ^{:key (str idx "-" tab-id)}
                     [render-tab tab-id idx])
                   tab-ids)]

     [gesture/gesture-detector {:gesture gesture}
      [footer/view]]]))

(comment
  (rf/dispatch [:browser/add-tab "wallet.status" :tab/native]))
