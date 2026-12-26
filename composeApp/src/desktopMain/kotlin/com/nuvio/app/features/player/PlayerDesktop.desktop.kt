package com.nuvio.app.features.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nuvio.app.core.storage.ProfileScopedKey
import com.nuvio.app.core.sync.decodeSyncBoolean
import com.nuvio.app.core.sync.decodeSyncFloat
import com.nuvio.app.core.sync.decodeSyncInt
import com.nuvio.app.core.sync.decodeSyncString
import com.nuvio.app.core.sync.decodeSyncStringSet
import com.nuvio.app.core.sync.encodeSyncBoolean
import com.nuvio.app.core.sync.encodeSyncFloat
import com.nuvio.app.core.sync.encodeSyncInt
import com.nuvio.app.core.sync.encodeSyncString
import com.nuvio.app.core.sync.encodeSyncStringSet
import com.nuvio.app.desktop.DesktopPreferences
import java.util.Locale
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

internal actual object DeviceLanguagePreferences {
    actual fun preferredLanguageCodes(): List<String> =
        listOfNotNull(Locale.getDefault().toLanguageTag().takeIf { it.isNotBlank() })
}

internal actual object PlayerSettingsStorage {
    private const val preferencesName = "nuvio_player_settings"
    private const val showLoadingOverlayKey = "show_loading_overlay"
    private const val showParentalGuideKey = "show_parental_guide"
    private const val resizeModeKey = "resize_mode"
    private const val holdToSpeedEnabledKey = "hold_to_speed_enabled"
    private const val holdToSpeedValueKey = "hold_to_speed_value"
    private const val touchGesturesEnabledKey = "touch_gestures_enabled"
    private const val externalPlayerEnabledKey = "external_player_enabled"
    private const val externalPlayerForwardSubtitlesKey = "external_player_forward_subtitles"
    private const val externalPlayerSendSkipSegmentsKey = "external_player_send_skip_segments"
    private const val externalPlayerIdKey = "external_player_id"
    private const val preferredAudioLanguageKey = "preferred_audio_language"
    private const val secondaryPreferredAudioLanguageKey = "secondary_preferred_audio_language"
    private const val preferredSubtitleLanguageKey = "preferred_subtitle_language"
    private const val secondaryPreferredSubtitleLanguageKey = "secondary_preferred_subtitle_language"
    private const val subtitleTextColorKey = "subtitle_text_color"
    private const val subtitleBackgroundColorKey = "subtitle_background_color"
    private const val subtitleOutlineColorKey = "subtitle_outline_color"
    private const val subtitleOutlineEnabledKey = "subtitle_outline_enabled"
    private const val subtitleOutlineWidthKey = "subtitle_outline_width"
    private const val subtitleBoldKey = "subtitle_bold"
    private const val subtitleFontSizeSpKey = "subtitle_font_size_sp"
    private const val subtitleBottomOffsetKey = "subtitle_bottom_offset"
    private const val subtitleStripSdhKey = "subtitle_strip_sdh"
    private const val subtitleUseForcedSubtitlesKey = "subtitle_use_forced_subtitles"
    private const val subtitleShowOnlyPreferredLanguagesKey = "subtitle_show_only_preferred_languages"
    private const val addonSubtitleStartupModeKey = "addon_subtitle_startup_mode"
    private const val streamReuseLastLinkEnabledKey = "stream_reuse_last_link_enabled"
    private const val streamReuseLastLinkCacheHoursKey = "stream_reuse_last_link_cache_hours"
    private const val androidPlaybackEngineKey = "android_playback_engine"
    private const val androidLibmpvVideoOutputKey = "android_libmpv_video_output"
    private const val androidLibmpvHardwareDecodingEnabledKey = "android_libmpv_hardware_decoding_enabled"
    private const val androidLibmpvYuv420pEnabledKey = "android_libmpv_yuv420p_enabled"
    private const val decoderPriorityKey = "decoder_priority"
    private const val mapDV7ToHevcKey = "map_dv7_to_hevc"
    private const val tunnelingEnabledKey = "tunneling_enabled"
    private const val streamAutoPlayModeKey = "stream_auto_play_mode"
    private const val streamAutoPlaySourceKey = "stream_auto_play_source"
    private const val streamAutoPlaySelectedAddonsKey = "stream_auto_play_selected_addons"
    private const val streamAutoPlaySelectedPluginsKey = "stream_auto_play_selected_plugins"
    private const val streamAutoPlayRegexKey = "stream_auto_play_regex"
    private const val streamAutoPlayTimeoutSecondsKey = "stream_auto_play_timeout_seconds"
    private const val skipIntroEnabledKey = "skip_intro_enabled"
    private const val animeSkipEnabledKey = "animeskip_enabled"
    private const val animeSkipClientIdKey = "animeskip_client_id"
    private const val introDbApiKeyKey = "introdb_api_key"
    private const val introSubmitEnabledKey = "intro_submit_enabled"
    private const val streamAutoPlayNextEpisodeEnabledKey = "stream_auto_play_next_episode_enabled"
    private const val streamAutoPlayNextEpisodeFallbackEnabledKey = "stream_auto_play_next_episode_fallback_enabled"
    private const val streamAutoPlayPreferBingeGroupKey = "stream_auto_play_prefer_binge_group"
    private const val streamAutoPlayReuseBingeGroupKey = "stream_auto_play_reuse_binge_group"
    private const val nextEpisodeThresholdModeKey = "next_episode_threshold_mode"
    private const val nextEpisodeThresholdPercentKey = "next_episode_threshold_percent_v2"
    private const val nextEpisodeThresholdMinutesBeforeEndKey = "next_episode_threshold_minutes_before_end_v2"
    private const val useLibassKey = "use_libass"
    private const val libassRenderTypeKey = "libass_render_type"
    private const val iosVideoOutputPresetKey = "ios_video_output_preset"
    private const val iosToneMappingModeKey = "ios_tone_mapping_mode"
    private const val iosTargetPrimariesKey = "ios_target_primaries"
    private const val iosTargetTransferKey = "ios_target_transfer"
    private const val iosHardwareDecoderModeKey = "ios_hardware_decoder_mode"
    private const val iosAudioOutputModeKey = "ios_audio_output_mode"
    private const val iosExtendedDynamicRangeEnabledKey = "ios_extended_dynamic_range_enabled"
    private const val iosTargetColorspaceHintEnabledKey = "ios_target_colorspace_hint_enabled"
    private const val iosHdrComputePeakEnabledKey = "ios_hdr_compute_peak_enabled"
    private const val iosDebandEnabledKey = "ios_deband_enabled"
    private const val iosInterpolationEnabledKey = "ios_interpolation_enabled"
    private const val iosBrightnessKey = "ios_brightness"
    private const val iosContrastKey = "ios_contrast"
    private const val iosSaturationKey = "ios_saturation"
    private const val iosGammaKey = "ios_gamma"
    private val syncedBooleanKeys = listOf(
        "show_player_loading_status",
        "pause_overlay_enabled",
        "auto_skip_movie_credits",
        "auto_skip_post_credits",
        "preload_next_episode_sources",
        "auto_switch_playback_engine_on_error",
        "stream_auto_play_fallback_on_failure",
        "remember_brightness",
        "android_exo_chapters_enabled",
        "chapter_title_enabled",
        "remember_audio_delay_per_device",
        "persist_audio_amplification",
        "downmix_enabled",
        "maintain_original_audio_on_downmix",
        "still_watching_enabled",
    )
    private val syncedIntKeys = listOf(
        "stream_auto_play_fallback_max_sources",
        "stream_auto_play_fallback_startup_timeout_seconds",
        "audio_amplification_db",
        "center_mix_level_db",
        "still_watching_episode_threshold",
    )
    private val syncedStringKeys = listOf(
        "subtitle_appearance",
        "subtitle_ass_style",
        "audio_output_channels",
        "night_mode",
    )
    private const val autoSkipSegmentTypesKey = "auto_skip_segment_types"
    private val syncKeys = listOf(
        showLoadingOverlayKey,
        showParentalGuideKey,
        resizeModeKey,
        holdToSpeedEnabledKey,
        holdToSpeedValueKey,
        touchGesturesEnabledKey,
        externalPlayerEnabledKey,
        externalPlayerForwardSubtitlesKey,
        externalPlayerSendSkipSegmentsKey,
        externalPlayerIdKey,
        preferredAudioLanguageKey,
        secondaryPreferredAudioLanguageKey,
        preferredSubtitleLanguageKey,
        secondaryPreferredSubtitleLanguageKey,
        subtitleTextColorKey,
        subtitleBackgroundColorKey,
        subtitleOutlineColorKey,
        subtitleOutlineEnabledKey,
        subtitleOutlineWidthKey,
        subtitleBoldKey,
        subtitleFontSizeSpKey,
        subtitleBottomOffsetKey,
        subtitleStripSdhKey,
        subtitleUseForcedSubtitlesKey,
        subtitleShowOnlyPreferredLanguagesKey,
        addonSubtitleStartupModeKey,
        streamReuseLastLinkEnabledKey,
        streamReuseLastLinkCacheHoursKey,
        androidPlaybackEngineKey,
        androidLibmpvVideoOutputKey,
        androidLibmpvHardwareDecodingEnabledKey,
        androidLibmpvYuv420pEnabledKey,
        decoderPriorityKey,
        mapDV7ToHevcKey,
        tunnelingEnabledKey,
        streamAutoPlayModeKey,
        streamAutoPlaySourceKey,
        streamAutoPlaySelectedAddonsKey,
        streamAutoPlaySelectedPluginsKey,
        streamAutoPlayRegexKey,
        streamAutoPlayTimeoutSecondsKey,
        skipIntroEnabledKey,
        animeSkipEnabledKey,
        animeSkipClientIdKey,
        introDbApiKeyKey,
        introSubmitEnabledKey,
        streamAutoPlayNextEpisodeEnabledKey,
        streamAutoPlayNextEpisodeFallbackEnabledKey,
        streamAutoPlayPreferBingeGroupKey,
        streamAutoPlayReuseBingeGroupKey,
        nextEpisodeThresholdModeKey,
        nextEpisodeThresholdPercentKey,
        nextEpisodeThresholdMinutesBeforeEndKey,
        useLibassKey,
        libassRenderTypeKey,
        iosVideoOutputPresetKey,
        iosToneMappingModeKey,
        iosTargetPrimariesKey,
        iosTargetTransferKey,
        iosHardwareDecoderModeKey,
        iosAudioOutputModeKey,
        iosExtendedDynamicRangeEnabledKey,
        iosTargetColorspaceHintEnabledKey,
        iosHdrComputePeakEnabledKey,
        iosDebandEnabledKey,
        iosInterpolationEnabledKey,
        iosBrightnessKey,
        iosContrastKey,
        iosSaturationKey,
        iosGammaKey,
    ) + syncedBooleanKeys + syncedIntKeys + syncedStringKeys + autoSkipSegmentTypesKey

    actual fun loadShowLoadingOverlay(): Boolean? = loadBoolean(showLoadingOverlayKey)

    actual fun saveShowLoadingOverlay(enabled: Boolean) {
        saveBoolean(showLoadingOverlayKey, enabled)
    }

    actual fun loadShowParentalGuide(): Boolean? = loadBoolean(showParentalGuideKey)

    actual fun saveShowParentalGuide(enabled: Boolean) {
        saveBoolean(showParentalGuideKey, enabled)
    }

    actual fun loadResizeMode(): String? = loadString(resizeModeKey)

    actual fun saveResizeMode(mode: String) {
        saveString(resizeModeKey, mode)
    }

    actual fun loadHoldToSpeedEnabled(): Boolean? = loadBoolean(holdToSpeedEnabledKey)

    actual fun saveHoldToSpeedEnabled(enabled: Boolean) {
        saveBoolean(holdToSpeedEnabledKey, enabled)
    }

    actual fun loadHoldToSpeedValue(): Float? = loadFloat(holdToSpeedValueKey)

    actual fun saveHoldToSpeedValue(speed: Float) {
        saveFloat(holdToSpeedValueKey, speed)
    }

    actual fun loadTouchGesturesEnabled(): Boolean? = loadBoolean(touchGesturesEnabledKey)

    actual fun saveTouchGesturesEnabled(enabled: Boolean) {
        saveBoolean(touchGesturesEnabledKey, enabled)
    }

    actual fun loadExternalPlayerEnabled(): Boolean? = loadBoolean(externalPlayerEnabledKey)

    actual fun saveExternalPlayerEnabled(enabled: Boolean) {
        saveBoolean(externalPlayerEnabledKey, enabled)
    }

    actual fun loadExternalPlayerForwardSubtitles(): Boolean? = loadBoolean(externalPlayerForwardSubtitlesKey)

    actual fun saveExternalPlayerForwardSubtitles(enabled: Boolean) {
        saveBoolean(externalPlayerForwardSubtitlesKey, enabled)
    }

    actual fun loadExternalPlayerSendSkipSegments(): Boolean? = loadBoolean(externalPlayerSendSkipSegmentsKey)

    actual fun saveExternalPlayerSendSkipSegments(enabled: Boolean) {
        saveBoolean(externalPlayerSendSkipSegmentsKey, enabled)
    }

    actual fun loadExternalPlayerId(): String? = loadString(externalPlayerIdKey)

    actual fun saveExternalPlayerId(playerId: String?) {
        saveNullableString(externalPlayerIdKey, playerId)
    }

    actual fun loadPreferredAudioLanguage(): String? = loadString(preferredAudioLanguageKey)

    actual fun savePreferredAudioLanguage(language: String) {
        saveString(preferredAudioLanguageKey, language)
    }

    actual fun loadSecondaryPreferredAudioLanguage(): String? = loadString(secondaryPreferredAudioLanguageKey)

    actual fun saveSecondaryPreferredAudioLanguage(language: String?) {
        saveNullableString(secondaryPreferredAudioLanguageKey, language)
    }

    actual fun loadPreferredSubtitleLanguage(): String? = loadString(preferredSubtitleLanguageKey)

    actual fun savePreferredSubtitleLanguage(language: String) {
        saveString(preferredSubtitleLanguageKey, language)
    }

    actual fun loadSecondaryPreferredSubtitleLanguage(): String? = loadString(secondaryPreferredSubtitleLanguageKey)

    actual fun saveSecondaryPreferredSubtitleLanguage(language: String?) {
        saveNullableString(secondaryPreferredSubtitleLanguageKey, language)
    }

    actual fun loadSubtitleTextColor(): String? = loadString(subtitleTextColorKey)

    actual fun saveSubtitleTextColor(colorHex: String) {
        saveString(subtitleTextColorKey, colorHex)
    }

    actual fun loadSubtitleBackgroundColor(): String? = loadString(subtitleBackgroundColorKey)

    actual fun saveSubtitleBackgroundColor(colorHex: String) {
        saveString(subtitleBackgroundColorKey, colorHex)
    }

    actual fun loadSubtitleOutlineColor(): String? = loadString(subtitleOutlineColorKey)

    actual fun saveSubtitleOutlineColor(colorHex: String) {
        saveString(subtitleOutlineColorKey, colorHex)
    }

    actual fun loadSubtitleOutlineEnabled(): Boolean? = loadBoolean(subtitleOutlineEnabledKey)

    actual fun saveSubtitleOutlineEnabled(enabled: Boolean) {
        saveBoolean(subtitleOutlineEnabledKey, enabled)
    }

    actual fun loadSubtitleOutlineWidth(): Int? = loadInt(subtitleOutlineWidthKey)

    actual fun saveSubtitleOutlineWidth(width: Int) {
        saveInt(subtitleOutlineWidthKey, width)
    }

    actual fun loadSubtitleBold(): Boolean? = loadBoolean(subtitleBoldKey)

    actual fun saveSubtitleBold(enabled: Boolean) {
        saveBoolean(subtitleBoldKey, enabled)
    }

    actual fun loadSubtitleFontSizeSp(): Int? = loadInt(subtitleFontSizeSpKey)

    actual fun saveSubtitleFontSizeSp(fontSizeSp: Int) {
        saveInt(subtitleFontSizeSpKey, fontSizeSp)
    }

    actual fun loadSubtitleBottomOffset(): Int? = loadInt(subtitleBottomOffsetKey)

    actual fun saveSubtitleBottomOffset(bottomOffset: Int) {
        saveInt(subtitleBottomOffsetKey, bottomOffset)
    }

    actual fun loadSubtitleStripSdh(): Boolean? = loadBoolean(subtitleStripSdhKey)

    actual fun saveSubtitleStripSdh(enabled: Boolean) {
        saveBoolean(subtitleStripSdhKey, enabled)
    }

    actual fun loadSubtitleUseForcedSubtitles(): Boolean? = loadBoolean(subtitleUseForcedSubtitlesKey)

    actual fun saveSubtitleUseForcedSubtitles(enabled: Boolean) {
        saveBoolean(subtitleUseForcedSubtitlesKey, enabled)
    }

    actual fun loadSubtitleShowOnlyPreferredLanguages(): Boolean? = loadBoolean(subtitleShowOnlyPreferredLanguagesKey)

    actual fun saveSubtitleShowOnlyPreferredLanguages(enabled: Boolean) {
        saveBoolean(subtitleShowOnlyPreferredLanguagesKey, enabled)
    }

    fun loadAddonSubtitleStartupMode(): String? = loadString(addonSubtitleStartupModeKey)

    fun saveAddonSubtitleStartupMode(mode: String) {
        saveString(addonSubtitleStartupModeKey, mode)
    }

    actual fun loadStreamReuseLastLinkEnabled(): Boolean? = loadBoolean(streamReuseLastLinkEnabledKey)

    actual fun saveStreamReuseLastLinkEnabled(enabled: Boolean) {
        saveBoolean(streamReuseLastLinkEnabledKey, enabled)
    }

    actual fun loadStreamReuseLastLinkCacheHours(): Int? = loadInt(streamReuseLastLinkCacheHoursKey)

    actual fun saveStreamReuseLastLinkCacheHours(hours: Int) {
        saveInt(streamReuseLastLinkCacheHoursKey, hours)
    }

    actual fun loadAndroidPlaybackEngine(): String? = loadString(androidPlaybackEngineKey)

    actual fun saveAndroidPlaybackEngine(engine: String) {
        saveString(androidPlaybackEngineKey, engine)
    }

    actual fun loadAndroidLibmpvVideoOutput(): String? = loadString(androidLibmpvVideoOutputKey)

    actual fun saveAndroidLibmpvVideoOutput(output: String) {
        saveString(androidLibmpvVideoOutputKey, output)
    }

    actual fun loadAndroidLibmpvHardwareDecodingEnabled(): Boolean? =
        loadBoolean(androidLibmpvHardwareDecodingEnabledKey)

    actual fun saveAndroidLibmpvHardwareDecodingEnabled(enabled: Boolean) {
        saveBoolean(androidLibmpvHardwareDecodingEnabledKey, enabled)
    }

    actual fun loadAndroidLibmpvYuv420pEnabled(): Boolean? = loadBoolean(androidLibmpvYuv420pEnabledKey)

    actual fun saveAndroidLibmpvYuv420pEnabled(enabled: Boolean) {
        saveBoolean(androidLibmpvYuv420pEnabledKey, enabled)
    }

    actual fun loadDecoderPriority(): Int? = loadInt(decoderPriorityKey)

    actual fun saveDecoderPriority(priority: Int) {
        saveInt(decoderPriorityKey, priority)
    }

    actual fun loadMapDV7ToHevc(): Boolean? = loadBoolean(mapDV7ToHevcKey)

    actual fun saveMapDV7ToHevc(enabled: Boolean) {
        saveBoolean(mapDV7ToHevcKey, enabled)
    }

    actual fun loadTunnelingEnabled(): Boolean? = loadBoolean(tunnelingEnabledKey)

    actual fun saveTunnelingEnabled(enabled: Boolean) {
        saveBoolean(tunnelingEnabledKey, enabled)
    }

    actual fun loadStreamAutoPlayMode(): String? = loadString(streamAutoPlayModeKey)

    actual fun saveStreamAutoPlayMode(mode: String) {
        saveString(streamAutoPlayModeKey, mode)
    }

    actual fun loadStreamAutoPlaySource(): String? = loadString(streamAutoPlaySourceKey)

    actual fun saveStreamAutoPlaySource(source: String) {
        saveString(streamAutoPlaySourceKey, source)
    }

    actual fun loadStreamAutoPlaySelectedAddons(): Set<String>? = loadStringSet(streamAutoPlaySelectedAddonsKey)

    actual fun saveStreamAutoPlaySelectedAddons(addons: Set<String>) {
        saveStringSet(streamAutoPlaySelectedAddonsKey, addons)
    }

    actual fun loadStreamAutoPlaySelectedPlugins(): Set<String>? = loadStringSet(streamAutoPlaySelectedPluginsKey)

    actual fun saveStreamAutoPlaySelectedPlugins(plugins: Set<String>) {
        saveStringSet(streamAutoPlaySelectedPluginsKey, plugins)
    }

    actual fun loadStreamAutoPlayRegex(): String? = loadString(streamAutoPlayRegexKey)

    actual fun saveStreamAutoPlayRegex(regex: String) {
        saveString(streamAutoPlayRegexKey, regex)
    }

    actual fun loadStreamAutoPlayTimeoutSeconds(): Int? = loadInt(streamAutoPlayTimeoutSecondsKey)

    actual fun saveStreamAutoPlayTimeoutSeconds(seconds: Int) {
        saveInt(streamAutoPlayTimeoutSecondsKey, seconds)
    }

    actual fun loadSkipIntroEnabled(): Boolean? = loadBoolean(skipIntroEnabledKey)

    actual fun saveSkipIntroEnabled(enabled: Boolean) {
        saveBoolean(skipIntroEnabledKey, enabled)
    }

    actual fun loadAnimeSkipEnabled(): Boolean? = loadBoolean(animeSkipEnabledKey)

    actual fun saveAnimeSkipEnabled(enabled: Boolean) {
        saveBoolean(animeSkipEnabledKey, enabled)
    }

    actual fun loadAnimeSkipClientId(): String? = loadString(animeSkipClientIdKey)

    actual fun saveAnimeSkipClientId(clientId: String) {
        saveString(animeSkipClientIdKey, clientId)
    }

    actual fun loadIntroDbApiKey(): String? = loadString(introDbApiKeyKey)

    actual fun saveIntroDbApiKey(apiKey: String) {
        saveString(introDbApiKeyKey, apiKey)
    }

    actual fun loadIntroSubmitEnabled(): Boolean? = loadBoolean(introSubmitEnabledKey)

    actual fun saveIntroSubmitEnabled(enabled: Boolean) {
        saveBoolean(introSubmitEnabledKey, enabled)
    }

    actual fun loadStreamAutoPlayNextEpisodeEnabled(): Boolean? = loadBoolean(streamAutoPlayNextEpisodeEnabledKey)

    actual fun saveStreamAutoPlayNextEpisodeEnabled(enabled: Boolean) {
        saveBoolean(streamAutoPlayNextEpisodeEnabledKey, enabled)
    }

    actual fun loadStreamAutoPlayNextEpisodeFallbackEnabled(): Boolean? =
        loadBoolean(streamAutoPlayNextEpisodeFallbackEnabledKey)

    actual fun saveStreamAutoPlayNextEpisodeFallbackEnabled(enabled: Boolean) {
        saveBoolean(streamAutoPlayNextEpisodeFallbackEnabledKey, enabled)
    }

    actual fun loadStreamAutoPlayPreferBingeGroup(): Boolean? = loadBoolean(streamAutoPlayPreferBingeGroupKey)

    actual fun saveStreamAutoPlayPreferBingeGroup(enabled: Boolean) {
        saveBoolean(streamAutoPlayPreferBingeGroupKey, enabled)
    }

    actual fun loadStreamAutoPlayReuseBingeGroup(): Boolean? = loadBoolean(streamAutoPlayReuseBingeGroupKey)

    actual fun saveStreamAutoPlayReuseBingeGroup(enabled: Boolean) {
        saveBoolean(streamAutoPlayReuseBingeGroupKey, enabled)
    }

    actual fun loadNextEpisodeThresholdMode(): String? = loadString(nextEpisodeThresholdModeKey)

    actual fun saveNextEpisodeThresholdMode(mode: String) {
        saveString(nextEpisodeThresholdModeKey, mode)
    }

    actual fun loadNextEpisodeThresholdPercent(): Float? = loadFloat(nextEpisodeThresholdPercentKey)

    actual fun saveNextEpisodeThresholdPercent(percent: Float) {
        saveFloat(nextEpisodeThresholdPercentKey, percent)
    }

    actual fun loadNextEpisodeThresholdMinutesBeforeEnd(): Float? = loadFloat(nextEpisodeThresholdMinutesBeforeEndKey)

    actual fun saveNextEpisodeThresholdMinutesBeforeEnd(minutes: Float) {
        saveFloat(nextEpisodeThresholdMinutesBeforeEndKey, minutes)
    }

    actual fun loadUseLibass(): Boolean? = loadBoolean(useLibassKey)

    actual fun saveUseLibass(enabled: Boolean) {
        saveBoolean(useLibassKey, enabled)
    }

    actual fun loadLibassRenderType(): String? = loadString(libassRenderTypeKey)

    actual fun saveLibassRenderType(renderType: String) {
        saveString(libassRenderTypeKey, renderType)
    }

    actual fun loadIosVideoOutputPreset(): String? = loadString(iosVideoOutputPresetKey)

    actual fun saveIosVideoOutputPreset(preset: String) {
        saveString(iosVideoOutputPresetKey, preset)
    }

    actual fun loadIosToneMappingMode(): String? = loadString(iosToneMappingModeKey)

    actual fun saveIosToneMappingMode(mode: String) {
        saveString(iosToneMappingModeKey, mode)
    }

    actual fun loadIosTargetPrimaries(): String? = loadString(iosTargetPrimariesKey)

    actual fun saveIosTargetPrimaries(primaries: String) {
        saveString(iosTargetPrimariesKey, primaries)
    }

    actual fun loadIosTargetTransfer(): String? = loadString(iosTargetTransferKey)

    actual fun saveIosTargetTransfer(transfer: String) {
        saveString(iosTargetTransferKey, transfer)
    }

    actual fun loadIosHardwareDecoderMode(): String? = loadString(iosHardwareDecoderModeKey)

    actual fun saveIosHardwareDecoderMode(mode: String) {
        saveString(iosHardwareDecoderModeKey, mode)
    }

    actual fun loadIosAudioOutputMode(): String? = loadString(iosAudioOutputModeKey)

    actual fun saveIosAudioOutputMode(mode: String) {
        saveString(iosAudioOutputModeKey, mode)
    }

    actual fun loadIosExtendedDynamicRangeEnabled(): Boolean? = loadBoolean(iosExtendedDynamicRangeEnabledKey)

    actual fun saveIosExtendedDynamicRangeEnabled(enabled: Boolean) {
        saveBoolean(iosExtendedDynamicRangeEnabledKey, enabled)
    }

    actual fun loadIosTargetColorspaceHintEnabled(): Boolean? = loadBoolean(iosTargetColorspaceHintEnabledKey)

    actual fun saveIosTargetColorspaceHintEnabled(enabled: Boolean) {
        saveBoolean(iosTargetColorspaceHintEnabledKey, enabled)
    }

    actual fun loadIosHdrComputePeakEnabled(): Boolean? = loadBoolean(iosHdrComputePeakEnabledKey)

    actual fun saveIosHdrComputePeakEnabled(enabled: Boolean) {
        saveBoolean(iosHdrComputePeakEnabledKey, enabled)
    }

    actual fun loadIosDebandEnabled(): Boolean? = loadBoolean(iosDebandEnabledKey)

    actual fun saveIosDebandEnabled(enabled: Boolean) {
        saveBoolean(iosDebandEnabledKey, enabled)
    }

    actual fun loadIosInterpolationEnabled(): Boolean? = loadBoolean(iosInterpolationEnabledKey)

    actual fun saveIosInterpolationEnabled(enabled: Boolean) {
        saveBoolean(iosInterpolationEnabledKey, enabled)
    }

    actual fun loadIosBrightness(): Int? = loadInt(iosBrightnessKey)

    actual fun saveIosBrightness(value: Int) {
        saveInt(iosBrightnessKey, value)
    }

    actual fun loadIosContrast(): Int? = loadInt(iosContrastKey)

    actual fun saveIosContrast(value: Int) {
        saveInt(iosContrastKey, value)
    }

    actual fun loadIosSaturation(): Int? = loadInt(iosSaturationKey)

    actual fun saveIosSaturation(value: Int) {
        saveInt(iosSaturationKey, value)
    }

    actual fun loadIosGamma(): Int? = loadInt(iosGammaKey)

    actual fun saveIosGamma(value: Int) {
        saveInt(iosGammaKey, value)
    }

    actual fun loadPlaybackBrightness(): Float? = loadFloat("playback_brightness")

    actual fun savePlaybackBrightness(level: Float) {
        saveFloat("playback_brightness", level)
    }

    actual fun loadUseLegacyPlayerLayout(): Boolean? = loadBoolean("use_legacy_player_layout")

    actual fun saveUseLegacyPlayerLayout(enabled: Boolean) {
        saveBoolean("use_legacy_player_layout", enabled)
    }

    actual fun loadShowPlayerLoadingStatus(): Boolean? = loadBoolean("show_player_loading_status")

    actual fun saveShowPlayerLoadingStatus(enabled: Boolean) {
        saveBoolean("show_player_loading_status", enabled)
    }

    actual fun loadPauseOverlayEnabled(): Boolean? = loadBoolean("pause_overlay_enabled")

    actual fun savePauseOverlayEnabled(enabled: Boolean) {
        saveBoolean("pause_overlay_enabled", enabled)
    }

    actual fun loadExoNativeMemoryEnabled(): Boolean? = loadBoolean("exo_native_memory_enabled")

    actual fun saveExoNativeMemoryEnabled(enabled: Boolean) {
        saveBoolean("exo_native_memory_enabled", enabled)
    }

    actual fun loadVodCacheEnabled(): Boolean? = loadBoolean("vod_cache_enabled")

    actual fun saveVodCacheEnabled(enabled: Boolean) {
        saveBoolean("vod_cache_enabled", enabled)
    }

    actual fun loadVodCacheSizeMode(): String? = loadString("vod_cache_size_mode")

    actual fun saveVodCacheSizeMode(mode: String) {
        saveString("vod_cache_size_mode", mode)
    }

    actual fun loadVodCacheSizeMb(): Int? = loadInt("vod_cache_size_mb")

    actual fun saveVodCacheSizeMb(sizeMb: Int) {
        saveInt("vod_cache_size_mb", sizeMb)
    }

    actual fun loadBufferEngineEnabled(): Boolean? = loadBoolean("buffer_engine_enabled")

    actual fun saveBufferEngineEnabled(enabled: Boolean) {
        saveBoolean("buffer_engine_enabled", enabled)
    }

    actual fun loadMinBufferMs(): Int? = loadInt("min_buffer_ms")

    actual fun saveMinBufferMs(value: Int) {
        saveInt("min_buffer_ms", value)
    }

    actual fun loadMaxBufferMs(): Int? = loadInt("max_buffer_ms")

    actual fun saveMaxBufferMs(value: Int) {
        saveInt("max_buffer_ms", value)
    }

    actual fun loadBufferForPlaybackMs(): Int? = loadInt("buffer_for_playback_ms")

    actual fun saveBufferForPlaybackMs(value: Int) {
        saveInt("buffer_for_playback_ms", value)
    }

    actual fun loadBufferForPlaybackAfterRebufferMs(): Int? = loadInt("buffer_for_playback_after_rebuffer_ms")

    actual fun saveBufferForPlaybackAfterRebufferMs(value: Int) {
        saveInt("buffer_for_playback_after_rebuffer_ms", value)
    }

    actual fun loadBackBufferDurationMs(): Int? = loadInt("back_buffer_duration_ms")

    actual fun saveBackBufferDurationMs(value: Int) {
        saveInt("back_buffer_duration_ms", value)
    }

    actual fun loadTargetBufferSizeMb(): Int? = loadInt("target_buffer_size_mb")

    actual fun saveTargetBufferSizeMb(value: Int) {
        saveInt("target_buffer_size_mb", value)
    }

    actual fun loadAutoSkipMovieCredits(): Boolean? = loadBoolean("auto_skip_movie_credits")

    actual fun saveAutoSkipMovieCredits(enabled: Boolean) {
        saveBoolean("auto_skip_movie_credits", enabled)
    }

    actual fun loadAutoSkipSegmentTypes(): Set<String>? = loadStringSet(autoSkipSegmentTypesKey)

    actual fun saveAutoSkipSegmentTypes(types: Set<String>) {
        saveStringSet(autoSkipSegmentTypesKey, types)
    }

    actual fun loadAutoSkipPostCredits(): Boolean? = loadBoolean("auto_skip_post_credits")

    actual fun saveAutoSkipPostCredits(enabled: Boolean) {
        saveBoolean("auto_skip_post_credits", enabled)
    }

    actual fun loadPreloadNextEpisodeSources(): Boolean? = loadBoolean("preload_next_episode_sources")

    actual fun savePreloadNextEpisodeSources(enabled: Boolean) {
        saveBoolean("preload_next_episode_sources", enabled)
    }

    actual fun loadLibassRenderScale(): String? = loadString("libass_render_scale")

    actual fun saveLibassRenderScale(scale: String) {
        saveString("libass_render_scale", scale)
    }

    actual fun loadPendingExternalPlayback(): String? = loadString("pending_external_playback")

    actual fun savePendingExternalPlayback(value: String?) {
        saveNullableString("pending_external_playback", value)
    }

    actual fun loadAutoSwitchPlaybackEngineOnError(): Boolean? = loadBoolean("auto_switch_playback_engine_on_error")

    actual fun saveAutoSwitchPlaybackEngineOnError(enabled: Boolean) {
        saveBoolean("auto_switch_playback_engine_on_error", enabled)
    }

    actual fun loadStreamAutoPlayFallbackOnFailure(): Boolean? = loadBoolean("stream_auto_play_fallback_on_failure")

    actual fun saveStreamAutoPlayFallbackOnFailure(enabled: Boolean) {
        saveBoolean("stream_auto_play_fallback_on_failure", enabled)
    }

    actual fun loadStreamAutoPlayFallbackMaxSources(): Int? = loadInt("stream_auto_play_fallback_max_sources")

    actual fun saveStreamAutoPlayFallbackMaxSources(count: Int) {
        saveInt("stream_auto_play_fallback_max_sources", count)
    }

    actual fun loadStreamAutoPlayFallbackStartupTimeoutSeconds(): Int? = loadInt("stream_auto_play_fallback_startup_timeout_seconds")

    actual fun saveStreamAutoPlayFallbackStartupTimeoutSeconds(seconds: Int) {
        saveInt("stream_auto_play_fallback_startup_timeout_seconds", seconds)
    }

    actual fun loadRememberBrightness(): Boolean? = loadBoolean("remember_brightness")

    actual fun saveRememberBrightness(enabled: Boolean) {
        saveBoolean("remember_brightness", enabled)
    }

    actual fun loadSubtitleAppearance(): String? = loadString("subtitle_appearance")

    actual fun saveSubtitleAppearance(value: String) {
        saveString("subtitle_appearance", value)
    }

    actual fun loadAssSubtitleStyle(): String? = loadString("subtitle_ass_style")

    actual fun saveAssSubtitleStyle(value: String) {
        saveString("subtitle_ass_style", value)
    }

    actual fun loadAndroidExoChaptersEnabled(): Boolean? = loadBoolean("android_exo_chapters_enabled")

    actual fun saveAndroidExoChaptersEnabled(enabled: Boolean) {
        saveBoolean("android_exo_chapters_enabled", enabled)
    }

    actual fun loadChapterTitleEnabled(): Boolean? = loadBoolean("chapter_title_enabled")

    actual fun saveChapterTitleEnabled(enabled: Boolean) {
        saveBoolean("chapter_title_enabled", enabled)
    }

    actual fun loadRememberAudioDelayPerDevice(): Boolean? = loadBoolean("remember_audio_delay_per_device")

    actual fun saveRememberAudioDelayPerDevice(enabled: Boolean) {
        saveBoolean("remember_audio_delay_per_device", enabled)
    }

    actual fun loadPersistAudioAmplification(): Boolean? = loadBoolean("persist_audio_amplification")

    actual fun savePersistAudioAmplification(enabled: Boolean) {
        saveBoolean("persist_audio_amplification", enabled)
    }

    actual fun loadAudioAmplificationDb(): Int? = loadInt("audio_amplification_db")

    actual fun saveAudioAmplificationDb(db: Int) {
        saveInt("audio_amplification_db", db)
    }

    actual fun loadDownmixEnabled(): Boolean? = loadBoolean("downmix_enabled")

    actual fun saveDownmixEnabled(enabled: Boolean) {
        saveBoolean("downmix_enabled", enabled)
    }

    actual fun loadAudioOutputChannels(): String? = loadString("audio_output_channels")

    actual fun saveAudioOutputChannels(value: String) {
        saveString("audio_output_channels", value)
    }

    actual fun loadMaintainOriginalAudioOnDownmix(): Boolean? = loadBoolean("maintain_original_audio_on_downmix")

    actual fun saveMaintainOriginalAudioOnDownmix(enabled: Boolean) {
        saveBoolean("maintain_original_audio_on_downmix", enabled)
    }

    actual fun loadCenterMixLevelDb(): Int? = loadInt("center_mix_level_db")

    actual fun saveCenterMixLevelDb(db: Int) {
        saveInt("center_mix_level_db", db)
    }

    actual fun loadNightMode(): String? = loadString("night_mode")

    actual fun saveNightMode(value: String) {
        saveString("night_mode", value)
    }

    actual fun loadStillWatchingEnabled(): Boolean? = loadBoolean("still_watching_enabled")

    actual fun saveStillWatchingEnabled(enabled: Boolean) {
        saveBoolean("still_watching_enabled", enabled)
    }

    actual fun loadStillWatchingEpisodeThreshold(): Int? = loadInt("still_watching_episode_threshold")

    actual fun saveStillWatchingEpisodeThreshold(threshold: Int) {
        saveInt("still_watching_episode_threshold", threshold)
    }

    actual fun loadLibassRenderMode(): String? = loadString("libass_render_mode")

    actual fun saveLibassRenderMode(mode: String) {
        saveString("libass_render_mode", mode)
    }

    actual fun exportToSyncPayload(): JsonObject = buildJsonObject {
        loadShowLoadingOverlay()?.let { put(showLoadingOverlayKey, encodeSyncBoolean(it)) }
        loadShowParentalGuide()?.let { put(showParentalGuideKey, encodeSyncBoolean(it)) }
        loadResizeMode()?.let { put(resizeModeKey, encodeSyncString(it)) }
        loadHoldToSpeedEnabled()?.let { put(holdToSpeedEnabledKey, encodeSyncBoolean(it)) }
        loadHoldToSpeedValue()?.let { put(holdToSpeedValueKey, encodeSyncFloat(it)) }
        loadTouchGesturesEnabled()?.let { put(touchGesturesEnabledKey, encodeSyncBoolean(it)) }
        loadExternalPlayerEnabled()?.let { put(externalPlayerEnabledKey, encodeSyncBoolean(it)) }
        loadExternalPlayerForwardSubtitles()?.let { put(externalPlayerForwardSubtitlesKey, encodeSyncBoolean(it)) }
        loadExternalPlayerSendSkipSegments()?.let { put(externalPlayerSendSkipSegmentsKey, encodeSyncBoolean(it)) }
        loadExternalPlayerId()?.let { put(externalPlayerIdKey, encodeSyncString(it)) }
        loadPreferredAudioLanguage()?.let { put(preferredAudioLanguageKey, encodeSyncString(it)) }
        loadSecondaryPreferredAudioLanguage()?.let { put(secondaryPreferredAudioLanguageKey, encodeSyncString(it)) }
        loadPreferredSubtitleLanguage()?.let { put(preferredSubtitleLanguageKey, encodeSyncString(it)) }
        loadSecondaryPreferredSubtitleLanguage()?.let { put(secondaryPreferredSubtitleLanguageKey, encodeSyncString(it)) }
        loadSubtitleTextColor()?.let { put(subtitleTextColorKey, encodeSyncString(it)) }
        loadSubtitleBackgroundColor()?.let { put(subtitleBackgroundColorKey, encodeSyncString(it)) }
        loadSubtitleOutlineColor()?.let { put(subtitleOutlineColorKey, encodeSyncString(it)) }
        loadSubtitleOutlineEnabled()?.let { put(subtitleOutlineEnabledKey, encodeSyncBoolean(it)) }
        loadSubtitleOutlineWidth()?.let { put(subtitleOutlineWidthKey, encodeSyncInt(it)) }
        loadSubtitleBold()?.let { put(subtitleBoldKey, encodeSyncBoolean(it)) }
        loadSubtitleFontSizeSp()?.let { put(subtitleFontSizeSpKey, encodeSyncInt(it)) }
        loadSubtitleBottomOffset()?.let { put(subtitleBottomOffsetKey, encodeSyncInt(it)) }
        loadSubtitleStripSdh()?.let { put(subtitleStripSdhKey, encodeSyncBoolean(it)) }
        loadSubtitleUseForcedSubtitles()?.let { put(subtitleUseForcedSubtitlesKey, encodeSyncBoolean(it)) }
        loadSubtitleShowOnlyPreferredLanguages()?.let {
            put(subtitleShowOnlyPreferredLanguagesKey, encodeSyncBoolean(it))
        }
        loadAddonSubtitleStartupMode()?.let { put(addonSubtitleStartupModeKey, encodeSyncString(it)) }
        loadStreamReuseLastLinkEnabled()?.let { put(streamReuseLastLinkEnabledKey, encodeSyncBoolean(it)) }
        loadStreamReuseLastLinkCacheHours()?.let { put(streamReuseLastLinkCacheHoursKey, encodeSyncInt(it)) }
        loadAndroidPlaybackEngine()?.let { put(androidPlaybackEngineKey, encodeSyncString(it)) }
        loadAndroidLibmpvVideoOutput()?.let { put(androidLibmpvVideoOutputKey, encodeSyncString(it)) }
        loadAndroidLibmpvHardwareDecodingEnabled()?.let {
            put(androidLibmpvHardwareDecodingEnabledKey, encodeSyncBoolean(it))
        }
        loadAndroidLibmpvYuv420pEnabled()?.let { put(androidLibmpvYuv420pEnabledKey, encodeSyncBoolean(it)) }
        loadDecoderPriority()?.let { put(decoderPriorityKey, encodeSyncInt(it)) }
        loadMapDV7ToHevc()?.let { put(mapDV7ToHevcKey, encodeSyncBoolean(it)) }
        loadTunnelingEnabled()?.let { put(tunnelingEnabledKey, encodeSyncBoolean(it)) }
        loadStreamAutoPlayMode()?.let { put(streamAutoPlayModeKey, encodeSyncString(it)) }
        loadStreamAutoPlaySource()?.let { put(streamAutoPlaySourceKey, encodeSyncString(it)) }
        loadStreamAutoPlaySelectedAddons()?.let { put(streamAutoPlaySelectedAddonsKey, encodeSyncStringSet(it)) }
        loadStreamAutoPlaySelectedPlugins()?.let { put(streamAutoPlaySelectedPluginsKey, encodeSyncStringSet(it)) }
        loadStreamAutoPlayRegex()?.let { put(streamAutoPlayRegexKey, encodeSyncString(it)) }
        loadStreamAutoPlayTimeoutSeconds()?.let { put(streamAutoPlayTimeoutSecondsKey, encodeSyncInt(it)) }
        loadSkipIntroEnabled()?.let { put(skipIntroEnabledKey, encodeSyncBoolean(it)) }
        loadAnimeSkipEnabled()?.let { put(animeSkipEnabledKey, encodeSyncBoolean(it)) }
        loadAnimeSkipClientId()?.let { put(animeSkipClientIdKey, encodeSyncString(it)) }
        loadIntroDbApiKey()?.let { put(introDbApiKeyKey, encodeSyncString(it)) }
        loadIntroSubmitEnabled()?.let { put(introSubmitEnabledKey, encodeSyncBoolean(it)) }
        loadStreamAutoPlayNextEpisodeEnabled()?.let { put(streamAutoPlayNextEpisodeEnabledKey, encodeSyncBoolean(it)) }
        loadStreamAutoPlayNextEpisodeFallbackEnabled()?.let { put(streamAutoPlayNextEpisodeFallbackEnabledKey, encodeSyncBoolean(it)) }
        loadStreamAutoPlayPreferBingeGroup()?.let { put(streamAutoPlayPreferBingeGroupKey, encodeSyncBoolean(it)) }
        loadStreamAutoPlayReuseBingeGroup()?.let {
            put(streamAutoPlayReuseBingeGroupKey, encodeSyncBoolean(it))
        }
        loadNextEpisodeThresholdMode()?.let { put(nextEpisodeThresholdModeKey, encodeSyncString(it)) }
        loadNextEpisodeThresholdPercent()?.let { put(nextEpisodeThresholdPercentKey, encodeSyncFloat(it)) }
        loadNextEpisodeThresholdMinutesBeforeEnd()?.let { put(nextEpisodeThresholdMinutesBeforeEndKey, encodeSyncFloat(it)) }
        loadUseLibass()?.let { put(useLibassKey, encodeSyncBoolean(it)) }
        loadLibassRenderType()?.let { put(libassRenderTypeKey, encodeSyncString(it)) }
        loadIosVideoOutputPreset()?.let { put(iosVideoOutputPresetKey, encodeSyncString(it)) }
        loadIosToneMappingMode()?.let { put(iosToneMappingModeKey, encodeSyncString(it)) }
        loadIosTargetPrimaries()?.let { put(iosTargetPrimariesKey, encodeSyncString(it)) }
        loadIosTargetTransfer()?.let { put(iosTargetTransferKey, encodeSyncString(it)) }
        loadIosHardwareDecoderMode()?.let { put(iosHardwareDecoderModeKey, encodeSyncString(it)) }
        loadIosAudioOutputMode()?.let { put(iosAudioOutputModeKey, encodeSyncString(it)) }
        loadIosExtendedDynamicRangeEnabled()?.let {
            put(iosExtendedDynamicRangeEnabledKey, encodeSyncBoolean(it))
        }
        loadIosTargetColorspaceHintEnabled()?.let {
            put(iosTargetColorspaceHintEnabledKey, encodeSyncBoolean(it))
        }
        loadIosHdrComputePeakEnabled()?.let { put(iosHdrComputePeakEnabledKey, encodeSyncBoolean(it)) }
        loadIosDebandEnabled()?.let { put(iosDebandEnabledKey, encodeSyncBoolean(it)) }
        loadIosInterpolationEnabled()?.let { put(iosInterpolationEnabledKey, encodeSyncBoolean(it)) }
        loadIosBrightness()?.let { put(iosBrightnessKey, encodeSyncInt(it)) }
        loadIosContrast()?.let { put(iosContrastKey, encodeSyncInt(it)) }
        loadIosSaturation()?.let { put(iosSaturationKey, encodeSyncInt(it)) }
        loadIosGamma()?.let { put(iosGammaKey, encodeSyncInt(it)) }
        syncedBooleanKeys.forEach { key -> loadBoolean(key)?.let { put(key, encodeSyncBoolean(it)) } }
        syncedIntKeys.forEach { key -> loadInt(key)?.let { put(key, encodeSyncInt(it)) } }
        syncedStringKeys.forEach { key -> loadString(key)?.let { put(key, encodeSyncString(it)) } }
        loadAutoSkipSegmentTypes()?.let { put(autoSkipSegmentTypesKey, encodeSyncStringSet(it)) }
    }

    actual fun replaceFromSyncPayload(payload: JsonObject) {
        syncKeys.forEach { DesktopPreferences.remove(preferencesName, ProfileScopedKey.of(it)) }

        payload.decodeSyncBoolean(showLoadingOverlayKey)?.let(::saveShowLoadingOverlay)
        payload.decodeSyncBoolean(showParentalGuideKey)?.let(::saveShowParentalGuide)
        payload.decodeSyncString(resizeModeKey)?.let(::saveResizeMode)
        payload.decodeSyncBoolean(holdToSpeedEnabledKey)?.let(::saveHoldToSpeedEnabled)
        payload.decodeSyncFloat(holdToSpeedValueKey)?.let(::saveHoldToSpeedValue)
        payload.decodeSyncBoolean(touchGesturesEnabledKey)?.let(::saveTouchGesturesEnabled)
        payload.decodeSyncBoolean(externalPlayerEnabledKey)?.let(::saveExternalPlayerEnabled)
        payload.decodeSyncBoolean(externalPlayerForwardSubtitlesKey)?.let(::saveExternalPlayerForwardSubtitles)
        payload.decodeSyncBoolean(externalPlayerSendSkipSegmentsKey)?.let(::saveExternalPlayerSendSkipSegments)
        payload.decodeSyncString(externalPlayerIdKey)?.let(::saveExternalPlayerId)
        payload.decodeSyncString(preferredAudioLanguageKey)?.let(::savePreferredAudioLanguage)
        payload.decodeSyncString(secondaryPreferredAudioLanguageKey)?.let(::saveSecondaryPreferredAudioLanguage)
        payload.decodeSyncString(preferredSubtitleLanguageKey)?.let(::savePreferredSubtitleLanguage)
        payload.decodeSyncString(secondaryPreferredSubtitleLanguageKey)?.let(::saveSecondaryPreferredSubtitleLanguage)
        payload.decodeSyncString(subtitleTextColorKey)?.let(::saveSubtitleTextColor)
        payload.decodeSyncString(subtitleBackgroundColorKey)?.let(::saveSubtitleBackgroundColor)
        payload.decodeSyncString(subtitleOutlineColorKey)?.let(::saveSubtitleOutlineColor)
        payload.decodeSyncBoolean(subtitleOutlineEnabledKey)?.let(::saveSubtitleOutlineEnabled)
        payload.decodeSyncInt(subtitleOutlineWidthKey)?.let(::saveSubtitleOutlineWidth)
        payload.decodeSyncBoolean(subtitleBoldKey)?.let(::saveSubtitleBold)
        payload.decodeSyncInt(subtitleFontSizeSpKey)?.let(::saveSubtitleFontSizeSp)
        payload.decodeSyncInt(subtitleBottomOffsetKey)?.let(::saveSubtitleBottomOffset)
        payload.decodeSyncBoolean(subtitleStripSdhKey)?.let(::saveSubtitleStripSdh)
        payload.decodeSyncBoolean(subtitleUseForcedSubtitlesKey)?.let(::saveSubtitleUseForcedSubtitles)
        payload.decodeSyncBoolean(subtitleShowOnlyPreferredLanguagesKey)
            ?.let(::saveSubtitleShowOnlyPreferredLanguages)
        payload.decodeSyncString(addonSubtitleStartupModeKey)?.let(::saveAddonSubtitleStartupMode)
        payload.decodeSyncBoolean(streamReuseLastLinkEnabledKey)?.let(::saveStreamReuseLastLinkEnabled)
        payload.decodeSyncInt(streamReuseLastLinkCacheHoursKey)?.let(::saveStreamReuseLastLinkCacheHours)
        payload.decodeSyncString(androidPlaybackEngineKey)?.let(::saveAndroidPlaybackEngine)
        payload.decodeSyncString(androidLibmpvVideoOutputKey)?.let(::saveAndroidLibmpvVideoOutput)
        payload.decodeSyncBoolean(androidLibmpvHardwareDecodingEnabledKey)
            ?.let(::saveAndroidLibmpvHardwareDecodingEnabled)
        payload.decodeSyncBoolean(androidLibmpvYuv420pEnabledKey)?.let(::saveAndroidLibmpvYuv420pEnabled)
        payload.decodeSyncInt(decoderPriorityKey)?.let(::saveDecoderPriority)
        payload.decodeSyncBoolean(mapDV7ToHevcKey)?.let(::saveMapDV7ToHevc)
        payload.decodeSyncBoolean(tunnelingEnabledKey)?.let(::saveTunnelingEnabled)
        payload.decodeSyncString(streamAutoPlayModeKey)?.let(::saveStreamAutoPlayMode)
        payload.decodeSyncString(streamAutoPlaySourceKey)?.let(::saveStreamAutoPlaySource)
        payload.decodeSyncStringSet(streamAutoPlaySelectedAddonsKey)?.let(::saveStreamAutoPlaySelectedAddons)
        payload.decodeSyncStringSet(streamAutoPlaySelectedPluginsKey)?.let(::saveStreamAutoPlaySelectedPlugins)
        payload.decodeSyncString(streamAutoPlayRegexKey)?.let(::saveStreamAutoPlayRegex)
        payload.decodeSyncInt(streamAutoPlayTimeoutSecondsKey)?.let(::saveStreamAutoPlayTimeoutSeconds)
        payload.decodeSyncBoolean(skipIntroEnabledKey)?.let(::saveSkipIntroEnabled)
        payload.decodeSyncBoolean(animeSkipEnabledKey)?.let(::saveAnimeSkipEnabled)
        payload.decodeSyncString(animeSkipClientIdKey)?.let(::saveAnimeSkipClientId)
        payload.decodeSyncString(introDbApiKeyKey)?.let(::saveIntroDbApiKey)
        payload.decodeSyncBoolean(introSubmitEnabledKey)?.let(::saveIntroSubmitEnabled)
        payload.decodeSyncBoolean(streamAutoPlayNextEpisodeEnabledKey)?.let(::saveStreamAutoPlayNextEpisodeEnabled)
        payload.decodeSyncBoolean(streamAutoPlayNextEpisodeFallbackEnabledKey)?.let(::saveStreamAutoPlayNextEpisodeFallbackEnabled)

        payload.decodeSyncBoolean(streamAutoPlayPreferBingeGroupKey)?.let(::saveStreamAutoPlayPreferBingeGroup)
        payload.decodeSyncBoolean(streamAutoPlayReuseBingeGroupKey)?.let(::saveStreamAutoPlayReuseBingeGroup)
        payload.decodeSyncString(nextEpisodeThresholdModeKey)?.let(::saveNextEpisodeThresholdMode)
        payload.decodeSyncFloat(nextEpisodeThresholdPercentKey)?.let(::saveNextEpisodeThresholdPercent)
        payload.decodeSyncFloat(nextEpisodeThresholdMinutesBeforeEndKey)?.let(::saveNextEpisodeThresholdMinutesBeforeEnd)
        payload.decodeSyncBoolean(useLibassKey)?.let(::saveUseLibass)
        payload.decodeSyncString(libassRenderTypeKey)?.let(::saveLibassRenderType)
        payload.decodeSyncString(iosVideoOutputPresetKey)?.let(::saveIosVideoOutputPreset)
        payload.decodeSyncString(iosToneMappingModeKey)?.let(::saveIosToneMappingMode)
        payload.decodeSyncString(iosTargetPrimariesKey)?.let(::saveIosTargetPrimaries)
        payload.decodeSyncString(iosTargetTransferKey)?.let(::saveIosTargetTransfer)
        payload.decodeSyncString(iosHardwareDecoderModeKey)?.let(::saveIosHardwareDecoderMode)
        payload.decodeSyncString(iosAudioOutputModeKey)?.let(::saveIosAudioOutputMode)
        payload.decodeSyncBoolean(iosExtendedDynamicRangeEnabledKey)?.let(::saveIosExtendedDynamicRangeEnabled)
        payload.decodeSyncBoolean(iosTargetColorspaceHintEnabledKey)
            ?.let(::saveIosTargetColorspaceHintEnabled)
        payload.decodeSyncBoolean(iosHdrComputePeakEnabledKey)?.let(::saveIosHdrComputePeakEnabled)
        payload.decodeSyncBoolean(iosDebandEnabledKey)?.let(::saveIosDebandEnabled)
        payload.decodeSyncBoolean(iosInterpolationEnabledKey)?.let(::saveIosInterpolationEnabled)
        payload.decodeSyncInt(iosBrightnessKey)?.let(::saveIosBrightness)
        payload.decodeSyncInt(iosContrastKey)?.let(::saveIosContrast)
        payload.decodeSyncInt(iosSaturationKey)?.let(::saveIosSaturation)
        payload.decodeSyncInt(iosGammaKey)?.let(::saveIosGamma)
        syncedBooleanKeys.forEach { key -> payload.decodeSyncBoolean(key)?.let { saveBoolean(key, it) } }
        syncedIntKeys.forEach { key -> payload.decodeSyncInt(key)?.let { saveInt(key, it) } }
        syncedStringKeys.forEach { key -> payload.decodeSyncString(key)?.let { saveString(key, it) } }
        payload.decodeSyncStringSet(autoSkipSegmentTypesKey)?.let(::saveAutoSkipSegmentTypes)
    }

    private fun scopedKey(baseKey: String): String = ProfileScopedKey.of(baseKey)

    private fun loadString(key: String): String? =
        DesktopPreferences.getString(preferencesName, scopedKey(key))

    private fun saveString(key: String, value: String) {
        DesktopPreferences.putString(preferencesName, scopedKey(key), value)
    }

    private fun saveNullableString(key: String, value: String?) {
        if (value.isNullOrBlank()) {
            DesktopPreferences.remove(preferencesName, scopedKey(key))
        } else {
            DesktopPreferences.putString(preferencesName, scopedKey(key), value)
        }
    }

    private fun loadBoolean(key: String): Boolean? =
        DesktopPreferences.getBoolean(preferencesName, scopedKey(key))

    private fun saveBoolean(key: String, value: Boolean) {
        DesktopPreferences.putBoolean(preferencesName, scopedKey(key), value)
    }

    private fun loadInt(key: String): Int? =
        DesktopPreferences.getInt(preferencesName, scopedKey(key))

    private fun saveInt(key: String, value: Int) {
        DesktopPreferences.putInt(preferencesName, scopedKey(key), value)
    }

    private fun loadFloat(key: String): Float? =
        DesktopPreferences.getFloat(preferencesName, scopedKey(key))

    private fun saveFloat(key: String, value: Float) {
        DesktopPreferences.putFloat(preferencesName, scopedKey(key), value)
    }

    private fun loadStringSet(key: String): Set<String>? =
        DesktopPreferences.getStringSet(preferencesName, scopedKey(key))

    private fun saveStringSet(key: String, values: Set<String>) {
        DesktopPreferences.putStringSet(preferencesName, scopedKey(key), values)
    }
}

@Composable
actual fun LockPlayerToLandscape() = Unit

@Composable
actual fun EnterImmersivePlayerMode(keepScreenAwake: Boolean) = Unit

@Composable
actual fun ManagePlayerPictureInPicture(
    isPlaying: Boolean,
    videoSize: IntSize,
) = Unit

@Composable
actual fun rememberIsInPictureInPicture(): Boolean = false

@Composable
internal actual fun rememberPlatformPlayerGestureController(): PlayerGestureController? = null

@Composable
actual fun FullscreenPlayerDialog(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        content()
    }
}

@Composable
actual fun HidePlayerSystemBars() = Unit
