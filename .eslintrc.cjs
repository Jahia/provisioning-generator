// @jahia/eslint-config parses with @babel/eslint-parser: give it the React preset here,
// now that no Babel config file is left (Vite builds the module).
const babelPresetReact = require.resolve('@babel/preset-react', {paths: [require.resolve('@jahia/eslint-config')]});

module.exports = {
    extends: ['@jahia/eslint-config'],
    parserOptions: {
        requireConfigFile: false,
        babelOptions: {
            presets: [babelPresetReact]
        }
    },
    rules: {
        'react/prop-types': 'off'
    }
};
