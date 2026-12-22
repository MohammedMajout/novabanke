import { writeFileSync } from 'node:fs';

const raw = process.env.API_URL?.trim().replace(/\/$/, '');
if (!raw) {
  console.error('API_URL est obligatoire pour le build Vercel, par exemple https://novabank-api.onrender.com');
  process.exit(1);
}

const apiUrl = raw.endsWith('/api/v1') ? raw : `${raw}/api/v1`;
const content = `export const environment = {\n  production: true,\n  apiUrl: '${apiUrl}',\n};\n`;
writeFileSync(new URL('../src/environments/environment.ts', import.meta.url), content);
console.log(`apiUrl=${apiUrl}`);
