(ns status-im.contexts.communities.overview.events-test
  (:require [cljs.test :refer [deftest is]]
            matcher-combinators.test
            [native-module.core :as native-module]
            [status-im.contexts.communities.overview.events :as sut]))

(def password (native-module/sha3 "password123"))
(def community-id "0x99")
(def account-pub-key "0x1")

(deftest request-to-join-test
  (let [cofx     {:db {:profile/profile {:public-key account-pub-key}}}
        expected {:fx [[:json-rpc/call
                        [{:method     "wakuext_generateJoiningCommunityRequestsForSigning"
                          :params     [account-pub-key community-id []]
                          :on-success [:communities/sign-data community-id password]
                          :on-error   [:communities/requested-to-join-error community-id]}]]]}]
    (is (match? expected
                (sut/request-to-join cofx
                                     [{:community-id community-id
                                       :password     password}])))))

;;TODO: add tests
