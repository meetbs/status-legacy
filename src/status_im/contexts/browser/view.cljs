(ns status-im.contexts.browser.view
  (:require [oops.core :as oops]
            [react-native.core :as rn]
            [react-native.gesture :as gesture]
            [react-native.reanimated :as reanimated]
            [status-im.contexts.browser.tab.view :as tab]
            [utils.re-frame :as rf]
            [utils.worklets.browser :as worklets.browser]))

(def drag-threshold 100)

(defn make-drag-gesture
  [tab-count tab-animated-value]
  (->
    (gesture/gesture-pan)
    (gesture/enabled true)
    (gesture/on-end (fn [event]
                      (let [x-translation (oops/oget event "translationX")
                            current-tab   (reanimated/get-shared-value tab-animated-value)
                            to-previous?  (and (>= x-translation drag-threshold)
                                               (not (zero? current-tab)))
                            to-next?      (and (<= x-translation (- drag-threshold))
                                               (not= (inc current-tab) tab-count))]
                        (when to-previous?
                          (reanimated/set-shared-value tab-animated-value (dec current-tab)))
                        (when to-next?
                          (reanimated/set-shared-value tab-animated-value (inc current-tab))))))))

(def screen-width (-> (rn/get-window) :width))
(def screen-height (-> (rn/get-window) :height))

(defn render-tab
  [tab-id]
  (let [url (rf/sub [:browser/tab-url tab-id])]
    [rn/view
     {:style {:width  screen-width
              :height screen-height}}
     [tab/view
      {:tab-id tab-id
       :url    url}]]))

(defn browser-bar
  []
  [reanimated/view
   {:style {:width  screen-width
            :height 80}}])

(defn view
  []
  (let [tab-ids            (rf/sub [:browser/tab-ids])
        x-value            (reanimated/use-shared-value 0)
        animated-ref       (reanimated/use-animated-ref)
        tab-animated-value (worklets.browser/use-scroll-tab {:animated-ref   animated-ref
                                                             :initial-tab-id (first tab-ids)
                                                             :tab-width      screen-width})
        drag-gesture       (make-drag-gesture (count tab-ids) tab-animated-value)]
    [:<>
     [reanimated/scroll-view
      {:horizontal     true
       :ref            animated-ref
       :scroll-enabled false
       :animated-props {:scroll-view-offset x-value}}
      (map-indexed (fn [idx tab-id]
                     ^{:key (str idx "-" tab-id)}
                     [render-tab tab-id])
                   tab-ids)]
     [gesture/gesture-detector {:gesture drag-gesture}
      [browser-bar]]]))

;; TODO: add freeze
