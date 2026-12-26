# Kino design spec

Phase 1 decisions, 2026-12-24. This is the builders' spec. Values marked "now" already exist in code; all others are new.

## 1. Principle

**The artwork carries the emotion; the interface answers.** Kino stays dark, quiet and picture-led as it is, and everything around the pictures becomes a precise desktop tool: every pointer move, key press and button gets an immediate, exact reply, and text sits where the eye already is.

What this means when you have to choose:
- Spend space on titles, not on chrome or empty hero.
- Accent colour means one of three things: the primary action, the current selection, keyboard focus. Never decoration.
- A new affordance must be visible without hovering. Hover confirms, it does not reveal.
- Do not add gradients, glows, glass, coloured side stripes or cards inside cards. The only gradient allowed is a scrim that makes text on artwork readable.

## 2. Colour

Neutrals and accents stay as they are. We only add missing roles and repair contrast. New roles live in `KinoColors`; screens never hard-code a colour.

| Role | Dark | Light | Use |
|---|---|---|---|
| ground (now `background`) | `#0C0C0C` | `#F3F4EF` + 3% accent | page |
| surface (now) | `#141914` | white + 1% accent | panels, menus, dialogs |
| surfaceCard (now) | `#1D231A` | `#E7E9E2` + 5% accent | secondary button, chip, poster placeholder |
| textPrimary / textSecondary / textMuted (now) | `#F1EDE6` / `#C4C9B9` / `#889482` | `#171A15` / `#3F463B` / `#545D4F` | |
| divider | `#364236` | `#C3CABB` | 1 dp lines between things; decoration only |
| controlBorder | `#64795B` | `#76826D` | outline of anything you can operate; at least 3:1 on ground and surface (dark 4.12 / 3.76, light 3.66 on ground) |
| hoverFill | textPrimary 10% | textPrimary 8% | over the resting fill |
| pressedFill | textPrimary 16% | textPrimary 14% | |
| selectedFill | accent 18% | accent 18% | selected text is textPrimary, never textMuted |
| focusRing (now `palette.focusRing`) | at least 3:1 against ground and card surfaces, including custom themes | accent | 2 dp, 3 dp on posters |
| detailGround | ground at 89% | ground at 89% | behind detail sections, over artwork |
| accentText | accent, lightened to 4.5:1 on surface | accent (already darkened by `toLightPalette`) | links, active icon |

detailGround is the lowest whole percentage at which textMuted keeps 4.5:1 over pure white and pure black artwork in every theme: at 89% the worst case is 4.60 dark and 4.64 light; at 88% dark fails with 4.46.

AMOLED: ground is black; everything else is unchanged.

**Text on accent.** Always computed, never written in a preset: use white if it reaches 4.5:1; otherwise `#0C0C0C` if it reaches 4.5:1; otherwise `#000000`. If white fails, black always passes, so this also covers custom colours. Result in dark: ink on Amber 8.25, Emerald 5.92, Arctic 5.41, Ocean 5.32, Crimson 4.63, Gold, Jade, Rose Gold, Graphite and the default; white on Violet 7.04 and Rose 4.95.

**accentText** mixes the accent with white in 5% steps until it reaches 4.5:1 on `surface`. Violet becomes about `#B066C4`, Rose `#E04980`, Crimson `#E84D49`; the rest do not change.

## 3. Type

JetBrains Sans everywhere, weights 400, 600 and 700 only (there is no 500 file, so "Medium" would silently render as Regular). Fixed sizes; nothing scales with the window.

| Role | Material slot | Size / line | Weight | Tracking |
|---|---|---|---|---|
| Title without a logo, hero | `displaySmall` | 36 / 42 | 700 | -0.6 |
| Page title | `headlineMedium` | 28 / 34 | 600 | -0.4 |
| Panel or dialog title | `headlineSmall` | 22 / 28 | 600 | -0.2 |
| Section or shelf title | `KinoType.section` | 20 / 26 | 600 | 0 |
| Item title, large button | `titleMedium` (now) | 16 / 20 | 600 | 0 |
| Small title | `titleSmall` | 14 / 20 | 600 | 0 |
| Synopsis, long text | `KinoType.prose` | 16 / 24 | 400 | 0 |
| Body | `bodyLarge` 15 / 22, `bodyMedium` 14 / 20 (now) | | 400 | 0 |
| Secondary text, facts | `bodySmall` | 13 / 18 | 400 | 0 |
| Buttons, chips | `labelLarge` (now) | 14 / 18 | 600 | 0 |
| Poster year, counters | `labelSmall` | 12 / 16 | 400 | 0 |
| Large display | `displayMedium` | 45 / 52 | 700 | -1.0 |

- Android keeps the Material default sizes for the seven missing styles (`bodySmall` 12/16, `labelSmall` 11/16, `titleSmall` 14/20, `headlineSmall` 24/32, `headlineMedium` 28/36, `displaySmall` 36/44, `displayMedium` 45/52) and only gets the right font, so phone layout does not move.
- Sentence case. No capitals with wide tracking for new labels.
- Prose is never wider than 640 dp (about 75 characters).
- Numbers that change in place, such as the hero counter, get a fixed-width box so buttons do not jump.

## 4. Space, shape, depth

- **Spacing steps:** 4, 8, 12, 16, 24, 32, 48. 8 inside a group, 12 to 16 between related parts, 32 between shelves.
- **Radius:** control 8 (button, icon button, chip, input), panel 12, dialog 16. Posters use the user's own setting. Full round only for the rail item, avatars and the back button. New controls are not pills.
- **Lines:** 1 dp. A panel has a fill or a border, not both, unless it floats.
- **Elevation:** none on the page. Only menus, dialogs and tooltips cast a shadow (8 dp).

## 5. Interaction contract

Every clickable thing on desktop has all of these states. `NuvioRailItem` is the model.

| State | Fill controls (button, chip, row) | Poster and other artwork |
|---|---|---|
| Rest | own fill | picture only |
| Hover | hoverFill over the resting fill | 2 dp outline in textPrimary 85%, touching the edge |
| Press | pressedFill | black 20% over the picture |
| Keyboard focus | 2 dp focusRing, 2 dp outside the shape | 3 dp focusRing, 2 dp outside the shape, corner = poster radius + 4 |
| Selected | selectedFill, textPrimary, `selected` semantics | watched and saved badges as now |
| Disabled | surfaceCard fill, textMuted label, no hover, default cursor | - |

- **Priority:** press over hover; focus is drawn on top of either.
- **When the ring shows:** only when the last input was the keyboard. A mouse press hides it, the next key shows it again.
- **On accent buttons** the hover and press layer uses onAccent at 10% and 16%.
- **Cursor:** hand on everything clickable, arrow when disabled, text cursor in fields.
- **Motion:** fill and outline fade in over 100 ms and out over 150 ms, with the existing `standard` easing. The focus ring appears at once. Hero change 220 ms crossfade. Shelf scroll about 300 ms.
- **No scaling on hover or press.** Posters in a grid must not move under the pointer.
- **Reduced motion:** state fades become instant, the hero does not advance on its own, there is no parallax, shelves jump instead of gliding. On Windows it follows "Animation effects".
- **Keyboard:** Tab order is rail, hero actions, shelf header, shelf items. Left and Right move inside a shelf. Enter activates. Menu or Shift+F10 opens the same menu as right-click. At a shelf boundary, move focus to the opposite arrow only if the original arrow still has focus.
- **Roles:** Button for actions, Tab for exclusive views, Checkbox or Switch for toggles. Every icon-only button has a name.

## 6. Components

### Button (`KinoButton`)
| | Height | Side padding | Min width | Label |
|---|---|---|---|---|
| Large: hero, detail | 44 | 20 | 120 | titleMedium |
| Default | 40 | 16 | 88 | labelLarge |
| Compact: section headers | 32 | 12 | - | labelLarge |

- **Primary:** accent fill, onAccent label. One per view.
- **Secondary:** surfaceCard fill, 1 dp controlBorder, textPrimary label.
- **Quiet:** no fill until hover, textSecondary label.
- Width follows the label, up to 320 dp. Desktop buttons never fill the page. Icon 20 dp, 8 dp from the label.
- **Icon button (`KinoIconButton`):** 44, 40 or 32 square, radius 8, icon 20 (18 in the small one). A toggled-on icon button uses selectedFill and an accentText icon.
- **Destructive:** secondary style with a `danger` label. Only the final confirmation is filled.

### Poster card
Keep `NuvioPosterCard`. States come from section 5. Title 14/20, one line; year 12/16 in textMuted. The gap between posters stays 10 dp and the outlines fit inside it. Do not cover the poster with hover buttons.

### Shelf with arrows (`KinoShelfHeader`)
- One 32 dp line: title on the left; on the right, "View All" (compact quiet button, only when there is more), 12 dp, Previous, 4 dp, Next (32 dp secondary icon buttons).
- The arrows are always visible when the row overflows, absent when it does not, and disabled at each end. They sit in the header, not over the pictures, so nothing covers artwork and the keyboard can reach them.
- One press moves to the first item that is not fully visible. Previous moves back by the number of fully visible items, at least one.
- The old round chevron disappears on desktop, because it looked like an arrow and opened a page.
- 12 dp from header to pictures.

### Chip and segmented control
- **Chip:** 32 high, radius 8, 12 dp side padding, labelLarge. Off: 1 dp controlBorder, textSecondary. On: selectedFill, no border, textPrimary, 16 dp check in front for multi-select.
- **Segmented control,** for 2 to 4 exclusive views: one surfaceCard track, radius 8, 2 dp inset; the selected part uses ground fill, radius 6. Role Tab.
- With only one choice, show neither.

### Section header
`KinoType.section`, textPrimary, 12 dp to content. No icon, no line, no small label above it.

### Fact list (`KinoFactList`)
- Label column 160 dp in textMuted, 13/18. Value starts directly after it, left-aligned, textPrimary, 14/20, wraps to 3 lines.
- Row padding 6 dp top and bottom, no dividers, at most 640 dp wide.
- From 1200 dp content width with 5 or more facts: two columns of at most 480 dp each, 48 dp apart, filled top to bottom.

### Empty state (`KinoEmptyState`)
Left-aligned at the page's left edge, at most 480 dp, no card: title (headlineSmall), one sentence (bodyLarge, textSecondary), one button that starts the fix. Library: "Your library is empty" / "Titles you save show up here." / button "Browse titles", which opens Home.

## 7. Layout

Width means the content area right of the rail, not the window.

| Class | Content width | Side gutter | Hero height, Home |
|---|---|---|---|
| Compact | under 840 | 24 | 46% of height, 320 to 560 |
| Medium | 840 to 1439 | 32 | same |
| Wide | 1440 to 2199 | 40 | 46%, 320 to 720 |
| Ultra (4K at 100%) | 2200 and up | 56 | 46%, 320 to 860 |

- **One left edge:** hero text, shelf titles, posters, page titles and detail text all start at the gutter.
- **Maximum widths:** prose 640, fact list 640 (1008 in two columns), forms and settings 880, dialog 460. Shelves and grids use the full width.
- These rules apply where `isDesktopPlatform` is true. Android keeps upstream layout.

## 8. Reference screen: Home

Hero, example at 1600x1000 (content 1360 x 978, hero 450):

1. **Frame:** full content width, square corners, height from section 7. The next shelf starts 24 dp below.
2. **Picture:** aligned to the right edge, width = min(content width, 2.67 x hero height), cropped, existing focus point logic. No parallax, no 1.14 zoom.
3. **Scrims, using ground:** from the left edge of the picture, 100% to 0% over 45% of its width; from the bottom, 0% to 100% over the lowest 35%. Behind the text, keep the background at 82% opacity through the gutter and the 520 dp text column, then fade to transparent over 240 dp.
4. **Text block:** left at the gutter, bottom 28 dp above the hero's end, at most 520 dp wide. From top to bottom:
   - logo, box 340 x 88, bottom-left; without a logo, the title in displaySmall, 2 lines at most
   - 14 dp, the meta rows (`HomeHeroMetaRows`, unchanged)
   - 12 dp, synopsis in `prose`, textSecondary, 2 lines, ends with an ellipsis. Hidden when the hero is under 360 dp or there is no text; nothing takes its place
   - 20 dp, actions: "View Details" (primary, large), then "More actions" (icon button, opens the existing poster menu with save and watched)
5. **Paging:** bottom right at the gutter, on the same line as the actions: Previous, "2 of 8" (labelLarge in a 56 dp box, centred), Next. This replaces the dots. Hidden with one title.
6. **Advancing:** every 8 s as now, but it stops while the pointer is over the hero or focus is inside it, and for good once the person uses Previous or Next. Off with reduced motion.
7. **Clicking the picture** still opens the title, but only the buttons are in the Tab order. Clear the picture's semantics so a screen reader does not hear the same action twice.
8. **Loading:** a surface block of the same height with no fake text.

"View Details" and not "Play": Home has no route to playback today, and a Play button that opens a page would be a lie. When one exists, it becomes the primary and "View Details" the secondary.

Shelves: `KinoShelfHeader`, posters as now, all at the gutter. Expected result at 1600x1000: one full shelf plus most of the posters of the second. At 960x640: hero 320 and the first row of posters complete.

## 9. Reference screen: Title detail

1. **Hero height:** at least 62% of the window height, between 400 and 640 dp, and it grows with its content. Top inset 72, bottom 24. At 1000 px that is about 606, so the first section is always in view.
2. **Text block:** left at the gutter, at most 640 dp:
   - logo box 480 x 96, bottom-left
   - 16 dp, year / runtime / certificate / rating, titleMedium
   - 8 dp, genres, bodyMedium, textSecondary
   - 8 dp, director or writer, bodyMedium, label textMuted
   - 16 dp, synopsis in `prose`, 3 lines, then the existing expand control
   - 24 dp, actions
3. **Actions:** one row, 44 dp high, 8 dp apart, wraps if needed. Play (primary, using the label the screen already passes in), "Add to library" (secondary with icon and label; "Saved" with a check when on), Watched (icon toggle), Shuffle (icon toggle, series only). No unfolding menu.
   - Right-click and long press keep their current extras on Play and Save.
   - Without a source: the Play button is disabled, reads "Playback unavailable" and is only as wide as its label. The other actions work.
4. **Below the hero:** every section sits on detailGround (89%), so text is readable on any artwork in both modes. The lowest 160 dp of the hero fades from clear into detailGround. The chosen background mode still shows through at 11%.
5. **Sections:** 32 dp apart, titles in `KinoType.section`. Facts use `KinoFactList`. Cast, trailers and related titles are shelves.
6. **Trailers:** the category chip only appears with two or more categories.
7. **Back button:** 40 dp circle, surface fill at 80% so it is visible on bright artwork, all states, top-left at the gutter.

## 10. Copy
Say what happens: "Add to library", "View Details", "Playback unavailable". "Click" or no verb on desktop, never "tap". No exclamation marks. A disabled control says why, in its label or right next to it.

## 11. Do and don't
| Do | Don't |
|---|---|
| Outline a poster on hover | Scale it, tint it or slide buttons over it |
| Put a value next to its label | Push it to the far edge |
| Size a button to its label | Stretch it across the page |
| Accent on Play, the selected rail item, the ring | Accent on icons, headings or borders to add colour |
| Show arrows in the header | Reveal arrows only on hover |

## 12. Remaining screens (after phase 2)
| Screen | Needs |
|---|---|
| Search | gutter, title and results on one edge, `KinoShelfHeader`, arrow keys from the field into results |
| Library | `KinoEmptyState`, segmented Saved / Cloud, names on the three icon buttons |
| Settings | Account: when signed out, a "Sign in" primary, no Sign Out; signed in, Sign Out as destructive secondary. Buttons sized to labels. Section labels in one style |
| Series on detail | episode cards, season rail and tabs through the state contract |
| Profile picker | states at `ProfileSelectionScreen.kt:358`, visible focus |
| Cast, trailers, comments, continue watching, collections | their own rows get `KinoShelfHeader` |
| Dialogs and sheets | right-aligned buttons sized to labels, destructive rule |
| Rail | 72 dp icon rail when the window is under 1100 wide |
