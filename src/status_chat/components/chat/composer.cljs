(ns status-chat.components.chat.composer
  (:require [quo.foundations.colors :as quo.colors]
            [react-native.core :as rn]))

(defn view
  [{:keys []} & children]
  (into [rn/view
         {:style {:border-radius    20
                  :padding          8
                  :min-height       120
                  :background-color quo.colors/white-opa-20}}]
        children))

