const multer = require('multer');
const path = require('path');
const fs = require('fs');

// Create uploads directory if it doesn't exist
const uploadsDir = path.join(__dirname, '../uploads');
if (!fs.existsSync(uploadsDir)) {
    fs.mkdirSync(uploadsDir, { recursive: true });
}

// Create chat-images subdirectory
const chatImagesDir = path.join(uploadsDir, 'chat-images');
if (!fs.existsSync(chatImagesDir)) {
    fs.mkdirSync(chatImagesDir, { recursive: true });
}

// Configure storage
const storage = multer.diskStorage({
    destination: function (req, file, cb) {
        cb(null, chatImagesDir);
    },
    filename: function (req, file, cb) {
        const uniqueSuffix = Date.now() + '-' + Math.round(Math.random() * 1E9);
        cb(null, 'chat-' + uniqueSuffix + path.extname(file.originalname));
    }
});

// File filter
const fileFilter = (req, file, cb) => {
    console.log('=== File Filter Debug ===');
    console.log('Original name:', file.originalname);
    console.log('Mimetype:', file.mimetype);
    console.log('Fieldname:', file.fieldname);
    
    const allowedTypes = /jpeg|jpg|png|gif|webp|bmp|tiff|svg/;
    const allowedMimeTypes = /image\/(jpeg|jpg|png|gif|webp|bmp|tiff|svg\+xml)/;
    
    const extname = allowedTypes.test(path.extname(file.originalname).toLowerCase());
    const mimetype = allowedMimeTypes.test(file.mimetype);
    
    console.log('Extension check:', extname);
    console.log('Mimetype check:', mimetype);
    console.log('File extension:', path.extname(file.originalname).toLowerCase());

    // Accept if either extension OR mimetype is valid (more permissive)
    if (mimetype || extname) {
        console.log('File accepted');
        return cb(null, true);
    } else {
        console.log('File rejected - Extension:', extname, 'Mimetype:', mimetype);
        cb(new Error(`Only image files are allowed! Received: ${file.mimetype} with extension: ${path.extname(file.originalname)}`));
    }
};

// Create multer upload instance
const upload = multer({
    storage: storage,
    limits: {
        fileSize: 5 * 1024 * 1024 // 5MB limit
    },
    fileFilter: fileFilter
});

module.exports = upload;

