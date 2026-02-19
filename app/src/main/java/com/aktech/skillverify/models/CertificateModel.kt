package com.aktech.skillverify.models

data class CertificateModel(
    val certificateKey: String = "",
    val uid: String = "",
    val name: String = "",
    val percentage: Int = 0,
    val issuedAt: Long = 0L
)
