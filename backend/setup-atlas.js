#!/usr/bin/env node

const readline = require('readline');

const rl = readline.createInterface({
    input: process.stdin,
    output: process.stdout
});

console.log('🚀 MongoDB Atlas Setup for Modeling Agency');
console.log('==========================================\n');

console.log('📋 Steps to get your connection string:');
console.log('1. Go to https://www.mongodb.com/atlas');
console.log('2. Create a free account');
console.log('3. Create a FREE cluster (M0 Sandbox)');
console.log('4. Create a database user (Database Access)');
console.log('5. Add your IP to Network Access (0.0.0.0/0 for development)');
console.log('6. Get connection string from "Connect" → "Connect your application"\n');

rl.question('Enter your MongoDB Atlas connection string: ', (connectionString) => {
    if (!connectionString.includes('mongodb+srv://')) {
        console.log('❌ Invalid connection string. It should start with mongodb+srv://');
        rl.close();
        return;
    }
    
    // Update config.js with the connection string
    const fs = require('fs');
    const path = require('path');
    
    const configPath = path.join(__dirname, 'config.js');
    let configContent = fs.readFileSync(configPath, 'utf8');
    
    // Replace the default connection string
    configContent = configContent.replace(
        /MONGODB_URI: process\.env\.MONGODB_URI \|\| '[^']*'/,
        `MONGODB_URI: process.env.MONGODB_URI || '${connectionString}'`
    );
    
    fs.writeFileSync(configPath, configContent);
    
    console.log('✅ Configuration updated successfully!');
    console.log('🔧 Connection string saved to config.js');
    console.log('\n📝 Next steps:');
    console.log('1. Run: npm run dev');
    console.log('2. Run: node utils/setup.js (to create admin user)');
    console.log('3. Test your API at: http://localhost:5000/api/health');
    
    rl.close();
});

rl.on('close', () => {
    process.exit(0);
});
