export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        ink: '#11253d',
        coral: '#ff6b57',
        sand: '#f8f4ec',
        teal: '#0d9488',
        gold: '#f3b63f'
      },
      fontFamily: {
        display: ['Poppins', 'sans-serif'],
        body: ['Manrope', 'sans-serif']
      },
      boxShadow: {
        soft: '0 20px 60px rgba(17, 37, 61, 0.12)'
      }
    },
  },
  plugins: [],
};
