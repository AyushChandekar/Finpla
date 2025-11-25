# FinPla Android Application - Production-Ready Refactoring

## Overview
FinPla is a comprehensive AI-powered personal finance planner for Android. This document outlines the refactored and enhanced Android client that integrates with the Spring Boot backend and FastAPI AI microservice.

## Architecture

### MVC Pattern
The application follows a clean MVC (Model-View-Controller) architecture with proper separation of concerns:

```
android/app/src/main/java/com/finpla/
├── activities/               # Core feature activities
│   ├── AIInsightsActivity.java
│   ├── BudgetManagerActivity.java
│   └── HealthCheckActivity.java
├── model/                    # Data models and DTOs
│   ├── TransactionDto.java
│   ├── CreateTransactionReq.java
│   ├── CategorizeReq.java
│   ├── CategorizeRes.java
│   ├── ChatRequest.java
│   ├── ChatResponse.java
│   ├── PredictRequest.java
│   ├── PredictResponse.java
│   └── HealthRes.java
├── network/                  # API integration layer
│   ├── ApiService.java      # Retrofit interface
│   └── Network.java         # Retrofit instance manager
├── ui/                       # Transaction-related UI
│   ├── AddTransactionActivity.java
│   ├── TransactionsActivity.java
│   └── TxnAdapter.java      # RecyclerView adapter
├── utils/                    # Utility classes
│   ├── Constants.java       # Configuration constants
│   ├── PrefsManager.java    # SharedPreferences wrapper
│   ├── ValidationUtils.java # Input validation
│   └── NetworkUtils.java    # Network status checking
└── MainActivity.java         # Main navigation hub
```

## Features Implemented

### 1. **Health Check System**
- Checks connectivity to both Spring Boot backend and FastAPI AI service
- Displays real-time status with color-coded feedback
- Progress indicators and error handling

### 2. **Transaction Management**
- Add new transactions (income/expense)
- View transaction history with descending date sorting
- Auto-refresh transaction list
- Color-coded amounts (green for income, red for expenses)
- SwipeRefreshLayout for manual refresh

### 3. **AI-Powered Category Suggestion**
- Calls `/ai/v1/categorize` endpoint
- Suggests transaction categories based on description and amount
- Displays confidence percentage
- Input validation before API calls

### 4. **Budget Management**
- Set monthly budget limits
- Calculate current month's expenses
- Track budget usage percentage
- Visual status indicators (color-coded warnings)
- Local storage using SharedPreferences

### 5. **AI Insights & Predictions**
- **Get Spending Advice**: Calls `/ai/v1/chat` for financial tips
- **Predict Future Spending**: Calls `/ai/v1/predict` with historical data
- **Custom AI Queries**: Ask AI any finance-related question
- Displays results in a scrollable text view

### 6. **Robust Error Handling**
- Network connectivity checks before API calls
- HTTP error code handling (400/500 errors)
- User-friendly Toast notifications
- Progress indicators for all async operations
- Empty states for lists

### 7. **Input Validation**
- Email validation
- Amount validation (positive numbers only)
- Date format validation (yyyy-MM-dd)
- Required field checks
- Real-time error messages

### 8. **SharedPreferences Integration**
- Stores user email (default: demo@finpla.test)
- Stores monthly budget
- Persistent across app sessions

## API Integration

### Backend API Endpoints (Spring Boot)

#### Health Check
```http
GET /api/v1/health
Response: { "status": "OK" }
```

#### Get Transactions
```http
GET /api/v1/transactions
Header: X-User-Email: demo@finpla.test
Response: [
  {
    "id": "uuid",
    "userEmail": "demo@finpla.test",
    "amount": 850.0,
    "type": "EXPENSE",
    "category": "FOOD",
    "date": "2025-01-15",
    "notes": "Grocery Big Bazaar"
  }
]
```

#### Create Transaction
```http
POST /api/v1/transactions
Header: X-User-Email: demo@finpla.test
Body: {
  "amount": 850.0,
  "type": "EXPENSE",
  "category": "FOOD",
  "date": "2025-01-15",
  "notes": "Grocery Big Bazaar"
}
Response: TransactionDto
```

### AI Service Endpoints (FastAPI)

#### Health Check
```http
GET /ai/v1/health
Response: { "status": "healthy" }
```

#### Categorize Transaction
```http
POST /ai/v1/categorize
Body: {
  "text": "Grocery Big Bazaar",
  "amount": 850.0
}
Response: {
  "category": "FOOD",
  "confidence": 0.95
}
```

#### AI Chat
```http
POST /ai/v1/chat
Body: {
  "prompt": "How can I reduce food expenses by 10%?",
  "context": "User is tracking expenses"
}
Response: {
  "response": "Here are 3 tips...",
  "model": "gpt-3.5-turbo"
}
```

#### Predict Spending
```http
POST /ai/v1/predict
Body: {
  "history": [15000.0, 18000.0, 16500.0, 19000.0, 17500.0, 20000.0],
  "periods": 3
}
Response: {
  "predictions": [18500.0, 19200.0, 19800.0],
  "method": "moving_average"
}
```

## Configuration

### Base URLs
Configure in `android/app/build.gradle`:

```gradle
buildConfigField "String", "BACKEND_BASE_URL", '"http://10.0.2.2:8080/"'
buildConfigField "String", "AI_BASE_URL", '"http://10.0.2.2:8000/"'
```

**Note**: `10.0.2.2` is the Android emulator's way to access `localhost` on the host machine.

For physical devices, replace with your computer's IP address:
```gradle
buildConfigField "String", "BACKEND_BASE_URL", '"http://192.168.1.100:8080/"'
buildConfigField "String", "AI_BASE_URL", '"http://192.168.1.100:8000/"'
```

### Dependencies
Key dependencies in `build.gradle`:

```gradle
// Networking
implementation 'com.squareup.retrofit2:retrofit:2.11.0'
implementation 'com.squareup.retrofit2:converter-gson:2.11.0'
implementation 'com.squareup.okhttp3:logging-interceptor:4.12.0'

// UI
implementation 'androidx.recyclerview:recyclerview:1.3.2'
implementation 'androidx.swiperefreshlayout:swiperefreshlayout:1.1.0'
implementation 'androidx.cardview:cardview:1.0.0'

// Java 8+ API desugaring (for LocalDate)
coreLibraryDesugaring 'com.android.tools:desugar_jdk_libs:2.0.4'
```

## Testing Instructions

### Prerequisites
1. **Start Spring Boot Backend**
   ```bash
   cd backend
   ./mvnw spring-boot:run
   # Backend runs on http://localhost:8080
   ```

2. **Start FastAPI AI Service**
   ```bash
   cd ai-service
   source venv/bin/activate  # On Windows: venv\Scripts\activate
   uvicorn main:app --reload --port 8000
   # AI service runs on http://localhost:8000
   ```

3. **Ensure PostgreSQL is running** (required by Spring Boot backend)

### Integration Testing Flow

#### Test 1: Health Check
1. Launch the app
2. From MainActivity, tap "🏥 Health Check"
3. Tap "Check Both Services"
4. **Expected**: Both backend and AI service show green checkmarks

#### Test 2: Add Transaction with AI Category Suggestion
1. From MainActivity, tap "➕ Add Transaction"
2. Enter amount: `850`
3. Enter description: `Grocery Big Bazaar`
4. Select type: `EXPENSE`
5. Tap "Suggest Category"
6. **Expected**: Category field auto-fills with "FOOD" (95% confidence)
7. Keep date as today's date
8. Tap "Save"
9. **Expected**: Toast shows "Transaction saved successfully"

#### Test 3: View Transactions
1. From MainActivity, tap "📋 View Transactions"
2. **Expected**: New transaction appears at the top (descending date order)
3. **Expected**: Amount shows in red with rupee symbol (-₹850.00)
4. Pull down to refresh
5. **Expected**: List refreshes successfully

#### Test 4: Budget Management
1. From MainActivity, tap "💰 Budget Manager"
2. Enter budget: `50000`
3. Tap "Save Budget"
4. Tap "Calculate This Month's Expenses"
5. **Expected**: Shows current month's total expenses
6. **Expected**: Status indicator shows appropriate color (green/yellow/red)

#### Test 5: AI Insights - Spending Advice
1. From MainActivity, tap "🤖 AI Insights"
2. Tap "Get Spending Advice"
3. **Expected**: AI provides 3 practical tips to reduce food expenses
4. Results appear in the text view

#### Test 6: AI Insights - Predict Spending
1. From AI Insights screen
2. Tap "Predict Future Spending"
3. **Expected**: Shows 6 months of historical data and 3 months of predictions
4. **Expected**: Predictions formatted with rupee symbol

#### Test 7: AI Insights - Custom Query
1. From AI Insights screen
2. Enter question: "What are the best ways to save money?"
3. Tap "Ask AI"
4. **Expected**: AI provides personalized advice

### Error Handling Tests

#### Test E1: Network Offline
1. Turn off WiFi/Data
2. Try to add a transaction
3. **Expected**: Toast shows "No internet connection"

#### Test E2: Backend Down
1. Stop Spring Boot backend
2. Try to view transactions
3. **Expected**: Error message and empty state displayed

#### Test E3: Invalid Input
1. Try to save transaction with empty description
2. **Expected**: Toast shows "Please enter transaction description"
3. Try to save with invalid amount
4. **Expected**: Toast shows "Please enter a valid amount"

## JSON Request/Response Examples

### Create Transaction Request
```json
POST http://10.0.2.2:8080/api/v1/transactions
Headers:
  Content-Type: application/json
  X-User-Email: demo@finpla.test

{
  "amount": 850.0,
  "type": "EXPENSE",
  "category": "FOOD",
  "date": "2025-01-15",
  "notes": "Grocery Big Bazaar"
}
```

### Create Transaction Response
```json
{
  "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "userEmail": "demo@finpla.test",
  "amount": 850.0,
  "type": "EXPENSE",
  "category": "FOOD",
  "date": "2025-01-15",
  "notes": "Grocery Big Bazaar"
}
```

### Categorize Request
```json
POST http://10.0.2.2:8000/ai/v1/categorize

{
  "text": "Uber ride to office",
  "amount": 250.0
}
```

### Categorize Response
```json
{
  "category": "TRANSPORT",
  "confidence": 0.92
}
```

### Chat Request
```json
POST http://10.0.2.2:8000/ai/v1/chat

{
  "prompt": "How can I reduce my monthly expenses by 15%?",
  "context": "User wants to save money for vacation"
}
```

### Chat Response
```json
{
  "response": "Here are practical strategies to reduce expenses by 15%:\n\n1. Track all expenses for a month\n2. Cut subscription services you don't use\n3. Cook at home instead of eating out\n4. Use public transport when possible\n5. Review and negotiate recurring bills",
  "model": "gpt-3.5-turbo"
}
```

### Predict Request
```json
POST http://10.0.2.2:8000/ai/v1/predict

{
  "history": [15000.0, 18000.0, 16500.0, 19000.0, 17500.0, 20000.0],
  "periods": 3
}
```

### Predict Response
```json
{
  "predictions": [18500.0, 19200.0, 19800.0],
  "method": "moving_average"
}
```

## Code Quality Features

### 1. **Separation of Concerns**
- Clear distinction between activities, models, network, and utilities
- Single Responsibility Principle applied to all classes

### 2. **Error Handling**
- Try-catch blocks for number parsing
- Null checks for all API responses
- Network status validation before API calls

### 3. **User Experience**
- Progress indicators for all async operations
- Toast notifications for success/error feedback
- SwipeRefreshLayout for manual data refresh
- Empty states when no data available
- Color-coded transaction amounts

### 4. **Memory Management**
- ViewBinding instead of findViewById
- No memory leaks from callback references
- Proper lifecycle handling

### 5. **Maintainability**
- Constants class for configuration
- Utility classes for reusable logic
- Consistent naming conventions
- Well-commented code where necessary

## Production Readiness Checklist

✅ **Architecture**
- [x] MVC pattern with proper layering
- [x] Separation of concerns
- [x] Reusable utility classes

✅ **API Integration**
- [x] Retrofit + Gson for REST APIs
- [x] All endpoints integrated (backend + AI)
- [x] Proper HTTP header handling
- [x] Timeout configuration

✅ **Error Handling**
- [x] Network connectivity checks
- [x] HTTP error code handling
- [x] Input validation
- [x] User-friendly error messages

✅ **UX/UI**
- [x] Progress indicators
- [x] Toast notifications
- [x] Empty states
- [x] Swipe-to-refresh
- [x] Functional layouts

✅ **Data Management**
- [x] SharedPreferences for local storage
- [x] Transaction list sorting
- [x] Auto-refresh on resume

✅ **AI Features**
- [x] Category suggestion
- [x] Spending advice
- [x] Spending predictions
- [x] Custom AI queries

## Troubleshooting

### Issue: Cannot connect to backend
**Solution**: Ensure backend URL is correct. For emulator use `10.0.2.2`, for physical device use your computer's IP address.

### Issue: AI service calls fail
**Solution**: Check AI service is running on port 8000. Verify firewall settings allow connections.

### Issue: Transactions not appearing
**Solution**: Verify `X-User-Email` header is being sent. Check backend logs for errors.

### Issue: Date format errors
**Solution**: Ensure dates are in `yyyy-MM-dd` format. ValidationUtils checks this.

### Issue: Build errors
**Solution**: Run `./gradlew clean build` and sync Gradle files. Ensure Java 17+ is configured.

## Future Enhancements

- [ ] Offline mode with local SQLite database
- [ ] User authentication and registration
- [ ] Charts and graphs for spending visualization
- [ ] Export transactions to CSV/PDF
- [ ] Receipt photo capture and storage
- [ ] Multi-currency support
- [ ] Budget categories and subcategories
- [ ] Recurring transactions
- [ ] Bill reminders and notifications

## Contact & Support

For issues or questions about the Android app:
- Check backend and AI service logs
- Verify network connectivity
- Review API request/response in Logcat
- Ensure all services are running on correct ports

## License

This is an educational project for demonstrating Android + Spring Boot + FastAPI integration.
