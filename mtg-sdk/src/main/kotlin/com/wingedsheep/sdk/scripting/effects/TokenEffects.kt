package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.sdk.scripting.text.replaceColorWords
import com.wingedsheep.sdk.scripting.text.replaceWords
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Token Effects
// =============================================================================

/**
 * Where a token's characteristics are written. [NOT_PRINTED] ones stand on the creating card at most as reminder
 * text, so a text change leaves them (CR 612.2): a keyword's rules fix them, or the card a token is named for
 * ("create a Tarmogoyf token"). Its stored name is KEYWORD, the one saved games and replays hold.
 */
@Serializable
enum class TokenTemplateSource {
    RULES_TEXT,
    @SerialName("KEYWORD") NOT_PRINTED,
}

/**
 * Create mixed token groups as one token-creation event, under one controller.
 * CreateTokenEffect describes one creature template; CreatePredefinedTokenEffect describes one
 * registered template. Neither can carry several templates without conflating their characteristics.
 * CompositeEffect sequences separate events and therefore cannot share event-scoped replacements.
 * Each group retains its own art, abilities, counters and entry riders.
 */
@SerialName("CreateTokenBatch")
@Serializable
data class CreateTokenBatchEffect(
    val groups: List<Effect>,
    val controller: EffectTarget? = null,
) : Effect {
    init {
        require(groups.all {
            when (it) {
                is CreateTokenEffect -> it.controller == null
                is CreatePredefinedTokenEffect -> it.controller == null
                else -> false
            }
        }) { "Token batches accept creature/predefined groups; specify their shared controller on the batch" }
        // A batch is one creation event and can't pause between groups for a defender choice.
        require(groups.none { it is CreateTokenEffect && it.attackDefender != EnteringAttackDefender.JOIN_SOURCE }) {
            "Token batches can't ask for a defender per token"
        }
    }
    override val description: String = groups.joinToString(" and ") { it.description }
    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newGroups = groups.applyTextReplacement(replacer)
        return if (newGroups === groups) this else copy(groups = newGroups)
    }
}

/**
 * What a creature token put onto the battlefield attacking is attacking (CR 508.4: unless the
 * effect says, its controller chooses, as it enters, a defending player, a planeswalker a defending
 * player controls, or a battle a defending player protects).
 */
@Serializable
enum class EnteringAttackDefender {
    /**
     * Join the source's attack, players only, never a prompt: the source's defending player when
     * that is one of the controller's opponents, else an opponent already defending in this combat,
     * else the first opponent. Right for text that names the defender — "tapped and attacking
     * **that player**" / "that opponent". Existing cards with a bare "tapped and attacking" that
     * still use it are pending migration to [CONTROLLER_CHOOSES].
     */
    JOIN_SOURCE,

    /**
     * CR 508.4 as printed: for each token, its controller chooses among the defending players, the
     * planeswalkers they control and the battles they protect — one choice per token, so two
     * tokens may attack different defenders. A single legal choice is taken without asking; with
     * none (outside combat, or a token controller who isn't the attacking player — CR 506.3b) the
     * token enters but isn't attacking.
     */
    CONTROLLER_CHOOSES,

    /**
     * The same player, planeswalker or battle as the attacking creature returned to its owner's
     * hand to pay the resolving ability's cost — ninjutsu (CR 702.49c). Only a single-card
     * [MoveToZoneEffect] onto the battlefield takes it (token creation has no returned attacker to
     * follow). If that defender is no longer a legal attack target as the card enters (a player
     * who left, a planeswalker or battle no longer on the battlefield), the card enters but is
     * never attacking (CR 506.3c).
     */
    RETURNED_ATTACKER,
}

/**
 * Create token effect.
 * "Create a 1/1 white Soldier creature token" or "Create X 1/1 green Insect creature tokens"
 *
 * Supports both fixed and dynamic counts via [DynamicAmount].
 *
 * @property count Number of tokens to create (fixed or dynamic)
 * @property power Token power
 * @property toughness Token toughness
 * @property colors Token colors
 * @property creatureTypes Token creature types (e.g., "Soldier", "Kithkin")
 * @property keywords Keywords the token has (e.g., flying, vigilance)
 * @property name Optional token name (defaults to creature types + "Token")
 * @property imageUri Optional image URI for the token artwork
 * @property controller Who receives the token. Null means the spell/ability controller (default).
 *   Use [EffectTarget.TargetController] to give the token to the controller of a targeted permanent.
 * @property exileAtStep If set, create delayed triggers to exile the created tokens at this step.
 *   Used for "Create tokens... Exile them at the beginning of the next end step" patterns (e.g., Valduk, Kiki-Jiki).
 * @property sacrificeAtStep If set, create delayed triggers to sacrifice the created tokens at this step.
 *   The sacrifice sibling of [exileAtStep] — tokens go to the graveyard (firing dies/leaves and
 *   "whenever you sacrifice" triggers) rather than being exiled. Used by Mobilize N
 *   ("Sacrifice those tokens at the beginning of the next end step").
 */
@SerialName("CreateToken")
@Serializable
data class CreateTokenEffect(
    val count: DynamicAmount = DynamicAmount.Fixed(1),
    val power: Int,
    val toughness: Int,
    val colors: Set<Color>,
    val creatureTypes: Set<String>,
    val keywords: Set<Keyword> = emptySet(),
    val name: String? = null,
    val imageUri: String? = null,
    val controller: EffectTarget? = null,
    val dynamicPower: DynamicAmount? = null,
    val dynamicToughness: DynamicAmount? = null,
    val tapped: Boolean = false,
    val attacking: Boolean = false,
    val legendary: Boolean = false,
    val artifactToken: Boolean = false,
    /**
     * When true the token is an *enchantment* creature — its type line gains the ENCHANTMENT card
     * type alongside CREATURE (e.g. Duskmourn's "1/1 white Glimmer enchantment creature token").
     * The sibling of [artifactToken] for the enchantment-creature shape; both may be set at once
     * (an artifact enchantment creature token).
     */
    val enchantmentToken: Boolean = false,
    val staticAbilities: List<StaticAbility> = emptyList(),
    val triggeredAbilities: List<TriggeredAbility> = emptyList(),
    /**
     * Activated abilities the token has, e.g. a Mercenary token with
     * `"{T}: Target creature you control gets +1/+0 until end of turn. Activate only as a sorcery."`
     * (Mourner's Surprise). Like [staticAbilities] and [triggeredAbilities] they are part of the
     * token's copiable values (CR 111.3, CR 707.2): the engine stamps them on the token's
     * `CardComponent`, so a copy of the token has them and "loses all abilities" removes them.
     * Mana abilities are the exception: they're granted permanently via
     * `GameState.grantedActivatedAbilities`, the store the mana solver reads.
     */
    val activatedAbilities: List<ActivatedAbility> = emptyList(),
    val exileAtStep: Step? = null,
    val sacrificeAtStep: Step? = null,
    /** Counters to place on the token when it enters the battlefield. */
    val initialCounters: Map<CounterType, Int> = emptyMap(),
    val dynamicInitialCounters: Map<CounterType, DynamicAmount> = emptyMap(),
    /**
     * If set, the token's color is the color the source locked into this cast-choice slot
     * (rather than the fixed [colors]) — e.g. Riptide Replicator "of the chosen color".
     * Read from the source's cast-choices bag at resolution; null means use [colors].
     */
    val colorsFromChoice: com.wingedsheep.sdk.scripting.ChoiceSlot? = null,
    /**
     * If set, the token's creature type is the type the source locked into this cast-choice slot
     * (rather than the fixed [creatureTypes]) — e.g. Riptide Replicator "of the chosen type".
     * Read from the source's cast-choices bag at resolution; null means use [creatureTypes].
     */
    val creatureTypesFromChoice: com.wingedsheep.sdk.scripting.ChoiceSlot? = null,
    /**
     * When true, stamp each created token with a provenance record of the creating permanent (the
     * effect's source). Later abilities can then recognize "tokens created with this creature" via
     * the [com.wingedsheep.sdk.scripting.predicates.StatePredicate.CreatedBySource] filter. Used by
     * Tetravus, which converts its +1/+1 counters into Tetravite tokens and reabsorbs *those same*
     * tokens. Off by default (most token-makers don't need provenance).
     */
    val stampCreator: Boolean = false,
    /**
     * Numeric keyword abilities the token is printed with — "a 3/3 green Phyrexian Beast creature
     * token with toxic 1" (Goliath Hatchery) is `listOf(KeywordAbility.toxic(1))`. The sibling of
     * [keywords] for keywords that carry an N, which a bare [Keyword] can't hold; the engine
     * attaches them exactly as it does a card's printed ones, so the token's toxic reaches combat
     * damage and "creatures with toxic".
     */
    val numericKeywords: List<com.wingedsheep.sdk.scripting.KeywordAbility.Numeric> = emptyList(),
    /**
     * What an [attacking] token is attacking — see [EnteringAttackDefender]. The default joins the
     * source's attack against a player and asks nothing; [EnteringAttackDefender.CONTROLLER_CHOOSES]
     * is the plain CR 508.4 reading of "tapped and attacking" with no "that player": the token's
     * controller picks a player, planeswalker or battle for each token as it enters (Caesar,
     * Legion's Emperor). With [attackedPlayer] set, that choice narrows to "that player or a
     * planeswalker they control". Requires [attacking]. A token controller who isn't an attacking
     * player gets no defender at all (CR 506.3b) — the token enters but isn't attacking.
     */
    val attackDefender: EnteringAttackDefender = EnteringAttackDefender.JOIN_SOURCE,
    /**
     * The player an [attacking] token attacks, when the effect names one. Alone (the default
     * [attackDefender]) it is "tapped and attacking **that player**": a player who is no longer in
     * the game (CR 508.4a) or isn't an opponent of the token's controller gets no attacker — the
     * token enters, never attacking. With [EnteringAttackDefender.CONTROLLER_CHOOSES] it is "attacking
     * **that player or a planeswalker they control**" (Adeline, Resplendent Cathar, inside a
     * `ForEachPlayer(EachOpponent)` loop where it is the visited opponent): the controller picks per
     * token among that player and their planeswalkers, and isn't asked when there's one choice.
     * Requires [attacking].
     */
    val attackedPlayer: EffectTarget? = null,
    /**
     * Pipeline collections whose cards lend the token **all of their triggered abilities** — "create
     * Vecna, a legendary 8/8 … token with indestructible and all triggered abilities of the exiled
     * cards" (The Book of Vile Darkness). Read once, as the token is created: each card's printed
     * triggered abilities become part of the token's copiable values (the Book's ruling), so a gained
     * "when this enters" ability triggers on the token's own entry and a copy of the token keeps them.
     * Face-down cards lend nothing (they have no abilities, CR 708.2). Only the triggered abilities a
     * card's definition declares are read — keyword-derived triggers (prowess, exalted, bushido …) are
     * not, since none of the motivating cards has one. The sibling of
     * [triggeredAbilities] for abilities named by the cards a resolution gathered rather than printed
     * on the token-maker.
     */
    val triggeredAbilitiesOf: List<String> = emptyList(),
    /**
     * Devour the token is created with — "create a 1/1 red and green Dragon creature token with
     * flying and devour 2" (Dragon Broodmother). Devour (CR 702.82) is an as-enters replacement:
     * as each token enters, its controller may sacrifice any number of permanents matching
     * [com.wingedsheep.sdk.scripting.EntersWithDevour.sacrificeFilter] and the token enters with
     * [com.wingedsheep.sdk.scripting.EntersWithDevour.multiplier] times that many counters. The
     * engine asks once per token, before any of them exists (so tokens created by the same event
     * can't devour each other), and the token shows [com.wingedsheep.sdk.core.Keyword.DEVOUR].
     * The sibling of a card's printed `EntersWithDevour` replacement for a token-maker that
     * describes the token inline; a token minted from a card definition reads the definition's own.
     */
    val devour: com.wingedsheep.sdk.scripting.EntersWithDevour? = null,
    val templateSource: TokenTemplateSource = TokenTemplateSource.RULES_TEXT,
    /** Copiable characteristics of a token with a mana cost, a CDA or the land card type. */
    val manaCost: com.wingedsheep.sdk.core.ManaCost = com.wingedsheep.sdk.core.ManaCost.ZERO,
    val characteristicStats: com.wingedsheep.sdk.model.CreatureStats? = null,
    val landToken: Boolean = false,
) : Effect {
    init {
        require(attackDefender != EnteringAttackDefender.RETURNED_ATTACKER) { "RETURNED_ATTACKER is for MoveToZoneEffect only" }
        require(attackDefender == EnteringAttackDefender.JOIN_SOURCE || attacking) {
            "attackDefender = CONTROLLER_CHOOSES needs attacking = true"
        }
        require(attackedPlayer == null || attacking) { "attackedPlayer needs attacking = true" }
    }

    constructor(
        count: Int,
        power: Int,
        toughness: Int,
        colors: Set<Color>,
        creatureTypes: Set<String>,
        keywords: Set<Keyword> = emptySet(),
        name: String? = null,
        imageUri: String? = null,
        controller: EffectTarget? = null,
        legendary: Boolean = false
    ) : this(DynamicAmount.Fixed(count), power, toughness, colors, creatureTypes, keywords, name, imageUri, controller, legendary = legendary, artifactToken = false)

    override val description: String = buildString {
        val pt = if (dynamicPower != null && dynamicToughness != null) {
            "${dynamicPower.description}/${dynamicToughness.description}"
        } else "$power/$toughness"
        val colorWord = if (colorsFromChoice != null) "the chosen color"
            else colors.joinToString(" and ") { it.displayName.lowercase() }
        val typeWord = if (creatureTypesFromChoice != null) "the chosen type"
            else creatureTypes.joinToString(" ")
        // "enchantment creature" — the extra card type precedes "creature". (artifactToken is
        // intentionally not rendered here to keep existing artifact-token descriptions stable.)
        val cardTypeWord = if (enchantmentToken) "enchantment creature" else "creature"
        append("Create ")
        // "Create a tapped 2/2 black Zombie creature token" (Drana's Chosen, Null Caller).
        val tappedWord = if (tapped) "tapped " else ""
        when (val c = count) {
            is DynamicAmount.Fixed -> {
                append(if (c.amount == 1) "a" else "${c.amount}")
                append(" $tappedWord$pt $colorWord $typeWord $cardTypeWord token")
                if (c.amount != 1) append("s")
            }
            else -> {
                append("${c.description} $tappedWord$pt $colorWord $typeWord $cardTypeWord tokens")
            }
        }
        val keywordWords = keywords.map { it.name.lowercase() } +
            numericKeywords.map { "${it.keyword.displayName.lowercase()} ${it.n}" } +
            listOfNotNull(devour?.let { it.description.substringBefore(" (").lowercase() })
        if (keywordWords.isNotEmpty()) {
            append(" with ")
            append(keywordWords.joinToString(", "))
        }
        // Render granted activated abilities as quoted reminder text, e.g.
        // `with "{T}: Target creature you control gets +1/+0 until end of turn."`.
        for (ability in activatedAbilities) {
            append(if (keywordWords.isEmpty()) " with " else " and ")
            append("\"${ability.description}\"")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newCount = count.applyTextReplacement(replacer)
        val printed = templateSource == TokenTemplateSource.RULES_TEXT
        val newCounters = dynamicInitialCounters.mapValues { (_, amount) -> amount.applyTextReplacement(replacer) }
        if (!printed) {
            return if (newCount === count && newCounters == dynamicInitialCounters) this
            else copy(count = newCount, dynamicInitialCounters = newCounters)
        }
        val newTypes = if (creatureTypesFromChoice == null)
            creatureTypes.mapTo(linkedSetOf(), replacer::replaceCreatureType) else creatureTypes
        val newColors = if (colorsFromChoice == null) colors.replaceColorWords(replacer) else colors
        val newPower = dynamicPower?.applyTextReplacement(replacer)
        val newToughness = dynamicToughness?.applyTextReplacement(replacer)
        val newStats = characteristicStats?.applyTextReplacement(replacer)
        val newStatics = staticAbilities.applyTextReplacement(replacer)
        val newTriggered = triggeredAbilities.applyTextReplacement(replacer)
        val newActivated = activatedAbilities.applyTextReplacement(replacer)
        val newKeywords = keywords.replaceWords(replacer)
        val newNumeric = numericKeywords.map { it.applyTextReplacement(replacer) }
        val newDevour = devour?.applyTextReplacement(replacer) as com.wingedsheep.sdk.scripting.EntersWithDevour?
        return if (newCount === count && newCounters == dynamicInitialCounters && newTypes == creatureTypes &&
            newColors == colors && newPower === dynamicPower && newToughness === dynamicToughness &&
            newStats === characteristicStats && newStatics === staticAbilities && newTriggered === triggeredAbilities &&
            newActivated === activatedAbilities && newKeywords === keywords && newNumeric == numericKeywords && newDevour === devour) this
        else copy(count = newCount, dynamicInitialCounters = newCounters, creatureTypes = newTypes, colors = newColors,
            dynamicPower = newPower, dynamicToughness = newToughness, characteristicStats = newStats,
            staticAbilities = newStatics, triggeredAbilities = newTriggered, activatedAbilities = newActivated,
            keywords = newKeywords, numericKeywords = newNumeric, devour = newDevour)
    }
}

/**
 * Pipeline collection name under which [CreatePredefinedTokenEffect] publishes the
 * entity IDs of the tokens it just created. Sibling effects in a [CompositeEffect]
 * can address those tokens via `EffectTarget.PipelineTarget(CREATED_TOKENS, index)`.
 *
 * Used by composition patterns like Incubate, where one atomic creates the token
 * and the next atomic puts counters on it.
 */
const val CREATED_TOKENS = "createdTokens"

/**
 * Create predefined artifact tokens (Treasure, Food, Lander, etc.).
 *
 * The [tokenType] must match a CardDefinition registered in PredefinedTokens. The engine
 * looks up the token's type line, abilities, and metadata from the CardDefinition at runtime.
 *
 * Created token entity IDs are published to the pipeline under [CREATED_TOKENS] so
 * sibling effects in a composite (e.g. AddCounters for Incubate) can address them.
 *
 * To add a new predefined token type:
 * 1. Add a CardDefinition to `PredefinedTokens.kt` (mtg-sets)
 * 2. Add a facade method to `Effects.kt` (e.g., `Effects.CreateClue()`)
 *
 * @property tokenType Name of the predefined token (must match a registered CardDefinition)
 * @property count Number of tokens to create
 * @property controller Who controls the created tokens (null = spell controller)
 * @property tapped Whether the created tokens enter the battlefield tapped
 */
@SerialName("CreatePredefinedToken")
@Serializable
data class CreatePredefinedTokenEffect(
    val tokenType: String,
    val count: Int = 1,
    val controller: EffectTarget? = null,
    val tapped: Boolean = false,
    /**
     * If set, the engine evaluates this at resolution time and uses the result as the
     * token count instead of [count]. Used by Lobelia Sackville-Baggins ("create X
     * Treasure tokens, where X is the exiled card's power").
     */
    val dynamicCount: DynamicAmount? = null,
    /**
     * Overrides the token's art. Predefined tokens (Treasure, Map, …) carry one canonical
     * printing in `PredefinedTokens.kt` shared engine-wide, but the same token has different
     * art in every set. A card can pass its set's printing here so it mints the in-set version;
     * `null` falls back to the predefined token's own image.
     */
    val imageUri: String? = null,
    /** When the token shares its name with a printed card, its registry key must be distinct. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val nameOverride: String? = null,
    /** Copiable power and toughness fixed at creation, including on noncreature Vehicles. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val dynamicPower: DynamicAmount? = null,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val dynamicToughness: DynamicAmount? = null
) : Effect {
    init {
        require((dynamicPower == null) == (dynamicToughness == null)) { "Supply both power and toughness" }
    }

    override val description: String = buildString {
        append(if (dynamicCount != null) "Create " else if (count == 1) "Create a " else "Create $count ")
        if (dynamicCount != null) append("X ")
        if (tapped) append("tapped ")
        append(nameOverride ?: tokenType)
        append(if (dynamicCount != null || count != 1) " tokens" else " token")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newDynamicCount = dynamicCount?.applyTextReplacement(replacer)
        val newPower = dynamicPower?.applyTextReplacement(replacer)
        val newToughness = dynamicToughness?.applyTextReplacement(replacer)
        return if (newDynamicCount === dynamicCount && newPower === dynamicPower && newToughness === dynamicToughness) this
        else copy(dynamicCount = newDynamicCount, dynamicPower = newPower, dynamicToughness = newToughness)
    }
}

/**
 * Investigate (keyword action, CR 701.16a): "create a Clue token", performed [count] times.
 *
 * A separate effect from `CreatePredefinedTokenEffect("Clue")` because investigating is an *event*
 * the printed text can watch — "whenever you investigate" (Erdwal Illuminator) — while a card that
 * merely says "create a Clue token" has not investigated. Each repetition is its own investigate,
 * so "investigate twice" fires a "whenever you investigate" payoff twice; the action still happened
 * when a replacement changed or removed the Clue it would have created.
 *
 * The Clues are created and published under [CREATED_TOKENS] exactly as the predefined-token
 * effect does, including token-count replacements and token substitutions.
 *
 * @property count How many times to investigate, evaluated once at resolution; zero investigates
 *   not at all
 * @property controller Who investigates and controls the Clues (null = the effect's controller)
 */
@SerialName("Investigate")
@Serializable
data class InvestigateEffect(
    val count: DynamicAmount = DynamicAmount.Fixed(1),
    val controller: EffectTarget? = null
) : Effect {
    override val description: String = buildString {
        if (controller != null) append("${controller.description} ")
        append("Investigate")
        when (count) {
            DynamicAmount.Fixed(1) -> {}
            DynamicAmount.Fixed(2) -> append(" twice")
            is DynamicAmount.Fixed -> append(" ${count.amount} times")
            else -> append(" X times")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newCount = count.applyTextReplacement(replacer)
        return if (newCount !== count) copy(count = newCount) else this
    }
}

/**
 * Create a named Aura token attached to a target object: a Role ("create a Wicked Role token
 * attached to up to one target creature") or any other predefined Aura token ("create a green Aura
 * enchantment token named Settlement attached to up to one target land you control").
 *
 * The token's characteristics — its enchant restriction above all — come from the token
 * `CardDefinition` registered under [tokenName] (PredefinedTokens). No token is created when the
 * object is undefined (an unchosen "up to one" target) or the token couldn't legally enchant it
 * (CR 303.4i). A Role replaces any Role the same player already controls on that object
 * (CR 303.7a).
 *
 * @property tokenName The token's registered name (e.g. "Sorcerer Role", "Settlement")
 * @property target The object to attach the token to
 */
@SerialName("CreateAuraToken")
@Serializable
data class CreateAuraTokenEffect(
    val tokenName: String,
    val target: EffectTarget = EffectTarget.ContextTarget(0)
) : Effect {
    override val description: String = "Create a $tokenName token attached to ${target.description}"
}

/**
 * Create a token that's a copy of the source permanent.
 * "Create a token that's a copy of Mishra's Self-Replicator."
 *
 * The token copies the source's copiable values (name, mana cost, colors, types,
 * abilities, power/toughness) from its CardComponent and CardDefinition. The token
 * enters with summoning sickness and is marked as a token (TokenComponent).
 *
 * The source is determined by [EffectTarget.Self] — the permanent that has this ability.
 */
@SerialName("CreateTokenCopyOfSource")
@Serializable
data class CreateTokenCopyOfSourceEffect(
    val count: Int = 1,
    /** Override the token's base power (null = copy source's power) */
    val overridePower: Int? = null,
    /** Override the token's base toughness (null = copy source's toughness) */
    val overrideToughness: Int? = null,
    /** If set, create delayed triggers to exile the created tokens at this step. */
    val exileAtStep: Step? = null,
    /**
     * Extra card types to union onto the token's type line on top of the source's types.
     * Use the [com.wingedsheep.sdk.core.CardType] `name` (e.g. `"ARTIFACT"`).
     *
     * Models the "except it's a [type] in addition to its other types" copy clause —
     * the token has every type the source had, plus the listed types. First used for
     * Vaultborn Tyrant's death trigger ("create a token that's a copy of it, except
     * it's an artifact in addition to its other types"); any future copy-token effect
     * with the same shape can reuse the same field.
     */
    val addCardTypes: Set<String> = emptySet(),
    /**
     * If true, the token copy is not legendary — the "except it's not legendary" copy clause
     * (e.g. Ran and Shaw's "create a token that's a copy of Ran and Shaw, except it's not
     * legendary"). Mirrors [CreateTokenCopyOfEquippedCreatureEffect.removeLegendary].
     */
    val removeLegendary: Boolean = false,
    /**
     * The "except …" clause in the shared [CopyExceptions] vocabulary — the authoring surface for
     * anything the flat riders above can't say (a name, added subtypes or colors, a half-specified
     * P/T). Layered over those riders by [copyExceptions], so the two can be combined and neither
     * silently drops the other.
     *
     * The riders stay for the cards that already use them; **new copy exceptions go here.**
     */
    val exceptions: CopyExceptions = CopyExceptions.None,
) : Effect {
    /**
     * This effect's copy exceptions (CR 707.9) in the shared [CopyExceptions] vocabulary, exactly as
     * [CreateTokenCopyOfTargetEffect.copyExceptions] does for the targeted sibling — so the
     * self-copy path runs the same engine-side arithmetic instead of a third hand-rolled version.
     *
     * [exceptions] layered over the legacy flat riders, which are projected into the same type here.
     */
    val copyExceptions: CopyExceptions
        get() = exceptions.over(
            CopyExceptions(
                removedSupertypes = if (removeLegendary) setOf(Supertype.LEGENDARY) else emptySet(),
                // The legacy field is `Set<String>` of CardType names; unparseable entries are
                // dropped exactly as the executor used to drop them.
                addedCardTypes = addCardTypes.mapNotNull { name ->
                    runCatching { CardType.valueOf(name.uppercase()) }.getOrNull()
                }.toSet(),
                // Historically this path applied a P/T override only when *both* halves were given;
                // keeping that pairing avoids re-interpreting any existing card.
                powerOverride = overridePower?.takeIf { overrideToughness != null },
                toughnessOverride = overrideToughness?.takeIf { overridePower != null },
            )
        )

    override val description: String = buildString {
        append("Create ")
        if (count == 1) append("a token that's a copy of this creature")
        else append("$count tokens that are copies of this creature")
        val excepts = mutableListOf<String>()
        if (overridePower != null && overrideToughness != null) {
            excepts.add("it's $overridePower/$overrideToughness")
        }
        if (removeLegendary) {
            excepts.add("it's not legendary")
        }
        if (addCardTypes.isNotEmpty()) {
            val typeWords = addCardTypes.map { it.lowercase() }
            excepts.add("it's ${if (count == 1) "an " else ""}${typeWords.joinToString(" ")} in addition to its other types")
        }
        if (excepts.isNotEmpty()) {
            append(", except ")
            append(excepts.joinToString(" and "))
        }
        if (exileAtStep != null) {
            append(". Exile ${if (count == 1) "it" else "them"} at the beginning of the next ${exileAtStep.displayName}")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newExceptions = exceptions.applyTextReplacement(replacer)
        return if (newExceptions !== exceptions) copy(exceptions = newExceptions) else this
    }

}

/**
 * Create a token that's a copy of an equipped/attached creature.
 * Used for equipment cards like Helm of the Host that create copies of the equipped creature.
 *
 * The source (this equipment) looks up its attached creature via [AttachedToComponent]
 * and creates a token copy of that creature. The token can optionally have legendary
 * removed and gain haste.
 *
 * @property removeLegendary If true, the token copy is not legendary
 * @property grantHaste If true, the token gains haste
 */
@SerialName("CreateTokenCopyOfEquippedCreature")
@Serializable
data class CreateTokenCopyOfEquippedCreatureEffect(
    val removeLegendary: Boolean = false,
    val grantHaste: Boolean = false
) : Effect {
    override val description: String = buildString {
        append("Create a token that's a copy of equipped creature")
        if (removeLegendary) append(", except the token isn't legendary")
        if (grantHaste) append(". That token gains haste")
    }
}

/**
 * Choose a permanent you control matching [filter], then create a token that's a copy of it.
 * "Choose an artifact or creature you control. Create a token that's a copy of it."
 *
 * The choice is made during resolution (not at cast time). The executor finds matching
 * permanents the controller controls, presents a selection decision, and creates a
 * token copy of the chosen permanent.
 *
 * @property filter Which permanents can be chosen (e.g., artifact or creature)
 */
@SerialName("CreateTokenCopyOfChosenPermanent")
@Serializable
data class CreateTokenCopyOfChosenPermanentEffect(
    val filter: GameObjectFilter = GameObjectFilter.Permanent
) : Effect {
    override val description: String =
        "Choose a ${filter.description} you control. Create a token that's a copy of it"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Create token copies of a targeted permanent.
 * "Create X tokens that are copies of target token you control."
 *
 * The target is chosen at cast time via [EffectTarget.ContextTarget]. At resolution,
 * creates [count] token copies of that targeted permanent.
 *
 * @property target The targeted permanent to copy (usually ContextTarget(0))
 * @property count Number of copies to create (supports DynamicAmount for X spells)
 * @property overridePower Override the token's base power (null = copy source's power)
 * @property overrideToughness Override the token's base toughness (null = copy source's toughness)
 * @property tapped Whether the copies enter tapped
 * @property attacking Whether the copies enter attacking
 * @property triggeredAbilities Additional triggered abilities granted to the copies
 */
@SerialName("CreateTokenCopyOfTarget")
@Serializable
data class CreateTokenCopyOfTargetEffect(
    val target: EffectTarget,
    val count: DynamicAmount = DynamicAmount.Fixed(1),
    val overridePower: Int? = null,
    val overrideToughness: Int? = null,
    val tapped: Boolean = false,
    val attacking: Boolean = false,
    val triggeredAbilities: List<TriggeredAbility> = emptyList(),
    /** Keywords granted to the token copy in addition to those copied from the source. */
    val addedKeywords: Set<Keyword> = emptySet(),
    /** Supertypes added to the token copy's type line (e.g., LEGENDARY for Adagia, Windswept Bastion). */
    val addedSupertypes: Set<Supertype> = emptySet(),
    /** Supertypes stripped from the token copy's type line (e.g., LEGENDARY for Impostor Syndrome). */
    val removedSupertypes: Set<Supertype> = emptySet(),
    /**
     * Replaces the token copy's colors outright (e.g., black for Ardyn, the Usurper's
     * "a 5/5 black Demon"). Null leaves the copied card's colors untouched.
     */
    val overrideColors: Set<Color>? = null,
    /**
     * Colors unioned onto the token copy's colors *in addition* to those copied (e.g. red for
     * The Jolly Balloon Man's "a 1/1 red Balloon creature in addition to its other colors and
     * types"). Distinct from [overrideColors] (which replaces). Ignored when [overrideColors] is
     * set.
     */
    val addedColors: Set<Color> = emptySet(),
    /**
     * Replaces the token copy's subtypes outright (e.g., Demon for Ardyn, the Usurper).
     * Null leaves the copied card's subtypes untouched.
     */
    val overrideSubtypes: Set<Subtype>? = null,
    /**
     * Subtypes unioned onto the token copy's subtypes *in addition* to those copied
     * (e.g., Golem for Nexus of Becoming's "a 3/3 Golem artifact creature in addition to
     * its other types"). Distinct from [overrideSubtypes] (which replaces). Ignored when
     * [overrideSubtypes] is set.
     */
    val addedSubtypes: Set<Subtype> = emptySet(),
    /**
     * Replaces the token copy's card types outright (e.g. Shelob, Child of Ungoliant's copy "is a
     * Food artifact ... and it loses all other card types" → {ARTIFACT}). Null leaves the copied
     * card's card types untouched. Note: when this drops CREATURE, the copy is no longer a creature,
     * so it won't enter attacking and copies no P/T meaning. Supersedes [addCardTypes], the same way
     * [overrideSubtypes] supersedes [addedSubtypes] — a printed clause is one or the other.
     */
    val overrideCardTypes: Set<CardType>? = null,
    /**
     * Activated abilities granted to the token copy in addition to those copied from the source
     * (e.g. Shelob, Child of Ungoliant grants the Food sacrifice ability
     * "{2}, {T}, Sacrifice this token: You gain 3 life"). Mirrors [CreateTokenEffect.activatedAbilities].
     */
    val activatedAbilities: List<ActivatedAbility> = emptyList(),
    /**
     * Static abilities granted to the token copy in addition to those copied from the source —
     * the "except it has \"[static ability]\"" copy clause. First used for Firion, Wild Rose
     * Warrior ("create a token that's a copy of it, except it has \"This Equipment's equip
     * abilities cost {2} less to activate\""), where the added static is
     * [com.wingedsheep.sdk.scripting.ReduceEquipCost] with `onlyOwnEquip = true`. Granted to the
     * token via `GameState.grantedStaticAbilities` (tokens have no CardDefinition), the same
     * channel as [activatedAbilities] / [triggeredAbilities]. Mirrors [CreateTokenEffect.staticAbilities].
     */
    val addedStaticAbilities: List<StaticAbility> = emptyList(),
    /**
     * If set, create delayed triggers to sacrifice each created token copy at this step
     * (the sacrifice sibling of [CreateTokenEffect.sacrificeAtStep]). Used for "create a
     * tapped token copy ... at the beginning of your next end step, sacrifice those tokens"
     * (Mardu Siegebreaker).
     */
    val sacrificeAtStep: Step? = null,
    /**
     * When [sacrificeAtStep] is set, gate the delayed sacrifice trigger to fire only on the
     * controller's turn — i.e. "at the beginning of *your* next end step" rather than the
     * very next end step of any player.
     */
    val sacrificeOnlyOnControllersTurn: Boolean = false,
    /**
     * Extra card types to union onto the token's type line on top of the copied permanent's
     * types. Use the [com.wingedsheep.sdk.core.CardType] `name` (e.g. `"ARTIFACT"`).
     *
     * Models the "except it's a [type] in addition to its other types" copy clause — the token
     * has every type the copied permanent had, plus the listed types. The targeted sibling of
     * [CreateTokenCopyOfSourceEffect.addCardTypes]. First used for Molten Duplication ("a copy of
     * target artifact or creature you control, except it's an artifact in addition to its other
     * types"); any future targeted copy-token effect with the same shape can reuse the field.
     */
    val addCardTypes: Set<String> = emptySet(),
    /**
     * If set, create delayed triggers to exile each created token copy at this step. The exile
     * sibling of [sacrificeAtStep], used for "create a token copy ... at the beginning of the
     * next end step, exile that token" (Sauron, the Necromancer). Unlike [sacrificeAtStep] the
     * token is *exiled* rather than sacrificed, and the firing step is the next matching step of
     * any player's turn ("the next end step", not "your next end step").
     */
    val exileAtStep: Step? = null,
    /**
     * When [exileAtStep] is set, the delayed exile is skipped if the source permanent is the
     * controller's Ring-bearer at the time the trigger fires (CR 701.54e) — i.e. "exile that
     * token unless [source] is your Ring-bearer" (Sauron, the Necromancer).
     */
    val exileUnlessSourceIsRingBearer: Boolean = false,
    /**
     * The player who creates (and so controls and owns) the token copy. `null` defaults to the
     * effect's controller — the normal "you create a token that's a copy of …" case. Set it to a
     * resolved player target for "**Target player** creates a token that's a copy of target
     * creature you control" (Echocasting Symposium): the chosen permanent is copied, but the new
     * token is put onto the battlefield under the named player's control. Mirrors
     * [CreateTokenEffect.controller].
     */
    val controller: EffectTarget? = null,
    /**
     * When true the token copy has **no mana cost** (and so mana value 0) rather than the copied
     * card's — the "except it … has no mana cost" copy clause on Embalm (CR 702.128a) and
     * Eternalize. A copiable value in its own right per the Cursecloth Wrappings ruling, so
     * anything that later copies the token also sees mana value 0.
     */
    val noManaCost: Boolean = false,
    /**
     * The "except …" clause in the shared [CopyExceptions] vocabulary — the authoring surface for
     * anything the flat riders above can't say, starting with [CopyExceptions.nameOverride] and a
     * half-specified P/T. Layered over those riders by [copyExceptions], so the two can be combined
     * and neither silently drops the other.
     *
     * The riders stay for the ~20 card definitions that already use them (and for their serialized
     * shape); **new copy exceptions go here.**
     */
    val exceptions: CopyExceptions = CopyExceptions.None,
    /**
     * Stamp each created token with a `CreatedByComponent` naming the effect's source permanent, so
     * `StatePredicate.CreatedBySource` / `GameObjectFilter.createdBySource()` can recognize *these*
     * tokens later even when several sources mint same-named ones. The copy-token sibling of
     * [CreateTokenEffect.stampCreator], and needed for the same reason: Dance of Many's "when this
     * enchantment leaves the battlefield, exile the token" has to find the one token it made.
     */
    val stampCreator: Boolean = false,
    /**
     * The created tokens are **embalmed** — "a token is 'embalmed' if it's created by a resolving
     * embalm ability" (CR 702.128b). Set only by [com.wingedsheep.sdk.dsl.embalmAbility]; read
     * through [com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsEmbalmed]
     * (`Conditions.SourceWasEmbalmed` — Vizier of Many Faces). Provenance, not a copy exception.
     */
    val embalmed: Boolean = false,
    /**
     * The object each token copy enters the battlefield **attached to** — "create a token that's a
     * copy of that Aura attached to that creature" (Arna Kennerüd, Skycaptain). Null (the default)
     * creates the tokens unattached, except that an Aura copy's controller then chooses a host as
     * it enters (CR 303.4f).
     *
     * The host is prescribed, so no choice is offered, and legality follows the entering-attached
     * rules rather than targeting (hexproof and shroud don't apply):
     *  - an **Aura** copy that can't legally enchant the host — or whose host has left the
     *    battlefield — isn't created at all (CR 303.4i);
     *  - an **Equipment** copy that can't legally equip it is created unattached (CR 301.5e);
     *  - a copy that is neither enters unattached (CR 303.4h).
     */
    val attachedTo: EffectTarget? = null,
    /**
     * The player an [attacking] copy attacks, when the effect specifies one — "tapped and
     * attacking **that player**" (myriad, CR 702.116a). Null (the default) leaves the choice to
     * the engine's CR 508.4 default: the source's defending player when that is one of the
     * creator's opponents, else an opponent already defending. A specified player who is no longer
     * in the game, or who isn't one of the creator's opponents, gets no attacker — the copy still
     * enters, but never attacking (CR 508.4a). With [attackDefender] =
     * [EnteringAttackDefender.CONTROLLER_CHOOSES] it reads "that player or a planeswalker they
     * control", as on [CreateTokenEffect.attackedPlayer]. Requires [attacking].
     */
    val attackedPlayer: EffectTarget? = null,
    /**
     * What an [attacking] copy attacks when the effect names no defender — see
     * [EnteringAttackDefender]. The default joins the source's attack against a player and asks
     * nothing; [EnteringAttackDefender.CONTROLLER_CHOOSES] is CR 508.4 as printed for a bare
     * "tapped and attacking" (Shaun, Father of Synths): the copy's controller picks a defending
     * player, planeswalker or battle per token, narrowed by [attackedPlayer] when set. Needs
     * [attacking]; a copy controller who isn't an attacking player gets no defender (CR 506.3b).
     * An Aura copy (whose host is chosen first) keeps the default.
     */
    val attackDefender: EnteringAttackDefender = EnteringAttackDefender.JOIN_SOURCE,
    /**
     * The copies' base power, **computed at resolution** — the dynamic form of [overridePower] for
     * an "except its power is …" clause whose number depends on the game (CR 707.9b: a copy
     * exception that sets power is a copiable value). Saw in Half: "except their power is half
     * that creature's power … Round up each time" snapshots `powerOf(creature) divRoundedUp 2` into a
     * pipeline number *before* destroying the creature, and passes that number here. Set together
     * with [baseToughness]; never alongside [overridePower]/[overrideToughness] or a P/T in
     * [exceptions]. Evaluated once per batch, so every copy gets the same value. A negative result
     * is a legal base P/T and is kept.
     */
    val basePower: DynamicAmount? = null,
    /** The copies' base toughness, computed at resolution — the partner of [basePower]. */
    val baseToughness: DynamicAmount? = null,
    /**
     * Counters each copy **enters with** — "the token enters with half that many +1/+1 counters
     * on it" (Ochre Jelly). The dynamic sibling of [CreateTokenEffect.initialCounters]: the amount
     * is evaluated once per batch at resolution, and the counters arrive as part of the token's
     * entry (CR 122.6), so counter-placement replacements (Hardened Scales) apply and ETB triggers
     * already see them — unlike a following `AddCountersToCollection(CREATED_TOKENS, …)`, which
     * puts them on after the token has entered. A non-positive amount puts none. A delayed
     * trigger snapshots these amounts when it is created, so a last-known count ("that many")
     * survives until it fires.
     */
    val initialCounters: Map<CounterType, DynamicAmount> = emptyMap(),
    val templateSource: TokenTemplateSource = TokenTemplateSource.RULES_TEXT,
) : Effect {
    init {
        require(attackedPlayer == null || attacking) { "attackedPlayer needs attacking = true" }
        require(attackDefender != EnteringAttackDefender.RETURNED_ATTACKER) { "RETURNED_ATTACKER is for MoveToZoneEffect only" }
        require(attackDefender == EnteringAttackDefender.JOIN_SOURCE || attacking) {
            "attackDefender = CONTROLLER_CHOOSES needs attacking = true"
        }
        require((basePower == null) == (baseToughness == null)) {
            "basePower and baseToughness are set together"
        }
        require(basePower == null || (overridePower == null && overrideToughness == null &&
            exceptions.powerOverride == null && exceptions.toughnessOverride == null &&
            !exceptions.retainPowerToughness)) {
            "basePower/baseToughness can't combine with another power/toughness exception"
        }
    }

    /**
     * This effect's copy exceptions (CR 707.9) in the shared [CopyExceptions] vocabulary — the same
     * value the permanent-copy path
     * ([EachPermanentBecomesCopyOfTargetEffect.exceptions]) carries, so both are applied by one
     * engine helper rather than two hand-rolled copies of the type-line math.
     *
     * [exceptions] layered over the legacy flat riders, which are projected into the same type here.
     */
    val copyExceptions: CopyExceptions
        get() = exceptions.over(
            CopyExceptions(
                addedKeywords = addedKeywords,
                addedSupertypes = addedSupertypes,
                removedSupertypes = removedSupertypes,
                // The legacy field is `Set<String>` of CardType names; unparseable entries are
                // dropped exactly as the executor used to drop them.
                addedCardTypes = addCardTypes.mapNotNull { name ->
                    runCatching { CardType.valueOf(name.uppercase()) }.getOrNull()
                }.toSet(),
                overrideCardTypes = overrideCardTypes,
                addedSubtypes = addedSubtypes,
                overrideSubtypes = overrideSubtypes,
                addedColors = addedColors,
                overrideColors = overrideColors,
                // Historically the token path applied a P/T override only when *both* halves were
                // given; keeping that pairing avoids re-interpreting any existing card.
                powerOverride = overridePower?.takeIf { overrideToughness != null },
                toughnessOverride = overrideToughness?.takeIf { overridePower != null },
                noManaCost = noManaCost,
            )
        )

    override val description: String = buildString {
        append("Create ${count.description} token copies of target permanent")
        // Merge any copiable-value overrides into one clause, e.g. "except it's a 5/5 black Demon".
        val pt = if (overridePower != null && overrideToughness != null) "$overridePower/$overrideToughness" else null
        val color = overrideColors?.joinToString(" ") { it.displayName.lowercase() }
        val type = overrideSubtypes?.joinToString(" ") { it.value }
        val descriptor = listOfNotNull(pt, color, type).joinToString(" ")
        if (descriptor.isNotEmpty()) {
            val pronoun = if (count == DynamicAmount.Fixed(1)) "it's" else "they're"
            // Article only when the descriptor ends in a type noun ("a Demon"); a bare P/T or
            // color reads fine without one ("it's 5/5", "it's black").
            val article = if (type != null) {
                if (descriptor.first().lowercaseChar() in "aeiou") "an " else "a "
            } else ""
            append(", except $pronoun $article$descriptor")
        }
        if (basePower != null && baseToughness != null) {
            val pronoun = if (count == DynamicAmount.Fixed(1)) "its" else "their"
            append(", except $pronoun base power is ${basePower.description} and $pronoun base toughness is ${baseToughness.description}")
        }
        if (tapped) append(" tapped")
        if (attacking) append(" and attacking")
        if (removedSupertypes.isNotEmpty()) {
            append(", except ${if (count == DynamicAmount.Fixed(1)) "it's" else "they're"} not ${
                removedSupertypes.joinToString(" ") { it.displayName.lowercase() }
            }")
        }
        if (addedSupertypes.isNotEmpty()) {
            append(", except ${if (count == DynamicAmount.Fixed(1)) "it's" else "they're"} ${
                addedSupertypes.joinToString(" ") { it.displayName.lowercase() }
            }")
        }
        if (addCardTypes.isNotEmpty() || addedSubtypes.isNotEmpty()) {
            val pronoun = if (count == DynamicAmount.Fixed(1)) "it's" else "they're"
            val typeWords = (addedSubtypes.map { it.value } + addCardTypes.map { it.lowercase() })
                .joinToString(" ")
            val article = if (count == DynamicAmount.Fixed(1)) {
                if (typeWords.first().lowercaseChar() in "aeiou") "an " else "a "
            } else ""
            append(", except $pronoun $article$typeWords in addition to its other types")
        }
        if (overrideCardTypes != null) {
            append(", except ${if (count == DynamicAmount.Fixed(1)) "it's" else "they're"} ${
                overrideCardTypes.joinToString(" ") { it.displayName.lowercase() }
            } and loses all other card types")
        }
        if (addedKeywords.isNotEmpty()) {
            append(" with ${addedKeywords.joinToString(", ") { it.displayName.lowercase() }}")
        }
        if (attachedTo != null) append(" attached to ${attachedTo.description}")
        for ((counterType, amount) in initialCounters) {
            val pronoun = if (count == DynamicAmount.Fixed(1)) "It enters" else "They enter"
            append(". $pronoun with ${amount.description} ${counterType.printed} counters on ${if (count == DynamicAmount.Fixed(1)) "it" else "them"}")
        }
        if (exileAtStep != null) {
            val pronoun = if (count == DynamicAmount.Fixed(1)) "that token" else "those tokens"
            append(". At the beginning of the next ${exileAtStep.name.lowercase()} step, exile $pronoun")
            if (exileUnlessSourceIsRingBearer) append(" unless this creature is your Ring-bearer")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        if (templateSource == TokenTemplateSource.NOT_PRINTED) return this
        val newExceptions = exceptions.applyTextReplacement(replacer)
        val added = addedColors.replaceColorWords(replacer)
        val overrides = overrideColors?.replaceColorWords(replacer)
        val newCount = count.applyTextReplacement(replacer)
        val newStatics = addedStaticAbilities.applyTextReplacement(replacer)
        val newOverrideSubtypes = overrideSubtypes?.mapTo(linkedSetOf(), replacer::replaceSubtype)
        val newAddedSubtypes = addedSubtypes.mapTo(linkedSetOf(), replacer::replaceSubtype)
        val newTriggeredAbilities = triggeredAbilities.applyTextReplacement(replacer)
        val newActivatedAbilities = activatedAbilities.applyTextReplacement(replacer)
        val newKeywords = addedKeywords.replaceWords(replacer)
        val newBasePower = basePower?.applyTextReplacement(replacer)
        val newBaseToughness = baseToughness?.applyTextReplacement(replacer)
        val newInitialCounters = initialCounters.mapValues { (_, amount) -> amount.applyTextReplacement(replacer) }
        return if (newCount === count && newStatics === addedStaticAbilities && newExceptions === exceptions &&
            added == addedColors && overrides == overrideColors && newOverrideSubtypes == overrideSubtypes &&
            newAddedSubtypes == addedSubtypes && newTriggeredAbilities === triggeredAbilities &&
            newActivatedAbilities === activatedAbilities && newKeywords === addedKeywords && newBasePower === basePower &&
            newBaseToughness === baseToughness && newInitialCounters == initialCounters) this
        else copy(exceptions = newExceptions, addedColors = added, overrideColors = overrides, count = newCount,
            addedStaticAbilities = newStatics, overrideSubtypes = newOverrideSubtypes,
            addedSubtypes = newAddedSubtypes, triggeredAbilities = newTriggeredAbilities,
            activatedAbilities = newActivatedAbilities, addedKeywords = newKeywords, basePower = newBasePower, baseToughness = newBaseToughness,
            initialCounters = newInitialCounters)
    }

}

/**
 * Create a token that's a copy of a *randomly chosen* creature card whose mana value equals
 * [manaValue]. The Momir Basic avatar's payoff
 * (<https://mtg.fandom.com/wiki/Momir>): "Create a token that's a copy of a randomly chosen
 * creature card with mana value X."
 *
 * The candidate pool is the set-scoped creature list carried on the active
 * [com.wingedsheep.sdk.core.Format.MomirBasic.eligibleCreatureNames] — the executor filters it to
 * the cards whose mana value equals the resolved [manaValue], then picks one with the game's
 * seeded RNG (replay-stable). If no creature has that mana value, nothing happens (the cost was
 * still paid). The minted token's own `{X}` reads 0 (it never went on the stack).
 *
 * Creatures with [com.wingedsheep.sdk.model.CardDefinition.hasNoManaCost] are never candidates:
 * having no mana cost is an *unpayable* cost (CR 202.1b / CR 118.6), so they'd land in the
 * `[manaValue] == 0` bucket while being uncastable non-cards (the meld results, CR 701.42). A
 * printed `{0}` is payable and stays eligible.
 *
 * Parameterized over [manaValue] (a [DynamicAmount]) rather than baking in "X" so the same
 * primitive serves any "random creature of mana value N" effect; the avatar passes
 * [DynamicAmount.XValue].
 */
@SerialName("CreateRandomCreatureTokenWithManaValue")
@Serializable
data class CreateRandomCreatureTokenWithManaValueEffect(
    val manaValue: DynamicAmount,
) : Effect {
    override val description: String =
        "Create a token that's a copy of a randomly chosen creature card with mana value ${manaValue.description}"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newManaValue = manaValue.applyTextReplacement(replacer)
        return if (newManaValue === manaValue) this else copy(manaValue = newManaValue)
    }
}
