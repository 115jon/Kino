package com.nuvio.app.features.player

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class PlaybackStateBridgeTest {
    @Test
    fun publishes_every_position_to_the_snapshot_and_the_timeline() {
        val bridge = PlaybackStateBridge()
        val ready = PlayerPlaybackSnapshot(
            isLoading = false,
            isPlaying = true,
            durationMs = 120_000L,
            positionMs = 1_000L,
            bufferedPositionMs = 10_000L,
        )

        bridge.publish(ready)
        bridge.publish(ready.copy(positionMs = 1_250L, bufferedPositionMs = 10_250L))

        assertEquals(1_250L, bridge.latestSnapshot.positionMs)
        assertEquals(1_250L, bridge.timeline.value.positionMs)
        assertEquals(10_250L, bridge.timeline.value.bufferedPositionMs)
    }

    @Test
    fun timeline_reflects_semantic_transitions_at_the_same_position() {
        val bridge = PlaybackStateBridge()
        val playing = PlayerPlaybackSnapshot(
            isLoading = false,
            isPlaying = true,
            durationMs = 60_000L,
            positionMs = 10_000L,
        )

        bridge.publish(playing)
        bridge.publish(playing.copy(isPlaying = false))

        assertEquals(10_000L, bridge.timeline.value.positionMs)
        assertFalse(bridge.timeline.value.isPlaying)
    }

    @Test
    fun reset_clears_snapshot_and_timeline() {
        val bridge = PlaybackStateBridge()
        bridge.publish(
            PlayerPlaybackSnapshot(
                isLoading = false,
                isPlaying = true,
                durationMs = 120_000L,
                positionMs = 42_000L,
            ),
        )

        bridge.reset()

        assertEquals(PlayerPlaybackSnapshot(), bridge.latestSnapshot)
        assertEquals(PlayerPlaybackTimeline(), bridge.timeline.value)
    }
}
