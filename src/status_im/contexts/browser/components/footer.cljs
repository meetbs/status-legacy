(ns status-im.contexts.browser.components.footer
  (:require [quo.core :as quo]
            [quo.foundations.colors :as colors]
            [react-native.core :as rn]
            [react-native.fast-image :as fast-image]
            [react-native.reanimated :as reanimated]
            [status-im.contexts.browser.constants :as browser.constants]
            [utils.re-frame :as rf]))

(defn view
  []
  (let [tab-id   (rf/sub [:browser/focused-tab-id])
        tab-type (rf/sub [:browser/tab-type tab-id])
        title    (rf/sub [:browser/tab-title tab-id])
        dapp     (rf/sub [:browser/dapp-for-tab tab-id])]
    [reanimated/view
     {:style {:width              browser.constants/browser-width
              :background-color   colors/neutral-100
              :align-items        :center
              :justify-content    :space-between
              :flex-direction     :row
              :padding-horizontal 20
              :height             80}}
     [rn/view
      {:style {:width         44
               :height        44
               :border-radius 12}}]
     [rn/view
      {:style {:padding            8
               :background-color   colors/neutral-30
               :flex-direction     :row
               :border-radius      12
               :height             44
               :margin-horizontal  12
               :padding-horizontal 20
               :flex               1
               :align-items        :center
               :justify-content    :center}}
      (if (= :tab/native tab-type)
        ;; TODO: remove `when`
        (when (:icon dapp)
          [rn/view
           {:style {:background-color colors/neutral-80
                    :padding          2
                    :border-radius    8}}
           [quo/icon (:icon dapp)
            {:size 20}]])
        [fast-image/fast-image
         {:source (:logo-url dapp)
          :style  {:width 24 :height 24 :border-radius 8}}])
      [quo/text
       {:size            :paragraph-1
        :number-of-lines 1
        :weight          :bold
        :style           {:color       colors/neutral-100
                          :margin-left 12}} title]]
     [rn/view
      {:style {:width         44
               :height        44
               :border-radius 12}}]]))
