(ns status-im.contexts.wallet.wallet-connect.utils.request
  (:require
    [status-im.constants :as constants]
    [utils.datetime :as datetime]))

(defn expired?
  [event]
  (some-> event
          :params
          :request
          :expiryTimestamp
          datetime/timestamp-expired?))

(defn method
  [event]
  (get-in event [:params :request :method]))

(defn screen
  [event]
  (let [method-to-screen
        {constants/wallet-connect-personal-sign-method        :screen/wallet-connect.sign-message
         constants/wallet-connect-eth-sign-typed-method       :screen/wallet-connect.sign-message
         constants/wallet-connect-eth-sign-method             :screen/wallet-connect.sign-message
         constants/wallet-connect-eth-sign-typed-v4-method    :screen/wallet-connect.sign-message
         constants/wallet-connect-eth-send-transaction-method :screen/wallet-connect.send-transaction
         constants/wallet-connect-eth-sign-transaction-method :screen/wallet-connect.sign-transaction}]
    (-> event method method-to-screen)))

(defn params
  [event]
  (get-in event [:params :request :params]))
