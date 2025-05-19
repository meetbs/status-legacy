(ns status-im.contexts.browser.view
  (:require [quo.context :as quo.context]
            [quo.core :as quo]
            [quo.foundations.colors :as colors]
            [react-native.core :as rn]
            [react-native.fast-image :as fast-image]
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
        scale-down-amount 0.95]
    (into [reanimated/view
           {:style
            [{:transform [{:scale (interpolate-x-position x-translation-value
                                                          idx
                                                          [scale-down-amount 1 scale-down-amount])}]}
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

(def preview-width
  (/ (- browser.constants/browser-width (* 3 20)) 2))

(def preview-height (* preview-width 1.2))

(defn on-press-preview
  [tab-id]
  (rf/dispatch [:browser/show-browser])
  (rf/dispatch [:browser/focus-tab tab-id]))

(defn tab-preview
  [tab-id idx]
  (let [tab  (rf/sub [:browser/tab-by-id tab-id])
        dapp (rf/sub [:browser/dapp-for-tab tab-id])]
    [rn/pressable
     {:on-press #(on-press-preview tab-id)
      :style    {:align-items      :center
                 :justify-content  :center
                 :background-color colors/neutral-80
                 :border-radius    12
                 :width            preview-width
                 :height           preview-height}}
     [rn/view
      (if (= :tab/native (:type tab))
        ;; TODO: remove `when`
        (when (:icon dapp)
          [rn/view
           {:style {:background-color colors/neutral-20
                    :padding          4
                    :border-radius    20
                    :overflow         :hidden}}
           [rn/view {:style {:transform [{:scale 0.8}]}}
            [quo/icon (:icon dapp)
             {:size 24 :color colors/neutral-80}]]])
        [fast-image/fast-image
         {:source (:logo-url dapp)
          :style  {:width 32 :height 32 :border-radius 20}}])]]))

(defn tabs-mode
  []
  (let [tab-ids (rf/sub [:browser/tab-ids])]
    [rn/scroll-view
     {:shows-horizontal-scroll-indicator false
      :shows-vertical-scroll-indicator   false
      :content-container-style           {:padding-horizontal 20
                                          :padding-vertical   20
                                          :flex-direction     :row
                                          :flex-wrap          :wrap
                                          :gap                20}}
     (map-indexed (fn [idx tab-id]
                    ^{:key (str idx "-" tab-id)}
                    [tab-preview tab-id idx])
                  tab-ids)]))

(defn use-hide
  [show?]
  (let [opacity-value (reanimated/use-shared-value (if show? 1 0))
        scale-value   (reanimated/use-shared-value (if show? 1 0.8))]
    (rn/use-effect
     (fn []
       (if show?
         (do (reanimated/animate-shared-value-with-timing opacity-value 1 200 :easing2)
             (reanimated/animate-shared-value-with-timing scale-value 1 200 :easing2))
         (do (reanimated/animate-shared-value-with-timing opacity-value 0 200 :easing2)
             (reanimated/animate-shared-value-with-timing scale-value 0.8 200 :easing2))))
     [show?])
    {:opacity          opacity-value
     :transform-origin :top
     :transform        [{:scale scale-value}]}))

(defn view
  []
  (let [tab-ids                                    (rf/sub [:browser/tab-ids])
        browser-mode                               (rf/sub [:browser/mode])
        browser-style                              (use-hide (= browser-mode :browser-mode/browser))
        tabs-style                                 (use-hide (= browser-mode :browser-mode/tabs))
        scroll-ref                                 (reanimated/use-animated-ref)
        {:keys [gesture-prop x-translation-value]} (hooks/use-swipe-gesture scroll-ref)]
    [rn/view
     {:background-color colors/neutral-100
      :padding-top      safe-area/top
      :flex             1}
     [reanimated/view
      {:style [browser-style
               {:flex 1}]}
      [reanimated/scroll-view
       {:horizontal                        true
        :ref                               scroll-ref
        :shows-horizontal-scroll-indicator false
        :shows-vertical-scroll-indicator   false
        :scroll-enabled                    false}
       (map-indexed (fn [idx tab-id]
                      ^{:key (str idx "-" tab-id)}
                      [render-tab tab-id idx x-translation-value])
                    tab-ids)]]

     (when (= :browser-mode/tabs browser-mode)
       [reanimated/view
        {:style [tabs-style
                 {:position :absolute
                  :top      safe-area/top
                  :left     0
                  :right    0
                  :bottom   (+ browser.constants/footer-height safe-area/bottom)}]}
        [tabs-mode]])
     [gesture/gesture-detector {:gesture gesture-prop}
      [footer/view]]]))
