(ns status-im.contexts.browser.events
  (:require [cljs.pprint :as pprint]
            [re-frame.core :as rf]
            [status-im.contexts.browser.db :as browser.db]
            [status-im.contexts.browser.messages :as messages]))

(rf/reg-event-fx :browser/set-tab-ref
 (fn [{:keys [db]} [tab-id ref]]
   {:db (assoc-in db [:browser/tabs-by-id tab-id :ref] ref)}))

(rf/reg-event-fx :browser/add-tab
 (fn [{:keys [db]} [url]]
   (let [tab-id (random-uuid)]
     {:db (-> db
              (assoc-in [:browser/tabs-by-id tab-id]
                        {:url url
                         :id  tab-id})
              (update :browser/tab-ids conj tab-id))})))

(rf/reg-event-fx :browser/focus-tab-by-idx
 (fn [{:keys [db]} [tab-idx]]
   (let [tab-id (browser.db/tab-id-by-index db tab-idx)]
     {:fx [[:dispatch [:browser/focus-tab tab-id]]]})))

(rf/reg-event-fx :browser/focus-tab
 (fn [{:keys [db]} [tab-id]]
   (let [tab-ids       (get db :browser/tab-ids)
         valid-tab-id? (-> tab-ids set (contains? tab-id))]
     (when valid-tab-id?
       {:db (assoc db :browser/focused-tab-id tab-id)}))))

(rf/reg-event-fx :browser/init
 (fn [{:keys [db]}]
   {:db (-> db
            (assoc :browser/tabs-by-id {}
                   :browser/tab-ids    []))
    :fx [[:dispatch [:browser/add-tab "https://app.uniswap.org"]]
         [:dispatch [:browser/add-tab "https://app.1inch.io"]]
         [:dispatch [:browser/add-tab "https://vibor.it"]]
         [:dispatch [:browser/focus-tab 0]]]}))

(rf/reg-event-fx :browser/on-message
 (fn [{:keys [_]} [tab-id js-event]]
   (let [event       (messages/parse-native-event js-event)
         event-topic (messages/event-topic event)]
     (pprint/pprint event)
     {:fx [(condp = event-topic
             "website-metadata" [:dispatch [:browser/on-website-metadata tab-id event]])
          ]})))

(rf/reg-event-fx :browser/on-website-metadata
 (fn [{:keys [db]} [tab-id event]]
   (let [metadata (messages/get-website-metadata event)]
     {:db (assoc-in db [:browser/tabs-by-id tab-id :metadata] metadata)})))
