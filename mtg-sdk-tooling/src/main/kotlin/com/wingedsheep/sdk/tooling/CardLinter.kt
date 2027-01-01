package com.wingedsheep.sdk.tooling

import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.serialization.CardSerialization
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Structural lint for card definitions (sdk-analysis §1.1): catches the "silent no-op" bug class
 * where a reference doesn't resolve to anything, so the ability compiles and serializes cleanly
 * while doing nothing at all. Two flavors:
 *
 * - **Name-based** — a pipeline collection, a stored number, a chosen value, a cast-time target
 *   binding, a [com.wingedsheep.sdk.scripting.ChoiceSlot] that misses because of a typo, a missing
 *   writer, or a reference into the wrong ability's scope.
 * - **Shape-based** — a reference that can't resolve given what the card *is*: a
 *   `TargetChooser` where nothing honors it ([checkOpponentChoosers]), an
 *   `EntityMatches` role the evaluator doesn't dispatch, or an attach-scope filter on a card that
 *   can never be attached ([checkAttachedScope]).
 *
 * ## Who needs the name-based half
 *
 * Kotlin card definitions no longer spell pipeline keys: a pipeline is written with
 * `Effects.Pipeline { }`, whose steps hand out typed handles, so a read of a collection nobody
 * wrote cannot be expressed there (and `FacadeBoundaryTest` forbids the raw string-keyed steps in
 * card code). The name-based checks stay because card trees also arrive as JSON from outside
 * Kotlin — Argentum Assay's compiled output and the Scenario Builder's custom-card sandbox — and
 * because a few names still legitimately cross scopes (a cost's `storeAs` read by the effect, the
 * engine-seeded collections such as `trigger.captured`), where only a whole-card walk can connect
 * writer and reader.
 *
 * ## How it works
 *
 * The card is serialized to its JSON tree (the same machinery as the snapshot test) and the lint
 * walks that tree, so every effect container — composites, gates, modes, granted abilities, class
 * levels, saga chapters, card faces — is covered automatically, including containers added after
 * this linter was written. Two registries supply the semantics the tree alone doesn't carry:
 *
 * - [dataflowFields]: which `(type, field)` pairs *write* a named pipeline variable
 *   (`GatherCards.storeAs`) and which *read* one (`MoveCollection.from`), per namespace
 *   (collections / numbers / chosen values / string lists / subtype groups / cast flags).
 * - Slot readers/declarers: which node types read a [com.wingedsheep.sdk.scripting.ChoiceSlot]
 *   (`CastChoiceMade`, `HasChosenColor`, …) and which declare one (`EntersWithChoice`, kicker,
 *   blight, sneak).
 *
 * Both registries are kept honest by hygiene checks that run on every card: a string field whose
 * *name* looks like a dataflow reference (`storeAs`, `from`, `collectionName`, …) but whose
 * `(type, field)` is not classified fails with [CardValidationError.UnclassifiedDataflowField] —
 * the same "classify it or the build breaks" contract as the executor-coverage test.
 *
 * ## Scopes
 *
 * Pipeline variables live in an `EffectContext`, which exists per resolution. Each top-level
 * effect tree (the spell effect, each triggered/activated ability, each saga chapter) is its own
 * scope; abilities nested inside effects (granted triggered/activated abilities, token abilities)
 * start fresh scopes because they resolve later with a fresh context. Nested scopes are detected
 * *structurally*: a JSON object without a polymorphic `type` discriminator that has an `effect`
 * member plus a `trigger` / `cost` / target-requirement member is an ability. Modal `Mode`s are
 * target-scopes only — their effects share the parent resolution's collections, but their
 * `ContextTarget` indices are sliced per mode.
 *
 * Severities: a read whose name is written *nowhere* on the card is an [LintSeverity.ERROR]
 * (it can only be a typo); a read satisfied only later in the same scope or only in a different
 * scope is a [LintSeverity.WARNING] (cross-trigger flows are legal but worth eyeballing), as are
 * writes that are never read.
 */
object CardLinter {

    /**
     * JSON encoder with defaults materialized: a defaulted writer (`ChooseOption.storeAs =
     * "chosenOption"`) must still connect to an explicit reader of that name, and vice versa.
     * [CardSerialization.json] encodes with `encodeDefaults = false`, which would hide them.
     */
    private val lintJson = Json(from = CardSerialization.json) { encodeDefaults = true }

    /** `Scope.AttachedTo`'s serial name. */
    private const val ATTACHED_TO = "AttachedTo"

    /** `GrantStaticAbility`'s serial name. */
    private const val GRANT_STATIC_ABILITY = "GrantStaticAbility"


    fun lint(card: CardDefinition): List<CardValidationError> {
        val findings = mutableListOf<CardValidationError>()
        val fullTree = lintJson.encodeToJsonElement(CardDefinition.serializer(), card) as JsonObject
        val explicitTree =
            CardSerialization.json.encodeToJsonElement(CardDefinition.serializer(), card) as JsonObject

        // Choice slots persist on the physical card (a DFC's back face reads what the front
        // declared), so declarations and reads are collected across all faces before any check.
        val slots = SlotUsage()
        collectSlots(fullTree, slots)
        // Convoke (CR 702.51c) records the creatures that convoked the spell — a keyword, not a node.
        if (Keyword.CONVOKE in card.keywords || card.cardFaces.any { Keyword.CONVOKE in it.keywords }) {
            slots.declared.add("CONVOKED_CREATURES")
        }
        // Delve (CR 702.66a) records the cards exiled for it the same way.
        if (Keyword.DELVE in card.keywords || card.cardFaces.any { Keyword.DELVE in it.keywords }) {
            slots.declared.add("DELVED_CARDS")
        }
        // A card's own alternative cost (CR 118.9) is a script field, not a node: paying it stamps
        // SELF_ALTERNATIVE_COST_PAID (see PermanentEntry / ConditionEvaluator).
        if (card.script.selfAlternativeCost != null || card.cardFaces.any { it.script.selfAlternativeCost != null }) {
            slots.declared.add("SELF_ALTERNATIVE_COST_PAID")
        }

        lintDefinition(card.name, fullTree, explicitTree, slots, findings)
        checkSlots(card.name, slots, findings)
        checkOpponentChoosers(card.name, explicitTree, withinActivatedAbility = false, findings)
        checkOpponentChosenSpellTargets(card, findings)
        checkDynamicTargetCounts(card.name, explicitTree, findings)
        checkAttachedScope(card, findings)
        checkAttachedTriggerHost(card.name, fullTree, findings)
        checkProwessTrigger(card, findings)
        checkCascadeTrigger(card, findings)
        checkCompositeAbilityGrants(card.name, fullTree, findings)
        checkManaAbilityClassification(card.name, fullTree, findings)
        checkUnboundCandidates(card.name, fullTree, bound = false, findings)
        return findings
    }

    /** Serial name of the effect that turns its source permanent into an Aura (`BecomeAuraEffect`). */
    private val BECOMES_AURA = setOf("BecomeAura")

    /** Serial names of the effects that put mana into a pool (CR 605.1a's "could add mana"). */
    private val MANA_ADDING_EFFECTS = setOf(
        "AddMana",
        "AddColorlessMana",
        "AddManaOfChoice",
        "AddNotedMana",
        "AddDynamicMana",
        "AddOneManaOfEachColorAmong",
        "AddManaEqualToManaCost",
    )

    /**
     * Check every activated ability's `isManaAbility` flag against CR 605.1a, in both directions.
     *
     * CR 605.1a makes the classification a *consequence* of the ability, not a choice: an activated
     * ability that could add mana, doesn't target, isn't a loyalty ability and whose **cost and
     * effect** move no card to or from a library **is** a mana ability — and one that fails any of
     * those tests is not, however much mana it makes. Getting the flag wrong is invisible on
     * inspection and changes four things at once: whether the ability can be activated while paying
     * a cost (CR 605.3a), whether it uses the stack and can be responded to (CR 605.3b), whether
     * `ManaAbilityEnumerator` surfaces it to the auto-tap solver, and whether anything keying off
     * "tapping a permanent for mana" (Badgermole Cub, Lavaleaper, Overabundance) fires.
     *
     * **Unflagged** — the `activatedAbility { manaAbility = true }` builder derives
     * [TimingRule.ManaAbility] from the flag, but a raw `ActivatedAbility(...)` — the only way to
     * build one *inside* a `GrantActivatedAbility` — has no builder to do it, and its
     * `isManaAbility` defaults to false. That is how Cryptolith Rite, Joiner Adept and Citanul
     * Hierophants shipped unflagged, and then Abundant Growth, Nature's Embrace, New Horizons,
     * Huatli, Enduring Vitality and Great Divide Guide after them. Documenting it twice didn't stop
     * the second batch; this does.
     *
     * **Misflagged** — the mirror image, and the reason this check runs both ways. The library
     * clause was only added to 605.1a in the August 7, 2026 rules update, so seven cards that were
     * mana abilities when they were written stopped being them on that date: Chromatic Sphere and
     * the five Odyssey Eggs (mana plus "Draw a card") and Deranged Assistant (a mill *cost*). A
     * one-directional check silently keeps every one of them resolving off the stack.
     *
     * Structural on purpose: an `isManaAbility` member identifies an `ActivatedAbility` wherever it
     * sits — printed, inside a static grant, or nested in a `GrantActivatedAbilityEffect` — so a
     * new grant shape is covered the day it is added.
     */
    private fun checkManaAbilityClassification(
        cardName: String,
        tree: JsonElement,
        findings: MutableList<CardValidationError>
    ) {
        forEachActivatedAbility(tree) { ability ->
            val flagged = (ability["isManaAbility"] as? JsonPrimitive)?.booleanOrNull ?: return@forEachActivatedAbility
            val isLoyalty = (ability["isPlaneswalkerAbility"] as? JsonPrimitive)?.booleanOrNull == true
            val targets = (ability["targetRequirements"] as? JsonArray)?.isNotEmpty() == true
            val effect = ability["effect"] ?: return@forEachActivatedAbility
            val movesLibraryCard = movesCardToOrFromLibrary(ability)

            if (!flagged) {
                if (isLoyalty || targets || movesLibraryCard) return@forEachActivatedAbility
                if (!ownEffectContains(effect, MANA_ADDING_EFFECTS)) return@forEachActivatedAbility
                findings.add(
                    CardValidationError.UnflaggedManaAbility(
                        cardName = cardName,
                        message = "'$cardName' has an activated ability that adds mana but is not " +
                            "flagged `isManaAbility = true`. By CR 605.1a it IS a mana ability, so the " +
                            "engine must resolve it off the stack: as written it uses the stack, can't " +
                            "be activated while paying a cost, is invisible to the auto-tap solver, and " +
                            "never triggers a \"whenever you tap a permanent for mana\" static. Set " +
                            "`isManaAbility = true` and `timing = TimingRule.ManaAbility` on the raw " +
                            "ActivatedAbility (the `activatedAbility { manaAbility = true }` builder " +
                            "sets both for you). If the ability genuinely isn't one — it targets, or " +
                            "moves a card to or from a library — say so in lint-allowlist.txt."
                    )
                )
                return@forEachActivatedAbility
            }

            val disqualifier = when {
                movesLibraryCard -> "its cost or effect moves a card to or from a library"
                targets -> "it requires a target"
                isLoyalty -> "it is a loyalty ability"
                else -> return@forEachActivatedAbility
            }
            findings.add(
                CardValidationError.MisflaggedManaAbility(
                    cardName = cardName,
                    message = "'$cardName' has an activated ability flagged `isManaAbility = true` " +
                        "that CR 605.1a disqualifies, because $disqualifier. It is an ordinary " +
                        "activated ability: it must use the stack, be respondable, and be " +
                        "unavailable while paying a cost — but as flagged the engine resolves it " +
                        "off the stack and offers it to the auto-tap solver. Drop `manaAbility = " +
                        "true` (and any explicit `timing = TimingRule.ManaAbility`) so the ability " +
                        "keeps the default instant-speed timing."
                )
            )
        }
    }

    /**
     * True if [ability]'s **cost or effect** moves a card to or from a library — the CR 605.1a
     * disqualifier ("its cost and effect don't move any card to or from a library").
     *
     * Checked by serial name against the *real* vocabulary, because there is no single `Mill` or
     * `SearchLibrary` node to look for: mill, search, exile-the-top and every other library
     * operation is a `GatherCards` → `MoveCollection` pipeline over a `CardSource` /
     * `CardDestination`, so the library-ness lives in a **zone field** on those nodes rather than
     * in the effect's own name. Three tests, in order of how much they have to know:
     *
     * - [LIBRARY_MOVING_NODES] — nodes that move a library card whatever their arguments:
     *   `DrawCards`, `Surveil` (library → graveyard), `Cascade`/`Discover`/`ExileFromTopRepeating`/
     *   `ExileLibraryUntilManaValue`, `PutOnLibraryPositionOfChoice`, and the `AtomMill` cost.
     * - The `AtomExileFrom` cost, which is a move only when its zone is the library — it exiles
     *   from a graveyard or a hand just as often (Molt Tender).
     * - [crossesLibraryBoundary] — the pipeline shapes, where whether a card moves *to or from* a
     *   library is a property of the whole pipeline rather than of any one node.
     *
     * `Scry` is deliberately in none of them: it reorders cards *within* a library and never moves
     * one to or from it, so a scry rider leaves a mana ability a mana ability (Path of Ancestry).
     */
    private fun movesCardToOrFromLibrary(ability: JsonObject): Boolean =
        listOfNotNull(ability["effect"], ability["cost"]).any { tree ->
            ownEffectContains(tree, LIBRARY_MOVING_NODES) ||
                exilesFromLibraryAsCost(tree) ||
                crossesLibraryBoundary(tree)
        }

    /**
     * True if a card *crosses* the library boundary somewhere in [tree] — the pipeline half of
     * [movesCardToOrFromLibrary], and the reason `TopOfLibrary` and `ToZone(Library)` can't simply
     * be listed as library-moving nodes.
     *
     * `CardSource.TopOfLibrary` is the shared gather for mill, exile-the-top, surveil, scry **and
     * look-at-top**, and `CardDestination.ToZone(Library)` is the shared put-back for shuffle-in,
     * put-on-top *and* the same reorders. Either one alone says only that a library was *touched*.
     *
     * So the default is that touching a library at all counts, and exactly one shape is carved out:
     * a **reorder**, where cards come off a library and every one of them goes straight back into
     * it. That is `LibraryPatterns.lookAtTopAndReorder` and the pipeline the compact `Scry` node
     * expands to — flagging those would make the check contradict its own `Scry` carve-out
     * depending only on which spelling the card used. Anything else that leaves the library
     * (mill, `lookAtTopAndKeep`, a search that casts what it finds) and anything that enters one
     * without having come from it (shuffle a graveyard in, put a card from hand on top) crosses.
     *
     * Reading destinations tree-wide rather than per-`MoveCollection` keeps this independent of
     * collection-key bookkeeping: `scryPipeline` re-keys its gather through `SelectFromCollection`
     * into two separate moves, and both still land in the library.
     */
    private fun crossesLibraryBoundary(tree: JsonElement): Boolean {
        val fromLibrary = anyNode(tree) { node, type ->
            type == "TopOfLibrary" || type == "BottomOfLibrary" ||
                (type in ZONE_SOURCE_NODES && namesLibrary(node))
        }
        val toLibrary = anyNode(tree) { node, type -> type == "ToZone" && namesLibrary(node) }
        if (!fromLibrary && !toLibrary) return false

        val toElsewhere = anyNode(tree) { node, type -> type == "ToZone" && !namesLibrary(node) }
        // A cast takes the card to the stack, so a gather it consumes has left the library even
        // though no `ToZone` says so.
        val castsFromCollection = anyNode(tree) { _, type -> type == CAST_FROM_COLLECTION }
        val reorder = fromLibrary && toLibrary && !toElsewhere && !castsFromCollection
        return !reorder
    }

    /** True if [tree] pays an `AtomExileFrom` cost out of a library. */
    private fun exilesFromLibraryAsCost(tree: JsonElement): Boolean =
        anyNode(tree) { node, type -> type == "AtomExileFrom" && namesLibrary(node) }

    /**
     * True if any node in [tree] satisfies [predicate], which receives the node and its serial
     * `type`. Stops at the same boundary as [ownEffectContains]: a granted ability or an embedded
     * token definition that reaches a library is not something *this* resolution does.
     */
    private fun anyNode(tree: JsonElement, predicate: (JsonObject, String?) -> Boolean): Boolean =
        when (tree) {
            is JsonObject ->
                if (isNestedAbilityOrDefinition(tree)) false
                else predicate(tree, (tree["type"] as? JsonPrimitive)?.contentOrNull) ||
                    tree.values.any { anyNode(it, predicate) }
            is JsonArray -> tree.any { anyNode(it, predicate) }
            else -> false
        }

    /** True if [node] names the library in a scalar `zone` member or in a `zones` list. */
    private fun namesLibrary(node: JsonObject): Boolean =
        (node["zone"] as? JsonPrimitive)?.contentOrNull == LIBRARY_ZONE ||
            (node["zones"] as? JsonArray)
                ?.any { (it as? JsonPrimitive)?.contentOrNull == LIBRARY_ZONE } == true

    /** Nodes that move a card to or from a library. See [movesCardToOrFromLibrary]. */
    private val LIBRARY_MOVING_NODES = setOf(
        "DrawCards",
        "Surveil",
        "Cascade",
        "Discover",
        "ExileFromTopRepeating",
        "ExileLibraryUntilManaValue",
        "PutOnLibraryPositionOfChoice",
        "AtomMill",
    )

    /** `CardSource` shapes that name the zone they gather from. See [crossesLibraryBoundary]. */
    private val ZONE_SOURCE_NODES = setOf(
        "FromZone",
        "FromMultipleZones",
    )

    /** Serial name of the effect that casts a gathered card, taking it out of wherever it was. */
    private const val CAST_FROM_COLLECTION = "CastFromCollectionWithoutPayingCost"

    /** `Zone.LIBRARY`'s serial name. */
    private const val LIBRARY_ZONE = "Library"

    /** Every serialized `ActivatedAbility` anywhere in [tree] — the `isManaAbility` member marks one. */
    private fun forEachActivatedAbility(tree: JsonElement, visit: (JsonObject) -> Unit) {
        when (tree) {
            is JsonObject -> {
                if (tree.containsKey("isManaAbility")) visit(tree)
                tree.values.forEach { forEachActivatedAbility(it, visit) }
            }
            is JsonArray -> tree.forEach { forEachActivatedAbility(it, visit) }
            else -> {}
        }
    }

    /**
     * True if any polymorphic `"type"` discriminator in [tree] — or the tree itself, when a
     * no-argument effect encodes as the bare serial name — is one of [names], counting only what
     * *this* resolution does.
     *
     * The recursion stops at a nested ability or embedded card definition, because an effect that
     * merely carries one doesn't perform it: Avatar Roku's "{8}: Create a … Dragon with firebending
     * 4" embeds a token whose attack trigger adds {R}{R}{R}{R}, and the {8} ability adds no mana at
     * all. The same guard keeps a `GrantActivatedAbilityEffect` from being read as though it
     * produced the mana its granted ability will — [forEachActivatedAbility] visits that one on its
     * own terms.
     */
    private fun ownEffectContains(tree: JsonElement, names: Set<String>): Boolean = when (tree) {
        is JsonPrimitive -> tree.isString && tree.contentOrNull in names
        is JsonObject ->
            if (isNestedAbilityOrDefinition(tree)) false
            else (tree["type"] as? JsonPrimitive)?.contentOrNull in names ||
                tree.values.any { ownEffectContains(it, names) }
        is JsonArray -> tree.any { ownEffectContains(it, names) }
    }

    /** A serialized ability or card definition rather than a step of the effect being scanned. */
    private fun isNestedAbilityOrDefinition(tree: JsonObject): Boolean =
        tree.containsKey("script") || tree.containsKey("trigger") ||
            tree.containsKey("isManaAbility") || tree.containsKey("chapter") ||
            (tree["type"] as? JsonPrimitive)?.contentOrNull == "TriggersWhenSpent"

    /**
     * Flag a `Scope.AttachedTo` filter on a card that can never host an attachment.
     *
     * Attach-scope means "the permanent this Aura/Equipment is attached to". The engine reaches it
     * only by walking a host's attachments — `TriggerAbilityResolver` iterates the permanents
     * attached to the entity, and the projection layer resolves the scope the same way. So on a
     * card that is nobody's Aura or Equipment there is no permanent to resolve to and the filter
     * silently matches nothing: the ability compiles, serializes, and does nothing at all.
     *
     * This is how Harmonious Grovestrider shipped with no ward. Its printed "Ward {2}" was authored
     * as `GrantWard(WardCost.Mana("{2}"))`, and `GrantWard.filter` *defaults* to
     * `GroupFilter.attachedCreature()` — the Aura/Equipment shape. Nothing was attached to the
     * Beast, so no ward trigger was ever generated and no `WARD` keyword was ever projected. A
     * creature's own printed ward is `keywordAbility(KeywordAbility.Ward(WardCost.Mana("{N}")))`; the attach-scope
     * default only makes sense on a card that attaches.
     *
     * The default filter is exactly what makes this invisible on inspection: it doesn't appear in
     * the card source *or* the serialized snapshot, so each ability is re-encoded with defaults
     * materialized ([lintJson]) rather than read off the explicit tree.
     *
     * ## What is deliberately *not* flagged
     *
     * Only the card's **printed** static abilities are checked — `script.staticAbilities` and the
     * per-level `classLevels`, on every face. Attach scope nested inside an *effect* is legitimate,
     * because an effect can change what the card is before the filter is ever read: The Irencrag is
     * a Legendary Artifact whose trigger turns it into an Equipment and hands it
     * `ModifyStats(3, 3)` on the default attached scope, which is correct precisely because the
     * grant only applies once it *is* an Equipment. The same goes for abilities an effect gives to
     * some other object — an Aura token minted by `CreateTokenEffect`, say. A printed static
     * ability has no such escape: it describes the card as printed, so its scope has to make sense
     * for the card as printed.
     *
     * Attachability is judged across the whole physical card — either side of a DFC and any
     * [com.wingedsheep.sdk.model.CardFace] counts — so a creature that transforms into an Aura is
     * not flagged for the attach-scope abilities on its other face. Bestow also permits attachment
     * despite the printed creature type: its alternative cast makes the card an Aura — and so does
     * an ability of the card's own that makes it one (`BecomeAuraEffect`, the Fate Reforged Forms).
     */
    private fun checkAttachedScope(
        card: CardDefinition,
        findings: MutableList<CardValidationError>
    ) {
        if (canEverBeAttached(card)) return
        val offends = printedStaticAbilities(card).any { ability ->
            hasAttachedScope(lintJson.encodeToJsonElement(StaticAbility.serializer(), ability))
        }
        if (!offends) return
        findings.add(
            CardValidationError.AttachedScopeGrantOnNonAttachment(
                cardName = card.name,
                message = "'${card.name}' uses a GroupFilter scoped to Scope.AttachedTo " +
                    "(\"enchanted/equipped creature\"), but it is not an Aura, Equipment, or " +
                    "Fortification and has no auraTarget or equipCost — nothing can ever be " +
                    "attached to it, so the filter matches no permanent and the ability is a " +
                    "silent no-op. Note that attach-scope is the *default* filter on the Grant* " +
                    "static abilities, so an omitted filter argument is the usual cause: for a " +
                    "card's own printed keyword use the keyword ability (e.g. " +
                    "keywordAbility(KeywordAbility.Ward(WardCost.Mana(\"{2}\")))), and for a lord-style grant to " +
                    "other permanents pass an explicit battlefield-scoped GroupFilter."
            )
        )
    }

    /** Serial names of the references that read the source's attachment when the effect resolves. */
    private val HOST_REFERENCES =
        setOf("EnchantedCreature", "EquippedCreature", "EnchantedPermanent", "IsAttachedToBySource")

    /** The parts of a triggered ability that mean the creature its trigger saw. */
    private val TRIGGER_BODY_KEYS =
        listOf("effect", "elseEffect", "interveningIf", "targetRequirement", "additionalTargetRequirements")

    /**
     * "Whenever enchanted creature attacks, put a +1/+1 counter on **it**": "it" is the creature the
     * trigger saw, so an ATTACHED-bound trigger may not name the host through [HOST_REFERENCES],
     * which follow the attachment if it moves in response.
     *
     * Not flagged: triggers whose event is not about the host ([namesHostInContext]), since nothing
     * else names the host there — a step trigger ("at the beginning of the upkeep of enchanted
     * creature's controller") even means the host at resolution.
     */
    private fun checkAttachedTriggerHost(
        cardName: String,
        tree: JsonElement,
        findings: MutableList<CardValidationError>
    ) {
        when (tree) {
            is JsonObject -> {
                val trigger = tree["trigger"] as? JsonObject
                val bound = (tree["binding"] as? JsonPrimitive)?.contentOrNull == "ATTACHED"
                if (trigger != null && bound && namesHostInContext(trigger) &&
                    TRIGGER_BODY_KEYS.any { key ->
                        tree[key]?.let { body -> anyNode(body) { _, type -> type in HOST_REFERENCES } } == true
                    }
                ) {
                    findings.add(
                        CardValidationError.AttachedTriggerRereadsHost(
                            cardName = cardName,
                            message = "'$cardName' has a trigger about the enchanted/equipped permanent that " +
                                "names it with EffectTarget.EnchantedCreature/EquippedCreature/" +
                                "EnchantedPermanent, or filters on attachedToBySource(). Those read the attachment as the effect resolves, so " +
                                "an Aura or Equipment that moved in response affects the wrong permanent. " +
                                "Use EffectTarget.TriggeringEntity, EffectTarget.DamageSource for a " +
                                "deals-damage trigger, or triggerCaptured.asTarget(0) for " +
                                "blocksOrBecomesBlocked(by); in a filter, notTriggeringEntity()."
                        )
                    )
                }
                tree.values.forEach { checkAttachedTriggerHost(cardName, it, findings) }
            }
            is JsonArray -> tree.forEach { checkAttachedTriggerHost(cardName, it, findings) }
            else -> {}
        }
    }

    /**
     * Whether an ATTACHED-bound [trigger] hands its resolution the host itself, under some name.
     * The exceptions name only the other object: the activated ability, or the creature a filtered
     * block was about.
     */
    private fun namesHostInContext(trigger: JsonObject): Boolean {
        fun present(field: String) = trigger[field].let { it != null && it !is JsonNull }
        return when (trigger.typeName()) {
            "StepEvent", "AbilityActivatedEvent" -> false
            "BecomesBlockedEvent" ->
                !present("filter") || (trigger["oncePerCombat"] as? JsonPrimitive)?.contentOrNull == "true"
            "BlockEvent" -> !present("attackerFilter")
            else -> true
        }
    }

    /**
     * `Keyword.PROWESS` on its own is display-only: the "+1/+1 whenever you cast a noncreature
     * spell" trigger is added by the `prowess()` builder, not read off the keyword. A card that
     * lists the keyword through `keywords(...)` compiles, shows "Prowess", and never pumps — as
     * thirteen cards across the corpus once did. Checked per face, since each face carries its
     * own keywords and triggers.
     */
    private fun checkProwessTrigger(
        card: CardDefinition,
        findings: MutableList<CardValidationError>
    ) {
        fun missing(keywords: Set<Keyword>, script: CardScript) =
            Keyword.PROWESS in keywords &&
                script.triggeredAbilities.none { it.trigger == Triggers.you.casts(GameObjectFilter.Noncreature).event }

        val offends = missing(card.keywords, card.script) ||
            card.cardFaces.any { missing(it.keywords, it.script) }
        if (offends) {
            findings.add(
                CardValidationError.ProwessWithoutTrigger(
                    cardName = card.name,
                    message = "'${card.name}' has Keyword.PROWESS but no \"whenever you cast a " +
                        "noncreature spell\" trigger, so its prowess is display-only. Use the " +
                        "prowess() builder, which adds both the keyword and the trigger."
                )
            )
        }
        card.backFace?.let { checkProwessTrigger(it, findings) }
    }

    /**
     * `Keyword.CASCADE` is display-only too: the cascade itself is a "when you cast this spell"
     * trigger feeding [Effects.Cascade] (CR 702.85a), written out on the card. Five generated cards
     * listed the keyword alone and never cascaded.
     */
    private fun checkCascadeTrigger(
        card: CardDefinition,
        findings: MutableList<CardValidationError>
    ) {
        fun missing(keywords: Set<Keyword>, script: CardScript) =
            Keyword.CASCADE in keywords &&
                script.triggeredAbilities.none {
                    it.trigger == Triggers.self.isCast().event && it.effect == Effects.Cascade
                }

        val offends = missing(card.keywords, card.script) ||
            card.cardFaces.any { missing(it.keywords, it.script) }
        if (offends) {
            findings.add(
                CardValidationError.CascadeWithoutTrigger(
                    cardName = card.name,
                    message = "'${card.name}' has Keyword.CASCADE but no \"when you cast this spell\" " +
                        "trigger with Effects.Cascade, so its cascade is display-only. Add one per " +
                        "printed instance of cascade."
                )
            )
        }
        card.backFace?.let { checkCascadeTrigger(it, findings) }
    }

    /** Serial names of the grants only read as a top-level static or inside a `GrantStaticAbility`. */
    private val UNPROJECTED_GRANTS = setOf("GrantActivatedAbility", "GrantTriggeredAbility")

    /**
     * A `CompositeStaticAbility` is read through the layers, and the readers of activated and
     * triggered grants don't look inside one. A bare grant there does nothing, which is how
     * Goddric, Cloaked Reveler never offered his "{R}: Dragons you control get +1/+0".
     */
    private fun checkCompositeAbilityGrants(
        cardName: String,
        tree: JsonElement,
        findings: MutableList<CardValidationError>
    ) {
        /** [part] without the conditions around it. */
        fun gated(part: JsonElement): JsonObject? {
            val node = part as? JsonObject ?: return null
            return if (node.typeName() == "ConditionalStaticAbility") node["ability"]?.let(::gated) else node
        }
        when (tree) {
            is JsonObject -> {
                if (tree.typeName() == "CompositeStaticAbility") {
                    val bare = (tree["abilities"] as? JsonArray).orEmpty()
                        .mapNotNull { gated(it)?.typeName() }.filter { it in UNPROJECTED_GRANTS }
                    for (grant in bare) findings.add(
                        CardValidationError.UnreadAbilityGrantInComposite(
                            cardName = cardName,
                            message = "'$cardName' has a bare $grant inside a CompositeStaticAbility, " +
                                "where nothing reads it, so the ability does nothing. Write an activated " +
                                "ability as GrantStaticAbility(GrantActivatedAbility(ability, " +
                                "GroupFilter.source()), group), and a triggered one as a static ability of its own."
                        )
                    )
                }
                tree.values.forEach { checkCompositeAbilityGrants(cardName, it, findings) }
            }
            is JsonArray -> tree.forEach { checkCompositeAbilityGrants(cardName, it, findings) }
            else -> {}
        }
    }

    /**
     * Flag `Player.Candidate` outside the places where the engine binds it: a target requirement's
     * `restriction`, an object filter's card predicates (the object's controller), and the condition
     * of a `PlayersCantCastSpells`. Anywhere else it resolves to no player at all. Loops and counts
     * over players rebind `Player.You` instead, and that is the mix-up this catches: "no opponent has
     * more life than that player" written as `greatestAmongPlayers(lifeTotal(Player.Candidate), …)`
     * compares with 0 and always holds.
     */
    private fun checkUnboundCandidates(
        cardName: String,
        tree: JsonElement,
        bound: Boolean,
        findings: MutableList<CardValidationError>
    ) {
        when (tree) {
            is JsonObject -> {
                if (!bound && tree.typeName() == "Candidate") findings.add(
                    CardValidationError.UnboundCandidate(
                        cardName = cardName,
                        message = "'$cardName' uses Player.Candidate where no candidate is being considered, so it " +
                            "names no player. Inside a loop or count over players, the visited player is Player.You."
                    )
                )
                for ((field, value) in tree) {
                    val binds = field == "restriction" || field == "cardPredicates" ||
                        (field == "condition" && tree.typeName() == "PlayersCantCastSpells")
                    checkUnboundCandidates(cardName, value, bound || binds, findings)
                }
            }
            is JsonArray -> tree.forEach { checkUnboundCandidates(cardName, it, bound, findings) }
            else -> {}
        }
    }

    /**
     * The card's printed static abilities across every face — the ones that describe the card as
     * printed, and so must make sense for the card as printed. Class levels count: an unlocked
     * level's statics are printed on the Class, just gated behind the level.
     */
    private fun printedStaticAbilities(card: CardDefinition): List<StaticAbility> = buildList {
        fun addFrom(script: CardScript) {
            addAll(script.staticAbilities)
            script.classLevels.forEach { addAll(it.staticAbilities) }
        }
        addFrom(card.script)
        card.cardFaces.forEach { addFrom(it.script) }
        card.backFace?.let { addAll(printedStaticAbilities(it)) }
    }

    /** True if any face of the physical card can host an attachment. */
    private fun canEverBeAttached(card: CardDefinition): Boolean {
        fun attaches(typeLine: TypeLine, script: CardScript) =
            typeLine.isAura || typeLine.isEquipment || typeLine.isFortification ||
                // A card can carry the target/cost without the subtype; CardValidator reports that
                // mismatch on its own, and this check has no business double-reporting it.
                script.auraTarget != null ||
                // "When this enchantment enters, it becomes an Aura with enchant creature" (the Fate
                // Reforged Forms): an ability of its own makes the card an Aura, so its printed
                // "enchanted creature has …" statics apply once that ability attaches it.
                (script.triggeredAbilities.map { it.effect } + script.activatedAbilities.map { it.effect }).any {
                    ownEffectContains(lintJson.encodeToJsonElement(Effect.serializer(), it), BECOMES_AURA)
                }

        if (attaches(card.typeLine, card.script) || card.equipCost != null ||
            card.keywordAbilities.any { it is KeywordAbility.Bestow }) return true
        if (card.cardFaces.any { face ->
                attaches(face.typeLine, face.script)
            }) return true
        return card.backFace?.let { canEverBeAttached(it) } ?: false
    }

    /**
     * True if any `"scope"` member anywhere in [tree] is `AttachedTo`. `Scope` is a sealed
     * hierarchy of `data object`s, which encode as the bare string `"AttachedTo"`; the object form
     * is accepted too so a future `Scope` variant carrying data doesn't slip past.
     */
    private fun hasAttachedScope(tree: JsonElement): Boolean = when (tree) {
        is JsonObject -> {
            val scope = tree["scope"]
            val isAttached = when (scope) {
                is JsonPrimitive -> scope.contentOrNull == ATTACHED_TO
                is JsonObject -> (scope["type"] as? JsonPrimitive)?.contentOrNull == ATTACHED_TO
                else -> false
            }
            // A GrantStaticAbility's inner ability is read relative to each *holder*, not this card:
            // Bludgeon Brawl hands its artifacts "Equipped creature gets +X/+0", attach-scoped to
            // the artifact once it is an Equipment. Only the grant's own filter speaks for the card.
            if ((tree["type"] as? JsonPrimitive)?.contentOrNull == GRANT_STATIC_ABILITY) {
                isAttached || tree["filter"]?.let { hasAttachedScope(it) } == true
            } else {
                isAttached || tree.values.any { hasAttachedScope(it) }
            }
        }
        is JsonArray -> tree.any { hasAttachedScope(it) }
        else -> false
    }

    /**
     * The shapes of an opponent-chosen target on a spell that no cast could announce: beside modes
     * (a modal spell takes only its modes' targets), with a variable number of targets (the two
     * players' picks are matched up by fixed counts), or two `ControllingOpponent` targets.
     */
    private fun checkOpponentChosenSpellTargets(card: CardDefinition, findings: MutableList<CardValidationError>) {
        val scripts = listOf(card.script) + card.cardFaces.map { it.script } + listOfNotNull(card.backFace?.script)
        for (script in scripts) {
            val requirements = script.targetRequirements
            val theirs = requirements.filter {
                it.chooser == TargetChooser.Opponent || it.chooser == TargetChooser.ControllingOpponent ||
                    it.chooser == TargetChooser.OpponentControllingFirstTarget
            }
            if (theirs.isEmpty()) continue
            val problem = when {
                script.spellEffect is ModalEffect -> "beside a modal effect, whose modes' targets replace it"
                requirements.any { it.minCount != it.count || it.optional || it.unlimited } ->
                    "beside a requirement with a variable number of targets"
                theirs.count { it.chooser == TargetChooser.ControllingOpponent } > 1 ->
                    "twice as TargetChooser.ControllingOpponent; a spell takes at most one"
                else -> continue
            }
            findings.add(
                CardValidationError.UnsupportedOpponentChooser(
                    cardName = card.name,
                    message = "'${card.name}' uses a target of an opponent's choice $problem. The cast could never announce it."
                )
            )
        }
    }

    /**
     * Flag a [com.wingedsheep.sdk.scripting.targets.TargetChooser] requirement in a context the
     * engine doesn't route to that chooser. Each chooser is honored by particular announcement
     * paths, and in the wrong context the controller would silently choose the target instead — so
     * catch it at card load rather than mis-resolve:
     *
     * - `Opponent` ("… of an opponent's choice") — activated and triggered abilities, and the
     *   printed targets of a non-modal spell. These announcement paths pin the deciding opponent
     *   before raising the target decision (with more than one opponent, the controller picks
     *   which); a mode, a kicker or cleave variant and an Aura's enchant target don't.
     * - `ControllingOpponent` ("… of an opponent's choice they control") — the same paths.
     * - `TriggeringPlayer` / `DefendingPlayer` / `ControllerOfTriggeringEntity` — triggered abilities only,
     *   since each uses the trigger context.
     * - `Random` ("… chosen at random") — activated or triggered abilities: both announcement
     *   paths draw the target.
     *
     * Walks the JSON tree carrying which ability subtree we're inside, so the check covers every
     * container structurally (granted abilities, class levels, token abilities) regardless of which
     * field name holds the requirement (`targetRequirement`, `targetRequirements`,
     * `additionalTargetRequirements`, …). The match is anchored on the type discriminator of the
     * [TargetRequirement]s that carry a `TargetChooser`, so this can't collide with the unrelated
     * `chooser` field on pipeline selection steps (`Chooser`, which has its own honored `Opponent`
     * value).
     */
    private fun checkOpponentChoosers(
        cardName: String,
        element: JsonElement,
        withinActivatedAbility: Boolean,
        findings: MutableList<CardValidationError>,
        withinTriggeredAbility: Boolean = false,
        withinSpellTargets: Boolean = false,
        parentKey: String? = null
    ) {
        when (element) {
            is JsonObject -> {
                val type = (element["type"] as? JsonPrimitive)?.contentOrNull
                val chooser = (element["chooser"] as? JsonPrimitive)?.contentOrNull
                if (type in CHOOSER_BEARING_TARGET_TYPES) {
                    val misplaced = when (chooser) {
                        "Opponent", "ControllingOpponent" ->
                            !withinActivatedAbility && !withinTriggeredAbility && !withinSpellTargets
                        "OpponentControllingFirstTarget" -> !withinActivatedAbility && !withinSpellTargets
                        "Random" -> !withinActivatedAbility && !withinTriggeredAbility
                        "TriggeringPlayer", "DefendingPlayer", "ControllerOfTriggeringEntity" -> !withinTriggeredAbility
                        else -> false
                    }
                    if (misplaced) {
                        val expected = when (chooser) {
                            "Opponent", "ControllingOpponent" -> "a non-modal spell's own targets or an activated or triggered ability"
                            "OpponentControllingFirstTarget" -> "a non-modal spell or an activated ability"
                            "Random" -> "an activated or triggered ability"
                            else -> "a triggered ability"
                        }
                        // Name the printed wording, not just the enum: that is what lets an author
                        // recognise the clause they were modelling.
                        val wording = when (chooser) {
                            "Opponent" -> "… of an opponent's choice"
                            "ControllingOpponent" -> "… of an opponent's choice they control"
                            "OpponentControllingFirstTarget" -> "that opponent chooses target …"
                            "TriggeringPlayer" -> "that player … of their choice"
                            "DefendingPlayer" -> "… of defending player's choice"
                            "Random" -> "target … chosen at random"
                            else -> "its controller chooses target …"
                        }
                        findings.add(
                            CardValidationError.UnsupportedOpponentChooser(
                                cardName = cardName,
                                message = "'$cardName' uses a TargetChooser.$chooser " +
                                    "(\"$wording\") target outside $expected. Only $expected " +
                                    "routes that selection to the named player; here the " +
                                    "controller would silently choose the target instead. Move it " +
                                    "there or drop the chooser."
                            )
                        )
                    }
                }
                for ((key, value) in element) {
                    checkOpponentChoosers(
                        cardName,
                        value,
                        withinActivatedAbility || key == "activatedAbilities" || key == "addedActivatedAbilities",
                        findings,
                        withinTriggeredAbility ||
                            key == "triggeredAbilities" || key == "addedTriggeredAbilities" ||
                            key == "stateTriggeredAbilities" ||
                            (type == "ReflexiveTrigger" && key == "reflexiveTargetRequirements"),
                        // A card's or face's `script.targetRequirements` — not a mode's, a kicked
                        // or cleaved variant's, or an Aura's enchant target.
                        withinSpellTargets || (parentKey == "script" && key == "targetRequirements"),
                        parentKey = key
                    )
                }
            }
            is JsonArray -> element.forEach {
                checkOpponentChoosers(
                    cardName, it, withinActivatedAbility, findings, withinTriggeredAbility, withinSpellTargets
                )
            }
            else -> {}
        }
    }

    /**
     * A [com.wingedsheep.sdk.scripting.targets.TargetObject] whose dynamic target count says
     * something no Oracle text does. "X target creatures" is exactly X (`dynamicMinCount` and
     * `dynamicMaxCount` both X — the DSL's `targets(filter, exactly = X)`); "up to X target
     * creatures" is `dynamicMaxCount` with `optional = true`; "any number of …" with a cap is
     * `dynamicMaxCount` with `unlimited = true`. Three other shapes are rejected:
     *
     * - `dynamicMaxCount` alone, neither optional nor unlimited — a floor of the static `minCount`
     *   (one) under a dynamic cap, "one to X targets", which no card prints. It is what "X target"
     *   used to be approximated as, and it made X = 0 uncastable.
     * - `dynamicMinCount` without `dynamicMaxCount` — a floor with no cap.
     * - `dynamicMinCount` with `optional` or `unlimited` — a floor the flag then waives.
     */
    private fun checkDynamicTargetCounts(
        cardName: String,
        element: JsonElement,
        findings: MutableList<CardValidationError>,
    ) {
        when (element) {
            is JsonObject -> {
                if ((element["type"] as? JsonPrimitive)?.contentOrNull in DYNAMIC_COUNT_TARGET_TYPES) {
                    fun present(field: String) = element[field]?.takeIf { it !is JsonNull } != null
                    fun flag(field: String) = (element[field] as? JsonPrimitive)?.contentOrNull == "true"
                    val max = present("dynamicMaxCount")
                    val min = present("dynamicMinCount")
                    val waived = flag("optional") || flag("unlimited")
                    val ownerCountConflict = present("ownerDistribution") &&
                        (max || min || waived ||
                            (element["count"] as? JsonPrimitive)?.contentOrNull?.let { it != "1" } == true ||
                            (element["minCount"] as? JsonPrimitive)?.contentOrNull?.let { it != "1" } == true)
                    val problem = when {
                        ownerCountConflict -> "ownerDistribution alongside another target-count input"
                        min && !max -> "a dynamicMinCount without a dynamicMaxCount"
                        min && waived -> "a dynamicMinCount alongside optional/unlimited, which waive it"
                        max && !min && !waived ->
                            "a dynamicMaxCount that is neither exact nor optional (\"one to X targets\")"
                        else -> null
                    }
                    if (problem != null) {
                        findings.add(
                            CardValidationError.AmbiguousDynamicTargetCount(
                                cardName = cardName,
                                message = if (ownerCountConflict) {
                                    "'$cardName' has ownerDistribution alongside another count input. " +
                                        "ownerDistribution is the whole count; use UP_TO_ONE for optional per-owner targets."
                                } else "'$cardName' has a target requirement with $problem. Spell " +
                                    "\"X target …\" as targets(filter, exactly = X) and \"up to X target …\" " +
                                    "as optional = true with dynamicMaxCount = X."
                            )
                        )
                    }
                }
                element.values.forEach { checkDynamicTargetCounts(cardName, it, findings) }
            }
            is JsonArray -> element.forEach { checkDynamicTargetCounts(cardName, it, findings) }
            else -> {}
        }
    }

    /**
     * The [com.wingedsheep.sdk.scripting.targets.TargetRequirement] type discriminators that carry
     * a `chooser` field. Keep in step with the SDK: a requirement that gains a `chooser` and is
     * missing here is silently exempt from [checkOpponentChoosers].
     */
    private val CHOOSER_BEARING_TARGET_TYPES = setOf("AnyTarget", "TargetObject", "TargetOpponent")

    /** Target requirements that carry a dynamic count (`dynamicMaxCount`) in their serialized form. */
    private val DYNAMIC_COUNT_TARGET_TYPES = setOf("AnyTarget", "TargetObject")

    // =========================================================================================
    // Namespaces and registries
    // =========================================================================================

    internal enum class Space(val displayName: String) {
        COLLECTION("collection"),
        NUMBER("stored number"),
        CHOSEN("chosen value"),
        STRING_LIST("stored string list"),
        SUBTYPE_GROUPS("stored subtype groups"),
        CAST_CAPTURE("cast-time capture"),
    }

    private enum class Kind { READ, WRITE, IGNORE }

    private data class Classification(val kind: Kind, val space: Space)

    private fun read(space: Space) = Classification(Kind.READ, space)
    private fun write(space: Space) = Classification(Kind.WRITE, space)
    private val ignored = Classification(Kind.IGNORE, Space.COLLECTION)

    /**
     * `(type discriminator | null, field name)` → how that field participates in dataflow.
     * A `null` type matches any node (for fields on non-polymorphic classes, which carry no
     * discriminator — e.g. `CastTimeCapture.captureName`, `GroupFilter.chosenSubtypeKey`). Type-keyed
     * entries win over field-keyed ones.
     */
    private val dataflowFields: Map<Pair<String?, String>, Classification> = buildMap {
        put("EmitScriedEvent" to "gatherCollection", read(Space.COLLECTION))
        put("EmitScriedEvent" to "bottomCollection", read(Space.COLLECTION))
        // --- Writers -------------------------------------------------------------------------
        put("SecretEntityChoice" to "storeMostChosen", write(Space.COLLECTION))
        put("AddCountersOfChosenKind" to "storePlacementsAs", write(Space.COLLECTION))
        put("IterationSpace.KeywordCounterKinds" to "cards", read(Space.COLLECTION))
        put("GatherCards" to "storeAs", write(Space.COLLECTION))
        put("CaptureControllers" to "storeAs", write(Space.COLLECTION))
        put("StorePlayer" to "storeAs", write(Space.COLLECTION))
        put("AnyPlayerMayPay" to "storePayerAs", write(Space.COLLECTION))
        put("GatherSubtypes" to "storeAs", write(Space.SUBTYPE_GROUPS))
        put("GatherUntilMatch" to "storeMatch", write(Space.COLLECTION))
        put("GatherUntilMatch" to "storeRevealed", write(Space.COLLECTION))
        put("SelectFromCollection" to "storeSelected", write(Space.COLLECTION))
        put("SelectFromCollection" to "storeRemainder", write(Space.COLLECTION))
        put("ChoosePile" to "storeChosenAs", write(Space.COLLECTION))
        put("ChoosePile" to "storeOtherAs", write(Space.COLLECTION))
        put("ShufflePile" to "storeAs", write(Space.COLLECTION))
        put("MoveCollection" to "storeMovedAs", write(Space.COLLECTION))
        put("SelectTarget" to "storeAs", write(Space.COLLECTION))
        put("FlipOntoBattlefield" to "storeTouchedAs", write(Space.COLLECTION))
        put("FilterCollection" to "storeMatching", write(Space.COLLECTION))
        put("FilterCollection" to "storeNonMatching", write(Space.COLLECTION))
        put("ExileLibraryUntilManaValue" to "storeAs", write(Space.COLLECTION))
        // A subgame (CR 729) publishes the players who didn't win it for its `afterSubgame` text
        // (Shahrazad's "each player who doesn't win the subgame loses half their life").
        put("PlaySubgame" to "nonWinners", write(Space.COLLECTION))
        // The contest publishes the winning *player* as a one-entry collection and every card it
        // exiled, in every round, as another.
        put("ExileTopCardContest" to "storeWinnerAs", write(Space.COLLECTION))
        put("ExileTopCardContest" to "storeExiledAs", write(Space.COLLECTION))
        // Clash (CR 701.30) publishes its outcome the same way ExileTopCardContest does: the
        // clashing player's revealed card lands here iff they won, and the collection stays empty
        // on a loss or a tie. `Patterns.Mechanic.clash` reads it back through
        // SuccessCriterion.CollectionNonEmpty, which is the "If you win, ..." rider.
        put("Clash" to "storeWonAs", write(Space.COLLECTION))
        put("Discover" to "storeDiscoveredAs", write(Space.COLLECTION))
        put("CopyCardIntoCollection" to "storeAs", write(Space.COLLECTION))
        put("CopyTargetSpell" to "storeCopiesAs", write(Space.COLLECTION))
        put("CopyCardIntoCollection" to "namedBy", read(Space.CHOSEN))
        put("CopyCollectionIntoCollection" to "storeAs", write(Space.COLLECTION))
        put("ForcePlay" to "storePlayedTo", write(Space.COLLECTION))
        put("CastFromCollectionWithoutPayingCost" to "storeCastTo", write(Space.COLLECTION))
        put("CastAnyNumberFromCollectionWithoutPayingCost" to "storeCastTo", write(Space.COLLECTION))
        put("CounterAllOnStack" to "storeCountAs", write(Space.COLLECTION))
        put("Counter" to "storeCounteredAs", write(Space.COLLECTION))
        put("Behold" to "storeAs", write(Space.COLLECTION))
        put("ChooseEntity" to "storeAs", write(Space.COLLECTION))
        put("ChooseOnePerCategory" to "storeAs", write(Space.COLLECTION))
        // Permanents proliferate gave a counter to (Ripples of Potential).
        put("Proliferate" to "storeAs", write(Space.COLLECTION))
        put("PutSticker" to "storeVowelsAs", write(Space.NUMBER))
        put("StoreNumber" to "name", write(Space.NUMBER))
        put("FlipCoins" to "storeHeadsAs", write(Space.NUMBER))
        put("FlipCoinsUntilLoss" to "storeWinsAs", write(Space.NUMBER))
        put("Vote" to "storeBallotsAs", write(Space.COLLECTION))
        put("Vote" to "from", read(Space.COLLECTION))
        put("Vote" to "storeWinnersAs", write(Space.COLLECTION))
        put("Goad" to "storeGoadedAs", write(Space.COLLECTION))
        put("RollDice" to "storeHighestPlayersAs", write(Space.COLLECTION))
        put("SecretNumberChoice" to "storeHighestPlayers", write(Space.COLLECTION))
        put("RollDice" to "storeTotalAs", write(Space.NUMBER))
        put("RollDice" to "storeDistinctAs", write(Space.NUMBER))
        put("PlayerGuessesConditionEffect" to "storeGuessedRightAs", write(Space.NUMBER))
        put("ForEachCapturedController" to "countVariable", write(Space.NUMBER))
        put("DrawUpTo" to "storeNotDrawnAs", write(Space.NUMBER))
        put("LoseLife" to "storeLostAs", write(Space.NUMBER))
        put("Fight" to "excessDamageVariable", write(Space.NUMBER))
        put("DealDamage" to "excessDamageVariable", write(Space.NUMBER))
        put("DealDamage" to "damageDealtVariable", write(Space.NUMBER))
        put("DealDamage" to "storeDamagedAs", write(Space.COLLECTION))
        put("DividedDamage" to "storeDamagedAs", write(Space.COLLECTION))
        put("PayCounters" to "storeAmountAs", write(Space.NUMBER))
        put("LoseUnspentMana" to "storeAmountAs", write(Space.NUMBER))
        put("RemoveCountersFromAmong" to "storeAmountAs", write(Space.NUMBER))
        put("CollectEvidenceChosenAmount" to "storeAmountAs", write(Space.NUMBER))
        put("ChooseSpellCastThisTurn" to "storeDamageDealtAs", write(Space.NUMBER))
        put("PayManaCostRepeatedly" to "storeCountAs", write(Space.NUMBER))
        put("ChooseOption" to "storeAs", write(Space.CHOSEN))
        put("NoteCreatureType" to "storeAs", write(Space.CHOSEN))
        put("StoreCardName" to "storeAs", write(Space.CHOSEN))
        put("EachPlayerChoosesCreatureType" to "storeAs", write(Space.STRING_LIST))
        put(null to "captureName", write(Space.CAST_CAPTURE)) // CastTimeCapture (no discriminator)

        // --- Readers -------------------------------------------------------------------------
        for (type in listOf(
            "SecretEntityChoice", "CaptureControllers", "GatherSubtypes", "RevealCollection", "SelectFromCollection",
            "ChoosePile", "MoveCollection", "GrantMayPlayFromExile", "GrantPlayWithoutPayingCost",
            "MakePlotted",
            "GrantPlayWithAdditionalCost", "GrantPlayWithCostIncrease", "FilterCollection",
            "ChooseOnePerCategory",
            "StoreCardName", "ForcePlay", "CastFromCollectionWithoutPayingCost", "PlayFromCollectionWithoutPayingCost",
            "CastAnyNumberFromCollectionWithoutPayingCost", "ExileFromStorage",
            "CopyCollectionIntoCollection", "RecordChosenLinkedExile", "LinkCollectionToPermanent", "RecordSourceObjects",
            "PairWithSource", "EmitChampionedEvent", "EnchantPutOntoBattlefield", "AttachToChosenHost",
        )) put(type to "from", read(Space.COLLECTION))
        put("GrantCantBeBlockedExceptByCollection" to "collection", read(Space.COLLECTION))
        put("CopyForOtherPossibleTargets" to "collection", read(Space.COLLECTION))
        put("CopyForOtherPossibleTargets" to "storeCandidatesAs", write(Space.COLLECTION))
        put("CantAttackGroup" to "exceptCollection", read(Space.COLLECTION))
        put("AggregateBattlefield" to "withinCollection", read(Space.COLLECTION))
        put("ChoosePile" to "pileA", read(Space.COLLECTION))
        put("ChoosePile" to "pileB", read(Space.COLLECTION))
        put("ForEachCapturedController" to "collection", read(Space.COLLECTION))
        put("ForEachCapturedController" to "originalCollection", read(Space.COLLECTION))
        put("ForEachCapturedController" to "controllerSnapshot", read(Space.COLLECTION))
        put("IterationSpace.Collection" to "collection", read(Space.COLLECTION))
        put("InCollection" to "collection", read(Space.COLLECTION)) // Player.InCollection
        put("InStoredCollection" to "key", read(Space.COLLECTION)) // GameObjectFilter.inCollection
        put("ConditionalOnCollection" to "collection", read(Space.COLLECTION))
        put("CollectionContainsMatch" to "collection", read(Space.COLLECTION))
        put("CollectionSharesCardType" to "collection", read(Space.COLLECTION))
        put("SuccessCriterion.CollectionNonEmpty" to "name", read(Space.COLLECTION))
        put("FromVariable" to "variableName", read(Space.COLLECTION))
        put("PipelineTarget" to "collectionName", read(Space.COLLECTION))
        put("ControllerOfPipelineTarget" to "collectionName", read(Space.COLLECTION))
        put("StoredCardManaValue" to "collectionName", read(Space.COLLECTION))
        put("SumOfCollection" to "collectionName", read(Space.COLLECTION))
        put("TallyInCollection" to "collectionName", read(Space.COLLECTION))
        put("RetargetChooser.OwnerOfStored" to "collectionName", read(Space.COLLECTION))
        put("TapUntapCollection" to "collectionName", read(Space.COLLECTION))
        put("PhaseOut" to "collectionName", read(Space.COLLECTION))
        put("AddCountersToCollection" to "collectionName", read(Space.COLLECTION))
        put("DealDamagePerEntityInZone" to "collectionName", read(Space.COLLECTION))
        put("DistributeDamageAmongCollection" to "collectionName", read(Space.COLLECTION))
        put("DistinctEntitiesInCollections" to "collections", read(Space.COLLECTION))
        put("DistinctCardTypesInCollections" to "collections", read(Space.COLLECTION))
        put("DistinctNamesInCollections" to "collections", read(Space.COLLECTION))
        put("ShufflePile" to "from", read(Space.COLLECTION))
        put("ExcludeOtherCollection" to "otherCollectionName", read(Space.COLLECTION))
        put("VariableReference" to "variableName", read(Space.NUMBER))
        put("NameEqualsChosen" to "variableName", read(Space.CHOSEN))
        put("CardTypeEqualsChosen" to "variableName", read(Space.CHOSEN))
        put("HasSubtypeFromVariable" to "variableName", read(Space.CHOSEN))
        put("YouControlMostOfChosenType" to "chosenValueKey", read(Space.CHOSEN))
        put(null to "chosenSubtypeKey", read(Space.CHOSEN)) // GroupFilter (no discriminator)
        put("HasSubtypeInStoredList" to "listName", read(Space.STRING_LIST))
        put("ExcludeSubtypesFromStored" to "storedKey", read(Space.STRING_LIST))
        put("HasSubtypeInEachStoredGroup" to "groupName", read(Space.SUBTYPE_GROUPS))
        put("CapturedAtCast" to "captureName", read(Space.CAST_CAPTURE))
        // "becomes the chosen type/color" effects reading a ChooseOption result.
        for (type in listOf("SetCreatureSubtypes", "AddCreatureType", "AddSubtype", "SetLandType")) {
            put(type to "fromChosenValueKey", read(Space.CHOSEN))
        }
    }

    /**
     * Field names that *look like* dataflow references. A string-valued field with one of these
     * names on a node whose `(type, field)` is not in [dataflowFields] is a hygiene error: either
     * classify it (READ/WRITE) or list it as IGNORE. Deliberately narrow — generic names (`name`,
     * `key`, `id`) are classified per-type only.
     */
    private val candidateFieldNames = setOf(
        "from", "collection", "collectionName", "collections", "originalCollection",
        "controllerSnapshot", "pileA", "pileB", "variableName", "otherCollectionName",
        "storedKey", "groupName", "listName", "chosenValueKey", "chosenSubtypeKey",
        "countVariable", "flag", "captureName", "exceptCollection", "withinCollection",
    )

    private fun isStoreField(field: String) =
        field == "storeAs" || (field.startsWith("store") && field.length > 5 && field[5].isUpperCase())

    /** Known non-dataflow uses of candidate names — `(type, field)` pairs that are fine as-is. */
    private val hygieneExempt: Set<Pair<String, String>> = setOf(
        // EventPattern zone fields ("from"/"to" zones on zone-change triggers) are Zone enums.
        "ZoneChangeEvent" to "from",
    )

    /** Implicit accesses keyed by node type — participation not visible as a string field. */
    private fun implicitAccesses(type: String?, obj: JsonObject): List<Pair<Kind, Pair<Space, String>>> =
        when {
            type == "RollDice" ->
                (obj["storeResultsAs"] as? JsonArray).orEmpty().map { Kind.WRITE to (Space.NUMBER to it.jsonPrimitive.content) } +
                    (obj["resultCounts"] as? JsonObject)?.keys.orEmpty().map { Kind.WRITE to (Space.NUMBER to it) } +
                    (obj["parityCounts"] as? JsonObject)?.keys.orEmpty().map { Kind.WRITE to (Space.NUMBER to it) }
            type == "SecretWordChoice" ->
                (obj["storeChoosers"] as? JsonObject)?.keys.orEmpty().map { Kind.WRITE to (Space.COLLECTION to it) }
            type == "Vote" ->
                (obj["voteCounts"] as? JsonObject)?.keys.orEmpty().map { Kind.WRITE to (Space.NUMBER to it) } +
                    (obj["storeVoters"] as? JsonObject)?.keys.orEmpty().map { Kind.WRITE to (Space.COLLECTION to it) }
            type == "ChooseCreatureType" ->
                listOf(Kind.WRITE to (Space.CHOSEN to "chosenCreatureType"))
            // Paying "Reveal the creature type you chose" publishes the source's secret note into
            // the ability's own resolution under the well-known key, so the ability's effect can
            // test its target against it (A Killer Among Us). The write lives on the *cost*, not on
            // any effect step, which is why it has to be declared here.
            type == "AtomRevealNotedCreatureType" ->
                listOf(Kind.WRITE to (Space.CHOSEN to "chosenCreatureType"))
            type == "SelectFromCollection" &&
                (obj["matchChosenCreatureType"] as? JsonPrimitive)?.contentOrNull == "true" ->
                listOf(Kind.READ to (Space.CHOSEN to "chosenCreatureType"))
            // Guile's counter replacement hands the card it exiled to its `then` rider under this
            // well-known name (the engine seeds it when the rider runs).
            type == "ReplaceLifeGainWith" ->
                listOf(Kind.WRITE to (Space.NUMBER to com.wingedsheep.sdk.scripting.ReplaceLifeGainWith.AMOUNT))
            type == "ExileCounteredSpellInstead" ->
                listOf(
                    Kind.WRITE to (
                        Space.COLLECTION to com.wingedsheep.sdk.scripting.ExileCounteredSpellInstead.EXILED_CARD
                        )
                )
            // Token executors publish the created tokens' ids under this well-known name so
            // sibling steps can address them via PipelineTarget(CREATED_TOKENS, i).
            type == "CreateToken" || type == "CreatePredefinedToken" ||
                type == "CreateTokenCopyOfTarget" || type == "CreateTokenCopyOfChosenPermanent" ->
                listOf(Kind.WRITE to (Space.COLLECTION to "createdTokens"))
            // Amass publishes the Army it chose under this well-known name (CR 701.47c), so a
            // sibling step can address "the amassed Army" as EffectTarget.AmassedArmy — to read
            // it (Foray of Orcs' damage equal to its power) or to act on it (Goblin Plate Mail's
            // "then attach this Equipment to the amassed Army").
            type == "Amass" ->
                listOf(
                    Kind.WRITE to (
                        Space.COLLECTION to com.wingedsheep.sdk.scripting.targets
                            .EffectTarget.AmassedArmy.STORAGE_KEY
                        ),
                )
            // The scry / surveil macros are opaque nodes on the card, but the engine expands each
            // into a Gather → Select → Move pipeline (LibraryPatterns.scryPipeline /
            // surveilPipeline) whose selected/remainder collections seed the *same* EffectContext.
            // Sibling effects can therefore read the cards kept on top / put below — e.g. Starving
            // Revenant draws and drains per card left on top via
            // DistinctEntitiesInCollections("toTop"). Surface those writes so such reads resolve
            // instead of looking unwired. (Collection names mirror the two pipelines above.)
            type == "Scry" ->
                listOf(
                    Kind.WRITE to (Space.COLLECTION to "toBottom"),
                    Kind.WRITE to (Space.COLLECTION to "toTop"),
                )
            type == "Surveil" ->
                listOf(
                    Kind.WRITE to (Space.COLLECTION to "toGraveyard"),
                    Kind.WRITE to (Space.COLLECTION to "toTop"),
                )
            // Each loop folds a body-local collection into an aggregate read after the loop.
            type == "ForEach" || type == "ForEachCapturedController" || type == "RepeatWhile" -> {
                val reducers = obj["collectCollections"] as? JsonObject
                if (reducers == null) emptyList() else reducers.flatMap { (localName, aggregateValue) ->
                    val aggregateName = (aggregateValue as? JsonPrimitive)?.contentOrNull
                    if (aggregateName == null) emptyList() else listOf(
                        Kind.READ to (Space.COLLECTION to localName),
                        Kind.WRITE to (Space.COLLECTION to aggregateName),
                    )
                }
            }
            else -> emptyList()
        }

    // =========================================================================================
    // Choice slots
    // =========================================================================================

    /** Node types that declare one or more slots just by being present. */
    private val slotDeclarers: Map<String, List<String>> = mapOf(
        "Sneak" to listOf("SNEAK"),
        "Ninjutsu" to listOf("SNEAK"),
        // Web-slinging (CR 702.188): the engine stamps both the "was web-slung" flag and the
        // returned creature's mana value when the web-slinging cost is paid (see StackResolver).
        "WebSlinging" to listOf("WEB_SLUNG", "WEB_SLUNG_RETURNED_MV"),
        // Mayhem (CR 702.187): the engine stamps the "mayhem cost was paid" flag on a resolved
        // permanent / into the resolution context when the Mayhem cost is paid (see StackResolver).
        "Mayhem" to listOf("MAYHEM_CAST"),
        // Escape (CR 702.138b): an escape-cast permanent is stamped "escaped" (see PermanentEntry).
        "Escape" to listOf("ESCAPED"),
        // Foretell (CR 702.143c): a spell cast from exile as a foretold card is stamped "foretold"
        // (see CastSpellHandler.foretoldChoice), read back by Conditions.WasForetold.
        "Foretell" to listOf("FORETOLD"),
        // Madness (CR 702.35): a spell cast from exile for its madness cost is stamped "madness
        // cost was paid" (see CastSpellHandler.madnessChoice), read by Conditions.MadnessCostWasPaid.
        "Madness" to listOf("MADNESS_CAST"),
        // Surge (CR 702.117a): a spell cast for its surge cost answers "surge cost was paid" from
        // its alternative cost and stamps the slot on the permanent it becomes (see PermanentEntry),
        // read by Conditions.SurgeCostWasPaid.
        "Surge" to listOf("SURGE_CAST"),
        // Prowl (CR 702.76a): the same shape as Surge, read by Conditions.ProwlCostWasPaid.
        "Prowl" to listOf("PROWL_CAST"),
        // A card's own priced cast-from-zone permission answers "cast this way" from its
        // alternative cost (SELF_ZONE) and stamps the slot on the permanent (see PermanentEntry),
        // read by Conditions.SelfZoneCostWasPaid.
        "MayCastSelfFromZones" to listOf("SELF_ZONE_COST_PAID"),
        "BlightVariable" to listOf("BLIGHT_AMOUNT"),
        "BlightOrPay" to listOf("BLIGHT_AMOUNT"),
        // Resolution-time color choices: ChooseColorThen sets EffectContext.chosenColor for its
        // wrapped effect; ChooseColorForTarget stamps a ChosenColorComponent on the permanent.
        // Both are what HasChosenColor / GrantChosenColor-style readers consume.
        "ChooseColorThen" to listOf("COLOR"),
        "ChooseColorForTarget" to listOf("COLOR"),
        // Resolution-time opponent choice: writes ChoiceSlot.OPPONENT on the source entity,
        // read back by Player.ChosenOpponent.
        "ChooseOpponentForSource" to listOf("OPPONENT"),
        // Gift (CR 702.174a): the cast-time promise declares both the "was it promised" flag and
        // the promised opponent, read back by Conditions.GiftWasPromised and Player.ChosenOpponent.
        "Gift" to listOf("GIFT_PROMISED", "OPPONENT"),
    )

    /** [com.wingedsheep.sdk.scripting.ReplacementEffect] `EntersWithChoice.choiceType` → slot. */
    private val choiceTypeToSlot: Map<String, String> = mapOf(
        "COLOR" to "COLOR",
        "CREATURE_TYPE" to "CREATURE_TYPE",
        "PLANESWALKER_TYPE" to "PLANESWALKER_TYPE",
        "BASIC_LAND_TYPE" to "LAND_TYPE",
        "LAND_TYPE" to "LAND_TYPE",
        "MODE" to "MODE",
        "CREATURE_ON_BATTLEFIELD" to "CREATURE",
        "OPPONENT" to "OPPONENT",
        "NUMBER" to "CHOSEN_NUMBER",
    )

    /** Node types that read a slot without naming it in a field. */
    private val slotReaders: Map<String, String> = mapOf(
        "ChosenOpponent" to "OPPONENT",
        "ChosenCreature" to "CREATURE",
        "HasChosenColor" to "COLOR",
        "SharesChosenColorWithSource" to "COLOR",
        "GrantChosenColor" to "COLOR",
        "GrantChosenSubtype" to "CREATURE_TYPE",
        "GrantProtectionFromChosenColorToGroup" to "COLOR",
        "GrantLandwalkOfChosenType" to "LAND_TYPE",
        "NotOfSourceChosenType" to "CREATURE_TYPE",
        "SneakCostWasPaid" to "SNEAK",
        "Escaped" to "ESCAPED",
        "SourceChosenModeIs" to "MODE",
        "CardTypeEqualsChosenComponent" to "CARD_TYPE",
        "ConvokedSource" to "CONVOKED_CREATURES",
        "ChosenBySource" to "CREATURE",
    )

    /**
     * Fallback slots a [slotReaders] node also accepts: `GrantChosenSubtype` reads the chosen
     * creature type, or failing that the chosen basic land type (Thran Portal).
     */
    private val slotReaderFallbacks: Map<String, Set<String>> = mapOf(
        "GrantChosenSubtype" to setOf("LAND_TYPE"),
    )

    /** Node types whose `slot` field names the slot they read. */
    private val slotFieldReaders = setOf("CastChoice", "CastChoiceMade", "CastChoiceIs")

    /**
     * Node types whose `slot` field names the slot they *declare* (write durably on the source).
     * [com.wingedsheep.sdk.scripting.effects.ChooseNumberForSourceEffect] records a number under the
     * named slot (e.g. `CHOSEN_NUMBER` for Shapeshifter), and
     * [com.wingedsheep.sdk.scripting.effects.NoteNumberForSourceEffect] a noted one (`NOTED_NUMBER`
     * for Sigarda's Splendor), which a `CastChoice` read then resolves. Each maps to the slot it
     * writes when the `slot` field is left at its default.
     */
    private val slotFieldDeclarers = mapOf(
        "ChooseNumberForSource" to "CHOSEN_NUMBER",
        "NoteNumberForSource" to "NOTED_NUMBER",
        "ChooseCardTypeForSource" to "CARD_TYPE",
    )

    private class SlotUsage {
        val declared = mutableSetOf<String>()
        val declaredModeIds = mutableSetOf<String>()
        val reads = mutableListOf<Pair<String, String>>() // slot to nodeType
        val modeIdReads = mutableListOf<String>()
        /** How many kicker costs the card lists — two ("Kicker [A] and/or [B]") declare FIRST/SECOND_KICKER. */
        var kickerCosts = 0
        var repeatableManaCosts = 0
    }

    /** One pass over the whole card (all faces) collecting slot declarations and reads. */
    private fun collectSlots(element: JsonElement, slots: SlotUsage, hasCastOpponent: Boolean = false) {
        when (element) {
            is JsonObject -> {
                val type = element.typeName()
                slotDeclarers[type]?.let { slots.declared.addAll(it) }
                // A conspiracy's number is chosen before the game (Emissary's Ploy).
                if (!(element["numberChoices"] as? JsonArray).isNullOrEmpty()) slots.declared.add("CHOSEN_NUMBER")
                if (type == "ChooseOption") {
                    val explicit = (element["sourceSlot"] as? JsonPrimitive)?.contentOrNull
                    val record = (element["recordOnSource"] as? JsonPrimitive)?.booleanOrNull == true
                    if (explicit != null) {
                        slots.declared.add(explicit)
                    } else if (record) {
                        val option = (element["optionType"] as? JsonPrimitive)?.contentOrNull
                        com.wingedsheep.sdk.scripting.effects.OptionType.entries
                            .firstOrNull { it.name == option }?.let { slots.declared.add(it.recordSlot.name) }
                    }
                }
                if (type == "VariantDeckEffect" && (element["operation"] as? JsonPrimitive)?.contentOrNull == "RECORD_MODE") {
                    (element["modeId"] as? JsonPrimitive)?.contentOrNull?.let {
                        slots.declared.add("MODE")
                        slots.declaredModeIds.add(it)
                    }
                }
                if (type == "EntersWithChoice") {
                    val choiceType = (element["choiceType"] as? JsonPrimitive)?.contentOrNull
                    choiceTypeToSlot[choiceType]?.let { slots.declared.add(it) }
                    (element["modeOptions"] as? JsonArray)?.forEach { option ->
                        ((option as? JsonObject)?.get("id") as? JsonPrimitive)?.contentOrNull
                            ?.let { slots.declaredModeIds.add(it) }
                    }
                }
                // A reader with an explicit `slot` field (the default is omitted from the JSON) reads
                // that slot instead — Stenn's CardTypeEqualsChosenComponent(MODE).
                slotReaders[type]?.let {
                    if (type == "ChosenOpponent" && hasCastOpponent) return@let
                    val slot = (element["slot"] as? JsonPrimitive)?.contentOrNull ?: it
                    slots.reads.add(slot to type.orEmpty())
                }
                // A target spell declares its own costs, independently of the card examining it.
                if (type in slotFieldReaders && !(type == "CastChoiceMade" && element["spell"] is JsonObject)) {
                    (element["slot"] as? JsonPrimitive)?.contentOrNull
                        ?.let { slots.reads.add(it to type.orEmpty()) }
                }
                slotFieldDeclarers[type]?.let { defaultSlot ->
                    slots.declared.add((element["slot"] as? JsonPrimitive)?.contentOrNull ?: defaultSlot)
                }
                // The optional-additional-cost keyword (serial name "Kicker") declares whichever
                // slot its own mechanic uses: KICKED for kicker/multikicker/offspring, BARGAINED
                // for bargain (CR 702.166b).
                if (type == "ChoiceCost") {
                    (element["choiceSlot"] as? JsonPrimitive)?.contentOrNull
                        ?.let { slots.declared.add(it) }
                }
                if (type == "Kicker") {
                    val declaredSlot = (element["declaredSlot"] as? JsonPrimitive)?.contentOrNull
                    slots.declared.add(declaredSlot ?: "KICKED")
                    // "Kicker [A] and/or [B]" (CR 702.33f): the engine stamps which kicker was paid.
                    if ((declaredSlot ?: "KICKED") == "KICKED" && ++slots.kickerCosts >= 2) {
                        slots.declared.add("FIRST_KICKER")
                        slots.declared.add("SECOND_KICKER")
                    }
                    // A pair of independently repeatable mana costs records both the total
                    // and the portion paid at the second rate (Primitive Justice).
                    if (declaredSlot == "ADDITIONAL_COST_PAID" &&
                        (element["multi"] as? JsonPrimitive)?.booleanOrNull == true &&
                        element["manaCost"] != null && element["manaCost"] !is JsonNull &&
                        (element["additionalCost"] == null || element["additionalCost"] is JsonNull) &&
                        ++slots.repeatableManaCosts == 2
                    ) {
                        slots.declared.add("SECOND_ADDITIONAL_COST_PAID")
                    }
                }
                if (type == "SourceChosenModeIs") {
                    (element["modeId"] as? JsonPrimitive)?.contentOrNull
                        ?.let { slots.modeIdReads.add(it) }
                }
                // A kicked resolution implies the KICKED slot even without the keyword object.
                if (element["kickerSpellEffect"] != null && element["kickerSpellEffect"] !is JsonNull) {
                    slots.declared.add("KICKED")
                }
                // Only the promised mode's effect can read the spell's cast-time recipient.
                // Declaring OPPONENT card-wide would also bless a read in the no-gift branch.
                val giftMode = (element["giftKind"] as? JsonPrimitive)?.contentOrNull != null
                // "An opponent chooses one" binds that player for every offered mode,
                // including its targets. The chooser field declares the binding itself.
                val opponentChooses = type == "Modal" &&
                    (element["modeChooser"] as? JsonObject)?.typeName() == "ChosenOpponent"
                element.forEach { (key, child) ->
                    val bound = hasCastOpponent || (giftMode && key == "effect") ||
                        (opponentChooses && (key == "modeChooser" || key == "modes"))
                    collectSlots(child, slots, bound)
                }
            }
            is JsonArray -> element.forEach { collectSlots(it, slots, hasCastOpponent) }
            else -> {}
        }
    }

    // =========================================================================================
    // Scopes
    // =========================================================================================

    private data class Access(
        val pos: Int,
        val space: Space,
        val name: String,
        val nodeType: String?,
        val field: String,
    )

    private data class TargetRef(
        val nodeType: String,
        val index: Int?, // ContextTarget
        val boundName: String?, // BoundVariable
    )

    private class Scope(
        val label: String,
        val targetCount: Int,
        val targetIds: Set<String>,
        /**
         * The subset of [targetIds] whose requirement spans more than one slot of the flat chosen-
         * target list ("two target creatures", "one or two target …", `unlimited`, a
         * `dynamicMaxCount`). Such a requirement has no single bound handle: its targets are keyed
         * per slot, so a bare `BoundVariable` on the id resolves to nothing at resolution.
         */
        val multiSlotTargetIds: Set<String>,
        /** Non-null for Mode scopes: collections resolve against this enclosing scope. */
        val collectionParent: Scope?,
    ) {
        val reads = mutableListOf<Access>()
        val writes = mutableListOf<Access>()
        val targetRefs = mutableListOf<TargetRef>()

        /** The scope whose pipeline context this scope's collection accesses belong to. */
        val collectionScope: Scope get() = collectionParent?.collectionScope ?: this
    }

    private class LintState(val cardName: String, val findings: MutableList<CardValidationError>) {
        var pos = 0
        val scopes = mutableListOf<Scope>()

        fun newScope(
            label: String,
            targetCount: Int = 0,
            targetIds: Set<String> = emptySet(),
            multiSlotTargetIds: Set<String> = emptySet(),
            collectionParent: Scope? = null,
        ): Scope = Scope(label, targetCount, targetIds, multiSlotTargetIds, collectionParent)
            .also { scopes.add(it) }
    }

    // =========================================================================================
    // Definition walk
    // =========================================================================================

    private fun lintDefinition(
        cardName: String,
        defObj: JsonObject,
        explicitDefObj: JsonObject?,
        slots: SlotUsage,
        findings: MutableList<CardValidationError>,
    ) {
        val state = LintState(cardName, findings)
        walkDefinitionScopes(defObj, state)
        checkDataflow(state, explicitDefObj, slots)
        checkTargets(state)

        // Faces are separate lint units: their scripts resolve in their own resolutions.
        (defObj["backFace"] as? JsonObject)?.let { back ->
            lintDefinition(
                "$cardName (back face)",
                back,
                explicitDefObj?.get("backFace") as? JsonObject,
                slots,
                findings,
            )
        }
        (defObj["cardFaces"] as? JsonArray)?.forEachIndexed { i, face ->
            val faceObj = face as? JsonObject ?: return@forEachIndexed
            val explicitFace = (explicitDefObj?.get("cardFaces") as? JsonArray)?.getOrNull(i) as? JsonObject
            // CardFace wraps its behavior in a `script`; reuse the definition walk on a
            // synthetic object so the same scope assembly applies.
            lintDefinition(
                "$cardName (face ${i + 1})",
                JsonObject(faceObj.filterKeys { it == "script" || it == "keywordAbilities" }),
                explicitFace?.let { JsonObject(it.filterKeys { k -> k == "script" || k == "keywordAbilities" }) },
                slots,
                findings,
            )
        }
    }

    /** Assembles the top-level scopes for one definition (card or face). */
    private fun walkDefinitionScopes(defObj: JsonObject, state: LintState) {
        val script = defObj["script"] as? JsonObject ?: return

        val baseReqs = script["targetRequirements"] as? JsonArray ?: JsonArray(emptyList())
        val kickerReqs = script["kickerTargetRequirements"] as? JsonArray ?: JsonArray(emptyList())
        val cleaveReqs = script["cleaveTargetRequirements"] as? JsonArray ?: JsonArray(emptyList())
        val spellScope = state.newScope(
            label = "spell effect",
            targetCount = maxOf(
                requirementSlotCount(baseReqs),
                requirementSlotCount(kickerReqs),
                requirementSlotCount(cleaveReqs),
                // An Aura spell's one target is its enchant ability's (CR 303.4a): "flash if it targets a commander".
                if (script["auraTarget"] is JsonObject) 1 else 0,
            ),
            targetIds = requirementIds(baseReqs) + requirementIds(kickerReqs) + requirementIds(cleaveReqs),
            multiSlotTargetIds = multiSlotRequirementIds(baseReqs) +
                multiSlotRequirementIds(kickerReqs) + multiSlotRequirementIds(cleaveReqs),
        )

        // Spell-resolution scope, in execution order: cast-time writers (captures, additional
        // costs, alternative-cost riders) come before the spell effect that reads them.
        val abilityListFields = setOf(
            "triggeredAbilities", "stateTriggeredAbilities", "activatedAbilities",
            "staticAbilities", "replacementEffects", "sagaChapters", "classLevels",
        )
        val orderedSpellFields = listOf("castTimeCaptures", "additionalCosts", "selfAlternativeCost")
        val deferredSpellFields = listOf("spellEffect", "kickerSpellEffect", "cleaveSpellEffect", "overloadSpellEffect")

        // A declared cast-time creature-type choice writes the chosen type before resolution.
        if (script["castTimeCreatureTypeChoice"]?.takeIf { it !is JsonNull } != null) {
            spellScope.writes.add(
                Access(state.pos++, Space.CHOSEN, "chosenCreatureType", null, "castTimeCreatureTypeChoice")
            )
        }
        defObj["keywordAbilities"]?.let { walk(it, spellScope, state) }
        for (field in orderedSpellFields) script[field]?.let { walk(it, spellScope, state) }
        for ((field, value) in script) {
            if (field in abilityListFields || field in orderedSpellFields || field in deferredSpellFields) continue
            walk(value, spellScope, state)
        }
        for (field in deferredSpellFields) script[field]?.let { walk(it, spellScope, state) }

        // Each ability is its own resolution.
        (script["triggeredAbilities"] as? JsonArray)?.forEachIndexed { i, ability ->
            walkAbilityScope(ability, "triggered ability ${i + 1}", state)
        }
        (script["stateTriggeredAbilities"] as? JsonArray)?.forEachIndexed { i, ability ->
            walkAbilityScope(ability, "state-triggered ability ${i + 1}", state)
        }
        (script["activatedAbilities"] as? JsonArray)?.forEachIndexed { i, ability ->
            walkAbilityScope(ability, "activated ability ${i + 1}", state)
        }
        (script["sagaChapters"] as? JsonArray)?.forEachIndexed { i, chapter ->
            walkAbilityScope(chapter, "saga chapter ${i + 1}", state)
        }
        (script["staticAbilities"] as? JsonArray)?.forEachIndexed { i, ability ->
            walkInto(ability, state.newScope("static ability ${i + 1}"), state)
        }
        (script["replacementEffects"] as? JsonArray)?.forEachIndexed { i, replacement ->
            walkInto(replacement, state.newScope("replacement effect ${i + 1}"), state)
        }
        (script["classLevels"] as? JsonArray)?.forEachIndexed { i, level ->
            // The level object itself is just a holder; its nested ability objects are
            // ability-shaped and start their own scopes via the structural rule.
            walkInto(level, state.newScope("class level ${i + 1}"), state)
        }
    }

    /** Starts a scope for an ability-shaped object and walks its members. */
    private fun walkAbilityScope(
        element: JsonElement,
        label: String,
        state: LintState,
        collectionParent: Scope? = null,
        notedName: String? = null,
    ) {
        val obj = element as? JsonObject ?: return
        val reqs = JsonArray(
            listOfNotNull(obj["targetRequirement"]?.takeIf { it !is JsonNull }) +
                (obj["targetRequirements"] as? JsonArray ?: emptyList()) +
                (obj["additionalTargetRequirements"] as? JsonArray ?: emptyList())
        )
        // A Mode with no target requirements of its own indexes into the card-level
        // requirements (the engine slices the flat target list per mode only when modes
        // declare their own).
        val scope = if (reqs.isEmpty() && collectionParent != null) {
            state.newScope(
                label, collectionParent.targetCount, collectionParent.targetIds,
                collectionParent.multiSlotTargetIds, collectionParent,
            )
        } else {
            state.newScope(
                label, requirementSlotCount(reqs), requirementIds(reqs),
                multiSlotRequirementIds(reqs), collectionParent,
            )
        }
        // A face-down entry's noted name is bound as each of its granted abilities triggers.
        notedName?.let { scope.writes.add(Access(state.pos++, Space.CHOSEN, it, null, "noteNameAs")) }
        // Choosing an exiled card during announcement writes the same binding read by
        // the defined X and the eventual effect.
        if (obj["xExiledCardChoices"]?.takeIf { it !is JsonNull } != null) {
            scope.writes.add(Access(state.pos++, Space.COLLECTION,
                com.wingedsheep.sdk.scripting.ActivatedAbility.X_EXILED_CARD, null, "xExiledCardChoices"))
        }
        walkInto(obj, scope, state)
    }

    private fun requirementIds(reqs: JsonArray): Set<String> =
        reqs.mapNotNull { ((it as? JsonObject)?.get("id") as? JsonPrimitive)?.contentOrNull }.toSet()

    /**
     * Ids of the requirements that occupy more than one slot of the flat chosen-target list —
     * `count > 1`, `unlimited`, or a `dynamicMaxCount`. [EffectContext.buildNamedTargets] keys
     * those per slot (`id[0]`, `id[1]`, …) and leaves the bare `id` unmapped, so an effect handed
     * the requirement's bound handle resolves to `null` and silently does nothing. Such a
     * requirement is read with `ForEachTargetEffect` over `ContextTarget(0)` instead.
     */
    private fun multiSlotRequirementIds(reqs: JsonArray): Set<String> =
        reqs.mapNotNull { req ->
            val obj = req as? JsonObject ?: return@mapNotNull null
            val id = (obj["id"] as? JsonPrimitive)?.contentOrNull ?: return@mapNotNull null
            val unlimited = (obj["unlimited"] as? JsonPrimitive)?.contentOrNull == "true"
            val dynamicMax = obj["dynamicMaxCount"]?.takeIf { it !is JsonNull } != null
            val count = (obj["count"] as? JsonPrimitive)?.contentOrNull?.toIntOrNull() ?: 1
            id.takeIf { unlimited || dynamicMax || count > 1 }
        }.toSet()

    /**
     * Number of `ContextTarget` indices a requirement list spans. `ContextTarget(i)` indexes the
     * *flattened* chosen-target list, so a requirement with `count = 2` ("two target creatures")
     * contributes two indices; `unlimited` / `dynamicMaxCount` requirements contribute an
     * unbounded number.
     */
    private fun requirementSlotCount(reqs: JsonArray): Int {
        var total = 0
        for (req in reqs) {
            val obj = req as? JsonObject ?: continue
            val unlimited = (obj["unlimited"] as? JsonPrimitive)?.contentOrNull == "true"
            val dynamicMax = obj["dynamicMaxCount"]?.takeIf { it !is JsonNull } != null
            if (unlimited || dynamicMax) return Int.MAX_VALUE
            total += (obj["count"] as? JsonPrimitive)?.contentOrNull?.toIntOrNull() ?: 1
        }
        return total
    }

    /**
     * Structural ability detection. Abilities ([com.wingedsheep.sdk.scripting.TriggeredAbility],
     * [com.wingedsheep.sdk.scripting.ActivatedAbility], modal `Mode`s, saga chapters) are concrete
     * classes, so unlike effects they serialize *without* a `type` discriminator — an object with
     * an `effect` member, no `type`, plus a trigger / cost / condition+id / target-requirement
     * member is an embedded ability wherever it appears (granted abilities, token abilities).
     */
    private enum class AbilityShape { FULL, TARGETS_ONLY }

    private fun abilityShape(obj: JsonObject): AbilityShape? {
        if (obj.containsKey("type") || !obj.containsKey("effect")) return null
        return when {
            obj.containsKey("trigger") || obj.containsKey("cost") ||
                (obj.containsKey("condition") && obj.containsKey("id")) -> AbilityShape.FULL
            obj.containsKey("targetRequirement") || obj.containsKey("targetRequirements") ->
                AbilityShape.TARGETS_ONLY
            else -> null
        }
    }

    /** Walks an object's members in declaration order without re-testing the object itself. */
    private fun walkInto(element: JsonElement, scope: Scope, state: LintState) {
        val obj = element as? JsonObject ?: return walk(element, scope, state)
        visitNode(obj, scope, state)
        obj.values.forEach { walk(it, scope, state) }
    }

    private fun walk(element: JsonElement, scope: Scope, state: LintState) {
        when (element) {
            is JsonObject -> {
                when (abilityShape(element)) {
                    AbilityShape.FULL ->
                        return walkAbilityScope(element, "ability granted by ${scope.label}", state)
                    AbilityShape.TARGETS_ONLY ->
                        // A modal Mode: own target slice, parent's pipeline context.
                        return walkAbilityScope(element, "mode of ${scope.label}", state, collectionParent = scope)
                    null -> {}
                }
                when (element.typeName()) {
                    "ReflexiveTrigger" -> return walkDeferredEffect(
                        element, scope, state,
                        effectField = "reflexiveEffect",
                        reqFields = listOf("reflexiveTargetRequirements"),
                        label = "reflexive trigger of ${scope.label}",
                    )
                    "CreateDelayedTrigger" -> return walkDeferredEffect(
                        element, scope, state,
                        effectField = "effect",
                        reqFields = listOf("targetRequirement", "additionalTargetRequirements"),
                        label = "delayed trigger of ${scope.label}",
                    )
                }
                visitNode(element, scope, state)
                val note = (element["noteNameAs"] as? JsonPrimitive)?.contentOrNull
                for ((field, value) in element) {
                    if (note != null && field == "faceDownTriggers" && value is JsonArray) {
                        value.forEach { walkAbilityScope(it, "face-down ability of ${scope.label}", state, notedName = note) }
                    } else {
                        walk(value, scope, state)
                    }
                }
            }
            is JsonArray -> element.forEach { walk(it, scope, state) }
            else -> {}
        }
    }

    /**
     * Effects that *defer* a sub-effect into its own future trigger resolution with its own
     * target requirements: a `ReflexiveTriggerEffect`'s reflexive effect targets via
     * `reflexiveTargetRequirements` (chosen when the reflexive trigger goes on the stack —
     * Foray of Orcs et al.), and a `CreateDelayedTriggerEffect`'s effect targets via its
     * `targetRequirement` plus `additionalTargetRequirements` (chosen each time the delayed trigger
     * fires — Rediscover the Way for one, Feral Encounter for two).
     * `ContextTarget` indices inside the deferred effect are scoped to those requirements;
     * when none are declared, they inherit the outer ability's targets ("exile target card …
     * when you do, return it"). Pipeline collections flow through — the engine snapshots them
     * at creation time.
     */
    private fun walkDeferredEffect(
        obj: JsonObject,
        scope: Scope,
        state: LintState,
        effectField: String,
        reqFields: List<String>,
        label: String,
    ) {
        visitNode(obj, scope, state)
        for ((field, value) in obj) {
            if (field == effectField) continue
            walk(value, scope, state)
        }
        val reqs = JsonArray(
            reqFields.flatMap { field ->
                when (val value = obj[field]) {
                    is JsonArray -> value
                    is JsonObject -> listOf(value)
                    else -> emptyList()
                }
            }
        )
        val child = if (reqs.isEmpty()) {
            state.newScope(label, scope.targetCount, scope.targetIds, scope.multiSlotTargetIds, scope)
        } else {
            state.newScope(
                label, requirementSlotCount(reqs), requirementIds(reqs),
                multiSlotRequirementIds(reqs), collectionParent = scope,
            )
        }
        obj[effectField]?.let { walk(it, child, state) }
    }

    /**
     * Entity roles `ConditionEvaluator.evaluateEntityMatches` dispatches. Any other
     * `EffectTarget` inside an `EntityMatches` evaluates to a constant `false`, so the linter
     * rejects it at card load. Extending the evaluator to a new role must extend this set.
     */
    private val supportedEntityMatchesRoles = setOf(
        "AttackedBy",
        "Self",
        "EnchantedPermanent",
        "EnchantedCreature",
        "EquippedCreature",
        "ContextTarget",
        "BoundVariable",
        "TriggeringEntity",
        "IterationEntity",
        "SourceOfAbility",
        "DiscardedAsCost",
        "RevealedAsCost",
        "SacrificedAsCost",
        "LibraryTop",
        "LinkedExiledCard",
        "DamageSource",
        "SacrificedAsCost",
    )

    /**
     * The filter predicates `PredicateEvaluator.matchesSnapshot` answers from the record a sacrifice
     * keeps of the permanent (`PredicateEvaluator.lastKnownInformation`). That matcher reads any other
     * predicate as "no", so an `EntityMatches` over `SacrificedAsCost` may only use these; a predicate
     * it learns to answer is added here. Controller and owner predicates are all answered.
     */
    private val predicatesAnsweredByLastKnownInformation = setOf(
        // Card types, supertypes, subtypes
        "IsCreature", "IsLand", "IsArtifact", "IsEnchantment", "IsPlaneswalker", "IsBattle", "IsKindred",
        "IsInstant", "IsSorcery", "IsPermanent", "IsBasicLand", "IsNonland", "IsNoncreature",
        "IsNonenchantment", "IsNonartifact", "IsLegendary", "IsNonlegendary", "IsSnow", "HasSubtype",
        "HasAnyOfSubtypes", "NotSubtype", "HasBasicLandType", "HasChosenSubtype",
        // Colors, names, keywords, token or card
        "HasColor", "NotColor", "IsColorless", "IsColored", "IsMulticolored", "IsMonocolored",
        "HasExactlyColors", "SharesChosenColorWithSource", "NameEquals", "NameEqualsChosen",
        "NameEqualsChosenComponent", "HasKeyword", "NotKeyword", "IsToken", "IsNontoken",
        // Numbers
        "ManaValueEquals", "ManaValueAtMost", "ManaValueAtLeast", "ManaValueIsEven", "ManaValueIsOdd",
        "PowerEquals", "PowerAtMost", "PowerAtLeast", "BasePowerEquals", "BaseToughnessEquals",
        "ToughnessEquals", "ToughnessAtMost", "ToughnessAtLeast", "PowerOrToughnessAtLeast",
        "PowerOrToughnessAtMost", "TotalPowerAndToughnessAtMost", "ToughnessGreaterThanPower",
        "PowerGreaterThanBase",
        // Status and history
        "IsTapped", "IsUntapped", "IsAttacking", "IsBlocking", "AttackingOrBlockingAlone", "IsFaceDown",
        "IsFaceUp", "TurnedFaceUpThisTurn", "HasCounter", "HasAnyCounter", "IsModified", "IsEquipped",
        "IsEnchanted", "IsMonstrous", "EnteredThisTurn", "EnteredSinceYourLastTurnEnded",
        "IsPrepared", "IsBlocked", "IsUnblocked", "ActivatedThisTurn", "BecameTappedOnlyOnceThisTurn",
        "StartedTurnUntapped", "AttackedThisTurn", "AttackedABattleThisTurn", "AttackedLastTurn",
        "FoughtThisTurn", "AttackedThisCombat", "BlockedThisCombat", "BlockedThisTurn", "IsTransformed",
        "HasMorphAbility", "HasDisguiseAbility", "HasDoctorsCompanion", "IsRingBearer", "HasLockedDoor",
        "IsSuspected", "IsSolved", "IsRenowned", "IsEmbalmed", "IsSaddled", "WasCastForWarp",
        "CouldNotHaveAttackedThisTurn", "WasDealtDamageThisTurn", "HasDealtDamage",
        // Logic over the above, checked operand by operand
        "And", "Or", "Not", "StateAnd", "StateOr", "StateNot",
    )

    /** The predicates in a serialized `GameObjectFilter` that last-known information can't answer. */
    private fun unansweredByLastKnownInformation(filter: JsonElement?): Set<String> {
        fun predicates(node: JsonElement?): List<String> = when (node) {
            is JsonArray -> node.flatMap(::predicates)
            is JsonPrimitive -> listOfNotNull(node.contentOrNull)
            is JsonObject -> {
                val type = node.typeName()
                // "Entered under your control" and "you cast it" are read off the live entry log.
                val name = if (type == "EnteredThisTurn" && node.values.any { (it as? JsonPrimitive)?.booleanOrNull == true })
                    "EnteredThisTurn(underYourControl/castByYou)" else type
                listOfNotNull(name) + predicates(node["predicate"]) + predicates(node["predicates"])
            }
            else -> emptyList()
        }
        if (filter !is JsonObject) return emptySet()
        val here = predicates(filter["cardPredicates"]) + predicates(filter["statePredicates"])
        return here.filterNotTo(mutableSetOf()) { it in predicatesAnsweredByLastKnownInformation } +
            (filter["anyOf"] as? JsonArray).orEmpty().flatMap(::unansweredByLastKnownInformation)
    }

    /** Records this node's dataflow accesses and target references (not its children). */
    private fun visitNode(obj: JsonObject, scope: Scope, state: LintState) {
        val type = obj.typeName()

        when (type) {
            "ContextTarget" -> (obj["index"] as? JsonPrimitive)?.contentOrNull?.toIntOrNull()
                ?.let { scope.targetRefs.add(TargetRef(type, it, null)) }
            "BoundVariable" -> (obj["name"] as? JsonPrimitive)?.contentOrNull
                ?.let { scope.targetRefs.add(TargetRef(type, null, it)) }
            // `ForEachTargetOf` names a whole declaration; recorded as a slot read so the
            // unknown-binding check applies but the bare-multi-slot one doesn't.
            "IterationSpace.TargetsOf" -> (obj["group"] as? JsonPrimitive)?.contentOrNull
                ?.let { scope.targetRefs.add(TargetRef(type, null, "$it[*]")) }
            "EntityMatches" -> {
                val role = when (val entity = obj["entity"]) {
                    is JsonPrimitive -> entity.contentOrNull
                    is JsonObject -> entity.typeName()
                    else -> null
                }
                if (role !in supportedEntityMatchesRoles) {
                    state.findings.add(
                        CardValidationError.UnsupportedEntityMatchesRole(
                            cardName = state.cardName,
                            message = "'${state.cardName}': EntityMatches names entity role " +
                                "'${role ?: "(none)"}', which the ConditionEvaluator doesn't dispatch — " +
                                "the condition would silently evaluate to false. Supported roles: " +
                                supportedEntityMatchesRoles.joinToString(", ") + ".",
                        )
                    )
                }
                if (role == "SacrificedAsCost") {
                    val unanswered = unansweredByLastKnownInformation(obj["filter"])
                    if (unanswered.isNotEmpty()) state.findings.add(
                        CardValidationError.UnansweredByLastKnownInformation(
                            cardName = state.cardName,
                            message = "'${state.cardName}': EntityMatches asks a sacrificed permanent about " +
                                "${unanswered.joinToString(", ")}, which its last-known information doesn't " +
                                "record — the condition would silently evaluate to false.",
                        )
                    )
                }
            }
        }

        for ((kind, spaceAndName) in implicitAccesses(type, obj)) {
            val (space, name) = spaceAndName
            val access = Access(state.pos++, space, name, type, "(implicit)")
            if (kind == Kind.READ) scope.collectionScope.reads.add(access)
            else scope.collectionScope.writes.add(access)
        }

        for ((field, value) in obj) {
            val names: List<String> = when {
                value is JsonPrimitive && value.isString -> listOf(value.content)
                value is JsonArray && dataflowFields[type to field]?.kind == Kind.READ ->
                    value.mapNotNull { (it as? JsonPrimitive)?.takeIf(JsonPrimitive::isString)?.content }
                else -> continue
            }
            val classification = dataflowFields[type to field] ?: dataflowFields[null to field]
            if (classification == null) {
                val suspicious = field in candidateFieldNames || isStoreField(field)
                if (suspicious && (type.orEmpty() to field) !in hygieneExempt) {
                    state.findings.add(
                        CardValidationError.UnclassifiedDataflowField(
                            cardName = state.cardName,
                            message = "'${state.cardName}': field '$field' on node type " +
                                "'${type ?: "(no discriminator)"}' looks like a pipeline-variable reference " +
                                "but is not classified in CardLinter.dataflowFields. Classify it as a " +
                                "READ/WRITE (with its namespace) or list it as a known non-dataflow field.",
                        )
                    )
                }
                continue
            }
            if (classification.kind == Kind.IGNORE) continue
            for (name in names) {
                val access = Access(state.pos++, classification.space, name, type, field)
                if (classification.kind == Kind.READ) scope.collectionScope.reads.add(access)
                else scope.collectionScope.writes.add(access)
            }
        }
    }

    // =========================================================================================
    // Checks
    // =========================================================================================

    /** `x_count` numeric reads are satisfied by a collection write named `x`. */
    private fun matches(read: Access, write: Access): Boolean {
        if (write.space == read.space && write.name == read.name) return true
        return read.space == Space.NUMBER && write.space == Space.COLLECTION &&
            read.name == "${write.name}_count"
    }

    private fun checkDataflow(state: LintState, explicitDefObj: JsonObject?, slots: SlotUsage) {
        val allWrites = state.scopes.flatMap { it.writes }

        /**
         * The default `chosenCreatureType` key doubles as the read path for the CREATURE_TYPE
         * choice slot: statics like Cover of Darkness pair `EntersWithChoice(CREATURE_TYPE)` with
         * a `chosenSubtypeKey = "chosenCreatureType"` group filter, no pipeline write involved.
         * A planeswalker-type choice reads back the same way under `chosenPlaneswalkerType`
         * (Deification), as does a land type under `chosenLandType` (Shimmer).
         */
        fun satisfiedBySlot(read: Access): Boolean =
            read.space == Space.CHOSEN && (
                (read.name == "chosenCreatureType" && "CREATURE_TYPE" in slots.declared) ||
                    (read.name == "chosenPlaneswalkerType" && "PLANESWALKER_TYPE" in slots.declared) ||
                    (read.name == "chosenLandType" && "LAND_TYPE" in slots.declared)
                )

        /**
         * Collections the engine seeds for the ability before its effect runs, so a read with no
         * in-card writer is correct, not a silent no-op. `trigger.captured` is the batch-trigger
         * capture (the matching members of a `PermanentsEnteredEvent` batch — Kambal); the engine
         * populates it when the triggered ability resolves. `trigger.damagedPlayers` is the players a
         * "deal combat damage to one or more players" batch hit, usually read as its `_count`
         * (Hordewing Skaab).
         */
        fun engineSeeded(read: Access): Boolean {
            val seeded = listOf(
                com.wingedsheep.sdk.scripting.effects.IterationSpace.TRIGGER_CAPTURED_COLLECTION,
                com.wingedsheep.sdk.scripting.effects.IterationSpace.TRIGGER_DAMAGED_PLAYERS,
                com.wingedsheep.sdk.scripting.effects.IterationSpace.VOTED_TOGETHER,
                com.wingedsheep.sdk.scripting.effects.IterationSpace.VOTED_DIFFERENTLY,
            )
            return when (read.space) {
                Space.COLLECTION -> read.name in seeded
                Space.NUMBER -> seeded.any { read.name == "${it}_count" }
                else -> false
            }
        }

        for (scope in state.scopes) {
            if (scope.collectionParent != null) continue // merged into parent already
            for (read in scope.reads) {
                if (satisfiedBySlot(read)) continue
                if (engineSeeded(read)) continue
                val inScope = scope.writes.filter { matches(read, it) }
                when {
                    inScope.any { it.pos <= read.pos } ||
                        // A collector consumes each body output after the iteration finishes,
                        // although the loop node precedes its body in the tree walk.
                        ((read.nodeType == "ForEach" || read.nodeType == "ForEachCapturedController") &&
                            read.field == "(implicit)" && inScope.isNotEmpty()) -> {}
                    inScope.isNotEmpty() -> state.findings.add(
                        CardValidationError.PipelineReadBeforeWrite(
                            cardName = state.cardName,
                            message = "'${state.cardName}' (${scope.label}): ${read.nodeType}.${read.field} " +
                                "reads ${read.space.displayName} '${read.name}' before any step writes it " +
                                "in the same resolution. Verify the pipeline ordering.",
                        )
                    )
                    allWrites.any { matches(read, it) } -> state.findings.add(
                        CardValidationError.CrossScopePipelineRead(
                            cardName = state.cardName,
                            message = "'${state.cardName}' (${scope.label}): ${read.nodeType}.${read.field} " +
                                "reads ${read.space.displayName} '${read.name}', which is only written in a " +
                                "different ability's resolution. Cross-resolution flows work only when the " +
                                "engine snapshots the value (e.g. delayed-trigger creation) — verify this one.",
                        )
                    )
                    else -> state.findings.add(
                        CardValidationError.UnresolvedPipelineRead(
                            cardName = state.cardName,
                            message = "'${state.cardName}' (${scope.label}): ${read.nodeType}.${read.field} " +
                                "reads ${read.space.displayName} '${read.name}', but nothing on this card " +
                                "writes it — the step would silently no-op. " +
                                suggestion(read, allWrites),
                        )
                    )
                }
            }
        }

        // Orphan writes: only explicitly-authored names (a defaulted storeAs nobody reads is
        // just an unused convenience default, not a smell).
        if (explicitDefObj != null) {
            val explicitNames = mutableSetOf<Pair<String, String>>() // (field, name)
            collectExplicitStrings(explicitDefObj, explicitNames)
            val allReads = state.scopes.flatMap { it.reads }
            for (write in allWrites) {
                if ((write.field to write.name) !in explicitNames) continue
                val isRead = allReads.any { read -> matches(read, write) }
                if (!isRead) {
                    state.findings.add(
                        CardValidationError.OrphanPipelineWrite(
                            cardName = state.cardName,
                            message = "'${state.cardName}': ${write.nodeType}.${write.field} stores " +
                                "${write.space.displayName} '${write.name}', but nothing reads it. " +
                                "Drop the store or wire up the consumer.",
                        )
                    )
                }
            }
        }
    }

    private fun suggestion(read: Access, writes: List<Access>): String {
        val sameSpace = writes.filter { it.space == read.space }.map { it.name }.distinct()
        return if (sameSpace.isEmpty()) {
            "No ${read.space.displayName} is written anywhere on the card."
        } else {
            "Written ${read.space.displayName}s on this card: ${sameSpace.joinToString(", ") { "'$it'" }}."
        }
    }

    /** Collects every `(field, value)` string pair present in the defaults-omitted tree. */
    private fun collectExplicitStrings(element: JsonElement, into: MutableSet<Pair<String, String>>) {
        when (element) {
            is JsonObject -> for ((field, value) in element) {
                if (value is JsonPrimitive && value.isString) into.add(field to value.content)
                collectExplicitStrings(value, into)
            }
            is JsonArray -> element.forEach { collectExplicitStrings(it, into) }
            else -> {}
        }
    }

    private fun checkTargets(state: LintState) {
        for (scope in state.scopes) {
            for (ref in scope.targetRefs) {
                if (ref.index != null && ref.index >= scope.targetCount) {
                    state.findings.add(
                        CardValidationError.InvalidTargetIndex(
                            cardName = state.cardName,
                            index = ref.index,
                            maxIndex = scope.targetCount - 1,
                            message = "'${state.cardName}' (${scope.label}): ${ref.nodeType} references " +
                                "target index ${ref.index} but the owning ability declares " +
                                "${scope.targetCount} target requirement(s).",
                        )
                    )
                }
                if (ref.boundName != null) {
                    val base = ref.boundName.substringBefore('[')
                    if (base in scope.multiSlotTargetIds && base == ref.boundName) {
                        state.findings.add(
                            CardValidationError.MultiSlotTargetBinding(
                                cardName = state.cardName,
                                message = "'${state.cardName}' (${scope.label}): " +
                                    "${ref.nodeType} reads BoundVariable('${ref.boundName}'), but that " +
                                    "target requirement spans more than one slot of the chosen-target " +
                                    "list, so the bare binding resolves to nothing and the effect " +
                                    "silently does nothing. Read the targets one at a time with " +
                                    "ForEachTargetEffect over EffectTarget.ContextTarget(0).",
                            )
                        )
                    }
                    if (base !in scope.targetIds) {
                        state.findings.add(
                            CardValidationError.UnknownTargetBinding(
                                cardName = state.cardName,
                                message = "'${state.cardName}' (${scope.label}): BoundVariable('${ref.boundName}') " +
                                    "doesn't match any target requirement id in the owning ability " +
                                    (if (scope.targetIds.isEmpty()) "(none are named)."
                                    else "(named: ${scope.targetIds.joinToString(", ") { "'$it'" }})."),
                            )
                        )
                    }
                }
            }
        }
    }

    private fun checkSlots(cardName: String, slots: SlotUsage, findings: MutableList<CardValidationError>) {
        for ((slot, nodeType) in slots.reads) {
            val fallbacks = slotReaderFallbacks[nodeType].orEmpty()
            if (slot !in slots.declared && fallbacks.none { it in slots.declared }) {
                findings.add(
                    CardValidationError.UndeclaredChoiceSlotRead(
                        cardName = cardName,
                        message = "'$cardName': $nodeType reads choice slot $slot, but nothing on the card " +
                            "declares it (EntersWithChoice / kicker / blight / sneak). The read would " +
                            "always come back empty.",
                    )
                )
            }
        }
        for (modeId in slots.modeIdReads) {
            if (modeId !in slots.declaredModeIds) {
                findings.add(
                    CardValidationError.UnknownModeId(
                        cardName = cardName,
                        message = "'$cardName': SourceChosenModeIs('$modeId') doesn't match any " +
                            "mode id declared by EntersWithChoice or VariantEffects.recordMode " +
                            (if (slots.declaredModeIds.isEmpty()) "(no mode options declared)."
                            else "(declared: ${slots.declaredModeIds.joinToString(", ") { "'$it'" }})."),
                    )
                )
            }
        }
    }

    private fun JsonObject.typeName(): String? = (this["type"] as? JsonPrimitive)?.contentOrNull
}
