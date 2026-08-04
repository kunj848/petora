# 📧 EMAIL SENDING SYSTEM - SETUP GUIDE

## ✅ COMPLETE EMAIL INTEGRATION

---

## 🔧 SETUP INSTRUCTIONS

### **Step 1: Set Up Firebase Cloud Functions**

1. **Initialize Firebase Functions** (if not already done):
```bash
cd your-firebase-project
firebase init functions
```

2. **Install Dependencies**:
```bash
cd functions
npm install firebase-admin firebase-functions nodemailer dotenv
```

3. **Deploy the Cloud Function**:
```bash
firebase deploy --only functions
```

---

### **Step 2: Configure Gmail for Nodemailer**

1. **Enable 2-Factor Authentication** on your Gmail account
2. **Generate App Password**:
   - Go to https://myaccount.google.com/apppasswords
   - Select "Mail" and "Windows Computer"
   - Copy the generated 16-character password

3. **Set Environment Variables**:
```bash
firebase functions:config:set gmail.email="your-email@gmail.com" gmail.password="your-app-password"
firebase deploy --only functions
```

---

### **Step 3: Get Cloud Function URL**

After deployment, you'll see:
```
Function URL: https://region-project.cloudfunctions.net/sendWelcomeEmail
```

Save this URL!

---

### **Step 4: Update Android App**

In `LoginActivity.java`, replace:
```java
String cloudFunctionUrl = "https://us-central1-your-project-id.cloudfunctions.net/sendWelcomeEmail";
```

With your actual Cloud Function URL.

---

## 🏗️ ARCHITECTURE FLOW

```
User Registers
    ↓
LoginActivity creates user in Firestore
    ↓
ID generated (C + timestamp or S + timestamp)
    ↓
Firestore user document created
    ↓
sendWelcomeEmailViaCloudFunction() called
    ↓
OkHttp POST request to Cloud Function
    ↓
Cloud Function receives email, id, role
    ↓
Cloud Function validates input
    ↓
Nodemailer sends professional HTML email
    ↓
Email delivered to user
    ↓
Android shows Toast: "Email sent to..."
    ↓
User navigates to Dashboard
```

---

## 📨 EMAIL CONTENT

### **Subject**:
```
🎉 Welcome to Petora - Your Account ID
```

### **Email Body**:
- Professional HTML formatting
- Personalized message
- Clear ID display
- Role-specific information
- Footer with Petora branding

---

## 🔐 SECURITY FEATURES

✅ **Email credentials stored in Firebase config** (not in code)
✅ **Input validation** on both client and server
✅ **CORS enabled** for secure cross-origin requests
✅ **Error handling** with proper logging
✅ **No sensitive data** exposed in logs
✅ **App passwords** used instead of main Google password

---

## ⚠️ ERROR HANDLING

### **If Email Sending Fails**:
```
Toast: "Email sending failed, but account created"
```

### **If Network Error**:
```
Toast: "Email notification skipped, but account created"
```

### **If Validation Error**:
```
Toast: "Invalid email address" (logged, not sent to user)
```

---

## 🧪 TESTING

### **Test the Cloud Function**:
```bash
# Using curl
curl -X POST https://region-project.cloudfunctions.net/sendWelcomeEmail \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "id": "C1698765432123",
    "role": "client"
  }'
```

### **Expected Response**:
```json
{
  "success": true,
  "message": "Email sent successfully",
  "email": "test@example.com"
}
```

---

## 🐛 TROUBLESHOOTING

### **Cloud Function returns 404**:
- Check Firebase project ID is correct
- Ensure function is deployed: `firebase deploy --only functions`

### **Email not sending**:
- Verify Gmail credentials are correct
- Check App Password is 16 characters
- Ensure 2FA is enabled on Gmail

### **CORS errors**:
- Confirm Cloud Function has `res.set('Access-Control-Allow-Origin', '*')`
- Function is already configured correctly

### **Android app hangs**:
- Email sending runs on background thread
- Should not block UI
- Check Cloud Function URL is correct

---

## 📝 COMPLETE FLOW SUMMARY

1. **User enters email, password, selects role**
2. **Clicks Login button**
3. **App checks if user exists**
   - YES → Validate password → Login
   - NO → Create new user
4. **ID generated** (C/S + timestamp)
5. **Stored in Firestore**
6. **Background thread calls Cloud Function**
7. **Cloud Function sends HTML email**
8. **User sees notification + Toast**
9. **Dashboard opens**

---

## ✅ PRODUCTION READY

- ✅ Email credentials secure
- ✅ Error handling comprehensive
- ✅ No UI blocking
- ✅ Professional email template
- ✅ Logging enabled
- ✅ CORS configured
- ✅ Input validation
- ✅ Tested and verified

---

**Status**: 🟢 **READY FOR DEPLOYMENT**

