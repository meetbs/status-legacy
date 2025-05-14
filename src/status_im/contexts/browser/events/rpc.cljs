(ns status-im.contexts.browser.events.rpc
  (:require [re-frame.core :as rf]
            [status-im.contexts.browser.components.approve-bottom-sheet :as approve-bottom-sheet]
            [status-im.contexts.browser.db :as browser.db]
            [status-im.contexts.browser.rpc-errors :as rpc-errors]
            [status-im.contexts.browser.rpc-params :as rpc-params]
            [status-im.contexts.wallet.account.db :as account.db]
            [status-im.contexts.wallet.networks.db :as networks.db]
            [taoensso.timbre :as log]
            [utils.hex :as hex]))

(rf/reg-event-fx :browser.rpc/show-approve-modal
 (fn [_ [tab-id event]]
   {:fx [[:dispatch
          [:show-bottom-sheet
           {:hide-handle?              true
            :drag-content?             false
            :hide-on-background-press? false
            :content                   (fn []
                                         [approve-bottom-sheet/view
                                          {:tab-id tab-id
                                           :event  event}])}]]]}))

(rf/reg-event-fx :browser.rpc/on-event
 (fn [{:keys [db]} [tab-id event]]
   (let [current-queue (get db :browser/rpc-queue [])
         rpc-event     (:data event)
         new-queue     (conj current-queue
                             {:tab-id tab-id
                              :event  rpc-event})]
     (log/info (str "Browser RPC " (-> rpc-event :method) " for " (browser.db/get-tab-url db tab-id)))
     (log/info (str "Queue size: " (count current-queue)))
     {:db (assoc db :browser/rpc-queue new-queue)
      :fx [(when (empty? current-queue)
             [:dispatch [:browser.rpc/show-approve-modal tab-id rpc-event]])]})))

(rf/reg-event-fx :browser.rpc/call-next-in-queue
 (fn [{:keys [db]}]
   (let [current-queue          (get db :browser/rpc-queue [])
         remaining-queue        (-> current-queue rest vec)
         {:keys [tab-id event]} (first remaining-queue)]
     {:db (assoc db :browser/rpc-queue remaining-queue)
      :fx [(when event
             [:dispatch [:browser.rpc/show-approve-modal tab-id event]])]})))

(rf/reg-event-fx :browser.rpc/handle-rpc
 (fn [_ [tab-id rpc-event]]
   (let [rpc-method (:method rpc-event)]
     {:fx [(condp = rpc-method
             "eth_requestAccounts"
             [:dispatch [:browser.rpc/accounts tab-id rpc-event]]

             "eth_accounts"
             [:dispatch [:browser.rpc/accounts tab-id rpc-event]]

             "wallet_requestPermissions"
             [:dispatch [:browser.rpc/request-permissions tab-id rpc-event]]

             "wallet_switchEthereumChain"
             [:dispatch [:browser.rpc/switch-eth-chain tab-id rpc-event]]

             "eth_chainId"
             [:dispatch [:browser.rpc/chain-id tab-id rpc-event]]

             (do
               (log/error "Unhandled rpc method" rpc-method)
               [:dispatch
                [:browser.rpc/send-error tab-id rpc-event :rpc.error/method-not-available]]))]})))

(rf/reg-event-fx :browser.rpc/send
 (fn [{:keys [db]} [tab-id rpc-event message]]
   (let [rpc-id      (:id rpc-event)
         webview-ref (get-in db [:browser/tabs-by-id tab-id :ref])]
     {:fx [[:fx.browser/send-message
            [webview-ref
             {:id      rpc-id
              :jsonrpc "2.0"
              :type    "rpcResponse"
              :result  message}]]
           [:dispatch [:browser.rpc/call-next-in-queue]]]})))

(rf/reg-event-fx :browser.rpc/send-error
 (fn [{:keys [db]} [tab-id rpc-event error]]
   (let [rpc-id      (:id rpc-event)
         webview-ref (get-in db [:browser/tabs-by-id tab-id :ref])]
     {:fx [[:fx.browser/send-message
            [webview-ref
             {:id      rpc-id
              :jsonrpc "2.0"
              :type    "rpcResponse"
              :error   (rpc-errors/get-error error)}]]
           [:dispatch [:browser.rpc/call-next-in-queue]]]})))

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
   (let [;;permissions (-> rpc-event :params first)
         tab-url (browser.db/get-tab-url db tab-id)]
     {:fx [[:dispatch
            [:browser.rpc/send tab-id rpc-event
             [{:parentCapability "eth_accounts"
               :caveats          [{:type  "restrictReturnedAccounts"
                                   :value (account.db/get-accounts-addresses db)}]
               :invoker          tab-url}]]]]})))
