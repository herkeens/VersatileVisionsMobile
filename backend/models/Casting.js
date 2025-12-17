const mongoose = require('mongoose');

const castingSchema = new mongoose.Schema({
    title: {
        type: String,
        required: [true, 'Casting title is required'],
        trim: true
    },
    description: {
        type: String,
        required: [true, 'Casting description is required'],
        maxlength: 2000
    },
    client: {
        type: String,
        required: [true, 'Client name is required'],
        trim: true
    },
    location: {
        type: String,
        required: [true, 'Location is required'],
        trim: true
    },
    date: {
        type: Date,
        required: [true, 'Casting date is required']
    },
    time: {
        type: String,
        required: [true, 'Casting time is required']
    },
    category: {
        type: String,
        required: [true, 'Category is required'],
        enum: ['fashion', 'commercial', 'editorial', 'runway', 'photoshoot', 'other']
    },
    requirements: {
        ageRange: {
            min: Number,
            max: Number
        },
        gender: {
            type: String,
            enum: ['male', 'female', 'any']
        },
        height: {
            min: String,
            max: String
        },
        experience: {
            type: String,
            enum: ['beginner', 'intermediate', 'advanced', 'any']
        },
        specificRequirements: [String]
    },
    compensation: {
        type: {
            type: String,
            enum: ['paid', 'tfp', 'portfolio'],
            required: true
        },
        amount: {
            type: String,
            default: null
        },
        currency: {
            type: String,
            default: 'USD'
        }
    },
    images: [{
        url: String,
        description: String,
        uploadedAt: {
            type: Date,
            default: Date.now
        }
    }],
    status: {
        type: String,
        enum: ['active', 'paused', 'completed', 'cancelled'],
        default: 'active'
    },
    isFeatured: {
        type: Boolean,
        default: false
    },
    createdBy: {
        type: mongoose.Schema.Types.ObjectId,
        ref: 'User',
        required: true
    },
    applications: [{
        userId: {
            type: mongoose.Schema.Types.ObjectId,
            ref: 'User'
        },
        appliedAt: {
            type: Date,
            default: Date.now
        },
        status: {
            type: String,
            enum: ['pending', 'accepted', 'rejected'],
            default: 'pending'
        },
        notes: String
    }],
    tags: [String],
    contactInfo: {
        email: String,
        phone: String,
        website: String
    }
}, {
    timestamps: true
});

// Index for better query performance
castingSchema.index({ status: 1, date: 1 });
castingSchema.index({ category: 1, status: 1 });
castingSchema.index({ location: 1 });
castingSchema.index({ createdBy: 1 });
castingSchema.index({ isFeatured: 1, status: 1 });

// Virtual for application count
castingSchema.virtual('applicationCount').get(function() {
    return this.applications ? this.applications.length : 0;
});

// Virtual for accepted applications count
castingSchema.virtual('acceptedCount').get(function() {
    return this.applications ? this.applications.filter(app => app.status === 'accepted').length : 0;
});

// Method to add application
castingSchema.methods.addApplication = function(userId, notes = '') {
    // Check if user already applied
    const existingApplication = this.applications.find(app => 
        app.userId.toString() === userId.toString()
    );
    
    if (existingApplication) {
        throw new Error('User has already applied to this casting');
    }
    
    this.applications.push({
        userId,
        notes,
        status: 'pending'
    });
    
    return this.save();
};

// Method to update application status
castingSchema.methods.updateApplicationStatus = function(userId, status, notes = '') {
    const application = this.applications.find(app => 
        app.userId.toString() === userId.toString()
    );
    
    if (!application) {
        throw new Error('Application not found');
    }
    
    application.status = status;
    if (notes) {
        application.notes = notes;
    }
    
    return this.save();
};

// Static method to get active castings
castingSchema.statics.getActiveCastings = function(limit = 20, skip = 0) {
    return this.find({ status: 'active' })
        .populate('createdBy', 'displayName profileImageUrl')
        .sort({ isFeatured: -1, createdAt: -1 })
        .limit(limit)
        .skip(skip);
};

// Static method to get castings by category
castingSchema.statics.getCastingsByCategory = function(category, limit = 20, skip = 0) {
    return this.find({ category, status: 'active' })
        .populate('createdBy', 'displayName profileImageUrl')
        .sort({ isFeatured: -1, createdAt: -1 })
        .limit(limit)
        .skip(skip);
};

module.exports = mongoose.model('Casting', castingSchema);
