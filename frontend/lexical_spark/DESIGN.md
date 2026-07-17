---
name: Lexical Spark (语镜)
colors:
  surface: '#fcf8fb'
  surface-dim: '#dcd9dc'
  surface-bright: '#fcf8fb'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f6f3f5'
  surface-container: '#f0edef'
  surface-container-high: '#eae7ea'
  surface-container-highest: '#e4e2e4'
  on-surface: '#1b1b1d'
  on-surface-variant: '#434654'
  inverse-surface: '#303032'
  inverse-on-surface: '#f3f0f2'
  outline: '#747686'
  outline-variant: '#c4c5d6'
  surface-tint: '#2953d2'
  primary: '#2650cf'
  on-primary: '#ffffff'
  primary-container: '#456aea'
  on-primary-container: '#fffbff'
  inverse-primary: '#b7c4ff'
  secondary: '#5f3add'
  on-secondary: '#ffffff'
  secondary-container: '#7857f8'
  on-secondary-container: '#fffbff'
  tertiary: '#006b27'
  on-tertiary: '#ffffff'
  tertiary-container: '#008733'
  on-tertiary-container: '#f7fff2'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#dce1ff'
  primary-fixed-dim: '#b7c4ff'
  on-primary-fixed: '#001551'
  on-primary-fixed-variant: '#0039b5'
  secondary-fixed: '#e6deff'
  secondary-fixed-dim: '#cabeff'
  on-secondary-fixed: '#1c0062'
  on-secondary-fixed-variant: '#4918c8'
  tertiary-fixed: '#72fe88'
  tertiary-fixed-dim: '#53e16f'
  on-tertiary-fixed: '#002107'
  on-tertiary-fixed-variant: '#00531c'
  background: '#fcf8fb'
  on-background: '#1b1b1d'
  surface-variant: '#e4e2e4'
typography:
  h1:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '700'
    lineHeight: '1.2'
    letterSpacing: -0.02em
  h1-mobile:
    fontFamily: Inter
    fontSize: 28px
    fontWeight: '700'
    lineHeight: '1.2'
  h2:
    fontFamily: Inter
    fontSize: 26px
    fontWeight: '600'
    lineHeight: '1.3'
    letterSpacing: -0.01em
  h3:
    fontFamily: Inter
    fontSize: 22px
    fontWeight: '600'
    lineHeight: '1.4'
  section-title:
    fontFamily: Inter
    fontSize: 20px
    fontWeight: '600'
    lineHeight: '1.4'
  body:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: '1.6'
  caption:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: '1.5'
  label:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '500'
    lineHeight: '1'
    letterSpacing: 0.02em
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  base: 8px
  page_max_width: 1440px
  content_max_width: 1200px
  nav_height: 72px
  gutter: 24px
  margin_desktop: 40px
  margin_mobile: 16px
---

## Brand & Style
The design system is built on a philosophy of "Intellectual Serenity." It targets high-achieving learners who value focus and precision. By blending the utility of developer-centric tools like Linear with the editorial polish of premium reading applications, the system creates an immersive, "quiet" environment for language acquisition.

The style is **Modern Minimalism** with a tech-forward edge. It prioritizes content density without visual noise, utilizing ample white space, razor-sharp alignment, and subtle motion to signify progress. The interface stays out of the way, acting as a high-end frame for the "Spark"—the moment of linguistic clarity.

## Colors
The palette is rooted in a "Clean Gallery" aesthetic. The primary **Brand Blue** provides a sense of reliable intelligence, while the **AI Purple** is reserved exclusively for generative features and personalized learning insights.

Backgrounds use a slightly off-white gray to reduce eye strain during long reading sessions, while active surfaces (Cards) are pure white to create a clear layer of focus. Semantic colors for Success, Warning, and Error follow international standards but are slightly desaturated to maintain the professional, "quiet" tone of the system.

## Typography
The system uses **Inter** as its primary typeface across all platforms to ensure maximum legibility and a systematic, tech-forward feel. For Chinese text, **PingFang SC** is the preferred fallback to maintain the clean, sans-serif aesthetic.

The typographic hierarchy is "Reading-Centric." Body text is optimized for long-form immersion with a generous 1.6 line height. Headings use tight letter-spacing and bold weights to provide a strong structural anchor. Labels and captions are treated with precision, often using medium weights to ensure they remain legible even at small sizes.

## Layout & Spacing
The design system follows a strict **8px linear grid**. This creates a predictable rhythm across all components and page layouts. 

The layout utilizes a **Fixed-Fluid Hybrid** model: 
- On Desktop, content is centered within a 1200px container.
- On Tablet and Mobile, margins scale down while maintaining the 8px incremental spacing.
- The 72px fixed navigation bar serves as the primary anchor for the experience, providing consistent access to the global search and user profile without intruding on the reading area.

## Elevation & Depth
Depth is communicated through **Soft Ambient Shadows** and **Tonal Layering**. 

The primary elevation style avoids heavy shadows in favor of a 1px border (#ECECEC) for most containers. For interactive elements like cards or modals, a high-diffusion, low-opacity shadow is used (`0 8px 30px rgba(0,0,0,0.06)`). This creates a "hovering" effect that feels light and airy rather than heavy and physical. Backgrounds utilize the F7F8FA tint to separate the canvas from the content layers.

## Shapes
The shape language is **Warmly Geometric**. Large, generous corner radii (20px-24px) are used for structural containers to soften the "tech" aesthetic and make the platform feel more approachable and modern. 

Buttons and input fields use a 14px radius, providing a distinct but harmonious interactive language. Tags and status indicators always use a pill-shaped (999px) radius to distinguish them from clickable buttons or structural cards.

## Components
- **Buttons:** Primary buttons are 48px in height, filled with Brand Blue, and utilize white text. Secondary buttons use a white background with a 1px Brand Blue border and blue text. All buttons have a 14px radius.
- **Cards:** Content is housed in cards with a white background and a subtle shadow. Large feature cards use a 24px radius; standard cards use a 20px radius.
- **Input Fields:** 48px height with a 14px radius and #ECECEC border. Focus states should transition the border to Brand Blue with a subtle 2px outer glow.
- **Chips/Tags:** Pill-shaped with a 999px radius. Use light background tints of the primary colors (e.g., 10% opacity) for categorization.
- **Lists:** Clean, border-less rows separated by 1px dividers. High horizontal padding (16px-24px) to ensure a premium feel.
- **AI Spark Elements:** Any component powered by AI should utilize the AI Purple and may feature a subtle gradient or "glow" effect to signify its dynamic nature.
- **Illustrations:** Use cinematic, soft-focus photography or hyper-realistic 3D renders. Avoid all cartoon or "corporate flat" illustration styles to maintain the high-end editorial feel.