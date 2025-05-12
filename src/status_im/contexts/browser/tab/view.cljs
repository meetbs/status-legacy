(ns status-im.contexts.browser.tab.view
  (:require [react-native.webview :as webview]
            [status-im.contexts.browser.js-scripts :as js-scripts]
            [utils.re-frame :as rf]))

(defn view
  [{:keys [tab-id url]}]
  [webview/view
   {:ref                                 #(rf/dispatch [:browser/set-tab-ref tab-id %])
    :source                              {:uri url}
    :java-script-enabled                 true
    :bounces                             false
    :cache-enabled                       true
    :local-storage-enabled               true
    :set-support-multiple-windows        false
    :injected-java-script                js-scripts/website-metadata
    :on-message                          #(rf/dispatch [:browser/on-message tab-id %])
    :on-error                            #(println :on-error %)
    :allowsBackForwardNavigationGestures true ;; iOS only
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
    :allows-inline-media-playback        true}])

(comment
  (rf/sub [:browser/tab-ids])
  ;; => [#uuid "b780d00a-7740-43e4-a5db-0ed3cc2b5ab7"
  ;;     #uuid "c4401b67-35a9-474e-a2c9-f4017017281d"
  ;;     #uuid "ceaa3002-2b59-4e8f-847c-5ecce16be809"]


  (rf/sub [:browser/tab-by-id (uuid "c4401b67-35a9-474e-a2c9-f4017017281d")])

  (rf/dispatch [:browser/add-tab "https://app.1inch.io"])
  (rf/dispatch [:browser/add-tab "https://vibor.it"])
)
