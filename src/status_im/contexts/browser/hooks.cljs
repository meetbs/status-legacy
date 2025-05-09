(ns status-im.contexts.browser.hooks
  (:require [oops.core :as oops]
            [react-native.core :as rn]
            [react-native.gesture :as gesture]
            [react-native.reanimated :as reanimated]
            [react-native.webview :as webview]
            [status-im.contexts.browser.constants :as browser.constants]
            [status-im.contexts.browser.js-scripts :as js-scripts]
            [utils.re-frame :as rf]
            [utils.worklets.browser :as worklets.browser]))

(defn use-deactivate-tab
  [tab-id]
  (let [focused-tab-id (-> (rf/sub [:browser/focused-tab]) :id)
        tab            (rf/sub [:browser/tabs-by-id tab-id])
        webview-ref    (:ref tab)
        active?        (= focused-tab-id tab-id)]
    (rn/use-effect (fn []
                     (if active?
                       (webview/inject-js webview-ref js-scripts/unfreeze-website)
                       (webview/inject-js webview-ref js-scripts/freeze-website)))
                   [focused-tab-id])))

(def drag-threshold 100)
(defn- make-drag-gesture
  [{:keys [on-swipe]}]
  (->
    (gesture/gesture-pan)
    (gesture/enabled true)
    (gesture/on-end (fn [event]
                      (let [x-translation (oops/oget event "translationX")]
                        (when (>= x-translation drag-threshold)
                          (on-swipe :prev))
                        (when (<= x-translation (- drag-threshold))
                          (on-swipe :next)))))))

(defn use-swipe-gesture
  [scroll-ref]
  (let [focused-tab-idx        (rf/sub [:browser/focused-tab-idx])
        tab-idx-animated-value (worklets.browser/use-scroll-tab {:animated-ref scroll-ref
                                                                 :initial-tab-idx focused-tab-idx
                                                                 :tab-width
                                                                 browser.constants/browser-width})
        ;; x-value            (reanimated/use-shared-value 0)
        can-focus-next?        (rf/sub [:browser/can-focus-next?])
        can-focus-prev?        (rf/sub [:browser/can-focus-prev?])]

    (rn/use-effect
     (fn []
       (reanimated/set-shared-value tab-idx-animated-value focused-tab-idx))
     [focused-tab-idx])

    (make-drag-gesture
     {:on-swipe (fn [direction]
                  (when (or (and (= :next direction) can-focus-next?)
                            (and (= :prev direction)
                                 can-focus-prev?))
                    (let [new-tab-idx (if (= :next direction)
                                        (inc focused-tab-idx)
                                        (dec focused-tab-idx))]
                      (reanimated/set-shared-value
                       tab-idx-animated-value
                       new-tab-idx)
                      (rf/dispatch-sync [:browser/focus-tab-by-idx new-tab-idx]))))})))
