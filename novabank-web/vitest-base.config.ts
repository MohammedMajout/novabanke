import { defineConfig } from 'vitest/config';

/**
 * Le dossier du projet contient des parenthèses. Vitest les lit comme un motif,
 * donc les chemins de tests sont échappés avant la recherche des fichiers.
 */
export default defineConfig({
  plugins: [
    {
      name: 'escape-glob-parentheses',
      config(config) {
        const include = config.test?.include;
        if (!include) return;
        const patterns = Array.isArray(include) ? include : [include];
        config.test ??= {};
        config.test.include = patterns.map((pattern) =>
          typeof pattern === 'string' ? pattern.replace(/[()]/g, (char) => `\\${char}`) : pattern,
        );
      },
    },
  ],
});
