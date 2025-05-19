import { defineConfig } from "cypress";

export default defineConfig({
  e2e: {
    specPattern: 'cypress/e2e/**/*.{cy,spec}.{js,jsx,ts,tsx}',
   
    // baseUrl: 'http://localhost',
    //  baseAPI: 'http://localhost/itb-mshop',
     experimentalRunAllSpecs: true,
    baseUrl: 'http://ip24or3.sit.kmutt.ac.th',
    baseAPI: 'http://ip24or3.sit.kmutt.ac.th/itb-mshop',
    setupNodeEvents(on, config) {
      // implement node event listeners here
    },
  },
});
