# MongoDB Documentation — Quota-Limited Request Management System

## 1. Project Overview

The Quota-Limited Request Management System allows users to submit requests within a quota assigned by an administrator.

MongoDB stores user accounts, quota limits, usage counts, and request history. Quota validation must happen before a request is processed. Once the assigned quota is exhausted, additional requests are rejected.

**Important requirements**
- Persist all quota and request data in MongoDB.
- Do not use in-memory counters.
- Enforce `used < limit` in the database before accepting a request.
- Protect routes using JWT authentication and role-based authorization.

## 2. Technology Used

- **Database:** MongoDB (local installation or MongoDB Atlas)
- **ODM:** Mongoose
- **Backend:** Node.js and Express
- **Authentication:** JWT
- **Roles:** `USER`, `ADMIN`

## 3. Database and Collections

Use the database name `quota_system`. Mongoose creates collections from these model names:

| Mongoose model | MongoDB collection | Purpose |
|---|---|---|
| `User` | `users` | Stores account details and roles |
| `Quota` | `quotas` | Stores each user's quota limit and usage |
| `RequestLog` | `requestlogs` | Stores accepted and rejected request records |

Each document automatically receives `_id`, `createdAt`, and `updatedAt` fields where timestamps are enabled.

## 4. Collection Schemas

### 4.1 `users`

Stores registered user and administrator accounts.

| Field | Type | Rules / purpose |
|---|---|---|
| `_id` | ObjectId | MongoDB document identifier |
| `name` | String | Required; maximum 80 characters |
| `email` | String | Required, unique, lowercase, trimmed |
| `password` | String | Required; store a bcrypt hash, not plain text |
| `role` | String | `USER` or `ADMIN`; defaults to `USER` |
| `createdAt` | Date | Automatically generated |
| `updatedAt` | Date | Automatically updated |

Example document (illustrative; never use a plain-text password in the database):

```javascript
{
  _id: ObjectId("665000000000000000000001"),
  name: "Sample User",
  email: "user@example.com",
  password: "$2a$10$exampleBcryptHashReplaceWithRealHash",
  role: "USER",
  createdAt: ISODate("2026-12-01T10:00:00Z"),
  updatedAt: ISODate("2026-12-01T10:00:00Z")
}
```

The `email` field has a unique constraint. The password field is configured with `select: false` in the Mongoose model.

### 4.2 `quotas`

Stores one quota record per user. The `user` field references the corresponding `users._id`.

| Field | Type | Rules / purpose |
|---|---|---|
| `_id` | ObjectId | MongoDB document identifier |
| `user` | ObjectId | Required, unique reference to a user |
| `limit` | Number | Required; minimum 0; assigned quota |
| `used` | Number | Required; minimum 0; number of consumed quota units |
| `createdAt` | Date | Automatically generated |
| `updatedAt` | Date | Automatically updated |

Example document:

```javascript
{
  _id: ObjectId("665000000000000000000002"),
  user: ObjectId("665000000000000000000001"),
  limit: 3,
  used: 1,
  createdAt: ISODate("2026-12-01T10:00:00Z"),
  updatedAt: ISODate("2026-12-01T10:30:00Z")
}
```

For this example:
- Assigned quota = 3
- Used quota = 1
- Remaining quota = `limit - used = 2`

Remaining quota is calculated from the stored values; it is not a separate database field.

### 4.3 `requestlogs`

Stores the history of accepted and rejected requests for user history and administrator reports.

| Field | Type | Rules / purpose |
|---|---|---|
| `_id` | ObjectId | MongoDB document identifier |
| `user` | ObjectId | Required reference to the requesting user; indexed |
| `title` | String | Required; trimmed; maximum 120 characters |
| `description` | String | Optional; maximum 1,000 characters; defaults to empty |
| `status` | String | Required; `ACCEPTED` or `REJECTED` |
| `createdAt` | Date | Automatically generated |
| `updatedAt` | Date | Automatically updated |

Example accepted request:

```javascript
{
  _id: ObjectId("665000000000000000000003"),
  user: ObjectId("665000000000000000000001"),
  title: "Request for access",
  description: "Please process my access request.",
  status: "ACCEPTED",
  createdAt: ISODate("2026-12-01T10:30:00Z"),
  updatedAt: ISODate("2026-12-01T10:30:00Z")
}
```

Example rejected request:

```javascript
{
  _id: ObjectId("665000000000000000000004"),
  user: ObjectId("665000000000000000000001"),
  title: "Another access request",
  description: "",
  status: "REJECTED",
  createdAt: ISODate("2026-12-01T10:35:00Z"),
  updatedAt: ISODate("2026-12-01T10:35:00Z")
}
```

Rejected attempts are recorded so that administrators can review usage reports.

## 5. Relationships Between Collections

```text
users
  |
  | one user has one quota record
  v
quotas

users
  |
  | one user can have many request records
  v
requestlogs
```

- `quotas.user` references `users._id` and is unique, enforcing one quota document per user.
- `requestlogs.user` references `users._id`; multiple request logs can belong to the same user.
- These are references between collections, not embedded documents.

## 6. Create the Database in MongoDB

### Option A — MongoDB Atlas

1. Sign in to MongoDB Atlas and create a cluster if you do not already have one.
2. Create a database user with a strong password.
3. Configure network access for your development or deployment environment.
4. Open **Connect** and copy the Node.js connection string.
5. Replace the username, password, and cluster details with your own values.
6. Put the connection string in `backend/.env` as `MONGO_URI`.

Example:

```env
MONGO_URI=mongodb+srv://<username>:<password>@<cluster-host>/quota_system?retryWrites=true&w=majority
JWT_SECRET=<long-random-secret>
ADMIN_SECRET=<separate-long-random-secret>
DEFAULT_QUOTA=5
CLIENT_URL=http://localhost:5173
```

The values in angle brackets are placeholders. Replace them with your actual configuration. URL-encode special characters in the database password when required. Never commit `.env` files or real secrets to GitHub.

### Option B — Local MongoDB

1. Install and start MongoDB Community Server.
2. Set the backend environment variable to a local connection string:

```env
MONGO_URI=mongodb://127.0.0.1:27017/quota_system
```

3. Keep the other required backend environment variables configured as shown in `backend/.env.example`.

### Database creation note

MongoDB normally creates the database and collections when the application first writes data. You do not have to create empty collections manually before starting the application.

## 7. How the Project Connects to MongoDB

The connection is implemented in:

`backend/src/config/db.js`

The application uses:

```javascript
const mongoose = require('mongoose');

module.exports = async function connectDB() {
  const required = ['MONGO_URI', 'JWT_SECRET', 'ADMIN_SECRET'];
  const missing = required.filter((k) => !process.env[k]);

  if (missing.length) {
    throw new Error(`Missing env vars: ${missing.join(', ')}`);
  }

  await mongoose.connect(process.env.MONGO_URI);
  console.log('MongoDB connected');
};
```

The application checks that the required environment variables exist before connecting. Keep credentials and secrets in environment variables rather than source code.

## 8. Critical Quota Enforcement

The project implements quota enforcement in:

`backend/src/controllers/requestController.js`

The quota must be checked and incremented as one atomic database operation:

```javascript
const quota = await Quota.findOneAndUpdate(
  {
    user: req.user._id,
    $expr: { $lt: ['$used', '$limit'] }
  },
  { $inc: { used: 1 } },
  { new: true }
);
```

How it works:

1. MongoDB looks for the user's quota document.
2. The condition checks that `used` is less than `limit`.
3. If the condition matches, MongoDB increments `used` by one atomically.
4. If no document matches, the quota is exhausted and the request is rejected with HTTP `429`.
5. Accepted requests are saved with status `ACCEPTED`; exhausted attempts are logged with status `REJECTED`.
6. If saving an accepted request fails, the controller attempts to restore the consumed quota unit.

This database-side check prevents simultaneous requests from exceeding the quota through a separate read-then-increment race condition. The quota update and request-log insert are separate database operations; the code compensates for a failed accepted-request insert, but this is not a multi-document transaction.

## 9. Useful MongoDB Queries

Run these examples in `mongosh` after selecting the database:

```javascript
use quota_system
```

### View users

```javascript
db.users.find(
  {},
  { name: 1, email: 1, role: 1, createdAt: 1 }
)
```

### View all quota records

```javascript
db.quotas.find()
```

### View one user's quota

Replace the example ObjectId with the real user's ID:

```javascript
db.quotas.findOne({
  user: ObjectId("665000000000000000000001")
})
```

### View accepted requests

```javascript
db.requestlogs.find({ status: "ACCEPTED" })
```

### View rejected requests

```javascript
db.requestlogs.find({ status: "REJECTED" })
```

### View request history for one user

```javascript
db.requestlogs.find({
  user: ObjectId("665000000000000000000001")
}).sort({ createdAt: -1 })
```

### Count accepted and rejected requests

```javascript
db.requestlogs.aggregate([
  {
    $group: {
      _id: "$status",
      total: { $sum: 1 }
    }
  }
])
```

## 10. Indexes and Constraints

The current Mongoose models define or imply these important indexes:

- `users.email`: unique index.
- `quotas.user`: unique index.
- `requestlogs.user`: index for user-specific request history.

Mongoose normally creates schema indexes when automatic index creation is enabled. For production deployments, manage index creation deliberately and verify the indexes in MongoDB.

Check indexes:

```javascript
db.users.getIndexes()
db.quotas.getIndexes()
db.requestlogs.getIndexes()
```

## 11. Testing the Quota Rule

Example test with a quota limit of 2:

| Attempt | Expected result | Used quota after attempt |
|---|---|---:|
| Submit request 1 | Accepted (`201`) | 1 |
| Submit request 2 | Accepted (`201`) | 2 |
| Submit request 3 | Rejected (`429`) | 2 |

The third request must not be accepted. Its rejection should be saved in `requestlogs` with status `REJECTED`.

Also test that:
- A user cannot access administrator-only endpoints.
- An administrator can assign a quota to a user.
- A user can view their remaining quota and request history.
- Quota values remain correct after the backend restarts.

## 12. Project Model Files

The MongoDB models are located in:

```text
backend/
└── src/
    ├── config/
    │   └── db.js
    └── models/
        ├── User.js
        ├── Quota.js
        └── RequestLog.js
```

This documentation describes the MongoDB structure used by the supplied project. API routes, authentication, and user-interface behavior are implemented in the other backend and frontend files.

## 13. Summary

MongoDB provides persistent storage for users, quotas, and request logs. Mongoose defines the schemas and relationships. The quota limit is enforced by an atomic conditional update, and exhausted requests are rejected and logged. This meets the assignment's database-persistence and no-in-memory-counter requirements.
