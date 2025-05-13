(ns status-im.contexts.browser.rpc-events
  (:require [cljs.pprint :as pprint]
            [re-frame.core :as rf]
            [status-im.contexts.browser.db :as browser.db]
            [status-im.contexts.browser.rpc-errors :as rpc-errors]
            [status-im.contexts.browser.rpc-params :as rpc-params]
            [status-im.contexts.wallet.account.db :as account.db]
            [status-im.contexts.wallet.networks.db :as networks.db]
            [taoensso.timbre :as log]
            [utils.hex :as hex]))

(rf/reg-event-fx :browser.rpc/on
 (fn [{:keys [db]} [tab-id event]]
   (let [rpc        (:data event)
         rpc-method (:method rpc)]
     (pprint/pprint rpc)
     {;;:db (update-in db [:browser/tabs-by-id tab-id :rpc-events] conj rpc)
      :fx [(condp = rpc-method
             "eth_requestAccounts"
             [:dispatch [:browser.rpc/accounts tab-id rpc]]

             "eth_accounts"
             [:dispatch [:browser.rpc/accounts tab-id rpc]]

             "wallet_requestPermissions"
             [:dispatch [:browser.rpc/request-permissions tab-id rpc]]

             "wallet_switchEthereumChain"
             [:dispatch [:browser.rpc/switch-eth-chain tab-id rpc]]

             "eth_chainId"
             [:dispatch [:browser.rpc/chain-id tab-id rpc]]

             (log/error "Unhandled rpc method" rpc-method))]})))

(rf/reg-event-fx :browser.rpc/send
 (fn [{:keys [db]} [tab-id rpc-event message]]
   (let [rpc-id      (:id rpc-event)
         webview-ref (get-in db [:browser/tabs-by-id tab-id :ref])]
     {:fx [[:fx.browser/send-message
            [webview-ref
             {:id      rpc-id
              :jsonrpc "2.0"
              :type    "rpcResponse"
              :result  message}]]]})))

(rf/reg-event-fx :browser.rpc/send-error
 (fn [{:keys [db]} [tab-id rpc-event error]]
   (let [rpc-id      (:id rpc-event)
         webview-ref (get-in db [:browser/tabs-by-id tab-id :ref])]
     {:fx [[:fx.browser/send-message
            [webview-ref
             {:id      rpc-id
              :jsonrpc "2.0"
              :type    "rpcResponse"
              :error   (rpc-errors/get-error error)}]]]})))

(rf/reg-event-fx :browser.rpc/accounts
 (fn [{:keys [db]} [tab-id rpc-event]]
   (let [accounts (account.db/get-accounts-addresses db)]
     {:fx [[:dispatch [:browser.rpc/send tab-id rpc-event accounts]]]})))

(rf/reg-event-fx :browser.rpc/switch-eth-chain
 (fn [{:keys [db]} [tab-id rpc-event]]
   (let [chain-ids          (networks.db/get-chain-ids db)
         requested-chain-id (rpc-params/switch-ethereum-chain rpc-event)
         chain-supported?   (contains? chain-ids requested-chain-id)
         dapp-id            (browser.db/get-dapp-id db tab-id)]
     (if chain-supported?
       {:fx [[:dispatch [:browser/update-dapp-chain-id dapp-id requested-chain-id]]
             [:dispatch [:browser.rpc/send tab-id rpc-event nil]]]}
       {:fx [[:dispatch
              [:browser.rpc/send-error tab-id rpc-event :rpc.error/unrecognized-chain-id]]]}))))

;; TODO: make a scheduler for rpc events
(rf/reg-event-fx :browser.rpc/chain-id
 (fn [{:keys [db]} [tab-id rpc-event]]
   (let [dapp     (browser.db/get-tab-dapp db tab-id)
         chain-id (-> dapp :chain-id hex/number-to-hex)]
     {:fx [[:dispatch [:browser.rpc/send tab-id rpc-event chain-id]]]})))

(rf/reg-event-fx :browser.rpc/request-permissions
 (fn [{:keys [db]} [tab-id rpc-event]]
   (let [permissions (-> rpc-event :params first)
         tab-url     (browser.db/get-tab-url db tab-id)]
     {:fx [[:dispatch
            [:browser.rpc/send tab-id rpc-event
             [{:parentCapability "eth_accounts"
               :caveats          [{:type  "restrictReturnedAccounts"
                                   :value (account.db/get-accounts-addresses db)}]
               :invoker          tab-url}]]]]})))
