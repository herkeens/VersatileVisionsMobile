package com.example.modelingagency.api

import com.google.gson.annotations.SerializedName

data class FirebaseSignInRequest(
    @SerializedName("idToken")
    val idToken: String
)

