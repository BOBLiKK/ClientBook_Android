package com.example.clientbook.model

enum class ClientType {
    INDIVIDUAL,
    COMPANY;

    fun displayName(): String {
        return when (this) {
            INDIVIDUAL -> "Individual"
            COMPANY -> "Company"
        }
    }

    companion object {
        fun fromRadio(isCompany: Boolean): ClientType {
            return if (isCompany) COMPANY else INDIVIDUAL
        }
    }
}
