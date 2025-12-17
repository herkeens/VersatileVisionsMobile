const mongoose = require('mongoose');
const User = require('../models/User');
const config = require('../config');
require('dotenv').config();

const setupDatabase = async () => {
    try {
        // Connect to MongoDB
        await mongoose.connect(config.MONGODB_URI);
        console.log('✅ Connected to MongoDB');

        // Check if admin user already exists
        const existingAdmin = await User.findOne({ email: process.env.ADMIN_EMAIL || 'admin@modelingagency.com' });
        
        if (existingAdmin) {
            console.log('✅ Admin user already exists');
            return;
        }

        // Create admin user
        const adminData = {
            email: process.env.ADMIN_EMAIL || 'admin@modelingagency.com',
            password: process.env.ADMIN_PASSWORD || 'admin123',
            displayName: 'Admin',
            firstName: 'Admin',
            lastName: 'User',
            role: 'admin'
        };

        const admin = new User(adminData);
        await admin.save();

        console.log('✅ Admin user created successfully');
        console.log(`📧 Email: ${admin.email}`);
        console.log(`🔑 Password: ${process.env.ADMIN_PASSWORD || 'admin123'}`);

    } catch (error) {
        console.error('❌ Setup error:', error);
    } finally {
        await mongoose.connection.close();
        console.log('✅ Database connection closed');
    }
};

// Run setup if this file is executed directly
if (require.main === module) {
    setupDatabase();
}

module.exports = setupDatabase;
