(ns status-im.contexts.wallet.send.transaction-confirmation.view
  (:require
    [quo.core :as quo]
    [quo.theme :as quo.theme]
    [react-native.core :as rn]
    [react-native.safe-area :as safe-area]
    [status-im.common.floating-button-page.view :as floating-button-page]
    [status-im.common.standard-authentication.core :as standard-auth]
    [status-im.contexts.wallet.send.transaction-confirmation.account-summary :as account-summary]
    [status-im.contexts.wallet.send.transaction-confirmation.style :as style]
    [status-im.contexts.wallet.send.transaction-confirmation.transaction-title :as transaction-title]
    [utils.i18n :as i18n]
    [utils.re-frame :as rf]
    [utils.security.core :as security]))

(defn- data-item
  [{:keys [title subtitle]}]
  [quo/data-item
   {:container-style style/detail-item
    :blur?           false
    :card?           false
    :status          :default
    :size            :small
    :title           title
    :subtitle        subtitle}])

(defn- transaction-details
  [{:keys [estimated-time-min max-fees to-network route
           transaction-type]}]
  (let [route-loaded?             (and route (seq route))
        loading-suggested-routes? (rf/sub [:wallet/wallet-send-loading-suggested-routes?])
        amount                    (rf/sub [:wallet/send-total-amount-formatted])]
    [rn/view
     {:style (style/details-container
              {:loading-suggested-routes? loading-suggested-routes?
               :route-loaded?             route-loaded?})}
     (cond
       loading-suggested-routes?
       [rn/activity-indicator {:style {:flex 1}}]
       route-loaded?
       [:<>
        [data-item
         {:title    (i18n/label :t/est-time)
          :subtitle (i18n/label :t/time-in-mins {:minutes (str estimated-time-min)})}]
        [data-item
         {:title    (i18n/label :t/max-fees)
          :subtitle max-fees}]
        [data-item
         {:title    (if (= transaction-type :tx/bridge)
                      (i18n/label :t/bridged-to
                                  {:network (:abbreviated-name to-network)})
                      (i18n/label :t/recipient-gets))
          :subtitle amount}]]
       :else
       [quo/text {:style {:align-self :center}}
        (i18n/label :t/no-routes-found-confirmation)])]))

(defn view
  [_]
  (let [on-close #(rf/dispatch [:wallet/transaction-confirmation-navigate-back])]
    (fn []
      (let [theme                              (quo.theme/use-theme)
            send-transaction-data              (rf/sub [:wallet/wallet-send])
            {:keys [route bridge-to-chain-id]} send-transaction-data
            transaction-type                   (:tx-type send-transaction-data)
            estimated-time-min                 (reduce + (map :estimated-time route))
            first-route                        (first route)
            native-currency-symbol             (get-in first-route
                                                       [:from :native-currency-symbol])
            fee-formatted                      (rf/sub [:wallet/wallet-send-fee-fiat-formatted
                                                        native-currency-symbol])
            account                            (rf/sub [:wallet/current-viewing-account])
            account-color                      (:color account)
            bridge-to-network                  (when bridge-to-chain-id
                                                 (rf/sub [:wallet/network-details-by-chain-id
                                                          bridge-to-chain-id]))
            loading-suggested-routes?          (rf/sub
                                                [:wallet/wallet-send-loading-suggested-routes?])]
        [rn/view {:style {:flex 1}}
         [floating-button-page/view
          {:footer-container-padding 0
           :header                   [quo/page-nav
                                      {:icon-name           :i/arrow-left
                                       :on-press            on-close
                                       :margin-top          (safe-area/get-top)
                                       :background          :blur
                                       :accessibility-label :top-bar}]
           :footer                   [:<>
                                      [transaction-details
                                       {:estimated-time-min estimated-time-min
                                        :max-fees           fee-formatted
                                        :to-network         bridge-to-network
                                        :theme              theme
                                        :route              route
                                        :transaction-type   transaction-type}]
                                      (when (and (not loading-suggested-routes?) route (seq route))
                                        [standard-auth/slide-button
                                         {:keycard-supported?  true
                                          :size                :size-48
                                          :track-text          (if (= transaction-type :tx/bridge)
                                                                 (i18n/label :t/slide-to-bridge)
                                                                 (i18n/label :t/slide-to-send))
                                          :container-style     {:z-index 2}
                                          :customization-color account-color
                                          :on-auth-success     #(rf/dispatch
                                                                 [:wallet/send-transaction
                                                                  (security/safe-unmask-data %)])
                                          :auth-button-label   (i18n/label :t/confirm)}])]
           :gradient-cover?          true
           :customization-color      (:color account)}
          [rn/view
           [transaction-title/view]
           [account-summary/from-summary]
           [account-summary/to-summary]]]]))))
