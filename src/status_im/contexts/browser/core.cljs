(ns status-im.contexts.browser.core)

(defn freeze-tab?
  [tab-id focused-tab-id]
  (-> #{(dec focused-tab-id) focused-tab-id (inc focused-tab-id)}
      (contains? tab-id)
      not))
