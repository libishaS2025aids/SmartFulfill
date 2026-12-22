const fs = require('fs');
const path = 'src/main/resources/static/index.html';
let text = fs.readFileSync(path, 'utf8');

text = text.split('<i class="fa-solid fa-caret-down"></i>').join('?');

fs.writeFileSync(path, text, 'utf8');
console.log('Fixed index.html');
