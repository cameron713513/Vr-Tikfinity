const http = require('http');
const fs = require('fs');
const path = require('path');
const { WebSocketServer } = require('ws');

const PORT = Number(process.env.PORT || 8787);
const mappingPath = path.join(__dirname, 'mappings.json');
let mappings = JSON.parse(fs.readFileSync(mappingPath, 'utf8'));
const clients = new Set();

const server = http.createServer((req, res) => {
  if (req.method === 'GET' && req.url === '/health') {
    res.writeHead(200, {'content-type':'application/json'});
    return res.end(JSON.stringify({ok:true, clients:clients.size}));
  }
  if (req.method === 'GET' && req.url === '/mappings') {
    res.writeHead(200, {'content-type':'application/json'});
    return res.end(JSON.stringify(mappings));
  }
  if (req.method === 'POST' && req.url === '/event') {
    let body = '';
    req.on('data', chunk => body += chunk);
    req.on('end', () => {
      try {
        const event = JSON.parse(body || '{}');
        if (!event.gift || typeof event.gift !== 'string') throw new Error('gift is required');
        const action = mappings[event.gift];
        if (!action) {
          res.writeHead(202, {'content-type':'application/json'});
          return res.end(JSON.stringify({ok:true, ignored:true, reason:'No action mapped'}));
        }
        const message = JSON.stringify({
          type:'gift_action',
          gift:event.gift,
          action,
          user:String(event.user || 'viewer'),
          count:Math.max(1, Number(event.count || 1)),
          receivedAt:Date.now()
        });
        for (const client of clients) if (client.readyState === 1) client.send(message);
        res.writeHead(200, {'content-type':'application/json'});
        res.end(JSON.stringify({ok:true, action, deliveredTo:clients.size}));
      } catch (err) {
        res.writeHead(400, {'content-type':'application/json'});
        res.end(JSON.stringify({ok:false,error:err.message}));
      }
    });
    return;
  }
  res.writeHead(404); res.end('Not found');
});

const wss = new WebSocketServer({server});
wss.on('connection', ws => {
  clients.add(ws);
  ws.send(JSON.stringify({type:'bridge_status', connected:true}));
  ws.on('close', () => clients.delete(ws));
});
server.listen(PORT, '0.0.0.0', () => {
  console.log(`VR Live Chaos bridge listening on :${PORT}`);
});
