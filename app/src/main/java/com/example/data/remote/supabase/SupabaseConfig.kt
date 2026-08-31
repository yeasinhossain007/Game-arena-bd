package com.example.data.remote.supabase

object SupabaseConfig {
    // Configurable Supabase Cloud Project URL & Anonymous / Publishable Key
    var projectUrl: String = "https://qetxaxflphvjyxkpfwlt.supabase.co"
    var anonKey: String = "sb_publishable_Jw2w_1LudFQ4OQ-Lb34BTQ_IMRPzyc2"
    
    // In-memory or persisted auth access token
    var currentAccessToken: String? = null
    var currentRefreshToken: String? = null
    var currentAuthUserId: String? = null

    val isConfigured: Boolean
        get() = projectUrl.isNotBlank() && !projectUrl.contains("placeholder") && anonKey.isNotBlank()
}
