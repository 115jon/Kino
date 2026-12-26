# Android phone upgrade check

Use a real phone and a test account with two profiles. Record the phone model, Android version, build IDs and the first failing step. Keep account details, playback URLs and tokens out of reports.

1. On the installed Kino build, sign in, select profile A and note a library title and a setting. Play a long video you can access, stop several minutes in and note the timestamp.
2. Confirm the candidate has the same package and signing certificate as the installed app and an equal or higher version code. The debug APK (`site.x115jon.kino.debug`) can update a matching debug install only. For a release install (`site.x115jon.kino`), wait for a matching signed candidate. Record an unavailable upgrade as blocked.
3. Open the APK and choose **Update**, or run `adb install -r candidate.apk`. Stop if Android offers a separate install or rejects the update. Keep the existing app and its data intact.
4. Open Kino. Confirm the session, profile A, library title and setting survived. If prompted to choose a profile, select A.
5. Open the video from Continue Watching. Choose **Resume** if prompted and compare the starting position with the timestamp from step 1.
6. Check video and audio, pause and resume, seek forward, and try subtitles if available. Play for another minute, note the new position and exit the player.
7. Close Kino, reopen it and resume the same video. Check that playback starts near the new position.
8. Switch to profile B. Check its own library and progress, then switch back to A and confirm A still has the new position.
9. Sign out after progress syncs. Check that private results disappear, then sign back in and verify the expected profiles and library return.
