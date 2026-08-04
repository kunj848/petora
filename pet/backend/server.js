const express = require('express');
const cors = require('cors');
const axios = require('axios');
require('dotenv').config();

const app = express();
const PORT = process.env.PORT || 5000;

// Middleware
app.use(cors());
app.use(express.json());

// Security headers
app.use((req, res, next) => {
    res.setHeader('X-Content-Type-Options', 'nosniff');
    res.setHeader('X-Frame-Options', 'DENY');
    res.setHeader('X-XSS-Protection', '1; mode=block');
    next();
});

// OpenAI API Key (stored securely in environment variables)
const OPENAI_API_KEY = process.env.OPENAI_API_KEY;
const OPENAI_ENDPOINT = 'https://api.openai.com/v1/chat/completions';

// Rate limiting map (simple in-memory, use Redis in production)
const rateLimitMap = new Map();

/**
 * Simple rate limiting (1 request per second per IP)
 */
function checkRateLimit(ip) {
    const now = Date.now();
    const lastRequest = rateLimitMap.get(ip) || 0;

    if (now - lastRequest < 1000) {
        return false; // Rate limited
    }

    rateLimitMap.set(ip, now);
    return true;
}

/**
 * POST /api/chat - Send message to AI
 *
 * Request body:
 * {
 *   "message": "Your question",
 *   "imageBase64": "optional base64 image"
 * }
 *
 * Response:
 * {
 *   "success": true,
 *   "response": "AI response here",
 *   "timestamp": 1234567890
 * }
 */
app.post('/api/chat', async (req, res) => {
    try {
        const clientIp = req.ip || req.connection.remoteAddress;

        // Rate limiting check
        if (!checkRateLimit(clientIp)) {
            return res.status(429).json({
                success: false,
                error: 'Too many requests. Please wait a moment.'
            });
        }

        const { message, imageBase64 } = req.body;

        // Validate input
        if (!message || typeof message !== 'string') {
            return res.status(400).json({
                success: false,
                error: 'Message is required and must be a string'
            });
        }

        if (message.trim().length === 0) {
            return res.status(400).json({
                success: false,
                error: 'Message cannot be empty'
            });
        }

        // Validate API key
        if (!OPENAI_API_KEY) {
            console.error('OPENAI_API_KEY not set in environment variables');
            return res.status(500).json({
                success: false,
                error: 'Server configuration error'
            });
        }

        // Build the request to OpenAI
        const systemPrompt = imageBase64
            ? "You are a pet health assistant specialized in analyzing pet images. Identify potential health issues, skin conditions, injuries, or other visible problems. Be specific but cautious in your assessment. Recommend veterinary consultation when needed."
            : "You are a helpful pet health assistant. Provide accurate medical information about pets. Be professional and recommend veterinary consultation when needed.";

        let userContent = message;
        if (imageBase64) {
            userContent = `Image to analyze (base64): [IMAGE_DATA]\n\nUser message: ${message}`;
        }

        const requestBody = {
            model: "gpt-4o-mini",
            messages: [
                {
                    role: "system",
                    content: systemPrompt
                },
                {
                    role: "user",
                    content: userContent
                }
            ],
            temperature: 0.7,
            max_tokens: 500
        };

        console.log(`Processing request from ${clientIp}`);

        // Call OpenAI API
        const response = await axios.post(OPENAI_ENDPOINT, requestBody, {
            headers: {
                'Authorization': `Bearer ${OPENAI_API_KEY}`,
                'Content-Type': 'application/json'
            },
            timeout: 30000
        });

        // Extract response
        if (!response.data || !response.data.choices || response.data.choices.length === 0) {
            return res.status(500).json({
                success: false,
                error: 'Invalid response from AI service'
            });
        }

        const aiResponse = response.data.choices[0].message.content;

        // Add medical disclaimer
        const finalResponse = aiResponse + "\n\n⚠️ This is not a medical diagnosis. Please consult a veterinarian for professional advice.";

        return res.status(200).json({
            success: true,
            response: finalResponse,
            timestamp: Date.now()
        });

    } catch (error) {
        console.error('Error in /api/chat:', error.message);

        // Handle specific errors
        if (error.response) {
            // OpenAI API error
            const status = error.response.status;
            const data = error.response.data;

            if (status === 401) {
                console.error('Authentication failed - check API key');
                return res.status(401).json({
                    success: false,
                    error: 'Authentication failed'
                });
            } else if (status === 429) {
                return res.status(429).json({
                    success: false,
                    error: 'OpenAI API rate limited. Please try again later.'
                });
            } else if (status === 500) {
                return res.status(503).json({
                    success: false,
                    error: 'AI service temporarily unavailable'
                });
            } else {
                return res.status(status).json({
                    success: false,
                    error: data?.error?.message || 'Error from AI service'
                });
            }
        } else if (error.code === 'ECONNABORTED') {
            return res.status(504).json({
                success: false,
                error: 'Request timeout. Please try again.'
            });
        } else {
            return res.status(500).json({
                success: false,
                error: 'Internal server error'
            });
        }
    }
});

/**
 * POST /api/health - Health check endpoint
 */
app.post('/api/health', (req, res) => {
    res.status(200).json({
        success: true,
        message: 'Server is running',
        timestamp: Date.now()
    });
});

/**
 * GET /api/health - Health check endpoint (GET)
 */
app.get('/api/health', (req, res) => {
    res.status(200).json({
        success: true,
        message: 'Server is running',
        timestamp: Date.now()
    });
});

/**
 * Error handling middleware
 */
app.use((err, req, res, next) => {
    console.error('Unhandled error:', err);
    res.status(500).json({
        success: false,
        error: 'Internal server error'
    });
});

// Start server
app.listen(PORT, () => {
    console.log(`🚀 Pet Health AI Server running on port ${PORT}`);
    console.log(`📍 Endpoint: POST /api/chat`);
    console.log(`🔐 API Key: ${OPENAI_API_KEY ? '✅ Loaded from environment' : '❌ Missing'}`);
});

