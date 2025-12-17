const WebSocket = require('ws');
const jwt = require('jsonwebtoken');
const config = require('../config');

class WebSocketManager {
    constructor() {
        this.clients = new Map(); // userId -> WebSocket
        this.server = null;
    }
    
    initialize(server) {
        this.server = new WebSocket.Server({ 
            server,
            path: '/ws',
            verifyClient: (info) => {
                try {
                    const url = new URL(info.req.url, `http://${info.req.headers.host}`);
                    const token = url.searchParams.get('token');
                    
                    if (!token) {
                        return false;
                    }
                    
                    const decoded = jwt.verify(token, config.JWT_SECRET);
                    info.req.userId = decoded.userId;
                    return true;
                } catch (error) {
                    console.error('WebSocket authentication failed:', error);
                    return false;
                }
            }
        });
        
        this.server.on('connection', (ws, req) => {
            const userId = req.userId;
            console.log(`WebSocket client connected: ${userId}`);
            
            this.clients.set(userId, ws);
            
            ws.on('message', (message) => {
                try {
                    const data = JSON.parse(message);
                    console.log(`WebSocket message from ${userId}:`, data);
                    
                    // Handle ping/pong for keep-alive
                    if (data === 'ping') {
                        ws.send('pong');
                    }
                } catch (error) {
                    console.error('Error parsing WebSocket message:', error);
                }
            });
            
            ws.on('close', () => {
                console.log(`WebSocket client disconnected: ${userId}`);
                this.clients.delete(userId);
            });
            
            ws.on('error', (error) => {
                console.error(`WebSocket error for ${userId}:`, error);
                this.clients.delete(userId);
            });
        });
        
        console.log('WebSocket server initialized');
    }
    
    // Send notification to specific user
    sendToUser(userId, type, data) {
        const ws = this.clients.get(userId);
        if (ws && ws.readyState === WebSocket.OPEN) {
            const message = JSON.stringify({
                type,
                ...data,
                timestamp: new Date().toISOString()
            });
            
            ws.send(message);
            console.log(`Sent notification to ${userId}:`, message);
        } else {
            console.log(`User ${userId} not connected via WebSocket`);
        }
    }
    
    // Send notification to all users
    broadcast(type, data) {
        const message = JSON.stringify({
            type,
            ...data,
            timestamp: new Date().toISOString()
        });
        
        this.clients.forEach((ws, userId) => {
            if (ws.readyState === WebSocket.OPEN) {
                ws.send(message);
                console.log(`Broadcasted notification to ${userId}:`, message);
            }
        });
    }
    
    // Send notification to admin users
    sendToAdmins(type, data) {
        // This would typically query the database for admin users
        // For now, we'll use a hardcoded admin ID
        const adminIds = ['68f21d4473f334d80d17e215', '68f28bcd6cbbd90e9c34dd6b'];
        
        adminIds.forEach(adminId => {
            this.sendToUser(adminId, type, data);
        });
    }
    
    getConnectedUsers() {
        return Array.from(this.clients.keys());
    }
    
    getConnectionCount() {
        return this.clients.size;
    }
}

module.exports = new WebSocketManager();
