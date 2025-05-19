(ns status-im.contexts.browser.components.footer
  (:require [quo.core :as quo]
            [quo.foundations.colors :as colors]
            [react-native.core :as rn]
            [react-native.fast-image :as fast-image]
            [react-native.reanimated :as reanimated]
            [status-im.contexts.browser.constants :as browser.constants]
            [status-im.contexts.profile.utils :as profile.utils]
            [utils.re-frame :as rf]))

(def icon-size 32)

(defn dapp-bar
  []
  (let [tab-id   (rf/sub [:browser/focused-tab-id])
        tab-type (rf/sub [:browser/tab-type tab-id])
        dapp     (rf/sub [:browser/dapp-for-tab tab-id])]
    [rn/view
     {:style {:padding            8
              :background-color   colors/neutral-30
              :flex-direction     :row
              :border-radius      20
              :height             44
              :margin-horizontal  12
              :padding-horizontal 8
              :flex               1
              :align-items        :center
              :justify-content    :space-between}}
     [rn/view
      (if (= :tab/native tab-type)
        ;; TODO: remove `when`
        (when (:icon dapp)
          [rn/view
           {:style {:background-color colors/neutral-80
                    :padding          4
                    :border-radius    20
                    :overflow         :hidden}}
           [rn/view {:style {:transform [{:scale 0.8}]}}
            [quo/icon (:icon dapp)
             {:size 24}]]])
        [fast-image/fast-image
         {:source (:logo-url dapp)
          :style  {:width icon-size :height icon-size :border-radius 20}}])]
     [rn/view
      {:style {:padding-horizontal 2
               :flex               1
               :align-items        :center
               :justify-content    :center}}
      [quo/text
       {:size            :paragraph-1
        :number-of-lines 1
        :weight          :bold
        :style           {:color colors/neutral-100}}
       (:title dapp)]]
     [rn/view
      {:style
       {:width           24
        :height          24
        :align-items     :center
        :justify-content :center}}
      [rn/view {:style {:transform [{:scale 1}]}}
       [quo/icon :i/info
        {:size 20 :color colors/neutral-80}]]]]))

(defn profile-btn
  []
  (let [{:keys [public-key] :as profile} (rf/sub [:profile/profile-with-image])
        online?                          (rf/sub [:visibility-status-updates/online?
                                                  public-key])
        customization-color              (rf/sub [:profile/customization-color])
        avatar-props                     {:online?         online?
                                          :full-name       (profile.utils/displayed-name profile)
                                          :profile-picture (profile.utils/photo profile)}
        on-press                         #(rf/dispatch [:open-modal :screen/settings])]
    [rn/pressable
     {:on-press            on-press
      :style               {:transform        [{:scale 1.3}]
                            :padding          2
                            :background-color colors/neutral-80
                            :border-radius    40}
      :accessibility-label :open-profile}
     [quo/user-avatar
      (merge {:status-indicator?   true
              :customization-color customization-color
              :size                :small}
             avatar-props)]]))

(defn on-tabs-press
  [browser-mode]
  (condp = browser-mode
    :browser-mode/browser (rf/dispatch [:browser/show-tabs])
    :browser-mode/tabs    (rf/dispatch [:browser/show-browser])
    nil))

(defn tabs-btn-icon
  [browser-mode]
  (condp = browser-mode
    :browser-mode/tabs    :i/browser
    :browser-mode/browser :i/tabs
    :i/tabs))

(defn tabs-btn
  []
  (let [tab-id       (rf/sub [:browser/focused-tab-id])
        browser-mode (rf/sub [:browser/mode tab-id])]
    [rn/pressable
     {:style    {:flex            1
                 :align-items     :center
                 :justify-content :center}
      :on-press #(on-tabs-press browser-mode)}
     [rn/view {:style {:transform [{:scale 1.2}]}}
      [quo/icon (tabs-btn-icon browser-mode) {:size 20 :color colors/white}]]]))

(defn view
  []
  [reanimated/view
   {:style {:width              browser.constants/browser-width
            :background-color   colors/neutral-100
            :align-items        :center
            :justify-content    :space-between
            :flex-direction     :row
            :padding-horizontal 20
            :height             browser.constants/footer-height}}
   [rn/view
    {:style {:align-items     :center
             :justify-content :center
             :margin-right    12}}
    [profile-btn]]
   [dapp-bar]
   [rn/view
    {:style {:width            44
             :height           44
             :margin-left      8
             :background-color colors/neutral-80
             :border-radius    12}}
    [tabs-btn]]])
