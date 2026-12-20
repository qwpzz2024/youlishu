// 静态文件服务器：只做一件事——把当前目录里的网页稳定地发给浏览器
// 用法：node server.js   （端口默认 8765，可用环境变量 PORT 覆盖）
const http = require('http');
const fs = require('fs');
const path = require('path');
const os = require('os');

const ROOT = __dirname;
const PORT = parseInt(process.env.PORT || '8765', 10);

const MIME = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'text/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.webmanifest': 'application/manifest+json; charset=utf-8',
  '.txt': 'text/plain; charset=utf-8',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.gif': 'image/gif',
  '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon',
  '.pdf': 'application/pdf',
  '.webp': 'image/webp',
  '.woff2': 'font/woff2'
};

function lanIPs() {
  const out = [];
  const nets = os.networkInterfaces();
  for (const name of Object.keys(nets)) {
    for (const ni of nets[name] || []) {
      if (ni.family === 'IPv4' && !ni.internal) out.push(ni.address);
    }
  }
  return out;
}

const server = http.createServer((req, res) => {
  try {
    let urlPath;
    try {
      urlPath = decodeURIComponent((req.url || '/').split('?')[0].split('#')[0]);
    } catch (e) {
      urlPath = '/';
    }
    if (urlPath === '/' || urlPath === '') urlPath = '/index.html';
    if (urlPath.endsWith('/')) urlPath += 'index.html';

    const safe = path.normalize(urlPath).replace(/^(\.\.[\/\\])+/, '').replace(/^[\/\\]+/, '');
    const file = path.join(ROOT, safe);

    // 只允许访问站点目录内的文件
    if (!file.startsWith(ROOT)) {
      res.writeHead(403, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('403 禁止访问');
      return;
    }

    fs.stat(file, (err, st) => {
      if (err || !st.isFile()) {
        res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
        res.end('404 没有这个文件');
        return;
      }
      const type = MIME[path.extname(file).toLowerCase()] || 'application/octet-stream';
      res.writeHead(200, {
        'Content-Type': type,
        'Content-Length': st.size,
        'Cache-Control': 'no-cache',
        'X-Content-Type-Options': 'nosniff'
      });
      if (req.method === 'HEAD') { res.end(); return; }
      const stream = fs.createReadStream(file);
      stream.on('error', () => { try { res.destroy(); } catch (e) {} });
      res.on('close', () => { try { stream.destroy(); } catch (e) {} });
      stream.pipe(res);
    });
  } catch (e) {
    try {
      res.writeHead(500, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('500 服务器内部错误');
    } catch (_) {}
  }
});

// 单个连接出问题不影响整个服务
server.on('clientError', (err, socket) => {
  try { socket.end('HTTP/1.1 400 Bad Request\r\n\r\n'); } catch (e) {}
});
server.on('error', (e) => {
  if (e.code === 'EADDRINUSE') {
    console.error('[ERROR] Port ' + PORT + ' is already in use.');
    console.error('        Try:  set PORT=8766  then run this file again.');
  } else {
    console.error('[ERROR] Failed to start: ' + e.message);
  }
  process.exit(1);
});

server.keepAliveTimeout = 65000;
server.headersTimeout = 70000;
server.requestTimeout = 0;
server.listen(PORT, '0.0.0.0', () => {
  console.log('');
  console.log('  Server is running. Keep this window open.');
  console.log('');
  console.log('  This PC : http://127.0.0.1:' + PORT + '/');
  for (const ip of lanIPs()) {
    console.log('  Phone   : http://' + ip + ':' + PORT + '/');
  }
  console.log('');
  console.log('  Close this window (or Ctrl+C) to stop.');
  console.log('');
});

process.on('uncaughtException', (e) => {
  console.error('[WARN] Caught: ' + e.message + ' (server keeps running)');
});
process.on('unhandledRejection', () => {});
