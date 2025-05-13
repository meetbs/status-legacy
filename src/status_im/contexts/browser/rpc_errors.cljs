(ns status-im.contexts.browser.rpc-errors)

(defn get-error
  ([error-key]
   (get-error error-key {}))
  ([error-key params]
   (condp = error-key
     :rpc.error/user-rejected
     {:code    4001
      :message "User rejected the request."}

     :rpc.error/unrecognized-chain-id
     {:code    -32602
      :message (str "Unrecognized chain ID " (:chain-id params))})))
