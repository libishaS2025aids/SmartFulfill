const fs = require('fs');
const path = 'data.sql';
let text = fs.readFileSync(path, 'utf8');

text = text.replace('row_number, column_number', 'ow_number, column_number');

fs.writeFileSync(path, text, 'utf8');
console.log('Fixed data.sql');
