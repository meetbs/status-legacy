(ns status-im.contexts.wallet.wallet-connect.utils.proposal
  (:require [status-im.contexts.wallet.wallet-connect.utils.dapp :as dapp-utils]
            [utils.datetime :as datetime]))

(defn expired?
  [proposal]
  (some-> proposal
          :params
          :expiryTimestamp
          datetime/timestamp-expired?))

(defn dapp-metadata
  [proposal]
  (let [metadata (get-in proposal [:params :proposer :metadata])
        origin   (get-in proposal [:verifyContext :verified :origin])]
    (or metadata {:url origin})))

(defn dapp-name
  [proposal]
  (let [{:keys [name url]} (-> proposal dapp-metadata)]
    (dapp-utils/compute-name name url)))

(defn dapp-icon
  [proposal]
  (let [{:keys [icons url]} (-> proposal dapp-metadata)
        icon                (first icons)]
    (dapp-utils/compute-icon icon url)))

(defn dapp-url
  [proposal]
  (-> proposal dapp-metadata :url))
