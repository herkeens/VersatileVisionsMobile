const express = require('express');
const mongoose = require('mongoose');
const cors = require('cors');
const helmet = require('helmet');
const morgan = require('morgan');
const config = require('./config');
require('dotenv').config();

const app = express();

// Middleware
app.use(helmet());
app.use(morgan('combined'));
app.use(cors({
    origin: '*', // Allow all origins for development (restrict in production)
    credentials: true
}));
app.use(express.json({ limit: '10mb' }));
app.use(express.urlencoded({ extended: true }));
app.use('/uploads', express.static('uploads'));

// Routes
app.use('/api/auth', require('./routes/auth'));
app.use('/api/users', require('./routes/users'));
app.use('/api/messages', require('./routes/messages'));
app.use('/api/castings', require('./routes/castings'));
app.use('/api/trainings', require('./routes/trainings'));
app.use('/api/applications', require('./routes/applications'));

// Health check endpoint
app.get('/api/health', (req, res) => {
    res.json({ 
        status: 'OK', 
        message: 'Modeling Agency API is running',
        timestamp: new Date().toISOString()
    });
});

// Error handling middleware
app.use((err, req, res, next) => {
    console.error(err.stack);
    res.status(500).json({ 
        success: false, 
        message: 'Something went wrong!',
        error: process.env.NODE_ENV === 'development' ? err.message : 'Internal server error'
    });
});

// 404 handler
app.use((req, res) => {
    res.status(404).json({ 
        success: false, 
        message: 'Route not found' 
    });
});

// Connect to MongoDB
const connectDB = async () => {
    try {
        // Set connection options for better reliability
        const options = {
            serverSelectionTimeoutMS: 30000, // 30 seconds
            socketTimeoutMS: 45000, // 45 seconds
            maxPoolSize: 10,
            retryWrites: true,
            w: 'majority'
        };
        
        await mongoose.connect(config.MONGODB_URI, options);
        console.log('✅ MongoDB connected successfully');
        return true;
    } catch (error) {
        console.error('❌ MongoDB connection error:', error);
        console.error('💡 Make sure MongoDB Atlas IP whitelist includes your cPanel server IP');
        return false;
    }
};

// Initialize MongoDB connection (run async, don't block)
let dbConnected = false;
const initApp = async () => {
    try {
        const connected = await connectDB();
        if (connected) {
            dbConnected = true;
            console.log('✅ Application initialized successfully');
        } else {
            dbConnected = false;
            // Try to reconnect after 5 seconds
            setTimeout(() => {
                console.log('🔄 Attempting to reconnect to MongoDB...');
                initApp();
            }, 5000);
        }
    } catch (error) {
        console.error('❌ Failed to initialize application:', error);
        dbConnected = false;
        // Try to reconnect after 5 seconds
        setTimeout(() => {
            console.log('🔄 Attempting to reconnect to MongoDB...');
            initApp();
        }, 5000);
    }
};

// Start MongoDB connection immediately (non-blocking)
initApp();

// Export app for cPanel Node.js wrapper
// cPanel will handle http.createServer() and server.listen()
module.exports = app;
