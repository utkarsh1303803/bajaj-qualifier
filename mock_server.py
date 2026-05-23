from flask import Flask, request, jsonify
import logging

app = Flask(__name__)
logging.basicConfig(level=logging.INFO)

# Store the issued token for validation
ISSUED_TOKEN = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ0ZXN0IiwibmFtZSI6IlRlc3QgVXNlciIsImlhdCI6MTUxNjIzOTAyMn0.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c"

@app.route('/hiring/generateWebhook/JAVA', methods=['POST'])
def generate_webhook():
    data = request.get_json()
    logging.info(f"Received webhook generation request: {data}")
    
    response = {
        "webhook": "http://localhost:5000/hiring/testWebhook/JAVA",
        "accessToken": ISSUED_TOKEN
    }
    
    logging.info(f"Returning webhook and token")
    return jsonify(response), 200

@app.route('/hiring/testWebhook/JAVA', methods=['POST'])
def test_webhook():
    auth_header = request.headers.get('Authorization')
    
    if not auth_header or auth_header != ISSUED_TOKEN:
        logging.error(f"Invalid or missing token. Received: {auth_header}")
        return jsonify({"error": "Unauthorized", "message": "Invalid or missing token"}), 401
    
    data = request.get_json()
    logging.info("=" * 80)
    logging.info("RECEIVED SQL QUERY:")
    logging.info(data.get('finalQuery', 'No query provided'))
    logging.info("=" * 80)
    
    return jsonify({
        "status": "success",
        "message": "Query received and validated successfully"
    }), 200

if __name__ == '__main__':
    print("Starting Mock Server on http://localhost:5000")
    print("Endpoints:")
    print("  POST /hiring/generateWebhook/JAVA")
    print("  POST /hiring/testWebhook/JAVA")
    app.run(host='0.0.0.0', port=5000, debug=True)
