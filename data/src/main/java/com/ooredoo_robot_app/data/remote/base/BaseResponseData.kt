package com.ooredoo_robot_app.data.remote.base

import com.google.gson.annotations.SerializedName

/** Wrapper every API response comes in; [data] is the screen specific content. */
data class BaseResponseData<T>(
    @SerializedName("Success") val success: String?,
    @SerializedName("Message") val message: String?,
    @SerializedName("StatusCode") val statusCode: String?,
    @SerializedName("Count") val count: String?,
    @SerializedName("Data") val data: T?
) {
    /** The body has its own status, "Success": "True". */
    val isSuccess: Boolean get() = success.equals("true", ignoreCase = true)
}
