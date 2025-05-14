(ns status-im.contexts.browser.hooks
  (:require [oops.core :as oops]
            [react-native.core :as rn]
            [react-native.gesture :as gesture]
            [react-native.reanimated :as reanimated]
            [react-native.webview :as webview]
            [status-im.contexts.browser.core :as browser]
            [status-im.contexts.browser.js-scripts.core :as js-scripts]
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

(defn animate-with-spring
  [animation-val to-val]
  (reanimated/animate-shared-value-with-spring animation-val
                                               to-val
                                               {:mass      1
                                                :damping   100
                                                :stiffness 400}))

(def drag-threshold 100)
(defn- make-drag-gesture
  [{:keys [can-move-left? can-move-right? x-translation-value focused-tab-idx on-tab-change]}]
  (let [initial-x-val (atom 0)]
    (->
      (gesture/gesture-pan)
      (gesture/enabled true)
      (gesture/on-begin (fn [_]
                          (reset! initial-x-val (browser/tab-position focused-tab-idx))))
      (gesture/on-update (fn [event]
                           (let [x-translation (oops/oget event "translationX")
                                 new-val       (- @initial-x-val x-translation)]
                             (reanimated/set-shared-value x-translation-value new-val))))
      (gesture/on-end
       (fn [event]
         (let [x-translation (oops/oget event "translationX")
               drag-right?   (>= x-translation drag-threshold)
               drag-left?    (<= x-translation (- drag-threshold))]
           (cond
             (and drag-right? can-move-left?)
             (let [tab-idx (dec focused-tab-idx)]
               (animate-with-spring x-translation-value (browser/tab-position tab-idx))
               (on-tab-change tab-idx))

             (and drag-left? can-move-right?)
             (let [tab-idx (inc focused-tab-idx)]
               (animate-with-spring x-translation-value (browser/tab-position tab-idx))
               (on-tab-change tab-idx))

             :else
             (animate-with-spring x-translation-value @initial-x-val))))))))

(defn use-swipe-gesture
  [scroll-ref]
  (let [focused-tab-idx     (rf/sub [:browser/focused-tab-idx])
        x-translation-value (reanimated/use-shared-value (browser/tab-position focused-tab-idx))
        can-focus-next?     (rf/sub [:browser/can-focus-next?])
        can-focus-prev?     (rf/sub [:browser/can-focus-prev?])]

    (worklets.browser/use-scroll-tab {:animated-ref  scroll-ref
                                      :x-translation x-translation-value})
    (make-drag-gesture
     {:x-translation-value x-translation-value
      :can-move-left?      can-focus-prev?
      :can-move-right?     can-focus-next?
      :focused-tab-idx     focused-tab-idx
      :on-tab-change       #(rf/dispatch-sync [:browser/focus-tab-by-idx %])})))
