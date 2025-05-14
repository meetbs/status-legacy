(ns status-im.contexts.browser.subs.core
  (:require [re-frame.core :as rf]))

(rf/reg-sub :browser/tab-ids
 (fn [db]
   (get db :browser/tab-ids)))

(rf/reg-sub :browser/tabs-by-id
 (fn [db]
   (get db :browser/tabs-by-id)))

(rf/reg-sub :browser/permissions
 (fn [db]
   (get db :browser/permissions)))

(rf/reg-sub :browser/focused-tab-id
 (fn [db]
   (let [default (-> db :browser/tab-ids first)]
     (get db :browser/focused-tab-id default))))

(rf/reg-sub :browser/focused-tab
 :<- [:browser/tabs-by-id]
 :<- [:browser/focused-tab-id]
 (fn [[tabs-by-id focused-tab-id]]
   (get tabs-by-id focused-tab-id)))

(rf/reg-sub :browser/focused-tab-idx
 :<- [:browser/focused-tab-id]
 :<- [:browser/tab-ids]
 (fn [[focused-id tab-ids]]
   (.indexOf tab-ids focused-id)))

(rf/reg-sub :browser/can-focus-next?
 :<- [:browser/focused-tab-idx]
 :<- [:browser/tab-ids]
 (fn [[focused-idx tab-ids]]
   (not= (inc focused-idx) (count tab-ids))))

(rf/reg-sub :browser/can-focus-prev?
 :<- [:browser/focused-tab-idx]
 (fn [focused-idx]
   (not (zero? focused-idx))))

(rf/reg-sub :browser/tab-by-id
 :<- [:browser/tabs-by-id]
 (fn [tabs-by-id [_ tab-id]]
   (get tabs-by-id tab-id)))

(rf/reg-sub :browser/tabs
 :<- [:browser/tab-ids]
 :<- [:browser/tabs-by-id]
 (fn [[tab-ids tabs-by-id]]
   (->> tab-ids
        (map (partial get tabs-by-id)))))

(rf/reg-sub :browser/tab-url
 (fn [[_ tab-id]]
   [(rf/subscribe [:browser/tab-by-id tab-id])])
 (fn [[tab-data]]
   (:url tab-data)))

(rf/reg-sub :browser/tab-metadata
 (fn [[_ tab-id]]
   [(rf/subscribe [:browser/tab-by-id tab-id])])
 (fn [[tab-data]]
   (:metadata tab-data)))

(rf/reg-sub :browser/tab-title
 (fn [[_ tab-id]]
   [(rf/subscribe [:browser/tab-by-id tab-id])])
 (fn [[tab-data]]
   (let [title (-> tab-data :metadata :page-title)
         url   (-> tab-data :url)]
     (or title url))))
