# AI Feedback Moderation Feature — Responsible AI Implementation

## Overview

The Travel Agency application implements **AI-powered feedback moderation** using Azure OpenAI's GPT-4 model to automatically review user-submitted tour feedback before publication. This feature helps maintain community standards while respecting responsible AI principles.

**Feature ID**: US_AI_01 — Automated Feedback Moderation by AI

## Architecture

### Components

```
┌─────────────────────────────────────────────────────────────┐
│                      Frontend (React)                        │
│  Enhanced FeedbackModal.jsx with AI Moderation Integration  │
└──────────────────────┬──────────────────────────────────────┘
                       │ POST /api/v1/moderation/moderate-feedback
                       ▼
┌─────────────────────────────────────────────────────────────┐
│              Backend (Spring Boot 6.1.14)                    │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  ModerationController.java                           │  │
│  │  - Exposes /api/v1/moderation/moderate-feedback       │  │
│  └──────────────────────────────────────────────────────┘  │
│                       │                                       │
│  ┌────────────────────▼──────────────────────────────────┐  │
│  │  FeedbackModerationService (Interface)               │  │
│  │  - moderate(FeedbackModerationRequest)                │  │
│  │  - isModerationEnabled()                              │  │
│  └──────────────────────────────────────────────────────┘  │
│                       │                                       │
│  ┌────────────────────▼──────────────────────────────────┐  │
│  │  FeedbackModerationServiceImpl                        │  │
│  │  - Integrates Azure OpenAI SDK                        │  │
│  │  - Uses function calling for deterministic JSON       │  │
│  │  - Handles errors with PENDING_MANUAL_REVIEW status   │  │
│  └──────────────────────────────────────────────────────┘  │
│                       │                                       │
│  ┌────────────────────▼──────────────────────────────────┐  │
│  │  TourServiceImpl.submitFeedback()                      │  │
│  │  - Calls moderation before saving review              │  │
│  │  - Stores moderation results in Review entity         │  │
│  │  - Flags content if AI recommends                     │  │
│  └──────────────────────────────────────────────────────┘  │
│                       │                                       │
│  ┌────────────────────▼──────────────────────────────────┐  │
│  │  MongoDB Review Collection                            │  │
│  │  - moderationStatus (APPROVED/FLAGGED/NEEDS_REVIEW)   │  │
│  │  - moderationReason                                   │  │
│  │  - moderationConfidence (0.0-1.0)                     │  │
│  │  - moderationFlaggedCategories                        │  │
│  │  - moderatedAt (timestamp)                            │  │
│  └──────────────────────────────────────────────────────┘  │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  Azure OpenAI Configuration                           │  │
│  │  - Endpoint: https://ai-proxy.lab.epam.com/          │  │
│  │  - Deployment: gpt-4.1-mini-2025-04-14               │  │
│  │  - API Version: 2024-02-01                            │  │
│  └──────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

## Data Flow

### 1. Feedback Submission with Moderation

```
User Submits Feedback
        │
        ▼
Frontend validates:
- Rating (1-5 required)
- Comment (required for ≤3 stars)
        │
        ▼
Frontend calls /api/v1/moderation/moderate-feedback
(before actual submission)
        │
        ▼
Backend receives moderation request
        │
        ├─ Check if moderation enabled (app.moderation.enabled=true)
        ├─ Send to Azure OpenAI with function calling
        ├─ Parse AI response to ModerationStatus
        │
        ▼
Return ModerationResponse to frontend:
- status: APPROVED | FLAGGED | NEEDS_REVIEW | PENDING_MANUAL_REVIEW
- approved: boolean
- reason: string (human readable)
- confidenceScore: 0.0-1.0
- flaggedCategories: string
        │
        ├─ If APPROVED: Allow frontend to submit feedback
        │
        └─ If FLAGGED: Show error message, disable submit button
```

### 2. Backend Review Storage

```
Submit Feedback (after moderation passed)
        │
        ▼
TourService.submitFeedback():
1. Validate tour exists and user has booking
2. Create or update Review entity
3. Run basic content moderation (legacy)
4. IF feedbackModerationService enabled:
   - Create FeedbackModerationRequest
   - Call service.moderate()
   - Store results in Review:
     * moderationStatus
     * moderationReason
     * moderationConfidence
     * moderationFlaggedCategories
     * moderatedAt (timestamp)
     * publicationApproved (boolean)
5. Save Review to MongoDB
6. Publish ReviewStatsEvent for report-app
        │
        ▼
Review saved with full AI moderation history
```

## Configuration

### Application Properties

```properties
# Azure OpenAI Configuration
azure.openai.api-key=${AZURE_OPENAI_API_KEY:dial-dev-key-placeholder-12345}
azure.openai.endpoint=${AZURE_OPENAI_ENDPOINT:https://ai-proxy.lab.epam.com/}
azure.openai.deployment=${AZURE_OPENAI_DEPLOYMENT:gpt-4.1-mini-2025-04-14}
azure.openai.api-version=${AZURE_OPENAI_API_VERSION:2024-02-01}

# Feedback Moderation Configuration
app.moderation.enabled=true
app.moderation.timeout-seconds=30
app.moderation.temperature=0.0
```

### Environment Variables

For production deployment, set these environment variables:

```bash
export AZURE_OPENAI_API_KEY=<your-api-key>
export AZURE_OPENAI_ENDPOINT=https://ai-proxy.lab.epam.com/
export AZURE_OPENAI_DEPLOYMENT=gpt-4.1-mini-2025-04-14
export AZURE_OPENAI_API_VERSION=2024-02-01
```

## API Endpoints

### POST /api/v1/moderation/moderate-feedback

Moderates feedback content using Azure OpenAI.

**Request:**
```json
{
  "feedbackText": "The tour was amazing! Best experience ever.",
  "tourId": "tour123",
  "userId": "user123"
}
```

**Response (APPROVED):**
```json
{
  "status": "APPROVED",
  "approved": true,
  "reason": "Content is appropriate for publication",
  "confidenceScore": 0.95,
  "flaggedCategories": "",
  "suggestedAction": "PUBLISH"
}
```

**Response (FLAGGED):**
```json
{
  "status": "FLAGGED",
  "approved": false,
  "reason": "Contains profanity and offensive language",
  "confidenceScore": 0.88,
  "flaggedCategories": "PROFANITY,HARASSMENT",
  "suggestedAction": "REJECT"
}
```

### Moderation Status Enum

```java
APPROVED              // Content approved for publication
FLAGGED               // Content flagged as inappropriate
NEEDS_REVIEW          // Content requires manual review
PENDING_MANUAL_REVIEW // Service error, manual review required
```

## Responsible AI Implementation

### Principles Applied

#### 1. **Transparency**
- All moderation decisions are logged and stored
- Users informed when content is flagged with clear reasons
- No "silent" rejections — users know why content was not approved

#### 2. **Human-in-the-Loop**
- PENDING_MANUAL_REVIEW status for service failures
- Admin dashboard (planned) to review flagged content
- Admins can override AI decisions
- No automatic deletion — content stored for review

#### 3. **Fairness**
- Model trained on diverse data (Azure OpenAI GPT-4)
- Temperature set to 0.0 for deterministic decisions
- Consistent moderation rules applied to all users
- Confidence scores provided for accountability

#### 4. **Privacy**
- No feedback text sent to third parties except Azure
- All user data handled per privacy policy
- Feedback stored locally in MongoDB
- User can request deletion of feedback

#### 5. **Accuracy**
- Moderation focused on prohibited content (profanity, harassment, spam)
- False positive rate minimized through careful prompting
- Confidence scores help identify uncertain decisions
- Manual review recommended for scores < 0.85

### Content Categories Detected

The AI moderation detects and flags:

- **PROFANITY**: Explicit language and curse words
- **HARASSMENT**: Personal attacks, bullying, threats
- **SPAM**: Promotional content, links, off-topic
- **HATE_SPEECH**: Discriminatory or hateful content
- **SEXUALLY_EXPLICIT**: Adult or sexual content
- **VIOLENCE**: Graphic descriptions or incitement

### Limitations & Constraints

1. **Context Understanding**
   - AI may not understand cultural or regional nuances
   - Sarcasm or figurative language may be misinterpreted
   - False positives possible (e.g., "killer deal" for positive review)

2. **Language Support**
   - Primarily trained on English text
   - Other languages may have lower accuracy

3. **Evolving Norms**
   - AI trained on historical data with potential bias
   - Community standards evolve; model needs retraining
   - Regular audits recommended

### Monitoring & Auditing

#### Logging

All moderation decisions are logged:

```
[INFO] feedback.moderation decision=approved status=APPROVED confidence=0.95 userId=user123 tourId=tour456
[WARN] feedback.moderation decision=flagged status=FLAGGED confidence=0.88 userId=user789 tourId=tour321
[ERROR] feedback.moderation error during moderation service exception: Connection timeout
```

#### Metrics to Track (Planned)

- Moderation acceptance rate (% APPROVED)
- Average confidence score
- Distribution of flagged categories
- False positive/negative rates
- Manual review override rate
- Mean moderation response time

### Error Handling & Fallback

1. **Service Unavailable**
   - Status: PENDING_MANUAL_REVIEW
   - Approval: true (allows submission)
   - Reason: "Moderation service temporarily unavailable - manual review recommended"
   - Action: Admin reviews before publication

2. **Timeout (>30 seconds)**
   - Same as service unavailable
   - Manual review triggered
   - User notified of delay

3. **Invalid Response**
   - Status: PENDING_MANUAL_REVIEW
   - Reason: "Unable to parse moderation response"
   - Logged for debugging
   - Defaults to approval with manual review

4. **API Error (5xx)**
   - Status: PENDING_MANUAL_REVIEW
   - Error logged and tracked
   - User presented with friendly error message
   - Retry recommended

## Testing

### Unit Tests

**FeedbackModerationServiceImplTest.java**

- `shouldModerateFeedbackSuccessfully_ContentApproved()` — Approved content
- `shouldModerateFeedback_FlagInappropriateContent()` — Flagged content
- `shouldReturnPENDING_MANUAL_REVIEW_WhenOpenAIClientIsNull()` — Service disabled
- `shouldHandleEmptyAzureResponse()` — Empty response handling
- `shouldHandleAzureOpenAIAPIExceptions()` — Exception handling
- `shouldHandleLongFeedbackText()` — Long content handling

**Run tests:**
```bash
mvn test -Dtest=FeedbackModerationServiceImplTest
```

### Integration Tests

**ModerationControllerIntegrationTest.java**

- `shouldModerateFeedbackSuccessfully_Approved()` — Happy path
- `shouldModerateFeedback_Flagged()` — Flagged scenario
- `shouldModerateFeedback_PendingManualReview()` — Service failure
- `shouldReturn400_EmptyFeedbackText()` — Input validation
- `shouldReturn400_NullFeedbackText()` — Null handling

**Run tests:**
```bash
mvn test -Dtest=ModerationControllerIntegrationTest
```

### Manual Testing

#### Using Postman/curl

```bash
curl -X POST http://localhost:8080/api/v1/moderation/moderate-feedback \
  -H "Content-Type: application/json" \
  -d '{
    "feedbackText": "This tour was fantastic!",
    "tourId": "tour123",
    "userId": "user123"
  }'
```

#### Frontend Testing

1. Navigate to tour details page
2. Click "Leave Feedback" button
3. Fill in star rating and comment
4. Click "Submit" — moderation runs automatically
5. View result:
   - ✓ Green box if approved
   - ✗ Red box if flagged

## Performance Considerations

### Latency

- Azure OpenAI API call: ~500ms average
- Function call parsing: ~50ms
- Total end-to-end: ~600ms

### Optimization Strategies

1. **Caching** (Planned)
   - Cache similar feedback patterns
   - Reduce API calls for repetitive content

2. **Batching** (Future)
   - Batch moderate multiple feedbacks together
   - Reduce number of API calls

3. **Async Processing** (Future)
   - Process moderation asynchronously
   - Use job queue (RabbitMQ)
   - User notified when ready

## Compliance & Governance

### Data Retention

- Moderation results retained for 90 days minimum
- Used for monitoring and improvement
- User can request deletion per GDPR
- Anonymized for analytics

### Audit Trail

All moderation decisions are traceable:
- Who submitted feedback
- When moderation occurred
- What decision was made
- Confidence score recorded
- Any manual overrides

### Regular Review

- Monthly audit of flagged content accuracy
- Quarterly review of false positive rate
- Annual model update assessment
- Community feedback integration

## Future Enhancements

### Planned Features

1. **Admin Review Dashboard**
   - View all flagged feedback
   - Override AI decisions
   - Provide feedback to improve model

2. **User Appeals**
   - Users can appeal flagged content
   - Manual human review
   - Transparency report

3. **Multi-language Support**
   - Extend to non-English feedback
   - Separate moderation rules per language
   - Cultural context awareness

4. **Custom Moderation Rules**
   - Travel agency-specific guidelines
   - Custom prohibited terms
   - Brand protection

5. **Responsible AI Dashboard**
   - Public metrics on moderation
   - Transparency report
   - Model performance statistics

## Troubleshooting

### Issue: "Moderation service temporarily unavailable"

**Causes:**
- Azure endpoint not reachable
- API key invalid or expired
- Network timeout

**Solution:**
```bash
# Check configuration
echo $AZURE_OPENAI_API_KEY
echo $AZURE_OPENAI_ENDPOINT

# Test connectivity
curl -I https://ai-proxy.lab.epam.com/

# Restart service
docker-compose restart api-handler
```

### Issue: Feedback submitted but not appearing

**Possible Reasons:**
- Flagged by AI moderation
- Manual review required (PENDING_MANUAL_REVIEW status)
- Basic content filter triggered

**Solution:**
1. Check Review entity in MongoDB:
   ```bash
   db.reviews.find({ "moderationStatus": "FLAGGED" })
   ```
2. Admin reviews and overrides if needed
3. Update `visibility` field to "PUBLISHED"

## References

- [Azure OpenAI Documentation](https://learn.microsoft.com/en-us/azure/cognitive-services/openai/)
- [Responsible AI Principles](https://www.microsoft.com/en-us/ai/responsible-ai)
- [Content Moderation Best Practices](https://research.microsoft.com/en-us/)
- [GDPR Compliance Guide](https://gdpr-info.eu/)

## Support

For issues or questions about the AI moderation feature:
- Create an issue in the project repository
- Contact: dev-team@travelagency.com
- Documentation: [Link to internal wiki]

---

**Last Updated**: 2025
**Status**: Production Ready
**Maintainer**: Development Team
