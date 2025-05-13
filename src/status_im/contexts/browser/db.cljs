(ns status-im.contexts.browser.db)

(defn get-tab-ids
  [db]
  (get db :browser/tab-ids))

(defn get-tabs-by-id
  [db]
  (get db :browser/tabs-by-id))

(defn get-dapps
  [db]
  (get db :browser/dapps))

(defn get-dapp-by-id
  [db dapp-id]
  (-> db get-dapps (get dapp-id)))

(defn get-tab-id-by-index
  [db idx]
  (-> db get-tab-ids (nth idx)))

(defn get-tab
  [db tab-id]
  (-> db get-tabs-by-id (get tab-id)))

(defn get-tab-url
  [db tab-id]
  (-> db (get-tab tab-id) :url))

(defn get-dapp-id
  [db tab-id]
  (-> db (get-tab tab-id) :dapp-id))

(defn get-tab-dapp
  [db tab-id]
  (->> (get-dapp-id db tab-id)
       (get-dapp-by-id db)))
