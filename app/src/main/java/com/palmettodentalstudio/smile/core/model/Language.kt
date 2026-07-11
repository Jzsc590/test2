package com.palmettodentalstudio.smile.core.model

enum class AppLanguage(val tag: String) {
    ENGLISH("en"),
    SPANISH("es");

    companion object {
        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag == tag } ?: ENGLISH
    }
}
