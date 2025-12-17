const express = require('express');
const router = express.Router();
const { OAuth2Client } = require('google-auth-library');
const User = require('../models/User');
const { generateToken, generateRefreshToken, authenticateToken } = require('../middleware/auth');

const googleClient = new OAuth2Client(process.env.GOOGLE_CLIENT_ID);

// @route   POST /api/auth/register
// @desc    Register a new user
// @access  Public
router.post('/register', async (req, res) => {
    try {
        const { email, password, displayName, firstName, lastName, phone, location, role } = req.body;

        // Validation
        if (!email || !password || !displayName) {
            return res.status(400).json({
                success: false,
                message: 'Email, password, and display name are required'
            });
        }

        if (password.length < 6) {
            return res.status(400).json({
                success: false,
                message: 'Password must be at least 6 characters long'
            });
        }

        // Check if user already exists
        const existingUser = await User.findByEmail(email);
        if (existingUser) {
            return res.status(400).json({
                success: false,
                message: 'User with this email already exists'
            });
        }

        // Create new user
        const userData = {
            email,
            password,
            displayName,
            firstName,
            lastName,
            phone,
            // Handle location - if it's a string, convert to object format
            location: typeof location === 'string' ? { city: location } : location,
            role: role || 'user' // Default to 'user' if not specified
        };

        const user = new User(userData);
        await user.save();

        // Generate tokens
        const token = generateToken(user._id);
        const refreshToken = generateRefreshToken(user._id);

        res.status(201).json({
            success: true,
            message: 'User registered successfully',
            data: {
                user: user.toJSON(),
                token,
                refreshToken
            }
        });

    } catch (error) {
        console.error('Registration error:', error);
        res.status(500).json({
            success: false,
            message: 'Registration failed',
            error: error.message
        });
    }
});

// @route   POST /api/auth/login
// @desc    Login user
// @access  Public
router.post('/login', async (req, res) => {
    try {
        const { email, password } = req.body;

        // Validation
        if (!email || !password) {
            return res.status(400).json({
                success: false,
                message: 'Email and password are required'
            });
        }

        // Find user
        const user = await User.findByEmail(email);
        if (!user) {
            return res.status(401).json({
                success: false,
                message: 'Invalid email or password'
            });
        }

        // Check password
        const isPasswordValid = await user.comparePassword(password);
        if (!isPasswordValid) {
            return res.status(401).json({
                success: false,
                message: 'Invalid email or password'
            });
        }

        // Update last login
        user.lastLogin = new Date();
        await user.save();

        // Generate tokens
        const token = generateToken(user._id);
        const refreshToken = generateRefreshToken(user._id);

        res.json({
            success: true,
            message: 'Login successful',
            data: {
                user: user.toJSON(),
                token,
                refreshToken
            }
        });

    } catch (error) {
        console.error('Login error:', error);
        res.status(500).json({
            success: false,
            message: 'Login failed',
            error: error.message
        });
    }
});

// @route   POST /api/auth/refresh
// @desc    Refresh access token
// @access  Public
router.post('/refresh', async (req, res) => {
    try {
        const { refreshToken } = req.body;

        if (!refreshToken) {
            return res.status(400).json({
                success: false,
                message: 'Refresh token is required'
            });
        }

        // Verify refresh token
        const jwt = require('jsonwebtoken');
        const decoded = jwt.verify(refreshToken, process.env.JWT_SECRET);
        
        if (decoded.type !== 'refresh') {
            return res.status(401).json({
                success: false,
                message: 'Invalid refresh token'
            });
        }

        // Get user
        const user = await User.findById(decoded.userId);
        if (!user || !user.isActive) {
            return res.status(401).json({
                success: false,
                message: 'User not found or inactive'
            });
        }

        // Generate new tokens
        const newToken = generateToken(user._id);
        const newRefreshToken = generateRefreshToken(user._id);

        res.json({
            success: true,
            message: 'Token refreshed successfully',
            data: {
                token: newToken,
                refreshToken: newRefreshToken
            }
        });

    } catch (error) {
        console.error('Token refresh error:', error);
        res.status(401).json({
            success: false,
            message: 'Invalid refresh token'
        });
    }
});

// @route   GET /api/auth/me
// @desc    Get current user
// @access  Private
router.get('/me', authenticateToken, async (req, res) => {
    try {
        res.json({
            success: true,
            data: {
                user: req.user.toJSON()
            }
        });
    } catch (error) {
        console.error('Get current user error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to get user information'
        });
    }
});

// @route   POST /api/auth/logout
// @desc    Logout user (client-side token removal)
// @access  Private
router.post('/logout', authenticateToken, async (req, res) => {
    try {
        // In a stateless JWT system, logout is handled client-side
        // You could implement a token blacklist here if needed
        res.json({
            success: true,
            message: 'Logged out successfully'
        });
    } catch (error) {
        console.error('Logout error:', error);
        res.status(500).json({
            success: false,
            message: 'Logout failed'
        });
    }
});

// @route   POST /api/auth/change-password
// @desc    Change user password
// @access  Private
router.post('/change-password', authenticateToken, async (req, res) => {
    try {
        const { currentPassword, newPassword } = req.body;

        if (!currentPassword || !newPassword) {
            return res.status(400).json({
                success: false,
                message: 'Current password and new password are required'
            });
        }

        if (newPassword.length < 6) {
            return res.status(400).json({
                success: false,
                message: 'New password must be at least 6 characters long'
            });
        }

        // Verify current password
        const isCurrentPasswordValid = await req.user.comparePassword(currentPassword);
        if (!isCurrentPasswordValid) {
            return res.status(400).json({
                success: false,
                message: 'Current password is incorrect'
            });
        }

        // Update password
        req.user.password = newPassword;
        await req.user.save();

        res.json({
            success: true,
            message: 'Password changed successfully'
        });

    } catch (error) {
        console.error('Change password error:', error);
        res.status(500).json({
            success: false,
            message: 'Failed to change password'
        });
    }
});

// @route   POST /api/auth/google
// @desc    Google Sign-In
// @access  Public
router.post('/google', async (req, res) => {
    try {
        const { idToken } = req.body;
        
        if (!idToken) {
            return res.status(400).json({
                success: false,
                message: 'Google ID token is required'
            });
        }
        
        // Verify Google ID token
        const ticket = await googleClient.verifyIdToken({
            idToken: idToken,
            audience: process.env.GOOGLE_CLIENT_ID
        });
        
        const payload = ticket.getPayload();
        const googleId = payload['sub'];
        const email = payload['email'];
        const displayName = payload['name'];
        const profileImageUrl = payload['picture'];
        
        // Check if user exists
        let user = await User.findOne({ email });
        
        if (!user) {
            // Create new user
            user = new User({
                email,
                displayName,
                firstName: payload['given_name'] || '',
                lastName: payload['family_name'] || '',
                profileImageUrl,
                googleId,
                role: 'model', // Default role
                isActive: true,
                experience: 'beginner'
            });
            
            await user.save();
        } else {
            // Update existing user with Google ID if not already set
            if (!user.googleId) {
                user.googleId = googleId;
                await user.save();
            }
            
            // Update last login
            user.lastLogin = new Date();
            await user.save();
        }
        
        // Generate tokens
        const token = generateToken(user._id, user.role);
        const refreshToken = generateRefreshToken(user._id);
        
        // Return user data and token
        res.json({
            success: true,
            message: 'Google Sign-In successful',
            data: {
                user: {
                    id: user._id,
                    email: user.email,
                    displayName: user.displayName,
                    firstName: user.firstName,
                    lastName: user.lastName,
                    profileImageUrl: user.profileImageUrl,
                    role: user.role
                },
                token,
                refreshToken
            }
        });
        
    } catch (error) {
        console.error('Google Sign-In error:', error);
        res.status(500).json({
            success: false,
            message: 'Google Sign-In failed: ' + error.message
        });
    }
});

// @route   POST /api/auth/firebase
// @desc    Firebase Sign-In
// @access  Public
router.post('/firebase', async (req, res) => {
    try {
        const { idToken } = req.body;
        
        if (!idToken) {
            return res.status(400).json({
                success: false,
                message: 'Firebase ID token is required'
            });
        }
        
        // For now, we'll decode the Firebase token manually
        // In production, you should use Firebase Admin SDK
        try {
            // Firebase ID tokens are JWT tokens, we can decode them manually
            const jwt = require('jsonwebtoken');
            const decodedToken = jwt.decode(idToken);
            
            if (!decodedToken) {
                throw new Error('Invalid Firebase token');
            }
            
            const firebaseUid = decodedToken.user_id;
            const email = decodedToken.email;
            const displayName = decodedToken.name;
            const profileImageUrl = decodedToken.picture;
            
            // Check if user exists
            let user = await User.findOne({ email });
        
        if (!user) {
            // Create new user
            user = new User({
                email,
                displayName,
                firstName: decodedToken.given_name || '',
                lastName: decodedToken.family_name || '',
                profileImageUrl,
                firebaseUid,
                role: 'model', // Default role
                isActive: true,
                experience: 'beginner'
            });
            
            await user.save();
        } else {
            // Update existing user with Firebase UID if not already set
            if (!user.firebaseUid) {
                user.firebaseUid = firebaseUid;
                await user.save();
            }
            
            // Update last login
            user.lastLogin = new Date();
            await user.save();
        }
        
        // Generate tokens
        const token = generateToken(user._id, user.role);
        const refreshToken = generateRefreshToken(user._id);
        
        // Return user data and token
        res.json({
            success: true,
            message: 'Firebase Sign-In successful',
            data: {
                user: {
                    id: user._id,
                    email: user.email,
                    displayName: user.displayName,
                    firstName: user.firstName,
                    lastName: user.lastName,
                    profileImageUrl: user.profileImageUrl,
                    role: user.role
                },
                token,
                refreshToken
            }
        });
        
        } catch (tokenError) {
            console.error('Token decoding error:', tokenError);
            return res.status(400).json({
                success: false,
                message: 'Invalid Firebase token: ' + tokenError.message
            });
        }
        
    } catch (error) {
        console.error('Firebase Sign-In error:', error);
        res.status(500).json({
            success: false,
            message: 'Firebase Sign-In failed: ' + error.message
        });
    }
});

// @route   POST /api/auth/firebase-google-login
// @desc    Firebase Google Login - Save user to database and return JWT
// @access  Public
router.post('/firebase-google-login', async (req, res) => {
    try {
        const { name, email, uid, photoUrl } = req.body;
        
        if (!uid || !email) {
            return res.status(400).json({
                success: false,
                message: 'UID and email are required'
            });
        }
        
        // Check if user exists
        let user = await User.findOne({ firebaseUid: uid });
        
        if (!user) {
            // Create new user
            user = new User({
                email,
                displayName: name,
                firebaseUid: uid,
                profileImageUrl: photoUrl,
                role: 'user', // Default role
                isActive: true,
                experience: 'beginner'
            });
            
            await user.save();
            console.log('New user created:', user.email);
        } else {
            // Update existing user
            user.displayName = name;
            user.profileImageUrl = photoUrl;
            user.lastLogin = new Date();
            await user.save();
            
            console.log('Existing user updated:', user.email);
        }
        
        // Generate JWT tokens
        const token = generateToken(user._id, user.role);
        const refreshToken = generateRefreshToken(user._id);
        
        // Return user data and token (same format as login endpoint)
        return res.json({
            success: true,
            message: 'Google Sign-In successful',
            data: {
                user: {
                    id: user._id,
                    email: user.email,
                    displayName: user.displayName,
                    firstName: user.firstName,
                    lastName: user.lastName,
                    phone: user.phone,
                    profileImageUrl: user.profileImageUrl,
                    role: user.role,
                    experience: user.experience,
                    isActive: user.isActive
                },
                token,
                refreshToken
            }
        });
        
    } catch (error) {
        console.error('Firebase Google Login error:', error);
        res.status(500).json({
            success: false,
            message: 'Server error: ' + error.message
        });
    }
});

module.exports = router;
