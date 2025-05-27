import { defineConfig } from "cypress";

export default defineConfig({
  e2e: {
    specPattern: 'cypress/e2e/**/*.{cy,spec}.{js,jsx,ts,tsx}',
   
    // baseUrl: 'http://localhost/or3',
    // baseAPI: 'http://localhost/or3/itb-mshop',
     experimentalRunAllSpecs: true,
    // baseUrl: 'http://ip24or3.sit.kmutt.ac.th/or3',
    // baseAPI: 'http://ip24or3.sit.kmutt.ac.th/or3/itb-mshop',
    baseUrl: 'http://intproj24.sit.kmutt.ac.th/or3',
    baseAPI: 'http://intproj24.sit.kmutt.ac.th/or3/itb-mshop',

    setupNodeEvents(on, config) {
      // implement node event listeners here
    },
  },
});
