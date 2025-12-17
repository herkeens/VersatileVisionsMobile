const express = require('express');
const router = express.Router();
const Casting = require('../models/Casting');
const { authenticateToken, requireAdmin, optionalAuth } = require('../middleware/auth');

// @route   GET /api/castings
// @desc    Get all active castings
// @access  Public
router.get('/', optionalAuth, async (req, res) => {
    try {
        const { page = 1, limit = 20, category, location, search } = req.query;
        const skip = (page - 1) * limit;

        let query = { status: 'active' };

        // Filter by category
        if (category && category !== 'all') {
            query.category = category;
        }

        // Filter by location
        if (location) {
            query.location = { $regex: location, $options: 'i' };
        }

        // Search functionality
        if (search) {
            query.$or = [
                { title: { $regex: search, $options: 'i' } },
                { description: { $regex: search, $options: 'i' } },
                { client: { $regex: search, $options: 'i' } }
            ];
        }

        const castings = await Casting.find(query)
            .populate('createdBy', 'displayName profileImageUrl')
            .populate('applications.userId', 'displayName profileImageUrl')
            .sort({ isFeatured: -1, createdAt: -1 })
            .limit(limit * 1)
            .skip(skip);

        const total = await Casting.countDocuments(query);

        res.json({
            success: true,
            data: {
                castings,
                pagination: {
                    currentPage: parseInt(page),
                    totalPages: Math.ceil(total / limit),
                    totalCastings: total,
                    hasNext: page < Math.ceil(total / limit),
                    hasPrev: page > 1
                }
            }
        });

    } catch (error) {
        console.error('Get castings error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to fetch castings'
        });
    }
});

// @route   GET /api/castings/:id
// @desc    Get casting by ID
// @access  Public
router.get('/:id', optionalAuth, async (req, res) => {
    try {
        const casting = await Casting.findById(req.params.id)
            .populate('createdBy', 'displayName profileImageUrl email')
            .populate('applications.userId', 'displayName profileImageUrl');

        if (!casting) {
            return res.status(404).json({
                success: false,
                message: 'Casting not found'
            });
        }

        res.json({
            success: true,
            data: { casting }
        });

    } catch (error) {
        console.error('Get casting error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to fetch casting'
        });
    }
});

// @route   POST /api/castings
// @desc    Create new casting
// @access  Private (Admin)
router.post('/', authenticateToken, requireAdmin, async (req, res) => {
    try {
        const castingData = {
            ...req.body,
            createdBy: req.user._id
        };

        const casting = new Casting(castingData);
        await casting.save();

        await casting.populate('createdBy', 'displayName profileImageUrl');

        res.status(201).json({
            success: true,
            message: 'Casting created successfully',
            data: { casting }
        });

    } catch (error) {
        console.error('Create casting error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to create casting'
        });
    }
});

// @route   PUT /api/castings/:id
// @desc    Update casting
// @access  Private (Admin)
router.put('/:id', authenticateToken, requireAdmin, async (req, res) => {
    try {
        const casting = await Casting.findById(req.params.id);

        if (!casting) {
            return res.status(404).json({
                success: false,
                message: 'Casting not found'
            });
        }

        // Remove fields that shouldn't be updated
        const updateData = { ...req.body };
        delete updateData._id;
        delete updateData.createdBy;
        delete updateData.createdAt;
        delete updateData.updatedAt;
        delete updateData.applications;

        Object.assign(casting, updateData);
        await casting.save();

        await casting.populate('createdBy', 'displayName profileImageUrl');

        res.json({
            success: true,
            message: 'Casting updated successfully',
            data: { casting }
        });

    } catch (error) {
        console.error('Update casting error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to update casting'
        });
    }
});

// @route   DELETE /api/castings/:id
// @desc    Delete casting
// @access  Private (Admin)
router.delete('/:id', authenticateToken, requireAdmin, async (req, res) => {
    try {
        const casting = await Casting.findById(req.params.id);

        if (!casting) {
            return res.status(404).json({
                success: false,
                message: 'Casting not found'
            });
        }

        await Casting.findByIdAndDelete(req.params.id);

        res.json({
            success: true,
            message: 'Casting deleted successfully'
        });

    } catch (error) {
        console.error('Delete casting error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to delete casting'
        });
    }
});

// @route   POST /api/castings/:id/apply
// @desc    Apply to casting
// @access  Private
router.post('/:id/apply', authenticateToken, async (req, res) => {
    try {
        const casting = await Casting.findById(req.params.id);

        if (!casting) {
            return res.status(404).json({
                success: false,
                message: 'Casting not found'
            });
        }

        if (casting.status !== 'active') {
            return res.status(400).json({
                success: false,
                message: 'This casting is not accepting applications'
            });
        }

        const { notes } = req.body;

        await casting.addApplication(req.user._id, notes);

        res.json({
            success: true,
            message: 'Application submitted successfully'
        });

    } catch (error) {
        console.error('Apply to casting error:', error);
        if (error.message === 'User has already applied to this casting') {
            return res.status(400).json({
                success: false,
                message: error.message
            });
        }
        res.status(500).json({
            success: false,
            message: 'Failed to submit application'
        });
    }
});

// @route   PUT /api/castings/:id/applications/:userId
// @desc    Update application status (Admin only)
// @access  Private (Admin)
router.put('/:id/applications/:userId', authenticateToken, requireAdmin, async (req, res) => {
    try {
        const { status, notes } = req.body;
        const { id: castingId, userId } = req.params;

        if (!['pending', 'accepted', 'rejected'].includes(status)) {
            return res.status(400).json({
                success: false,
                message: 'Invalid application status'
            });
        }

        const casting = await Casting.findById(castingId);

        if (!casting) {
            return res.status(404).json({
                success: false,
                message: 'Casting not found'
            });
        }

        await casting.updateApplicationStatus(userId, status, notes);

        res.json({
            success: true,
            message: 'Application status updated successfully'
        });

    } catch (error) {
        console.error('Update application status error:', error);
        if (error.message === 'Application not found') {
            return res.status(404).json({
                success: false,
                message: error.message
            });
        }
        res.status(500).json({
            success: false,
            message: 'Failed to update application status'
        });
    }
});

// @route   GET /api/castings/:id/applications
// @desc    Get applications for a casting (Admin only)
// @access  Private (Admin)
router.get('/:id/applications', authenticateToken, requireAdmin, async (req, res) => {
    try {
        const { id } = req.params;

        const casting = await Casting.findById(id)
            .populate('applications.userId', 'displayName firstName lastName email profileImageUrl');

        if (!casting) {
            return res.status(404).json({
                success: false,
                message: 'Casting not found'
            });
        }

        const applications = (casting.applications || []).map(application => ({
            userId: application.userId._id,
            name: application.userId.displayName || `${application.userId.firstName} ${application.userId.lastName}`,
            email: application.userId.email,
            profileImageUrl: application.userId.profileImageUrl,
            appliedAt: application.appliedAt,
            status: application.status,
            notes: application.notes
        }));

        res.json({
            success: true,
            data: {
                castingId: id,
                castingTitle: casting.title,
                applications
            }
        });

    } catch (error) {
        console.error('Get casting applications error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to fetch applications'
        });
    }
});

// @route   GET /api/castings/admin/all
// @desc    Get all castings for admin (including inactive)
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
                { client: { $regex: search, $options: 'i' } }
            ];
        }

        const castings = await Casting.find(query)
            .populate('createdBy', 'displayName profileImageUrl')
            .sort({ createdAt: -1 })
            .limit(limit * 1)
            .skip(skip);

        const total = await Casting.countDocuments(query);

        res.json({
            success: true,
            data: {
                castings,
                pagination: {
                    currentPage: parseInt(page),
                    totalPages: Math.ceil(total / limit),
                    totalCastings: total,
                    hasNext: page < Math.ceil(total / limit),
                    hasPrev: page > 1
                }
            }
        });

    } catch (error) {
        console.error('Get admin castings error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to fetch castings'
        });
    }
});

module.exports = router;
