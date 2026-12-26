# Syncing Kino with upstream

Kino is a GPL-3.0 fork of [NuvioMedia/NuvioMobile](https://github.com/NuvioMedia/NuvioMobile). We merge upstream
regularly and keep our own identity, desktop apps, updater, releases and diagnostics.

| Remote   | Repository                | Use                                                                 |
| -------- | ------------------------- | ------------------------------------------------------------------- |
| `origin` | `NuvioMedia/NuvioMobile`  | Upstream. Fetch only, never push.                                   |
| `fork`   | `115jon/Kino`             | Ours. `main`, sync branches, tags and releases live here.           |

**We follow `origin/cmp-rewrite`.** Upstream tags every release since 1.0.1, including the 1.1.0 betas, on that
branch, and its README and store file point there. `origin/main` is the old line. A fix that only exists there
arrives when upstream merges it across; cherry-pick it only if Kino needs it sooner. Check this again when upstream
changes its default branch or tags a release from somewhere else.

## How we track it

Git ancestry only. Every sync is a real merge commit, so git knows what we have. No patch lists, no rebases of `main`.

```
git log --oneline main..origin/cmp-rewrite              upstream commits we do not have
git log --oneline --no-merges origin/cmp-rewrite..main  Kino commits
git merge-base main origin/cmp-rewrite                  last upstream commit we absorbed
git log kino/pre-sync-<date>..main                      what a sync brought in
```

## Weekly run

`.github/workflows/upstream-sync.yml` runs on Mondays and on demand. A clean merge becomes a pull request. A conflict
becomes one open issue that lists the paths; merge by hand as below. Pushes made with `GITHUB_TOKEN` do not start
other workflows, so run the checks on the pull request yourself.

## Merging by hand

Commits go through the `commit` CLI. `main` moves only after the owner approves.

1. `git fetch origin && git fetch fork`. Stop if `main` is dirty or another `sync/upstream-*` branch is open.
2. `git tag kino/pre-sync-<YYYYMMDD> main`.
3. Make a worktree on a new branch `sync/upstream-<YYYYMMDD>` from `main`. Create an empty `local.properties` in it.
4. `git config rerere.enabled true`, then `git merge --no-ff --no-commit origin/cmp-rewrite`.
5. `node scripts/kino/deleted-paths.mjs apply` removes what Kino dropped.
6. `node scripts/kino/merge-strings.mjs` merges conflicted `strings.xml` files key by key.
7. Resolve the rest. Read both sides first: `git diff <base> main -- <path>` is our change,
   `git log <base>..origin/cmp-rewrite -- <path>` is upstream's reason.
   - Upstream rewrote or split the file: take upstream, then port our change to where the code moved.
   - Only branding differs: take upstream. Step 8 puts the name back.
   - The path is in [What is ours](#what-is-ours): keep ours and copy in any upstream fix that applies.
   - `gradle/libs.versions.toml` and lockfiles: take upstream, add our entries again, regenerate.
8. `node scripts/kino/rebrand.mjs`.
9. `commit resolve --take <paths>`, then `commit continue`.
10. Put everything else in follow-up commits, one topic each: desktop actuals, ports into new upstream files, fixes.
11. Run the checks. Push only when the owner says so.

If the gap is large, merge in stages at the upstream commits that split big files.

## Checks

Run Gradle with JDK 21 for Android host tests. Use the upstream commit from the merge's second parent for the
symbol check, even if the remote branch has advanced since then.

```
node --test scripts/versioning.test.mjs scripts/kino/*.test.mjs
node scripts/kino/rebrand.mjs --check
node scripts/kino/check-fork.mjs
node scripts/kino/fork-symbols.mjs kino/pre-sync-<date> <merge-sha>^2
node scripts/verify-release-state.mjs --platform=android --baseline-ref=kino/pre-sync-<date>
node scripts/verify-release-state.mjs --platform=desktop --baseline-ref=kino/pre-sync-<date>
node scripts/verify-release-state.mjs --platform=ios --baseline-ref=kino/pre-sync-<date>
./gradlew :composeApp:compileKotlinDesktop
./gradlew :composeApp:desktopTest
./gradlew -Pnuvio.android.distribution=full :composeApp:testAndroidHostTest
./gradlew :androidApp:assembleFullDebug
./gradlew :androidApp:assemblePlaystoreDebug
```

| Script             | What it proves                                                                                   |
| ------------------ | ------------------------------------------------------------------------------------------------ |
| `rebrand.mjs`      | Strings say Kino, and files we deleted stay deleted.                                             |
| `check-fork.mjs`   | Checks identity, updater, release tracks, policy, Sentry removal, feature references, platform actuals and profile preference cleanup. Reads `fork-manifest.json`. |
| `fork-symbols.mjs` | No Kino function or type lost its last caller in the merge. This finds features that still compile but no longer show up. |

A new Kino feature gets a line in `scripts/kino/fork-manifest.json` in the same pull request.

These need more than Linux:

- **Windows:** `:composeApp:compileWindowsMediaSession` from a Developer PowerShell, the installer, HDR and VRR output,
  media keys, title bar, and playback in the mpv surface.
- **macOS:** the Swift mpv bridge in `MPVKit` and the iOS build.
- **An Android device:** playback with ExoPlayer and libmpv, picture in picture, notifications, updating over an
  installed Kino.

## What is ours

- **Identity.** Android `site.x115jon.kino` (`.debug` for debug, benchmark and baseline profile builds), desktop
  `Kino`, Windows app id `Kino.Kino`, icons, splash, wordmark, app names, `FORK_NOTICE.md`, `README.md`.
- **Releases.** Tags `android-v*` and `desktop-v*`, `release/versions/`, release-please, `scripts/versioning.mjs`,
  `desktop/` with the installer, one universal APK with no ABI splits.
- **Updater.** `features/updater` reads `release-manifest.json` from `115jon/Kino` releases.
- **Desktop.** Upstream has no desktop target. All of `desktopMain` and `desktopTest`, the navigation rail, settings
  sidebar, dialogs in place of sheets, season rail, search, shortcuts, single instance and window chrome.
- **Player.** Windows and macOS mpv, the Compose video surface, media keys, HDR passthrough, startup fallback, the
  rate limit cooldown, the playback state bridge, and `MPVKit/` as vendored files, not a submodule.
- **Themes.** Light, dark and system mode with the light palette.
- **Diagnostics.** The logbook, crash reports and Send logs. Upstream's Sentry stays out.
- **Scope.** `KinoFeaturePolicy` and `KinoMemberAccess`, described below.

`scripts/kino/deleted-paths.txt` lists what we removed for good. To drop something else, delete it and add its path
there in the same pull request.

Take upstream for everything else: features, dependency versions, translations and tests. Adapt Kino to upstream's
APIs, not the other way round. Put new Kino code in its own file and call it from one line, so the next merge has less
to conflict with.

## Product scope

Kino is its own app: a user logs in and watches. After each merge, check that nothing brings back:

- Donation, supporter or membership pages, contributor pages, or community and website links. Switch them off, do not
  delete upstream's files: `supportersContributorsPageEnabled`, `donationActionsEnabled` and
  `donationProgressEnabled` are `false` in every `AppFeaturePolicy` actual, and `KinoFeaturePolicy` turns off member
  sync, the member badge, alternate icons and the launch animation, which shows upstream's logo.
- Locked items. Anything behind a membership is open to everyone through `KinoMemberAccess`, or hidden.

Keep `LICENSE`, `FORK_NOTICE.md` and the licenses page. Keep the services Kino uses: `ServerDiscovery`, Supabase,
`api.nuvio.tv`, `nuvio.tv/link`, party links and the `nuvio://auth/simkl` scheme.

Add no content sources, addons or keys.

## Known traps

**Merging**

- A resolved conflict can still lose a feature. When upstream splits a file, our hunk has no line to land on and the
  Kino file stays behind unused. Run `fork-symbols.mjs`.
- `MPVKit` is a submodule upstream and plain files here. The merge can leave an empty `MPVKit~origin_cmp-rewrite`
  directory that blocks `commit resolve`. Check that it is empty, `rmdir` it, then resolve with `--ours`.
- The gitlinks `libass-android`, `vendor/TorrServer` and `vendor/quickjs-kt` stay deleted. Without `.gitmodules` they
  break `actions/checkout`.
- `commit resolve` refuses paths that are not conflicted. Those go in follow-up commits. A file with several edits needs
  `path:all`.
- On Linux, `commit` can report a locked signing key that is unlocked, when `gpg.program` is a full path.
- Some files mix CRLF and LF. If `git diff --stat` shows a whole file changed, restore the endings.
- `.gitignore` must keep `scripts/kino/` and `Docs/operations/`. `docs/` and `Docs/` are the same folder on Windows.

**Building**

- Gradle fails without `local.properties`. An empty file is enough.
- `compileSdk` can name a minor platform such as `android-37.1`. If the SDK folder is read-only, point `ANDROID_HOME`
  at a writable one that has it.
- Platform Checks runs the full Android host suite on JDK 21. Robolectric refuses SDK 36 on 17. Test the Play Store
  distribution in a separate Gradle invocation because the selected sources differ.
- `compileWindowsMediaSession` only exists on Windows. Excluding it on Linux fails the build.
- Every new `expect` needs a desktop actual. Upstream never adds one.
- Add shared Android and desktop account preference names in `jvmSharedMain` under `core/storage/AccountPreferences.kt`.
  Each platform cleaner also lists its own stores. Reset cached data on sign-out and test switching between two
  accounts with the same profile number. Keep installation identity and diagnostics preferences intact.
- Upstream's baseline profile module targets upstream's id and pulls in Sentry rules. Keep our ids in
  `androidApp/build.gradle.kts` and `BaselineProfileGenerator.kt`.

**Behaviour**

- `PlaybackStateBridge` publishes the position separately so the player does not recompose on every tick.
  `playbackSnapshot` must still hold the real position: skip intro, next episode, retry and swipe to seek read it.
- Match player callbacks against the current surface URL, identity and attempt. A torrent's resolved URL differs
  from its launch URL. Initialization errors can arrive before a controller binds. Only Android can switch engines.
- Upstream tests that expect the paid-member lock on themes are rewritten here, because Kino unlocks it.
- Upstream's settings pages move often. Rows we add there are the first to disappear. Compare the settings on desktop
  and Android with the previous release, and look at them in the running app: two sidebar entries once had the same
  name although everything compiled.
