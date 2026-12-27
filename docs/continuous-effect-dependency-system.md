# The Continuous Effect Dependency System

In a standard ECS model, systems simply iterate through components. However, Magic: The Gathering requires continuous
effects to be applied in a specific order. While **Layers** (Rule 613.1) handle the macro-ordering (e.g., "Copy effects
before P/T changes"), **Dependencies** (Rule 613.8) dictate the order *within* a single layer.

If we rely solely on timestamps (First In, First Out), the engine will break for interactions like *Blood Moon* vs.
*Urborg, Tomb of Yawgmoth*.

## 1. The Problem: Rule 613.8

An effect **A** is said to depend on effect **B** if:

1. They apply in the same layer.
2. Applying **B** would:

* Change the *text* or *existence* of effect **A**.
* Change the *set of objects* that effect **A** applies to.
* Change *how* effect **A** applies.


3. Effect **B** does not depend on **A** (no circular dependency).

**If A depends on B, B must be applied first, regardless of timestamps.**

### The Classic Example

* **Card A (Blood Moon):** "Nonbasic lands are Mountains." (Removes existing abilities of those lands).
* **Card B (Urborg, Tomb of Yawgmoth):** "Each land is a Swamp in addition to its other types." (Grants an
  ability/type).

Both are **Layer 4 (Type Changing)**.

* If we apply *Urborg* first: Lands become Swamps. Then *Blood Moon* applies, turning non-basics into Mountains and
  removing *Urborg's* ability (if Urborg is non-basic).
* **Correct Resolution:** *Urborg* depends on *Blood Moon* because *Blood Moon* can remove the ability that generates
  *Urborg's* effect. Thus, *Blood Moon* applies first. *Urborg* loses its ability and generates no effect.

---

## 2. The Solution: Iterative Trial Application

The "Best" solution prioritizes **Correctness** over raw speed. MTG logic is too dynamic to rely on static dependency
graphs or declarative tags. We must use **Trial Application** to simulate applying an effect to see if it changes the
outcome of another.

However, simulating the entire game state for every pair of effects is too slow. We use a **Candidate Filtering**
optimization.

### The Algorithm

Inside the `StateProjector`, when processing a specific Layer (e.g., Layer 4):

1. **Collection:** Gather all active effects for this layer.
2. **Dependency Sort:** Sort the effects using a custom comparator.

* If `A` depends on `B` -> `B` comes before `A`.
* If `B` depends on `A` -> `A` comes before `B`.
* If Circular or Independent -> Use Timestamp order.


3. **Application:** Apply effects in the sorted order.

### The `dependsOn(Effect A, Effect B)` Check

To determine if `A` depends on `B`, we execute the following logic:

1. **Fast-Fail Check (Optimization):**

* Does `B` modify a characteristic that `A` filters for?
* *Example:* If `A` affects "Goblins" and `B` changes "Color", there is likely no dependency. If `B` changes "Subtypes",
  there might be.


2. **Trial Application (The Core Logic):**

* Create a temporary `GameView` state (`S_base`).
* Calculate the outcome of `A` on `S_base` -> `Result_A_alone`.
* Apply `B` to `S_base` to create `S_modified`.
* Calculate the outcome of `A` on `S_modified` -> `Result_A_after_B`.


3. **Comparison:**

* If `Result_A_alone` != `Result_A_after_B`, then **A depends on B**.

---

## 3. Implementation Strategy

We introduce a `DependencyResolver` service that works alongside the `StateProjector`.

### A. The Dependency Resolver

```kotlin
object DependencyResolver {

    /**
     * Sorts effects based on dependencies and timestamps.
     */
    fun sortEffects(
        effects: List<ActiveContinuousEffect>,
        state: GameState,
        projector: StateProjector
    ): List<ActiveContinuousEffect> {
        if (effects.size < 2) return effects

        // Topological sort logic
        val sorted = ArrayList(effects)
        var changed = true

        while (changed) {
            changed = false
            // Bubble sort passes are sufficient for small N (MTG usually has < 10 effects per layer)
            // Ideally, build a real graph, but this is easier to implement and debug.
            for (i in 0 until sorted.size - 1) {
                val a = sorted[i]
                val b = sorted[i + 1]

                if (dependsOn(a, b, state, projector)) {
                    // A depends on B, so B must come FIRST.
                    // Currently A is first. Swap them.
                    val dependencyMet = false // A is after B? No, A is at i, B is at i+1
                    // Wait, if A depends on B, B must act before A.
                    // If we found (A, B) such that A depends on B, they are in Wrong Order.
                    // Swap to (B, A).
                    sorted[i] = b
                    sorted[i + 1] = a
                    changed = true
                }
            }
        }
        return sorted
    }

    /**
     * Returns true if Dependent depends on Dependency.
     */
    private fun dependsOn(
        dependent: ActiveContinuousEffect,
        dependency: ActiveContinuousEffect,
        state: GameState,
        projector: StateProjector
    ): Boolean {
        // 1. Optimization: Check Characteristic overlap
        if (!shareCharacteristicDomain(dependent, dependency)) return false

        // 2. Trial Application
        // Calculate what 'dependent' affects in vacuum
        val targetsAlone = resolveTargets(dependent, state, projector)

        // Apply 'dependency' to a temp view
        val stateWithDependency = projector.applyEffects(state, listOf(dependency))

        // Calculate what 'dependent' affects now
        val targetsAfter = resolveTargets(dependent, stateWithDependency, projector)

        // 3. Compare sets and existence
        return targetsAlone != targetsAfter
    }
}

```

### B. Optimizing with "Characteristic Domains"

To avoid running Trial Application for every pair (which is ), every `Modifier` should declare metadata about what it
touches.

```kotlin
enum class Characteristic {
    POWER_TOUGHNESS,
    COLOR,
    TYPES,
    ABILITIES,
    CONTROLLER,
    TEXT
}

data class ModificationMetadata(
    val affects: Set<Characteristic>, // What does this write?
    val filtersBy: Set<Characteristic> // What does this read?
)

// In DependencyResolver
private fun shareCharacteristicDomain(dep: Effect, ind: Effect): Boolean {
    // If Independent writes to TYPES, and Dependent reads TYPES, we must check deeper.
    // If Independent writes to COLOR, but Dependent filters by CARD_NAME, they don't interact.
    return ind.metadata.affects.intersect(dep.metadata.filtersBy).isNotEmpty()
}

```

---

## 4. Why This is the "Best" Approach

1. **Reliability:** It strictly adheres to the Comprehensive Rules. Hard-coding interactions ("Blood Moon beats Urborg")
   leads to spaghetti code when new cards (e.g., *Ashaya, Soul of the Wild*) are released.
2. **Performance Scalability:**

* **99% Case:** Most effects don't interact (Glorious Anthem vs. Levitation). The `shareCharacteristicDomain` check
  returns `false` instantly.
* **1% Case:** Complex dependency loops. The Trial Application runs only here. Since board states rarely have >10 global
  effects active at once, the cost is negligible (e.g., 100 fast checks).


3. **Debuggability:** You can log exactly *why* an effect was reordered: "Reordered [Urborg] after [Blood Moon] because
   target set changed from {Land1, Land2} to {}."

## 5. Architectural Integration

Modify the `StateProjector` loop:

```kotlin
class StateProjector(val state: GameState) {
    fun project(): GameView {
        var view = createBaseView(state)

        for (layer in Layer.values()) {
            val layerEffects = state.continuousEffects.filter { it.layer == layer }

            // THE NEW STEP:
            val sortedEffects = DependencyResolver.sortEffects(layerEffects, state, this)

            for (effect in sortedEffects) {
                view = apply(view, effect)
            }
        }
        return view
    }
}

```

This effectively solves the hardest logic problem in the engine while keeping the core `GameAction` logic pure and
simple.

### Where the timestamps come from (Rule 613.7)

When no dependency decides, effects apply in timestamp order. A floating effect takes
`state.timestamp` when it is created (613.7b). A static ability's effect takes its permanent's
`TimestampComponent` (613.7a), stamped on battlefield entry by `PermanentEntryTracker.record`
(613.7d) and renewed by `LayerTimestamps.renew` when an Aura or Equipment becomes attached (613.7e),
when the permanent turns face up or face down (613.7f), and when it transforms (613.7g). So an older
Confiscate loses its layer-2 fight against a later "each player gains control of all permanents they
own" (The Fall of Lord Konda), and a later Confiscate beats an earlier Act of Treason. A static
ability granted by an effect takes the later of its holder's timestamp and the grant's.

"Loses all abilities" follows the same rule against an ability another effect gives its recipients: the removal
doesn't change what the grant applies to or does, so the two are independent (613.8a) and the later one wins.
Humility takes the flying an older Levitation gave and leaves a newer one's. Only when both have one timestamp
("Enchanted creature loses all abilities and has '…'") does `EffectSorter` put the removal first. A removal that
strips the *source* of a static grant is a dependency: it ends the grant whatever the timestamps. The exception is a
grant that belongs to an effect begun before Layer 6 ("this creature is black, gets +1/+1 and has '…'"): that effect
goes on without its ability (613.6), so the removal doesn't change its existence and timestamps order the two. A newer
removal takes the granted ability from the creatures it affects, an older one leaves it. Abilities the
layers don't carry are compared by their own readers, through `ProjectedState.abilityGrantLost` (given by a
resolved effect) and `abilityGrantFromLost` (given by another permanent's static or an emblem).

### Dependencies inside Layer 4

`TypeLayerPass` applies the type-changing effects. It is the trial application of section 2, run against the
projection built so far:

* Effect A depends on effect B when applying B to a copy of the projection changes which objects A applies to
  (its filter is re-resolved, its condition re-evaluated), or takes away the ability A comes from. "All Forests
  are creatures" waits for Yavimaya, Cradle of Growth; "Vehicle creatures you control are the chosen type" for a
  crew animation; Urborg, Tomb of Yawgmoth for the Blood Moon that sets its land type (CR 305.7).
* The parts of one CR 613.6 group are tried, ordered and applied as one effect, each to the objects its own filter
  names. A group that started in Layer 3 and names no new objects keeps its set, so it depends on nothing.
* The next effect to apply is the earliest by timestamp whose dependencies are all inside a loop it is part of
  (CR 613.8b). The answer is recomputed after every effect (CR 613.8c).
* A trial runs only when A reads a kind of type (card type or subtype) that B writes, or B sets A's source to a
  basic land type. Effects on a fixed object (an Aura, a resolved animation) read nothing, so a board without
  type-reading groups applies Layer 4 in plain timestamp order.

`EffectSorter` only sorts Layers 3 and 4 by timestamp. After Layer 4, the filters of Layers 5-7 that read types
(`AffectsFilterResolver.isTypeDependentFilter`) are re-resolved, so "Forests have haste" sees the new Forests.

### Keyword-filter dependencies inside Layer 6

The same blind spot exists in Layer 6 for an effect whose affected set **reads keywords** — "creatures with
flying have vigilance". A Jump that resolves after it grants flying in the same layer, but the grant's set was
resolved before Jump applied. `EffectSorter.dependsOn` therefore makes such an effect (its filter's
`HasKeyword`/`NotKeyword` predicates, read through `And`/`Or`/`Not` by `keywordsReadBy`) depend on every
same-layer `GrantKeyword`/`RemoveKeyword` of one of those keywords, and on `RemoveAllAbilities`,
`GrantLandwalkFromChosen` and `GrantKeywordsOfCards`; `StateProjector` re-resolves the keyword-reading set
where it applies. A set that a CR 613.6 group already used before Layer 6 is frozen, so what it reads makes the group
depend on nothing (`EffectStarts.choseObjectsBeforeAbility`); a set first named in Layer 6 still waits.

A static whose **condition** reads a keyword depends the same way: Manor Gargoyle's "has indestructible as long
as it has defender" must apply after its own activation's newer "loses defender until end of turn", or the older
grant would see defender still present. `keywordsReadBy(Condition)` reads the `EntityMatches` filters of an
effect's `sourceCondition` and `grantCondition` (through `AllConditions`/`AnyCondition`/`NotCondition`), and
those keywords join the filter's in the same dependency check. No re-resolve is needed: `EffectApplicator`
evaluates the condition against the projection built so far, so ordering alone is enough.

"Can't attack" and "can't block" are not characteristics but rules effects, applied after all other
continuous effects (CR 613.11), so `StateProjector` defers `SetCantAttack` and `SetCantBlock` past Layer 6 and
re-resolves their keyword-reading sets there: Moat's "creatures without flying can't attack" sees the flying
a newer Jump granted. Layer 7 re-resolves keyword-reading filters too, so "creatures with flying get +1/+1"
sees the flying Layer 6 settled.

### Filters that read colors

Layer 5 is over before anything in Layer 6 applies, so a set that **reads colors**
(`AffectsFilterResolver.isColorDependentFilter`: "blue creatures", "monocolored creatures") needs no ordering,
only a re-resolve at the same three points: where a Layer 5-6 effect applies, in Layer 7, and with the
deferred rules effects. Deepchannel Mentor's "blue creatures you control can't be blocked" follows a creature
Cerulean Wisps turned blue. A CR 613.6 group that starts by changing the color it reads keeps the set it found.
Inside Layer 5 itself, effects still apply in timestamp order: no printed card reads a color to decide which
objects' colors it changes, so there is no dependency search there.

## 6. Cross-Layer Grouping (Rule 613.6)

Dependencies (613.8) order effects *within* a layer. Rule **613.6** governs a different problem: a *single* continuous
effect that applies in **several** layers.

> 613.6. If an effect should be applied in different layers and/or sublayers, the parts of the effect each apply in
> their appropriate ones. If an effect starts to apply in one layer and/or sublayer, it will continue to be applied to
> the **same set of objects** in each other applicable layer and/or sublayer, **even if the ability generating the
> effect is removed during this process.**

The canonical example: *"All noncreature artifacts become 2/2 artifact creatures."* The type change (Layer 4) is applied
to the set of noncreature artifacts; the P/T set (Layer 7b) is applied to **those same permanents**, even though they
are no longer noncreature artifacts by then. Bello, Bard of the Brambles is the same shape (Layer 4 type/subtype, Layer
6 keywords, Layer 7b P/T), and additionally exercises the "even if the ability is removed" clause — if Bello loses all
abilities in Layer 6, the animation it started in Layer 4 still sets the 4/4 in Layer 7b.

### Implementation: effect groups

A single static ability that lowers to more than one `ContinuousEffectData` (an `AnimateLandGroup`, a
`TransformPermanent`, a `CompositeStaticAbility`, Blood Moon's type + ability pair, ...) is one continuous effect
spanning multiple layers. `StaticAbilityHandler.toGroupedEffectData` stamps every such ability's effects with a shared
`ContinuousEffectData.groupId` (unique per source permanent; single-layer abilities keep `groupId = null`). The
`StateProjector` then enforces 613.6 for each group, keyed by `(sourceId, groupId)`:

* **Same set of objects** — `AffectedSets.lock` records the affected-object set the *first* time a part of the group is
  resolved, keyed by the group and the part's filter. Because the projector processes effects in ascending layer order,
  that's the earliest layer that names those objects. Every later part with the same filter
  reuses the frozen set instead of re-resolving its filter (which could otherwise drift — a "noncreature artifact"
  filter matches nothing once Layer 4 has made the artifacts creatures). A part with another filter keeps a set of its
  own: Angelic Field Marshal's "this creature gets +2/+2 and creatures you control have vigilance" is one effect that
  gives the vigilance to all of them and the +2/+2 only to itself.
* **Survives ability removal** — the Layer-7 "source lost all abilities" suppression (which correctly kills a standalone
  lord anthem removed by Humility) is *skipped* for a group whose earliest layer is before Layer 6 (ABILITY). Such a
  group "started to apply" before the removal, so per 613.6 its later-layer parts keep applying. Its Layer-6 part
  applies in timestamp order against that removal: `EffectSorter` asks the same `EffectStarts` as `StateProjector`.
  When that part grants a static ability with an effect of its own (Dan Lewis's "Equipped creature gets +1/+0"), the
  holders' effect outlasts the granter's loss too (`ContinuousEffect.grantStartedBeforeAbility`); only the holder's own
  loss, if newer than the grant, ends it.

That suppression only ever applies to effects generated by a **static ability** (`ContinuousEffect.fromStaticAbility`,
true for everything collected from a `ContinuousEffectSourceComponent`). A static ability generates its effect only for
as long as the object actually has that ability (CR 611.3b), so stripping the abilities stops it. A continuous effect
created by the *resolution* of a spell or ability — every floating effect — lasts as long as it says it does (CR 611.2a)
and is independent of its source's abilities: Humility never undoes a Giant Growth that already resolved, and a creature
that pumped your team with its own activated ability keeps that +1/+1 after Curious Colossus strips it.

This is orthogonal to 613.8: grouping decides *which set* a multi-layer effect uses across layers; dependency sorting
decides the *order* of effects within a layer.
