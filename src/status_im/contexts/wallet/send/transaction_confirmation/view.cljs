(ns status-im.contexts.wallet.send.transaction-confirmation.view
  (:require
    [quo.core :as quo]
    [quo.theme :as quo.theme]
    [react-native.core :as rn]
    [react-native.safe-area :as safe-area]
    [status-im.common.floating-button-page.view :as floating-button-page]
    [status-im.common.standard-authentication.core :as standard-auth]
    [status-im.contexts.wallet.common.utils :as utils]
    [status-im.contexts.wallet.send.transaction-confirmation.style :as style]
    [status-im.contexts.wallet.send.transaction-confirmation.transaction-title :as transaction-title]
    [status-im.contexts.wallet.send.utils :as send-utils]
    [utils.i18n :as i18n]
    [utils.re-frame :as rf]
    [utils.security.core :as security]))

(defn- user-summary
  [{:keys [account-props theme label accessibility-label summary-type recipient bridge-tx? account-to?]}]
  (let [network-values    (rf/sub [:wallet/network-values account-to?])
        summary-info-type (case (:recipient-type recipient)
                            :saved-address :saved-account
                            :account       :status-account
                            summary-type)]
    [rn/view
     {:style {:padding-horizontal 20
              :padding-bottom     16}}
     [quo/text
      {:size                :paragraph-2
       :weight              :medium
       :style               (style/section-label theme)
       :accessibility-label accessibility-label}
      label]
     [quo/summary-info
      {:type          summary-info-type
       :networks?     true
       :values        (send-utils/network-values-for-ui network-values)
       :account-props (cond-> account-props
                        (and account-to? (not bridge-tx?))
                        (assoc
                         :size                32
                         :name                (:label recipient)
                         :full-name           (:label recipient)
                         :emoji               (:emoji recipient)
                         :customization-color (:customization-color recipient)))}]]))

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
      (let [theme                     (quo.theme/use-theme)
            send-transaction-data     (rf/sub [:wallet/wallet-send])
            {:keys [route to-address bridge-to-chain-id
                    recipient]}       send-transaction-data
            transaction-type          (:tx-type send-transaction-data)
            estimated-time-min        (reduce + (map :estimated-time route))
            first-route               (first route)
            native-currency-symbol    (get-in first-route
                                              [:from :native-currency-symbol])
            fee-formatted             (rf/sub [:wallet/wallet-send-fee-fiat-formatted
                                               native-currency-symbol])
            account                   (rf/sub [:wallet/current-viewing-account])
            account-color             (:color account)
            bridge-to-network         (when bridge-to-chain-id
                                        (rf/sub [:wallet/network-details-by-chain-id
                                                 bridge-to-chain-id]))
            loading-suggested-routes? (rf/sub
                                       [:wallet/wallet-send-loading-suggested-routes?])
            from-account-props        {:customization-color account-color
                                       :size                32
                                       :emoji               (:emoji account)
                                       :type                :default
                                       :name                (:name account)
                                       :address             (utils/get-shortened-address
                                                             (:address
                                                              account))}
            user-props                {:full-name to-address
                                       :address   (utils/get-shortened-address
                                                   to-address)}]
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
           [user-summary
            {:summary-type        :status-account
             :accessibility-label :summary-from-label
             :label               (i18n/label :t/from-capitalized)
             :account-props       from-account-props
             :theme               theme}]
           [user-summary
            {:summary-type        (if (= transaction-type :tx/bridge)
                                    :status-account
                                    :account)
             :accessibility-label :summary-to-label
             :label               (i18n/label :t/to-capitalized)
             :account-props       (if (= transaction-type :tx/bridge)
                                    from-account-props
                                    user-props)
             :recipient           recipient
             :bridge-tx?          (= transaction-type :tx/bridge)
             :account-to?         true
             :theme               theme}]]]]))))
