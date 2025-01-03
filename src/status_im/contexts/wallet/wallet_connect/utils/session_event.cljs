(ns status-im.contexts.wallet.wallet-connect.utils.session-event
  (:require [utils.datetime :as datetime]))

(defn expired?
  [event]
  (some-> event
          :params
          :request
          :expiryTimestamp
          datetime/timestamp-expired?))
