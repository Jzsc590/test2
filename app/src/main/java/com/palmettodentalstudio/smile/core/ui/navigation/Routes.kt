package com.palmettodentalstudio.smile.core.ui.navigation

/**
 * Central route table. Every navigate() call in the app should reference
 * these constants rather than literal strings so the graph in
 * [PalmettoNavGraph] stays the single source of truth for the app's
 * information architecture (see product spec section 6).
 */
object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"

    // Bottom navigation top-level destinations
    const val HOME = "home"
    const val EXPLORE = "services"
    const val APPOINTMENTS = "appointments"
    const val MORE = "settings"

    // Smile assessment (nested graph)
    const val ASSESSMENT_START = "assessment/start"
    const val ASSESSMENT_CONCERNS = "assessment/concerns"
    const val ASSESSMENT_GOALS = "assessment/goals"
    const val ASSESSMENT_HISTORY = "assessment/history"
    const val ASSESSMENT_PHOTOS = "assessment/photos"
    const val ASSESSMENT_PREVIEW = "assessment/preview"
    const val ASSESSMENT_OPTIONS = "assessment/options"
    const val ASSESSMENT_PRICING = "assessment/pricing"
    const val ASSESSMENT_CONTACT = "assessment/contact"
    const val ASSESSMENT_APPOINTMENT = "assessment/appointment"
    const val ASSESSMENT_REVIEW = "assessment/review"
    const val ASSESSMENT_CONFIRMATION = "assessment/confirmation"

    // Emergency triage
    const val EMERGENCY_START = "emergency/start"
    const val EMERGENCY_QUESTIONS = "emergency/questions"
    const val EMERGENCY_RESULT = "emergency/result"

    // Explore / education
    const val SERVICE_DETAIL = "service/{serviceId}"
    fun serviceDetail(serviceId: String) = "service/$serviceId"

    const val EDUCATION = "education"
    const val ARTICLE_DETAIL = "article/{articleId}"
    fun articleDetail(articleId: String) = "article/$articleId"

    // Appointments
    const val APPOINTMENT_DETAIL = "appointment/{appointmentId}"
    fun appointmentDetail(appointmentId: String) = "appointment/$appointmentId"

    // Settings / more
    const val LANGUAGE = "language"
    const val PRIVACY = "privacy"
    const val TERMS = "terms"
    const val ACCESSIBILITY = "accessibility"

    // Staff (authenticated)
    const val STAFF_LOGIN = "staff/login"
    const val STAFF_DASHBOARD = "staff/dashboard"
    const val STAFF_LEADS = "staff/leads"
    const val STAFF_LEAD_DETAIL = "staff/lead/{leadId}"
    fun staffLeadDetail(leadId: String) = "staff/lead/$leadId"
    const val STAFF_TASKS = "staff/tasks"
    const val STAFF_PREVIEWS = "staff/previews"
    const val STAFF_SETTINGS = "staff/settings"

    const val ARG_SERVICE_ID = "serviceId"
    const val ARG_ARTICLE_ID = "articleId"
    const val ARG_APPOINTMENT_ID = "appointmentId"
    const val ARG_LEAD_ID = "leadId"
}
