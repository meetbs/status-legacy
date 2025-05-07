(ns status-chat.onboarding.view
  (:require [quo.core :as quo]
            [status-chat.components.chat.body :as chat.body]
            [status-chat.components.chat.composer :as chat.composer]
            [status-chat.components.chat.container :as chat.container]
            [status-chat.components.chat.header :as chat.header]))

(defn view
  []
  [chat.container/view
   [chat.header/view]
   [chat.body/view]
   [chat.composer/view
    [quo/button {:on-press #(println "Press")} "Press"]]])
