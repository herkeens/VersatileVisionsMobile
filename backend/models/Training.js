const mongoose = require('mongoose');

const trainingSchema = new mongoose.Schema({
    title: {
        type: String,
        required: [true, 'Training title is required'],
        trim: true
    },
    description: {
        type: String,
        required: [true, 'Training description is required'],
        maxlength: 2000
    },
    instructor: {
        name: {
            type: String,
            required: [true, 'Instructor name is required'],
            trim: true
        },
        bio: String,
        experience: String,
        profileImageUrl: String
    },
    duration: {
        type: Number,
        required: [true, 'Duration is required'],
        min: 1
    },
    durationUnit: {
        type: String,
        enum: ['minutes', 'hours', 'days', 'weeks'],
        default: 'hours'
    },
    level: {
        type: String,
        enum: ['beginner', 'intermediate', 'advanced'],
        required: [true, 'Level is required']
    },
    category: {
        type: String,
        required: [true, 'Category is required'],
        enum: ['modeling', 'photography', 'fashion', 'business', 'fitness', 'makeup', 'runway', 'acting', 'communication', 'other']
    },
    price: {
        amount: {
            type: Number,
            required: [true, 'Price amount is required'],
            min: 0
        },
        currency: {
            type: String,
            default: 'USD'
        },
        type: {
            type: String,
            enum: ['free', 'paid'],
            default: 'paid'
        }
    },
    schedule: {
        startDate: {
            type: Date,
            required: [true, 'Start date is required']
        },
        endDate: Date,
        timeSlots: [{
            day: {
                type: String,
                enum: ['monday', 'tuesday', 'wednesday', 'thursday', 'friday', 'saturday', 'sunday']
            },
            startTime: String,
            endTime: String
        }]
    },
    location: {
        type: {
            type: String,
            enum: ['physical', 'online', 'hybrid'],
            default: 'physical'
        },
        address: String,
        city: String,
        state: String,
        country: String,
        onlineLink: String,
        meetingId: String
    },
    maxParticipants: {
        type: Number,
        default: null
    },
    requirements: {
        ageRange: {
            min: Number,
            max: Number
        },
        experience: {
            type: String,
            enum: ['beginner', 'intermediate', 'advanced', 'any']
        },
        equipment: [String],
        prerequisites: [String]
    },
    curriculum: [{
        module: String,
        topics: [String],
        duration: Number,
        description: String
    }],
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
        enum: ['draft', 'published', 'archived', 'cancelled'],
        default: 'published'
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
    enrolledUsers: [{
        userId: {
            type: mongoose.Schema.Types.ObjectId,
            ref: 'User'
        },
        enrolledAt: {
            type: Date,
            default: Date.now
        },
        status: {
            type: String,
            enum: ['enrolled', 'completed', 'dropped'],
            default: 'enrolled'
        },
        progress: {
            type: Number,
            default: 0,
            min: 0,
            max: 100
        },
        completionDate: Date,
        certificateUrl: String
    }],
    reviews: [{
        userId: {
            type: mongoose.Schema.Types.ObjectId,
            ref: 'User'
        },
        rating: {
            type: Number,
            min: 1,
            max: 5,
            required: true
        },
        comment: {
            type: String,
            maxlength: 500
        },
        createdAt: {
            type: Date,
            default: Date.now
        }
    }],
    tags: [String],
    materials: [{
        name: String,
        type: String,
        url: String,
        description: String
    }]
}, {
    timestamps: true
});

// Index for better query performance
trainingSchema.index({ status: 1, 'schedule.startDate': 1 });
trainingSchema.index({ category: 1, level: 1 });
trainingSchema.index({ 'location.city': 1 });
trainingSchema.index({ createdBy: 1 });
trainingSchema.index({ isFeatured: 1, status: 1 });

// Virtual for enrollment count
trainingSchema.virtual('enrollmentCount').get(function() {
    return this.enrolledUsers ? this.enrolledUsers.filter(user => user.status === 'enrolled').length : 0;
});

// Virtual for average rating
trainingSchema.virtual('averageRating').get(function() {
    if (!this.reviews || this.reviews.length === 0) return 0;
    const sum = this.reviews.reduce((acc, review) => acc + review.rating, 0);
    return Math.round((sum / this.reviews.length) * 10) / 10; // Round to 1 decimal place
});

// Method to enroll user
trainingSchema.methods.enrollUser = function(userId) {
    // Check if user already enrolled
    const existingEnrollment = this.enrolledUsers.find(enrollment => 
        enrollment.userId.toString() === userId.toString()
    );
    
    if (existingEnrollment) {
        throw new Error('User is already enrolled in this training');
    }
    
    // Check if training is full
    if (this.maxParticipants && this.enrollmentCount >= this.maxParticipants) {
        throw new Error('Training is full');
    }
    
    this.enrolledUsers.push({
        userId,
        status: 'enrolled'
    });
    
    return this.save();
};

// Method to update enrollment status
trainingSchema.methods.updateEnrollmentStatus = function(userId, status, progress = null) {
    const enrollment = this.enrolledUsers.find(enrollment => 
        enrollment.userId.toString() === userId.toString()
    );
    
    if (!enrollment) {
        throw new Error('User is not enrolled in this training');
    }
    
    enrollment.status = status;
    if (progress !== null) {
        enrollment.progress = progress;
    }
    
    if (status === 'completed') {
        enrollment.completionDate = new Date();
    }
    
    return this.save();
};

// Static method to get published trainings
trainingSchema.statics.getPublishedTrainings = function(limit = 20, skip = 0) {
    return this.find({ status: 'published' })
        .populate('createdBy', 'displayName profileImageUrl')
        .sort({ isFeatured: -1, 'schedule.startDate': 1 })
        .limit(limit)
        .skip(skip);
};

// Static method to get trainings by category
trainingSchema.statics.getTrainingsByCategory = function(category, limit = 20, skip = 0) {
    return this.find({ category, status: 'published' })
        .populate('createdBy', 'displayName profileImageUrl')
        .sort({ isFeatured: -1, 'schedule.startDate': 1 })
        .limit(limit)
        .skip(skip);
};

module.exports = mongoose.model('Training', trainingSchema);
