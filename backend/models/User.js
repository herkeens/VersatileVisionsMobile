const mongoose = require('mongoose');
const bcrypt = require('bcryptjs');

const userSchema = new mongoose.Schema({
    email: {
        type: String,
        required: [true, 'Email is required'],
        unique: true,
        lowercase: true,
        trim: true,
        index: true
    },
    password: {
        type: String,
        minlength: 6
    },
    googleId: {
        type: String,
        sparse: true,
        unique: true
    },
    firebaseUid: {
        type: String,
        sparse: true,
        unique: true
    },
    displayName: {
        type: String,
        required: [true, 'Display name is required'],
        trim: true
    },
    firstName: {
        type: String,
        trim: true
    },
    lastName: {
        type: String,
        trim: true
    },
    phone: {
        type: String,
        trim: true
    },
    profileImageUrl: {
        type: String,
        default: null
    },
    role: {
        type: String,
        enum: ['user', 'admin'],
        default: 'user'
    },
    isActive: {
        type: Boolean,
        default: true
    },
    dateOfBirth: {
        type: Date
    },
    gender: {
        type: String,
        enum: ['male', 'female', 'other']
    },
    height: {
        type: String,
        trim: true
    },
    weight: {
        type: String,
        trim: true
    },
    measurements: {
        chest: String,
        waist: String,
        hips: String,
        bust: String,
        cup: String,
        collar: String,
        suit: String,
        shoe: String
    },
    eyeColor: {
        type: String,
        trim: true
    },
    hairColor: {
        type: String,
        trim: true
    },
    experience: {
        type: String,
        enum: ['beginner', 'intermediate', 'advanced'],
        default: 'beginner'
    },
    location: {
        city: String,
        state: String,
        country: String
    },
    bio: {
        type: String,
        maxlength: 500
    },
    socialMedia: {
        instagram: String,
        facebook: String,
        twitter: String,
        website: String
    },
    portfolio: [{
        imageUrl: String, // Main/primary image
        imageUrls: [String], // All uploaded images
        description: String,
        category: String,
        // Model measurements for this portfolio item
        height: String,
        chest: String,
        bust: String,
        cup: String,
        waist: String,
        hips: String,
        collar: String,
        suit: String,
        shoe: String,
        hairColor: String,
        eyeColor: String,
        instagram: String,
        uploadedAt: {
            type: Date,
            default: Date.now
        }
    }],
    lastLogin: {
        type: Date,
        default: Date.now
    }
}, {
    timestamps: true
});

// Index for better query performance
// Email index removed - already defined with unique: true and index: true
userSchema.index({ role: 1 });
userSchema.index({ isActive: 1 });

// Hash password before saving
userSchema.pre('save', async function(next) {
    if (!this.isModified('password')) return next();
    
    try {
        const salt = await bcrypt.genSalt(12);
        this.password = await bcrypt.hash(this.password, salt);
        next();
    } catch (error) {
        next(error);
    }
});

// Compare password method
userSchema.methods.comparePassword = async function(candidatePassword) {
    return await bcrypt.compare(candidatePassword, this.password);
};

// Remove password from JSON output
userSchema.methods.toJSON = function() {
    const user = this.toObject();
    delete user.password;
    return user;
};

// Static method to find user by email
userSchema.statics.findByEmail = function(email) {
    return this.findOne({ email: email.toLowerCase(), isActive: true });
};

module.exports = mongoose.model('User', userSchema);
