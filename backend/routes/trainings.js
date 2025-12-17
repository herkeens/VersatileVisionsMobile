const express = require('express');
const router = express.Router();
const Training = require('../models/Training');
const { authenticateToken, requireAdmin, optionalAuth } = require('../middleware/auth');

// @route   GET /api/trainings
// @desc    Get all published trainings
// @access  Public
router.get('/', optionalAuth, async (req, res) => {
    try {
        const { page = 1, limit = 20, category, level, location, search } = req.query;
        const skip = (page - 1) * limit;

        // For admin users, show both published and draft trainings
        // For regular users, only show published trainings
        let query = {};
        console.log('=== DEBUG: Training GET request ===');
        console.log('User:', req.user ? req.user.email : 'No user');
        console.log('Role:', req.user ? req.user.role : 'No role');
        if (req.user && req.user.role === 'admin') {
            query.status = { $in: ['published', 'draft'] };
            console.log('Using admin query with draft trainings');
        } else {
            query.status = 'published';
            console.log('Using regular user query - published only');
        }

        // Filter by category
        if (category && category !== 'all') {
            query.category = category;
        }

        // Filter by level
        if (level && level !== 'all') {
            query.level = level;
        }

        // Filter by location
        if (location) {
            query['location.city'] = { $regex: location, $options: 'i' };
        }

        // Search functionality
        if (search) {
            query.$or = [
                { title: { $regex: search, $options: 'i' } },
                { description: { $regex: search, $options: 'i' } },
                { 'instructor.name': { $regex: search, $options: 'i' } }
            ];
        }

        const trainings = await Training.find(query)
            .populate('createdBy', 'displayName profileImageUrl')
            .populate('enrolledUsers.userId', 'displayName profileImageUrl')
            .sort({ isFeatured: -1, 'schedule.startDate': 1 })
            .limit(limit * 1)
            .skip(skip);

        const total = await Training.countDocuments(query);

        res.json({
            success: true,
            data: {
                trainings,
                pagination: {
                    currentPage: parseInt(page),
                    totalPages: Math.ceil(total / limit),
                    totalTrainings: total,
                    hasNext: page < Math.ceil(total / limit),
                    hasPrev: page > 1
                }
            }
        });

    } catch (error) {
        console.error('Get trainings error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to fetch trainings'
        });
    }
});

// @route   GET /api/trainings/:id
// @desc    Get training by ID
// @access  Public
router.get('/:id', optionalAuth, async (req, res) => {
    try {
        const training = await Training.findById(req.params.id)
            .populate('createdBy', 'displayName profileImageUrl email')
            .populate('enrolledUsers.userId', 'displayName profileImageUrl')
            .populate('reviews.userId', 'displayName profileImageUrl');

        if (!training) {
            return res.status(404).json({
                success: false,
                message: 'Training not found'
            });
        }

        res.json({
            success: true,
            data: { training }
        });

    } catch (error) {
        console.error('Get training error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to fetch training'
        });
    }
});

// @route   POST /api/trainings
// @desc    Create new training
// @access  Private (Admin)
router.post('/', authenticateToken, requireAdmin, async (req, res) => {
    try {
        const trainingData = {
            ...req.body,
            createdBy: req.user._id
        };

        const training = new Training(trainingData);
        await training.save();

        await training.populate('createdBy', 'displayName profileImageUrl');

        res.status(201).json({
            success: true,
            message: 'Training created successfully',
            data: { training }
        });

    } catch (error) {
        console.error('Create training error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to create training'
        });
    }
});

// @route   PUT /api/trainings/:id
// @desc    Update training
// @access  Private (Admin)
router.put('/:id', authenticateToken, requireAdmin, async (req, res) => {
    try {
        const training = await Training.findById(req.params.id);

        if (!training) {
            return res.status(404).json({
                success: false,
                message: 'Training not found'
            });
        }

        // Remove fields that shouldn't be updated
        const updateData = { ...req.body };
        delete updateData._id;
        delete updateData.createdBy;
        delete updateData.createdAt;
        delete updateData.updatedAt;
        delete updateData.enrolledUsers;
        delete updateData.reviews;

        Object.assign(training, updateData);
        await training.save();

        await training.populate('createdBy', 'displayName profileImageUrl');

        res.json({
            success: true,
            message: 'Training updated successfully',
            data: { training }
        });

    } catch (error) {
        console.error('Update training error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to update training'
        });
    }
});

// @route   DELETE /api/trainings/:id
// @desc    Delete training
// @access  Private (Admin)
router.delete('/:id', authenticateToken, requireAdmin, async (req, res) => {
    try {
        const training = await Training.findById(req.params.id);

        if (!training) {
            return res.status(404).json({
                success: false,
                message: 'Training not found'
            });
        }

        await Training.findByIdAndDelete(req.params.id);

        res.json({
            success: true,
            message: 'Training deleted successfully'
        });

    } catch (error) {
        console.error('Delete training error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to delete training'
        });
    }
});

// @route   POST /api/trainings/:id/enroll
// @desc    Enroll in training
// @access  Private
router.post('/:id/enroll', authenticateToken, async (req, res) => {
    try {
        const training = await Training.findById(req.params.id);

        if (!training) {
            return res.status(404).json({
                success: false,
                message: 'Training not found'
            });
        }

        if (training.status !== 'published') {
            return res.status(400).json({
                success: false,
                message: 'This training is not available for enrollment'
            });
        }

        await training.enrollUser(req.user._id);

        res.json({
            success: true,
            message: 'Successfully enrolled in training'
        });

    } catch (error) {
        console.error('Enroll in training error:', error);
        if (error.message === 'User is already enrolled in this training') {
            return res.status(400).json({
                success: false,
                message: error.message
            });
        }
        if (error.message === 'Training is full') {
            return res.status(400).json({
                success: false,
                message: error.message
            });
        }
        res.status(500).json({
            success: false,
            message: 'Failed to enroll in training'
        });
    }
});

// @route   POST /api/trainings/:id/review
// @desc    Add review for training
// @access  Private
router.post('/:id/review', authenticateToken, async (req, res) => {
    try {
        const { rating, comment } = req.body;
        const trainingId = req.params.id;

        if (!rating || rating < 1 || rating > 5) {
            return res.status(400).json({
                success: false,
                message: 'Rating must be between 1 and 5'
            });
        }

        const training = await Training.findById(trainingId);

        if (!training) {
            return res.status(404).json({
                success: false,
                message: 'Training not found'
            });
        }

        // Check if user is enrolled and has completed the training
        const enrollment = training.enrolledUsers.find(enrollment => 
            enrollment.userId.toString() === req.user._id.toString()
        );

        if (!enrollment) {
            return res.status(400).json({
                success: false,
                message: 'You must be enrolled in this training to review it'
            });
        }

        if (enrollment.status !== 'completed') {
            return res.status(400).json({
                success: false,
                message: 'You must complete the training before reviewing it'
            });
        }

        // Check if user already reviewed
        const existingReview = training.reviews.find(review => 
            review.userId.toString() === req.user._id.toString()
        );

        if (existingReview) {
            return res.status(400).json({
                success: false,
                message: 'You have already reviewed this training'
            });
        }

        training.reviews.push({
            userId: req.user._id,
            rating,
            comment: comment || ''
        });

        await training.save();

        res.json({
            success: true,
            message: 'Review added successfully'
        });

    } catch (error) {
        console.error('Add review error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to add review'
        });
    }
});

// @route   GET /api/trainings/admin/all
// @desc    Get all trainings for admin (including drafts)
// @access  Private (Admin)
router.get('/admin/all', authenticateToken, requireAdmin, async (req, res) => {
    try {
        const { page = 1, limit = 20, status, search } = req.query;
        const skip = (page - 1) * limit;

        let query = {};

        // Filter by status
        if (status && status !== 'all') {
            query.status = status;
        }

        // Search functionality
        if (search) {
            query.$or = [
                { title: { $regex: search, $options: 'i' } },
                { description: { $regex: search, $options: 'i' } },
                { 'instructor.name': { $regex: search, $options: 'i' } }
            ];
        }

        const trainings = await Training.find(query)
            .populate('createdBy', 'displayName profileImageUrl')
            .sort({ createdAt: -1 })
            .limit(limit * 1)
            .skip(skip);

        const total = await Training.countDocuments(query);

        res.json({
            success: true,
            data: {
                trainings,
                pagination: {
                    currentPage: parseInt(page),
                    totalPages: Math.ceil(total / limit),
                    totalTrainings: total,
                    hasNext: page < Math.ceil(total / limit),
                    hasPrev: page > 1
                }
            }
        });

    } catch (error) {
        console.error('Get admin trainings error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to fetch trainings'
        });
    }
});

// @route   PUT /api/trainings/:id/enrollment/:userId
// @desc    Update enrollment status (Admin only)
// @access  Private (Admin)
router.put('/:id/enrollment/:userId', authenticateToken, requireAdmin, async (req, res) => {
    try {
        const { status, progress } = req.body;
        const { id: trainingId, userId } = req.params;

        if (!['enrolled', 'completed', 'dropped'].includes(status)) {
            return res.status(400).json({
                success: false,
                message: 'Invalid enrollment status'
            });
        }

        const training = await Training.findById(trainingId);

        if (!training) {
            return res.status(404).json({
                success: false,
                message: 'Training not found'
            });
        }

        await training.updateEnrollmentStatus(userId, status, progress);

        res.json({
            success: true,
            message: 'Enrollment status updated successfully'
        });

    } catch (error) {
        console.error('Update enrollment status error:', error);
        if (error.message === 'User is not enrolled in this training') {
            return res.status(404).json({
                success: false,
                message: error.message
            });
        }
        res.status(500).json({
            success: false,
            message: 'Failed to update enrollment status'
        });
    }
});

module.exports = router;
