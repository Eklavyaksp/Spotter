# Spotter UI audit — first pass

Baseline: main at `3972d31`, Android build run [48053546969](https://github.com/Eklavyaksp/Spotter/actions/runs/48053546969) completed successfully. The UI tree has 175 Kotlin files; that count includes screen code, shared components, and the glass/backdrop rendering implementation. The app already has a Spotter palette, light/dark appearance, custom tab transitions, glass sheets, and dedicated layouts for its music flows, so the redesign should improve that system rather than replace it wholesale.

## Findings and fixes

| Severity | File | Finding | Status |
| --- | --- | --- | --- |
| Medium | `app/src/main/java/dev/lelonio/square/ui/components/SpotterSidePanel.kt` | The account panel inset only the status bar. Its bottom actions could sit too close to gesture navigation. | Fixed with safe-drawing insets. |
| Low | `app/src/main/java/dev/lelonio/square/ui/components/SpotterSidePanel.kt` | A no-op parent click target was exposed to accessibility services. | Removed. |
| Low | `app/src/main/java/dev/lelonio/square/ui/components/SpotterSidePanel.kt` | Listening-history month chips showed selection visually but did not expose selected state to TalkBack. | Fixed with a selectable radio group. |
| Medium | `app/src/main/java/dev/lelonio/square/ui/SquareApp.kt`, `ui/theme/Theme.kt`, `ui/player/MiniPlayer.kt`, and shared sheet components | Key page, sheet, player, and theme transitions ignored Android's system animator setting. | Fixed with a shared duration helper for these transitions. |
| Low | `app/src/main/java/dev/lelonio/square/ui/glass/backdrop/backdrops/LayerBackdrop.kt` | A source comment records a known coordinate issue for outer transforms. No user-visible reproduction was established in this pass. | Needs visual/device reproduction before changing rendering math. |

## Screen review order

1. Shared shell, navigation, and safe areas — first pass implemented.
2. Home, Browse, Radio, and Search: inspect loading/empty states, keyboard behavior, and card hierarchy.
3. Library, Playlist, and Queue: review list bottom padding, actions, and reordering feedback.
4. Mini Player, Now Playing, and Lyrics: preserve playback/lyrics behavior while checking compact-screen layout and transitions.
5. Settings, Account, and Onboarding: review forms, focus order, and destructive-action confirmation.

## Verification notes

- `git diff --check` passes for this change set.
- A local Kotlin compile could not resolve the Android Gradle plugin from the configured Maven repositories in this workspace, so it did not reach source compilation. The last main-branch Android build passed before these UI changes; CI is required to verify this patch.
- No device preview has been captured in this pass. Compact-phone and large-font checks remain part of the screen review.
