/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{js,ts,jsx,tsx}"],
  corePlugins: {
    preflight: false,
  },
  theme: {
    extend: {
      colors: {
        forge: {
          ink: "#11130f",
          panel: "#191b17",
          lime: "#c9f36a",
        },
      },
    },
  },
  plugins: [],
};
