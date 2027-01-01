package com.wingedsheep.engine.core

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.model.EntityId
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents a decision the engine needs from a player before it can continue.
 *
 * When the engine encounters a point where player input is required (choosing targets,
 * selecting cards, making choices), it pauses and returns a PendingDecision describing
 * what input is needed.
 *
 * The game state is frozen until the player submits a DecisionResponse via SubmitDecision action.
 */
@Serializable
sealed interface PendingDecision {
    /** Unique identifier for this decision (used to correlate responses) */
    val id: String

    /** The player who must make this decision */
    val playerId: EntityId

    /** Human-readable prompt to display */
    val prompt: String

    /** Context about what triggered this decision (for UI display) */
    val context: DecisionContext
}

/**
 * Context information about why this decision is being requested.
 */
@Serializable
data class DecisionContext(
    /** The spell/ability that caused this decision (if any) */
    val sourceId: EntityId? = null,

    /** Name of the source for display purposes */
    val sourceName: String? = null,

    /** What phase of execution we're in */
    val phase: DecisionPhase = DecisionPhase.RESOLUTION,

    /** The entity that triggered this decision (e.g., the blocked creature for combat triggers) */
    val triggeringEntityId: EntityId? = null,

    /** If true, render the yes/no decision inline on the triggering entity card (e.g., Dragon auras) */
    val inlineOnTrigger: Boolean = false,

    /** Resolved effect description for display (e.g., "-6/-6 until end of turn") */
    val effectHint: String? = null,

    /**
     * The specific object this decision is *about*, when one effect raises the same prompt once per
     * object. Distinct from [sourceId] (the spell/ability doing the asking) and
     * [triggeringEntityId] (what caused the ability to trigger): Killing Wave asks
     * "pay X life or sacrifice it" once per creature, and without this the player sees N identical
     * prompts with no way to tell which creature each one covers.
     *
     * Set from the enclosing per-entity iteration (`EffectContext.iterationEntityId` — the object
     * `EffectTarget.IterationEntity` names inside a `ForEachInGroup` body), so any gate raised
     * inside such a loop names its subject for free. A gate that names its own `GatedEffect.subject`
     * (the card an opponent just chose, for Shrouded Lore) uses that instead.
     *
     * Only the id travels: the client resolves the card through its already-masked state map, so a
     * face-down subject can never leak its name through the prompt.
     */
    val subjectEntityId: EntityId? = null,

    /** Validated targets of the resolving effect, in announced order. Only ids are sent. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val targetIds: List<EntityId> = emptyList(),

    /**
     * Definition-scoped identity of the ability that raised this decision, when it was raised by a
     * triggered or activated ability of a card. Lets the client offer "always yes/no to this
     * ability" and the engine match the answer against every current and future instance of the
     * same ability (persistent yields / batch decisions — see
     * [com.wingedsheep.sdk.scripting.AbilityIdentity]). Null for decisions not tied to a single
     * card ability.
     */
    val abilityIdentity: com.wingedsheep.sdk.scripting.AbilityIdentity? = null,

    /**
     * The source is a card in a hidden zone that asking this question does not reveal — a leyline
     * in its owner's opening hand (CR 103.6). Anyone who may not see that card is told nothing of
     * it: no name, art or id in the decision, its status, or the logged answer. Unset, a source
     * in a hand is treated as announced (a spell being cast from it), and only a face-down source
     * is masked.
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val sourceIsPrivate: Boolean = false,

    /**
     * Every zone the question's candidates could have come from, when the producer knows its
     * choice space exactly — the zones a target requirement looks in, say. Players are always
     * public and are not a zone: a "target player" question declares the empty set. Null, the
     * default, means *unknown*.
     *
     * Consumers use it to tell whether a question's shape is public (#3340): when every object in
     * these zones is visible to everyone, an observer can work out the legal answers as well as
     * the decider can. Declare it only where the candidate pool is exactly "the objects in these
     * zones that pass a filter on visible characteristics". A pool picked out of a hidden zone, or
     * one that depends on a hidden card, stays null; an unknown is read as "not public".
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val candidateZones: Set<com.wingedsheep.sdk.core.Zone>? = null,
)

/**
 * The phase of game execution when this decision was triggered.
 */
@Serializable
enum class DecisionPhase {
    /** During spell/ability casting (choosing targets, modes) */
    CASTING,

    /** During spell/ability resolution */
    RESOLUTION,

    /** During combat (declaring attackers/blockers) */
    COMBAT,

    /** State-based actions (legend rule, etc.) */
    STATE_BASED,

    /** Triggered ability handling */
    TRIGGER
}

// =============================================================================
// Specific Decision Types
// =============================================================================

/**
 * Player must choose targets for a spell or ability.
 *
 * @property targetRequirements Describes each target that needs to be chosen
 * @property legalTargets Map of requirement index to list of valid target IDs
 */
@Serializable
@SerialName("ChooseTargetsDecision")
data class ChooseTargetsDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val targetRequirements: List<TargetRequirementInfo>,
    val legalTargets: Map<Int, List<EntityId>>,
    val canCancel: Boolean = false
) : PendingDecision

/**
 * Information about a single target requirement.
 */
@Serializable
data class TargetRequirementInfo(
    val index: Int,
    val description: String,
    val minTargets: Int = 1,
    val maxTargets: Int = 1,
    /**
     * When true, every chosen card target for this requirement must be owned by the same
     * player — "from a single graveyard" (Arashin Sunshield). Enforced against each
     * selected card's owner in [DecisionValidators.validateTargets].
     */
    val sameOwner: Boolean = false,
    val sameNumericProperty: com.wingedsheep.sdk.scripting.values.CardNumericProperty? = null,
    /** Server-computed pools whose members may be selected together. */
    val selectionGroups: List<List<EntityId>>? = null,
    /** Server-computed disjoint groups; at most one target may be picked from each. */
    val exclusiveGroups: List<List<EntityId>>? = null,
    /**
     * "Up to one target … of each card type / color" ([TargetObject.onePerCardType],
     * [TargetObject.onePerColor]): each legal candidate mapped to the categories it may claim. A
     * selection is legal when every pick can be paired with a *different* category from its list
     * (a matching, so a multicoloured card fills one colour slot). Set by `withTargetConstraints`.
     */
    val distinctCategories: Map<EntityId, List<String>>? = null,
    /**
     * When non-null, the summed value of the chosen targets may not exceed this cap — the
     * requirement's `TotalCap` ("any number of target creature cards with total power 10 or less",
     * Nethroi, Apex of Death) already resolved to an integer at decision-build time (so an
     * `XValue` cap reflects the X just paid). [totalCapLabel] names the summed property and
     * [targetValues] holds each candidate's share; all three are set together. `null` imposes no cap.
     */
    val totalCap: Int? = null,
    /** The summed property's name for the running tally ("mana value", "power"); set with [totalCap]. */
    val totalCapLabel: String? = null,
    /** Each candidate's value toward [totalCap], computed server-side; set with [totalCap]. */
    val targetValues: Map<EntityId, Int>? = null,
    /**
     * When true, no two chosen targets for this requirement may share a name — "target creature
     * cards with different names" (Behold the Sinister Six!). Enforced against each selected
     * target's name in [DecisionValidators.validateTargets].
     */
    val differentNames: Boolean = false,
    /**
     * When true, no two chosen targets for this requirement may share a controller — "for each
     * other player, exile up to one target creature that player controls" (Kaya, Spirits'
     * Justice). Enforced against each selected permanent's projected controller in
     * [DecisionValidators.validateTargets].
     */
    val differentControllers: Boolean = false,
    /**
     * When true, a target for this requirement must differ from every target chosen for an
     * earlier requirement of the same decision — "another target" wording (`TargetOther`).
     * False by default: separate instances of the word "target" may pick the same object
     * (Seeds of Strength), so the client must not strip earlier picks from this pool unless set.
     */
    val mustDifferFromEarlier: Boolean = false,
    /** Player-facing meaning of leaving this optional slot empty. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val emptyChoiceLabel: String? = null,
    /**
     * Server-computed choices for a slot whose filter reads an earlier target ("target land that
     * player controls" on a copy of The Fall of Kroog), keyed by [targetPrefixKey] over the first
     * [prefixLength] slots. When set it replaces [ChooseTargetsDecision.legalTargets] for this slot;
     * that entry is the union, kept for display. Read it through [ChooseTargetsDecision.legalTargetsFor].
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val legalTargetsByPrefix: Map<String, List<EntityId>>? = null,
    /** How many leading slots key [legalTargetsByPrefix]; defaults to every earlier slot. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val prefixLength: Int? = null,
)

/**
 * Key of [TargetRequirementInfo.legalTargetsByPrefix]: each of the first [length] slots' picks
 * comma-joined, slots joined by commas, an empty slot (a kept copy target) contributing "".
 */
fun targetPrefixKey(chosen: Map<Int, List<EntityId>>, length: Int): String =
    (0 until length).joinToString(",") { slot -> chosen[slot].orEmpty().joinToString(",") }

/** Legal choices for slot [index] given the picks already made for earlier slots. */
fun ChooseTargetsDecision.legalTargetsFor(index: Int, chosen: Map<Int, List<EntityId>>): List<EntityId> {
    val table = targetRequirements.firstOrNull { it.index == index }?.legalTargetsByPrefix
        ?: return legalTargets[index].orEmpty()
    val requirement = targetRequirements.first { it.index == index }
    return table[targetPrefixKey(chosen, requirement.prefixLength ?: index)].orEmpty()
}

/** The first `minTargets` legal picks per slot, chosen in slot order so a later slot reads earlier ones. */
fun ChooseTargetsDecision.minimalSelection(): Map<Int, List<EntityId>> =
    targetRequirements.fold(emptyMap()) { chosen, req ->
        val pool = legalTargetsFor(req.index, chosen)
        val compatible = if (req.exclusiveGroups != null || req.distinctCategories != null) {
            constrainedTargetSelection(pool, req.minTargets, req.minTargets, req.selectionGroups, req.exclusiveGroups,
                distinctCategories = req.distinctCategories)
        } else req.selectionGroups?.firstOrNull { group -> group.count { it in pool } >= req.minTargets }
            ?.filter { it in pool } ?: if (req.selectionGroups == null) pool else emptyList()
        chosen + (req.index to compatible.take(req.minTargets))
    }

/**
 * Re-pick, minimally, every slot after [index] whose answer the earlier slots no longer allow —
 * changing who "target opponent" names unseats "target land that player controls". A kept copy
 * target behind a changed one may be unseated too (CR 115.7d), so it is changed to a legal pick
 * when there is one; with none, the engine offered the change only because keeping stays legal.
 */
fun ChooseTargetsDecision.repairSlotsAfter(index: Int, chosen: Map<Int, List<EntityId>>): Map<Int, List<EntityId>> {
    if (targetRequirements.none { it.legalTargetsByPrefix != null }) return chosen
    return targetRequirements.filter { it.index > index }.fold(chosen) { acc, req ->
        val legal = legalTargetsFor(req.index, acc)
        val answer = acc[req.index].orEmpty()
        val keptBehindChange = answer.isEmpty() && req.legalTargetsByPrefix != null &&
            (0 until (req.prefixLength ?: req.index)).any { acc[it].orEmpty().isNotEmpty() }
        when {
            keptBehindChange -> acc + (req.index to legal.take(maxOf(req.minTargets, 1)))
            legal.containsAll(answer) -> acc
            else -> acc + (req.index to legal.take(req.minTargets))
        }
    }
}

/**
 * Player must select cards from a set (e.g., discard, sacrifice, search library).
 *
 * @property options The entity IDs that can be selected
 * @property minSelections Minimum number that must be selected
 * @property maxSelections Maximum number that can be selected
 * @property cardInfo Optional card info for displaying hidden cards (e.g., opponent's library)
 * @property useTargetingUI If true, use the targeting UI (click on battlefield) instead of modal
 */
@Serializable
@SerialName("SelectCardsDecision")
data class SelectCardsDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val options: List<EntityId>,
    val minSelections: Int,
    val maxSelections: Int,
    /** Whether the order of selection matters */
    val ordered: Boolean = false,
    /** Card info for displaying hidden cards (null if cards are visible to the player) */
    val cardInfo: Map<EntityId, SearchCardInfo>? = null,
    /** If true, use the targeting UI (click on battlefield) instead of modal overlay */
    val useTargetingUI: Boolean = false,
    /** Label describing where selected cards go (e.g., "Put on bottom") */
    val selectedLabel: String? = null,
    /** Label describing where non-selected cards go (e.g., "Put on top") */
    val remainderLabel: String? = null,
    /** Cards shown to the player but not selectable (used for "look at" effects) */
    val nonSelectableOptions: List<EntityId> = emptyList(),
    /** Public battlefield picks from earlier players in this choice, for display only. */
    val previouslyChosenPermanents: List<EntityId> = emptyList(),
    /** When true, at most one card of each card type may be selected */
    val onePerCardType: Boolean = false,
    /** When true, at most one card of each colour may be selected (colourless cards unconstrained) */
    val onePerColor: Boolean = false,
    /**
     * The colour budget for [onePerColor] when restricted to the chooser's permanent colours
     * (e.g., Sanar's Vivid trigger). One pip per colour name (e.g., ["WHITE","BLUE"]). When null
     * or empty, the UI falls back to a generic five-colour list.
     */
    val availableColors: List<String>? = null,
    /** When true, at most one card of each name may be selected */
    val onePerCardName: Boolean = false,
    /**
     * When true, at most one land of each basic land type may be selected; a selected
     * land claims every basic land type it has, and a land with no basic land type can't
     * be selected at all (Yasharn’s library search). The server enforces this; the UI should disable
     * lands sharing an already-claimed basic land type.
     */
    val onePerBasicLandType: Boolean = false,
    /**
     * When true, at most one card of each (printed) power may be selected. A card with no
     * fixed power can't be selected at all (Rip, Spawn Hunter). The server enforces this; the
     * UI should disable cards sharing an already-claimed power.
     */
    val onePerPower: Boolean = false,
    /**
     * When true, at most one card of each mana value may be selected (Seasons Past). The
     * server enforces this; the UI should disable cards sharing an already-claimed mana value.
     */
    val onePerManaValue: Boolean = false,
    /**
     * Maximum sum of mana values across selected cards (Scout for Survivors). null
     * means no cap. {X} contributes 0 (CR 202.3e for cards not on the stack). The
     * UI is expected to disable cards whose mana value would push the running total
     * over the cap; the server also trims oversubmits in selection order.
     */
    val maxTotalManaValue: Int? = null,
    /**
     * **Minimum** sum of mana values across selected cards — the mirror of [maxTotalManaValue],
     * for collect evidence N (CR 701.59a: "exile any number of cards from your graveyard with
     * total mana value N or greater"). null means no floor.
     *
     * The selection is otherwise unbounded in count: the player may exile as many cards as they
     * like and any number *beyond* the floor is legal (CR 701.59a), so this — not
     * [minSelections] — is the real gate. The UI must keep the confirm button disabled until the
     * running total reaches it and show that total; the server re-validates on submit and rejects
     * an under-total selection rather than trimming it, because there is no correct way to
     * complete an insufficient payment.
     *
     * {X} contributes 0 (CR 202.3e for cards not on the stack), as it does for [maxTotalManaValue].
     */
    val minTotalManaValue: Int? = null,
    /**
     * Maximum sum of (projected) power across selected creatures (Destined Confrontation).
     * null means no cap. A creature with undefined power contributes 0. The UI is expected
     * to disable creatures whose power would push the running total over the cap; the server
     * also trims oversubmits in selection order.
     */
    val maxTotalPower: Int? = null,
    /** Minimum sum of projected powers of a nonempty selection. As with [minTotalManaValue], zero picks decline. */
    val minTotalPower: Int? = null,
    /** A nonempty selection must cover this many different card types. */
    val minDistinctCardTypes: Int? = null,
    /** Conditional lower minimums for decisions like "discard two unless one is a creature". */
    val conditionalMinimums: List<ConditionalSelectionMinimum> = emptyList(),
    /**
     * Label for submitting an empty selection when [minSelections] is 0 and selecting nothing
     * means declining ("Don't sacrifice"). null falls back to the client's generic wording.
     */
    val declineLabel: String? = null,
    /**
     * True when the options were found by searching a library (CR 701.23) — the pick of a
     * "search your library for …" pipeline. Selecting is finding, so a selected card is a gain and
     * an empty selection is "fail to find" (CR 701.23b). Lets consumers (the AI) read the
     * decision's meaning without parsing [prompt] or [selectedLabel].
     */
    val librarySearch: Boolean = false,
    /** Per-option repeat capacity for allocating units (such as counters) on permanents.
     * Null means ordinary distinct-card selection. Counts include every repeated occurrence. */
    val selectionLimits: Map<EntityId, Int>? = null,
    /**
     * The subset of [options] the engine suggests for the deciding player, offered by the client as
     * a one-click "Recommended" pick the player can then adjust. Advice only — it never constrains
     * what may be submitted, and must itself be a legal selection. null means no suggestion
     * (proliferate fills it: see `ProliferateExecutor.recommendedRecipients`).
     */
    val recommendedSelection: List<EntityId>? = null,
    /**
     * Server-computed pools a selection must stay inside: every selected option belongs to one
     * group (a card may sit in several). null means no constraint. "Reveal two cards from your
     * hand that share a color" (Illuminated Folio) sends one group per color — the
     * [ChooseTargetsDecision]'s `selectionGroups` shape, for a card selection. The client keeps a
     * pick inside one group; the server rejects a selection that isn't.
     */
    val selectionGroups: List<List<EntityId>>? = null,
    /**
     * What picking each option does, when that differs by card: the opening-hand question shows the
     * line of each card it offers ("you may begin the game with it on the battlefield with a luck
     * counter on it"). null, the default, when [prompt] and the labels already say it for all.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val optionHints: Map<EntityId, String>? = null,
    /**
     * This is the question every player is asked about their opening hand (CR 103.6). Set whether or
     * not it offers a card, so that a client can leave it off screen for a player with none.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val openingHand: Boolean = false,
) : PendingDecision {
    /**
     * This decision with [options] narrowed to its first group that can supply [minSelections],
     * and the group constraint dropped — so a responder that picks freely among [options] stays
     * legal. Unchanged without [selectionGroups].
     */
    fun narrowedToSelectionGroup(): SelectCardsDecision {
        val groups = selectionGroups ?: return this
        val group = groups.firstOrNull { g -> g.count { it in options } >= minSelections } ?: return this
        return copy(options = options.filter { it in group }, selectionGroups = null)
    }
}

@Serializable
data class ConditionalSelectionMinimum(
    val requiredSelections: Int,
    val minimumSelections: Int,
    val matchingOptions: List<EntityId>,
    val requiredMatches: Int = 1,
    val description: String? = null
)

/**
 * Player must make a yes/no decision (may abilities).
 */
@Serializable
@SerialName("YesNoDecision")
data class YesNoDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    /** What "yes" means (for UI button text) */
    val yesText: String = "Yes",
    /** What "no" means (for UI button text) */
    val noText: String = "No",
    /** Optional hint text shown below the prompt (e.g., keyword reminder text) */
    val hint: String? = null,
    /**
     * True when "no" is an outcome in its own right rather than a decline (endure: counters *or* a
     * Spirit), so the client shows the two answers as peer options, not a confirm/cancel pair.
     */
    val peerOptions: Boolean = false,
    /** Optional second line under [yesText] when [peerOptions] is set ("on this creature"). */
    val yesDetail: String? = null,
    /** Optional second line under [noText] when [peerOptions] is set. */
    val noDetail: String? = null,
    /**
     * False when "yes" is impossible, so "no" is the only legal answer (CR 608.2d): "you may
     * discard a creature card" with none in hand. The question is still asked, because whether
     * it is asked may depend only on what every player knows (#3340). The hidden cards decide
     * only which answers it offers. A decision with this false is forced, so the AI and the human
     * auto-answer both say "no" without a prompt.
     */
    val yesAvailable: Boolean = true,
    /**
     * True when this is a pure "you may" question of a card ability that a persistent
     * ALWAYS_ANSWER_YES / ALWAYS_ANSWER_NO yield on [DecisionContext.abilityIdentity] would answer
     * next time — so the client can offer "don't ask again" right on the prompt. False for pay
     * gates and anything else a yield never auto-answers.
     */
    val canRememberAnswer: Boolean = false
) : PendingDecision

/**
 * A single yes/no decision raised once on behalf of N simultaneous, structurally identical
 * optional triggers (same controller + same [DecisionContext.abilityIdentity]) so the controller
 * answers the repeated "you may …" once instead of N times — Magic Online's "auto-stack identical
 * triggers" affordance (see `backlog/archived/stack-collapse-and-batch-decisions.md` §B).
 *
 * The answer is a [BatchYesNoResponse] carrying both `choice` (yes/no) and `applyToAll`:
 *  - `applyToAll = true` resolves the whole run of [count] instances with `choice`.
 *  - `applyToAll = false` peels one instance off (answered with `choice`) and re-raises the batch
 *    for the remaining `count - 1` — "this one, then ask me about the rest".
 *
 * Only the *yes/no* is batched. Per-instance target selection still happens individually after a
 * "yes" (a swarm of identical pingers shares the may-question but each still picks its own target),
 * so this never makes a meaningful target/ordering choice on the player's behalf.
 */
@Serializable
@SerialName("BatchYesNoDecision")
data class BatchYesNoDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    /** How many identical instances this one answer can cover. Always ≥ 2 when raised. */
    val count: Int,
    /** What "yes" means (for UI button text) */
    val yesText: String = "Yes",
    /** What "no" means (for UI button text) */
    val noText: String = "No",
) : PendingDecision

/**
 * Player must choose from multiple modes (modal spells like Cryptic Command).
 *
 * @property modes Available modes with descriptions
 * @property minModes Minimum modes to select
 * @property maxModes Maximum modes to select
 */
@Serializable
@SerialName("ChooseModeDecision")
data class ChooseModeDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val modes: List<ModeOption>,
    val minModes: Int = 1,
    val maxModes: Int = 1
) : PendingDecision

/**
 * A single mode option.
 */
@Serializable
data class ModeOption(
    val index: Int,
    val text: String,
    val available: Boolean = true
)

/**
 * Player must choose a color (e.g., protection from color of your choice).
 */
@Serializable
@SerialName("ChooseColorDecision")
data class ChooseColorDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val availableColors: Set<Color> = Color.entries.toSet(),
    /**
     * How many distinct colors the answer may name. `1` is the ordinary single-color choice; a
     * larger value is "the color or colors of your choice" (Quickchange) — the player picks any
     * nonempty set of up to this many colors and answers with [ColorChosenResponse.colors].
     */
    val maxColors: Int = 1,
    /**
     * The fewest distinct colors the answer must name. `1` is every ordinary choice; "choose two
     * colors" (Tablet of the Guilds) sets it equal to [maxColors] for an exact count.
     */
    val minColors: Int = 1
) : PendingDecision {
    /**
     * A legal answer naming [ranked]'s colors in order of preference — the first [minColors] of
     * them, topped up from [availableColors] if [ranked] is short. Responders that pick one best
     * color pass `listOf(best)` and still answer an exact-count decision correctly.
     */
    fun answerWith(ranked: List<Color>): ColorChosenResponse {
        val picks = (ranked + availableColors.sortedBy { it.ordinal })
            .filter { it in availableColors }.distinct().take(minColors.coerceAtLeast(1))
        return if (picks.size <= 1) ColorChosenResponse(id, picks.first())
        else ColorChosenResponse(id, picks.first(), picks)
    }

    /**
     * One answer per distinct pick of exactly [minColors] offered colors (WUBRG order) — every
     * single color for an ordinary choice, the ten pairs for "choose two colors". For search and
     * gym enumerators; an "up to [maxColors]" choice is enumerated at its minimum.
     */
    fun minimalAnswers(): List<ColorChosenResponse> {
        val offered = availableColors.sortedBy { it.ordinal }
        fun combos(from: Int, k: Int): List<List<Color>> =
            if (k == 0) listOf(emptyList())
            else (from..offered.size - k).flatMap { i -> combos(i + 1, k - 1).map { listOf(offered[i]) + it } }
        return combos(0, minColors.coerceIn(1, offered.size.coerceAtLeast(1)))
            .filter { it.isNotEmpty() }.map { answerWith(it) }
    }
}

/**
 * Player must choose a number (e.g., X value, divide damage).
 *
 * @property maxValue The largest legal answer; [GameLimits.MAX_QUANTITY] for "any number".
 * @property practicalMax The largest answer worth considering when the legal range is unbounded in
 *   practice, or null when the whole range is. It never restricts what a player may answer: it is
 *   for whatever has to walk the range ([practicalRange]).
 */
@Serializable
@SerialName("ChooseNumberDecision")
data class ChooseNumberDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val minValue: Int,
    val maxValue: Int,
    val practicalMax: Int? = null
) : PendingDecision {
    /** The answers an AI, a search or a gym enumerates; always a non-empty part of the legal range. */
    val practicalRange: IntRange
        get() = minValue..(practicalMax ?: maxValue).coerceIn(minValue, maxValue)
}

/**
 * Player must distribute a value among targets (e.g., divide 4 damage).
 *
 * @property totalAmount The total to distribute
 * @property targets The targets to distribute among
 * @property minPerTarget Minimum each target must receive (usually 1 for damage)
 * @property preventsDamage The shares are prevention shields on the targets (Angel of Salvation), so
 *   the most goes to what needs protecting, not to what should die
 * @property dealsDamage The shares are damage dealt to the targets, so absorb comes off each one;
 *   false when they are counters or anything else
 */
@Serializable
@SerialName("DistributeDecision")
data class DistributeDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val totalAmount: Int,
    val targets: List<EntityId>,
    val minPerTarget: Int = 0,
    val maxPerTarget: Map<EntityId, Int> = emptyMap(),
    val allowPartial: Boolean = false,
    val preventsDamage: Boolean = false,
    val dealsDamage: Boolean = false
) : PendingDecision

/**
 * Player must order objects (e.g., damage assignment order, scry).
 *
 * @property objects The entity IDs that need to be ordered
 * @property cardInfo Optional card info for UI display (used for blocker ordering in combat)
 */
@Serializable
@SerialName("OrderObjectsDecision")
data class OrderObjectsDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val objects: List<EntityId>,
    val cardInfo: Map<EntityId, SearchCardInfo>? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val orderingTitle: String? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val firstLabel: String? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val lastLabel: String? = null
) : PendingDecision {
    /** What the player is doing, for those waiting on them: "Order Copies" reads "Ordering copies". */
    val activityText: String
        get() = orderingTitle?.lowercase()?.replaceFirst("order ", "ordering ")?.replaceFirstChar { it.uppercase() }
            ?: "Ordering blockers"
}

/**
 * Player puts their own simultaneous triggered abilities on the stack in an order they choose
 * (CR 603.3b), before any of them chooses targets (CR 603.3d).
 *
 * Triggered abilities aren't objects until they're on the stack, so unlike [OrderObjectsDecision]
 * the options are descriptions, answered by position with a [TriggerOrderResponse]. Raised only for
 * a player who turned automatic ordering off; see [com.wingedsheep.engine.mechanics.TriggerOrdering].
 *
 * @property triggers The abilities in the order they resolve if the player keeps the default: the
 *   first resolves first, so it goes on the stack last.
 */
@Serializable
@SerialName("OrderTriggersDecision")
data class OrderTriggersDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val triggers: List<TriggerToOrder>
) : PendingDecision

/**
 * One triggered ability waiting to go on the stack, as an [OrderTriggersDecision] shows it.
 *
 * Only ids travel for the cards involved: the client looks [sourceId] and [triggeringEntityId] up in
 * its already-masked state, so a face-down source can't leak through the prompt.
 */
@Serializable
data class TriggerToOrder(
    /** The object whose ability triggered. */
    val sourceId: EntityId,
    /** The source's name as every player may see it. */
    val sourceName: String,
    /** What the ability does, as the stack will show it. */
    val text: String,
    /** The source's art, or null for a face-down source. */
    val imageUri: String? = null,
    /** What the ability triggered on, when that's a different object (the creature that entered). */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val triggeringEntityId: EntityId? = null,
    /** True when the ability's targets are chosen as it goes on the stack, after this question. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val choosesTargets: Boolean = false,
    /**
     * True when the ability checks this turn's history as it resolves ("if you gained life this
     * turn"), so resolving it after the others can change what it does.
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val checksOnResolution: Boolean = false
)

/**
 * Player must split cards into piles (e.g., Fact or Fiction).
 */
@Serializable
@SerialName("SplitPilesDecision")
data class SplitPilesDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val cards: List<EntityId>,
    val numberOfPiles: Int = 2,
    val allowUnassigned: Boolean = false,
    val pileOptions: Map<Int, List<EntityId>> = emptyMap(),
    val requiredAssignments: Int? = null,
    val suggestedPiles: List<List<EntityId>>? = null,
    /** Maximum distinct piles per card; absent entries are limited to one. */
    val maxPileMemberships: Map<EntityId, Int> = emptyMap(),
    val useTargetingUI: Boolean = false,
    /** Labels for the piles (e.g., ["Keep", "Discard"]) */
    val pileLabels: List<String> = emptyList(),
    /** Card info for displaying hidden cards (e.g., top of library during surveil) */
    val cardInfo: Map<EntityId, SearchCardInfo>? = null
) : PendingDecision

/**
 * Per-option metadata accompanying a [ChooseOptionDecision].
 *
 * - [id] is a stable machine-readable identifier (when the caller wants to
 *   match the chosen option by id rather than by index, e.g. for named modes).
 * - [description] is optional rules-text shown alongside the option label.
 * - [iconKey] is an optional asset identifier the frontend can map to an SVG
 *   icon. Cards may omit it for a purely textual choice.
 */
@Serializable
data class OptionMetadata(
    val id: String? = null,
    val description: String? = null,
    val iconKey: String? = null,
    /**
     * Optional picture of the option — a card image the frontend shows as the option's tile when
     * the option is an object outside the game, with no entity to preview (a dungeon card,
     * CR 309.2a).
     */
    val imageUri: String? = null
)

/**
 * Player must choose from a fixed set of options (generic choice).
 */
@Serializable
@SerialName("ChooseOptionDecision")
data class ChooseOptionDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val options: List<String>,
    val defaultSearch: String? = null,
    /** Maps option index to entity IDs of cards associated with that option (for preview) */
    val optionCardIds: Map<Int, List<EntityId>>? = null,
    /**
     * Optional per-option metadata aligned positionally with [options]. Empty
     * (the default) means no metadata; otherwise must be the same length as
     * [options]. The frontend uses [OptionMetadata.iconKey] to render visual
     * choices and [OptionMetadata.description] to show reminder text.
     */
    val optionMetadata: List<OptionMetadata> = emptyList(),
    /**
     * Whether the player may back out of this decision entirely via
     * [CancelDecisionResponse]. Used for cast-time modal mode selection (rules
     * 601.2b–c): cancelling before any cost is paid must roll back to the
     * pre-cast state. Defaults to `false` to preserve existing behavior.
     */
    val canCancel: Boolean = false
) : PendingDecision

/**
 * Player picks a replacement in one screen: a FROM word and a TO word, shown together as
 * "from → to". Used by text-changing cards (Crystal Spray, Artificial Evolution) so the two
 * halves of the choice are one component instead of two sequential prompts.
 *
 * @property fromOptions the words that may be replaced (already ordered "relevant first").
 * @property toOptions the candidate replacements.
 * @property fromMetadata / toMetadata per-option icon/description, positionally aligned.
 * @property allowedToByFrom index-aligned to [fromOptions]: entry i lists the [toOptions] indices
 *   allowed when FROM option i is chosen. An empty outer list means every TO is allowed for any FROM
 *   (Artificial Evolution). Crystal Spray populates it to keep the replacement in the same category
 *   (color↔color, land↔land) and exclude the chosen word.
 * @property defaultFromIndex a FROM option to pre-select (the first on-card word), or null.
 */
@Serializable
@SerialName("ChooseReplacementDecision")
data class ChooseReplacementDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val fromOptions: List<String>,
    val toOptions: List<String>,
    val fromMetadata: List<OptionMetadata> = emptyList(),
    val toMetadata: List<OptionMetadata> = emptyList(),
    val allowedToByFrom: List<List<Int>> = emptyList(),
    val defaultFromIndex: Int? = null
) : PendingDecision

/**
 * Player must assign combat damage from an attacker to blockers.
 *
 * Per CR 510.1c: Damage must be assigned in order. A creature cannot be
 * assigned damage until all creatures before it in the order have been
 * assigned lethal damage.
 *
 * @property attackerId The attacking creature assigning damage
 * @property availablePower Total damage available to assign
 * @property orderedTargets Blockers in damage assignment order (first = first to receive damage)
 * @property defenderId The defending player (only receives damage if attacker has trample)
 * @property minimumAssignments Minimum damage each blocker must receive (lethal damage)
 * @property defaultAssignments Pre-computed optimal damage distribution (lethal to each blocker in order, remainder to last/player)
 * @property hasTrample Whether excess damage can go to defending player
 * @property hasDeathtouch If true, 1 damage is lethal to any creature
 */
@Serializable
@SerialName("AssignDamageDecision")
data class AssignDamageDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val attackerId: EntityId,
    val availablePower: Int,
    val orderedTargets: List<EntityId>,
    val defenderId: EntityId?,
    val minimumAssignments: Map<EntityId, Int>,
    val defaultAssignments: Map<EntityId, Int>,
    val hasTrample: Boolean,
    val hasDeathtouch: Boolean
) : PendingDecision

/**
 * Information about a card available for selection during library search.
 * This is embedded in the decision because library cards are normally hidden.
 */
@Serializable
data class SearchCardInfo(
    val name: String,
    val manaCost: String,
    val typeLine: String,
    val imageUri: String? = null,
    /** Colour identity letters (e.g. ["W","U"]); empty for colourless cards */
    val colors: List<String> = emptyList(),
    /**
     * Printed (base) power, when fixed. Null for cards with no printed P/T or a
     * characteristic-defining `*` power. Lets a hidden-zone selection UI group cards
     * by power for [SelectCardsDecision.onePerPower].
     */
    val power: Int? = null,
    /**
     * The zone the card is in, so a selection spanning several zones can group a hidden card
     * (a library card the client state doesn't carry) under its own zone heading.
     */
    val zone: com.wingedsheep.sdk.core.Zone? = null
)

/**
 * Player must select cards from their library.
 *
 * Unlike SelectCardsDecision, this includes embedded card info because
 * library contents are normally hidden from the client. The client needs
 * the card metadata to display the search UI.
 *
 * @property options The entity IDs of cards matching the filter
 * @property minSelections Minimum cards to select (0 allows "fail to find")
 * @property maxSelections Maximum cards to select
 * @property cards Map of entity ID to card info for UI display
 * @property filterDescription Human-readable description of the filter
 */
@Serializable
@SerialName("SearchLibraryDecision")
data class SearchLibraryDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val options: List<EntityId>,
    val minSelections: Int,
    val maxSelections: Int,
    val cards: Map<EntityId, SearchCardInfo>,
    val filterDescription: String
) : PendingDecision

/**
 * Player must reorder cards from the top of their library.
 *
 * Used for "look at the top N cards and put them back in any order" effects
 * like Omen. The client displays the cards with drag-and-drop reordering,
 * with a clear indication of which end is the top of the library.
 *
 * @property cards List of entity IDs in their current order (first = top of library)
 * @property cardInfo Map of entity ID to card info for UI display
 */
@Serializable
@SerialName("ReorderLibraryDecision")
data class ReorderLibraryDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val cards: List<EntityId>,
    val cardInfo: Map<EntityId, SearchCardInfo>
) : PendingDecision

/**
 * Player must select mana sources to pay a cost (e.g., Lightning Rift's {1}).
 *
 * Shown after the player agrees to pay, before target selection.
 * Includes an "Auto Pay" shortcut that uses the solver's suggestion.
 *
 * @property availableSources List of mana source entity IDs + metadata for display
 * @property requiredCost The mana cost string to display
 * @property autoPaySuggestion Pre-computed auto-tap suggestion (entity IDs to tap)
 */
@Serializable
@SerialName("SelectManaSourcesDecision")
data class SelectManaSourcesDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val availableSources: List<ManaSourceOption>,
    val requiredCost: String,
    val autoPaySuggestion: List<EntityId>,
    val canDecline: Boolean = false,
    /**
     * For a Ward—Waterbend cost (Avatar: The Last Airbender), the untapped artifacts and
     * creatures the paying player may tap to help pay the generic portion of [requiredCost] —
     * each tapped permanent pays {1}. Empty for an ordinary mana payment. The chosen subset is
     * returned in [ManaSourcesSelectedResponse.waterbendPermanents]; mirrors the activated-ability
     * waterbend surface (`LegalAction.waterbendPermanents`).
     */
    val waterbendPermanents: List<WaterbendPermanentChoice> = emptyList(),
    /**
     * When [requiredCost] holds Phyrexian symbols (Norn's Annex's {W/P} attack tax), the pips the
     * engine suggests paying with 2 life each (CR 107.4f) — the fewest that leave the rest payable
     * by [autoPaySuggestion]. The client seeds its per-pip life toggles from it; the player's own
     * choice comes back in [ManaSourcesSelectedResponse.phyrexianLifePayments]. Empty otherwise.
     */
    val suggestedPhyrexianLifePayments: List<com.wingedsheep.sdk.core.Color> = emptyList(),
    /**
     * Whether this payment accepts 2 life for each Phyrexian pip of [requiredCost] — only combat
     * taxes read [ManaSourcesSelectedResponse.phyrexianLifePayments] today, so only their prompts
     * set it, and the client shows its Mana | 2 Life toggles only when it is set.
     */
    val phyrexianLifePayable: Boolean = false,
    /**
     * Set when the engine checked that auto-pay can pay this, which [autoPaySuggestion] can't always
     * show: floating mana may cover it all, or auto-pay may need a source that can't be picked.
     */
    val autoPaySucceeds: Boolean = false,
    /**
     * False when the payer can't pay [requiredCost], so declining is the only legal answer: the
     * payment twin of [YesNoDecision.yesAvailable]. Whether the question is asked may depend only
     * on what every player knows (#3340). A hand that could hold a Spirit Guide keeps the payment
     * publicly possible, and the hidden cards decide only what the question offers. With this
     * false (and [canDecline] true) the decision is forced, so the AI and the human auto-answer
     * both decline without a prompt.
     */
    val payAvailable: Boolean = true,
) : PendingDecision {
    /**
     * Whether `autoPay = true` can pay this: it was checked ([autoPaySucceeds]), the solver found sources, the whole cost goes to
     * life (Norn's Annex's {W/P} with no white source), which leaves no sources to suggest, or no
     * mana is owed at all (Heat Wave's life-only block tax, War Cadence's {0} with X = 0).
     */
    val autoPayable: Boolean
        get() = payAvailable && (
            autoPaySucceeds || autoPaySuggestion.isNotEmpty() || suggestedPhyrexianLifePayments.isNotEmpty() ||
                requiredCost.isEmpty() || requiredCost == "{0}"
            )
}

/**
 * An untapped artifact/creature offered as a Waterbend tap-to-help for a Ward—Waterbend payment.
 * [isCreature] lets the client distinguish creatures from artifacts for labelling only; the tap
 * always pays {1} generic regardless.
 */
@Serializable
data class WaterbendPermanentChoice(
    val entityId: EntityId,
    val name: String,
    val isCreature: Boolean
)

// =============================================================================
// Decision Responses
// =============================================================================

/**
 * A player's response to a PendingDecision.
 */
@Serializable
sealed interface DecisionResponse {
    /** Must match the PendingDecision.id */
    val decisionId: String

    /**
     * The same response retargeted at a different pending-decision id. The id is only a routing
     * nonce — the choice payload is unchanged — so this lets a caller that holds a recorded response
     * re-bind it to a reconstructed decision. Current routing IDs reproduce from serialized game
     * state; replay retains this operation for historical random or clock-based IDs.
     */
    fun withDecisionId(newId: String): DecisionResponse = when (this) {
        is TargetsResponse -> copy(decisionId = newId)
        is CardsSelectedResponse -> copy(decisionId = newId)
        is YesNoResponse -> copy(decisionId = newId)
        is BatchYesNoResponse -> copy(decisionId = newId)
        is ModesChosenResponse -> copy(decisionId = newId)
        is ColorChosenResponse -> copy(decisionId = newId)
        is NumberChosenResponse -> copy(decisionId = newId)
        is DistributionResponse -> copy(decisionId = newId)
        is OrderedResponse -> copy(decisionId = newId)
        is TriggerOrderResponse -> copy(decisionId = newId)
        is PilesSplitResponse -> copy(decisionId = newId)
        is PlayCardResponse -> copy(decisionId = newId)
        is OptionChosenResponse -> copy(decisionId = newId)
        is ReplacementChosenResponse -> copy(decisionId = newId)
        is BudgetModalResponse -> copy(decisionId = newId)
        is FlipThrowResponse -> copy(decisionId = newId)
        is DamageAssignmentResponse -> copy(decisionId = newId)
        is ManaSourcesSelectedResponse -> copy(decisionId = newId)
        is CombatResolutionResponse -> copy(decisionId = newId)
        is CancelDecisionResponse -> copy(decisionId = newId)
    }
}

/**
 * Response to ChooseTargetsDecision.
 */
@Serializable
@SerialName("TargetsResponse")
data class TargetsResponse(
    override val decisionId: String,
    /** Map of requirement index to chosen target IDs */
    val selectedTargets: Map<Int, List<EntityId>>
) : DecisionResponse

/**
 * Response to SelectCardsDecision.
 */
@Serializable
@SerialName("CardsSelectedResponse")
data class CardsSelectedResponse(
    override val decisionId: String,
    val selectedCards: List<EntityId>
) : DecisionResponse

/**
 * Response to YesNoDecision.
 */
@Serializable
@SerialName("YesNoResponse")
data class YesNoResponse(
    override val decisionId: String,
    val choice: Boolean
) : DecisionResponse

/**
 * Response to [BatchYesNoDecision].
 *
 * @property choice the yes/no answer applied to the peeled instance (or whole run).
 * @property applyToAll when true, [choice] resolves every instance the batch covers; when false,
 *   it resolves a single instance and the batch re-raises for the rest.
 */
@Serializable
@SerialName("BatchYesNoResponse")
data class BatchYesNoResponse(
    override val decisionId: String,
    val choice: Boolean,
    val applyToAll: Boolean,
) : DecisionResponse

/**
 * Response to ChooseModeDecision.
 */
@Serializable
@SerialName("ModesChosenResponse")
data class ModesChosenResponse(
    override val decisionId: String,
    val selectedModes: List<Int>
) : DecisionResponse

/**
 * Response to ChooseColorDecision.
 */
@Serializable
@SerialName("ColorChosenResponse")
data class ColorChosenResponse(
    override val decisionId: String,
    val color: Color,
    /**
     * The full selection for a multi-color [ChooseColorDecision] (`maxColors > 1`); must contain
     * [color]. Empty for an ordinary single-color answer, where [color] is the whole choice.
     */
    val colors: List<Color> = emptyList()
) : DecisionResponse {
    /** Every chosen color: [colors] when a multi-color answer was given, otherwise just [color]. */
    val allColors: Set<Color> get() = if (colors.isEmpty()) setOf(color) else colors.toSet()
}

/**
 * Response to ChooseNumberDecision.
 */
@Serializable
@SerialName("NumberChosenResponse")
data class NumberChosenResponse(
    override val decisionId: String,
    val number: Int
) : DecisionResponse

/**
 * Response to DistributeDecision.
 */
@Serializable
@SerialName("DistributionResponse")
data class DistributionResponse(
    override val decisionId: String,
    /** Map of target ID to amount assigned */
    val distribution: Map<EntityId, Int>
) : DecisionResponse

/**
 * Response to OrderObjectsDecision.
 */
@Serializable
@SerialName("OrderedResponse")
data class OrderedResponse(
    override val decisionId: String,
    val orderedObjects: List<EntityId>
) : DecisionResponse

/**
 * Response to [OrderTriggersDecision]: every index of its `triggers`, once each, in the order the
 * abilities should resolve — the first resolves first.
 */
@Serializable
@SerialName("TriggerOrderResponse")
data class TriggerOrderResponse(
    override val decisionId: String,
    val resolutionOrder: List<Int>
) : DecisionResponse

/**
 * Response to SplitPilesDecision.
 */
@Serializable
@SerialName("PilesSplitResponse")
data class PilesSplitResponse(
    override val decisionId: String,
    /** List of piles, each containing entity IDs */
    val piles: List<List<EntityId>>
) : DecisionResponse

/**
 * Response to ChooseOptionDecision.
 */
@Serializable
@SerialName("OptionChosenResponse")
data class OptionChosenResponse(
    override val decisionId: String,
    val optionIndex: Int
) : DecisionResponse

/**
 * Response to [ChooseReplacementDecision]: the chosen FROM and TO option indices.
 */
@Serializable
@SerialName("ReplacementChosenResponse")
data class ReplacementChosenResponse(
    override val decisionId: String,
    val fromIndex: Int,
    val toIndex: Int
) : DecisionResponse

/**
 * Player must choose modes from a budget-based modal spell (Bloomburrow Season cycle).
 * Each mode has a pawprint cost, and the player has a budget to spend.
 * The same mode can be chosen multiple times if budget allows.
 */
@Serializable
@SerialName("BudgetModalDecision")
data class BudgetModalDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val budget: Int,
    val modes: List<BudgetModeOption>
) : PendingDecision

/**
 * Player must physically flip a card onto the battlefield (Chaos Orb). The engine lays the
 * battlefield out as [table]; the player answers with a [FlipThrowResponse] — the flick they let
 * go with — and the engine rolls where it lands. [release] holds the numbers the engine scores a
 * flick against, so the client can draw its spin gauge.
 */
@Serializable
@SerialName("FlipOntoBattlefieldDecision")
data class FlipOntoBattlefieldDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val table: com.wingedsheep.engine.mechanics.dexterity.FlipTable,
    val release: com.wingedsheep.engine.mechanics.dexterity.FlipReleaseProfile =
        com.wingedsheep.engine.mechanics.dexterity.FlipReleaseProfile(),
    /** Image of the card being flipped, for the client to put in the player's hand. */
    val flippedImageUri: String? = null,
) : PendingDecision

/**
 * Response to [FlipOntoBattlefieldDecision]: the flick the card left the hand with — its velocity
 * in table millimetres per second ([velocityX], [velocityY]; the table's y grows towards the
 * thrower, so a forward flick has a negative [velocityY]) and how fast it was spinning, in turns
 * per second. Out-of-range values are clamped by the engine, never trusted.
 */
@Serializable
@SerialName("FlipThrowResponse")
data class FlipThrowResponse(
    override val decisionId: String,
    val velocityX: Double,
    val velocityY: Double,
    val spin: Double,
) : DecisionResponse {
    companion object {
        /** A flick that carries exactly to ([x], [y]) on [table] with [spin] — for the AI and tests. */
        fun toward(
            decisionId: String,
            table: com.wingedsheep.engine.mechanics.dexterity.FlipTable,
            x: Double,
            y: Double,
            spin: Double = com.wingedsheep.engine.mechanics.dexterity.FlipPhysics.IDEAL_SPIN,
        ): FlipThrowResponse {
            val (vx, vy) = com.wingedsheep.engine.mechanics.dexterity.FlipPhysics.flickToward(table, x, y)
            return FlipThrowResponse(decisionId, vx, vy, spin)
        }
    }
}

/**
 * A single mode option in a budget modal decision (cost + description, no effect data).
 */
@Serializable
data class BudgetModeOption(
    val cost: Int,
    val description: String
)

/**
 * Response to BudgetModalDecision.
 * Contains the selected mode indices in the order they should execute.
 * The same index can appear multiple times (repeated mode selection).
 */
@Serializable
@SerialName("BudgetModalResponse")
data class BudgetModalResponse(
    override val decisionId: String,
    val selectedModeIndices: List<Int>
) : DecisionResponse

/**
 * Response to AssignDamageDecision.
 */
@Serializable
@SerialName("DamageAssignmentResponse")
data class DamageAssignmentResponse(
    override val decisionId: String,
    /** Map of target ID (creature or player) to damage amount */
    val assignments: Map<EntityId, Int>
) : DecisionResponse

/**
 * Response to SelectManaSourcesDecision.
 *
 * @property selectedSources Entity IDs of the mana sources to tap (ignored if autoPay is true)
 * @property autoPay If true, use the auto-tap suggestion instead of manual selection
 */
@Serializable
@SerialName("ManaSourcesSelectedResponse")
data class ManaSourcesSelectedResponse(
    override val decisionId: String,
    val selectedSources: List<EntityId> = emptyList(),
    val autoPay: Boolean = false,
    /**
     * Untapped artifacts/creatures the player taps to help pay a Ward—Waterbend cost (Avatar:
     * The Last Airbender) — each pays {1} of the generic. Empty for an ordinary mana payment.
     */
    val waterbendPermanents: Set<EntityId> = emptySet(),
    /**
     * The player explicitly refused to pay (only meaningful when
     * [SelectManaSourcesDecision.canDecline]).
     *
     * Declining used to be inferred purely from an empty submission, which stopped being
     * unambiguous once a player could activate mana abilities during the payment itself
     * (CR 605.3a — see [com.wingedsheep.engine.mechanics.mana.ManaPaymentWindow]): "I tapped my
     * own sources and the mana is already floating, just take it" also submits nothing. The flag
     * separates the two; [isDecline] keeps the old inference as the fallback for clients and AI
     * players that don't set it.
     */
    val declined: Boolean = false,
    /**
     * Colours of the Phyrexian pips of the required cost the player pays with 2 life each instead
     * of mana (CR 107.4f) — a multiset, like [PaymentStrategy.Explicit.phyrexianLifePayments].
     * Ignored with [autoPay], where the engine picks the fewest life payments that make the cost
     * payable. Only combat-tax payments ([SelectManaSourcesDecision.phyrexianLifePayable]) read it,
     * rejecting a multiset the cost's Phyrexian pips don't hold; other payment prompts ignore it.
     */
    val phyrexianLifePayments: List<com.wingedsheep.sdk.core.Color> = emptyList(),
) : DecisionResponse {

    /**
     * Whether this submission refuses the payment.
     *
     * @param floatingCoversCost true when the player's mana pool already covers the whole cost, in
     *   which case an empty submission means "pay with what I floated", not "decline".
     */
    fun isDecline(floatingCoversCost: Boolean): Boolean = when {
        declined -> true
        autoPay -> false
        selectedSources.isNotEmpty() || waterbendPermanents.isNotEmpty() || phyrexianLifePayments.isNotEmpty() -> false
        else -> !floatingCoversCost
    }
}

/**
 * Response to cancel a decision and go back to the previous choice.
 * Used when a decision supports cancellation (e.g., modal target selection
 * can cancel back to mode selection).
 */
@Serializable
@SerialName("CancelDecisionResponse")
data class CancelDecisionResponse(
    override val decisionId: String
) : DecisionResponse
