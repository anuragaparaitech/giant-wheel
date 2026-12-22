# Giant Wheel – Database ER Schema

## 1. Campaign
- id (PK)
- name
- description
- target_amount
- collected_amount
- status
- start_date
- end_date
- created_at

## 2. Participation
- id (PK)
- user_id (FK → users.id)
- campaign_id (FK → campaign.id)
- tier_id (FK → contribution_tier.id)
- amount
- status
- created_at

## 3. Contribution Tier
- id (PK)
- amount
- color
- is_active

## 4. Payment
- id (PK)
- participation_id (FK → participation.id)
- transaction_id
- amount
- payment_status
- payment_method
- created_at

## 5. Wheel
- id (PK)
- campaign_id (FK → campaign.id)
- total_degrees
- status
- created_at

## 6. Wheel Allocation
- id (PK)
- wheel_id (FK → wheel.id)
- participation_id (FK → participation.id)
- start_angle
- end_angle
- color

## 7. Draw
- id (PK)
- campaign_id (FK → campaign.id)
- winner_participation_id (FK → participation.id)
- draw_status
- drawn_at

## Relationships
- One Campaign has many Participations.
- One Campaign has one Wheel.
- One Participation belongs to one User.
- One Participation has one Payment.
- One Contribution Tier can be used by many Participations.
- One Wheel has many Wheel Allocations.
- One Campaign has one Draw.
