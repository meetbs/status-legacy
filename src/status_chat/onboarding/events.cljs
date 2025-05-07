(ns status-chat.onboarding.events
  (:require [re-frame.core :as rf]))

(rf/reg-event-fx :onboarding/start
 (fn [{:keys [db]}]
   {:db (assoc db :onboarding/state :onboarding-state/start)
    :fx [[:dispatch [:update-theme-and-init-root :screen/onboarding.chat]]]}))
