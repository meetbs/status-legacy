(ns status-im.contexts.browser.js-scripts
  (:require-macros [utils.slurp :refer [slurp]]))

(def freeze-website (slurp "resources/js/freeze_website.js"))
(def unfreeze-website (slurp "resources/js/unfreeze_website.js"))
(def website-metadata (slurp "resources/js/website_metadata.js"))
