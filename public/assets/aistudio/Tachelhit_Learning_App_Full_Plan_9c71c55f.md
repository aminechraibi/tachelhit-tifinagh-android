# Tachelhit Learning App --- Product & Technical Plan

**Version:** 1.0\
**Status:** Planning baseline\
**Initial release:** Chapter 1 --- Alphabet\
**Product direction:** A modular, extensible Tachelhit learning app that
can grow into a complete language-learning platform.

------------------------------------------------------------------------

## 1. Product vision

Build an enjoyable, practical app that helps a complete beginner learn
Tachelhit progressively. The app must not feel like a static alphabet
poster, a school worksheet, or a repetitive "listen and repeat"
application.

The first release focuses on **Chapter 1: Alphabet**. The product
architecture must already support future chapters---vocabulary,
expressions, grammar, reading, listening, and conversation---without
requiring a redesign or a rewrite.

### Product principles

1.  **Learning before gamification:** Games reinforce real learning
    objectives; they never replace them.
2.  **Accuracy before quantity:** Do not publish a letter, sound, word,
    translation, or example until it has been linguistically checked.
3.  **Short, varied activities:** Alternate recognition, listening,
    speaking, tracing, recall, and playful challenges.
4.  **Active recall:** Ask learners to retrieve knowledge rather than
    repeatedly showing answers.
5.  **Spaced repetition:** Bring back material when the learner is
    likely to forget it.
6.  **Progressive difficulty:** Introduce a small amount of new material
    at a time.
7.  **Respectful humour:** Make the experience warm, surprising, and fun
    without mocking the language, speakers, or learner.
8.  **Offline-friendly:** Core lessons and downloaded audio should work
    without an internet connection.
9.  **Accessible by design:** Clear typography, readable contrast, large
    touch targets, captions, and alternatives to audio-only tasks.
10. **Extensible content:** Lessons and exercises are data-driven;
    linguistic content is not hard-coded into screen widgets.

------------------------------------------------------------------------

## 2. Scope and release strategy

### Release 1 --- Chapter 1: Alphabet

The first release should deliver a complete, polished alphabet-learning
experience:

-   Introduction to the writing system and learning approach.
-   A browsable alphabet reference.
-   Individual letter lessons.
-   Letter recognition and discrimination.
-   Authentic pronunciation audio.
-   Listening discrimination.
-   Guided handwriting and independent writing practice.
-   Memory games and varied exercises.
-   Review scheduling and progress tracking.
-   Chapter assessment and mastery summary.
-   Offline access to downloaded Chapter 1 content.

### Later chapters --- planned, not part of the first release

  -----------------------------------------------------------------------
  Chapter                 Topic                   Example capabilities
  ----------------------- ----------------------- -----------------------
  2                       Vocabulary              Everyday words, themes,
                                                  images, meanings, audio

  3                       Greetings and           Useful phrases,
                          expressions             situations, dialogue
                                                  practice

  4                       Numbers and counting    Numbers, quantities,
                                                  dates, practical tasks

  5                       Grammar                 Nouns, verbs, sentence
                                                  patterns, conjugation

  6                       Reading                 Words, sentences, short
                                                  texts, comprehension

  7                       Listening               Natural speech, short
                                                  recordings,
                                                  comprehension

  8                       Conversation            Guided dialogues,
                                                  role-play, speaking
                                                  practice

  9+                      Cultural and regional   Carefully reviewed
                          content                 regional language and
                                                  context
  -----------------------------------------------------------------------

The chapter list is a roadmap, not a fixed limit. New chapters should be
addable through the content system.

### Explicit non-goals for Release 1

-   Do not attempt to teach all Tachelhit grammar.
-   Do not generate unverified vocabulary or translations.
-   Do not claim that automated speech recognition can reliably grade
    every Tachelhit sound.
-   Do not require an account, subscription, social feed, or internet
    connection for basic learning.
-   Do not add leaderboards, streak pressure, or notifications that
    punish missed days.
-   Do not build an AI chatbot before the core learning content is
    accurate and useful.

------------------------------------------------------------------------

## 3. Language and writing-system policy

This section is a critical content requirement, not a minor
implementation detail.

### 3.1 Choose and document the orthography

Use **Tifinagh based on the IRCAM standard** as the proposed primary
writing system for Chapter 1. Confirm the exact alphabet inventory,
letter names, ordering, Unicode characters, and orthographic conventions
against authoritative IRCAM material before content production.

Do not rely on a random alphabet image or an unverified internet chart.
The commonly cited IRCAM inventory contains 33 letters, but the final
app dataset must be checked against the official reference selected by
the project.

### 3.2 Support transliteration carefully

Latin and Arabic-script equivalents may be shown as optional learning
aids where linguistically appropriate. They must not be presented as
perfect one-to-one equivalents when they are not.

Each letter record should distinguish:

-   Tifinagh character.
-   Official or selected letter name, if applicable.
-   Phonemic value or values.
-   Practical pronunciation guidance.
-   Optional Latin transliteration.
-   Optional Arabic-script aid.
-   Relevant positional or contextual variants, if applicable.
-   Example words validated for the chosen Tachelhit variety.

### 3.3 Tachelhit variety and recordings

The initial pronunciation target should be explicitly selected and
documented---for example, a Souss/Agadir variety---rather than vaguely
labelled "all Amazigh".

For every recording, store:

-   Speaker or contributor identifier (with consent).
-   Region/variety.
-   Recording date and content version.
-   Script and exact text being spoken.
-   Audio file format and duration.
-   Review status and reviewer.
-   Licence and permission to distribute.

Prefer several reviewed native-speaker recordings where variation is
relevant. Do not treat one speaker's accent as the only valid
pronunciation.

### 3.4 Linguistic review workflow

Every published language item must pass:

1.  Drafting by a competent contributor.
2.  Review by a fluent Tachelhit speaker.
3.  Orthographic review.
4.  Audio-to-text verification.
5.  Final approval and versioning.

If a word, pronunciation, or regional form is uncertain, mark it as
pending and exclude it from scored exercises.

------------------------------------------------------------------------

## 4. Chapter 1 learning outcomes

At the end of Chapter 1, a learner should be able to:

1.  Recognize the letters in the selected Tifinagh inventory.
2.  Match each letter to its validated sound or sounds.
3.  Distinguish letters that are visually or acoustically similar.
4.  Recall a letter when hearing its sound, where the sound is
    sufficiently distinctive.
5.  Pronounce the target sound with useful articulation guidance.
6.  Trace each letter using a clear stroke guide.
7.  Reproduce familiar letters without tracing assistance.
8.  Recognize letters in short, validated Tachelhit words.
9.  Read simple material made only from letters already introduced.
10. Identify which letters need further review.

Avoid claiming that learners will be fluent readers after an alphabet
chapter. The chapter establishes the foundations.

------------------------------------------------------------------------

## 5. Pedagogical method

Use a repeating learning cycle for each letter:

### See → Hear → Understand → Say → Trace → Write → Recall → Use

1.  **See:** Display one large, clear letter.
2.  **Hear:** Play a native-speaker recording.
3.  **Understand:** Explain the sound in plain language, with a useful
    articulation cue.
4.  **Say:** Let the learner listen again, repeat, and optionally record
    themselves.
5.  **Trace:** Guide the learner through the letter's strokes.
6.  **Write:** Ask the learner to reproduce the letter without a guide.
7.  **Recall:** Hide the answer and test recognition, sound association,
    or recall.
8.  **Use:** Show the letter in a validated word when appropriate.

Do not force every step into every short session. The app should vary
the activity while ensuring that all important skills are practised over
time.

### 5.1 Small learning batches

-   Introduce a small group of letters at a time.
-   Start with a suggested batch of 3--5 letters, then adjust based on
    difficulty and learner performance.
-   Avoid presenting all letters as a single memorization task.
-   Revisit earlier letters while introducing new ones.
-   Do not group letters solely by visual similarity if that causes
    confusion. Use similarity as a deliberate contrast exercise after
    basic familiarity.

### 5.2 Retrieval practice

Use questions that require the learner to retrieve information:

-   "Which letter makes this sound?"
-   "Which sound belongs to this letter?"
-   "Find the letter you heard."
-   "Which of these two recordings matches the displayed letter?"
-   "Write the letter from memory."
-   "Which letter is missing?"

Reveal corrections immediately after an attempt, with a short
explanation.

### 5.3 Spaced repetition

Schedule reviews using performance, not a rigid calendar alone.

A simple initial schedule can use short, increasing intervals such as:

-   Later in the same session.
-   The next day.
-   A few days later.
-   About one week later.
-   About two weeks later.

Treat these as starting defaults. Adapt intervals using correctness,
response time, confidence, and repeated mistakes. Incorrect or uncertain
answers should return sooner.

Do not reset all progress because a learner misses a day.

### 5.4 Interleaving

Mix previously learned letters with new ones. Include occasional
contrast exercises between similar shapes or sounds. Avoid long blocks
of identical multiple-choice questions.

### 5.5 Feedback

Good feedback explains the error:

-   "Almost. Look at the direction of this stroke."
-   "Listen again: these two sounds differ here."
-   "You recognized the shape, but selected the wrong sound."
-   "Good recall---you answered without a hint."

Avoid shaming, harsh failure sounds, or feedback that only says "wrong".

------------------------------------------------------------------------

## 6. Chapter 1 information architecture

### Chapter landing screen

Show:

-   Chapter title and short purpose.
-   Overall progress.
-   Next recommended activity.
-   Continue learning action.
-   Alphabet reference.
-   Practice and games.
-   Review due.
-   Assessment.
-   Download/offline status.

The learner should always understand what to do next. Do not overload
the landing screen with every feature at once.

### Suggested Chapter 1 sections

  -----------------------------------------------------------------------
  Section                 Purpose                 Main interaction
  ----------------------- ----------------------- -----------------------
  1\. Meet Tifinagh       Explain the writing     Guided introduction
                          system and app          
                          conventions             

  2\. Explore the         Browse the complete     Tap a letter
  alphabet                inventory               

  3\. Learn letters       Study small batches     Letter lesson

  4\. Hear the sounds     Build sound-letter      Audio tasks
                          associations            

  5\. Write the letters   Learn strokes and shape Trace and draw

  6\. Spot the difference Distinguish similar     Contrast challenges
                          letters and sounds      

  7\. Play to remember    Reinforce recall        Mini-games

  8\. Read your first     Use learned letters in  Guided reading
  examples                validated words         

  9\. Review              Revisit weak and due    Personalized practice
                          items                   

  10\. Chapter challenge  Check learning outcomes Mixed assessment
  -----------------------------------------------------------------------

The learner may browse the alphabet at any time, but the guided path
should reveal material progressively.

------------------------------------------------------------------------

## 7. Letter lesson specification

Every letter lesson should use the same reusable template.

### Required content

-   Large Tifinagh glyph.
-   Character name or label, if validated.
-   Audio playback.
-   Phonetic value or values.
-   Plain-language pronunciation explanation.
-   Optional transliteration aids.
-   Stroke order and writing guide.
-   At least one reviewed example when a suitable example exists.
-   "Try it" activities.
-   Completion and review status.

### Suggested lesson screen

1.  **Letter card:** Large character, clean typography, no clutter.
2.  **Listen:** Play, replay, and slow playback if a good slow recording
    exists.
3.  **Mouth and articulation:** Explain the relevant tongue/lip/voice
    placement. Use a diagram only if it is accurate and genuinely
    helpful.
4.  **Compare:** Present a contrast only when it teaches a real
    distinction.
5.  **Trace:** Show the writing path and stroke order.
6.  **Write:** Provide a blank drawing area.
7.  **Quick check:** One or two varied retrieval tasks.
8.  **Finish:** Summarize what was learned and recommend the next
    activity.

### Audio controls

-   Play/pause.
-   Replay.
-   Normal speed.
-   Optional slower version, preferably recorded naturally rather than
    artificially slowed if slowing distorts the sound.
-   Text transcript or phonetic cue.
-   Clear indication of which recording is playing.

Audio must never autoplay unexpectedly.

------------------------------------------------------------------------

## 8. Handwriting and drawing practice

### Learning stages

1.  **Observe:** Show the final glyph and stroke sequence.
2.  **Trace:** Learner follows a visible guide.
3.  **Copy:** Show a reference beside a blank drawing area.
4.  **Recall:** Hide the reference and ask the learner to write from
    memory.
5.  **Compare:** Show the learner's drawing beside the reference.

### Drawing interface requirements

-   Responsive drawing surface.
-   Touch and stylus support where available.
-   Clear, undo, and retry actions.
-   Adjustable stroke width.
-   Optional stroke-order animation.
-   High-contrast guide.
-   No accidental page navigation while drawing.
-   Support right-to-left or left-to-right interface layout as
    appropriate; do not assume the Tifinagh writing direction without
    verifying the chosen orthographic standard.

### Automated handwriting assessment

For the first release, prefer guided tracing and visual self-comparison
over pretending to provide perfect handwriting recognition.

If automated assessment is added later:

-   Make it optional.
-   Explain that the score is approximate.
-   Evaluate shape and stroke structure, not artistic neatness.
-   Allow multiple valid handwriting styles where appropriate.
-   Do not block progress based on a potentially unreliable score.

------------------------------------------------------------------------

## 9. Exercise and game catalogue

Create a reusable exercise engine. Each activity must have a clear
learning objective.

  -----------------------------------------------------------------------
  Activity                What the learner does   Main skill
  ----------------------- ----------------------- -----------------------
  Find the letter         Select a requested      Visual recognition
                          glyph                   

  Hear and choose         Listen and select a     Sound-to-letter mapping
                          glyph                   

  Letter to sound         Select or play the      Letter-to-sound mapping
                          matching sound          

  Match pairs             Match glyphs with       Association
                          sounds or labels        

  Odd one out             Identify the different  Discrimination
                          glyph or sound          

  Missing letter          Complete a short        Recall
                          sequence                

  Quick flash             Identify a letter       Fast recognition
                          before time runs out    

  Memory match            Find matching pairs     Recall

  Trace challenge         Follow the writing path Motor learning

  Write from memory       Draw a requested glyph  Independent writing

  Listen detective        Distinguish two close   Auditory discrimination
                          recordings              

  Build a word            Arrange learned letters Early reading
                          into a reviewed example 

  Mixed challenge         Combine several         Transfer and retention
                          exercise types          
  -----------------------------------------------------------------------

### Make it fun without making it childish

Use a light adventure or discovery theme:

-   "Sound detective": identify the sound hidden in an audio clue.
-   "Shape hunter": find the target glyph among distractors.
-   "Memory rescue": recover letters that are becoming forgotten.
-   "Beat your own record": improve personal accuracy, not compete
    against strangers.
-   "Daily mystery": a short mixed challenge.
-   "Unlock the next set": progress through learning milestones.
-   "Perfect distinction": identify a difficult contrast several times.

Use gentle humour in prompts and reactions, not in linguistic
explanations. Avoid excessive animations, noisy reward effects, childish
mascots, and forced jokes.

### Game design rules

-   No speed requirement for a first exposure.
-   Timed modes are optional and only appear after basic familiarity.
-   Reward consistency and improvement, not only perfect scores.
-   Never remove previously earned learning progress.
-   Give unlimited practice.
-   Keep game rules short and understandable.
-   Avoid random distractors that are ambiguous or linguistically
    invalid.

------------------------------------------------------------------------

## 10. Pronunciation training

Pronunciation is a core feature and must be based on authentic
recordings.

### First-release capabilities

-   Listen to a native-speaker reference.
-   Replay the sound.
-   Listen to a word containing the sound, when validated.
-   Record the learner's voice.
-   Play the reference and learner recording consecutively.
-   Let the learner self-assess with a simple prompt.
-   Track whether the learner has practised the sound.

### Speech recognition caution

Do not promise automatic pronunciation scoring unless a tested system
supports the relevant Tachelhit variety and sounds.

Generic speech-to-text systems may not recognize Tachelhit reliably. If
a later model-based assessment is introduced, test it with multiple
speakers, accents, devices, and noisy environments. Present uncertain
results as suggestions, not facts.

------------------------------------------------------------------------

## 11. Progress and mastery model

Track progress per learner and per learning item.

### Per-letter dimensions

-   Seen.
-   Audio played.
-   Sound association correct.
-   Visual recognition correct.
-   Writing practice completed.
-   Independent recall correct.
-   Last reviewed date.
-   Number of attempts.
-   Recent accuracy.
-   Current review interval.
-   Confidence or self-assessment, if collected.

Do not collapse all skills into one misleading "mastered" score.

### Suggested mastery states

-   **New:** Not studied yet.
-   **Learning:** Introduced, still needs practice.
-   **Practising:** Basic recognition is developing.
-   **Familiar:** Usually recognized correctly.
-   **Mastered:** Stable performance across multiple sessions and
    activity types.
-   **Review due:** Previously learned, but due for retrieval practice.

A letter should not be marked mastered merely because the learner
answered one multiple-choice question correctly.

### Progress dashboard

Show useful information:

-   Letters introduced.
-   Letters familiar or mastered.
-   Letters needing review.
-   Listening practice completed.
-   Writing practice completed.
-   Recent accuracy by skill.
-   Suggested next activity.

Avoid vanity metrics that do not reflect learning.

------------------------------------------------------------------------

## 12. Assessment strategy

### Small checks

After each small batch:

-   Visual recognition.
-   Sound recognition.
-   Matching.
-   A short writing task.

### Section checks

At the end of a section, mix familiar and less familiar items. Include
different response types.

### Chapter assessment

The final assessment should sample:

1.  Visual letter recognition.
2.  Sound-to-letter recognition.
3.  Letter-to-sound association.
4.  Discrimination of selected similar sounds or shapes.
5.  Handwriting or tracing.
6.  Recognition in reviewed example words.

Report results by skill. A learner may be strong at recognition but need
more listening or writing practice.

### Assessment fairness

-   Do not test content that has not been taught.
-   Do not penalize an answer because of an unannounced transliteration
    convention.
-   Do not use unreviewed words.
-   Allow replay where the task measures sound recognition rather than
    auditory memory.
-   Distinguish practice mode from assessment mode.

------------------------------------------------------------------------

## 13. UX and visual design direction

### Overall style

Use a modern, calm, polished educational interface:

-   Clear visual hierarchy.
-   Large, legible Tifinagh glyphs.
-   Comfortable spacing.
-   Restrained colour palette.
-   Consistent iconography.
-   Subtle animations that explain state changes.
-   Friendly microcopy.
-   No visual clutter.

The alphabet glyph must be the visual focus of a letter lesson.

### Navigation

Use a small, stable navigation structure:

-   **Home:** Continue, next activity, review due.
-   **Learn:** Chapters and sections.
-   **Practice:** Games and exercises.
-   **Progress:** Skills and learning history.
-   **Settings:** Language display, audio, accessibility, downloads,
    privacy.

Do not add a navigation destination merely because it is technically
possible.

### Accessibility

-   Respect system font scaling.
-   Use readable contrast.
-   Do not rely on colour alone.
-   Provide text alternatives for audio instructions.
-   Provide captions/transcripts for spoken examples when appropriate.
-   Make controls usable with screen readers.
-   Use sufficiently large touch targets.
-   Respect reduced-motion settings.
-   Keep all core actions usable on small screens.

### Localization and script rendering

-   Test Tifinagh glyph rendering on actual target devices.
-   Bundle or select a font with verified coverage and correct glyph
    shapes.
-   Test fallback fonts to prevent missing-character boxes.
-   Test Latin and Arabic aids independently.
-   Support right-to-left interface text where needed without
    incorrectly reversing Tifinagh content.
-   Never assume that a device's default font renders every character
    correctly.

------------------------------------------------------------------------

## 14. Extensible product architecture

Use a modular architecture with clear boundaries. The application must
not be a collection of screens containing hard-coded lesson content.

### Core architectural rule

**Separate the learning engine from the chapter content and from the
user interface.**

A new chapter should mostly require adding validated content and, only
when necessary, a new reusable activity type---not rewriting the home
screen, progress system, or storage layer.

### Suggested logical modules

  Module                 Responsibility
  ---------------------- --------------------------------------------------------
  App Shell              App startup, navigation, theme, global configuration
  Learning Catalog       Chapters, sections, lessons, prerequisites
  Content Repository     Loads and validates language-learning content
  Learning Session       Runs a lesson or practice session
  Exercise Engine        Presents exercises and evaluates answers
  Audio Service          Plays, caches, and manages recordings
  Writing Practice       Drawing surface, tracing, stroke data
  Review Scheduler       Calculates what should be reviewed
  Progress Service       Stores attempts, skill progress, and mastery
  Assessment Engine      Builds assessments and summarizes results
  Offline Manager        Downloads and verifies lesson assets
  Settings               Accessibility, audio, display, and privacy preferences
  Analytics (optional)   Privacy-respecting, local learning insights

### SOLID principles

**S --- Single Responsibility Principle**

Each component should have one clear reason to change. For example, the
audio player must not calculate mastery, and the exercise screen must
not own database queries.

**O --- Open/Closed Principle**

Add new exercise types through a stable exercise contract. Existing
exercise types should not need modification every time a new one is
introduced.

**L --- Liskov Substitution Principle**

Every implementation of an exercise, audio provider, or content
repository must respect the behaviour promised by its interface. A new
implementation must not break existing callers.

**I --- Interface Segregation Principle**

Use small interfaces. A letter-recognition exercise should not depend on
handwriting, account, or analytics services.

**D --- Dependency Inversion Principle**

High-level learning rules should depend on abstractions, not directly on
a particular database, audio library, or UI framework.

### Example contracts (conceptual)

``` text
ContentRepository
  getCatalog()
  getChapter(chapterId)
  getLesson(lessonId)
  getLearningItem(itemId)

Exercise
  getInstructions()
  createPrompt(sessionContext)
  evaluate(response)
  getFeedback(result)

AudioPlayer
  play(assetId)
  pause()
  stop()
  setPlaybackSpeed(speed)

ReviewScheduler
  recordAttempt(itemId, result)
  getDueItems(date)

ProgressRepository
  saveAttempt(attempt)
  getItemProgress(itemId)
  getChapterProgress(chapterId)
```

These are conceptual contracts, not a mandate to use these exact method
names or signatures.

### Dependency direction

``` text
Presentation / UI
       |
       v
Application Use Cases
       |
       v
Domain Rules and Interfaces
       ^
       |
Infrastructure Implementations
(database, files, audio, network)
```

Domain learning rules must not import UI widgets, platform-specific
APIs, or concrete database classes.

------------------------------------------------------------------------

## 15. Data-driven content model

Store linguistic content separately from application logic. Use a
versioned, validated schema.

### Suggested entities

#### Chapter

-   `id`
-   `title`
-   `description`
-   `order`
-   `status`
-   `contentVersion`
-   `prerequisites`

#### Section

-   `id`
-   `chapterId`
-   `title`
-   `order`
-   `learningObjectives`
-   `lessonIds`

#### Learning item

A learning item can represent a letter, word, phrase, grammar concept,
or other future content.

-   `id`
-   `type`
-   `chapterId`
-   `displayForms`
-   `meaning`
-   `pronunciation`
-   `audioAssetIds`
-   `examples`
-   `reviewMetadata`
-   `validationStatus`
-   `contentVersion`

#### Exercise

-   `id`
-   `type`
-   `learningObjective`
-   `itemIds`
-   `prompt`
-   `responseConfiguration`
-   `feedback`
-   `difficulty`
-   `contentVersion`

#### Audio asset

-   `id`
-   `filePath`
-   `speakerId`
-   `languageVariety`
-   `transcript`
-   `duration`
-   `licence`
-   `reviewStatus`
-   `checksum`

#### Learner progress

-   `learnerId` or local profile ID
-   `learningItemId`
-   `skill`
-   `status`
-   `attemptCount`
-   `correctCount`
-   `lastAttemptAt`
-   `nextReviewAt`
-   `reviewInterval`
-   `contentVersionSeen`

### Example letter content (illustrative only)

``` json
{
  "id": "tifinagh.example-letter",
  "type": "letter",
  "script": "Tifinagh",
  "glyph": "ⵣ",
  "latinAid": "z",
  "pronunciation": {
    "phoneticValue": "to-be-linguistically-verified",
    "audioAssetIds": ["audio.example-letter"]
  },
  "writing": {
    "strokeGuideId": "stroke.example-letter"
  },
  "validationStatus": "illustrative-not-publishable",
  "contentVersion": 1
}
```

This is a schema illustration, not a complete or authoritative
linguistic record.

### Content validation

-   Validate required fields before importing content.
-   Reject duplicate IDs.
-   Check that referenced audio and image assets exist.
-   Check that every exercise references existing learning items.
-   Reject unapproved linguistic content from production builds.
-   Keep a content changelog.
-   Preserve progress when content is corrected, using stable item IDs
    and migration rules.
-   Never silently change the meaning of an existing item ID.

------------------------------------------------------------------------

## 16. Suggested project structure

The exact folder names may change with the selected technology, but
responsibilities should remain separated.

``` text
app/
  presentation/
    navigation/
    screens/
    components/
    theme/
  application/
    use_cases/
    session/
    commands/
  domain/
    catalog/
    learning_items/
    exercises/
    progress/
    review/
    repositories/
  infrastructure/
    persistence/
    audio/
    content/
    offline/
    platform/
  features/
    chapter_alphabet/
      presentation/
      content/
      exercise_definitions/
  shared/
    accessibility/
    localization/
    validation/

content/
  catalog/
  chapters/
    chapter_01_alphabet/
      chapter.json
      sections/
      letters/
      exercises/
      audio/
      writing_guides/
  schemas/

tests/
  unit/
  integration/
  content_validation/
  accessibility/
  end_to_end/
```

Do not create empty abstractions or folders for hypothetical features.
Introduce modules when there is a real responsibility to isolate.

------------------------------------------------------------------------

## 17. Persistence, offline use, and privacy

### Offline-first behaviour

-   Bundle essential app metadata and the initial alphabet content.
-   Make audio assets downloadable.
-   Store completed lessons and progress locally.
-   Show download state and storage requirements.
-   Verify downloaded files with checksums.
-   Handle interrupted downloads safely.
-   Allow learning without signing in.
-   If synchronization is added later, resolve conflicts explicitly.

### Privacy

-   Keep learner progress local by default.
-   Request microphone permission only when the learner starts
    recording.
-   Explain why microphone access is needed.
-   Do not upload voice recordings without explicit consent.
-   Provide deletion controls for recordings and local learner data.
-   Do not collect location, contacts, or unrelated personal
    information.
-   Make analytics optional and privacy-respecting.
-   Document any third-party SDK and data transfer.

------------------------------------------------------------------------

## 18. Quality assurance and testing

### Linguistic quality tests

-   Every published letter matches the approved inventory.
-   Every glyph renders correctly on supported devices.
-   Every pronunciation recording matches its associated item.
-   Every example is reviewed for the selected Tachelhit variety.
-   Every translation and transliteration aid is reviewed.
-   No exercise has ambiguous or multiple unintended correct answers.

### Software tests

-   Unit tests for review scheduling and mastery rules.
-   Unit tests for exercise evaluation.
-   Repository tests for content loading and validation.
-   Migration tests for progress data.
-   Audio playback and interruption tests.
-   Offline-mode tests.
-   Drawing and touch-input tests.
-   Accessibility checks.
-   End-to-end tests for a complete learner journey.

### Device and rendering tests

Test on:

-   Small and large Android screens if Android is selected.
-   Different system font scales.
-   Devices with and without network access.
-   Devices with different Tifinagh font support.
-   Headphones and speaker playback.
-   Touch and stylus input where supported.

### Acceptance criteria for Chapter 1

Chapter 1 is ready only when:

-   All alphabet entries have passed linguistic review.
-   All required audio assets have been checked.
-   Every letter can be studied using the same lesson template.
-   Recognition, listening, and writing activities work.
-   Review scheduling works and survives app restarts.
-   Progress is saved reliably.
-   Offline learning works for downloaded content.
-   The learner can complete the chapter assessment.
-   Accessibility and device tests have no unresolved critical issues.
-   No placeholder or unverified language content is presented as
    authoritative.

------------------------------------------------------------------------

## 19. Development roadmap

### Phase 0 --- Decisions and source material

-   Confirm target platform(s).
-   Confirm the exact Tifinagh orthographic reference.
-   Confirm the Tachelhit regional variety.
-   Find and document authoritative learning references.
-   Recruit or identify fluent reviewers and native-speaker audio
    contributors.
-   Define the content schema and validation workflow.

**Exit condition:** The project has a verified linguistic specification
and a realistic content-production process.

### Phase 1 --- Product foundation

-   Set up the application shell.
-   Implement navigation and design system.
-   Implement the content catalog and repository boundary.
-   Implement local persistence.
-   Add content validation.
-   Add the first complete sample letter using approved data.

**Exit condition:** A sample letter can be loaded from content data and
displayed without hard-coded linguistic text in the UI.

### Phase 2 --- Alphabet learning experience

-   Build the letter browser.
-   Build the reusable letter lesson.
-   Add audio playback.
-   Add guided tracing and free drawing.
-   Add the first exercise types.
-   Add immediate feedback.

**Exit condition:** A learner can study a small, reviewed set of letters
from beginning to end.

### Phase 3 --- Learning engine

-   Add learning sessions.
-   Add attempt recording.
-   Add skill-specific progress.
-   Add spaced review.
-   Add mixed practice.
-   Add section checks and chapter assessment.

**Exit condition:** Learning progress is reliable, explainable, and
retained after restart.

### Phase 4 --- Complete Chapter 1

-   Add the complete verified alphabet content.
-   Add reviewed recordings and writing guides.
-   Add all planned exercises.
-   Add offline asset management.
-   Complete linguistic and device QA.
-   Run beginner usability tests.

**Exit condition:** Chapter 1 meets the acceptance criteria in Section
18.

### Phase 5 --- Prepare future chapters

-   Review what can be reused.
-   Add only the missing reusable content types and exercise types.
-   Define Chapter 2 content using the same catalog and validation
    process.
-   Test that adding a chapter does not require changes to unrelated
    modules.

**Exit condition:** A new chapter can be added without rewriting the
learning engine.

------------------------------------------------------------------------

## 20. Risks and mitigations

  -----------------------------------------------------------------------
  Risk                                Mitigation
  ----------------------------------- -----------------------------------
  Incorrect or inconsistent Tachelhit Native-speaker review and
  pronunciation                       audio-to-text verification

  Mixing regional varieties           Explicit variety metadata and clear
                                      labels

  Incorrect alphabet inventory        Verify against the selected
                                      official reference

  Poor Tifinagh font rendering        Font coverage tests on real devices

  Boring repetition                   Interleave activity types and use
                                      short challenges

  Gamification distracts from         Tie every reward to a learning
  learning                            objective

  False pronunciation scores          Use recordings and self-comparison
                                      until validated assessment exists

  Hard-coded content blocks future    Versioned, data-driven catalog
  chapters                            

  Over-engineered architecture        Add abstractions only around real
                                      change boundaries

  Progress lost after content updates Stable IDs and explicit migrations

  Large audio downloads               Download-on-demand, compression,
                                      checksums

  Learner feels punished for missed   No progress loss or streak
  days                                penalties
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 21. Product decisions to keep open

These choices should be confirmed before implementation rather than
guessed:

1.  **Platform:** Android only, Android plus web, or cross-platform.
2.  **Primary script:** Tifinagh as the main script, with optional Latin
    and Arabic aids.
3.  **Tachelhit variety:** Exact initial regional pronunciation target.
4.  **Interface languages:** French, Arabic, English, or a combination.
5.  **Audio contributors:** Available native speakers and recording
    permissions.
6.  **Writing assessment:** Guided tracing first; whether later
    automated recognition is justified.
7.  **Account model:** Local-only first, with optional synchronization
    later.

Recommended starting position: build the first release for the platform
the project can test and maintain reliably; use Tifinagh as the primary
script; document one initial Tachelhit variety; and keep the content
schema ready for additional varieties.

------------------------------------------------------------------------

## 22. Definition of success

The first release succeeds when a complete beginner can open the app,
understand what to do, learn a small set of letters, hear and practise
their sounds, trace and write them, remember them in varied exercises,
and return later to review them---without needing a teacher to explain
how the app works.

The technical success criterion is equally important: the next chapter
should be addable through validated content and reusable learning
components, without rebuilding the core application.

**Guiding rule:** Build a reliable language-learning foundation, not a
one-chapter prototype that must be thrown away when the app grows.
