(ns status-im.contexts.browser.tab.subs
  (:require [re-frame.core :as rf]))

(rf/reg-sub :browser/tab-ids
 (fn [db]
   (get db :browser/tab-ids)))

(rf/reg-sub :browser/tabs-by-id
 (fn [db]
   (get db :browser/tabs-by-id)))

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
 (fn [[tab]]
   (:url tab)))
