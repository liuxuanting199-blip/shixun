/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{vue,js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        // === Brand (single source of truth, see src/theme/index.ts) ===
        brand: {
          DEFAULT: '#5B6CFF',
          hover: '#4A5BEE',
          pressed: '#3B4BDD',
          tint: '#b7c4ff',
          tintSoft: '#dce1ff',
          tintText: '#001551',
          surface: '#FFFFFF',
          background: '#F7F8FC',
          border: '#ECECEC'
        },
        // === Text ===
        text: {
          primary: '#1F2937',
          secondary: '#6B7280',
          tertiary: '#9CA3AF',
          inverse: '#FFFFFF'
        },
        // === AI (Spark) ===
        spark: {
          DEFAULT: '#7857F8',
          surface: '#F5F3FF',
          border: '#EDE9FE'
        },
        // === Semantic ===
        success: '#10B981',
        warning: '#F59E0B',
        error: '#EF4444',
        // === Surface stack ===
        surface: {
          card: '#FFFFFF',
          muted: '#F9FAFB',
          elevated: '#FFFFFF'
        }
      },
      borderRadius: {
        sm: '4px',
        DEFAULT: '8px',
        md: '12px',
        lg: '14px',
        xl: '20px',
        '2xl': '24px',
        pill: '9999px'
      },
      boxShadow: {
        card: '0 2px 16px rgba(108,142,239,0.10)',
        ambient: '0 8px 30px rgba(0,0,0,0.06)',
        focus: '0 0 0 2px rgba(91,108,255,0.2)'
      },
      fontFamily: {
        sans: [
          'Inter',
          '-apple-system',
          'BlinkMacSystemFont',
          '"PingFang SC"',
          '"Hiragino Sans GB"',
          '"Microsoft YaHei"',
          'sans-serif'
        ]
      },
      fontSize: {
        h1: ['32px', { lineHeight: '1.2', letterSpacing: '-0.02em', fontWeight: '700' }],
        'h1-mobile': ['28px', { lineHeight: '1.2', fontWeight: '700' }],
        h2: ['26px', { lineHeight: '1.3', letterSpacing: '-0.01em', fontWeight: '600' }],
        h3: ['22px', { lineHeight: '1.4', fontWeight: '600' }],
        title: ['20px', { lineHeight: '1.4', fontWeight: '600' }],
        body: ['16px', { lineHeight: '1.6', fontWeight: '400' }],
        caption: ['14px', { lineHeight: '1.5', fontWeight: '400' }],
        label: ['12px', { lineHeight: '1', letterSpacing: '0.02em', fontWeight: '500' }]
      },
      spacing: {
        nav: '72px',
        hero: '220px',
        max: '1440px',
        container: '1200px',
        gutter: '24px',
        desktop: '40px',
        mobile: '16px'
      }
    }
  },
  plugins: []
}
