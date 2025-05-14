(ns status-im.contexts.browser.components.approve-bottom-sheet
  (:require [quo.core :as quo]
            [react-native.core :as rn]
            [status-im.common.raw-data-block.view :as data-block]
            [utils.re-frame :as rf]
            [utils.transforms :as transforms]))

(defn on-approve
  [tab-id event]
  (rf/dispatch [:browser.rpc/handle-rpc tab-id event])
  (rf/dispatch [:hide-bottom-sheet]))

(defn on-reject
  [tab-id event]
  (rf/dispatch [:browser.rpc/send-error tab-id event
                :rpc.error/user-rejected])
  (rf/dispatch [:hide-bottom-sheet]))

(defn view
  [{:keys [tab-id event]}]
  (let [tab-title (rf/sub [:browser/tab-title tab-id])]
    [rn/view {:style {:padding-top 20}}
     [rn/view
      {:style {:padding-horizontal 20
               :margin-bottom      12}}
      [quo/text
       {:style  {:margin-bottom 12}
        :weight :bold
        :size   :heading-2} (str tab-title "  requests:")]
      [data-block/view (transforms/clj->pretty-json event 2)]]
     [quo/bottom-actions
      {:actions          :two-actions
       :button-one-label "Approve"
       :button-one-props {:on-press #(on-approve tab-id event)}
       :button-two-label "Reject"
       :button-two-props {:on-press #(on-reject tab-id event)}}]]))
