(ns status-im.contexts.communities.discover.view
  (:require
   [oops.core :as oops]
   [react-native.linear-gradient :as linear-gradient]
   [quo.context :as quo.context]
   [quo.core :as quo]
   [quo.foundations.colors :as colors]
   [react-native.core :as rn]
   [react-native.reanimated :as reanimated]
   [react-native.safe-area :as safe-area]
   [status-im.common.events-helper :as events-helper]
   [status-im.common.resources :as resources]
   [status-im.contexts.communities.discover.style :as style]
   [utils.i18n :as i18n]
   [utils.re-frame :as rf]
   [utils.worklets.communities :as worklets]))


(defn page-nav [{:keys [theme scroll-offset]}]
  ;; TODO: rename props in this worklet to be more generic
  (let [blur-start       (reanimated/use-shared-value 12)
        blur-end         (reanimated/use-shared-value 24)
        blur-nav-opacity (worklets/use-header-opacity
                          {:scroll-amount                scroll-offset
                           :collapse-threshold           blur-start
                           :sheet-displacement-threshold blur-end})
        base-start       (reanimated/use-shared-value 24)
        base-end         (reanimated/use-shared-value 48)
        nav-opacity      (worklets/use-header-opacity
                          {:scroll-amount                scroll-offset
                           :collapse-threshold           base-start
                           :sheet-displacement-threshold base-end})
        base-nav-opacity (worklets/use-opposite-header-opacity nav-opacity)]
    [rn/view {:style [{:padding-top safe-area/top
                       :height      (+ safe-area/top 56)
                       :overflow    :hidden}
                      {:position :absolute
                       :top      0
                       :left     0
                       :right    0
                       :z-index  1}]}
     [reanimated/view {:style [{:position :absolute
                                :left     0
                                :right    0
                                :bottom   0
                                :opacity  0
                                :top      0}
                               {:opacity blur-nav-opacity}]}
      [quo/blur
       {:style         rn/stylesheet-absolute-fill
        :blur-amount   20
        :blur-type     :transparent
        :overlay-color (colors/theme-colors colors/white-70-blur colors/neutral-95-opa-70-blur theme)
        :blur-radius   20}]
      [rn/view {:style {:margin-top :auto}}
       [quo/page-nav {:type       :no-title
                      :background :blur
                      :on-press   events-helper/navigate-back
                      :icon-name  :i/close}]]]
     [rn/view {:style {:position :absolute
                       :top      (+ safe-area/top 12)
                       :right    20
                       :z-index  1}}
      [quo/button {:icon-right :i/external
                   :type       :primary
                   :on-press   (fn external-link-to-vote [])
                   :size       32}
       "Vote for communities"]]
     [reanimated/view {:style [{:position :absolute
                                :left     0
                                :right    0
                                :bottom   0
                                :opacity  1}
                               {:opacity base-nav-opacity}]}
      [quo/page-nav {:type       :no-title
                     :background (if (= theme :light) :white :neutral-95)
                     :on-press   events-helper/navigate-back
                     :icon-name  :i/close}]]]))

(defn list-header []
  (let [theme (quo.context/use-theme)
        [dismissed? set-dismissed] (rn/use-state false)]
    [:<>
     (when-not dismissed?
       [rn/view {:style {:padding-top        8
                         :padding-bottom     12
                         :padding-horizontal 20}}
        [quo/information-box
         {:type     :informative
          :closed?  false
          :on-close #(set-dismissed true)
          :theme    theme}
         (i18n/label :t/vote-for-communities)]])
     [quo/page-top {:title (i18n/label :t/discover-communities)}]]))

(defn community-card [community]
  (let [cover-uri      {:uri (-> community :images :banner :uri)}
        open-community (rn/use-callback
                        #(rf/dispatch
                          [:communities/navigate-to-community-overview (:id community)]))]
    [rn/view {:style {:padding-horizontal 20
                      :padding-top        4
                      :padding-bottom     12}}
     [quo/community-card-view-item
      {:community (assoc community
                    :cover cover-uri
                    :members-count (count (:members community)))
       :on-press  open-community}]]))

(defn loading-cards []
  (let [theme (quo.context/use-theme)]
    [rn/view {:style {:padding-horizontal 20
                      :padding-top        4
                      :row-gap            16}}
     [quo/community-card-view-item {:loading? true}]
     [quo/community-card-view-item {:loading? true}]
     [quo/community-card-view-item {:loading? true}]

     [rn/view {:style rn/stylesheet-absolute-fill}
      [linear-gradient/linear-gradient
       {:style  {:flex 1}
        :colors [(colors/theme-colors colors/white-opa-50 colors/neutral-95-opa-50 theme)
                 (colors/theme-colors colors/white colors/neutral-95 theme)]}]]

     [rn/view {:style [{:justify-content :center
                        :align-items     :center}
                       rn/stylesheet-absolute-fill]}
      [rn/view {:style {:row-gap 8}}
       [rn/view {:style {:justify-content    :center
                         :align-items        :center
                         :padding-horizontal 20}}
        [rn/image {:style  {:width  80
                            :height 80}
                   :source (resources/get-themed-image :no-communities theme)}]
        [rn/view {:style {:padding-top    4
                          :padding-bottom 12}}
         [quo/text {:size   :paragraph-1
                    :weight :semi-bold
                    :style  {:text-align :center}}
          "We’re fetching communities..."]
         [quo/text {:style {:text-align :center}}
          "Our communities are fully decentralised so fetching them will take a little bit longer! B̶e̶a̶r̶ cat with us!"]]]
       [quo/status-tag
        {:status          {:type :pending}
         :container-style {:align-self :center}
         :icon            :i/loading
         :icon-color      colors/neutral-40
         :label           "Fetching..."}]]]]))

(defn view
  []
  (let [theme                   (quo.context/use-theme)
        animated-ref            (reanimated/use-animated-ref)
        scroll-offset           (reanimated/use-scroll-view-offset animated-ref)
        featured-communities    (rf/sub [:communities/featured-contract-communities])
        other-communities       (rf/sub [:communities/other-contract-communities])
        communities-render-data (concat
                                 featured-communities
                                 other-communities
                                 other-communities)]
    ;(rn/use-mount #(rf/dispatch [:fetch-contract-communities]))
    [rn/view {:style (style/container theme)}
     [page-nav {:theme         theme
                :scroll-offset scroll-offset}]
     [reanimated/flat-list {:ref                             animated-ref
                            :header                          [list-header]
                            :content-container-style         {:padding-top (+ 56 safe-area/top)}
                            :data                            communities-render-data
                            :render-fn                       community-card
                            :scroll-enabled                  (boolean (seq communities-render-data))
                            :empty-component                 [loading-cards]
                            :shows-vertical-scroll-indicator false}]]))
