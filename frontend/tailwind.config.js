/** @type {import('tailwindcss').Config} */

/**
 * Colors resolve to CSS custom properties defined in `src/index.css` so the
 * light and dark themes share one set of Tailwind utilities. The `<alpha-value>`
 * placeholder keeps opacity modifiers such as `bg-primary/10` working.
 */
const token = (name) => `rgb(var(--df-${name}) / <alpha-value>)`;

export default {
  darkMode: 'class',
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        background: token('background'),
        surface: token('surface'),
        raised: token('raised'),
        primary: {
          DEFAULT: token('primary'),
          hover: token('primary-hover'),
        },
        ink: {
          DEFAULT: token('ink'),
          secondary: token('ink-secondary'),
        },
        rule: {
          DEFAULT: token('rule'),
          strong: token('rule-strong'),
        },
        success: token('success'),
        warning: token('warning'),
        danger: token('danger'),
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', 'sans-serif'],
        display: ['Literata', 'Georgia', 'serif'],
      },
      fontSize: {
        '2xs': ['0.8125rem', { lineHeight: '1.4' }],
        sm: ['0.875rem', { lineHeight: '1.5' }],
        base: ['1rem', { lineHeight: '1.55' }],
        lg: ['1.25rem', { lineHeight: '1.4' }],
        title: ['1.625rem', { lineHeight: '1.15', letterSpacing: '-0.01em' }],
        display: ['2.125rem', { lineHeight: '1.08', letterSpacing: '-0.015em' }],
      },
      borderRadius: {
        control: '10px',
        card: '12px',
      },
      maxWidth: {
        sheet: '1120px',
        read: '44rem',
      },
    },
  },
  plugins: [],
};
