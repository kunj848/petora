/**
 * Firebase Cloud Function to send welcome email with generated ID
 *
 * Deploy with: firebase deploy --only functions
 *
 * Requirements:
 * - npm install firebase-functions@latest firebase-admin@latest nodemailer dotenv
 */

const functions = require('firebase-functions');
const admin = require('firebase-admin');
const nodemailer = require('nodemailer');

// Initialize Firebase Admin SDK
admin.initializeApp();

// Configure your email (Gmail recommended)
// Store credentials in Firebase Environment Config or .env file
const emailUser = process.env.EMAIL_USER || 'your-email@gmail.com';
const emailPassword = process.env.EMAIL_PASSWORD || 'your-app-password';

// Create email transporter
const transporter = nodemailer.createTransport({
    service: 'gmail',
    auth: {
        user: emailUser,
        pass: emailPassword  // Use Google App Password, NOT regular password
    }
});

/**
 * HTTP Cloud Function to send welcome email
 *
 * Call from Android:
 * POST https://region-project.cloudfunctions.net/sendWelcomeEmail
 *
 * Body:
 * {
 *   "email": "user@example.com",
 *   "id": "C1698765432123",
 *   "role": "client"
 * }
 */
exports.sendWelcomeEmail = functions.https.onRequest(async (req, res) => {
    // Enable CORS
    res.set('Access-Control-Allow-Origin', '*');
    res.set('Access-Control-Allow-Methods', 'GET, POST');
    res.set('Access-Control-Allow-Headers', 'Content-Type');

    // Handle CORS preflight
    if (req.method === 'OPTIONS') {
        res.status(200).send();
        return;
    }

    try {
        // Validate request method
        if (req.method !== 'POST') {
            return res.status(405).json({ error: 'Method not allowed' });
        }

        // Extract data from request body
        const { email, id, role } = req.body;

        // Validate input
        if (!email || !id || !role) {
            return res.status(400).json({
                error: 'Missing required fields: email, id, role'
            });
        }

        // Validate email format
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailRegex.test(email)) {
            return res.status(400).json({ error: 'Invalid email address' });
        }

        // Create email content
        const roleDisplay = role.toUpperCase();
        const subject = '🎉 Welcome to Petora - Your Account ID';
        const htmlContent = `
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; background-color: #f5f5f5; }
                    .container { max-width: 600px; margin: 0 auto; background: white; padding: 20px; border-radius: 8px; }
                    .header { text-align: center; color: #333; border-bottom: 2px solid #FF6B35; padding-bottom: 15px; }
                    .content { margin: 20px 0; }
                    .id-section { background: #f0f0f0; padding: 15px; border-radius: 5px; text-align: center; }
                    .id-label { font-size: 12px; color: #666; }
                    .id-value { font-size: 24px; font-weight: bold; color: #FF6B35; margin: 10px 0; }
                    .footer { text-align: center; color: #999; font-size: 12px; border-top: 1px solid #eee; padding-top: 15px; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>🐾 Welcome to Petora!</h1>
                    </div>

                    <div class="content">
                        <p>Hello,</p>

                        <p>Your account has been successfully created as a <strong>${roleDisplay}</strong>.</p>

                        <p>Your unique ID for future reference:</p>

                        <div class="id-section">
                            <div class="id-label">${roleDisplay} ID</div>
                            <div class="id-value">${id}</div>
                        </div>

                        <p>Please save this ID for your records. You'll need it when:</p>
                        <ul>
                            <li>Requesting pet adoptions</li>
                            <li>Managing your account</li>
                            <li>Contacting support</li>
                        </ul>

                        <p>Thank you for joining Petora! We're excited to help you find your perfect pet companion. 🐾</p>

                        <p>If you have any questions, feel free to contact our support team.</p>

                        <p>Best regards,<br>The Petora Team</p>
                    </div>

                    <div class="footer">
                        <p>&copy; 2024 Petora. All rights reserved.</p>
                        <p>This is an automated message. Please do not reply to this email.</p>
                    </div>
                </div>
            </body>
            </html>
        `;

        // Email options
        const mailOptions = {
            from: emailUser,
            to: email,
            subject: subject,
            html: htmlContent,
            text: `Welcome to Petora!\n\nYour ${roleDisplay} ID: ${id}\n\nPlease save this ID for your records.\n\nThank you!`
        };

        // Send email
        await transporter.sendMail(mailOptions);

        console.log(`✅ Welcome email sent to: ${email}`);

        return res.status(200).json({
            success: true,
            message: 'Email sent successfully',
            email: email
        });

    } catch (error) {
        console.error('❌ Error sending email:', error);

        return res.status(500).json({
            error: 'Failed to send email',
            message: error.message
        });
    }
});

/**
 * Alternative: Firestore Trigger (auto-send email when user is created)
 * Uncomment below if you want automatic email sending on user creation
 */
/*
exports.onUserCreated = functions.firestore
    .document('users/{userId}')
    .onCreate(async (snap, context) => {
        const userData = snap.data();

        if (!userData.email || !userData.clientId && !userData.shelterId) {
            console.log('⚠️ Missing email or ID in user document');
            return;
        }

        const id = userData.clientId || userData.shelterId;
        const role = userData.role;

        const mailOptions = {
            from: emailUser,
            to: userData.email,
            subject: '🎉 Welcome to Petora - Your Account ID',
            html: `
                <h1>Welcome to Petora!</h1>
                <p>Your ${role.toUpperCase()} ID: <strong>${id}</strong></p>
                <p>Thank you for joining!</p>
            `
        };

        try {
            await transporter.sendMail(mailOptions);
            console.log(`✅ Email sent to: ${userData.email}`);
        } catch (error) {
            console.error('❌ Error sending email:', error);
        }
    });
*/

