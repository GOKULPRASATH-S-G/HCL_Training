# ADR 0002: Store `owner_id` on `appointment`

## Status
Accepted

## Context
In the `pet` table, an adopted pet has a nullable `owner_id` foreign key pointing to `owner`. At the same time, the `appointment` table (`Appointment` entity) stores a non-null `owner_id` foreign key alongside `pet_id` and `vet_id`.

Because a pet already references its current owner, storing `owner_id` on `appointment` appears redundant at first glance.

## Decision
Keep `owner_id` (`nullable = false`) on `appointment` and continue validating it at booking time in `ClinicService.book`:

1. **Audit trail of who booked:** `appointment.owner_id` records the exact owner account that booked the appointment at the time of booking, preserving historical accuracy even if a pet's ownership record changes later.
2. **Explicit ownership check (IDOR protection):** When `POST /api/v1/appointments` is called, `ClinicService.book` checks `pet.getOwner()` against `request.ownerId()` and throws `OwnershipViolationException` (`403 Forbidden`) if the pet has no owner or belongs to someone else. Requiring `owner_id` on the request and persisting it makes the authorization actor explicit in both the API contract and the persisted record.

## Consequences
- No schema change is required (`appointment.owner_id` remains `NOT NULL` with foreign key to `owner(id)` and index `idx_appointment_owner`).
- Application-level ownership validation (`ClinicService.book`) remains the authoritative guard ensuring `appointment.owner_id` matches `pet.owner_id` at booking time.
