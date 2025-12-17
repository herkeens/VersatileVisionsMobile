module.exports = {
    // Server Configuration
    // cPanel will assign PORT via environment variable
    PORT: process.env.PORT || 3000,
    NODE_ENV: process.env.NODE_ENV || 'development',
    
    // MongoDB Configuration
    // Use environment variable in production, fallback to default for development
    MONGODB_URI: process.env.MONGODB_URI || 'mongodb+srv://keens_db_user:6MlLAwOFmwaPYip9@modelingagency.czmblhh.mongodb.net/modeling_agency?retryWrites=true&w=majority&appName=ModelingAgency',
    
    // JWT Configuration
    // IMPORTANT: Change JWT_SECRET in production via environment variable!
    JWT_SECRET: process.env.JWT_SECRET || 'your-super-secret-jwt-key-change-this-in-production-make-it-very-long-and-random',
    JWT_EXPIRE: process.env.JWT_EXPIRE || '7d',
    
    // Admin Configuration
    ADMIN_EMAIL: process.env.ADMIN_EMAIL || 'admin@modelingagency.com',
    ADMIN_PASSWORD: process.env.ADMIN_PASSWORD || 'admin123',
    
    // File Upload Configuration
    MAX_FILE_SIZE: parseInt(process.env.MAX_FILE_SIZE) || 10485760, // 10MB
    UPLOAD_PATH: process.env.UPLOAD_PATH || 'uploads'
};
