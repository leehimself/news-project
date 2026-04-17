# Work Review Gating Design

## Goal

Adjust the work publishing flow so user-created works are never published directly to the public platform. Users may save drafts and submit works for admin review, but a work only becomes publicly visible after an admin explicitly approves it.

This change has two visible outcomes:

1. The work create/edit page no longer exposes a user-selectable submission status.
2. Any unapproved work is hidden from all public-facing platform entry points, including list, detail, search, recommendation, hot ranking, and interaction endpoints.

## Confirmed Scope

The user confirmed the following product rules:

- User-created works must follow review-before-publish gating.
- “Published to platform” includes all public-facing entrances, not only list pages.
- Unapproved works must be inaccessible to ordinary users through:
  - public list APIs
  - public detail API
  - category pages
  - search results
  - hot recommendations
  - personalized recommendations
  - interaction APIs such as like, collect, comment, and share
- Authors may still manage and inspect their own works in the private `/works` area.
- Admin review keeps the existing approve/reject workflow.

## Current Context

### Existing Status Model

`News` already carries a single lifecycle status:

- `0`: draft
- `1`: pending review
- `2`: published
- `3`: rejected
- `4`: hidden/deleted

This model is sufficient for the requested behavior and does not need to be expanded.

### Existing Visibility Split

The codebase already partially distinguishes public and private reads:

- Public list-like queries mostly filter `status = 2`
- Author work list uses `findByAuthorId`
- Admin review uses the existing audit API

However, the current implementation still leaks unpublished content in at least one important place:

- The user work detail page reads from the public detail API, which returns by id without enforcing published-only access

This creates a broken boundary between public content and author-private content.

## Chosen Approach

Use **Approach A: strict separation between public content access and author-private content management**.

### Why This Approach

This approach is the safest fit for the confirmed scope:

- Public APIs stay simple: they only serve published content.
- Author management views use dedicated private reads instead of overloading public APIs with conditional access rules.
- The review gate is enforced on the server, not just in the UI.
- The solution matches the current status model and minimizes schema churn.

Rejected alternatives:

- Reusing public detail APIs with “owner can also see unpublished works” logic mixes public and private semantics and is easy to break later.
- Splitting review status and publish status into two fields would add unnecessary migration and mapper complexity for this requirement.

## Design

### 1. Lifecycle Rules

User-authored works follow this state machine:

`draft -> pending review -> published | rejected`

Rules:

- `save draft` always writes `status = draft`
- `submit for review` always writes `status = pending review`
- user-authored requests may not directly write `status = published`
- `rejected` works remain editable by the author
- resubmitting a rejected work moves it back to `pending review`
- approval moves the work to `published`
- rejection moves the work to `rejected`

### 2. Frontend Behavior

#### Work Publish/Edit Page

The create/edit form removes the submission-status radio group entirely.

Visible actions become:

- `保存草稿`
- `提交审核`

Expected UX behavior:

- create page primary action text changes from “发布作品” to “提交审核”
- edit page primary action text also reflects review submission, not direct publishing
- saving draft continues to show the existing draft-save success behavior
- submitting a work shows success messaging that clearly indicates “已提交审核”

#### Work Detail Page

The private `/works/:id` detail page must read from an author-private endpoint instead of the public detail endpoint.

Behavior by status:

- draft: author can edit, delete, and submit for review
- pending review: author can view and delete, but cannot repeatedly submit the same pending item
- rejected: author can view rejection reason, edit, delete, and resubmit
- published: author can view the private detail and may jump to the public detail page

### 3. Backend API Boundaries

#### Public APIs

Public-facing APIs must only return `status = published` works:

- `GET /api/news/list`
- `GET /api/news/{id}`
- `GET /api/news/category/{categoryId}`
- `GET /api/news/search`
- `GET /api/news/hot`
- `GET /api/news/recommend`

Public detail must reject non-published works even when the row exists.

Interaction APIs must also enforce published-only access:

- `POST /api/news/{id}/like`
- `GET /api/news/{id}/like/status`
- `POST /api/news/{id}/comment`
- `POST /api/news/{id}/collect`
- `POST /api/news/{id}/share`

This prevents unpublished works from being accessed indirectly through side effects or interaction surfaces.

#### Author-Private APIs

Author-private reads stay separate from public reads.

Required private read capability:

- existing `GET /api/news/my` remains the source for the work list
- add an author-private detail endpoint for a single owned work, for example `GET /api/news/my/{id}`

Author-private detail rules:

- the user must be authenticated
- the work must belong to the current user
- statuses `draft`, `pending review`, `published`, and `rejected` are readable by the owner
- hidden/deleted works are not readable

### 4. Service-Layer Rules

The server is the enforcement point for review gating.

#### Create for User

When a user creates a work:

- draft saves must persist `status = draft`
- submit actions must persist `status = pending review`
- any client attempt to send `published` must be normalized or rejected server-side

Recommended behavior:

- accept only `draft` and `pending review` from user-owned create/update flows
- normalize invalid user-supplied statuses to a safe value or reject them with a clear message

#### Update for User

Editable statuses remain:

- draft
- rejected

Pending-review works are intentionally not editable in place to avoid silently mutating content while an admin is reviewing it.

When resubmitting a rejected work:

- set `status = pending review`
- clear stale review metadata:
  - `reviewRemark`
  - `reviewTime`
  - `reviewUserId`
- leave `publishTime` unset until approval

#### Admin Audit

The existing admin audit endpoint remains the approval gate.

Approve behavior:

- set `status = published`
- set `publishTime` if absent
- set `reviewTime`
- set `reviewUserId`
- set review remark to an approval message

Reject behavior:

- set `status = rejected`
- set `reviewTime`
- set `reviewUserId`
- require a rejection remark

### 5. Data Access Rules

Mapper-layer expectations:

- all public queries must filter `status = 2`
- author-owned queries may return all non-hidden statuses for the owner
- the shared `findById` query should not itself be treated as a public-access method

To keep the boundary explicit, introduce one of the following:

- a dedicated mapper/service method for fetching a published item by id
- or explicit service-layer validation after loading by id

Recommendation:

- keep the mapper generic
- enforce public/private visibility in the service layer so controller intent stays readable

### 6. Error Handling

Expected failure responses:

- public request for unpublished work: treat as not found or inaccessible
- author requests a work they do not own: forbidden/error
- user attempts to edit a pending-review or published work from the private author flow: reject with clear state-based error
- user attempts to submit an already pending-review work again: reject or disable in UI and enforce in backend

The backend must not rely on disabled frontend buttons for state protection.

## Testing Strategy

### Backend

Add or update tests for:

1. user draft creation persists `status = draft`
2. user review submission persists `status = pending review`
3. user cannot create or update a work directly to `published`
4. public detail rejects unpublished works
5. public search/list/hot/recommend never include unpublished works
6. author-private detail returns the owner’s unpublished work
7. author-private detail rejects access to another user’s work
8. interaction endpoints reject unpublished works
9. admin approve moves pending work to `published`
10. admin reject moves pending work to `rejected`
11. rejected work resubmission clears stale review metadata and returns to `pending review`

### Frontend

Verify:

1. work publish form no longer renders the submission-status selector
2. primary CTA text says `提交审核`
3. saving draft still works
4. submitting from create/edit transitions the item to pending review
5. private work detail loads unpublished works for the owner
6. pending-review works no longer show a repeat submit action
7. rejected works show rejection reason and allow resubmission

## Risks and Mitigations

### Risk 1: Frontend-only enforcement

If only the UI is changed, a crafted request can still publish directly.

Mitigation:

- enforce allowed user statuses in service-layer create/update methods

### Risk 2: Partial public filtering

If only list endpoints are filtered, unpublished content may still leak via detail or interaction APIs.

Mitigation:

- verify every public content and interaction entry point against published-only rules

### Risk 3: Public/private detail confusion

If the author work detail page keeps using the public detail API, tightening public visibility will break owner access or encourage unsafe exceptions.

Mitigation:

- add a dedicated owner-only detail read path

### Risk 4: Stale review metadata

If rejected works are resubmitted without clearing previous review metadata, the UI may show contradictory status and remark combinations.

Mitigation:

- clear reviewer fields on resubmission before re-entering pending review

## Non-Goals

- no schema redesign into separate review/publication columns
- no rework of the admin direct-publish flow
- no unrelated refactor of recommendation algorithms
- no change to hidden/deleted semantics beyond preserving existing behavior

## Implementation Direction

The implementation plan should be organized in this order:

1. add/adjust backend tests for review gating and owner-private detail
2. implement backend enforcement for user status normalization and public/private visibility
3. update frontend work form and private work detail to match the new flow
4. run backend and frontend verification focused on work creation, review submission, private detail, and public invisibility

## Summary

This design keeps the current single-status lifecycle but makes the review gate real instead of cosmetic.

The key decision is strict separation:

- public platform access serves published works only
- author management surfaces use owner-private access
- admin approval is the only path that turns a user-created work into publicly visible content
