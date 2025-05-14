(ns status-im.contexts.browser.components.approve-bottom-sheet
  (:require [quo.core :as quo]
            [react-native.core :as rn]
            [react-native.fast-image :as fast-image]
            [utils.re-frame :as rf]))

(defn on-approve
  [request]
  (rf/dispatch [:browser.rpc/approve-request-accounts request])
  (rf/dispatch [:hide-bottom-sheet]))

(defn on-reject
  [request]
  (rf/dispatch [:browser.rpc/reject-request-accounts request])
  (rf/dispatch [:hide-bottom-sheet]))

(defn view
  [{:keys [request]}]
  (let [{:keys [icon-url name]} request]
    [rn/view {:style {:padding-top 20}}
     [rn/view
      {:style {:padding-horizontal 20
               :flex-direction     :row
               :margin-bottom      12}}
      [fast-image/fast-image
       {:source icon-url
        :style  {:width 20 :height 20 :border-radius 8 :margin-right 8}}]
      [quo/text
       {:style  {:margin-bottom 12}
        :weight :bold
        :size   :heading-2} (str name " requests accounts permission")]]
     [quo/bottom-actions
      {:actions          :two-actions
       :button-one-label "Approve"
       :button-one-props {:on-press #(on-approve request)}
       :button-two-label "Reject"
       :button-two-props {:on-press #(on-reject request)}}]]))
