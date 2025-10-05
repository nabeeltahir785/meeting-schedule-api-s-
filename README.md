# Core Requirements
1. No Overlapping Meetings - Conflict detection prevents double booking
2.  24-Hour Max Duration - Enforced validation
3.  Same-Day Only - Meetings cannot span multiple days
4. No Past Meetings - Validation prevents scheduling in the past
5.  No Override - Existing meetings are protected from conflicts


# Start everything with Docker
make all

# Or step by step
make docker-build
make docker-up
make test