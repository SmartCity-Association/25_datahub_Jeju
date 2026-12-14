import { copyFileSync, cpSync } from 'node:fs';

const vendor = 'src/main/resources/static/vendor';

copyFileSync('node_modules/lucide/dist/umd/lucide.min.js', `${vendor}/lucide.min.js`);
copyFileSync('node_modules/lucide/LICENSE', `${vendor}/lucide.LICENSE`);
copyFileSync('node_modules/leaflet/LICENSE', `${vendor}/leaflet/LICENSE`);
for (const file of ['leaflet.js', 'leaflet.css']) {
  copyFileSync(`node_modules/leaflet/dist/${file}`, `${vendor}/leaflet/${file}`);
}
cpSync('node_modules/leaflet/dist/images', `${vendor}/leaflet/images`, { recursive: true });
