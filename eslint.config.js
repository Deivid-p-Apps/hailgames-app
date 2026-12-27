const { defineConfig } = require('eslint/config');
const expoConfig = require('eslint-config-expo/flat');
module.exports = defineConfig([
  expoConfig,
  { ignores: ['dist/*', 'node_modules/*', 'android/*', '.expo/*'] },
  {
    files: ['jest.setup.js', 'jest.config.js', 'babel.config.js', 'eslint.config.js'],
    languageOptions: { globals: { jest: 'readonly', module: 'readonly', require: 'readonly' } },
  },
]);
