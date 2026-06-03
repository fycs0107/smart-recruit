# Spec Gap Roadmap (from Requirement Doc)

Source: `智能招聘与人才供应链系统.docx`

## Completion Matrix

1. Position hall and search: **Done (base)**
- Existing: `/sys/candidate/jobs`, `/sys/job/list`

2. Resume parse and prefill (AI): **Done**
- Existing: `/sys/resume/uploadAndParse`

3. AI match and recommendation: **Done (base)**
- Existing: `/sys/resume/matchScore`, `/sys/candidate/recommendJobs`

4. Application timeline: **Done**
- Existing: `/sys/application/timeline/{applicationId}`

5. Offer confirmation and onboarding: **Done (base)**
- Existing: offer approval/issue/confirm flow + onboarding profile closure (`/sys/onboarding/*`)

6. RBAC isolation: **Done (base)**
- Existing: `PermissionGuard`, role gates

7. Dynamic dictionary and org structure: **Done (base)**
- Existing: department CRUD/tree + `sys_dict` CRUD + Redis cache

8. HC request and multi-level approval: **Done (base)**
- Existing: `/sys/hc/*` workflow APIs

9. Job lifecycle management: **Done (base)**
- Existing: `OPEN/PAUSED/OFFLINE`, urgent controls

10. Resume pool and reverse search: **Done (base)**
- Existing: `/sys/resume/poolSearch`

11. Application state machine and batch flow: **Done (base)**
- Existing: strict transition matrix + `/sys/application/batchMove`

12. Drag-and-drop interview kanban: **Done (API)**
- Existing: `/sys/application/kanban`, `/sys/application/move`

13. Smart scheduling and notification: **Done (advanced)**
- Existing: base flow + reminder and calendar export (`/sys/interview/schedule/remind*`, `/calendar/{scheduleId}`)

14. Interviewer workbench with AI copilot: **Done (core)**
- Existing: `/sys/application/generateCopilot`, `/sys/interview/evaluate`

15. Offer approval and digital issuance: **Done (base)**
- Existing: `/sys/offer/*` core flow

16. Talent pool and blacklist: **Done (base)**
- Existing: `/sys/talent/*` + blacklist flow

17. Dashboard analytics: **Done (extended)**
- Existing: dashboard analytics suite

## Recommended Next Build Order

1. Baseline closure and contract hardening (error codes, role matrix, docs alignment)
2. End-to-end integrated regression bundle (single script for all modules)
3. Optional: approval/routing strategy enhancements by org hierarchy
