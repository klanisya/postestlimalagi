package com.klanisya.postestlima

import android.net.Uri

data class Post(
    val username: String,
    val profileImageRes: Int,
    val postImageRes: Int? = null,
    val postImageUri: Uri? = null,
    val caption: String
)
