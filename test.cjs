const assert = require('node:assert/strict');
const vm = require('node:vm');
const fs = require('node:fs');
const ctx = vm.createContext({window:{},Response:class extends Response {async json(){return super.json()}}});
vm.runInContext(fs.readFileSync('extension/player.js','utf8'),ctx);
const player = {videoDetails:{videoId:'sample'},streamingData:{url:'https://example.googlevideo.com/videoplayback'}};
const data = {...player,playerAds:[1],adSlots:[2],adPlacements:[3]};
ctx.window.ytInitialPlayerResponse = {...data};
assert.deepEqual(ctx.window.ytInitialPlayerResponse,player);
const parse = vm.runInContext('JSON.parse',ctx);
function check(input,output) {
  assert.deepEqual(JSON.parse(JSON.stringify(parse(JSON.stringify(input)))), output);
}
check({playerResponse:data},{playerResponse:player});
check([{playerResponse:data}],[{playerResponse:player}]);
check({adSlots:[1]}, {adSlots:[1]});
check({entries:[{command:{reelWatchEndpoint:{adClientParams:{isAd:true}}}},player]}, {entries:[player]});
assert.throws(()=>parse('{'));
new ctx.Response(JSON.stringify(data)).json().then(value=>{
  assert.deepEqual(value,player);
  console.log('7 player checks passed');
});
