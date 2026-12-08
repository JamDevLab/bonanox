// Renders the GitHub social preview (docs/social-preview.png, 1280x640) plus the store graphics
// for fastlane/F-Droid: icon.png (512x512) and featureGraphic.png (1024x500).
// Usage: node tools/make-social.mjs   (looks for Chrome; otherwise set CHROME=<path>)
// Needs no server and no npm packages: the page is set directly in headless Chrome via the
// DevTools protocol (CDP) and all images are embedded as data: URIs.
// Run the screenshot test first: ./gradlew recordRoborazziDebug -Pscreenshots --tests '*DocScreenshotTest*'
'use strict';
import fs from 'node:fs';
import path from 'node:path';
import { spawn } from 'node:child_process';

// ES modules have no __dirname; import.meta.dirname is the folder of this file (Node 20.11+).
const ROOT = path.join(import.meta.dirname, '..');
const IMAGES = path.join(ROOT, 'fastlane', 'metadata', 'android', 'en-US', 'images');
const BROWSERS = [process.env.CHROME, '/usr/bin/google-chrome', '/usr/bin/chromium',
  'C:/Program Files/Google/Chrome/Application/chrome.exe',
  '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome'];
const browser = BROWSERS.find((b) => b && fs.existsSync(b));
if (!browser) { console.error('No Chrome found (set the CHROME environment variable).'); process.exit(1); }

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
const dataUri = (file, type = 'image/png') =>
  `data:${type};base64,` + fs.readFileSync(path.join(ROOT, file)).toString('base64');
const icon = dataUri('docs/icon.svg', 'image/svg+xml');
const shot = (n) => dataUri(`fastlane/metadata/android/en-US/images/phoneScreenshots/${n}.png`);

const COLORS = { bg: '#0D0F1E', glow: '#2A2363', text: '#E5E3F5', accent: '#C9BFFF', muted: '#A9A6C4', star: '#FFD98A' };

// A phone: rounded frame with a screenshot inside (screenshots are 400x860 dp, ratio 0.465).
const phone = (n, cls) => `<div class="phone ${cls}"><img src="${shot(n)}"></div>`;

const base = `*{box-sizing:border-box;margin:0;padding:0}
body{font-family:"Noto Sans","DejaVu Sans",sans-serif;color:${COLORS.text};position:relative;overflow:hidden;
  background:radial-gradient(900px 600px at 80% 35%,${COLORS.glow} 0%,${COLORS.bg} 70%)}
.phone{position:absolute;border-radius:26px;border:3px solid #34365a;background:${COLORS.bg};overflow:hidden;
  box-shadow:0 20px 50px rgba(0,0,0,.6)}
.phone img{width:100%;height:100%;display:block}
h1{font-weight:800;letter-spacing:-2px;line-height:1}
.tag{font-weight:600;color:${COLORS.accent}}
.sub{color:${COLORS.muted}}`;

const social = `<!doctype html><html><head><meta charset="utf-8"><style>${base}
html,body{width:1280px;height:640px}
.left{position:absolute;left:64px;top:40px;bottom:40px;width:580px;display:flex;flex-direction:column;justify-content:center}
.icon{width:140px;height:140px;border-radius:32px;box-shadow:0 10px 30px rgba(0,0,0,.5)}
h1{font-size:84px;margin-top:36px}
.tag{font-size:38px;margin-top:16px}
.sub{font-size:23px;line-height:1.45;margin-top:22px;max-width:540px}
.foot{position:absolute;left:64px;bottom:40px;font-size:19px;color:${COLORS.muted};letter-spacing:.3px}
.foot b{color:${COLORS.star}}
.phone{width:226px;height:486px}
.p1{left:690px;top:90px;transform:rotate(-5deg);z-index:1}
.p2{left:830px;top:72px;z-index:3}
.p3{left:970px;top:90px;transform:rotate(5deg);z-index:2}
</style></head><body>
<div class="left">
  <img class="icon" src="${icon}">
  <h1>Bona Nox</h1>
  <div class="tag">Sleep timer for Android</div>
  <div class="sub">Fades out and pauses your media,<br>then turns the screen off.</div>
</div>
<div class="foot"><b>Open source</b> &middot; Apache-2.0 &middot; English &amp; German</div>
${phone(2, 'p1')}${phone(4, 'p3')}${phone(1, 'p2')}
</body></html>`;

const feature = `<!doctype html><html><head><meta charset="utf-8"><style>${base}
html,body{width:1024px;height:500px}
.left{position:absolute;left:56px;top:0;bottom:0;width:520px;display:flex;flex-direction:column;justify-content:center}
.row{display:flex;align-items:center;gap:28px}
.icon{width:112px;height:112px;border-radius:26px;box-shadow:0 10px 30px rgba(0,0,0,.5)}
h1{font-size:72px}
.tag{font-size:32px;margin-top:28px}
.sub{font-size:21px;line-height:1.45;margin-top:14px}
.phone{width:200px;height:430px}
.p1{left:590px;top:60px;transform:rotate(-5deg);z-index:1}
.p2{left:770px;top:40px;transform:rotate(3deg);z-index:2}
</style></head><body>
<div class="left">
  <div class="row"><img class="icon" src="${icon}"><h1>Bona Nox</h1></div>
  <div class="tag">Sleep timer for Android</div>
  <div class="sub">Pauses your media and turns the screen off.</div>
</div>
${phone(1, 'p1')}${phone(3, 'p2')}
</body></html>`;

const iconPage = `<!doctype html><html><head><style>*{margin:0}html,body{width:512px;height:512px;background:transparent}</style></head>
<body><img src="${icon}" width="512" height="512"></body></html>`;

const jobs = [
  { html: social, width: 1280, height: 640, out: path.join(ROOT, 'docs', 'social-preview.png') },
  { html: feature, width: 1024, height: 500, out: path.join(IMAGES, 'featureGraphic.png') },
  { html: iconPage, width: 512, height: 512, out: path.join(IMAGES, 'icon.png') },
];

(async () => {
  // Browser profile lives in build/ (ignored by git), not in the system temp folder.
  const dir = path.join(ROOT, '.tools', 'chrome-social');
  fs.rmSync(dir, { recursive: true, force: true });
  fs.mkdirSync(dir, { recursive: true });
  const port = 9300 + Math.floor(Math.random() * 500);
  const chrome = spawn(browser, ['--headless=new', `--remote-debugging-port=${port}`, `--user-data-dir=${dir}`,
    '--no-first-run', '--disable-gpu', '--hide-scrollbars', 'about:blank'], { stdio: 'ignore' });
  const cleanup = () => { chrome.kill(); };
  process.on('exit', cleanup);
  try {
    let targets;
    for (let i = 0; i < 50 && !targets; i++) {
      try { targets = await (await fetch(`http://127.0.0.1:${port}/json`)).json(); } catch { await sleep(200); }
    }
    const page = targets.find((t) => t.type === 'page');
    const ws = new WebSocket(page.webSocketDebuggerUrl);
    await new Promise((r) => ws.addEventListener('open', r));
    let id = 0; const pending = new Map();
    ws.addEventListener('message', (m) => {
      const d = JSON.parse(m.data);
      if (d.id && pending.has(d.id)) {
        const [res, rej] = pending.get(d.id); pending.delete(d.id);
        d.error ? rej(new Error(d.error.message)) : res(d.result);
      }
    });
    const cdp = (method, params = {}) => new Promise((res, rej) => {
      const n = ++id; pending.set(n, [res, rej]); ws.send(JSON.stringify({ id: n, method, params }));
    });
    await cdp('Page.enable');
    const { frameTree } = await cdp('Page.getFrameTree');
    for (const job of jobs) {
      await cdp('Emulation.setDeviceMetricsOverride', { width: job.width, height: job.height, deviceScaleFactor: 1, mobile: false });
      await cdp('Emulation.setDefaultBackgroundColorOverride', { color: { r: 0, g: 0, b: 0, a: 0 } });
      await cdp('Page.setDocumentContent', { frameId: frameTree.frame.id, html: job.html });
      await sleep(800);
      const r = await cdp('Page.captureScreenshot', { format: 'png' });
      fs.mkdirSync(path.dirname(job.out), { recursive: true });
      fs.writeFileSync(job.out, Buffer.from(r.data, 'base64'));
      console.log('Wrote', path.relative(ROOT, job.out), fs.statSync(job.out).size, 'bytes');
    }
  } finally { cleanup(); }
  process.exit(0);
})().catch((e) => { console.error(e); process.exit(1); });
