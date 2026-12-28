package com.wingedsheep.ai.audit

import com.wingedsheep.engine.mechanics.targeting.UntargetableByRules
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.CantBeTargetedBy
import com.wingedsheep.ai.draftsim.DraftsimData
import com.wingedsheep.ai.engine.AiProfile
import com.wingedsheep.ai.engine.LimitedCardRater
import com.wingedsheep.ai.engine.advisor.CardAdvisorRegistry
import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.ai.engine.evaluation.StatRelevance
import com.wingedsheep.ai.engine.knowledge.ChosenBody
import com.wingedsheep.ai.engine.knowledge.EntryCounters
import com.wingedsheep.ai.engine.knowledge.CardIntent
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.LossShields
import com.wingedsheep.ai.engine.knowledge.VehicleBody
import com.wingedsheep.ai.engine.knowledge.SelfAnimation
import com.wingedsheep.ai.engine.knowledge.Speed
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.CanBlockAdditionalForCreatureGroup
import com.wingedsheep.sdk.scripting.CanBlockAnyNumber
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.Scope

/**
 * How the engine AI **rates** a card — the companion to [AiReadingAudit]'s "what does it read". Two
 * questions, each answered by the code the AI really calls, never by a re-implementation:
 *
 *  - **Draft and deckbuilding** — [LimitedCardRater.explain] (17Lands win rate, else a Draftsim-scale
 *    table, else the effect heuristic, with the heuristic's terms), and per set the card is in, the
 *    number the draft pick scorer starts from: that set's table, or the [LimitedCardRater] fallback
 *    `withFallbackRatings` fills in for an unrated nonland card.
 *  - **In game** — what [BoardPresence] prices the card at as a permanent with nothing around it
 *    (printed stats and keywords, or the [CardIntentAnalyzer] prior ladder), and the [CardIntent]
 *    the AI's timing, targeting and hold policies consult.
 *
 * For developer views only (the Argentum Assay explorer, through `game-server`). It runs once per
 * card on request; nothing in play reads it.
 */
object AiCardRating {

    /** One additive part of a number: "Flying +0.8", with the detail a tooltip shows. */
    data class Part(val label: String, val value: Double, val detail: String? = null)

    /**
     * The draft pick scorer's starting number for the card in one set — before colour commitment,
     * archetype fit and removal bonus, which depend on the picks so far.
     */
    data class SetPick(
        val set: String,
        /** Null for a land the set's table doesn't rate: Draftsim's own land handling picks it. */
        val rating: Double?,
        /** True when the set's own table rates it; false when `withFallbackRatings` filled it in. */
        val fromTable: Boolean,
        /** On the set's curated removal list, which the scorer gives a removal bonus. */
        val removal: Boolean,
        /** Archetype roles from the set's archetype table: "WU · payoff". */
        val archetypes: List<String>,
    )

    data class Limited(
        val explanation: LimitedCardRater.Explanation,
        val sets: List<SetPick>,
    )

    enum class BoardKind { CREATURE, VARIABLE_CREATURE, PERMANENT, PLANESWALKER, LAND, SPELL }

    /**
     * What [BoardPresence] prices the card at on an empty battlefield. [parts] sum to [value];
     * [value] is null when the price only exists in play — a spell, or `*`/`*` stats.
     */
    data class Board(val kind: BoardKind, val value: Double?, val parts: List<Part>, val rule: String? = null)

    /** One recognised thing the card does, in words. */
    data class Tag(val key: String, val label: String)

    /**
     * [unrecognised]: the card has abilities and the intent analyzer placed none of them. A static
     * that only grants its own creature a keyword is part of the creature body, like a printed
     * keyword, and never makes a card unrecognised ([AiReadingAudit.AbilityReading.body]); nor does
     * an ability every reader understood, including one that needs no intent (Resplendent Griffin's
     * "put a +1/+1 counter on it" — [AiReadingAudit.AbilityReading.readFully]). The one
     * rule both `just ai-card` and the explorer's "Abilities not recognised" chip show.
     */
    data class Intent(val tags: List<Tag>, val speed: String, val facts: List<String>, val unrecognised: Boolean = false)

    data class Rating(
        val limited: Limited,
        val board: Board,
        val intent: Intent,
        /** The hand-written `CardAdvisor` the live AI consults for this card, by class name. */
        val advisor: String?,
    )

    /** Rate [card], which is printed in [setCodes] (the sets that author it or reprint it). */
    fun of(card: CardDefinition, setCodes: List<String>): Rating {
        val intent = CardIntentAnalyzer.analyze(card)
        return Rating(
            limited = Limited(LimitedCardRater.explain(card), setCodes.distinct().map { setPick(card, it) }),
            board = board(card, intent),
            intent = intent(intent, unrecognised(card, intent), SelfAnimation.body(card)),
            advisor = liveAdvisors.getAdvisor(card.name)?.let { it::class.simpleName },
        )
    }

    private fun setPick(card: CardDefinition, set: String): SetPick {
        val tables = DraftsimData.tablesFor(listOf(set))
        val key = DraftsimData.nameKey(card.name)
        val own = tables.ratings[key]
        val rating = own ?: if (card.typeLine.isLand) null else LimitedCardRater.rate(card)
        val removal = card.name.lowercase() in tables.removal ||
            card.name.substringBefore("//").trim().lowercase() in tables.removal
        val archetypes = tables.archetypes[key]?.archetypes.orEmpty().map { "${it.archetype} · ${it.role}" }
        return SetPick(set, rating, own != null, removal, archetypes)
    }

    // ── In game ─────────────────────────────────────────────────────────────

    private fun statDetail(stat: Int, rate: Double, knee: Int): String =
        if (stat <= knee) "$stat × $rate" else "$stat × $rate, tapering past $knee"

    private fun board(card: CardDefinition, intent: CardIntent): Board {
        val type = card.typeLine
        // A non-creature's printed exalted is paid on top of what the permanent is (a creature's is
        // in its keyword body below) — [BoardPresence.permanentValue].
        val exalted = if (Keyword.EXALTED in card.keywords) Part("Exalted", BoardPresence.EXALTED_INSTANCE_VALUE) else null
        if (type.isLand) {
            val parts = listOfNotNull(Part("Untapped land", BoardPresence.LAND_UNTAPPED), exalted)
            return Board(
                BoardKind.LAND, parts.sumOf { it.value }, parts,
                "Every land is worth the same on the battlefield; a tapped one a little less.",
            )
        }
        if (!type.isPermanent) {
            return Board(
                BoardKind.SPELL, null, emptyList(),
                "Not a permanent — the AI prices it by simulating what it does to the board when it resolves.",
            )
        }
        if (type.isCreature) {
            // "This creature enters with five +1/+1 counters on it" (Noosegraf Mob, a 0/0): in play it
            // is the body the counters make, which is what the live evaluator reads off the board.
            val (addedPower, addedToughness) = EntryCounters.statChange(card)
            // A body chosen as it enters (Primal Clay) is written into the permanent, so in play the
            // evaluator reads the option, keywords included.
            val chosen = ChosenBody.of(card)
            val power = (chosen?.power ?: card.creatureStats?.basePower)?.plus(addedPower)
            val toughness = (chosen?.toughness ?: card.creatureStats?.baseToughness)?.plus(addedToughness)
            // "This creature gets +X/+X, where X is …" (Nighthowler, Eidolon of Countless Battles — a
            // printed 0/0): the body is the bonus, known only in play, where the evaluator reads
            // projected P/T. A self-penalty keeps the printed body as its ceiling.
            val growsInPlay = card.script.staticAbilities.filterIsInstance<GrantDynamicStats>()
                .any { it.filter.scope == Scope.Self && !CardIntentAnalyzer.isStatPenalty(it) }
            if (power == null || toughness == null || growsInPlay) {
                return Board(
                    BoardKind.VARIABLE_CREATURE, null, emptyList(),
                    "Its power and toughness are only known in play, so the AI prices it from the live numbers.",
                )
            }
            val none = emptySet<String>()
            // The vacuum reading of [CreatureValuation.statsReadTheBoard]: stats taper past their
            // knees; the fight thresholds need a board, so the note names them instead.
            fun body(p: Int, t: Int, keywords: Set<String>) =
                BoardPresence.creatureBodyValue(p, t, keywords, diminishingReturns = true)
            val inPlayIntent = CardIntentAnalyzer.analyzeInPlay(card)
            val parts = buildList {
                val extraBlocks = card.script.staticAbilities.filterIsInstance<CanBlockAdditionalForCreatureGroup>()
                    .filter { it.filter.scope == Scope.Self }
                    // A dynamic count (Kemba's Legion: one per Equipment attached) reads as one
                    // expected extra block — the card can't know what it will carry.
                    .sumOf { if (it.dynamicCount != null) 1 else it.count } +
                    // "Can block any number of creatures" (Palace Guard): the evaluator's capped count.
                    if (card.script.staticAbilities.any { it is CanBlockAnyNumber && it.filter.scope == Scope.Self }) {
                        BoardPresence.ANY_NUMBER_EXTRA_BLOCKS
                    } else 0
                if (extraBlocks > 0) add(Part("Additional blocks", BoardPresence.extraBlockingValue(extraBlocks)))
                if (inPlayIntent.repeatable && IntentTag.MILL in inPlayIntent.tags) {
                    add(Part("Repeatable mill", BoardPresence.MILL_ENGINE_VALUE))
                }
                val abilityValue = (inPlayIntent.staticPriorValue - CardIntent.UNKNOWN.staticPriorValue).coerceAtLeast(0.0)
                if (abilityValue > 0.0) {
                    val label = when {
                        card.script.replacementEffects.any(LossShields::reads) -> "Second life"
                        card.script.replacementEffects.any(CardIntentAnalyzer::regeneratesItself) -> "Regenerates itself"
                        IntentTag.DAMAGE_AMPLIFIER in inPlayIntent.tags -> "Damage amplification"
                        IntentTag.REMOVAL in inPlayIntent.tags || IntentTag.EXILE_REMOVAL in inPlayIntent.tags -> "Repeatable removal"
                        IntentTag.GRAVEYARD_HATE in inPlayIntent.tags -> "Repeatable graveyard hate"
                        card.script.triggeredAbilities.any(CardIntentAnalyzer::countersWhatTargetsIt) -> "Counters what targets it"
                        card.script.triggeredAbilities.any { CardIntentAnalyzer.taxesAttacksOnUs(it) } -> "Taxes attacks on us"
                        else -> "Ability value"
                    }
                    add(Part(label, abilityValue))
                }
                add(Part("Power", body(power, 0, none), statDetail(power, 1.0, StatRelevance.POWER_KNEE)))
                add(Part("Toughness", body(0, toughness, none), statDetail(toughness, 0.4, StatRelevance.TOUGHNESS_KNEE)))
                val base = body(power, toughness, none)
                for (keyword in (card.keywords + chosen?.keywords.orEmpty()).sortedBy { it.name }) {
                    val v = body(power, toughness, setOf(keyword.name)) - base
                    if (v != 0.0) add(Part(keyword.displayName, v))
                }
                // Printed protection ("protection from black", "… from mana value 3 or greater")
                // projects as its scoped PROTECTION_FROM_* keyword, which the body prices once.
                // "Protection from each opponent" carries its own Keyword, priced by the loop above.
                val protections = card.keywordAbilities.filterIsInstance<KeywordAbility.Protection>()
                    .filter { it.keyword == null }
                if (protections.isNotEmpty()) {
                    val v = body(power, toughness, setOf(Keyword.PROTECTION.name)) - base
                    if (v != 0.0) add(Part(protections.first().description, v))
                }
                // Printed flags project as keywords too ("can't be blocked" is evasion the body prices).
                for (flag in card.flags.sortedBy { it.name }) {
                    val v = body(power, toughness, setOf(flag.name)) - base
                    if (v != 0.0) add(Part(flag.displayName, v))
                }
                // So does its own untargetability ("can't be the target of nongreen spells …").
                for (static in card.script.staticAbilities.filterIsInstance<CantBeTargetedBy>()) {
                    if (static.filter.scope != Scope.Self) continue
                    val v = body(power, toughness, setOf(UntargetableByRules.keyword(static.quality))) - base
                    if (v != 0.0) add(Part("Can't be targeted by ${static.quality.description}", v))
                }
                // … or a battlefield lock on itself ("… of black or red spells your opponents control").
                if (card.script.staticAbilities.any(BoardPresence::isSelfTargetLock)) {
                    add(Part("Can't be targeted by some opponents' spells", BoardPresence.SELF_TARGET_LOCK_VALUE))
                }
            }
            return Board(
                BoardKind.CREATURE, parts.sumOf { it.value }, parts,
                "In a game it is also worth more for each fight it wins on size — power that kills their " +
                    "biggest creature, toughness that survives it or the damage removal they have shown. " +
                    "Repeatable mill, removal and damage amplification include their ability priors; other abilities are valued when they trigger or are activated.",
            )
        }
        // The live AI prices a permanent already in play ([CardIntentAnalyzer.analyzeInPlay]): its
        // spent "when this enters" triggers and its hand- or graveyard-only abilities left out.
        val inPlay = CardIntentAnalyzer.analyzeInPlay(card)
        val ladder = CardIntentAnalyzer.priorLadder(inPlay)
        val best = ladder.maxByOrNull { it.value }
        val floor = when {
            CardType.PLANESWALKER in type.cardTypes -> 4.0
            type.isAura -> 1.5
            else -> CardIntent.UNKNOWN.staticPriorValue
        }
        val prior = best?.value ?: CardIntent.UNKNOWN.staticPriorValue
        // An uncrewed Vehicle: [VehicleBody.CREWABLE_SHARE] of the creature it becomes, the reading
        // with crew on board (with none it is [VehicleBody.UNCREWABLE_SHARE]).
        val crew = VehicleBody.printedCrew(card)
        val vehicleP = card.creatureStats?.basePower
        val vehicleT = card.creatureStats?.baseToughness
        val vehicle = if (crew == null || vehicleP == null || vehicleT == null) null else
            VehicleBody.CREWABLE_SHARE * BoardPresence.creatureBodyValue(
                vehicleP, vehicleT, card.keywords.mapTo(HashSet()) { it.name }, diminishingReturns = true,
            )
        // A permanent that animates itself under a condition: [SelfAnimation]'s share of that body.
        val animated = SelfAnimation.body(card)
        val readParts = if (animated != null) {
            val ability = (prior - CardIntent.UNKNOWN.staticPriorValue).coerceAtLeast(0.0)
            val value = animated.share * BoardPresence.creatureBodyValue(
                animated.power, animated.toughness, emptySet(), diminishingReturns = true,
            ).coerceAtLeast(0.0)
            listOfNotNull(
                Part("Creature body (${animated.power}/${animated.toughness}${if (animated.conditional) ", conditional" else ""})", value,
                    "${animated.share} × the creature it makes itself while that is off; priced as the creature once it is one"),
                best?.takeIf { ability > 0.0 }?.let { Part(it.claim.replaceFirstChar { c -> c.uppercase() }, ability) },
            )
        } else if (vehicle != null) {
            val ability = (prior - CardIntent.UNKNOWN.staticPriorValue).coerceAtLeast(0.0)
            listOfNotNull(
                Part("Vehicle body ($vehicleP/$vehicleT, crew $crew)", vehicle,
                    "${VehicleBody.CREWABLE_SHARE} × its creature body when its crew is on board, ${VehicleBody.UNCREWABLE_SHARE} × when nothing can crew it"),
                best?.takeIf { ability > 0.0 }?.let { Part(it.claim.replaceFirstChar { c -> c.uppercase() }, ability) },
            )
        } else if (prior >= floor) {
            listOf(Part(best?.claim?.replaceFirstChar { it.uppercase() } ?: "Unreadable permanent", prior))
        } else {
            listOf(Part(if (type.isAura) "Attached Aura floor" else "Planeswalker floor", floor))
        }
        val parts = readParts + listOfNotNull(exalted)
        val rule = when {
            CardType.PLANESWALKER in type.cardTypes ->
                "In play it scales with loyalty: about ${BoardPresence.LOYALTY_VALUE} per counter."
            inPlay.anthemBonus > 0 ->
                "Plus ${"%.2f".format(0.25 * inPlay.anthemBonus)} for each creature it pumps."
            vehicle != null -> "Crewed, it is priced as the creature it is."
            animated != null -> "Animated, it is priced as the creature it is."
            best == null -> "The AI recognises nothing this permanent does, so it gets the generic price."
            else -> null
        }
        return Board(
            if (CardType.PLANESWALKER in type.cardTypes) BoardKind.PLANESWALKER else BoardKind.PERMANENT,
            parts.sumOf { it.value }, parts, rule,
        )
    }

    /**
     * Whether some face has abilities to place and its own intent reading placed none. A transform
     * back face is judged by its own reading: in play the AI reads it as the card it has become
     * (the registry holds it by name), so Terror of Kruin Pass's Werewolf menace grant is placed
     * by the back face's evasion tag, not missed by Kruin Outlaw's front-face reading.
     */
    private fun unrecognised(card: CardDefinition, intent: CardIntent): Boolean {
        val back = card.backFace
        val unplaced = AiReadingAudit.read(card).abilities.filter { !it.body && !it.readFully }
        val (onBack, onFront) = unplaced.partition { back != null && it.ability.face == back.name }
        return (intent.tags.isEmpty() && onFront.isNotEmpty()) ||
            (back != null && onBack.isNotEmpty() && CardIntentAnalyzer.analyze(back).tags.isEmpty())
    }

    private fun intent(intent: CardIntent, unrecognised: Boolean, animated: SelfAnimation.Body? = null): Intent {
        val facts = buildList {
            animated?.let {
                add("Creature body: becomes a ${it.power}/${it.toughness} creature${if (it.conditional) " (conditional)" else ""}")
            }
            if (IntentTag.FIGHT in intent.tags) add("Its removal reach is the fighting creature's power")
            else if (intent.removalReach != null) add("Its damage answers toughness ${intent.removalReach} or less")
            intent.cardsDrawn?.let { add("Draws $it card${if (it == 1) "" else "s"} at a time") }
            if (intent.repeatableTags.isNotEmpty()) add("Can pay off more than once")
            if (intent.anthemBonus > 0) add("Gives each creature it covers +${intent.anthemBonus} total P/T")
            if (intent.pumpToughness > 0) add("A trick that adds ${intent.pumpToughness} toughness until end of turn")
            intent.counterTax?.let { add("A soft counter: the caster can pay {$it}") }
            if (intent.entersTapped) add("Always enters tapped")
            if (intent.flashPermanent) add("A flash permanent the AI may hold for an ambush")
            if (intent.selectsIntoHand) add("Selects a card into hand")
        }
        return Intent(
            tags = intent.tags.sortedBy { it.ordinal }.map { Tag(it.name, TAG_LABEL[it] ?: it.name) },
            speed = SPEED_LABEL.getValue(intent.speed),
            facts = facts,
            unrecognised = unrecognised,
        )
    }

    private val TAG_LABEL = mapOf(
        IntentTag.REMOVAL to "Removal",
        IntentTag.EXILE_REMOVAL to "Exile removal",
        IntentTag.SWEEPER to "Sweeper",
        IntentTag.NEUTRALIZE to "Neutralizes a creature",
        IntentTag.DRAW to "Card draw",
        IntentTag.IMPULSE to "Impulse draw (this turn)",
        IntentTag.TUTOR to "Tutor",
        IntentTag.CARD_SELECTION to "Card selection",
        IntentTag.RAMP to "Ramp",
        IntentTag.COST_REDUCER to "Cost reducer",
        IntentTag.ANTHEM to "Anthem",
        IntentTag.PUMP to "Pump",
        IntentTag.COMBAT_TRICK to "Combat trick",
        IntentTag.FIGHT to "Fight",
        IntentTag.COUNTERSPELL to "Counterspell",
        IntentTag.SPELL_REDIRECT to "Redirects a spell",
        IntentTag.SPELL_COPY to "Copies a spell",
        IntentTag.CHANGE_X to "Changes X on a spell or ability",
        IntentTag.BECOME_MONARCH to "Becomes the monarch",
        IntentTag.PLANESWALK to "Changes the active planes",
        IntentTag.PLANAR_RULE to "Changes how a plane or the planar die works",
        IntentTag.CHAOS to "Triggers a plane’s chaos ability",
        IntentTag.SCHEME_MOTION to "Sets additional schemes in motion",
        IntentTag.OPEN_ATTRACTION to "Opens an Attraction",
        IntentTag.ROLL_DICE to "Rolls dice",
        IntentTag.MODIFY_DICE to "Changes or selects die results",
        IntentTag.VISIT_ATTRACTIONS to "Rolls to visit Attractions",
        IntentTag.CLAIM_PRIZE to "Claims an Attraction prize",
        IntentTag.PUT_STICKER to "Puts a sticker on an object",
        IntentTag.ABANDON_SCHEME to "Gives up an ongoing scheme",
        IntentTag.TAKE_INITIATIVE to "Takes the initiative",
        IntentTag.GRANT_DESIGNATION to "Gives a player the monarchy or initiative",
        IntentTag.CONJURE to "Conjures cards",
        IntentTag.GRAVEYARD_HATE to "Graveyard hate",
        IntentTag.LIFEGAIN to "Life gain",
        IntentTag.DISCARD to "Discard",
        IntentTag.RECURSION to "Recursion",
        IntentTag.TOKEN_MAKER to "Makes tokens",
        IntentTag.PROTECTION to "Protection",
        IntentTag.TAPPER to "Tapper",
        IntentTag.EVASION_GRANT to "Grants evasion",
        IntentTag.COMBAT_ENHANCEMENT to "Combat enhancement",
        IntentTag.EQUIPMENT_RELOCATION to "Moves Equipment",
        IntentTag.PERMANENT_COPY to "Copies a permanent",
        IntentTag.SACRIFICE_OUTLET to "Sacrifice outlet",
        IntentTag.CAST_BAN to "Stops opponents casting spells",
        IntentTag.FORCED_ATTACK to "Forces opponents' creatures to attack",
        IntentTag.MILL to "Mills opponents toward running out of cards",
        IntentTag.TRIBAL_ENABLER to "Gives your creatures another creature type",
        IntentTag.DAMAGE_AMPLIFIER to "Amplifies damage from our sources",
        IntentTag.DAMAGE_TO_PLAYERS to "Damages or drains players",
        IntentTag.TRIGGER_LOCK to "Locks out enter/dies triggers",
        IntentTag.ACTIVATION_LOCK to "Locks out activated abilities",
        IntentTag.COUNTER_LOCK to "Stops counters being put on players or permanents",
        IntentTag.SEARCH_LOCK to "Stops opponents searching libraries",
        IntentTag.LIFEGAIN_LOCK to "Locks out opponents' life gain",
        IntentTag.PREVENTION_LOCK to "Stops damage being prevented",
        IntentTag.DRAW_LOCK to "Caps opponents' card draw",
        IntentTag.CAST_CAP to "Caps how many spells opponents cast each turn",
        IntentTag.UNTAP_LOCK to "Caps how many permanents each player untaps",
        IntentTag.TOKEN_THEFT to "Takes opponents' tokens",
        IntentTag.ENTRY_THEFT to "Takes the creatures opponents put onto the battlefield",
        IntentTag.DISCARD_SHIELD to "Keeps cards an effect discards",
        IntentTag.GAME_WIN to "Wins the game outright",
        IntentTag.GAME_END_DENIAL to "Can't win / opponents can't lose while out",
        IntentTag.EXTRA_TURN to "Takes an extra turn",
        IntentTag.EXTRA_COMBAT to "Gets an extra combat",
        IntentTag.TURN_CONTROL to "Controls an opponent's next turn",
        IntentTag.FREE_SPELL to "Casts spells for free",
        IntentTag.HIDDEN_INFO to "Shows hidden information",
        IntentTag.OFF_TURN_PLAY to "Plays on opponents' turns",
        IntentTag.MANA_DENIAL to "Denies an opponent's mana",
        IntentTag.NO_HAND_SIZE_LIMIT to "Lifts its controller's maximum hand size",
        IntentTag.BORROWED_ABILITIES to "Borrows activated abilities from other cards",
        IntentTag.RECOLOR to "Rewrites colors or card types across the board",
        IntentTag.CONTROL_TRANSFER to "Transfers control of permanents",
        IntentTag.SYMMETRIC_RULE to "Changes a rule for every player alike",
        IntentTag.UPKEEP_TAX to "Adds a recurring cost to keep a permanent",
        IntentTag.SPELL_TAX to "Taxes opponents' spells",
        IntentTag.OWN_SPELL_TAX to "Taxes or restricts its controller's own spells",
        IntentTag.COMBAT_RESTRICTION to "Combat restriction",
        IntentTag.EXTRA_BLOCKING to "Blocks more attackers",
    )

    private val SPEED_LABEL = mapOf(
        Speed.SORCERY to "Sorcery speed",
        Speed.INSTANT to "Instant speed",
        Speed.STATIC to "Static",
        Speed.ACTIVATED to "Activated",
    )

    /** The advisors the profile live players face registers — the ones that change real games. */
    private val liveAdvisors: CardAdvisorRegistry by lazy {
        CardAdvisorRegistry().also { registry -> AiProfile.LIVE.advisorModules.forEach { it.register(registry) } }
    }
}
