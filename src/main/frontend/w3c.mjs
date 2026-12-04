import { readFileSync, writeFileSync } from 'node:fs';

const APP = 'src/main/resources/static/css/app.css';
const LEAFLET = 'src/main/resources/static/vendor/leaflet/leaflet.css';

function unwrapPropertiesFallback(css) {
  const marker = '@layer properties{@supports';
  const start = css.indexOf(marker);
  if (start < 0) {
    return css;
  }
  const supports = start + '@layer properties{'.length;
  const open = css.indexOf('{', supports);
  let depth = 0;
  let end = open;
  for (; end < css.length; end++) {
    if (css[end] === '{') {
      depth++;
    } else if (css[end] === '}' && --depth === 0) {
      break;
    }
  }
  return css.slice(0, supports) + css.slice(open + 1, end) + css.slice(end + 1);
}

function fixApp(css) {
  return unwrapPropertiesFallback(css)
    .replace(/@property\s+--[\w-]+\{[^}]*\}/g, '')
    .replace(/transition-property:[^;}]*/g, (decl) => decl.replace(/,--tw-gradient-(?:from|via|to)\b/g, ''));
}

function fixLeaflet(css) {
  return css
    .replace(/^[ \t]*mix-blend-mode:\s*plus-lighter;[ \t]*\r?\n/m, '')
    .replace(/^[ \t]*behavior:\s*url\(#default#VML\);[ \t]*\r?\n/m, '');
}

for (const [file, fix] of [[APP, fixApp], [LEAFLET, fixLeaflet]]) {
  const before = readFileSync(file, 'utf8');
  const after = fix(before);
  if (after !== before) {
    writeFileSync(file, after);
  }
  console.log(`${file}: ${before.length} -> ${after.length}`);
}
