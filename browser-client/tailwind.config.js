/** @type {import('tailwindcss').Config} */
module.exports = {
  content: ["./src/**/*.{js,jsx,ts,tsx}"],
  theme: {
    extend: {
      colors: {
        lightbrown: "#854a15",
        brown: "#311b07",
      },
      backgroundImage: {
        evoloria: "url('/public/bg/login_bg_2.png')",
      },
      fontSize: {
        xs: "0.5rem",
        sm: "0.7rem",
      },
    },
  },
  plugins: [],
};
