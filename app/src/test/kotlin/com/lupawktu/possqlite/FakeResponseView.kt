package com.lupawktu.possqlite

import com.lupawktu.possqlite.reponse.ResponseModel
import com.lupawktu.possqlite.reponse.ResponseView

/**
 * Hand-written fake for the legacy ResponseView callback (project rule:
 * no Mockito/MockK). Records which callback the proses class invoked so
 * tests can assert the success/failure model (code/pesan/data).
 *
 * Phase-02: shared by the UserProses / StoreProses / PCProses tests.
 */
class FakeResponseView : ResponseView {
    var successModel: ResponseModel? = null
    var failureModel: ResponseModel? = null
    var successCount = 0
    var failureCount = 0

    override fun success(model: ResponseModel) {
        successModel = model
        successCount++
    }

    override fun failure(model: ResponseModel) {
        failureModel = model
        failureCount++
    }
}
