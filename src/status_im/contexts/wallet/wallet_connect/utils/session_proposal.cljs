(ns status-im.contexts.wallet.wallet-connect.utils.session-proposal
  (:require [utils.datetime :as datetime]))

(defn expired?
  [proposal]
  (some-> proposal
          :params
          :expiryTimestamp
          datetime/timestamp-expired?))
