(ns status-im.contexts.browser.tab.events
  (:require [re-frame.core :as rf]))

(rf/reg-event-fx :browser.tab/set-tab-ref
 (fn [{:keys [db]} [tab-id ref]]
   {:db (assoc-in db [:browser/tabs-by-id tab-id :ref] ref)}))

(rf/reg-event-fx :browser.tab/add
 (fn [{:keys [db]} [url]]
   (let [tab-id (-> db :browser/tab-ids last inc)]
     {:db (-> db
              (assoc-in [:browser/tabs-by-id tab-id] {:url url})
              (update :browser/tab-ids conj tab-id))})))
