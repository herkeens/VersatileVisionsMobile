const express = require('express');
const router = express.Router();
const User = require('../models/User');
const { authenticateToken, requireAdmin, requireOwnershipOrAdmin } = require('../middleware/auth');

// @route   GET /api/users/admins
// @desc    Get admin users for messaging (all authenticated users)
// @access  Private
router.get('/admins', authenticateToken, async (req, res) => {
    try {
        const admins = await User.find({ role: 'admin', isActive: true })
            .select('_id displayName profileImageUrl role')
            .sort({ displayName: 1 });

        res.json({
            success: true,
            data: { admins }
        });
    } catch (error) {
        console.error('Get admins error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to fetch admin users'
        });
    }
});

// @route   GET /api/users
// @desc    Get all users (admin only)
// @access  Private (Admin)
router.get('/', authenticateToken, requireAdmin, async (req, res) => {
    try {
        const { page = 1, limit = 20, role, search } = req.query;
        const skip = (page - 1) * limit;

        let query = { isActive: true };

        // Filter by role
        if (role && ['user', 'admin'].includes(role)) {
            query.role = role;
        }

        // Search functionality
        if (search) {
            query.$or = [
                { displayName: { $regex: search, $options: 'i' } },
                { email: { $regex: search, $options: 'i' } },
                { firstName: { $regex: search, $options: 'i' } },
                { lastName: { $regex: search, $options: 'i' } }
            ];
        }

        const users = await User.find(query)
            .select('-password')
            .sort({ createdAt: -1 })
            .limit(limit * 1)
            .skip(skip);

        const total = await User.countDocuments(query);

        res.json({
            success: true,
            data: {
                users,
                pagination: {
                    currentPage: parseInt(page),
                    totalPages: Math.ceil(total / limit),
                    totalUsers: total,
                    hasNext: page < Math.ceil(total / limit),
                    hasPrev: page > 1
                }
            }
        });

    } catch (error) {
        console.error('Get users error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to fetch users'
        });
    }
});

// @route   GET /api/users/:id
// @desc    Get user by ID
// @access  Private
router.get('/:id', authenticateToken, async (req, res) => {
    try {
        const user = await User.findById(req.params.id).select('-password');
        
        if (!user) {
            return res.status(404).json({
                success: false,
                message: 'User not found'
            });
        }

        res.json({
            success: true,
            data: { user }
        });

    } catch (error) {
        console.error('Get user error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to fetch user'
        });
    }
});

// @route   PUT /api/users/:id
// @desc    Update user profile
// @access  Private (Own profile or Admin)
router.put('/:id', authenticateToken, requireOwnershipOrAdmin, async (req, res) => {
    try {
        const userId = req.params.id;
        const updateData = req.body;

        // Remove fields that shouldn't be updated directly
        delete updateData.password;
        delete updateData.email;
        delete updateData.role;
        delete updateData.isActive;
        delete updateData._id;
        delete updateData.createdAt;
        delete updateData.updatedAt;

        const user = await User.findByIdAndUpdate(
            userId,
            updateData,
            { new: true, runValidators: true }
        ).select('-password');

        if (!user) {
            return res.status(404).json({
                success: false,
                message: 'User not found'
            });
        }

        res.json({
            success: true,
            message: 'Profile updated successfully',
            data: { user }
        });

    } catch (error) {
        console.error('Update user error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to update profile'
        });
    }
});

// @route   DELETE /api/users/:id
// @desc    Delete user (soft delete)
// @access  Private (Admin only)
router.delete('/:id', authenticateToken, requireAdmin, async (req, res) => {
    try {
        const userId = req.params.id;

        // Prevent admin from deleting themselves
        if (userId === req.user._id.toString()) {
            return res.status(400).json({
                success: false,
                message: 'Cannot delete your own account'
            });
        }

        const user = await User.findByIdAndUpdate(
            userId,
            { isActive: false },
            { new: true }
        ).select('-password');

        if (!user) {
            return res.status(404).json({
                success: false,
                message: 'User not found'
            });
        }

        res.json({
            success: true,
            message: 'User deleted successfully'
        });

    } catch (error) {
        console.error('Delete user error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to delete user'
        });
    }
});

// @route   PUT /api/users/:id/role
// @desc    Update user role
// @access  Private (Admin only)
router.put('/:id/role', authenticateToken, requireAdmin, async (req, res) => {
    try {
        const { role } = req.body;
        const userId = req.params.id;

        if (!role || !['user', 'admin'].includes(role)) {
            return res.status(400).json({
                success: false,
                message: 'Valid role is required (user or admin)'
            });
        }

        // Prevent admin from changing their own role
        if (userId === req.user._id.toString()) {
            return res.status(400).json({
                success: false,
                message: 'Cannot change your own role'
            });
        }

        const user = await User.findByIdAndUpdate(
            userId,
            { role },
            { new: true, runValidators: true }
        ).select('-password');

        if (!user) {
            return res.status(404).json({
                success: false,
                message: 'User not found'
            });
        }

        res.json({
            success: true,
            message: 'User role updated successfully',
            data: { user }
        });

    } catch (error) {
        console.error('Update user role error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to update user role'
        });
    }
});

// @route   POST /api/users/:id/portfolio
// @desc    Add portfolio image
// @access  Private (Own profile or Admin)
router.post('/:id/portfolio', authenticateToken, requireOwnershipOrAdmin, async (req, res) => {
    try {
        const userId = req.params.id;
        const { 
            imageUrl, 
            imageUrls,
            description, 
            category,
            height,
            chest,
            bust,
            cup,
            waist,
            hips,
            collar,
            suit,
            shoe,
            hairColor,
            eyeColor,
            instagram
        } = req.body;

        if (!imageUrl) {
            return res.status(400).json({
                success: false,
                message: 'Image URL is required'
            });
        }

        const user = await User.findById(userId);
        if (!user) {
            return res.status(404).json({
                success: false,
                message: 'User not found'
            });
        }

        const portfolioItem = {
            imageUrl,
            imageUrls: imageUrls || [],
            description: description || '',
            category: category || 'general',
            height: height || '',
            chest: chest || '',
            bust: bust || '',
            cup: cup || '',
            waist: waist || '',
            hips: hips || '',
            collar: collar || '',
            suit: suit || '',
            shoe: shoe || '',
            hairColor: hairColor || '',
            eyeColor: eyeColor || '',
            instagram: instagram || ''
        };

        user.portfolio.push(portfolioItem);
        await user.save();

        res.json({
            success: true,
            message: 'Portfolio image added successfully',
            data: { user: user.toJSON() }
        });

    } catch (error) {
        console.error('Add portfolio error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to add portfolio image'
        });
    }
});

// @route   DELETE /api/users/:id/portfolio/:imageId
// @desc    Remove portfolio image
// @access  Private (Own profile or Admin)
router.delete('/:id/portfolio/:imageId', authenticateToken, requireOwnershipOrAdmin, async (req, res) => {
    try {
        const userId = req.params.id;
        const imageId = req.params.imageId;

        const user = await User.findById(userId);
        if (!user) {
            return res.status(404).json({
                success: false,
                message: 'User not found'
            });
        }

        user.portfolio = user.portfolio.filter(item => item._id.toString() !== imageId);
        await user.save();

        res.json({
            success: true,
            message: 'Portfolio image removed successfully',
            data: { user: user.toJSON() }
        });

    } catch (error) {
        console.error('Remove portfolio error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to remove portfolio image'
        });
    }
});

module.exports = router;
