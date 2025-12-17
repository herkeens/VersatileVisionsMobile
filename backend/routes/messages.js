const express = require('express');
const router = express.Router();
const Message = require('../models/Message');
const User = require('../models/User');
const { authenticateToken } = require('../middleware/auth');
const upload = require('../middleware/upload');

// @route   GET /api/messages/conversations
// @desc    Get all conversations for current user
// @access  Private
router.get('/conversations', authenticateToken, async (req, res) => {
    try {
        const conversations = await Message.getConversations(req.user._id);

        res.json({
            success: true,
            data: { conversations }
        });

    } catch (error) {
        console.error('Get conversations error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to fetch conversations'
        });
    }
});

// @route   GET /api/messages/:userId
// @desc    Get messages between current user and another user
// @access  Private
router.get('/:userId', authenticateToken, async (req, res) => {
    try {
        const { userId } = req.params;
        const { limit = 50, skip = 0 } = req.query;

        // Verify the other user exists
        const otherUser = await User.findById(userId).select('displayName profileImageUrl');
        if (!otherUser) {
            return res.status(404).json({
                success: false,
                message: 'User not found'
            });
        }

        const messages = await Message.getMessagesBetweenUsers(
            req.user._id,
            userId,
            parseInt(limit),
            parseInt(skip)
        );

        // Mark messages as read
        await Message.markAsRead(userId, req.user._id);

        res.json({
            success: true,
            data: {
                messages: messages.reverse(), // Reverse to show oldest first
                otherUser
            }
        });

    } catch (error) {
        console.error('Get messages error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to fetch messages'
        });
    }
});

// @route   POST /api/messages/upload-image
// @desc    Upload an image for chat
// @access  Private
router.post('/upload-image', authenticateToken, (req, res, next) => {
    upload.single('image')(req, res, (err) => {
        if (err) {
            console.error('Multer error:', err);
            return res.status(400).json({
                success: false,
                message: 'File upload error: ' + err.message
            });
        }
        next();
    });
}, async (req, res) => {
    try {
        console.log('=== Image Upload Request ===');
        console.log('Headers:', req.headers);
        console.log('Body:', req.body);
        console.log('File:', req.file);
        console.log('User:', req.user);
        
        if (!req.file) {
            console.log('No file received');
            return res.status(400).json({
                success: false,
                message: 'No image file provided'
            });
        }

        console.log('File received:', {
            originalname: req.file.originalname,
            filename: req.file.filename,
            size: req.file.size,
            mimetype: req.file.mimetype
        });

        const imageUrl = `/uploads/chat-images/${req.file.filename}`;
        
        console.log('Image URL generated:', imageUrl);
        
        res.json({
            success: true,
            data: {
                imageUrl,
                filename: req.file.filename,
                size: req.file.size
            }
        });
    } catch (error) {
        console.error('Image upload error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to upload image: ' + error.message
        });
    }
});

// @route   POST /api/messages
// @desc    Send a new message
// @access  Private
router.post('/', authenticateToken, async (req, res) => {
    try {
        const { receiverId, content, messageType = 'text', attachmentUrl, imageUrl } = req.body;

        // Validation
        if (!receiverId || !content) {
            return res.status(400).json({
                success: false,
                message: 'Receiver ID and message content are required'
            });
        }

        // Verify receiver exists
        const receiver = await User.findById(receiverId);
        if (!receiver) {
            return res.status(404).json({
                success: false,
                message: 'Receiver not found'
            });
        }

        // Prevent sending message to yourself
        if (receiverId === req.user._id.toString()) {
            return res.status(400).json({
                success: false,
                message: 'Cannot send message to yourself'
            });
        }

        // Create message
        const messageData = {
            senderId: req.user._id,
            receiverId,
            content,
            messageType,
            attachmentUrl,
            imageUrl
        };

        const message = new Message(messageData);
        await message.save();

        // Populate sender and receiver info
        await message.populate('senderId', 'displayName profileImageUrl');
        await message.populate('receiverId', 'displayName profileImageUrl');

        res.status(201).json({
            success: true,
            message: 'Message sent successfully',
            data: { message }
        });

    } catch (error) {
        console.error('Send message error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to send message'
        });
    }
});

// @route   PUT /api/messages/:messageId/read
// @desc    Mark a specific message as read
// @access  Private
router.put('/:messageId/read', authenticateToken, async (req, res) => {
    try {
        const { messageId } = req.params;

        const message = await Message.findOne({
            _id: messageId,
            receiverId: req.user._id
        });

        if (!message) {
            return res.status(404).json({
                success: false,
                message: 'Message not found'
            });
        }

        message.isRead = true;
        message.readAt = new Date();
        await message.save();

        res.json({
            success: true,
            message: 'Message marked as read'
        });

    } catch (error) {
        console.error('Mark message as read error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to mark message as read'
        });
    }
});

// @route   DELETE /api/messages/:messageId
// @desc    Delete a message (soft delete)
// @access  Private
router.delete('/:messageId', authenticateToken, async (req, res) => {
    try {
        const { messageId } = req.params;

        const message = await Message.findOne({
            _id: messageId,
            $or: [
                { senderId: req.user._id },
                { receiverId: req.user._id }
            ]
        });

        if (!message) {
            return res.status(404).json({
                success: false,
                message: 'Message not found'
            });
        }

        message.isDeleted = true;
        message.deletedAt = new Date();
        await message.save();

        res.json({
            success: true,
            message: 'Message deleted successfully'
        });

    } catch (error) {
        console.error('Delete message error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to delete message'
        });
    }
});

// @route   GET /api/messages/unread/count
// @desc    Get unread message count for current user
// @access  Private
router.get('/unread/count', authenticateToken, async (req, res) => {
    try {
        const unreadCount = await Message.countDocuments({
            receiverId: req.user._id,
            isRead: false,
            isDeleted: false
        });

        res.json({
            success: true,
            data: { unreadCount }
        });

    } catch (error) {
        console.error('Get unread count error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to get unread message count'
        });
    }
});

// @route   POST /api/messages/:userId/read-all
// @desc    Mark all messages from a specific user as read
// @access  Private
router.post('/:userId/read-all', authenticateToken, async (req, res) => {
    try {
        const { userId } = req.params;

        await Message.markAsRead(userId, req.user._id);

        res.json({
            success: true,
            message: 'All messages marked as read'
        });

    } catch (error) {
        console.error('Mark all messages as read error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to mark messages as read'
        });
    }
});

module.exports = router;
