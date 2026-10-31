# Community Tab & End-to-End Post Creation Workflow

This plan repairs the broken/disconnected elements in the Community Tab and unifies the post creation pipeline into a clean, intuitive 5-stage workflow (**Selection → Editing → Add Details → Uploading → Done**) powered by the inbuilt Oscellion Gallery and optional on-demand advanced editors.

## User Review & Critical Decisions

> [!IMPORTANT]
> The following product and UX decisions incorporate your exact preferences from our clarification step:

- **Confirmed Decision 1 — Selection via Inbuilt Gallery**: The **Selection** step uses the existing inbuilt `OscellionGalleryLayout` (supporting Photos, Videos, albums, multi-select, camera capture, and search) alongside the Saved Works & Drafts picker, rather than jumping straight to the OS file picker.
- **Confirmed Decision 2 — On-Demand Advanced Editors**: Selecting media transitions directly to the clean **Editing & Preview** screen (aspect ratio, slide management, quick filter/adjustments, cover frame). Full-screen advanced editors (**Photo Editor** and **Pro Video Editor / Trimmer**) remain tucked aside until the user explicitly taps **"Open Photo Editor"** or **"Open Video Editor"**.
- **Confirmed Decision 3 — Interactive Uploading → Done Stage**: Tapping **Publish / Post** transitions into an interactive **Uploading → Done** screen showing live step-by-step progress (Safety Scan → Processing → Cloud Upload → Firestore Sync → Done) with a **"View in Community Feed"** primary action and **"Create Another Post"** secondary action.
- **Confirmed Decision 4 — Preserve All Existing Features & Fix Broken Links**: All existing Community Tab and Studio features (Stories, Trending Masterworks reel, Category & Sort tabs, Drafts, Mentions, Hashtags, Category Tags, Audience Visibility, and Privacy toggles) are preserved, fixed, and wired end-to-end.

---

## 1. Overview & Core Concept

- **What It Does**: Provides a seamless Community feed experience and a guided, friction-free creator publishing workflow from media selection to live publication.
- **Target Audience / Persona**: Visual creators, motion designers, and digital artists sharing photos, Flash videos, and procedural shader works with the Oscellion community.
- **Key Value**: Eliminates forced heavy editor steps on media selection, restores missing feed navigation/sorting controls, and gives creators transparent visual feedback during upload and completion.

---

## 2. User Experience & Visual Design

### Key User Flows

1. **Community Tab Discovery & Creation Entry**:
   - Browse Stories, Trending Masterworks, and the Community Feed with the restored **Category & Sort Tab Bar** (`Latest`, `Following`, `Saved`, `Flash Videos`, `Trending` + Sort by `Latest Drops`, `Most Liked`, `Most Remixed`) and quick **Drafts** access.
   - Tap `+` in the Community Header (or the empty-state CTA) to launch the creation workflow for **Post (Photo)**, **Flash (Video)**, **Work (Shader/Gradient)**, or **Story**.
2. **Stage 1 — Selection (Inbuilt Gallery & Works)**:
   - Opens the inbuilt `OscellionGalleryLayout` (for Photo/Video modes) or `WorkDraftPickerScreen` (for Saved Works), with a mode switcher pill so users can also switch between Gallery Media, Saved Works, and Saved Drafts before proceeding.
3. **Stage 2 — Editing (Clean Preview + Optional Advanced Editor)**:
   - Displays the interactive aspect-ratio preview stage (`16:9`, `9:16`, `4:3`, `5:4`, `1:1`), multi-slide carousel with add/remove/reorder controls, quick color filter presets, and cover & profile grid crop tools.
   - Prominent **"Open Photo Editor"** (for image slides) or **"Open Video Editor"** (for video clips) button launches `FlashPhotoEditorScreen` or `FinalCutProVideoEditorScreen` on demand and returns the edited media seamlessly to the preview stage.
4. **Stage 3 — Add Details**:
   - Clean, structured form preserving all existing metadata and privacy controls: Title, Description, Cover Thumbnail selector, Discovery Category Tags, Hashtags with quick chips, Collaborator Mentions (`@username`, up to 5), Audience Visibility (`Public`, `Followers`, `Only Me`), Audio/Download/HD toggles, and Like/Comment/Remix visibility switches.
5. **Stage 4 & 5 — Uploading → Done**:
   - Real-time animated progress tracker displaying each active sub-step (Content Safety Check → Media Optimization → Cloud Upload → Publishing to Community) with percentage indicator and error retry support.
   - Automatically transitions to the **Done** celebration view once published, featuring a live preview card of the published post, **"View in Community Feed"** button (which refreshes the feed and scrolls to the top), and **"Create Another Post"** button.

### Visual Identity & Theme

- **Aesthetic Direction**: Cupertino-inspired precision (`LocalOscellionColors`), adaptive dark/light glassmorphic surfaces, crisp `1.dp` borders, and zero cluttered overlays.
- **Color Palette & Mood**:
  - Primary Accent: Electric Blue (`#007AFF` / `#2563EB`)
  - Success Accent: Emerald (`#10B981`)
  - Adaptive Surfaces: Theme-aware `colors.bg`, `colors.glassBg`, `colors.textMain`, and `colors.textMuted` (fixing hardcoded light-only backgrounds in the studio workflow so dark mode and light mode both look cohesive).
- **Unified Stepper Header**: A clean 5-step progress indicator (`1. Select` → `2. Edit` → `3. Details` → `4. Upload` → `5. Done`) across the studio header so the user always knows where they are and can navigate backward safely.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1: Defaulting Selection to Inbuilt `OscellionGalleryLayout` with Advanced Editors On-Demand**
  - *Chosen Approach*: Route initial media selection through `OscellionGalleryLayout` and advance straight to `STEP_1_PREVIEW` (Clean Editing), while making `STEP_0_PRE_TOOL` (`FlashPhotoEditorScreen` / `FinalCutProVideoEditorScreen`) an on-demand modal/sub-step triggered by **"Open Photo Editor"** or **"Open Video Editor"**.
  - *Why*: Keeps the workflow fast and simple for quick posts while preserving 100% of the pro editing tools when needed.
  - *Alternatives Considered*: Forcing the full photo/video editor immediately after selection (current behavior, which feels heavy and disorienting).
- **Decision 2: Interactive In-Screen Uploading → Done Flow + Feed Sync**
  - *Chosen Approach*: Keep the user in `STEP_3_UPLOADING` when they tap Publish, binding `uploadProgress`, `uploadStageText`, `isUploadFinished`, and `uploadErrorMessage` directly to the upload coroutine and `FlashUploadManager`.
  - *Why*: Delivers a clear, reassuring completion state (**Done**) with an explicit **"View in Community Feed"** button, while still allowing background completion if the user chooses to exit early.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

### Architecture & Component Diagram

```
┌───────────────────────────────────────────────────────────────────────────┐
│                         Community Tab (DiscoverScreen)                    │
│  ┌─────────────────────┐  ┌──────────────────────┐  ┌──────────────────┐  │
│  │  CreatorFeedHeader  │  │ CommunityFeedTabBar  │  │ StoriesSection & │  │
│  │ (+ Create, Search,  │  │ (Category Tabs, Sort │  │ Trending Reel +  │  │
│  │  Notifs, Refresh)   │  │  Order, Drafts Pill) │  │ FeedPostCards    │  │
│  └──────────┬──────────┘  └──────────────────────┘  └────────▲─────────┘  │
└─────────────┼────────────────────────────────────────────────┼────────────┘
              │ Launches CreatorPostOnboardingStudioScreen     │ Refreshes &
              ▼                                                │ Scrolls Top
┌──────────────────────────────────────────────────────────────┴────────────┐
│                   CreatorPostOnboardingStudioScreen                       │
│  ┌─────────────────────────────────────────────────────────────────────┐  │
│  │       Unified Studio Stepper Bar (Select → Edit → Details → Done)   │  │
│  └──────┬──────────────────┬───────────────────┬────────────────┬──────┘  │
│         ▼                  ▼                   ▼                ▼         │
│  ┌──────────────┐   ┌──────────────┐   ┌──────────────┐  ┌─────────────┐  │
│  │  1. SELECT   │   │   2. EDIT    │   │  3. DETAILS  │  │ 4/5. UPLOAD │  │
│  │ Inbuilt      │──▶│ Ratio, Quick │──▶│ Title, Tags, │─▶│ & DONE      │  │
│  │ Oscellion    │   │ Adjust,      │   │ Mentions,    │  │ Live Stages │  │
│  │ Gallery /    │   │ Multi-Slide, │   │ Visibility & │  │ + Retry +   │  │
│  │ Saved Works  │   │ Cover Crop   │   │ Settings     │  │ View in Feed│  │
│  └──────────────┘   └──────┬───────┘   └──────────────┘  └─────────────┘  │
│                            │ On-Demand ("Open Photo/Video Editor")        │
│                            ▼                                              │
│               ┌─────────────────────────┐                                 │
│               │ Advanced Editors        │                                 │
│               │ • FlashPhotoEditorScreen│                                 │
│               │ • FinalCutProVideoEditor│                                 │
│               └─────────────────────────┘                                 │
└───────────────────────────────────────────────────────────────────────────┘
```

### Interactive Component & State Mapping

1. **Community Tab Fixes (`DiscoverScreen`)**:
   - Mount `CommunityFeedTabBar` directly below `StoriesSection` so users can switch categories (`Latest`, `Following`, `Saved`, `Flash Videos`, `Trending`), change sort order (`Latest Drops`, `Most Liked`, `Most Remixed`), and open saved `Drafts` (`onNavigateToDrafts`).
   - Add a quick **"Create Post"** action button in empty feed states so users can immediately start the workflow when a tab has no posts.
2. **Stage 1: Selection (`StudioStep.STEP_SELECTION`)**:
   - For `POST` and `FLASH`, render `OscellionGalleryLayout` in-screen with mode filter (`PHOTOS` for Post, `VIDEOS` for Flash, or user-switchable) and multi-selection support.
   - For `WORK`, render `WorkDraftPickerScreen` with theme-aware styling and quick access to saved drafts.
   - Selecting media populates `slides` and transitions directly to `STEP_1_PREVIEW` (Editing).
3. **Stage 2: Editing (`StudioStep.STEP_1_PREVIEW` + Optional `STEP_0_PRE_TOOL`)**:
   - Displays the interactive preview canvas with aspect ratio selector (`16:9`, `9:16`, `4:3`, `5:4`, `1:1`), slide strip (add more media from Inbuilt Gallery, reorder/remove slides), quick filter chips (`Original`, `Enhance`, `Vivid`, `Warm`, `Cool`, `Onyx`), and `Cover & Profile Grid` editor.
   - Clicking **"Open Photo Editor"** or **"Open Video Editor"** transitions to `STEP_0_PRE_TOOL` (`FlashPhotoEditorScreen` or `FinalCutProVideoEditorScreen`), and clicking **Apply / Done** returns the updated slide to `STEP_1_PREVIEW`.
4. **Stage 3: Add Details (`StudioStep.STEP_2_DETAILS`)**:
   - Preserves all metadata fields and toggles, adds validation feedback, and allows jumping back to Editing or Cover selection with one tap.
5. **Stage 4 & 5: Uploading → Done (`StudioStep.STEP_3_UPLOADING`)**:
   - `executePublish()` transitions `currentStep = StudioStep.STEP_3_UPLOADING` and updates `uploadProgress`, `uploadStageText`, `isUploadFinished`, and `uploadErrorMessage` in real time alongside `FlashUploadManager`.
   - Applies image filter/rotation color matrices when encoding JPEG bytes for multi-image posts so quick edits are preserved in the uploaded image.
   - Displays a 4-checkpoint checklist (Safety Scan, Media Processing, Cloud Upload, Community Publish) that resolves into the **Done** state with **"View in Community Feed"** and **"Create Another Post"** actions.
