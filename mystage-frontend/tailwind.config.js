module.exports = {
  content: ["./src/**/*.{html,ts}"],
  theme: {
    extend: {
      fontSize: {
        'fluid-sm':   'clamp(0.8rem, 0.9vw, 1rem)',
        'fluid-base': 'clamp(0.9rem, 1.1vw, 1.125rem)',
        'fluid-lg':   'clamp(1rem, 1.3vw, 1.25rem)',
        'fluid-xl':   'clamp(1.125rem, 1.8vw, 1.5rem)',
        'fluid-2xl':  'clamp(1.375rem, 2.5vw, 2.25rem)',
        'fluid-3xl':  'clamp(1.75rem, 3.5vw, 3rem)',
        'fluid-4xl':  'clamp(2rem, 5vw, 4rem)',
      },
    },
  },
  plugins: [require('@tailwindcss/forms')],
}
