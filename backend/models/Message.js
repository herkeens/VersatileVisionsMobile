const mongoose = require('mongoose');

const messageSchema = new mongoose.Schema({
    senderId: {
        type: mongoose.Schema.Types.ObjectId,
        ref: 'User',
        required: [true, 'Sender ID is required']
    },
    receiverId: {
        type: mongoose.Schema.Types.ObjectId,
        ref: 'User',
        required: [true, 'Receiver ID is required']
    },
    content: {
        type: String,
        required: [true, 'Message content is required'],
        maxlength: 1000
    },
    messageType: {
        type: String,
        enum: ['text', 'image', 'file'],
        default: 'text'
    },
    attachmentUrl: {
        type: String,
        default: null
    },
    imageUrl: {
        type: String,
        default: null
    },
    isRead: {
        type: Boolean,
        default: false
    },
    readAt: {
        type: Date,
        default: null
    },
    isDeleted: {
        type: Boolean,
        default: false
    },
    deletedAt: {
        type: Date,
        default: null
    }
}, {
    timestamps: true
});

// Index for better query performance
messageSchema.index({ senderId: 1, receiverId: 1, createdAt: -1 });
messageSchema.index({ receiverId: 1, isRead: 1 });
messageSchema.index({ createdAt: -1 });

// Virtual for conversation participants
messageSchema.virtual('participants', {
    ref: 'User',
    localField: 'senderId',
    foreignField: '_id',
    justOne: false
});

// Static method to get messages between two users
messageSchema.statics.getMessagesBetweenUsers = async function(user1Id, user2Id, limit = 50, skip = 0) {
    return this.find({
        $and: [
            { isDeleted: false },
            {
                $or: [
                    { senderId: user1Id, receiverId: user2Id },
                    { senderId: user2Id, receiverId: user1Id }
                ]
            }
        ]
    })
    .populate('senderId', 'displayName profileImageUrl')
    .populate('receiverId', 'displayName profileImageUrl')
    .sort({ createdAt: -1 })
    .limit(limit)
    .skip(skip);
};

// Static method to get conversations for a user
messageSchema.statics.getConversations = async function(userId) {
    const conversations = await this.aggregate([
        {
            $match: {
                $and: [
                    { isDeleted: false },
                    {
                        $or: [
                            { senderId: new mongoose.Types.ObjectId(userId) },
                            { receiverId: new mongoose.Types.ObjectId(userId) }
                        ]
                    }
                ]
            }
        },
        {
            $sort: { createdAt: -1 }
        },
        {
            $group: {
                _id: {
                    $cond: [
                        { $eq: ['$senderId', new mongoose.Types.ObjectId(userId)] },
                        '$receiverId',
                        '$senderId'
                    ]
                },
                lastMessage: { $first: '$$ROOT' },
                unreadCount: {
                    $sum: {
                        $cond: [
                            { 
                                $and: [
                                    { $ne: ['$senderId', new mongoose.Types.ObjectId(userId)] },
                                    { $eq: ['$isRead', false] }
                                ]
                            },
                            1,
                            0
                        ]
                    }
                }
            }
        },
        {
            $lookup: {
                from: 'users',
                localField: '_id',
                foreignField: '_id',
                as: 'otherUser'
            }
        },
        {
            $unwind: '$otherUser'
        },
        {
            $project: {
                _id: 1,
                otherUser: {
                    _id: '$otherUser._id',
                    displayName: '$otherUser.displayName',
                    profileImageUrl: '$otherUser.profileImageUrl',
                    role: '$otherUser.role'
                },
                lastMessage: {
                    _id: '$lastMessage._id',
                    content: '$lastMessage.content',
                    messageType: '$lastMessage.messageType',
                    imageUrl: '$lastMessage.imageUrl',
                    createdAt: '$lastMessage.createdAt',
                    senderId: '$lastMessage.senderId'
                },
                unreadCount: 1
            }
        },
        {
            $sort: { 'lastMessage.createdAt': -1 }
        }
    ]);

    return conversations;
};

// Static method to mark messages as read
messageSchema.statics.markAsRead = async function(senderId, receiverId) {
    return this.updateMany(
        { senderId, receiverId, isRead: false },
        { 
            isRead: true,
            readAt: new Date()
        }
    );
};

module.exports = mongoose.model('Message', messageSchema);
