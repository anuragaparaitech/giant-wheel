# Giant Wheel – Member 2 API Contracts

## 1. Campaign APIs

### Create Campaign
`POST /api/campaigns`

Request:
```json
{
  "name": "Giant Wheel Campaign",
  "description": "Monthly campaign",
  "targetAmount": 10000,
  "startDate": "2026-12-20",
  "endDate": "2027-01-20"
}
```

### Get All Campaigns
`GET /api/campaigns`

### Get Campaign by ID
`GET /api/campaigns/{id}`

## 2. Participation APIs

### Join Campaign
`POST /api/participations`

Request:
```json
{
  "campaignId": 1,
  "tierId": 1
}
```

## 3. Payment APIs

### Initiate Payment
`POST /api/payments/initiate`

Request:
```json
{
  "participationId": 1,
  "amount": 50,
  "paymentMethod": "UPI"
}
```

### Verify Payment
`POST /api/payments/verify`

Request:
```json
{
  "transactionId": "TXN123456",
  "participationId": 1
}
```

## 4. Wheel APIs

### Get Wheel Details
`GET /api/wheel/{campaignId}`

### Get Wheel Allocations
`GET /api/wheel/{campaignId}/allocations`

## 5. Draw APIs

### Start Winner Draw
`POST /api/draw/{campaignId}/start`

### Get Winner
`GET /api/draw/{campaignId}/winner`

## Notes
- All protected endpoints require JWT authentication.
- Validate contribution tiers on the backend.
- Verify payment using the payment gateway's trusted server response or webhook, not client-provided transaction details alone.
- Prevent participation when the campaign target is reached.
- Draw must select only eligible, successfully paid participants.
