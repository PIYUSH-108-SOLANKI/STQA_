const { defineConfig } = require('cypress');

module.exports = defineConfig({
  video: false,
  viewportWidth: 1280,
  viewportHeight: 900,
  screenshotsFolder: 'artifacts/screenshots',
  reporter: 'junit',
  reporterOptions: {
    mochaFile: 'artifacts/junit/cyp-01.xml',
  },
  e2e: {
    baseUrl: 'https://demo.mage-os.org/',
    supportFile: false,
  },
});
