package com.example.modelingagency.api

import com.google.gson.annotations.SerializedName

data class FirebaseGoogleLoginRequest(
    @SerializedName("name")
    val name: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("uid")
    val uid: String,
    @SerializedName("photoUrl")
    val photoUrl: String
)

