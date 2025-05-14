(ns status-im.contexts.browser.events.effects
  (:require [cljs.pprint :as pprint]
            [promesa.core :as promesa]
            [re-frame.core :as rf]
            [react-native.webview :as webview]
            [status-im.contexts.browser.api :as browser.api]))

(rf/reg-fx :fx.browser/send-message
 (fn [[webview-ref message]]
   (println :send-response)
   (pprint/pprint message)
   (webview/post-message webview-ref message)))

(rf/reg-fx :fx.browser/get-dapp-permissions
 (fn [{:keys [on-success on-error]}]
   (-> (browser.api/get-dapp-permissions)
       (promesa/then on-success)
       (promesa/catch on-error))))

(rf/reg-fx :fx.browser/call-connector-rpc
 (fn [{:keys [rpc-event dapp on-success on-error]}]
   (-> (browser.api/call-connector-rpc rpc-event dapp)
       (promesa/then on-success)
       (promesa/catch on-error))))

(rf/reg-fx :fx.browser/approve-request-accounts
 (fn [{:keys [response on-error]}]
   (-> (browser.api/approve-accounts-request response)
       (promesa/catch on-error))))

(rf/reg-fx :fx.browser/reject-request-accounts
 (fn [{:keys [response on-error]}]
   (-> (browser.api/reject-accounts-request response)
       (promesa/catch on-error))))
