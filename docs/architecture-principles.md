# Architectural Principles of the Argentum Engine

This document explains the core architectural principles behind the Argentum Engine, a Magic: The Gathering
rules engine and online play platform. Each section covers a different part of the application, the key
design decisions made, and the reasoning behind them.

---

## Table of Contents

1. [SDK: The Data Contract Layer](#1-sdk-the-data-contract-layer)
   - [1.1 Data-Driven Card Definitions](#11-data-driven-card-definitions)
   - [1.2 Abstract Syntax Trees for Dynamic Values](#12-abstract-syntax-trees-for-dynamic-values)
   - [1.3 Composable Filtering](#13-composable-filtering)
   - [1.4 Late-Binding Targets and Variables](#14-late-binding-targets-and-variables)
   - [1.5 Atomic Effect Pipelines](#15-atomic-effect-pipelines)
   - [1.6 DSL as Abstraction Layer](#16-dsl-as-abstraction-layer)
2. [Rules Engine: The Functional Core](#2-rules-engine-the-functional-core)
   - [2.1 Pure Functional State Transitions](#21-pure-functional-state-transitions)
   - [2.2 Entity-Component-System (ECS)](#22-entity-component-system-ecs)
   - [2.3 Rule 613: Base State vs. Projected State](#23-rule-613-base-state-vs-projected-state)
   - [2.4 Reentrant Continuations](#24-reentrant-continuations)
   - [2.5 Explicit Event Emission](#25-explicit-event-emission)
   - [2.6 Strategy-Based Registries](#26-strategy-based-registries)
   - [2.7 Replacement Effects](#27-replacement-effects)
   - [2.8 State-Based Actions](#28-state-based-actions)
   - [2.9 Turn Structure and Priority](#29-turn-structure-and-priority)
   - [2.10 Mana and Cost Payment](#210-mana-and-cost-payment)
   - [2.11 Copy Effects](#211-copy-effects)
3. [Game Server: The Orchestration Layer](#3-game-server-the-orchestration-layer)
   - [3.1 Thin Server, Zero Game Logic](#31-thin-server-zero-game-logic)
   - [3.2 State Masking (Fog of War)](#32-state-masking-fog-of-war)
   - [3.3 Anti-Corruption Layer (DTO Transformation)](#33-anti-corruption-layer-dto-transformation)
   - [3.4 Server-Authoritative Legal Actions](#34-server-authoritative-legal-actions)
   - [3.5 Auto-Pass Priority System](#35-auto-pass-priority-system)
   - [3.6 Tournament System](#36-tournament-system)
4. [Web Client: The Dumb Terminal](#4-web-client-the-dumb-terminal)
   - [4.1 No Game Logic in the Client](#41-no-game-logic-in-the-client)
   - [4.2 Server-Driven Interactivity](#42-server-driven-interactivity)
   - [4.3 Zustand Slice Architecture](#43-zustand-slice-architecture)
   - [4.4 Intent Capture, Not Computation](#44-intent-capture-not-computation)
5. [Testing: Multi-Layered Verification](#5-testing-multi-layered-verification)
   - [5.1 The Rules Suite (Engine Layer)](#51-the-rules-suite-engine-layer)
   - [5.2 Scenario Tests (Card Interaction Layer)](#52-scenario-tests-card-interaction-layer)
   - [5.3 End-to-End Tests with Dev Scenario API (Full Stack Layer)](#53-end-to-end-tests-with-dev-scenario-api-full-stack-layer)

---

## 1. SDK: The Data Contract Layer

The `mtg-sdk` module is the shared contract between card content (`mtg-sets`) and execution logic
(`rules-engine`). It defines *what* happens — the engine defines *how*. This separation is the most
important architectural boundary in the system.

### 1.1 Data-Driven Card Definitions

**Principle:** Cards are pure, serializable data structures with zero execution logic.

A card definition like Ancestral Memories contains no `execute()` method, no lambda, no reference to
engine internals:

```kotlin
val AncestralMemories = card("Ancestral Memories") {
    manaCost = "{2}{U}{U}{U}"
    typeLine = "Sorcery"

    spell {
        effect = Patterns.Library.lookAtTopAndKeep(count = 7, keepCount = 2)
    }
}
```

The `effect` field is a `CompositeEffect` — a serializable data tree describing "gather the top 7 cards,
let the player pick 2, move those to hand, move the rest to graveyard." The engine interprets this data
at resolution time.

**Why this matters:**

- **Safe state projection.** The engine needs to calculate what the game "looks like" after applying all
  continuous effects (Rule 613). If card abilities contained executable code, projecting state could
  accidentally trigger side effects. Pure data is safe to inspect.
- **Serialization.** Card definitions can be serialized to JSON, sent over the network for multiplayer,
  stored in databases, or hot-reloaded without recompiling. Lambdas and function references cannot.
- **Testability.** Card scripts are inspectable data — you can write assertions against the structure
  of an effect tree without executing it.
- **Decoupling.** Card authors (in `mtg-sets`) never need to understand engine internals. They compose
  effects from a well-defined vocabulary. Engine developers can refactor execution logic without touching
  any card definition.

### 1.2 Abstract Syntax Trees for Dynamic Values

**Principle:** Numbers are represented as inspectable AST nodes, not integers or lambdas.

Many Magic cards reference dynamic values — Tarmogoyf's power equals the number of card types in all
graveyards, Blaze deals X damage where X is the mana paid. These are modeled as a `DynamicAmount`
sealed hierarchy:

```kotlin
sealed interface DynamicAmount {
    data class Fixed(val amount: Int) : DynamicAmount
    data object XValue : DynamicAmount
    data object CardTypesInAllGraveyards : DynamicAmount
    data class Add(val left: DynamicAmount, val right: DynamicAmount) : DynamicAmount
    data class Subtract(val left: DynamicAmount, val right: DynamicAmount) : DynamicAmount
    data class VariableReference(val variableName: String) : DynamicAmount
    // ... more variants
}
```

A card like Blaze uses `DynamicAmount.XValue` instead of the integer `0`:

```kotlin
effect = DealDamageEffect(DynamicAmount.XValue, target)
```

**Why not just use lambdas like `(GameState) -> Int`?**

- **Serialization.** Lambdas cannot be serialized to JSON or sent over a network. AST nodes can.
- **Inspectability.** The engine can examine *why* a value is what it is. This enables UI text generation
  ("Tarmogoyf's power is equal to the number of card types in all graveyards") and debugging.
- **Lazy evaluation.** The AST is evaluated at the moment the engine needs the value, against the current
  game state. This naturally handles values that change over time without any special caching logic.
- **Composability.** Arithmetic operations like `Add`, `Subtract`, and `Multiply` compose cleanly:
  `DynamicAmount.Add(Fixed(1), AggregateBattlefield(...))` is "1 plus the count of matching permanents."

### 1.3 Composable Filtering

**Principle:** One universal filter type replaces hundreds of specific enum cases.

`GameObjectFilter` combines card, state and controller predicates. A candidate must satisfy all
three groups. If `anyOf` contains alternatives, it must also match at least one complete branch.

```kotlin
data class GameObjectFilter(
    val cardPredicates: List<CardPredicate> = emptyList(),
    val statePredicates: List<StatePredicate> = emptyList(),
    val controllerPredicate: ControllerPredicate? = null,
    val anyOf: List<GameObjectFilter> = emptyList()
)
```

Put restrictions shared by all branches outside the parentheses.

```kotlin
GameObjectFilter.Creature                              // any creature
GameObjectFilter.Creature.withColor(Color.BLACK)       // black creature
GameObjectFilter.Creature.tapped().opponentControls()  // tapped creature opponent controls
GameObjectFilter.Creature.powerAtMost(2)               // creature with power 2 or less
(GameObjectFilter.Artifact or GameObjectFilter.Creature.tapped()).youControl()
```

In the last example you must control the permanent. An untapped artifact qualifies, while a
nonartifact creature must be tapped. The engine's `matchesFilterTree` applies that structure
to live objects, intermediate projections and last-known information. Each caller supplies the
predicate checks for its view of the same candidate. A projection shortcut is valid only when
it represents the entire filter, including exclusions.

**Why this matters:**

- **Combinatorial explosion.** Magic has hundreds of distinct filter combinations across its 20,000+ cards.
  If each were a separate class, the enum would grow unboundedly. Composition reduces N x M specific
  classes to N + M composable predicates.
- **Serialization.** The same `GameObjectFilter` data structure works in card definitions, targeting
  requirements, continuous effect applicability checks, and UI display — all serializable.
- **Reuse.** The same filter predicate logic is used for targeting validation, triggered ability
  conditions, static ability applicability, and forced sacrifice selection.

### 1.4 Late-Binding Targets and Variables

**Principle:** Effects reference targets symbolically, not by concrete entity ID.

When a spell declares "destroy target creature," it doesn't store the creature's entity ID in the effect.
Instead, it uses an `EffectTarget.ContextTarget(0)` — a symbolic reference meaning "the first target
chosen at cast time." Targets are chosen when the spell goes on the stack but *resolved* later when the
effect actually executes.

```kotlin
sealed interface EffectTarget {
    data class ContextTarget(val index: Int) : EffectTarget        // cast-time target by index
    data class BoundVariable(val name: String) : EffectTarget      // cast-time target by name
    data class StoredEntityTarget(val variableName: String) : EffectTarget  // runtime variable
    data object TriggeringEntity : EffectTarget                    // the entity that caused a trigger
    data object Self : EffectTarget                                // the source permanent
    data object Controller : EffectTarget                          // the ability's controller
    // ... more variants
}
```

**The target lifecycle.** To see why symbolic references matter, consider what happens when a player
casts "Doom Blade — destroy target nonblack creature":

```
1. CAST TIME: Player selects a creature (e.g., entity "bear-123")
   → CastSpellHandler validates target against TargetRequirement
   → ChosenTarget.Permanent("bear-123") stored in TargetsComponent on the spell entity
   → Spell goes on the stack

2. ON THE STACK: Opponent gets priority and can respond
   → The spell's effect still says ContextTarget(0), not "bear-123"
   → The chosen target is stored separately on the spell entity, not in the effect

3. RESOLUTION: Both players pass, spell resolves
   → StackResolver retrieves TargetsComponent from the spell entity
   → Re-validates each target against the original requirements (Rule 608.2b)
   → If the creature gained hexproof or left the battlefield: spell fizzles
   → If still legal: builds EffectContext(targets = [ChosenTarget.Permanent("bear-123")])

4. EFFECT EXECUTION: Engine runs the DestroyEffect
   → Effect references EffectTarget.ContextTarget(0)
   → resolveTarget() looks up context.targets[0] → "bear-123"
   → Creature is destroyed
```

The key insight is that `ContextTarget(0)` is never resolved until step 4. The effect definition
doesn't know or care which entity was chosen — it just says "the first target." This separation
enables the engine to recheck legality at step 3 without any special-case code.

**Why this matters:**

- **Target legality rechecking.** Re-validation at resolution is mandatory per Rule 608.2b. Because
  the chosen target (`ChosenTarget`) is stored separately from the effect reference
  (`ContextTarget`), the engine can validate one against the other naturally — the reference is the
  "slot," the chosen target is the "binding."
- **Oblivion Ring pattern.** `StoredEntityTarget("exiledCard")` elegantly handles cards that exile
  something on ETB and return it on LTB. The leaves-the-battlefield trigger references the exact entity
  exiled by the enters-the-battlefield trigger via a named variable stored in the effect scope, without
  needing closures or mutable state.
- **Serialization.** Symbolic references serialize cleanly. A concrete `EntityId` reference would tie
  the effect to a specific game instance.

### 1.5 Atomic Effect Pipelines

**Principle:** Complex zone manipulations are composed from small, reusable primitives — not monolithic
effect classes.

Instead of creating bespoke effect types for every card that manipulates libraries or zones (which would
require `LookAtTop5Put2InHandRestInGraveyardEffect`, `LookAtTop3Put1OnTopRestOnBottomEffect`, etc.),
the engine uses a functional pipeline model:

```
Gather → Select → Move
```

Three atomic primitives compose into nearly any library or zone manipulation:

| Primitive | Purpose |
|-----------|---------|
| **GatherCardsEffect** | Collect cards into a named collection (no zone change) |
| **SelectFromCollectionEffect** | Present a choice to split a collection |
| **MoveCollectionEffect** | Physically move a named collection to a zone |

Named collections act as variables in an `EffectContext`, flowing data between pipeline stages:

```kotlin
// "Look at the top 7, keep 2, rest to graveyard" = Ancestral Memories
CompositeEffect(listOf(
    GatherCardsEffect(source = CardSource.TopOfLibrary(7), storeAs = "looked"),
    SelectFromCollectionEffect(from = "looked", selection = ChooseExactly(2), storeSelected = "kept"),
    MoveCollectionEffect(from = "kept", destination = ToZone(Zone.HAND)),
    MoveCollectionEffect(from = "remainder", destination = ToZone(Zone.GRAVEYARD))
))
```

Higher-level helpers, reached through the single `Patterns` index (`Patterns.Library`,
`Patterns.Hand`, `Patterns.Group`, `Patterns.Exile`, `Patterns.CreatureType`, `Patterns.Mechanic`),
provide common recipes:

```kotlin
Patterns.Library.scry(2)          // Scry 2
Patterns.Library.surveil(2)       // Surveil 2 (like scry but to graveyard)
Patterns.Library.mill(3)          // Mill 3
Patterns.Library.searchLibrary(filter)  // Tutor effect
Patterns.Library.lookAtTopAndKeep(count = 7, keepCount = 2)  // Ancestral Memories
```

**Why not one effect class per card?**

- **Combinatorial reuse.** Hundreds of Magic cards manipulate libraries in slightly different ways. The
  pipeline model lets you express virtually all of them by composing the same three primitives with
  different parameters.
- **Zero new code for new cards.** Adding a card that says "Look at the top 5, put 2 on bottom, rest
  on top" requires zero new effect executors — just a new pipeline composition in the relevant
  pattern object (e.g. `LibraryPatterns`, reached via `Patterns.Library`).
- **Consistent player UX.** All library manipulation flows through the same `SelectFromCollectionEffect`
  executor, which means the UI for choosing cards is consistent across all cards that use this pattern.
- **Testability.** Each primitive is unit-testable in isolation. The pipeline as a whole is tested via
  integration tests.

### 1.6 DSL as Abstraction Layer

**Principle:** A Kotlin type-safe builder DSL sits between card authors and the underlying AST.

Card definitions are written using a DSL (`card { ... }`, `spell { ... }`, `triggeredAbility { ... }`)
rather than constructing raw data classes. The DSL provides:

```kotlin
val Blaze = card("Blaze") {
    manaCost = "{X}{R}"
    typeLine = "Sorcery"
    spell {
        val t = target(Targets.Any)
        effect = DealDamageEffect(DynamicAmount.XValue, t)
    }
}
```

**Why a DSL instead of raw constructors?**

- **Refactoring safety.** The DSL and `Effects` facade act as an API contract. The underlying data
  structures can be refactored (fields renamed, types reorganized) without rewriting card definitions —
  only the DSL mapping layer needs updating.
- **Developer experience.** Writing raw AST structures is verbose and error-prone. The DSL provides
  IDE autocomplete, type checking, and a natural reading order that mirrors the card's oracle text.
- **Facade pattern.** The `Effects` object exposes factory methods (`Effects.DealDamage()`,
  `Effects.Destroy()`, `Effects.DrawCards()`) that hide the concrete data class constructors. Card
  authors never need to know which package an effect lives in.

---

## 2. Rules Engine: The Functional Core

The `rules-engine` module is a pure Kotlin library with zero framework dependencies (no Spring, no I/O).
It models Magic: The Gathering's rules as a deterministic state machine operating on immutable data.

### 2.1 Pure Functional State Transitions

**Principle:** The engine is a pure function: `(GameState, GameAction) -> ExecutionResult`.

Every operation in the engine takes an immutable `GameState` and a `GameAction`, and returns an
`ExecutionResult` containing a new `GameState` plus a list of `GameEvent`s. Nothing is mutated.
The `ActionProcessor` is the entry point:

```kotlin
class ActionProcessor {
    fun process(state: GameState, action: GameAction): ProcessedAction
}

data class ProcessedAction(
    val result: ExecutionResult,
    val undoPolicy: UndoCheckpointAction = UndoCheckpointAction.CLEAR
)
```

`ProcessedAction` pairs the core result with an undo checkpoint policy — the engine computes
the policy based on game rules, and the server follows it mechanically. `ExecutionResult` itself
records which of the three possible outcomes an action had, as a sealed type callers `when` over:

```kotlin
data class ExecutionResult(
    val state: GameState,
    val events: List<GameEvent> = emptyList(),
    val outcome: Outcome = Outcome.Done
)

sealed interface Outcome {
    data object Done : Outcome
    data class Paused(val decision: PendingDecision) : Outcome
    data class Rejected(val reason: Rejection) : Outcome   // IllegalAction | ExecutionFailed
}
```

A pause is not a failure, and a rejection says whose fault it is. `IllegalAction` means validation
refused the action (a stale or wrong client request). `ExecutionFailed` means the action passed
validation and then failed partway, which points at a validator gap or an engine bug.

The `Paused` case is central to how the engine handles player input mid-resolution — when a
spell requires a choice (e.g., "search your library for a card"), the engine doesn't block. It returns a
paused result with a `PendingDecision` describing what input is needed and a `ContinuationFrame` on the
state's continuation stack describing how to resume (see [Section 2.4](#24-reentrant-continuations)).

`GameState` is a Kotlin `data class` containing the complete game state: all entities and their
components, zone contents, stack, turn information, pending decisions, floating effects, and the
continuation stack:

```kotlin
data class GameState(
    val entities: Map<EntityId, ComponentContainer> = emptyMap(),
    val zones: Map<ZoneKey, List<EntityId>> = emptyMap(),
    val stack: List<EntityId> = emptyList(),
    val activePlayerId: EntityId? = null,
    val phase: Phase = Phase.BEGINNING,
    val step: Step = Step.UNTAP,
    val floatingEffects: List<ActiveFloatingEffect> = emptyList(),
    val continuationStack: List<ContinuationFrame> = emptyList(),
    // ... more fields
)
```

State updates return new instances:

```kotlin
fun withEntity(id: EntityId, container: ComponentContainer): GameState =
    copy(entities = entities + (id to container))
```

**Why immutability?**

- **No corruption during resolution.** Magic spells can trigger abilities that trigger more abilities,
  all within a single resolution step. Mutable state would risk mid-resolution corruption where a
  triggered ability sees a half-updated game state.
- **Trivial networking.** The server can send the raw `GameState` (or a diff) to clients. There's no
  hidden mutable state that could desynchronize.
- **Time travel.** Undo/redo is trivial — just keep an array of previous states. AI simulation via
  Monte Carlo Tree Search works by branching from any state without cloning.
- **Debugging.** Any bug can be reproduced by replaying the action sequence against the initial state.
  No hidden mutation means deterministic replay.

Determinism is what lets a whole game be *stored* as its inputs (`CompactReplay` — kilobytes instead
of a frame-by-frame archive). Note the limit, though: it is determinism across *runs of the same
engine*, not across time. Cards are data this pure function folds through, so editing a card changes
what an old input stream re-simulates to. Stored replays therefore pin the card definitions they ran
on and carry position checkpoints, with an archived frame stream as the last resort — see
[data-contracts.md](data-contracts.md) → *Compact replays*.

#### Reproducible routing identity

`GameState.newRoutingId()` allocates game-local correlation tokens for player questions,
delayed triggers, and combat bands. Fresh questions allocate through `suspendForDecision`. Its serialized `nextRoutingId` counter is
independent of entity allocation and gameplay RNG. Every caller must carry the returned state
forward before allocating another token or executing a nested effect. Restoring the same snapshot
and repeating the same actions reproduces those tokens, including their linked references.
Tokens are opaque to consumers: their spelling is neither a game identifier nor an action's
semantic identity, and separate games or divergent simulation branches can reuse the same token.

Live request freshness belongs to `GameSession`, separately from engine correlation identity.
Browser-facing decision IDs include a session epoch that rotates on successful undo; the server
validates that epoch before rebinding a response to its engine ID. Undo restores the exact engine
checkpoint, and replay records only canonical engine actions. Repeated delivery or reconnect to
the same session preserves an outstanding live ID; a recovered session issues a fresh epoch.
In-process AI receives engine IDs so its response simulations still address the raw snapshot,
plus the live epoch captured with that update. Its asynchronous callback returns that epoch;
the server atomically validates it before execution. An obsolete callback is discarded without
fallback actions or rejection accounting.

Current-format snapshots may retain opaque UUID or clock-based tokens. An omitted routing
counter defaults to zero; this default does not provide compatibility with older suspension storage. Historical action logs may still need decision-ID rebinding; replay should use
its recorded engine version. This routing guarantee does not remove other sources of identity
variation, such as process-global IDs for dynamically constructed abilities.

### 2.2 Entity-Component-System (ECS)

**Principle:** Every game object is an `EntityId` with behavioral traits attached via components.

Instead of an OOP class hierarchy (`class Creature : Permanent : Card`), every card, token, player,
spell, and ability is just an `EntityId` (a `value class` wrapping a UUID string). An entity's behavior is determined entirely
by which components are attached to it:

```kotlin
data class ComponentContainer(
    internal val components: Map<String, Component> = emptyMap()
) {
    inline fun <reified T : Component> get(): T?
    inline fun <reified T : Component> has(): Boolean
    inline fun <reified T : Component> with(component: T): ComponentContainer  // returns new
    inline fun <reified T : Component> without(): ComponentContainer           // returns new
}
```

Components are pure data bags — no methods, no logic:

```kotlin
data object TappedComponent : Component       // binary flag: tapped or not
data class ControllerComponent(val playerId: EntityId) : Component
data class LifeTotalComponent(val life: Int) : Component
data class CardComponent(
    val name: String,
    val typeLine: TypeLine,
    val baseStats: BaseStats?,
    val baseKeywords: Set<Keyword>,
    // ...
) : Component
```

**What does a creature look like?** A vanilla 2/2 creature (Grizzly Bears) on the battlefield is
just an `EntityId` with these components attached:

```
EntityId("bears-abc123") → ComponentContainer {
    CardComponent        → name="Grizzly Bears", manaCost={1}{G}, typeLine=Creature—Bear,
                           baseStats=2/2, baseKeywords=[], colors=[GREEN]
    OwnerComponent       → playerId="player-1"       (immutable — who owns the card)
    ControllerComponent  → playerId="player-1"       (mutable — who controls it now)
    SummoningSicknessComponent                        (tag — removed on controller's next turn)
}
```

That's it — four components. When the creature takes damage, a `DamageComponent(3)` is added. When
it taps to attack, `TappedComponent` and `AttackingComponent` are added. When it's enchanted,
the aura entity gets an `AttachedToComponent(targetId="bears-abc123")`. Each state change adds or
removes a component, building up the entity's identity dynamically.

When the creature dies (moves to graveyard), `stripBattlefieldComponents()` removes all transient
state — `ControllerComponent`, `TappedComponent`, `SummoningSicknessComponent`, `DamageComponent`,
combat state, attachments — leaving only the immutable identity (`CardComponent`, `OwnerComponent`).

**Why ECS instead of class inheritance?**

- **Shape-shifting.** Magic cards constantly alter their fundamental nature. A Land can become a Creature
  (via animation effects), lose all abilities, gain Flying, then turn face-down. An OOP hierarchy
  like `class Land : Permanent` would collapse when a Land needs creature stats. ECS handles this by
  simply adding `PowerToughnessComponent` — no reclassification needed.
- **Clean zone transitions.** When a creature dies, `stripBattlefieldComponents()` removes the
  relevant components in one call. An OOP object would need explicit reset logic for each field.
- **Uniform entity handling.** Players, cards, tokens, emblems, and abilities are all entities. The
  engine doesn't need separate systems for "player operations" vs. "card operations" — it just queries
  and modifies components.
- **Immutability.** `ComponentContainer` operations return new instances. This composes cleanly with
  the immutable `GameState` — modifying a component means creating a new container, which means
  creating a new entity map, which means creating a new `GameState`.

Because a card entity is a slot rather than an identity, a simulation caller can swap the definition
occupying a hidden hand or library slot without disturbing the entity id, its zone position, or any
reference pointing at it — that is what `HiddenSlotRewrite` (`rules-engine/hidden`) does, and what
lets the AI reason about hypothetical opponent hands. It derives the safe set from what
`CardEntityFactory` would build for the card currently there, so a slot carrying anything else —
last-known battlefield information, a reveal someone has been shown — is refused rather than
transplanted. Its one in-flight-pin answer is the conservative superset of every typed `EntityId` in
live stack objects, pending decisions, and continuation frames; an incomplete in-flight graph
traversal pins all candidates. Those three carriers are the whole scope: `GameState` also holds
lists that name a hand or library entity outside any in-flight execution — `grantedKeywordAbilities`,
`mayPlayPermissions`, `lastCardDrawnThisTurnByPlayer` — and rewriting such a slot still leaves that
entry pointing at a different card. Closing that means extending the analysis, not assuming it
already covers them. `HiddenWorldMaterializer` is the all-or-nothing caller (`docs/ai/architecture.md`
covers the sampling one).

#### Rules object identity across zones

`EntityId` is the stable card/entity slot. `ObjectRef(entityId, generation)` identifies one rules
object occupying that slot. `GameState.objectIdentities` stores its generation and logical zone
outside the ECS component container; battlefield/stack component cleanup cannot strip it. The
allocator is independent of timestamps used to order continuous effects. `objectRef` and
`isCurrentObject` are constant-time queries and never infer history from current characteristics.

Every real destination insertion goes through `addToZone`, positional `insertIntoZone`, or
`pushToStack`. They allocate the first visit, then a new generation on a zone change, including
exile-to-exile. Removing from a zone list or popping the stack preserves the logical origin until
the actual destination is committed: a popped spell is still its original stack object while it
resolves. Shared battlefield/controller buckets denote one zone; private owner-specific zones do
not. Library ordering, control changes, phasing, transformation, component replacement and hidden
world reconstruction preserve the object. Deletion removes its identity without resetting the
allocator, so recreating an entity ID cannot revive an old reference.

A resolving nonpermanent spell stays physically on the stack while its effects execute, including
nested serialized decisions. `FinishResolvingSpellContinuation` captures the original stack object
and performs the shared cleanup exactly once after those effects finish. It removes that specific
spell, preserving any other spells cast during resolution above it, and then applies the ordinary
resolution destination rules. The finalizer checks the original reference directly: if an effect
already moved the spell, it cannot move a later visit of that card. This finalization identity is
separate from the effect context's permission to follow its own moves. Triggers detected between
nested choices are deferred beneath this finalizer, even when the finalizer is unchanged by the
latest response. Their placement and target choices happen after the spell leaves the stack.

A resolving triggered or activated ability follows the same lifecycle (CR 608.2n): it stays on the
stack, below anything its effect puts there, until its effect and every nested decision finish. When
the effect itself starts a subgame without pausing first, the ability stays on the stack while the
subgame is played out and finishes once the main game resumes, as a spell does; the
resolution-control window, though, already ends as the subgame starts. A subgame started after the
resolution paused is not yet supported, for spells and abilities alike: the frames drained after the
answer don't stop at the pending subgame, so the object finishes before the subgame is played.
`FinishResolvingAbilityContinuation` captures the ability object and its resolved events
(`AbilityResolvedEvent`, plus `SagaChapterResolvedEvent` for a Saga chapter); it removes the ability
and reports those events exactly once, inline when nothing paused and as an automatic frame after
the last answer otherwise. Like the spell finalizer it acts only on the captured object while it is
still on the stack: an ability that left mid-resolution didn't resolve and reports nothing. When a
player leaves the game while a resolution waits on their answer, the frames needing the answer are
dropped but both finalizers and the resolution-control end frame still run, so a surviving player's
ability or nonpermanent spell finishes once instead of resolving again. A permanent spell paused
while it enters has no finish frame and is no longer on the stack, so that path can't finish it;
this is a known gap.

Insertion is a movement/creation operation, not a reconstruction API. An already-present destination
member is idempotent; insertion while still present in its origin is rejected. Pure permutations
use `reorderZone`. Fresh constructor fixtures and legacy JSON without identity fields initialize
current zone members once through constructor defaults. Copies preserve recorded identity data;
copy-based imports call `initializeObjectIdentities` explicitly, as do session persistence and dev
injection boundaries. This migration establishes current visits only: it cannot recover the origin
of an ability or continuation saved before references were recorded. Consumers must not pretend
such history was recovered by resolving the entity's latest visit.

`ZoneChangeEvent.oldObject` and `.newObject` are captured at the actual movement before later effects
can move the entity again. `ZoneTransitionService` returns individual `ZoneTransitionOutcome` values
with requested/actual destination and `PRIMARY`, `REPLACEMENT_ADDITIONAL`, or `DURATION_RETURN`
attribution. A replacement's extra move or a duration's return cannot stand in for the requested move. Prevented moves and
same-zone reordering produce no transition outcome. Last-known characteristics remain separate from
actionable references: invalidating a live object does not erase the event's last-known information.
These fields are internal engine data; client event mapping continues to expose the existing game
log shape.

A meld departure emits the host's ordinary zone event and the partner's card-arrival event, marked
`meldedPermanent` with the departed host's object reference. `isBattlefieldDeparture` excludes that
additional arrival from permanent death/leave detection. Both movement outcomes share the departed
object and identify separate destination objects. Resolution movement permissions preserve that
one-to-many relationship, including across serialized continuations; zone-return durations record
both destination visits independently. Card-arrival trackers read each front face, while death
trackers read the one departed permanent.


Graveyards store cards oldest first. `GraveyardOrdering` finishes each atomic effect, SBA pass,
or action-cost batch: it preserves earlier cards and asks each owner to order simultaneous arrivals,
in APNAP order. `GraveyardOrderContinuation` holds the move events and pipeline outputs until all
owners answer; only then are events published and the next instruction or SBA pass resumed.
Direct graveyard moves in a group loop defer this finish until the group is complete. Reordering
uses `reorderZone`, so object identities stay intact, and emits `GraveyardOrderedEvent`.
`GameConfig.preserveGraveyardOrder` is fixed at setup and recorded in replay setup. New games
use owner choices; deterministic fixtures and legacy replays retain insertion order without
questions. This setting never inspects hidden deck contents. An Aura whose valid host dies in
an SBA pass leaves in the following pass, putting it above the host rather than in the same batch.

Zone moves with a source-departure duration store `ZoneReturn` records in `GameState.zoneReturns`.
Each record identifies the source's battlefield visit, the moved object's destination visit, and its
previous zone. `ZoneReturnService` consumes expired records inside the zone-transition pipeline,
before the next instruction can execute, and also after a player's objects leave the game. These
returns emit ordinary movement events without creating a stack object. Phasing keeps the source's
identity; a blink ends the duration. The record survives removal of the source's abilities and cannot
retrieve a later incarnation of the moved card.

Triggered abilities detected before state-based actions carry their origin references into
`StateBasedActionChecker` as a transient `pendingTriggerSources` set. This lets a zero-defense Siege
remain while an ability from that exact object awaits the stack. If an SBA pauses for a decision,
the existing deferred-trigger continuation preserves those references; the battle check also reads
pending target/mode/consent frames and stacked triggered abilities. A later visit of the same card
receives no reprieve from an old origin, and removing or declining the last pending ability leaves
no persistent protection. Other state-based checks ignore this context.

Persistent source-object histories (`GameState.sourceObjectRecords`) associate named lists of public battlefield object references with the originating source object. Each reference carries its visit generation, so blinking either the source or a recorded object creates a distinct identity. Histories remain available after the source leaves or ceases to exist: delayed triggers carry their original `ObjectReferenceEnvironment.origin`, rather than reading bookkeeping from the current entity. Reads exclude objects that have left, ceased to exist, or phased out. Recording emits `SourceObjectsRecordedEvent`; it is internal bookkeeping and produces no separate client event or decision. Histories are retained for the game because future delayed triggers may still read them; they hold no hidden-zone information.

### 2.3 Rule 613: Base State vs. Projected State

**Principle:** The engine explicitly separates stored state from derived state.

Magic's Comprehensive Rules require that continuous effects (Giant Growth's +3/+3, Humility removing
all abilities, Blood Moon turning lands into Mountains) be applied in a specific layer order without
permanently modifying the underlying card. The engine solves this with two distinct state views:

- **Base State** (`GameState.entities`): The physical card data — text printed on the card, counters
  placed on it, which zone it's in. Never modified by continuous effects.
- **Projected State** (`GameState.projectedState`): The game-visible state after applying all continuous
  effects in Rule 613 layer order. Calculated lazily and cached per immutable `GameState` instance.

The `StateProjector` applies effects in order:

```
Layer 1: Copy effects
Layer 2: Control-changing effects
Layer 3: Text-changing effects
Layer 4: Type-changing effects
Layer 5: Color-changing effects
Layer 6: Ability-adding/removing effects
Layer 7: Power/toughness (sublayers a-e)
```

Within each layer, effects are sorted by **dependency** using trial application (Rule 613.8): the engine
checks whether applying effect A changes the outcome of effect B, establishing ordering constraints
before falling back to timestamp ordering.

**Why not just mutate the card's stats?**

- **Reversibility.** When Giant Growth's duration expires at end of turn, the engine doesn't need to
  "undo" +3/+3. It simply removes the floating effect. The next projection recalculates from base
  state and the creature returns to its printed stats.
- **Layer interactions.** If Humility (removes all abilities, sets P/T to 1/1) and a +1/+1 counter
  are both on a creature, the answer depends on layer ordering and timestamps. Mutating stats would
  make this impossible to resolve correctly. Recalculating from base state ensures accuracy.
- **Inspection.** The engine (and UI) can show both "what the card says" and "what the game sees" —
  useful for debugging and player understanding.

#### Effect-created player actions

`GameState.playerActionPermissions` stores repeatable special actions granted to a player by an
already-resolved effect. Each permission retains that resolution's targets, values, and object
references; a permanent leaving and returning cannot inherit an old permission's captured target.
`TakePlayerAction` pays through the shared cost service and executes immediately. These actions
never become stack objects or activated abilities. Legal-action enumeration exposes them at their
specified timing, including mana-production permissions inside a suspended payment window.
End-of-turn permissions expire with the cleanup turn-based actions. Spell and ability mana-payment
continuations preserve their announced total costs, reserved cost sources, and mana-spending
context while the player produces mana.

### 2.4 Reentrant Continuations

**Principle:** One serializable suspension owns a question and the operation that consumes its answer.

An effect supplies its rules-specific question factory and answer data to
`GameState.suspendForDecision`. This operation allocates the routing ID, associates the question
with the answer, installs the suspension, and emits `DecisionRequestedEvent`. The factory runs
immediately; it is not retained in state.

```kotlin
sealed interface ContinuationFrame
sealed interface AutomaticContinuation : ContinuationFrame
sealed interface AnswerContinuation

data class Suspension(
    val question: PendingDecision,
    val answer: AnswerContinuation,
) : ContinuationFrame
```

`GameState.pendingDecision` is derived from the top suspension. An answer payload cannot be
pushed independently, and automatic work such as `EffectProgram` carries no routing ID:
its position under a suspension supplies its relationship. `ContinuationHandler.resume` checks
the response against that suspension's question, pops the pair, and dispatches its answer payload.

#### Effect programs

An effect tree runs as an `EffectProgram`: a copy of the root `Effect`, an origin label, a cursor
into the root, and the `EffectContext` the node at the cursor runs in. `EffectProgramInterpreter`
walks `CompositeEffect` sequences itself, so a nested composite is a position in its root rather
than a frame of its own; every other node is a leaf it runs through the executor registry. Before
every leaf, the last one included, the interpreter pushes the program beneath it with the cursor
**at that leaf**: the cursor always names the node in progress, not the next one. If the leaf
pauses, the frame waits beneath the leaf's own frames. Resumers hand the leaf's outputs to "the
frame beneath" (`exposeCollectionsToNextFrame`), which merges them into a program frame with
`mergeOutputs`, the same merge `foldResult` applies to a step that finished synchronously. Once the leaf's frames drain, the automatic resumer advances past the cursor and
carries on. A failed leaf is skipped, or abandons the rest of its composite when that composite has
`stopOnError`.

**Pausing never changes the outcome.** The cursor is a zipper: each step holds what its open node
needs to finish exactly as a run that never paused would. A composite's step stores its entry
context as an exact delta from its parent's entry: the values the siblings before it stored, the
snapshots and object-move permits they appended, and the depth step. The root's step stores what
the program was entered with. On resume, each entry is rebuilt from those deltas and the frame's
current context.

```kotlin
data class EffectProgram(
    val root: Effect,               // always a copy, so resuming needs only the frame
    val origin: ProgramOrigin?,     // a label; null only for converted frames, which publish the old way
    val cursor: ProgramCursor,      // List<CursorStep>
    val effectContext: EffectContext,
) : AutomaticContinuation

sealed interface CursorStep {
    data object Start : CursorStep                                   // not started
    data class Child(val index: Int, val delta: EntryDelta) : CursorStep    // open composite at child index
}
data class EntryDelta(val outputs: PipelineOutputs, val depth: Int)  // entry = parent entry ⊕ delta
```

Leaving a composite goes through one function on both paths. The parent gets the composite's entry
context, folded with what the composite stored: new pipeline keys, appended snapshots, the
object-move permits the composite gained (from its leaves' events, or handed to the frame while it
was paused), and an authorisation of the events of this run. A value that shadows an outer key stays
inside. `stopOnError` is read
from the composite in the root. An abandoned composite stores no values, but it still hands on the
permits it gained, and a failed leaf's moves are authorised into the context: the moves happened,
so they stay followable whether or not a pause came between.

**The invariant the deltas rest on.** Inside a program a context only ever grows: pipeline values
are added or replaced by merges, snapshot and permit lists are only appended to, and no step
removes anything. That is what makes `PipelineOutputs.between(parent, child)` an exact delta and
lets a paused cursor rebuild every entry. A new node kind or merge that shrinks a context (drops a
key, filters a list) breaks resumption silently; it must instead open a scope whose exit restores
the parent. The interpreter checks the other half of the contract at run time: the frame it pops
after a leaf must be the one it pushed beneath that leaf, so an executor that leaves a frame behind
fails the program instead of eating another frame. A finished program publishes the same outputs, computed against
the root step's entry, whether it returns them synchronously to its caller or, after a pause,
hands them to the frame beneath. Those outputs are a `PipelineOutputs`: every pipeline kind, the
snapshots and the permits, merged by one function, `mergeOutputs`. Programs and gates pass the
whole of it: `foldResult` for a step that finished, a finished program publishing to the frame
beneath, and the gate resumer forwarding a branch's result (with the permits its events authorise,
as `foldResult` would). A resumer that runs a tree or a step to completion hands the frame beneath
all of that step's outputs (`EffectResult.stateWithOutputsHandedOn`), the same thing the inner
program would have published had something in it paused. A leaf resumer answering a question hands
over what the answer produces (a selection's collections, a draw-up-to count). A step that finishes
without pausing returns its values in its result; a value it writes into "the frame beneath"
instead is taken from the program's frame when the interpreter pops it. String lists have one producer, a
creature-type choice writing into the program frame beneath it. Programs carry them out of scopes
like any other kind. `ForEachCapturedController` runs each controller's sub-effects as a program
and returns their outputs, so its paused and unpaused paths agree. `DoAction` still has two return
conventions until it moves into the interpreter. Each nested composite runs one resolution depth deeper, as the
registry's recursion made it before programs existed. Twin tests (`EffectProgramPauseTwinTest`)
run each shape with and without the selection pause and require the same game.

**Origins, and how to read the cursor.** `Resolving(stackObject)` means the root is that resolving
spell's or ability's own effect, and the cursor is an absolute path into it. `AbilityResolver` and
`NonPermanentSpellResolver` set it through `EffectContext.programOrigin`. `BuiltBy(step, parent)`
means another step started the root, and the cursor is a local path into that root. Such a step
may be a leaf that hasn't moved into the interpreter yet (a gate or a loop running its subtree), an
executor queueing effects it built (secret-choice branches, a token batch's finisher), or an engine
path that runs a card's tree outside a stack resolution: a mana ability, a permanent's entry
(`OnEnterRun`), a replacement effect, a special action, turning a permanent face up. One root is synthetic: a multi-player life gain that
a replacement pauses queues its remaining per-player gains as a program over all of them, with
the cursor at the gain in progress. The registry
hands every leaf call the label `BuiltBy(<the leaf's step>, <caller's origin>)`, so a program the
leaf starts or queues takes that label as it is. Step names come from one helper, the SDK serial
name or else the class name. A queued program's root is `CompositeEffect(effects)` with the cursor
at `Start`. Gates, loops and other control nodes are still leaves; the pilot plan in
[`plans/derived-continuations.md`](plans/derived-continuations.md) moves them into the interpreter
one at a time, as new `CursorStep` kinds.

Creating a question and propagating a pause are separate operations.
`ExecutionResult.propagatePause` carries an already installed suspension through enclosing
execution without allocating or emitting another request. Mana-ability execution temporarily
moves the complete payment suspension into an automatic reopen frame; restoration refreshes
its menu while preserving the original identity and answer.

Snapshots saved while the rest of a composite was an `EffectContinuation` ("run these next")
still load: `LegacyEffectContinuationLift` converts each to an `EffectProgram` over
`CompositeEffect(remainingEffects)` (`stopOnError = false`, as the old runner behaved), with no
origin and the cursor at `Start`, so the remaining effects run from the first in the frame's context.

Snapshots store the structural representation. `LegacyGameStateSerializer` reads the previous
format by pairing the active question with its matching top answer and saved mana questions with
their lower answer frames. It preserves intervening automatic work, counters, and gameplay state;
malformed associations fail explicitly. The translated state then passes through the current-format
`GameStateSerializer` rejection check. Writes contain only the current representation.

Automatic work no longer consumes a routing ID, so a given line of play allocates fewer of them
than it did before this change. `rules-engine/src/test/resources/suspension-traces/` holds captured
executions from the previous engine as regression evidence; comparing against them rebinds later
recorded responses while keeping their player and choice payloads.

**Why serializable continuations instead of coroutines or blocked threads?**

- **Server scalability.** No threads are blocked waiting for network I/O. The server can serialize
  the paused state, spin down the game session, and restore it when the player responds — even on a
  different server instance.
- **Nested resolution.** Magic allows abilities to trigger during spell resolution (e.g., paying a
  cost triggers an ability that also requires decisions). The continuation *stack* naturally handles
  this nesting — each new decision pushes a frame, and resolution proceeds LIFO.
- **Persistence.** Because `ContinuationFrame` is `@Serializable`, the entire paused game state can
  be saved to disk and resumed later — enabling server restarts without losing game state.
- **Deterministic replay.** The continuation stack is part of `GameState`. A replay log of actions
  deterministically reproduces the exact sequence of decisions and resumptions.

### Resolution control lifetime

After target and intervening-condition checks succeed, each stack resolution pushes
`EndResolutionControlContinuation` below its effect, casting and finishing frames. It captures the original `ObjectRef`, so a paused permanent entry can finish its
choices after the card changes zones. `GameState.resolutionControls` binds player input authority to
that frame, not to priority or the stable card id. Synchronous completion and the automatic resumer
remove the same window; countering an awaiting object removes its inactive grants. Ordinary `actorFor`
seams provide the server and client views. No priority window or trigger detection is added here.

### 2.5 Explicit Event Emission

**Principle:** Every state mutation emits an explicit, typed event.

When the engine deals damage, draws a card, or changes zones, it produces a `GameEvent`:

```kotlin
@Serializable
sealed interface GameEvent

data class ZoneChangeEvent(
    val entityId: EntityId,
    val entityName: String,
    val fromZone: Zone?,
    val toZone: Zone,
    val ownerId: EntityId
) : GameEvent

data class DamageDealtEvent(
    val sourceId: EntityId?,
    val targetId: EntityId,
    val amount: Int,
    val isCombatDamage: Boolean,
    val sourceName: String? = null,
) : GameEvent

data class LifeChangedEvent(
    val playerId: EntityId,
    val oldLife: Int,
    val newLife: Int,
    val reason: LifeChangeReason
) : GameEvent

// ... many more
```

The `TriggerDetector` observes these events to determine which triggered abilities fire:

```kotlin
class TriggerDetector {
    fun detectTriggers(state: GameState, events: List<GameEvent>): List<PendingTrigger>
}
```

**Detection happens in exactly one place: the settle boundary.** Handlers, resumers and executors
only emit events. After every accepted action, `ActionProcessor` runs `Settler.settle`, which is the
only caller of event-based detection. It detects triggers from the action's events (plus phase/step
and delayed triggers for a step the action began) and parks them in `GameState.pendingTriggers`,
the triggered abilities waiting to be put on the stack (CR 603.3). If the action ended on a
question, they wait there. Otherwise the boundary performs state-based actions, queues the triggers
those cause, and puts the whole queue on the stack in APNAP order, repeating until nothing is left
(CR 117.5, 704.3). A trigger is detected once no matter how many handlers its events pass through,
so there is no "already processed" flag to thread, and no path has its own copy of the loop.

**Why explicit events instead of polling or observer patterns?**

- **Decoupling.** The `CombatManager` dealing damage doesn't need to know about "Enrage" abilities.
  It emits `DamageDealtEvent`; the `TriggerDetector` independently determines that this fires an
  Enrage trigger. New triggered abilities never require changes to the code that produces events.
- **Simultaneous damage.** Magic requires combat damage to happen simultaneously, and creatures that
  die in the same batch can still see each other's death triggers (Rule 603.10 "look back in time").
  Batched event emission enables this — events are collected during combat damage, then triggers are
  detected from the complete batch.
- **Client animation.** Events are forwarded to the client for animation (damage numbers, card draws,
  zone transitions). Explicit typed events give the client enough information to animate without
  needing to diff entire game states.
- **Game log.** The event stream is a complete, structured game log that can be replayed, analyzed,
  or displayed to spectators.

**Co-locate the mutation and its event in a single "atom."** The weakness of "every mutation emits
an event" is that *emitting* is a separate statement from *mutating*, so it's easy to forget — and
a forgotten event is a silent bug: the state is right but no trigger or animation ever fires. The
engine has lost tap events exactly this way more than once (station creatures and the
declare-attackers loop both shipped a `with(TappedComponent)` whose paired `TappedEvent` was missing,
so "whenever this becomes tapped" triggers never saw the tap). The fix is structural, not vigilance:
for any state change that is observable — gaining life, tapping, untapping, putting on counters —
funnel **every** call site through one small helper that performs the mutation *and* returns the
event, so the two cannot drift apart:

```kotlin
// The "tap atom": the only place a battlefield permanent becomes tapped. Returns the event so the
// caller folds it into its result; returns `null` for a non-transition (already tapped — CR 603.2f).
fun tap(state: GameState, entityId: EntityId): Pair<GameState, TappedEvent?>

// Its untap mirror, which also applies the stun-counter replacement (CR 122.1d).
fun untapOrConsumeStun(state: GameState, entityId: EntityId, projected: ProjectedState? = null)
    : Pair<GameState, List<GameEvent>>

// Life changes go through DamageUtils.gainLife / loseLife the same way.
fun gainLife(state: GameState, playerId: EntityId, amount: Int, ...): Pair<GameState, LifeChangedEvent?>
```

Two properties make these *atoms* rather than mere helpers: they own the **transition guard** (a
no-op emits no event, so triggers never fire on a non-transition — CR 603.2f) and they own any
**replacement** that reshapes the change (a stun counter replacing an untap). Both are rules that
every call site would otherwise have to remember independently. When you add a new observable
mutation, build the atom first and route all sites through it; where the corpus must not bypass it,
back it with a source-scanning hygiene test (e.g. `TapEventEnforcementTest` bans raw
`with(TappedComponent)` / `without<TappedComponent>()` outside a small allowlist of legitimate
enters-tapped / cleanup sites, the same way `FacadeBoundaryTest` bans raw effect construction in
cards). The atom makes the event impossible to forget; the test makes the bypass impossible to add.

**Last-known information is one frozen value, not scattered scalars (CR 113.7a / 603.10 / 608.2h).**
A dies/leaves trigger or a cost that has already moved its permanent resolves *after* that permanent
is gone, so it must read the object "as it last existed on the battlefield." Rather than spray a
parallel family of `lastKnown*` scalars across every event and context that might need one, the
engine captures a single immutable [`EntitySnapshot`](../rules-engine/src/main/kotlin/com/wingedsheep/engine/state/components/stack/EntitySnapshot.kt)
at the instant the permanent leaves (power, toughness, counters, keywords, type line, controller,
combat pairings, token-ness, damage taken, …). `ZoneChangeEvent.lastKnown` carries it for
death/leave triggers; cost-time references (sacrificed / tapped / chosen permanents, a
self-sacrificing source) carry lists of the same type. `EntitySnapshot` and the live, projection-
backed `LiveEntityView` both implement one `EntityView` interface, so a read site asks for one view
of an entity — live if it is still on the battlefield, otherwise its snapshot — and reads the same
accessors either way. Whether a given reference falls back to its snapshot once the permanent has
left is a declared property, not ad-hoc per-call logic: `lkiPolicyFor(reference)` is an exhaustive
`when` over `EffectTarget.SingleEntity` returning `LIVE_THEN_LKI` or `LIVE_ONLY`, so a new reference
variant is a compile error until its last-known behavior is classified — and filtered enumeration
(Gather/ForEach) is deliberately `LIVE_ONLY`: a permanent that has left simply is not in the set.
This is the *value-read* rule. `EffectTarget` is also what effects *act* on, and every reference
resolves through one mapping (`TargetResolutionUtils`) entered two ways: `resolveEntity` for value
reads, which then apply the policy above, and `resolveTarget` for actions, which instead refuse an
object that has changed zones since the ability captured it (CR 400.7) — the source (`Self`), the
triggering object, or the object a `ForEach` loop is visiting (`IterationEntity`).

Battlefield entry events carry an internal `simultaneousEntryGroup` when a shared mover places several
cards in one instruction; token-creation executors stamp the same boundary for multiple tokens.
The group is an opaque game-local routing token, shared by those arrivals
and distinct from any later instruction. Token groups are allocated before execution and ride the
existing pipeline context through replacement decisions and remaining-copy continuations; an
as-enters answer retains the group on its eventual entry event. Trigger detection uses it to let a source entering alongside
other permanents observe them and bind its new battlefield object, without treating the concatenated
events of a whole composite resolution as one simultaneous entry. Single-card moves need no group.

### 2.6 Strategy-Based Registries

**Principle:** Action handling and effect execution are fully decoupled from the core engine loop.

The `ActionProcessor` doesn't contain a giant `when` statement over all possible actions. Instead, it
delegates to an `ActionHandlerRegistry` where each action type has a registered handler:

```kotlin
private val registry = ActionHandlerRegistry().apply {
    registerModule(PriorityModule(context))
    registerModule(LandModule(context))
    registerModule(CombatModule(context))
    registerModule(SpellModule(context))
    registerModule(DecisionModule(context))
    // ...
}
```

Similarly, `EffectExecutorRegistry` maps each `Effect` type to its executor, and
`LegalActionEnumerator` delegates to per-category `ActionEnumerator` implementations to discover
legal actions. Adding a new mechanic means creating a new `EffectExecutor` and `ActionEnumerator`
and registering them — no changes to `ActionProcessor` or `LegalActionEnumerator`.

**Why registries instead of a monolithic processor?**

- **Open/closed principle.** New action types and effect types can be added without modifying existing
  code. The core engine loop is closed for modification but open for extension.
- **Testability.** Individual handlers and executors can be tested in isolation. Mock executors can be
  injected during tests to verify pipeline behavior without loading the entire card database.
- **Modularity.** Related handlers are grouped into modules (`CombatModule`, `SpellModule`). Each
  module is self-contained and can be understood independently.

### 2.7 Replacement Effects

Intrinsic graveyard replacements also enter the shared processor. Dredge uses a
card-zone identity and checks the affected player's current graveyard before each
individual draw. The source's immutable effect recipe is prepared once by the
card factory; non-draw events return before scanning a graveyard.

**Principle:** Replacement effects modify game actions *before* they produce events, without using
the stack.

Unlike triggered abilities (which fire *after* an event and go on the stack), replacement effects
intercept an action as it occurs and change its outcome. Doubling Season doubles the number of tokens
created; Rest in Peace redirects cards going to the graveyard to exile instead.

These are modeled in the SDK as a `ReplacementEffect` sealed interface. Each replacement declares an
`appliesTo` pattern — an `EventPattern` filter that describes *which* game actions it intercepts.
`EventPattern` is the SDK-level pattern-matching type (compositional filters over event types,
recipients, and sources); it is deliberately distinct from the engine's runtime `GameEvent`
instances. The SDK defines *what* to match; the engine checks these patterns against actual game
actions at execution time:

```kotlin
sealed interface ReplacementEffect {
    val description: String
    val appliesTo: EventPattern  // Pattern describing which actions to intercept
    val restrictions: List<Condition> get() = emptyList()  // Extra gating conditions (default: unrestricted)
}

// Doubling Season: double token creation
data class MultiplyTokenCreation(
    override val appliesTo: EventPattern = EventPattern.TokenCreationEvent()
) : ReplacementEffect

// Hardened Scales: add extra +1/+1 counters
data class ModifyCounterPlacement(
    val modifier: Int,
    override val appliesTo: EventPattern = EventPattern.CounterPlacementEvent(
        counterType = CounterType.PLUS_ONE_PLUS_ONE,
        recipient = Recipient.CreatureYouControl
    )
) : ReplacementEffect

// Rest in Peace: redirect graveyard to exile
data class RedirectZoneChange(
    val newDestination: Zone,
    override val appliesTo: EventPattern = EventPattern.ZoneChangeEvent(to = Zone.GRAVEYARD)
) : ReplacementEffect
```

The engine checks for applicable replacement effects at specific interception points — zone changes,
damage assignment, token creation, counter placement, draw, life gain, and discard. Because
replacement effects are data (not callbacks), the engine can inspect which replacements apply, handle
ordering when multiple replacement effects compete (the affected player chooses per Rule 616.1), and
serialize the state even when a replacement choice is pending.

Damage uses a shared transaction boundary, `DamageReplacementChain`, for combat and spell/ability
instructions. It proposes a complete simultaneous batch, applies one replacement at a time, and
rechecks all remaining candidates. Competing effects ask the affected player through the ordinary
option decision. A pending answer stores a serializable choice sequence and the original instruction;
replaying it never commits partial damage, shield consumption or replacement results. The complete
transaction returns final damage instances, replacement events and aggregated prevention life gain
for the ordinary damage-marking code. Damage-to-counter and damage-to-mill results are deferred until
all surviving damage has been marked, so their future counters and graveyards do not change another
instance's replacement choices. Chosen face-up replacements are the exception: they reveal the object
before the next question, with a small original-entity journal preventing repeated turn-up events
and preserving the announced damage amount on replay. An instance with no candidates is only
provisionally complete: a later reveal requeues it with its applied identities intact, so newly visible
global replacements see the whole surviving event. Candidates are cached until a replacement changes
the event or resource state; ordinary damage with no candidates skips cross-instance choice scans.
Peer instances are inspected lazily only when a finite shield needs a shared-resource label.
Redirection retains applied identities. A departed source carries its object reference and frozen
`EntitySnapshot` through replay, replacement matching, protection and final damage application;
a later incarnation of the same entity cannot supply its controller, colors or damage keywords.
When simultaneous sources share a finite resource or competing noncommuting replacements, the
player can choose which source to modify next. Finite shields, counter-based prevention and limited
redirection share an exact-total allocation sequence: bounded number decisions divide the resource
across eligible incoming sources before any other replacement runs. Their remaining capacities are
reserved once across the whole event, including across pauses. Whole-event replacements retain a
separate batch scope: unbounded continuous redirection moves all eligible sources together, and
counter-removal prevention removes the aggregate counters and queues its rider once per recipient.
Each transformed source retains its own already-applied identities, so a multiplier used before the
batch redirect cannot apply again afterward. The replacement text determines this event granularity
(CR 700.1), rather than the number of internal damage instances.

Life-gain replacements that execute effects use the existing replacement-result queue. A life-gain instruction drains its result before the next instruction;
combat drains results at the settle boundary before state-based actions. The queue isolates later
results on an automatic continuation while a result asks questions. A replacement-chain boundary
keeps already-applied identities in scope across nested draws and suspended effects, then restores
the parent chain. It prevents a replacement-generated gain from invoking the same replacement again
without suppressing later independent gains.

**Why model replacement effects as declarative patterns?**

- **No stack interaction.** Replacement effects modify actions in-place — they don't use the stack and
  can't be responded to. Modeling them as patterns that the engine checks at specific interception
  points mirrors the rules naturally.
- **Composability.** The `appliesTo` field uses the same `EventPattern` pattern system as trigger
  conditions. A replacement effect that applies to "damage dealt to creatures you control" reuses
  the same predicate composition as a trigger that fires on the same event — `Recipient`,
  `GameObjectFilter` (for the source), and `DamageType` are shared between both systems.

**Ordering multiple replacement effects (Rule 616.1).** When multiple replacement effects would apply
to the same event, the `ReplacementEffectProcessor` implements the full CR 616.1 pipeline as a
domain-agnostic central dispatcher. It is designed as the single entry point for all
replacement-effect resolution across every domain — draw, damage, life-gain, token-creation,
zone-change. **Only the draw domain is migrated onto it today**; the others still run through their
own dispatchers and will move over one domain at a time.

The pipeline follows Rule 616.1a–e priority grouping:

```kotlin
enum class ReplacementPriorityGroup {
    SELF_REPLACEMENT,  // CR 616.1a → 614.15 — an effect of a resolving spell/ability that replaces that same spell/ability's own effect (e.g. "If a spell was countered this way, exile it instead...")
    CONTROL_CHANGE,    // CR 616.1b — control-changing effects
    COPY,              // CR 616.1c — copy effects
    TRANSFORM,         // CR 616.1d — replacements that cause entering with back face up
    ANY                // CR 616.1e — all others, player chooses freely
}
```

The processor:
1. **Gathers** all active replacement effects from four sources — battlefield permanents with a
   `ReplacementEffectSourceComponent`, floating effects carrying a replacement modification (the
   Words cycle shields), `GameState.grantedReplacementEffects`, and entities with a
   `SelfZoneRedirectComponent` — filtering by `EventPattern` match.
2. **Filters out** effects already applied in the current chain (CR 614.5), tracked via
   `GameState.activeReplacementChain` — a set of `ReplacementEffectIdentity` values stamped
   onto state as replacements are consumed, preventing infinite loops.
3. **Separates optional** replacement effects (those with `optional = true`, e.g. "you may
   draw a card instead") — these present a yes/no prompt before entering the mandatory pipeline.
4. **Groups by priority** and auto-applies single-effect groups. When multiple effects in the
   same group compete, the player chooses via a `ChooseOptionDecision` continuation
   (`ReplacementChoiceContinuation`).
5. **Recurses** after each application (CR 616.1f) — applying one replacement may change the
   event in a way that makes a new replacement eligible.

**Duration.NextUse (consumable shields).** The SDK provides a general-purpose
`Duration.NextUse(sourceDescription)` primitive for "consume on next use then expire" effects.
A floating effect with this duration is removed after its replacement effect is applied, or at
end of turn if never used. The Words cycle cards (Words of War, Words of Wind, etc.) use this mechanism.
An activated ability creates a `Duration.NextUse` floating
shield that replaces the next draw with a stored effect. Activation-time variables (`{X}` value,
targets, named targets) are captured in `SerializableModification.ReplaceDrawWith` and
replayed when the shield is consumed.

**Why a central processor instead of per-category dispatchers?**
- **Uniform Rule 616 semantics.** Every replacement, regardless of domain, follows the same
  priority-groups-and-choice flow. Adding a new domain (e.g., damage replacement) requires only
  a new `PendingGameEvent` subtype implementing `matches` / `applyReplacement` — no new ordering code.
- **CR 614.5 loop prevention.** The `activeReplacementChain` is maintained in one place and
  automatically merged across nested executions, so a replacement that would re-trigger itself
  (e.g., a `ModifyDrawAmount` on an already-modified event) is correctly skipped.
- **Composable with continuations.** Player choice between competing replacements pauses the
  pipeline and saves a `ReplacementChoiceContinuation`, which the `ReplacementContinuationResumer`
  pops when the decision arrives — no per-card bespoke dispatchers for each choice point.

**Optional zone-change replacements: rewind and replay.** "If this permanent would be put into a
graveyard, you may put it on top of its owner's library instead" (Pulmonic Sliver) is answered as the
event would happen — and a permanent leaves the battlefield from dozens of places (a resolving spell,
a sacrifice paid as a cost, a state-based action, combat damage), none of which can stop half-way
through a zone change. Because an action is a pure function of the state it starts from, randomness
included, the `ActionProcessor` doesn't pause the mover: a run that meets an unanswered optional
replacement reads it as declined and finishes, the processor throws that run away, asks the question
on the state the action started from (stacked above any question that state was already waiting on),
and replays the action with the answer recorded in `GameState.replacementChoices`. Each new question
costs one more rewind; the replay that meets none is the action's real result, and the players never
see a discarded run. `engine/replacement/OptionalReplacements` holds the protocol.

### 2.8 State-Based Actions

**Principle:** The engine continuously enforces game invariants via automatic state-based actions.

Magic's Rule 704 defines state-based actions (SBAs) — conditions that the game checks and enforces
automatically whenever a player would receive priority. These aren't player actions; they're
invariants the game maintains. The `StateBasedActionChecker` implements this as a loop that runs
until no more SBAs apply:

```kotlin
class StateBasedActionChecker {
    fun checkAndApply(state: GameState): ExecutionResult {
        var currentState = state
        val allEvents = mutableListOf<GameEvent>()  // local accumulator — purely internal

        var actionsApplied: Boolean
        do {
            val result = checkOnce(currentState)
            actionsApplied = result.events.isNotEmpty()
            currentState = result.newState
            allEvents.addAll(result.events)
        } while (actionsApplied)

        return ExecutionResult.success(currentState, allEvents)
    }
}
```

Note the `mutableListOf` — this is local mutation within a pure function. The function takes an
immutable `GameState`, uses mutable locals to accumulate results across loop iterations, and returns
a new immutable `ExecutionResult`. No external state is modified. This is a common Kotlin idiom where
a `fold` would be less readable due to the loop-until-stable-state pattern.

Each pass checks the following rules (among others):

- **704.5a** — Player with 0 or less life loses
- **704.5b** — Player with 10+ poison counters loses
- **704.5f** — Creature with 0 or less toughness goes to graveyard
- **704.5g** — Creature with lethal damage goes to graveyard
- **704.5i** — Planeswalker with 0 loyalty goes to graveyard
- **704.5j** — Legend rule (two legendary permanents with same name)
- **704.5m** — +1/+1 and -1/-1 counters on the same permanent annihilate
- **704.5n** — Unattached auras go to graveyard
- **704.5s** — Tokens in non-battlefield zones cease to exist

**Why a repeating loop?**

SBAs can trigger more SBAs. For example, destroying an aura (because the enchanted creature died
from lethal damage) might leave a different creature with 0 toughness if the aura was granting
toughness. The loop continues until the game reaches a stable state. Events emitted during SBA
processing feed into trigger detection afterward, ensuring death triggers and similar abilities
fire correctly.

**Safety limits — never hang, never overflow.** Magic has cards that drive *exponential or
unbounded* growth: doubling tokens (Doubling Season + a token maker), doubling counters, "twice the
number of X" dynamic amounts, and self-perpetuating effect loops. Left unguarded these either
exhaust memory (tokens are one ECS entity each, so a doubler stack allocates 2^N entities) or
silently overflow `Int` (doubling a near-billion counter wraps *negative*, corrupting state). No
real game ever needs the huge number — per the tournament rules a mandatory loop is a draw and an
optional one resolves by a named finite count — so the engine **clamps aggressively** rather than
materializing it. The backstops, all tuned far above any legitimate card so real play is never
affected, live in [`GameLimits`](../rules-engine/src/main/kotlin/com/wingedsheep/engine/core/GameLimits.kt):

- **Saturating arithmetic** (`addClamped` / `subClamped` / `mulClamped`, `MAX_QUANTITY = 1e9`) backs
  `CountersComponent.withAdded` and `DynamicAmount` `Add`/`Subtract`/`Multiply`, so counter and
  amount math clamps instead of wrapping.
- **Per-effect token cap** (`MAX_TOKENS_PER_EFFECT`, via `cappedTokenCount`) bounds the entities any
  one token-creation effect materializes — applied *after* doublers, *before* the allocation loop.
- **Resolution-depth guard** (`MAX_RESOLUTION_DEPTH`, carried on the immutable
  `EffectContext.resolutionDepth` and enforced at the `EffectExecutorRegistry` chokepoint) aborts a
  runaway effect-execution loop (e.g. a `RepeatWhileEffect` whose condition never goes false) before
  the JVM call stack overflows. `RepeatDynamicTimesEffect` additionally clamps its body count
  (`MAX_REPEAT_ITERATIONS`) since it materializes one body per iteration.

Each cap `System.err`-logs when it actually bites (mirroring the SBA loop's 104.4b draw bail-out)
so a degenerate card/combo stays debuggable. These are backstops, not game rules.

### 2.9 Turn Structure and Priority

**Principle:** The turn is a state machine of phases and steps, with priority as the mechanism that
gates all player interaction.

Magic's turn structure is modeled as two enums — `Phase` (5 values) and `Step` (13 values) — with
the `TurnManager` driving progression:

```
Beginning Phase:    UNTAP → UPKEEP → DRAW
Precombat Main:     PRECOMBAT_MAIN
Combat Phase:       BEGIN_COMBAT → DECLARE_ATTACKERS → DECLARE_BLOCKERS
                    → FIRST_STRIKE_COMBAT_DAMAGE → COMBAT_DAMAGE → END_COMBAT
Postcombat Main:    POSTCOMBAT_MAIN
Ending Phase:       END → CLEANUP
```

Each step has a `hasPriority` property. Most steps grant priority; UNTAP and CLEANUP do not (the
engine auto-advances past them). Steps that don't grant priority execute their actions (untap all
permanents, discard to hand size) and immediately advance to the next step.

**Optional triggered effects.** A "you may" gate stays on the triggered stack object. Targets
are announced before it enters the stack, even when a remembered answer will decline the effect.
The existing gated executor asks consent (or applies the player's remembered answer) only when
that instance resolves, after target validation. Simultaneous identical optional triggers retain
separate targets, priority windows and resolution choices; no put-on-stack consent batch removes
those choices. The server/client use the ordinary target decision followed by a resolution yes/no.

Choosing a mandatory target never answers the consent question, even when the effect is a single
"you may tap target permanent". Targets are public before the response window; the controller can
choose whether to act only after responses resolve. A target requirement with "up to" still permits
zero targets independently of any consent gate.

**Priority and the "both players pass" rule.** `GameState` tracks priority with two fields:

```kotlin
val priorityPlayerId: EntityId? = null           // who currently holds priority
val priorityPassedBy: Set<EntityId> = emptySet() // players who passed this round
```

When a player passes priority, the engine adds them to `priorityPassedBy` and checks
`allPlayersPassed()`. Two outcomes are possible:

1. **Stack is non-empty:** The top item resolves and the handler names who receives priority
   next. The settle boundary then runs state-based actions and puts waiting triggers on the stack,
   and that player receives priority with `priorityPassedBy` reset.
2. **Stack is empty:** The `TurnManager` advances to the next step. `priorityPassedBy` is cleared,
   step-specific actions execute (draw a card, deal combat damage, etc.), and priority goes to the
   active player.

If not all players have passed, priority moves to the next player in turn order. This naturally
implements Rule 117.3b — the game only advances when all players pass in succession without anyone
taking an action.

**Step-specific auto-actions.** The `TurnManager.advanceStep()` method handles each step's built-in
behavior:

- **UNTAP:** Untap all permanents, remove summoning sickness. No priority — recursively advances.
- **DRAW:** Draw a card, check draw replacement effects, then run state-based actions.
- **DECLARE_ATTACKERS:** Always happens, with priority (CR 508.2). With no creature able to attack,
  the empty declaration is made as the turn-based action instead of asking the active player.
- **DECLARE_BLOCKERS / COMBAT_DAMAGE:** Skipped when no creature is attacking (CR 508.8).
- **COMBAT_DAMAGE:** Apply all combat damage simultaneously, then run state-based actions.
- **CLEANUP:** Discard to hand size, remove damage, expire end-of-turn effects. Normally no
  priority — but if SBAs or triggers occur during cleanup, a new cleanup step begins with priority.

**Trigger detection at step boundaries.** When an action begins a new step, the settle boundary
runs three rounds of trigger detection: standard event-based triggers (from events emitted during
advancement), delayed triggers (scheduled for specific future steps, e.g., Astral Slide's "return at
end of turn"), and phase/step triggers (permanents with "at the beginning of your upkeep" abilities).
All detected triggers are placed via `TriggerProcessor`, which may pause for targeting decisions
using the continuation system. That holds whether the step began from a priority pass or from the
answer to a question: a turn-based action that stops for a choice (an untap choice, the discard to
hand size) parks the rest of its turn beneath that choice (`AdvanceStepContinuation`,
`FinishUntapStepContinuation`), so the answer carries the game on into the next step.

**Why model priority as a passed-by set?**

- **Multiplayer-ready.** The `priorityPassedBy` set scales naturally to 3+ player games. The game
  advances only when all players in `turnOrder` have passed, not just two.
- **Reset semantics.** Any player action (casting a spell, activating an ability) clears the set via
  `withPriority()`, forcing all players to pass again — exactly matching Rule 117.3b.
- **No hidden state.** Priority is fully captured in the immutable `GameState`. The server can
  serialize a paused game mid-priority-round and resume it later without losing track of who has
  passed.

### 2.10 Mana and Cost Payment

**Principle:** Costs are a three-tier system — declaration (SDK), validation (solver), and execution
(handler) — with smart automatic payment.

Mana is one of Magic's most complex subsystems. The engine handles it through three cooperating
layers:

**Tier 1: Cost Declaration (SDK).** The SDK defines three separate cost hierarchies for different
contexts:

| Cost Type | Context | Examples |
|-----------|---------|----------|
| `ManaCost` | Spell casting | `{2}{B}{R}`, `{X}{G}`, `{G/U}` (hybrid), `{W/P}` (Phyrexian) |
| `AbilityCost` | Activated abilities | `Tap`, `Sacrifice(filter)`, `PayLife(3)`, `Mana(cost)`, `Composite(...)` |
| `AdditionalCost` | Extra spell costs | `SacrificePermanent(filter)`, `DiscardCards(count)`, `ExileCards(...)` |

`ManaCost` parses string notation into a list of `ManaSymbol` variants — `Colored(color)`,
`Generic(amount)`, `Hybrid(color1, color2)`, `Phyrexian(color)`, `X`, and `Colorless`. This
structured representation enables the solver to reason about payment options without string parsing.

**Optional life-funded cost modifiers.** `ModifySpellCost.optionalLifePayment` rides the existing
additional-cost pipeline. A cast records each elected projected static instance in
`CastSpell.optionalCostPayments`; validation checks the actual spell face, source and life budget.
Enumeration uses an immutable `CostCalculator` carrying the same declarations, with the mana solver
reserving their life budget. Identical instances are offered by count rather than by permutation.
The totaller applies the discount after additional mana costs, and a mana-action continuation retains
both its mana total and its non-mana obligations if the granting source departs during payment.

**Tier 2: Mana Solving (Engine).** The `ManaSolver` determines whether a player *can* pay a cost
and *which sources to tap*. This is a constraint satisfaction problem, not a simple subtraction:

```kotlin
class ManaSolver {
    fun canPay(state: GameState, playerId: EntityId, cost: ManaCost, xValue: Int?): Boolean
    fun solve(state: GameState, playerId: EntityId, cost: ManaCost, xValue: Int?): ManaSolution?
}
```

The solver's algorithm:

1. **Inventory available sources.** Find all untapped mana-producing permanents the player controls
   (using projected state — a land animated into a creature with summoning sickness can't tap).
2. **Pay colored costs first.** Colored symbols have no flexibility — `{B}` requires black mana.
   The solver taps the least-flexible source that produces the needed color.
3. **Pay generic costs last.** Generic mana (`{2}`) can use any source. The solver preserves
   flexibility by tapping in priority order:

```
Basic lands (priority 0-1) → Single-color nonbasics (2) → Dual lands (3)
→ Tri lands (4) → Utility lands (+10) → Pain lands (+15) → Creatures (+20)
```

This priority system preserves strategic value — creatures that could attack, utility lands with
activated abilities, and pain lands that cost life are tapped last. A source counts as a pain
land however it hurts its controller: a life payment, damage or life loss in the mana ability itself
(read through a condition as the board stands now, so Tomb of Urami is free to tap while you control an
Ogre), or its own "whenever this becomes tapped" trigger (City of Brass).

4. **Consider hand requirements.** The solver analyzes the player's hand to avoid tapping sources
   needed for future casts. If you have a red spell and a blue spell in hand with one Mountain and
   one Island, the solver won't tap the Island to pay for the red spell's generic cost.

**Scoped mana-source restrictions.** `WithManaAbilitySources` bounds an activated-mana-ability
source filter to a nested instruction. Its automatic continuation captures the affected player and
resolution context, survives payment suspensions, and disappears before outer work resumes. Nested
filters intersect. The shared activation predicate protects direct actions and menus; the solver also
filters cached, snow and bonus-affordability paths. Matching reads projected source characteristics,
not the objects consumed by activation costs. Existing floating mana and triggered mana abilities
remain separate from activation eligibility. Pipeline output propagation crosses this transparent
scope frame without discarding collections or payment metadata.

**Spending identities.** `WithManaSpendingObligations` is the foundation for per-activation
contribution policies. It converts only an activated ability's own output into exact mana entries,
before triggered tap bonuses; one consumed entry discharges its activation identity in every
nested scope. Existing floating mana is never retroactively tagged. Complete floating payments
use a minimum-cost matching of exact unit buckets to fixed and X pips. A first-unit reward per
activation maximizes distinct contributions; residual paths reassign flexible pips to reserve snow
or a color needed by X. Unrestricted snow/plain units use separate capacity buckets rather than
expanding a large pool into individual nodes. Repeated mono-hybrid symbols enumerate count splits,
with equal contribution coverage preferring the smaller payment. Ordinary untagged payments keep
their existing fast path. The immutable scope frames and entries serialize together, and empty identity fields are omitted
from older replay shapes. The engine service graph supplies a bounded execution-backed planner
for scoped final-spell affordability and automatic/explicit payment. It searches immutable results
from the existing activation handler, re-enumerates projected legal mana abilities after each prefix,
and proves exact contribution coverage before publishing any state or event. Deterministic tap
chains pay intermediate costs from the pool and settle feeder identities; fixed triggered tap bonuses
keep separate provenance. The final spell allocator consumes the chosen production state and settles
all scopes. Explicit source selections exclude other sources throughout the chain. Search pays each
cost against the current prefix: tap, self-sacrifice, positive fixed life or mana payments and named
fixed self-counter removal compose without a separate cost simulation. Finite public cost choices
also use real handler execution: fixed/variable battlefield sacrifices, fixed other-permanent taps,
tap-X, mana-X, and named self-counter X. Existing number and public object-selection questions branch
through their registered resumers; action-carried choices use the handler's normal validation.
Fixed and X public graveyard exile costs reuse the same selection dispatch. Their real payment
validates filters, owner/single-graveyard constraints and announced X; later prefixes see the cards
already exiled. A shared action selection cannot represent multiple exile atoms, so the planner
reports that shape as unsupported. Nested graveyard costs also remain unsupported while the
activation choice extractors inspect only immediate composite children. Hidden-zone exile remains
outside the proof boundary.
Cost objects follow projected control rather than owner-keyed zones, including stolen permanents;
source-relative tap filters retain the cost's source through query and payment. Choice previews are
advisory when they lack that context; the real action remains authoritative.
Distinct subsets are lazy, and even rejected responses/activations consume the shared budget so
invalid name/type/measure combinations cannot cause unbounded enumeration. Repeated activations share
the actual life, counters and pool, and receive distinct contribution identities. Sacrificed output
retains last-known provenance. It accepts mana-only effect trees and explores their finite
production pauses using the ordinary decision validators and continuation resumers. The existing
node budget includes each color or split-number answer, not just activation prefixes. A bounded
continuation drain finishes the entire activation and triggered tap bonuses while preserving
enclosing scopes and caller work below the activation's continuation floor. The caller suspension
and priority are restored after a complete production proof; partial production and failed branch
events never publish. Search admits at most 256 states and returns a complete execution, an
exhaustive impossibility proof, or explicit uncertainty. It records omitted eligible work and
unsupported execution boundaries; merely reaching the budget does not invalidate a completed
last node or a terminal impossibility proof. Any successful branch wins over uncertain alternatives.
Boolean affordability accepts only a complete proof, while payment errors distinguish unknown
feasibility from impossibility without publishing speculative state or events. No replay, event, decision
or client contract is added. Standalone
solvers and intermediate-ability affordability retain the independent fixed-output proof. Face-down
boards retain a uniform source-proof boundary because legacy enumeration inspects hidden printed
statics; complete floating payments still work. Hidden-zone/distributed-counter cost choices and
other unsupported mana-ability execution shapes remain explicit uncertainty. Announced fixed-price
forced-cast payment windows now validate each accepted manual activation/answer prefix at the public
action boundary. The planner finishes paused production above the payment-restoration frame before
proving future contribution coverage; speculative future work is discarded. Impossible or uncertain
prefixes reject with the original input state, costs, question and no events. This lets the player
retry a failed source or color without a serialized checkpoint or reverse events. Payment-menu
confirmation reuses the exact cast allocator instead of legacy menu floating. Unscoped payments and
scopes without a forced cast are unaffected. Captured X-color/Phyrexian choices, reachable mandatory
mana windows, other casting-cost resources and the remaining proof boundaries still need completion before a printed card uses
the foundation.

**Tier 3: Cost Execution (Engine).** The `CostHandler` physically pays costs — tapping permanents,
deducting from the mana pool, sacrificing creatures, discarding cards, paying life. The `ManaPool`
data class is immutable:

```kotlin
data class ManaPool(
    val white: Int = 0, val blue: Int = 0, val black: Int = 0,
    val red: Int = 0, val green: Int = 0, val colorless: Int = 0
) {
    fun canPay(cost: ManaCost): Boolean
    fun pay(cost: ManaCost): ManaPool?  // returns new pool, or null if can't pay
}
```

**Cost reductions and increases.** Before payment, the `CostCalculator` applies all active
modifiers — static abilities that reduce costs (Goblin Electromancer's "instant and sorcery spells
cost {1} less"), affinity ("costs {1} less for each artifact you control"), and cost increases
(Thalia's "noncreature spells cost {1} more"). Colored requirements are never reduced below their
base amount — a `{1}{R}{R}` spell reduced by {2} still costs `{R}{R}`.

**Alternative payments.** Some costs bypass mana entirely — Delve exiles cards from the graveyard
instead of paying generic mana, Convoke taps creatures, and Force of Will can be cast by exiling a
blue card and paying 1 life. The `AlternativePaymentHandler` processes these before the mana solver
runs, reducing the remaining cost that must be paid with mana.

**Mana-payment windows (CR 605.3a).** Casting a spell is not the only time a player owes mana.
Ward, "you may pay {B}", an attack tax, a draw replacement, "sacrifice this unless you pay {2}",
a morph's turn-face-up cost — each stops the game and raises a `SelectManaSourcesDecision` asking
one player for mana. Costs that ask a yes/no question first ("counter unless you pay", pay-or-suffer,
anything through `CostPaymentService`) raise the window as a *second* step, and only when the
player's floating mana doesn't already cover the cost — there is nothing to choose when it does. CR 605.3a says a mana ability may be
activated "whenever a rule or effect asks for a mana payment", so while that decision is open the
paying player holds no priority but *may* still activate mana abilities. `ManaPaymentWindow` is the
single definition of that state; both `ActivateAbilityHandler.validate` (the engine's authority
check) and `GameSession.getLegalActions` (what the server offers the client) read it, and nothing
else is unlocked — non-mana abilities and spells stay blocked.

This matters because the decision's pre-computed `availableSources` menu is deliberately narrow:
`findAvailableManaSources` only models `{T}`-shaped abilities, so Ashnod's Altar ("Sacrifice a
creature: Add {C}{C}") and anything with a discard/Forage sub-cost has no entry in it. The window is
the general escape hatch. Mana produced this way goes to the pool, the decision is re-raised
refreshed (a source tapped by hand drops out of the menu), and every payment resumer already spends
floating mana before tapping anything — so the player simply confirms. A mana ability that needs a
decision of its own (choosing a color) nests above a `ReopenManaPaymentDecisionContinuation`, which
restores the window once it resolves.

Because the window is where the payment actually happens, it is also the only place that may tap
anything: once it closes, the payer's picks are spent as-is. No resumer falls back to the auto-tap
solver for a shortfall, which would silently overrule what they chose.

**Affordability vs. auto-tappability.** These payments gate the *prompt itself* on `canPay`: ward
counters the spell, and a "you may pay" trigger is skipped, without asking when the solver sees no
way to pay. So `canPay` must know about mana the solver would never auto-tap. It does, via four
"extras" helpers that contribute production on top of `solve()`: `TapPermanents` (Birchlore
Rangers), tap+`SacrificeSelf` (Treasure), composite tap+`TapPermanents` (Springleaf Drum), and
`calculateExplicitActivationBonusMana` for cost shapes `findAvailableManaSources` doesn't model at
all. They are affordability-only — auto-pay must never silently sacrifice or discard, so the player
activates these themselves, at priority or inside the payment window. Each helper owns a disjoint
set of cost shapes; `ExplicitActivationManaSourcesTest` pins that partition so the same source can't
be counted twice.

**Why three tiers instead of a single "pay cost" function?**

- **Legal action computation.** The server must determine whether each spell in a player's hand is
  castable *without actually paying*. The solver's `canPay()` method answers this question cheaply.
- **Separation of validation from execution.** The solver determines *if* and *how* to pay; the
  handler *executes* the payment. This prevents partial payment corruption — if a cost can't be
  fully paid, no state changes occur.
- **Auto-pay UX.** Players rarely want to manually choose which lands to tap. The solver's priority
  system produces Arena-quality automatic payment. Manual tapping is available as an opt-in
  `PaymentStrategy.Explicit` for edge cases.

Scoped per-activation spending uses a serialized `ScopedManaProductionContinuation` beneath the
ability's entire effect tree. Fixed siblings, number splits and repeated color decisions all finish
before the boundary computes the pool delta and tags one activation identity. The snapshot preserves
preexisting pool entries and the producing source's projected type/snow metadata. Dampening sees the
whole production, including restricted entries, and separate triggered tap bonuses run only after
tagging. Non-tapping and zero-output activations do not fire tap bonuses. This accounting boundary
does not prove that future activations can pay a forced card play; forward planning and recovery remain
separate work.

#### Attack-declaration cost choices

Attack declaration validates the proposed group, taps non-vigilant attackers, collects enlist
choices, and then pays attack costs before marking the declaration as attacking. Choices use the
existing battlefield card selector. No player receives priority between these stages.

A tax question carries only the component changes made by declaration taps, tagged with a routing
ID. The settler tags their queued triggers with the same ID. Cancelling restores those component
changes on their original objects and removes only those triggers; independent mana actions remain.
The checkpoint never retains another game state or hidden hands/libraries, so it cannot pin the
entire hidden world during AI determinization. `AttackDeclarationCancelledEvent` reports rollback
without emitting false untap triggers. Enlist uses the tap atom and separate enlist/linked-trigger events.

Enlist instances are read from projection. The engine's `Modification.GrantStaticAbility` retains
point-of-use static abilities in a list through layer-six ordering, including copied token text.
Ability removal clears this list; a later resolved grant restores only its own instance. Printed
instances remain dependent on their source's abilities, while resolved grants are independent.

### 2.11 Copy Effects

**Principle:** Copy effects resolve at entry time by replacing the base `CardComponent`, making
the copied identity the starting point for all subsequent layers.

Clone effects are notoriously tricky in MTG engines because they interact with every layer of the
continuous effect system. The engine handles them with an elegant design: copy is a *replacement
effect* that fires before the permanent enters the battlefield, replacing its `CardComponent`
wholesale. By the time the entity exists on the battlefield, it already *is* the copied creature
as far as base state is concerned.

**SDK modeling.** Clone is declared as a replacement effect on the card definition:

```kotlin
val Clone = card("Clone") {
    manaCost = "{3}{U}"
    typeLine = "Creature — Shapeshifter"
    stats(0, 0)

    replacementEffect(
        ReplacementEffect.EntersAsCopy(optional = true)
    )
}
```

`EntersAsCopy` intercepts the zone change to the battlefield. When the engine detects this
replacement effect during spell resolution, it pauses and presents a `SelectCardsDecision` listing
all creatures on the battlefield.

**Engine resolution.** The flow uses the continuation system:

1. **Detection.** During spell resolution, `StackResolver` checks the card's replacement effects
   for `EntersAsCopy`. If found and valid targets exist, it creates a `SelectCardsDecision`.
2. **Pause.** A `CloneEntersContinuation` is pushed onto the continuation stack, capturing the
   spell's entity ID and all resolution context.
3. **Player choice.** The player selects a creature (or declines if the effect is optional).
4. **Component replacement.** On resumption, the `ModalAndCloneContinuationResumer` replaces the
   spell's `CardComponent` with a copy of the target creature's `CardComponent`. A
   `CopyOfComponent` is attached to track the original identity:

```kotlin
data class CopyOfComponent(
    val originalCardDefinitionId: String,   // "Clone"
    val copiedCardDefinitionId: String      // "Elvish Warrior"
) : Component
```

5. **Battlefield entry.** The permanent enters the battlefield with the copied stats, types,
   keywords, and abilities as its base state.

Triggered abilities capture their complete SDK rules text when detected. Target and distribution continuations carry that snapshot onto the stack; `EffectContext.forTriggeredAbility` keeps it through resolution choices. `CopyExceptions.retainResolvingTriggeredAbility` appends the snapshot to the copy’s intrinsic triggered abilities, so later copies inherit it and repeated self-copies add separate instances. Source changes cannot rewrite an ability already on the stack.

Face-down sources use a synthetic `CardComponent` containing only their public copiable values,
including disguise/cloak ward costs. A copied ward cost travels with the card component, so a
face-up copy has ward without inheriting face-down status or hidden rules text. Token copies of
face-down double-faced permanents store public snapshots of both faces on `DoubleFacedComponent`;
transforming those tokens reads the snapshots rather than the hidden card definitions.

Flip identities store the alternative copiable half on `CardComponent.flipSide`. Copy exceptions
modify both halves. `FlippedComponent` tracks independent status and the current upright snapshot;
`withCopyIdentity` selects the active half and refreshes its intrinsic/static/replacement abilities.
`CopyHistoryComponent` stores ordered identities under temporary copies, separate from the printed
identity used on zone exit. Expiry removes matching layers even when a newer permanent copy masks them,
then reselects the exposed identity using current status. Inline numeric/static token text travels
with the identity rather than only its derived runtime components. Private departure snapshots stay
separate from public face-down copy-source values. Saved identities missing flip halves recover them
from their registered definition at identity installation. Serialized snapshots remain source-independent.

Spell copies apply the same `CopyExceptions` to their stored characteristics before placement events.
Target-choice continuations carry the exceptions, and legal targets are evaluated against a transient
prospective copy with its own characteristics and controller. This preview is never pushed to the
stack or published. Later copies inherit the resulting characteristics without inheriting ordinary
color-changing effects on the original spell. Numeric keyword components travel with copied text.

**Why copy is resolved before entry, not as a continuous effect layer.**

Rule 613 defines Layer 1 as the copy layer, applied before all other continuous effects. The engine
satisfies this ordering by resolving copies *at entry time* — the copied `CardComponent` becomes
the base state that Layers 2-7 then modify during state projection. This means:

- **No Layer 1 logic in `StateProjector`.** The projector starts at Layer 2 (control-changing)
  because copy effects are already baked into the base state. This simplifies the projection
  pipeline significantly.
- **Correct layer interactions.** If a Clone copies a creature that has been modified by Giant
  Growth (+3/+3), the Clone gets the creature's *printed* stats (from `CardComponent`), not the
  buffed stats. This is correct per Rule 707.2 — copies copy the "copiable values" (printed
  characteristics), not the current modified values.
- **Clean lifetime management.** When the clone leaves the battlefield and returns (e.g., via
  flickering), it enters as a fresh Clone and can choose a new target. No stale copy state to
  clean up.

The `Layer` enum still includes `COPY` for completeness, but the `StateProjector` doesn't process
it — it exists to maintain a 1:1 mapping with Rule 613's layer numbering.

---

## 3. Game Server: The Orchestration Layer

The `game-server` module is a Spring Boot application that wraps the rules engine with networking,
session management, and state transformation. It contains **zero game logic** — that all lives in
the engine.

### 3.1 Thin Server, Zero Game Logic

**Principle:** The server is a thin orchestration layer, not a game engine.

The `GameSession` class wraps the engine's `ActionProcessor` with thread safety and session management:

```kotlin
class GameSession {
    private val actionProcessor = ActionProcessor(cardRegistry)
    private var gameState: GameState? = null

    fun processAction(playerId: EntityId, action: GameAction) {
        synchronized(stateLock) {
            val result = actionProcessor.process(gameState!!, action)
            gameState = result.state
            broadcastStateUpdate()
        }
    }
}
```

The server's responsibilities are strictly limited to:
- **WebSocket routing:** Receiving client messages and dispatching to the right session
- **Session management:** Player authentication, reconnection, spectating
- **State transformation:** Converting engine state to client-safe DTOs
- **Legal action enrichment:** Adding presentation data (mana source info, auto-tap previews) to engine-computed legal actions

**Why keep the server thin?**

- **Single source of truth.** Game logic lives in exactly one place (the engine). There's no risk of
  the server and engine disagreeing about rules.
- **Testability.** The engine can be tested exhaustively without spinning up a server. Scenario tests
  run in milliseconds against the pure `ActionProcessor`.
- **Portability.** The engine is a pure Kotlin library. It could be embedded in an Android app, a CLI
  tool, or an AI simulation framework without any server infrastructure.

### 3.2 State Masking (Fog of War)

Card-identity visibility is centralized in `rules-engine/view/Visibility`.
`ClientStateTransformer`, server decision presentation, the engine AI's determinizer, and Gym
observations consume it, so a reveal effect cannot be visible to one perspective consumer while
remaining hidden from another.
Consumers must not reimplement hand, library, teammate, turn-control, individual-reveal,
top-of-library, or face-down identity rules. They remain free to encode the shared answer
differently: for example, the client retains opaque library slots while Gym reports a size plus the
known subset.

**Principle:** Each player sees a filtered view of the game state.

In Magic, players cannot see each other's hands or libraries. The `ClientStateTransformer` produces a
per-player view of the state that hides private information:

- **Libraries:** The zone remains hidden, but an explicitly known top/individual card may have details
- **Opponent's hand:** Only the count is visible, not the card identities
- **Face-down cards:** Show public face-down characteristics while the underlying identity is shown
  only to a player entitled to look at it. CR 708.5 scopes that entitlement to the two zones it
  names — you may look at a face-down spell or permanent *you control*, and at face-down cards in no
  other zone. A face-down card in exile is therefore hidden from its owner as well, and only an
  effect granting access (foretell, "you may look at and play") opens it
- **Revealed cards:** `RevealedToComponent` overrides hiding for cards that have been explicitly revealed
- **Revealed / returned hand cards:** A card revealed *into* a hand, or returned to a hand from a public
  zone (battlefield, graveyard, the stack), stays visible to opponents until its owner *plays* a card with
  the same name (the known copy then becomes indistinguishable from the one just played) or it leaves the
  hand. `RevealedInHandTracker` (run over each action's events in `ActionProcessor`) manages this
  `RevealedToComponent` lifecycle; the transformer just reads the component as above.

**Why server-side masking instead of client-side filtering?**

- **Security.** If the full game state were sent to clients, a modified client could read the opponent's
  hand and library. Server-side masking ensures the data never leaves the server.
- **Simplicity.** The client doesn't need to know masking rules. It renders exactly what it receives.

### 3.3 Anti-Corruption Layer (DTO Transformation)

**Principle:** The client never sees engine internals.

The `ClientStateTransformer` converts the engine's `GameState` into `ClientGameState`, a completely
separate data model designed for the client's needs:

```
GameState (engine internal)
    → ClientStateTransformer
        → ClientGameState (client DTO)
            → JSON over WebSocket
```

The engine uses `EntityId`, `ComponentContainer`, `ZoneKey`, and other internal types. The client
receives `ClientCard`, `ClientZone`, `ClientPlayer` — flat, self-contained objects with all the
information needed for rendering.

**Before and after.** Consider a 2/2 creature with a +1/+1 counter that has been enchanted with
an aura granting Flying, controlled by a player who stole it with a control-changing effect:

```
ENGINE (ComponentContainer — queried by type):

  get<CardComponent>()         → name="Grizzly Bears", baseStats=2/2, baseKeywords=[]
  get<ControllerComponent>()   → playerId="player-1"   (base: original controller)
  get<CountersComponent>()     → {PLUS_ONE_PLUS_ONE: 1}
  get<TappedComponent>()       → present (tapped)
  get<DamageComponent>()       → amount=1

  ProjectedState (Rule 613):
    power=3, toughness=3       (2/2 + counter)
    keywords=[FLYING]          (from aura)
    controllerId="player-2"    (control-changing effect)


CLIENT (ClientCard — flat fields, ready to render):

  ClientCard(
    name = "Grizzly Bears",
    power = 3,                 // ← PROJECTED (includes +1/+1 counter)
    toughness = 3,
    basePower = 2,             // ← BASE (for buff/debuff indicators)
    baseToughness = 2,
    keywords = [FLYING],       // ← PROJECTED (includes aura)
    controllerId = "player-2", // ← PROJECTED (includes control change)
    counters = {PLUS_ONE_PLUS_ONE: 1},
    isTapped = true,
    damage = 1,
    manaCost = "{1}{G}",       // ← Rendered string, not ManaCost object
    typeLine = "Creature — Bear",
    // ... all in one flat object
  )
```

The transformer resolves the projected state (applying Rule 613 layers), converts internal types to
rendered strings, and flattens the component bag into direct fields. The client never needs to call
`get<ComponentType>()` or understand the projection system — it receives pre-computed values.

**Why a separate DTO layer?**

- **Decoupling.** Engine refactors (renaming components, restructuring state) don't break the client.
  The transformer absorbs the change.
- **Optimization.** The client DTO includes only what's needed for rendering. Projected stats are
  pre-computed, mana costs are formatted, and irrelevant internal data is stripped. After the first
  full state update, a `StateDiffCalculator` sends only the changed cards, zones, and scalars via
  `StateDeltaUpdate` messages — reducing bandwidth for incremental updates.
- **Versioning.** The DTO contract can be versioned independently of the engine. This enables
  backwards-compatible client updates.

### 3.4 Engine-Authoritative Legal Actions

**Principle:** The engine computes all legal actions; the server enriches them with presentation data.

Every `StateUpdate` message includes a `legalActions` list — the complete set of moves the priority
player can make:

```kotlin
// ServerMessage.StateUpdate — sent to each player after every action
data class StateUpdate(
    val state: ClientGameState,
    val events: List<ClientEvent>,
    val legalActions: List<LegalActionInfo>,
    val pendingDecision: PendingDecision? = null,
    val nextStopPoint: String? = null,
    val opponentDecisionStatus: OpponentDecisionStatus? = null,
    // ... more fields
) : ServerMessage
```

The `LegalActionEnumerator` (in `rules-engine`) evaluates the current game state against the rules
to determine what's legal: which spells can be cast (considering mana, timing, targets), which
abilities can be activated, whether lands can be played, and what combat actions are available. It
delegates to per-category `ActionEnumerator` implementations (spells, abilities, combat, etc.),
mirroring the `ActionHandler` registry pattern used for action execution.

The server's `LegalActionEnricher` then maps the engine's `LegalAction` results to `LegalActionInfo`
DTOs, adding presentation-only data: available mana source information for the pre-cast UI selection,
and `minimumManaCostString` — the floor `manaCostString` reaches once the action's own alternative
payments (convoke taps, delve exiles, waterbend taps, a harmonize tap) are spent to the maximum. The
client protocol remains unchanged.

```
Engine: LegalActionEnumerator.enumerate(state, playerId) → List<LegalAction>
Server: LegalActionEnricher.enrich(actions, state, playerId) → List<LegalActionInfo>
```

**One card, many prices.** A card usually has more than one price, and `manaCostString` is only ever
one of them: each face of a split or adventure card is its own `CastSpell` action, kicker and morph
are their own action types, and for convoke/delve/waterbend/harmonize the enumerator folds the
reduction into *affordability* but leaves `manaCostString` at the pre-reduction figure. The client
must therefore treat the whole action list as the answer to "what does this cost?" — `playCostRange`
in `web-client/src/utils/actionOptions.ts` reduces it to the two ends of the span for a card-sized
badge, and the hover preview lists the options individually. Picking a single "normal" cast out of the
list and showing its cost is how a convoke spell ends up advertising a number nobody pays.

Two shapes of reduction reach the client, because they answer different questions. Spend-driven ones
(convoke, delve, waterbend, harmonize) get a single `minimumManaCostString` floor. Choice-driven ones
— emerge (CR 702.119a), where the reduction is the sacrificed creature's mana value — get one price
per candidate in `AdditionalCostInfo.costAfterSacrifice`. Both are computed server-side because each
keyword's reduction rule differs (convoke matches colors; delve, waterbend and emerge are
generic-only; harmonize taps exactly one creature), and rules don't live in the client.

**Why compute legal actions in the engine?**

- **Single source of truth.** Legal action enumeration reuses the same cost calculation, target
  validation, and timing logic as action execution. Keeping both in the engine eliminates the risk
  of the two diverging.
- **AI and simulation.** The engine can now answer "what can this player do?" without a server,
  enabling Monte Carlo Tree Search, automated testing, and headless simulation.
- **Security.** The server validates every action before executing it. Even a modified client
  cannot perform illegal moves.
- **Client simplicity.** The client simply checks "is there a legal action involving this card?"
  to decide whether a card is clickable. Zero game rules knowledge required.

### 3.5 Auto-Pass Priority System

**Principle:** The server automatically passes priority when there's nothing meaningful to do.

Magic's priority system requires each player to explicitly pass priority before anything resolves or
phases advance. Without auto-pass, players would click "pass" dozens of times per turn. The
`AutoPassManager` implements Arena-style intelligent priority passing with four rules:

1. **Meaningful Action Filter:** Mana abilities don't count as responses. Spells with no valid
   targets are invisible. Counterspells only matter when the stack is non-empty.
2. **Opponent's Turn Compression:** Auto-pass through upkeep and draw, but stop during combat
   (crucial window for removal) and end step (control player's golden window).
3. **My Turn Optimization:** Auto-pass through upkeep (unless you can pay for an ability usable in no other step) and draw, but stop during combat (for
   tricks like Giant Growth).
4. **Stack Response:** Auto-pass if your own spell is on top; stop if opponent's non-permanent
   spell is on top (counterspell opportunity).

Players can override this with per-step stops (e.g., "always stop in opponent's upkeep") or full
control mode that disables all auto-passing.

**Why server-side auto-pass?**

- **Consistency.** Auto-pass logic depends on the legal actions list and game state — both server-side.
  Having the server handle it ensures consistent behavior regardless of client implementation.
- **No information leakage.** If the client decided when to auto-pass, the timing of responses
  could leak information about hidden cards (e.g., slow response = has instant in hand).

**Questions must not leak either.** Every player can see whether a question is pending, so the same
concern applies inside the engine, to every effect, cost or trigger that may pause for a decision:

> Whether a player is asked a question may depend only on information every player has. What the
> question offers may be private.

- **Skip only on public facts.** An empty hand, a library count or the battlefield may skip a question
  or answer it automatically. "No hidden card matches" may not: skipping "you may discard a creature
  card" tells the opponent the hand holds no creature. The same goes for mana:
  `ManaSolver.canPay` counts mana abilities of cards in hand, so gate the question on
  `ManaSolver.couldPossiblyPay`, which judges the hand by its size alone.
- **When only hidden cards rule an answer out, still ask, and offer only the legal answers:**
  `YesNoDecision.yesAvailable = false`, `SelectManaSourcesDecision.payAvailable = false`, or a
  selection with no options and a minimum of zero. Forced answers are then given automatically:
  by `TrivialDecisions` for the AI, and by the client for players who haven't turned that off.
- **A pipeline step that filters hidden cards must mark its output** (`HiddenPools`), so later steps
  know the collection's size is itself hidden.

`HiddenIdentityForkCasesTest` holds the regression cases: each swaps one hidden card for another,
replays the same actions, and fails if a player who can't see that card could tell the two games apart.
It covers only the cases written for it, so a new effect that reads hidden cards adds its own.

### 3.6 Tournament System

**Principle:** The server manages multi-game tournament lifecycles as a state machine.

Beyond individual games, the server supports full tournament play — Sealed, Draft, Winston Draft,
and Grid Draft formats — managed by `TournamentLobby` and `TournamentManager`. The lobby follows
a state machine:

```
WAITING_FOR_PLAYERS → DRAFTING → DECK_BUILDING → TOURNAMENT_ACTIVE → TOURNAMENT_COMPLETE
                        (draft)
WAITING_FOR_PLAYERS → DECK_BUILDING → TOURNAMENT_ACTIVE → TOURNAMENT_COMPLETE
                        (sealed)
```

`TournamentManager` generates a full round-robin schedule upfront using the circle method (N-1
rounds for N players), then matches start dynamically as players become ready — no waiting for
the entire round to finish. This "eager match starting" pattern means:

1. A player sends `ReadyForNextRound` — refused while their own match is still running, since a ready
   click means "I dismissed the game-over overlay"
2. The server marks them ready and sweeps the *whole* ready set for launchable pairs
   (`TournamentManager.startableMatches`)
3. Each pair whose seats are both ready starts immediately via a new `GameSession`
4. Other players continue waiting or playing their own matches

A ready flag is state, not an event: it is set by a ready click (or the AI auto-ready pass) and
consumed only when a match actually starts — a round ending does not clear it. Because it doesn't, the
round-complete path opens the next round explicitly rather than as a side effect of the AI-ready pass;
`currentRound` is what `isRoundComplete` reads, so leaving it on a finished round makes that path fire
again on the next result. For the same reason, only a result from the current round can close it —
later-round matches run concurrently with it and answer for their own round. That matters because a
pair can be refused for a reason that has nothing to do with readiness: `hasIncompleteMatchBefore`
holds a later-round match back while either seat still owes an earlier-round game, so a pair goes from
blocked to launchable when a *third* pair's game finishes, with no change to the ready set at all.
Every result therefore re-runs the sweep; looking only at ready *transitions* stalls the bracket.

The same guard is why the bracket and the lobby roster must not drift apart. The schedule is built
once, from the seats the lobby had then, and nothing rebuilds it — so a seat that leaves afterwards
stays scheduled while no longer being something the server can put in a game. Its matches never
complete, and `hasIncompleteMatchBefore` then blocks every later match of every opponent it was
paired against, idling the whole bracket a player per round. Every path that drops a player from
`lobby.players` therefore forfeits what the bracket still has them down for
(`LobbyHandler.forfeitBracketMatchesIfSeatGone`, through the same `handleAbandon` a disconnect uses),
and the sweep re-checks the roster on the way in
(`TournamentManager.unseatedPlayersWithMatchesLeft`) as a backstop that also repairs a bracket which
already drifted. Only a seat that is *gone* may be forfeited: `removePlayer` deliberately keeps a
disconnected player's state during a tournament so they can rejoin.

**Simulated AI-vs-AI matches.** A round-robin with one human and N AI seats schedules O(N²) matches,
and the human is in only N of them; every other game is two AI controllers driving a full engine game
that no one is in, which on a shared box is where most of the tournament's CPU goes. When
`game.tournament.simulate-ai-matches` is on (the default), the start sweep decides such a pair with
`AiMatchSimulator` instead of launching a `GameSession`, and reports it through the same result path a
played match uses — so it closes rounds, moves standings and unblocks `hasIncompleteMatchBefore` the
same way. The winner is a fair coin flip: any cheap deck-strength proxy would be unvalidated against
how the engine AI actually plays, and an unmeasured bias in the standings is worse than an honest
50/50. A simulated match never gets a `gameSessionId`, so it has no replay and never appears as
something to spectate — `TournamentMatch.isSimulated` is what lets the standings say so, and turning
the property off is how you get the games back when somebody wants to watch them.

An **all-AI bracket is never simulated**, whatever the property says. A bracket with no human seat was
built to be watched — the AI Sandbox (`/api/dev/ai-tournament`, behind `just watch-ai-match`) and the
model-comparison runs are exactly that — and simulating it would decide the whole tournament in one
sweep, deleting the feature rather than speeding it up. The saving only exists next to a human: the
AI-vs-AI games running *alongside* the matches somebody is sitting in.

BYE handling (odd player counts), reconnection across matches, and spectating between rounds are
all managed at this layer. The tournament system reuses the same `GameSession` and `ActionProcessor`
for each match — it's purely orchestration, with no game logic of its own.

---

## 4. Web Client: The Dumb Terminal

The `web-client` is a React application that follows the **dumb terminal** pattern: it renders what
the server tells it to render and captures user intent without any game logic.

### 4.1 No Game Logic in the Client

**Principle:** The client contains zero Magic: The Gathering rules.

The client does not know:
- How mana works
- What phases and steps exist in a turn
- How combat damage is calculated
- Whether a spell can legally target something
- What happens when a card resolves

It knows only how to:
- Render cards in zones (hand, battlefield, graveyard, stack)
- Show interactive indicators on cards that have legal actions
- Capture clicks and forward them as structured messages

**Why a dumb client?**

- **No divergence.** If the client computed game state independently, it could diverge from the server
  during edge cases. A dumb client always shows exactly what the server says.
- **Maintenance.** Magic rules are complex and change frequently. Maintaining a rules implementation
  in TypeScript alongside the Kotlin engine would be an enormous burden.
- **Platform portability.** A new client (mobile, CLI, accessibility) only needs to render and
  capture input — no rules reimplementation required.

### 4.2 Server-Driven Interactivity

**Principle:** The legal actions list drives all client interactivity.

Cards glow, buttons appear, and targeting becomes available only when the server says so. The
`useLegalActions` hook categorizes server-provided actions:

```typescript
export function useCategorizedActions(): CategorizedActions {
    const legalActions = useGameStore((state) => state.legalActions)
    return useMemo(() => {
        const result: CategorizedActions = {
            landPlays: [],
            spellCasts: [],
            activatedAbilities: [],
            passPriority: null,
            declareAttackers: null,
            declareBlockers: null,
            other: [],
        }
        for (const action of legalActions) {
            switch (action.action.type) {
                case 'PlayLand': result.landPlays.push(action); break
                case 'CastSpell': result.spellCasts.push(action); break
                // ...
            }
        }
        return result
    }, [legalActions])
}
```

When a player clicks a card, `useInteraction` checks whether any legal action references that card.
If there's exactly one action, it executes immediately. If there are multiple (e.g., a creature with
an activated ability can also attack), it shows a menu.

**Why server-driven instead of client-computed?**

- **Zero duplication.** Legal action computation is complex and already exists server-side. The client
  gets it for free.
- **Impossible to cheat.** The client physically cannot present illegal options because it only shows
  what the server authorizes.
- **Adaptive UI.** When the server adds a new action type (e.g., a new keyword mechanic), the client
  can display it immediately as a generic action button without any client-side update.

### 4.3 Zustand Slice Architecture

**Principle:** Client state is organized into domain-specific slices.

The Zustand store is split into five independent slices:

| Slice | Responsibility |
|-------|----------------|
| `connectionSlice` | WebSocket connection, authentication, reconnection |
| `gameplaySlice` | Game state, legal actions, events, decisions |
| `lobbySlice` | Tournament lobbies, matchmaking, spectating |
| `draftSlice` | Sealed/draft deck building |
| `uiSlice` | Client-only state: targeting arrows, combat UI, animations |

**Why slices?**

- **Separation of concerns.** UI state (which card is being dragged) is completely separate from
  game state (what cards are on the battlefield). Neither can accidentally corrupt the other.
- **Granular subscriptions.** Components subscribe only to the slice they need. A targeting arrow
  component doesn't re-render when the game log updates.
- **Testability.** Each slice can be tested independently with mock data.

### 4.4 Intent Capture, Not Computation

**Principle:** The client captures player intent and lets the server figure out the mechanics.

When a player wants to attack with a creature, the client doesn't calculate whether the attack is
legal, whether the creature has summoning sickness, or whether there's a "can't attack" effect. It:

1. Shows the creature as a valid attacker (because the server's legal actions say so)
2. Lets the player select it
3. Sends `DeclareAttackers { attackers: [creatureId] }` to the server
4. The server validates, executes, and sends back the updated state

Similarly, targeting is just "the player clicked on entity X." The server determines whether that's
a legal target, resolves the spell, and sends the result.

**Why intent capture?**

- **Simplicity.** The client interaction code is trivial — check if legal, let user pick, send message.
  No edge cases, no rules knowledge.
- **Robustness.** The server always validates. Even if the client sends an illegal action (due to a
  race condition or bug), the server rejects it gracefully.

---

## 5. Testing: Multi-Layered Verification

**Principle:** Each architectural layer has a dedicated testing approach, and higher layers build on
the guarantees of lower ones.

Testing a Magic rules engine presents a unique challenge: the system must handle tens of thousands
of card interactions, complex rules edge cases, and a full client-server pipeline — but individual
tests must be fast, deterministic, and focused. The engine addresses this with three test layers,
each answering a different question.

### 5.1 The Rules Suite (Engine Layer)

**Question: Does the engine implement the rules correctly?**

The [`rules-suite`](../rules-suite/README.md) module is the primary verification of engine behaviour. It tests every
keyword and every SDK building block once, organised by rules area, with the smallest inline card that shows the
behaviour:

```kotlin
rule("702.2c", "one damage is lethal when a trampler assigns damage") {
    val rhino = you.controls(creature(4, 4, Keyword.TRAMPLE, Keyword.DEATHTOUCH))
    val wall = opponent.controls(creature(0, 5))
    attack(rhino)
    block(wall to rhino)
    assign(rhino, wall to 1, opponent to 3)
    opponent.life shouldBe 17
}
```

Every move goes through the real `ActionProcessor`: no server, no network, no mocks. The suite also checks each move
against what the engine offers as legal, and fails when a keyword or SDK type has no test. Every new engine feature
and every engine bug fix adds a rule here.

Tests in `rules-engine` itself, usually on a `GameTestDriver`, cover what no game action can show: serialization,
algorithms, performance guards.

### 5.2 Scenario Tests (Card Interaction Layer)

**Question: Does each card work correctly in realistic game situations?**

A card composed of existing features gets no test: the rules suite covers the features, and the snapshot and lint
nets cover the card. The per-card scenario tests under `mtg-sets/<era>/tests` predate the suite; they are kept and
still run in CI, but not added to. They use
`com.wingedsheep.engine.support.ScenarioTestBase` (in `rules-engine/src/testFixtures`), which
provides a declarative builder for constructing specific board states. (`GameTestDriver`, alongside it,
is the live-game alternative when a test needs the real turn/priority flow.)

```kotlin
class GravediggerScenarioTest : ScenarioTestBase() {
    init {
        test("returns creature from graveyard to hand on ETB") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Gravedigger")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Gravedigger")
            game.resolveStack()

            // ETB trigger pauses for target selection
            val bears = game.findCardsInGraveyard(1, "Grizzly Bears")
            game.selectTargets(bears)
            game.resolveStack()

            game.isOnBattlefield("Gravedigger") shouldBe true
            game.isInHand(1, "Grizzly Bears") shouldBe true
        }
    }
}
```

**Why `ScenarioTestBase` instead of raw `ActionProcessor` calls?**

- **Declarative board setup.** Testing Gravedigger's ETB trigger requires a creature in the
  graveyard, lands for mana, and the right phase. With raw `ActionProcessor`, this means manually
  constructing `GameState` with correct `EntityId`s, `ComponentContainer`s, `ZoneKey` mappings,
  and turn state — easily 50+ lines of boilerplate. The builder does this in 6 readable lines.
- **Name-based interaction.** `castSpell(1, "Gravedigger")` finds the card by name, resolves its
  entity ID, constructs `ChosenTarget` objects, and submits the `CastSpell` action. Without this,
  every test would need manual entity ID lookups.
- **Decision handling.** Cards that pause for player input (targeting, yes/no choices, card
  selection) need specific response actions. `ScenarioTestBase` provides `selectTargets()`,
  `answerYesNo()`, `selectCards()`, and `resolveStack()` (which auto-passes priority for both
  players until the stack empties).
- **Card registry integration.** The builder auto-looks up card definitions from registered sets,
  instantiates entities with full `CardComponent` data, and wires static abilities via
  `StaticAbilityHandler` — exactly as the real engine would.

The `TestGame` wrapper returned by the builder is a thin layer over the real `ActionProcessor` — no
mocked engine, no faked rules.

### 5.3 End-to-End Tests with Dev Scenario API (Full Stack Layer)

**Question: Does the entire pipeline work — server, WebSocket, state transformation, masking, client
rendering, and user interaction?**

E2E tests run against the full stack in a real browser using Playwright. The
`DevScenarioController` provides a REST API that injects a specific board state directly into a
`GameSession`, bypassing the normal game initialization:

```typescript
test('Lightning Bolt deals 3 damage', async ({ createGame }) => {
    const { player1, player2 } = await createGame({
        player1: {
            hand: ['Lightning Bolt'],
            battlefield: [{ name: 'Mountain', tapped: false }],
            library: ['Mountain'],
        },
        player2: {
            battlefield: [{ name: 'Glory Seeker' }],
            library: ['Mountain'],
        },
        phase: 'PRECOMBAT_MAIN',
        activePlayer: 1,
    })

    await player1.gamePage.clickCard('Lightning Bolt')
    await player1.gamePage.selectAction('Cast')
    await player1.gamePage.selectTarget('Glory Seeker')
    await player1.gamePage.confirmTargets()
    await player1.gamePage.expectNotOnBattlefield('Glory Seeker')
})
```

**Why inject board state via API instead of using seed-based deterministic games?**

A seed-based approach (fixed random seed → deterministic shuffle → play through multiple turns to
reach the desired state) would couple tests to the exact initialization sequence. Any change to
deck construction, mulligan logic, or turn ordering would break every test. Board state injection
decouples the test from all game initialization logic — the test starts at exactly the state it
needs, regardless of how the engine builds that state in a real game.

**Why a Dev Scenario API?**

- **Deterministic setup.** E2E tests need precise board states. Drawing random cards from shuffled
  decks would make tests flaky. The scenario API bypasses randomness entirely.
- **Fast iteration.** Tests start with the exact state they need — no multi-turn setup to reach a
  specific game position.
- **Full-stack coverage.** These tests exercise the entire pipeline: WebSocket handling, state
  transformation, masking, client rendering, user interaction, and action processing.
- **Separated concerns.** The `GamePage` page object encapsulates all UI interaction, so tests read
  like natural-language descriptions of game actions.

**Why three layers instead of just E2E tests?**

E2E tests take seconds per test (browser startup, WebSocket handshake, DOM rendering). Scenario
tests take milliseconds. Unit tests take microseconds. The test pyramid ensures that the vast
majority of rules correctness (hundreds of card interactions, thousands of edge cases) is verified
at the fast scenario layer, while E2E tests focus on the smaller set of integration concerns (does
the UI render the right thing? does state masking hide the right information? do WebSocket messages
arrive correctly?). This keeps the full test suite runnable in minutes, not hours.

---

## Summary

The Argentum Engine's architecture is organized around a core insight: **Magic: The Gathering's rules
are too complex for ad-hoc engineering.** Each architectural decision addresses a specific source of
complexity:

| Complexity Source | Architectural Response |
|---|---|
| Cards change their fundamental nature | ECS over OOP inheritance |
| Continuous effects layer and interact | Base state + projected state (Rule 613) |
| Spells require mid-resolution decisions | Serializable continuations |
| Events modify other events before they happen | Replacement effects as data interceptors |
| Game invariants must be continuously enforced | State-based action checker (Rule 704 loop) |
| Turn structure with priority gating all actions | Passed-by set + step state machine |
| Mana payment is a constraint satisfaction problem | Three-tier cost system + smart solver |
| Copies interact with every continuous effect layer | Entry-time replacement + base state swap |
| 20,000+ unique cards | Data-driven definitions + DSL |
| Library manipulation has infinite variants | Atomic effect pipelines (Gather/Select/Move) |
| Dynamic values that change constantly | AST-based DynamicAmount |
| Multiplayer with hidden information | Server-authoritative state + masking |
| Client-server state divergence | Dumb terminal pattern |
| Complex legal action computation | Engine-side enumeration + server enrichment |
| Multi-game tournaments with drafting | State machine lobby + eager match starting |
| Testing edge cases across the stack | Dev Scenario API + multi-layer test pyramid |

The result is a system where each layer has a clear, minimal responsibility — the SDK describes,
the engine executes, the server orchestrates, and the client renders.
