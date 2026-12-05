/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,jsx,ts,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        navy: {
          900: '#0B1739',
          800: '#102357',
          700: '#173175',
        },
        royal: {
          600: '#1D4ED8',
          500: '#2563EB',
        },
        indigo: {
          600: '#4F46E5',
          500: '#6366F1',
        },
        ice: {
          50: '#F4F7FE',
          100: '#E8EFFD',
        },
        accent: {
          purple: '#7C3AED',
          soft: '#EDE9FE',
        }
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', '-apple-system', 'Segoe UI', 'Roboto', 'sans-serif'],
      },
      boxShadow: {
        card: '0 8px 30px rgba(11, 23, 57, 0.06)',
        'card-hover': '0 14px 36px rgba(29, 78, 216, 0.12)',
      }
    },
  },
  plugins: [],
};
