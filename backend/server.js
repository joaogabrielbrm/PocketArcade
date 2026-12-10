// Small persistent JSON WebService for Defesaço. Requires Node.js 18+; no npm packages.
const http = require('node:http');
const fs = require('node:fs');
const path = require('node:path');
const crypto = require('node:crypto');

const PORT = Number(process.env.PORT || 3000);
const FILE = path.join(__dirname, 'matches.json');
function readMatches() {
  try { return JSON.parse(fs.readFileSync(FILE, 'utf8')); }
  catch (e) { if (e.code === 'ENOENT') return []; throw e; }
}
function send(res, status, payload) {
  res.writeHead(status, { 'Content-Type': 'application/json; charset=utf-8', 'Access-Control-Allow-Origin': '*' });
  res.end(JSON.stringify(payload));
}
http.createServer((req, res) => {
  if (req.method === 'OPTIONS') { res.writeHead(204, { 'Access-Control-Allow-Origin': '*', 'Access-Control-Allow-Methods': 'GET, POST, OPTIONS', 'Access-Control-Allow-Headers': 'Content-Type' }); return res.end(); }
  if (req.url.split('?')[0] !== '/api/matches') return send(res, 404, { error: 'Not found' });
  if (req.method === 'GET') {
    try { return send(res, 200, readMatches().sort((a, b) => b.date.localeCompare(a.date))); }
    catch { return send(res, 500, { error: 'Could not read match history' }); }
  }
  if (req.method === 'POST') {
    let body = '';
    req.on('data', chunk => { body += chunk; if (body.length > 16384) req.destroy(); });
    req.on('end', () => {
      try {
        const input = JSON.parse(body);
        if (typeof input.player !== 'string' || !input.player.trim() || !Number.isInteger(input.score) || input.score < 0 || !Number.isInteger(input.durationSeconds) || typeof input.newRecord !== 'boolean' || Number.isNaN(Date.parse(input.date))) return send(res, 400, { error: 'Invalid match payload' });
        const matches = readMatches();
        const match = { id: crypto.randomUUID(), player: input.player.trim().slice(0, 24), date: new Date(input.date).toISOString(), score: input.score, durationSeconds: input.durationSeconds, newRecord: input.newRecord };
        matches.push(match);
        fs.writeFileSync(FILE, JSON.stringify(matches, null, 2));
        return send(res, 201, match);
      } catch { return send(res, 400, { error: 'Invalid JSON or storage error' }); }
    });
    return;
  }
  res.setHeader('Allow', 'GET, POST, OPTIONS'); return send(res, 405, { error: 'Method not allowed' });
}).listen(PORT, '0.0.0.0', () => console.log(`Defesaço WebService listening on http://localhost:${PORT}/api/matches`));
