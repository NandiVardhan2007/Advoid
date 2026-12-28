const fs = require('node:fs');
const filters = ['||doubleclick.net^','||googlesyndication.com^','||googleadservices.com^','||youtube.com/pagead/'];
const rules = filters.map((urlFilter,i)=>({
  id:i+1, action:{type:'block'},
  condition:{urlFilter,resourceTypes:['script','image','xmlhttprequest','sub_frame','ping','media']}
}));
fs.writeFileSync('extension/rules.json', JSON.stringify(rules,null,2)+'\n');
