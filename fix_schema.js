const fs = require('fs');

const path = 'schema.sql';
let text = fs.readFileSync(path, 'utf8');

text = text.replace('row_number INT', '`row_number` INT');
text = text.replace('column_number INT', '`column_number` INT');

fs.writeFileSync(path, text, 'utf8');
console.log('Fixed schema.sql');
