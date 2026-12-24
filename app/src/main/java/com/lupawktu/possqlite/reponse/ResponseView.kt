package com.lupawktu.possqlite.reponse

/**
 * Legacy success/failure callback. The Java UI classes (activities and
 * fragments, still Java until phase 03) implement this interface unchanged.
 */
interface ResponseView {
    fun success(model: ResponseModel)
    fun failure(model: ResponseModel)
}
