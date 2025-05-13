(ns status-im.contexts.browser.js-scripts
  (:require-macros [utils.slurp :refer [slurp]])
  (:require [shadow.resource :as rc]
            [utils.transforms :as transforms]))

(defn add-global-var
  [script var-name value]
  (-> script
      (str "window.__" var-name "__ = " (transforms/clj->json value) ";")))

(defn add-script
  [script more-script]
  (-> script
      (str more-script)))

(def web3-provider (rc/inline "./web3_provider.js"))
(def freeze-website (slurp "resources/js/freeze_website.js"))
(def unfreeze-website (slurp "resources/js/unfreeze_website.js"))
(def website-metadata (slurp "resources/js/website_metadata.js"))
