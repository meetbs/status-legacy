(ns status-im.contexts.browser.tab.view
  (:require [react-native.core :as rn]
            [react-native.webview :as webview]
            [utils.re-frame :as rf]))

(defn view
  [{:keys [tab-id url]}]
  [webview/view
   {:ref                          #(rf/dispatch [:browser.tab/set-tab-ref tab-id %])
    :source                       {:uri url}
    :java-script-enabled          true
    :bounces                      false
    :local-storage-enabled        true
    :set-support-multiple-windows false
    ;;:render-error                               web-view-error
    ;;:on-navigation-state-change                 #()
    ;; :on-message                                #(re-frame/dispatch
    ;; [:browser/bridge-message-received
    ;;                                                                  (.. ^js % -nativeEvent
    ;;                                                                  -data)])
    ;; :on-load                                    #(re-frame/dispatch [:browser/loading-started])
    ;; :on-error                                   #(re-frame/dispatch [:browser/error-occured])
    ;; :injected-java-script-before-content-loaded (js-res/ethereum-provider (str network-id))
    ;; https://github.com/status-im/status-mobile/issues/17854
    :allows-inline-media-playback true}])

(comment
  (rf/sub [:browser/tabs-by-id])

  (rf/dispatch [:browser.tab/add "https://app.1inch.io"])
  ;; => nil

)
