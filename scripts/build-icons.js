const fs = require('fs');
const path = require('path');
const sharp = require('sharp');
const pngToIco = require('png-to-ico');
(async () => {
  const dir = path.join(__dirname, '..', 'assets');
  const svg = path.join(dir, 'zuno-icon.svg');
  const png = path.join(dir, 'zuno-icon.png');
  const ico = path.join(dir, 'zuno-icon.ico');
  await sharp(svg).resize(512, 512).png().toFile(png);
  fs.writeFileSync(ico, await pngToIco(png));
  console.log('Generated Zuno PNG and Windows ICO icons.');
})().catch(err => { console.error(err); process.exit(1); });
