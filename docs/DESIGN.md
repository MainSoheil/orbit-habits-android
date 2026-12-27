# Orbit design system

Figma: https://www.figma.com/design/AmamCDs3H7BAEPA2otr60n

## Identity

Orbit is calm, warm and a little cosmic — a planet held in a steady ring.
The logo is an orbit ring (violet) around a planet (amber) with a small
coral satellite. The same motif appears in the launcher icon, splash
screen, onboarding, progress rings and the focus timer.

## Colour

| Token | Value | Use |
| --- | --- | --- |
| Deep navy | `#141433` | hero surfaces |
| Deep space | `#0D0D26` | splash, onboarding, focus background |
| Coral | `#FF6B4A` | primary actions, progress |
| Amber | `#FFB020` | highlights, planet |
| Violet | `#7C5CFF` | secondary, charts |
| Mint | `#2ED3A6` | completion, success |
| Sky | `#4CC3FF` | habit accents |
| Canvas | `#F6F5FB` | light background |
| Dark background | `#101024` | dark background |
| Dark surface | `#1C1C38` | dark cards |

Status is never colour alone: completion is a check icon, achievements say
"Unlocked/Locked", streaks pair the flame with a number.

## Typography, spacing, shape

- System sans (Inter-like metrics), display 32 Bold, headline 24 Bold,
  title 20/16 Semi Bold, body 16/14, labels 14/12.
- 4dp spacing scale; screen padding 20dp; card padding 16–20dp.
- Corner radius 16–28dp; pill buttons; circular habit avatars and checks.
- Touch targets at least 48dp; the habit check target is a full 48dp circle.

## Motion

- Progress rings animate over 600ms; check colour animates on toggle.
- Haptic feedback on habit completion and focus start/finish.
- No decorative looping animation; motion always communicates state.

## Themes

Light and dark are both first-class: white cards on a lavender canvas in
light mode, `#1C1C38` cards on `#101024` in dark mode. Focus and onboarding
are intentionally always-dark "deep space" surfaces.
