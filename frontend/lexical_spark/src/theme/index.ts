/**
 * Lexical Spark - Unified Design Tokens
 * Single source of truth for colors / typography / spacing / radius.
 * Do NOT hardcode any hex value outside this file. Page-level styles
 * must consume via Tailwind utility classes (configured in tailwind.config.js).
 *
 * Brand color: #5B6CFF  (Apple + Linear + Notion design language)
 *
 * 100% fidelity to UI design drafts — no deviation allowed.
 */

export const theme = {
  // ============== Brand ==============
  brand: {
    DEFAULT: '#5B6CFF',
    hover: '#4A5BEE',
    pressed: '#3B4BDD',
    // Light brand tints (promoted from inline hex on second reuse)
    tint: '#b7c4ff',         // filled-button hover bg
    tintSoft: '#dce1ff',     // outline-button hover bg, gradient end-stop
    tintText: '#001551',     // text on tint background
    background: '#F7F8FC',
    surface: '#FFFFFF',
    border: '#ECECEC'
  },

  // ============== Text ==============
  text: {
    primary: '#1F2937',
    secondary: '#6B7280',
    tertiary: '#9CA3AF',
    inverse: '#FFFFFF'
  },

  // ============== AI (Spark) ==============
  spark: {
    DEFAULT: '#7857F8',
    surface: '#F5F3FF',
    border: '#EDE9FE'
  },

  // ============== Surface ==============
  surface: {
    card: '#FFFFFF',
    muted: '#F9FAFB',
    elevated: '#FFFFFF'
  },

  // ============== Semantic ==============
  semantic: {
    success: '#10B981',
    successBg: '#ECFDF5',
    warning: '#F59E0B',
    warningBg: '#FFFBEB',
    error: '#EF4444',
    errorBg: '#FEF2F2'
  },

  // ============== Typography ==============
  font: {
    sans: '"Inter", -apple-system, BlinkMacSystemFont, "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", sans-serif'
  },

  // ============== Radius ==============
  radius: {
    sm: '4px',
    DEFAULT: '8px',
    md: '12px',
    lg: '14px',
    xl: '20px',
    '2xl': '24px',
    pill: '9999px'
  },

  // ============== Shadow ==============
  shadow: {
    card: '0 2px 16px rgba(108,142,239,0.10)',
    ambient: '0 8px 30px rgba(0,0,0,0.06)',
    focus: '0 0 0 2px rgba(91,108,255,0.2)'
  },

  // ============== Spacing (8px grid) ==============
  spacing: {
    nav: '72px',
    hero: '220px',          // Dashboard hero fixed height (promoted from inline 220px)
    maxWidth: '1440px',
    container: '1200px',
    gutter: '24px',
    desktopMargin: '40px',
    mobileMargin: '16px'
  }
} as const

export type Theme = typeof theme

// CSS variables (auto-injected by ThemeProvider if needed)
export const cssVars = `
:root {
  --ls-brand: ${theme.brand.DEFAULT};
  --ls-brand-hover: ${theme.brand.hover};
  --ls-brand-pressed: ${theme.brand.pressed};
  --ls-brand-bg: ${theme.brand.background};
  --ls-brand-border: ${theme.brand.border};
  --ls-text-primary: ${theme.text.primary};
  --ls-text-secondary: ${theme.text.secondary};
  --ls-spark: ${theme.spark.DEFAULT};
  --ls-spark-surface: ${theme.spark.surface};
}
`.trim()
