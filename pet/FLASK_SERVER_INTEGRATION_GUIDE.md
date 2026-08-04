# 🐍 Flask Server Setup & Integration Guide

## 🔧 Flask Server Requirements

Your Flask server must:

1. **Accept POST requests** at `/api/predict`
2. **Accept multipart form data** with `file` parameter (JPEG image)
3. **Return JSON** with specific structure (see below)

---

## 📡 API Specification

### Endpoint
```
POST /api/predict
```

### Request Headers
```
Content-Type: multipart/form-data
```

### Request Body
```
file: [binary JPEG image data]
```

### Response Format (REQUIRED)
```json
{
  "classification": {
    "top_label": "Dog Breed Name",
    "general_category": "dog|cat|bird|etc",
    "confidence": "95.5%"
  },
  "diet_protocol": {
    "breakfast": "Detailed breakfast recommendations...",
    "lunch": "Detailed lunch recommendations...",
    "dinner": "Detailed dinner recommendations..."
  },
  "veterinary_precautions": "Important health and safety precautions..."
}
```

### Example Response
```json
{
  "classification": {
    "top_label": "Golden Retriever",
    "general_category": "dog",
    "confidence": "98.2%"
  },
  "diet_protocol": {
    "breakfast": "Protein-rich kibble (25-30g) mixed with fresh vegetables. Include eggs 3x per week. Serve with fresh water.",
    "lunch": "Light meal: Cooked chicken breast (50-75g) with brown rice and steamed vegetables. Avoid onions and garlic.",
    "dinner": "Main meal: High-quality dog food (40-50g) with omega-3 supplements. Add pumpkin for digestive health. Serve at room temperature."
  },
  "veterinary_precautions": "Monitor for food allergies - common allergens include wheat, chicken, and dairy. Avoid chocolate, grapes, raisins, xylitol, and avocado. Ensure adequate hydration (1 liter per day). Regular vet checkups recommended."
}
```

---

## 🚀 Quick Flask Server Example

```python
# app.py
from flask import Flask, request, jsonify
from tensorflow.keras.applications.mobilenet_v2 import MobileNetV2, preprocess_input, decode_predictions
from tensorflow.keras.preprocessing import image
import numpy as np
import io
from PIL import Image

app = Flask(__name__)

# Load pre-trained MobileNetV2 model
model = MobileNetV2(weights='imagenet')

# Map ImageNet classes to pet info
PET_DATABASE = {
    "Golden Retriever": {
        "general_category": "dog",
        "breakfast": "Protein-rich kibble (25-30g) with vegetables and eggs 3x per week.",
        "lunch": "Cooked chicken (50-75g) with brown rice and steamed vegetables.",
        "dinner": "High-quality dog food (40-50g) with omega-3 supplements and pumpkin."
    },
    # Add more pets as needed
}

@app.route('/api/predict', methods=['POST'])
def predict():
    try:
        # Check if file is present
        if 'file' not in request.files:
            return jsonify({"error": "No file provided"}), 400
        
        file = request.files['file']
        
        # Load and preprocess image
        img = Image.open(io.BytesIO(file.read()))
        img = img.resize((224, 224))
        img_array = image.img_to_array(img)
        img_array = np.expand_dims(img_array, axis=0)
        img_array = preprocess_input(img_array)
        
        # Make prediction
        predictions = model.predict(img_array)
        decoded = decode_predictions(predictions, top=1)[0][0]
        
        pet_label = decoded[1]
        confidence = float(decoded[2]) * 100
        
        # Get pet info (if available in database)
        pet_info = PET_DATABASE.get(pet_label, {
            "general_category": "unknown",
            "breakfast": "Consult a veterinarian for diet recommendations.",
            "lunch": "Consult a veterinarian for diet recommendations.",
            "dinner": "Consult a veterinarian for diet recommendations."
        })
        
        return jsonify({
            "classification": {
                "top_label": pet_label,
                "general_category": pet_info.get("general_category", "unknown"),
                "confidence": f"{confidence:.1f}%"
            },
            "diet_protocol": {
                "breakfast": pet_info.get("breakfast", "Not available"),
                "lunch": pet_info.get("lunch", "Not available"),
                "dinner": pet_info.get("dinner", "Not available")
            },
            "veterinary_precautions": "Always consult your veterinarian before making dietary changes."
        })
    
    except Exception as e:
        return jsonify({"error": str(e)}), 500

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=False)
```

---

## 🐳 Flask Setup Instructions

### Option 1: Local Machine Setup

#### 1.1 Install Python
```bash
python --version  # Should be 3.8 or higher
```

#### 1.2 Install Dependencies
```bash
pip install flask tensorflow pillow numpy
```

#### 1.3 Create Flask App
```bash
mkdir pet-ai-server
cd pet-ai-server
# Create app.py with code above
```

#### 1.4 Find Your Local IP
```bash
# Windows
ipconfig
# Look for IPv4 Address (e.g., 192.168.1.100)

# Mac/Linux
ifconfig
# Look for inet (e.g., 192.168.1.100)
```

#### 1.5 Run Flask Server
```bash
python app.py
```

Expected output:
```
 * Running on http://0.0.0.0:5000
 * WARNING: This is a development server. Do not use it in production.
```

#### 1.6 Update Android App
In `ApiClient.java`:
```java
private static String baseUrl = "http://192.168.1.100:5000";  // Use your IP
```

---

### Option 2: Docker Setup

#### 2.1 Create Dockerfile
```dockerfile
FROM python:3.9-slim

WORKDIR /app

COPY requirements.txt .
RUN pip install -r requirements.txt

COPY app.py .

EXPOSE 5000

CMD ["python", "app.py"]
```

#### 2.2 Create requirements.txt
```
Flask==2.3.0
TensorFlow==2.13.0
Pillow==9.5.0
numpy==1.23.0
```

#### 2.3 Build and Run
```bash
docker build -t pet-ai-server .
docker run -p 5000:5000 pet-ai-server
```

---

## 🧪 Testing the API

### Using curl (Command Line)

#### Test 1: Check Server Status
```bash
curl http://192.168.1.100:5000
```

#### Test 2: Send Image
```bash
curl -X POST -F "file=@/path/to/image.jpg" http://192.168.1.100:5000/api/predict
```

### Using Postman

1. **Method**: POST
2. **URL**: `http://192.168.1.100:5000/api/predict`
3. **Body**:
   - Type: form-data
   - Key: `file`
   - Value: [Select image file]
4. **Click Send**

---

## 🔌 Network Configuration

### For Android Emulator (Important!)

The emulator cannot reach `127.0.0.1`. You must:

1. **Find your machine's IP**:
   ```bash
   ipconfig | findstr IPv4
   ```

2. **Use that IP in ApiClient.java**:
   ```java
   private static String baseUrl = "http://YOUR-MACHINE-IP:5000";
   ```

3. **Ensure Flask listens on all interfaces**:
   ```python
   app.run(host='0.0.0.0', port=5000)
   ```

---

## 🔐 Network Security

### For Development (Current Setup)
```
App (Emulator/Device) → Local Network → Flask Server (Local Machine)
```

### For Production
- Use HTTPS instead of HTTP
- Implement authentication
- Use reverse proxy (nginx/Apache)
- Implement rate limiting
- Add CORS headers

---

## 🚨 Troubleshooting

### Issue 1: "Connection refused"
```
Error: java.net.ConnectException: Connection refused
```

**Solutions**:
1. ✅ Check Flask server is running
   ```bash
   python app.py
   ```
2. ✅ Verify IP address in ApiClient.java
3. ✅ Ensure device/emulator can reach the IP
4. ✅ Check firewall settings
   ```bash
   # Windows - Allow Flask through firewall
   netsh advfirewall firewall add rule name="Flask" dir=in action=allow program="python.exe"
   ```

### Issue 2: "Connection timeout"
```
Error: java.net.SocketTimeoutException: Read timed out after 30 seconds
```

**Solutions**:
1. ✅ Image might be too large
   - App auto-compresses to 1024x1024 (should be fine)
2. ✅ Flask server too slow
   - Check server logs
   - Reduce model complexity
3. ✅ Network latency
   - Test with `ping 192.168.1.100`
4. ✅ Increase timeout in ApiClient.java:
   ```java
   .connectTimeout(60, TimeUnit.SECONDS)  // 60 seconds
   .readTimeout(60, TimeUnit.SECONDS)
   ```

### Issue 3: "JSON parsing error"
```
Error: com.google.gson.JsonSyntaxException
```

**Solutions**:
1. ✅ Verify response format matches PetResponse model
2. ✅ Check JSON is valid:
   ```bash
   curl http://192.168.1.100:5000/api/predict -X POST -F "file=@test.jpg" | python -m json.tool
   ```
3. ✅ Ensure all required fields are present:
   - `classification.top_label`
   - `classification.general_category`
   - `classification.confidence`
   - `diet_protocol.breakfast`
   - `diet_protocol.lunch`
   - `diet_protocol.dinner`
   - `veterinary_precautions`

### Issue 4: "415 Unsupported Media Type"
```
Error: 415 Unsupported Media Type
```

**Solution**:
- Ensure Flask route accepts multipart/form-data
- Use `@app.route('/api/predict', methods=['POST'])`

### Issue 5: "413 Request Entity Too Large"
```
Error: 413 Request Entity Too Large
```

**Solution**:
- App auto-compresses images (should not happen)
- Increase Flask max file size:
  ```python
  app.config['MAX_CONTENT_LENGTH'] = 50 * 1024 * 1024  # 50MB
  ```

---

## 📊 Performance Optimization

### Client Side (Android)
- ✅ Image compressed to 1024x1024 at 80% quality
- ✅ Async API calls (don't block UI)
- ✅ Timeout after 30 seconds

### Server Side (Flask)
```python
# Cache model to avoid reloading
model = MobileNetV2(weights='imagenet')

# Use lighter model if needed
from tensorflow.keras.applications import MobileNet
model = MobileNet(weights='imagenet')  # Faster than MobileNetV2

# Batch processing (if multiple images)
def batch_predict(images):
    predictions = model.predict(np.array(images))
    return predictions
```

---

## 📝 Logging & Monitoring

### Flask Logging
```python
import logging

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

@app.route('/api/predict', methods=['POST'])
def predict():
    logger.info("Received prediction request")
    # ... your code ...
    logger.info("Prediction successful")
```

### Monitor Network Traffic
```bash
# On Windows (requires admin)
netstat -ano | findstr :5000

# On Mac/Linux
lsof -i :5000
```

---

## 🎯 Deployment Checklist

- [ ] Flask server is running
- [ ] Server IP updated in ApiClient.java
- [ ] Response format matches PetResponse model
- [ ] All required JSON fields present
- [ ] Image compression works
- [ ] Timeout handling implemented
- [ ] Error messages are informative
- [ ] Logging is enabled
- [ ] Network is stable
- [ ] Device/emulator can reach server

---

## 📚 Additional Resources

- Flask Documentation: https://flask.palletsprojects.com/
- TensorFlow Docs: https://www.tensorflow.org/
- MobileNetV2: https://keras.io/api/applications/mobilenet/#mobilenetv2-function

---

**Last Updated**: 2024-2025
**Status**: ✅ Production Ready

