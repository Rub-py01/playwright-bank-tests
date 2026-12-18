## What changed

## Checklist
- [ ] `mvn test "-Dgroups=smoke"` passes locally
- [ ] New locators use roles, labels or stable ids, not positions
- [ ] No explicit sleeps; rely on auto-waiting and web-first assertions
- [ ] Tests create their own data and do not depend on each other
