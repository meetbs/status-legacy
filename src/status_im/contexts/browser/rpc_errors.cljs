(ns status-im.contexts.browser.rpc-errors)

(defn get-error
  ([error-key]
   (get-error error-key {}))
  ([error-key params]
   (condp = error-key
     :rpc.error/method-not-available
     {:code    -32601
      :message (str "The method" (:method params) "does not exist/is not available")}

     :rpc.error/user-rejected
     {:code    4001
      :message "User rejected the request."}

     :rpc.error/unrecognized-chain-id
     {:code    -32602
      :message (str "Unrecognized chain ID " (:chain-id params))})))
