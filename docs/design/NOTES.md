# DayFlow design notes

Design direction for DayFlow. This records the reasoning so later phases build
on the same decisions instead of re-litigating them.

Reference images live next to this file: `phase0-light.png`, `phase0-dark.png`,
`phase0-mobile.png`.

## Brief

DayFlow holds a student's personal and academic work in one place: tasks, a
daily and weekly timetable, assignment and exam deadlines, lab records,
seminars, reminders, and progress. The audience is a student carrying
coursework, labs, and a life. The primary job of the main screen is to show what
today demands and to help place work into time.

## Direction: the ruled day sheet

A page laid out like a planner: a narrow label gutter, one spine, and a single
measured text column. Hairlines mark real section boundaries, so the rules carry
information instead of decorating the surface. Nothing is centred and no
structure is built from floating cards.

### Color

The approved palette in `AGENTS.md` is already specific: deep teal-green on a
cool near-white. It avoids the purple and blue-gradient productivity cliché, so
it was kept unchanged rather than replaced. The dark theme was defined for the
first time in `frontend/src/index.css`.

Contrast was measured against each theme background and is recorded in
`index.css`. Do not change a palette value without rechecking it.

### Type

| Role | Family | Notes |
|---|---|---|
| UI and body | Inter | Dense interface text, forms, tables. |
| Page titles and wordmark | Literata | One serif moment per screen, nothing else. |

Scale: 13 / 14 / 16 / 20 / 26 / 34px on a 4px baseline. Body 16px at 1.55
line-height; titles 26px at 1.15 with −0.01em tracking. All numerals are
tabular, set once on `body`, because times, counts, and deadlines are scanned in
columns.

Page titles stay within the 24–28px range required by `AGENTS.md`. The 34px
`display` token is reserved for a single hero figure on the dashboard, if one is
ever justified.

### Layout

```
┌──────────┬──────────────────────────────────────────────┐
│          │  DayFlow                                     │
│  Thu     │  Personal and academic work, held in one day.│
│  03 Dec  ├──────────────────────────────────────────────┤
│          │  Phase 0 Foundation                          │
│  phase   │  ─────────────────────────────────────────   │
│          │  Complements the backend health check.       │
└──────────┴──────────────────────────────────────────────┘
```

- Left-aligned throughout, one vertical alignment spine.
- Content column capped at `max-w-read` (44rem ≈ 64 characters). Long lines are
  the most common readability failure in dashboards.
- Gutter is 4.5rem on mobile and 5.5rem from `sm` upward.
- Radius only on things you can touch (`rounded-control` 10px, `rounded-card`
  12px). Structural containers get no radius and no shadow.

### Principles

1. A rule is information. Every hairline marks a real boundary.
2. Time is the spine; the gutter carries labels, the column carries content.
3. One serif moment per screen; everything else stays quiet.
4. No cards for structure. Radius belongs to controls.
5. Numbers are tabular so columns can be scanned without reading them.
6. Empty and error states say what to do next, in the interface's voice.

## Rejected

- **The SaaS card kit** — a centred rounded card with a soft shadow, an icon
  chip, and a grey label. This was the original Phase 0 shell and is the most
  recognisable generated-UI pattern.
- **Cream background with a high-contrast serif and a terracotta accent** — a
  common default that reads as a house style rather than a choice.
- **Numbered markers (01 / 02 / 03)** — DayFlow has no ordered sequence in its
  status views; numbers would imply an order that does not exist.
- **All-caps eyebrow labels, middle-dot metadata strings, arrow glyphs on
  buttons, monospace data labels** — template chrome that appears regardless of
  subject.
- **Scattered entrance animations** — one deliberate moment beats effects on
  every row; the shell currently uses none.

## Open items

- A user-facing light/dark toggle belongs to the Phase 1 settings module and
  must persist the preference server-side. Phase 0 follows the OS setting.
- Motion policy: only motion that answers a user action (open, expand, confirm).
  `prefers-reduced-motion` is already respected in `index.css`.
- Dashboard and list layouts will need a wider container (`max-w-sheet`,
  1120px); `max-w-read` is for reading surfaces such as this shell.
