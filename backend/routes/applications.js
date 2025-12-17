const express = require('express');
const router = express.Router();
const { authenticateToken } = require('../middleware/auth');
const User = require('../models/User');
const Casting = require('../models/Casting');
const websocketManager = require('../websocket/websocket');

// Apply for a casting
router.post('/castings/:castingId/apply', authenticateToken, async (req, res) => {
    return res.status(410).json({
        success: false,
        message: 'Deprecated endpoint. Use POST /api/castings/:id/apply instead.'
    });
});

// Approve/reject application (Admin only)
router.post('/castings/:castingId/applications/:userId/status', authenticateToken, async (req, res) => {
    return res.status(410).json({
        success: false,
        message: 'Deprecated endpoint. Use PUT /api/castings/:id/applications/:userId instead.'
    });
});

// Get applications for a casting (Admin only)
router.get('/castings/:castingId/applications', authenticateToken, async (req, res) => {
    return res.status(410).json({
        success: false,
        message: 'Deprecated endpoint. Use GET /api/castings/:id/applications instead.'
    });
});

module.exports = router;
