(ns status-im.contexts.browser.db)

(defn tab-ids
  [db]
  (get db :browser/tab-ids))

(defn tabs-by-id
  [db]
  (get db :browser/tabs-by-id))

(defn tab-id-by-index
  [db idx]
  (-> db tab-ids (nth idx)))
