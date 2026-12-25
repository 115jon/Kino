package com.nuvio.app.core.storage

import com.nuvio.app.desktop.DesktopPreferences

internal actual object PlatformLocalAccountDataCleaner {
    private val preferenceNames = listOf(
        "nuvio_addons",
        "nuvio_library",
        "nuvio_home_catalog_settings",
        "nuvio_meta_screen_settings",
        "nuvio_player_settings",
        "nuvio_profile_cache",
        "nuvio_search_history",
        "nuvio_theme_settings",
        "nuvio_poster_card_style",
        "nuvio_mdblist_settings",
        "nuvio_trakt_auth",
        "nuvio_trakt_comments",
        "nuvio_trakt_library",
        "nuvio_watched",
        "nuvio_stream_link_cache",
        "nuvio_continue_watching_preferences",
        "nuvio_cw_enrichment",
        "nuvio_resume_prompt",
        "nuvio_episode_release_notifications",
        "nuvio_watch_progress",
        "nuvio_plugins",
        "nuvio_collections",
        "nuvio_downloads",
        "nuvio_tmdb_settings",
        "nuvio_season_view_mode",
        "nuvio_auth",
        "nuvio_avatar_cache",
        "nuvio_calendar",
        "nuvio_collection_mobile_settings",
        "nuvio_debrid_settings",
        "nuvio_discover_selection",
        "nuvio_library_display_settings",
        "nuvio_mdblist_auth",
        "nuvio_mdblist_sync",
        "nuvio_member_access",
        "nuvio_profile_pin_cache",
        "nuvio_simkl_auth",
        "nuvio_simkl_sync",
        "nuvio_stream_badge_settings",
        "nuvio_trakt_episode_mappings",
        "nuvio_trakt_settings",
        "nuvio_trakt_sync",
    )

    actual fun wipe() {
        preferenceNames.forEach(DesktopPreferences::clearNode)
    }
}