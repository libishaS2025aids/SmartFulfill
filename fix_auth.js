const fs = require('fs');

// Fix auth.js
const authPath = 'src/main/resources/static/js/auth.js';
let authText = fs.readFileSync(authPath, 'utf8');

authText = authText.replace("password: 'admin123'", "password: 'password123'");
authText = authText.replace("password: 'operator123'", "password: 'password123'");
authText = authText.replace("name: 'Priya Sharma'", "name: 'Warehouse Operator'");
authText = authText.replace("email: 'accountant@smartfulfill.com'", "email: 'finance@smartfulfill.com'");
authText = authText.replace("password: 'accountant123'", "password: 'password123'");
authText = authText.replace("name: 'Rahul Verma'", "name: 'Finance Lead'");
authText = authText.replace("admin123 / operator123 / accountant123", "password123");
authText = authText.replace("admin123, operator123, accountant123", "password123");

fs.writeFileSync(authPath, authText, 'utf8');
console.log('Fixed auth.js');

// Fix index.html
const indexPath = 'src/main/resources/static/index.html';
let indexText = fs.readFileSync(indexPath, 'utf8');

indexText = indexText.split("'admin123'").join("'password123'");
indexText = indexText.split("'operator123'").join("'password123'");
indexText = indexText.split("'accountant@smartfulfill.com', 'accountant123'").join("'finance@smartfulfill.com', 'password123'");
indexText = indexText.split("Priya Sharma").join("Warehouse Operator");
indexText = indexText.split("Rahul Verma").join("Finance Lead");
// also fix the data attributes for the chips
indexText = indexText.split('data-pass="admin123"').join('data-pass="password123"');
indexText = indexText.split('data-pass="operator123"').join('data-pass="password123"');
indexText = indexText.split('data-email="accountant@smartfulfill.com" data-pass="accountant123"').join('data-email="finance@smartfulfill.com" data-pass="password123"');

fs.writeFileSync(indexPath, indexText, 'utf8');
console.log('Fixed index.html');
