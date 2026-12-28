package com.wingedsheep.ai.audit

import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.effects.StorePlayerEffect
import com.wingedsheep.sdk.scripting.effects.TapUntapCollectionEffect
import com.wingedsheep.sdk.scripting.effects.AnyPlayerMayPayEffect
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.ChooseActionEffect
import com.wingedsheep.sdk.scripting.effects.PerformPhasingEffect
import com.wingedsheep.sdk.scripting.effects.PhaseInLinkedToSourceEffect
import com.wingedsheep.sdk.scripting.effects.ReplaceNextDrawWithEffect
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.ai.engine.knowledge.AmountSign
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.SelfAnimation
import com.wingedsheep.ai.engine.knowledge.CardLookup
import com.wingedsheep.ai.engine.knowledge.CombatReach
import com.wingedsheep.ai.engine.knowledge.EffectWalker
import com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow
import com.wingedsheep.ai.engine.knowledge.ForcedAttackWindow
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.engine.knowledge.TargetlessEntry
import com.wingedsheep.ai.engine.knowledge.statsSign
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.HAUNTED_CREATURE
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.scripting.CantBeTargetedBy
import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.sdk.scripting.CardsInZonesCantBeTargeted
import com.wingedsheep.sdk.scripting.AlternativeCrewCost
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.LegendRuleDoesNotApplyTo
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ChooseColorForTargetEffect
import com.wingedsheep.sdk.scripting.effects.EnterTappedEffect
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.effects.NoteNumberForSourceEffect
import com.wingedsheep.sdk.scripting.effects.PayAnyAmountOfLifeAsEntersEffect
import com.wingedsheep.sdk.scripting.effects.RecordValueAsEnteredEffect
import com.wingedsheep.sdk.scripting.effects.SetDayNightEffect
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.effects.MarkMustBlockEffect
import com.wingedsheep.sdk.scripting.effects.ChangeColorToChosenEffect
import com.wingedsheep.sdk.scripting.effects.DamageCantBePreventedThisTurnEffect
import com.wingedsheep.sdk.scripting.effects.LockLifeGainEffect
import com.wingedsheep.sdk.scripting.effects.MarkSpellExileWithCountersEffect
import com.wingedsheep.sdk.scripting.effects.AdaptEffect
import com.wingedsheep.sdk.scripting.effects.ChangeColorEffect
import com.wingedsheep.sdk.scripting.effects.ChangeWordInTextEffect
import com.wingedsheep.sdk.scripting.effects.AddCardTypeEffect
import com.wingedsheep.sdk.scripting.effects.AddColorEffect
import com.wingedsheep.sdk.scripting.effects.AddCountersEffect
import com.wingedsheep.sdk.scripting.effects.AddCountersWithLimitEffect
import com.wingedsheep.sdk.scripting.effects.GrantHexproofFromChosenColorEffect
import com.wingedsheep.sdk.scripting.effects.ChooseOpponentForSourceEffect
import com.wingedsheep.sdk.scripting.effects.GiveControlToTargetPlayerEffect
import com.wingedsheep.sdk.scripting.effects.GrantKeywordEffect
import com.wingedsheep.sdk.scripting.effects.GrantProtectionFromChosenColorEffect
import com.wingedsheep.sdk.scripting.effects.AddDynamicCountersEffect
import com.wingedsheep.sdk.scripting.effects.AttachEquipmentEffect
import com.wingedsheep.sdk.scripting.effects.AttachTargetEquipmentToCreatureEffect
import com.wingedsheep.sdk.scripting.effects.AttachToChosenHostEffect
import com.wingedsheep.sdk.scripting.effects.UnattachEquipmentEffect
import com.wingedsheep.sdk.scripting.effects.PairWithSourceEffect
import com.wingedsheep.sdk.scripting.effects.BecomeAuraEffect
import com.wingedsheep.sdk.scripting.effects.DoubleCountersEffect
import com.wingedsheep.sdk.scripting.effects.BecomeCreatureEffect
import com.wingedsheep.sdk.scripting.effects.CantCastSpellsEffect
import com.wingedsheep.sdk.scripting.effects.DividedDamageEffect
import com.wingedsheep.sdk.scripting.effects.CounterEffect
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.CreateAuraTokenEffect
import com.wingedsheep.sdk.scripting.effects.CreateDelayedTriggerEffect
import com.wingedsheep.sdk.scripting.effects.DealDamageEffect
import com.wingedsheep.sdk.scripting.effects.DealDamagePerEntityInZoneEffect
import com.wingedsheep.sdk.scripting.effects.CantAttackEffect
import com.wingedsheep.sdk.scripting.effects.CantAttackGroupEffect
import com.wingedsheep.sdk.scripting.effects.CantBlockEffect
import com.wingedsheep.sdk.scripting.effects.CantBeRegeneratedEffect
import com.wingedsheep.sdk.scripting.effects.RemoveFromCombatEffect
import com.wingedsheep.sdk.scripting.effects.EachPermanentBecomesCopyOfTargetEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.EmitChampionedEventEffect
import com.wingedsheep.sdk.scripting.effects.EmitKeywordCounterEventEffect
import com.wingedsheep.sdk.scripting.effects.ExileAndReturnTransformedEffect
import com.wingedsheep.sdk.scripting.effects.ExploreEffect
import com.wingedsheep.sdk.scripting.effects.LoseGameEffect
import com.wingedsheep.sdk.scripting.effects.FightEffect
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.effects.ForceSacrificeEffect
import com.wingedsheep.sdk.scripting.effects.GrantActivatedAbilityEffect
import com.wingedsheep.sdk.scripting.effects.GatherCardsEffect
import com.wingedsheep.sdk.scripting.effects.AddCountersToCollectionEffect
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.SelectFromCollectionEffect
import com.wingedsheep.sdk.scripting.effects.GrantFlashToSpellsEffect
import com.wingedsheep.sdk.scripting.effects.GrantCastCreaturesFromGraveyardWithForageEffect
import com.wingedsheep.sdk.scripting.GraveyardPlayRule
import com.wingedsheep.sdk.scripting.effects.GrantStaticAbilityEffect
import com.wingedsheep.sdk.scripting.effects.GrantActivatedAbilityToGroupEffect
import com.wingedsheep.sdk.scripting.effects.GrantLoyaltyActivationPermissionEffect
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.effects.IterationSpace
import com.wingedsheep.sdk.scripting.effects.LoseLifeEffect
import com.wingedsheep.sdk.scripting.effects.MarkExileOnDeathEffect
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.ModifyStatsEffect
import com.wingedsheep.sdk.scripting.effects.MustAttackGroupEffect
import com.wingedsheep.sdk.scripting.effects.ControlCombatDeclarationsEffect
import com.wingedsheep.sdk.scripting.conditions.BeforeFirstCombatStepThisTurn
import com.wingedsheep.sdk.scripting.CastRestriction
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.effects.PayExactCountersEffect
import com.wingedsheep.sdk.scripting.effects.PayOrSufferEffect
import com.wingedsheep.sdk.scripting.effects.ProliferateEffect
import com.wingedsheep.sdk.scripting.effects.RemoveCountersOfIteratedKindEffect
import com.wingedsheep.sdk.scripting.effects.AddCountersOfChosenKindEffect
import com.wingedsheep.sdk.scripting.effects.CounterKindSource
import com.wingedsheep.sdk.scripting.effects.RemoveAllAbilitiesEffect
import com.wingedsheep.sdk.scripting.effects.MoveAllCountersEffect
import com.wingedsheep.sdk.scripting.effects.PutSameCountersEffect
import com.wingedsheep.sdk.scripting.effects.MoveCountersEachKindMissingEffect
import com.wingedsheep.sdk.scripting.effects.MoveChosenCountersToTargetEffect
import com.wingedsheep.sdk.scripting.effects.MoveCountersEffect
import com.wingedsheep.sdk.scripting.effects.ReflexiveTriggerEffect
import com.wingedsheep.sdk.scripting.effects.RemoveAnyNumberOfCountersEffect
import com.wingedsheep.sdk.scripting.effects.RemoveAllCountersEffect
import com.wingedsheep.sdk.scripting.effects.RemoveAllCountersOfTypeEffect
import com.wingedsheep.sdk.scripting.effects.RemoveCountersEffect
import com.wingedsheep.sdk.scripting.effects.RemoveKeywordEffect
import com.wingedsheep.sdk.scripting.effects.ChooseOptionEffect
import com.wingedsheep.sdk.scripting.effects.RemoveCountersFromAmongEffect
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.effects.PhaseOutEffect
import com.wingedsheep.sdk.scripting.effects.PreventDamageEffect
import com.wingedsheep.sdk.scripting.effects.RedirectDamageFromChosenSourceEffect
import com.wingedsheep.sdk.scripting.effects.RedirectNextDamageEffect
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.effects.ForagedEffect
import com.wingedsheep.sdk.scripting.effects.SacrificeEffect
import com.wingedsheep.sdk.scripting.effects.SacrificeTargetEffect
import com.wingedsheep.sdk.scripting.effects.SetBaseStatsEffect
import com.wingedsheep.sdk.scripting.effects.SetCreatureSubtypesEffect
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.effects.AddSubtypeEffect
import com.wingedsheep.sdk.scripting.effects.SetLandTypeEffect
import com.wingedsheep.sdk.scripting.effects.ShuffleLibraryEffect
import com.wingedsheep.sdk.scripting.effects.SetLifeTotalEffect
import com.wingedsheep.sdk.scripting.effects.SkipNextTurnEffect
import com.wingedsheep.sdk.scripting.effects.SkipStepOrPhaseEffect
import com.wingedsheep.sdk.scripting.effects.SkipUntapEffect
import com.wingedsheep.sdk.scripting.effects.ScryEffect
import com.wingedsheep.sdk.scripting.effects.SurveilEffect
import com.wingedsheep.sdk.scripting.effects.EmitScriedEventEffect
import com.wingedsheep.sdk.scripting.effects.EmitSurveiledEventEffect
import com.wingedsheep.sdk.scripting.effects.TapUntapEffect
import com.wingedsheep.sdk.scripting.effects.TheRingTemptsYouEffect
import com.wingedsheep.sdk.scripting.effects.ReturnSelfFromExileTransformedEffect
import com.wingedsheep.sdk.scripting.effects.FlipEffect
import com.wingedsheep.sdk.scripting.effects.TransformEffect
import com.wingedsheep.sdk.scripting.effects.TurnFaceDownEffect
import com.wingedsheep.sdk.scripting.effects.VentureIntoTheDungeonEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetOpponent
import com.wingedsheep.sdk.scripting.targets.TargetPlayer
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import java.util.Locale

/**
 * The AI card-reading audit: runs the AI's static card readers over a card and reports, per ability,
 * what they understood and what they could not read. A gap is named by the SDK **effect type** that
 * defeated the reader — so one classifier entry, not one card, is the unit of work (see
 * `docs/ai/reading-audit.md`).
 *
 * Two consumers read the same walk:
 *
 *  - The **corpus audit** (`just ai-reading-audit`, `AiReadingRatchetTest`) wants only the per-card
 *    [Flag] keys — [audit] and [cardFlags]. Those strings are what the checked-in baseline records,
 *    so they are a stable contract: changing one re-blesses every card that carries it.
 *  - The **Argentum Assay explorer** (mounted by `game-server`) shows a developer *where* each gap
 *    is — [read]: which ability, which step of its effect, which target slot, which reader, and a
 *    plain-English reason — next to what each reader *did* understand.
 *
 * Every check asks a reader that the AI really consults, through the entry point the AI uses:
 *
 *  - [Check.POLARITY] — [TargetPolarityAnalyzer], per target slot of a spell (or each mode of a
 *    modal one), an activated ability and a triggered ability. A slot reading
 *    [TargetPolarity.UNKNOWN] is attributed to the leaves that name it and that read UNKNOWN on
 *    their own; a slot whose leaves each read but disagree is `mixed(A+B)`.
 *  - [Check.INTENT] — [CardIntentAnalyzer.analyzeEffect] per effect slot (the spell, each trigger,
 *    each non-mana ability): a slot that earns no [IntentTag] at all is invisible to every intent
 *    consumer, and is attributed to each of its leaves — except the leaves that need no tag
 *    ([needsNoIntent]: a counter or a Role on the source itself or a counter it removes from itself, training's or evolve's
 *    event marker, any counter on a player, damage to a
 *    player, life loss, a permanent untapping, moving, transforming, animating or sacrificing itself, a creature
 *    shifting its own P/T with a loss on either side, its controller venturing into the dungeon or being tempted by the Ring, counters of any kind moved between permanents or removed from a target, an upkeep cost its controller pays or suffers
 *    on its own source, an "unless" whose suffer is life loss; and [noIntentPipeline]: a mill, or a return
 *    to hand chosen among its controller's own permanents).
 *  - [Check.COMBAT] — [CombatReach] over each leaf of a non-mana activated ability that changes
 *    power/toughness, keywords, P/T counters or blocking, and that combat simulation cannot see.
 *  - [Check.TIMING] — an until-end-of-turn leaf on an instant-speed activation or an instant-speed
 *    spell with no reading in [ExpiringGrantWindow] (abilities) or in the combat-trick / group-pump
 *    reading [com.wingedsheep.ai.engine.knowledge.HoldPolicy] gets from [CardIntentAnalyzer]
 *    (spells; a combat trick is held whole, so each of its expiring leaves reads, and a prevention
 *    spell's shield is timed by simulation through the damage it stops).
 *  - [Check.MODAL] — a "choose more than one" modal whose per-extra-mode cost has no picker in
 *    `TargetSelection.payEscalateCost`, so the AI can only ever choose one mode.
 *
 * Choose-N modals in general and crew/saddle are counted as information, not gaps: both are read
 * today (`TargetSelection.modeSelections`, `Strategist.tapForPowerSelection`).
 *
 * Static abilities are listed by [read] but not checked: no static reader is asked about them. The
 * evaluator sees their effect on the board through projected state, and an Aura's statics are read
 * through its cast target's polarity, which [Check.POLARITY] does check.
 *
 * The readers memoize by card name, so reading a definition that shares a name with a different one
 * (an Assay-compiled preview of a card) shares the cache entry. Every caller hands one definition per
 * name, so that never mixes two answers.
 */
object AiReadingAudit {

    enum class Check(val label: String, val reader: String) {
        POLARITY("polarity", "Target polarity"),
        INTENT("intent", "Card intent"),
        COMBAT("combat", "Combat reach"),
        TIMING("timing", "End-of-turn timing"),
        MODAL("modal", "Escalate picker"),
    }

    /** One thing a reader did not understand on one card — the ratchet's unit. */
    data class Flag(val check: Check, val effectType: String) {
        val key: String get() = "${check.label}: $effectType"
    }

    /** Where on a card an ability lives. */
    enum class AbilityKind(val label: String) {
        SPELL("Spell"),
        AS_ENTERS("As it enters"),
        ACTIVATED("Activated ability"),
        TRIGGERED("Triggered ability"),
        CHAPTER("Chapter"),
        STATE_TRIGGER("State trigger"),
        STATIC("Static ability"),
    }

    /**
     * One ability of a card: [kind] and [number] (1-based within the kind on its face, counting mana
     * abilities so the number matches the script's order), the [face] it is on when the card has more
     * than one, and its rules [text] as the SDK describes it.
     */
    data class AbilityRef(val kind: AbilityKind, val number: Int, val face: String?, val text: String) {
        /** "Activated ability 2", "Spell". */
        val title: String get() = if (kind == AbilityKind.SPELL) kind.label else "${kind.label} $number"
    }

    /**
     * One reader's answer about one part of an ability.
     *
     * @property read whether the reader understood this part.
     * @property reason the answer in plain English: "target 1: can't tell if this helps or hurts".
     * @property effectType the SDK effect type the answer is about, for a developer — null when the
     *   finding is about the ability as a whole.
     * @property step 1-based index of that effect among the ability's effect steps (its leaves, in
     *   order), or null.
     * @property stepText that step's own description.
     * @property target 1-based target slot, for a polarity finding.
     * @property mode 1-based mode of a modal ability, when the finding is inside one.
     * @property flag the audit [Flag] this gap produces; null on an understood part.
     */
    data class Finding(
        val check: Check,
        val read: Boolean,
        val reason: String,
        val effectType: String? = null,
        val step: Int? = null,
        val stepText: String? = null,
        val target: Int? = null,
        val mode: Int? = null,
        val flag: Flag? = null,
    )

    /**
     * Everything the readers said about one ability. A [Check]-free static ability has no findings.
     *
     * [body] marks a static that only grants its own creature a keyword ("this creature has
     * vigilance as long as you control another Dinosaur") — part of the creature's body, which the
     * evaluator prices from its projected keywords the way it prices a printed one, so nothing an
     * intent reader is meant to place — or that only changes the card's own casting cost.
     */
    data class AbilityReading(val ability: AbilityRef, val findings: List<Finding>, val body: Boolean = false) {
        /** Whether any reader was asked about this ability. Static abilities are not. */
        val checked: Boolean get() = findings.isNotEmpty()

        /** Asked, and every answer understood. */
        val readFully: Boolean get() = checked && findings.all { it.read }
    }

    /** The per-ability reading of a whole card: per face, spell, triggers, activated, then static. */
    data class CardReading(val card: String, val abilities: List<AbilityReading>) {
        /** Every distinct [Flag], sorted by key — exactly what [audit] returns. */
        val flags: List<Flag> get() = abilities.flatMap { a -> a.findings.mapNotNull { it.flag } }.distinct().sortedBy { it.key }

        val readFully: Boolean get() = abilities.all { a -> a.findings.all { it.read } }
    }

    /** Every [Flag] for [card], deduplicated, in a stable order. */
    fun audit(card: CardDefinition, lookup: CardLookup = TargetPolarityAnalyzer.NO_DEFINITIONS): List<Flag> =
        read(card, lookup).flags

    /** What the AI's readers make of each ability of [card]. */
    fun read(card: CardDefinition, lookup: CardLookup = TargetPolarityAnalyzer.NO_DEFINITIONS): CardReading {
        val faces = facesOf(card)
        val named = faces.size > 1
        return CardReading(card.name, faces.flatMap { readFace(card, it, lookup, named) })
    }

    /**
     * A static whose whole effect is a keyword on the creature that has it — printed plainly or
     * gated on a condition (ascend's "has flying as long as you have the city's blessing").
     */
    private fun isBodyStatic(static: StaticAbility): Boolean = when (static) {
        is GrantKeyword -> static.filter.scope == Scope.Self
        is com.wingedsheep.sdk.scripting.GrantWard -> static.filter.scope == Scope.Self
        // A creature's own printed penalty ("this creature gets -2/-2 as long as …") is part of its
        // body, read by the evaluator through projected P/T — not an ability a reader missed.
        is ModifyStats -> static.filter.scope == Scope.Self && static.powerBonus <= 0 && static.toughnessBonus <= 0
        // Its dynamic form, "this creature gets -1/-1 for each card in your hand" (Grim Strider).
        is GrantDynamicStats -> static.filter.scope == Scope.Self && CardIntentAnalyzer.isStatPenalty(static)
        // "This spell costs {2} less to cast for each card you've cycled or discarded this turn"
        // (Hollow One, affinity's Tangle Golem): a change to the card's own cost, which the legal
        // actions the AI is offered already price — part of the card, like its mana cost.
        is ModifySpellCost -> static.target == SpellCostTarget.SelfCast
        // "Remove a loyalty counter from a planeswalker you control rather than pay this Vehicle's
        // crew cost" (Heart of Kiran): another way to pay its crew, offered as its own crew action
        // and read by VehicleBody as the Vehicle being crewable — part of the Vehicle's body.
        is AlternativeCrewCost -> true
        // "While you're searching your library, you may cast this card from your library" (Panglacial
        // Wurm): another way to cast the card itself, asked as a decision during the search that
        // DecisionResponder answers — part of the card, with nothing of its own to aim or time.
        is com.wingedsheep.sdk.scripting.MayCastSelfFromZones -> static.whileSearching
        // "This creature can't be the target of nongreen spells or abilities from nongreen
        // sources" (Gaea's Revenge): untargetability on itself, part of its body like hexproof —
        // projected as a keyword the board evaluator prices.
        is CantBeTargetedBy -> static.filter.scope == Scope.Self
        // "This creature can't be the target of black or red spells your opponents control"
        // (Fiendslayer Paladin): the same untargetability as a battlefield lock on itself.
        is CardsInZonesCantBeTargeted -> BoardPresence.isSelfTargetLock(static)
        is ConditionalStaticAbility -> isBodyStatic(static.ability)
        is CompositeStaticAbility -> static.abilities.isNotEmpty() && static.abilities.all(::isBodyStatic)
        // "This artifact is a 5/5 Golem artifact creature as long as …" (Rusted Relic): the creature
        // type, subtype and base P/T it gives itself are the body it becomes — priced as a share of
        // that body by [SelfAnimation] while the condition is off, as a creature once it holds.
        else -> SelfAnimation.isAnimationPart(static)
    }

    /** Whether [card] is a choose-more-than-one modal anywhere — informational. */
    fun isChooseN(card: CardDefinition): Boolean = facesOf(card).any { face ->
        roots(face.script).any { root ->
            EffectWalker.leaves(root).any { it is ModalEffect && (it.chooseCount > 1 || it.dynamicChooseCount != null) }
        }
    }

    /** Whether [card] has crew or saddle — informational. */
    fun hasCrewOrSaddle(card: CardDefinition): Boolean = facesOf(card).any { face ->
        face.keywordAbilityNames.any { "keyword=CREW" in it || "keyword=SADDLE" in it }
    }

    // ─────────────────────────────────────────────────────────────────────────

    /** A script the card can put into play, with what makes it a spell at instant speed. */
    private class Face(
        val name: String,
        val script: CardScript,
        val instantSpeed: Boolean,
        val keywordAbilityNames: List<String>,
    )

    private fun facesOf(card: CardDefinition): List<Face> {
        fun face(def: CardDefinition) = Face(
            def.name,
            def.script,
            def.typeLine.isInstant || Keyword.FLASH in def.keywords,
            def.keywordAbilities.map { it.toString() },
        )
        return buildList {
            add(face(card))
            card.cardFaces.forEach { f ->
                add(Face(f.name, f.script, f.typeLine.isInstant || Keyword.FLASH in f.keywords, emptyList()))
            }
            card.backFace?.let { add(face(it)) }
        }
    }

    /**
     * Whether HoldPolicy reads what a cast of [script] resolves: the card's own spell when it has
     * no faces, or one of its [CardDefinition.cardFaces] — the half a split, aftermath, Adventure
     * or prepare cast puts on the stack (`CastSpell.faceIndex`). Not a transformed back face.
     */
    private fun holdReadsCastOf(card: CardDefinition, script: CardScript): Boolean =
        (script === card.script && card.cardFaces.isEmpty()) || card.cardFaces.any { it.script === script }

    /** Every effect root a script can resolve: spell, triggers, state triggers, non-mana abilities. */
    private fun roots(script: CardScript): List<Effect> =
        EffectWalker.slots(script).map { it.effect } + script.stateTriggeredAbilities.map { it.effect }

    /** Collects one ability's findings. */
    private class Sink {
        val findings = mutableListOf<Finding>()
        operator fun plusAssign(finding: Finding) { findings += finding }
    }

    private fun readFace(card: CardDefinition, face: Face, lookup: CardLookup, named: Boolean): List<AbilityReading> {
        val script = face.script
        val faceName = face.name.takeIf { named }
        val intent = CardIntentAnalyzer.analyze(card)
        // A pile only ever filled with our own cards comes back to us (Endless Sands, Gorex).
        val ownPile = CardIntentAnalyzer.stashesOwnCards(listOf(card.script) + card.cardFaces.map { it.script })
        // A pile only ever filled with an opponent's cards (Tidehollow Sculler) goes back to them.
        val opponentsPile by lazy { CardIntentAnalyzer.stashesOpponentsCards(listOf(card.script) + card.cardFaces.map { it.script }) }
        // A pile it may cast from (Maralen, Theater of Horrors) makes the exile into it a draw.
        val pileCast = CardIntentAnalyzer.pileCastTags(listOf(card.script, script) + card.cardFaces.map { it.script })
        val out = mutableListOf<AbilityReading>()

        // ── The spell ───────────────────────────────────────────────────────
        val spell = script.spellEffect
        val isAura = script.auraTarget != null && script.targetRequirements.isEmpty()
        // A bare target list with no effect is still asked about: it reads "(no effect)".
        if (spell != null || isAura || script.targetRequirements.isNotEmpty()) {
            val sink = Sink()
            when {
                isAura -> {
                    if (script === card.script && card.cardFaces.isEmpty()) {
                        when (val reading = TargetPolarityAnalyzer.forSpell(card, lookup).singleOrNull()) {
                            TargetPolarity.UNKNOWN -> auraFlags(script).forEach { label ->
                                sink += Finding(
                                    Check.POLARITY, read = false,
                                    reason = "enchant target: can't tell if this Aura helps or hurts what it enchants",
                                    effectType = label, target = 1,
                                    flag = Flag(Check.POLARITY, label),
                                )
                            }
                            null -> Unit
                            else -> sink += Finding(
                                Check.POLARITY, read = true,
                                reason = "enchant target: ${polarityPhrase(reading)}", target = 1,
                            )
                        }
                    }
                }
                spell is ModalEffect && script.targetRequirements.isEmpty() ->
                    spell.modes.forEachIndexed { m, mode ->
                        polarity(mode.effect, mode.targetRequirements, TargetPolarityAnalyzer.forMode(mode, lookup), lookup, sink, m + 1)
                    }
                script.targetRequirements.isNotEmpty() -> {
                    val reqs = script.targetRequirements
                    polarity(spell, reqs, TargetPolarityAnalyzer.forRequirements(spell, reqs, lookup), lookup, sink, null)
                }
            }
            if (spell != null) {
                intent(spell, sink, script.targetRequirements, ownPile, pileCast = pileCast)
                if (face.instantSpeed) {
                    // HoldPolicy holds a COMBAT_TRICK spell whole, so every expiring leaf on it (the
                    // keyword beside the pump, too) waits for the same fight or response. Not a
                    // modal one: its tags are the union of its modes, the hold reads the chosen ones.
                    val heldWhole = IntentTag.COMBAT_TRICK in intent.tags &&
                        EffectWalker.leaves(spell).none { it is ModalEffect }
                    // The whole spell is what the timing floor judges: a leaf read only beside
                    // another (Gift of Tusks' "loses all abilities" riding on its 3/3) is read with it.
                    val wholeRead by lazy { ExpiringGrantWindow.hasExpiringReading(spell, creatureGrants = false) }
                    timing(spell, sink) { leaf ->
                        // A lure on a spell ("target creature blocks this turn if able") is judged only
                        // when the whole spell is: castBuysNothing reads every leaf or none, and a
                        // rider beside the lure (Learn, a draw, a forced attack) leaves it unjudged.
                        (leaf !is MarkMustBlockEffect && leaf !is CantBlockEffect &&
                            ExpiringGrantWindow.hasExpiringReading(leaf, creatureGrants = false)) ||
                            wholeRead ||
                            // The same levers beside a draw or Learn (Stun, Timely Interference):
                            // HoldPolicy floors the cast where the levers buy nothing, the riders
                            // aside — a split or Adventure half's too, cast alone.
                            (holdReadsCastOf(card, script) && ExpiringGrantWindow.readsCantripLever(spell)) ||
                            (heldWhole || (leaf is ModifyStatsEffect && IntentTag.COMBAT_TRICK in intent.tags)) ||
                            // A team pump, or a fight trick handed to the team (Dragonrage): HoldPolicy
                            // holds it as a combat trick until the team is in the fight.
                            ((leaf is ForEachEffect || leaf is GrantActivatedAbilityToGroupEffect) && intent.expiringGroupPump) ||
                            // Haste until end of turn on a creature: all it buys is a fresh creature
                            // attacking now, and the cast's own simulation in our precombat main runs
                            // that attack. Anywhere else it changes nothing the leaf would score, so a
                            // cantrip carrying it keeps the end-step window. No hold to add.
                            isHasteGrant(leaf) ||
                            // A prevention shield on a spell needs no hold: cast before any damage it
                            // could stop, the shield leaves the simulated board unchanged, and cast into
                            // the damage, simulation through that damage prices it. Its other leaves
                            // (a counter, an untap) keep their own timing findings.
                            leaf is PreventDamageEffect ||
                            // A redirection shield the same way (Harm's Way, Gideon's Sacrifice): it
                            // changes nothing until the damage it catches, which simulation prices.
                            leaf is RedirectDamageFromChosenSourceEffect || leaf is RedirectNextDamageEffect ||
                            // An entry-exile shield the same way (Hallowed Moonlight).
                            ExpiringGrantWindow.exilesEntriesThisTurn(leaf) ||
                            // "Permanents enter tapped this turn" (Due Respect) the same way.
                            ExpiringGrantWindow.tapsEntriesThisTurn(leaf) ||
                            // "It deals 2 damage instead this turn" (Equal Treatment) the same way.
                            ExpiringGrantWindow.setsDamageThisTurn(leaf) ||
                            // "You can't lose the game this turn …" and a life floor for the turn
                            // (Angel's Grace) the same way: nothing until the damage that would end it.
                            ExpiringGrantWindow.shieldsFromLossThisTurn(leaf) ||
                            // "Target instant or sorcery card in your graveyard gains flashback until
                            // end of turn" (Flashback): spent on the cast it makes legal, in the window
                            // it is cast in — Strategist scores the line as that cast.
                            ExpiringGrantWindow.spentOnTheCastItGrants(leaf) ||
                            // "Creatures that would enter under an opponent's control enter under
                            // yours this turn" (Gather Specimens) the same way.
                            ExpiringGrantWindow.stealsEntriesThisTurn(leaf) ||
                            // The same shield on each player in turn (Commencement of Festivities'
                            // "prevent all combat damage that would be dealt to players this turn"):
                            // a ForEach over players whose body is only that shield. The same over
                            // the spell's own targets ("prevent all damage one or two target creatures
                            // would deal this turn", Soul Parry; Feint): the single-target silence run
                            // once per target, so it needs no hold either.
                            (leaf is ForEachEffect && (leaf.space is IterationSpace.Players ||
                                leaf.space == IterationSpace.Targets || leaf.space is IterationSpace.TargetsOf) &&
                                EffectWalker.leaves(leaf.body).let { body ->
                                    // Energy Arc untaps each recipient too. Both the untap and any
                                    // damage prevented are reflected on the simulated board.
                                    body.any { it is PreventDamageEffect } && body.all {
                                        it is PreventDamageEffect || (leaf.space == IterationSpace.Targets &&
                                            it is TapUntapEffect && !it.tap && it.target == EffectTarget.ContextTarget(0))
                                    }
                                }) ||
                            // A death-return grant (Verdant Rebirth, Feign Death): HoldPolicy holds
                            // it for the removal it answers or the fight its target is in.
                            (ExpiringGrantWindow.returnsFromDeathThisTurn(leaf) && IntentTag.PROTECTION in intent.tags) ||
                            // Indestructible until end of turn (Renegade's Getaway): the same hold,
                            // whatever permanent rider (a Servo) rides beside it.
                            (ExpiringGrantWindow.shieldsFromDestructionThisTurn(leaf) && IntentTag.PROTECTION in intent.tags) ||
                            // The same over our creatures (Unbreakable Formation), with what its addendum
                            // hands those creatures: HoldPolicy lets the cast go while that extra is live.
                            (IntentTag.PROTECTION in intent.tags && leaf is ForEachEffect &&
                                ExpiringGrantWindow.groupShields(spell).any { it == (leaf.space as? IterationSpace.Group)?.filter }) ||
                            // A shield from opposing spells for the turn (Autumn's Veil, Veil of
                            // Summer's uncounterable half): HoldPolicy holds it for the counter or
                            // removal it answers.
                            (ExpiringGrantWindow.shieldsFromSpellsThisTurn(leaf) && IntentTag.PROTECTION in intent.tags) ||
                            (ExpiringGrantWindow.shieldsPlayerThisTurn(spell) && IntentTag.PROTECTION in intent.tags) ||
                            // An instant-speed cast ban on an opponent: HoldPolicy rewards casting it
                            // before their main phase, where it covers their whole turn. Not a face
                            // (Revel in Silence): CastBanWindow reads the card's own spell only.
                            (leaf is CantCastSpellsEffect && IntentTag.CAST_BAN in intent.tags &&
                                script === card.script && card.cardFaces.isEmpty()) ||
                            // A forced attack on an opponent's creatures: HoldPolicy rewards casting
                            // it on their turn before they attack ([ForcedAttackWindow]), the only
                            // window "this turn" binds an attack of theirs. Own spell only, as above.
                            // "Until end of turn, you may activate loyalty abilities of Jace planeswalkers
                            // you control … any time you could cast an instant" (Jace's Machinations):
                            // HoldPolicy holds it for the opponent's turn, where the walker gets a second
                            // activation ([CardIntent.grantsInstantSpeedLoyalty], AmbushWindow).
                            (leaf is GrantLoyaltyActivationPermissionEffect && leaf.instantSpeed &&
                                intent.grantsInstantSpeedLoyalty) ||
                            (leaf is MustAttackGroupEffect && IntentTag.FORCED_ATTACK in intent.tags &&
                                script === card.script && card.cardFaces.isEmpty()) ||
                            // "Cast this spell only before attackers are declared. You choose which
                            // creatures attack / block this turn" (Master Warcraft): the cast restriction
                            // is the window. The engine refuses the cast once the turn's first attack is
                            // declared, and before then both declarations are still to come, on either
                            // player's turn; what they are worth there is the simulation's to price.
                            (leaf is ControlCombatDeclarationsEffect && castsOnlyBeforeAttackers(script)) ||
                            // A spell that only grants keywords until end of turn is floored where no
                            // fight is left; the floor asks it of the whole spell, not one leaf — of
                            // the half cast, for a split, Adventure or prepare face.
                            (holdReadsCastOf(card, script) && ExpiringGrantWindow.readsSpellKeywordGrant(spell)) ||
                            (holdReadsCastOf(card, script) && ExpiringGrantWindow.grantsDamageRedirection(spell)) ||
                            // The same floor for a granted dies trigger (Showstopper): spent only if
                            // the creature dies before cleanup — in a fight or to the stack.
                            (holdReadsCastOf(card, script) && ExpiringGrantWindow.readsSpellDeathGrant(spell)) ||
                            // An expiring protective keyword beside a payoff that outlives the turn
                            // (Snakeskin Veil's counter, Moogles' Valor's tokens): the lasting part pays
                            // for the card whenever it is cast, and simulation prices it in every window,
                            // so it is no trick to hold — CardIntentAnalyzer withholds COMBAT_TRICK from
                            // it on purpose. Faces too (Assure // Assemble): the argument needs no hold.
                            // Stricter than the analyzer: a shield or player hexproof that ends at
                            // cleanup is not lasting here (Blinding Fog stays flagged).
                            protectionBesideLastingPayoff(spell, leaf) ||
                            // Any keyword riding on +1/+1 counters put on the same creature (Infuse
                            // with the Elements' trample, Arbor Armament's reach): the counters are the
                            // lasting pump, worth casting in any window — CardIntentAnalyzer keeps an
                            // instant-speed counter PUMP, never COMBAT_TRICK, on purpose — and the
                            // cast's simulation prices the keyword in whatever window it is cast in.
                            grantBesideLastingCounters(spell, leaf)
                    }
                }
                modal(spell, sink)
            }
            val text = when {
                spell != null -> describe { spell.description }
                isAura -> "Enchant ${describe { script.auraTarget?.description ?: "permanent" }}"
                else -> ""
            }
            out += AbilityReading(AbilityRef(AbilityKind.SPELL, 1, faceName, text), sink.findings)
        }

        // ── "As this enters" replacements ────────────────────────────────────
        // Never targets (CR 601.2c's targets are a spell's or ability's, and a replacement is
        // neither) and never timed, so what it is for is the only question besides a modal choice.
        script.replacementEffects.filterIsInstance<OnEnterRun>().forEachIndexed { i, entry ->
            val sink = Sink()
            intent(entry.effect, sink, emptyList(), ownPile, pileCast = pileCast, source = card)
            modal(entry.effect, sink)
            out += AbilityReading(AbilityRef(AbilityKind.AS_ENTERS, i + 1, faceName, describe { entry.description }), sink.findings)
        }

        // ── Activated abilities ─────────────────────────────────────────────
        script.activatedAbilities.forEachIndexed { i, ability ->
            if (ability.isManaAbility) return@forEachIndexed
            val sink = Sink()
            abilityPolarity(ability.effect, ability.targetRequirements, lookup, sink, card) {
                TargetPolarityAnalyzer.forAbility(card, ability, lookup)
            }
            intent(ability.effect, sink, ability.targetRequirements, ownPile, pileCast = pileCast, source = card)
            combat(ability, sink)
            if (ability.timing == TimingRule.InstantSpeed) {
                // A pure can't-attack / can't-block activation is judged whole by the restriction
                // window (ExpiringGrantWindow.restrictionHasNoWindow), not leaf by leaf.
                val restriction = ExpiringGrantWindow.readsRestriction(ability.effect) ||
                    ExpiringGrantWindow.readsGroupActivationWindow(ability.effect)
                timing(ability.effect, sink) {
                    restriction || ExpiringGrantWindow.hasExpiringReading(it, creatureGrants = true, source = card) ||
                        // An entry-exile shield needs no hold (Mistcaller) — see exilesEntriesThisTurn.
                        ExpiringGrantWindow.exilesEntriesThisTurn(it) ||
                        ExpiringGrantWindow.tapsEntriesThisTurn(it) ||
                        ExpiringGrantWindow.setsDamageThisTurn(it) ||
                        ExpiringGrantWindow.stealsEntriesThisTurn(it) ||
                        ExpiringGrantWindow.shieldsFromLossThisTurn(it) ||
                        // A flashback grant (Dralnu, Lich Lord) — see spentOnTheCastItGrants.
                        ExpiringGrantWindow.spentOnTheCastItGrants(it) ||
                        // An ability or keyword granted beside +1/+1 counters (Evolution Vat's "double the
                        // number of +1/+1 counters"): the counters last and pay for the activation in any
                        // window, as they do for a spell (above); the grant is an extra to spend if
                        // its own cost can still be paid this turn.
                        grantBesideLastingCounters(ability.effect, it) ||
                        // A forced attack (Goblin Diplomats): HoldPolicy rewards it on their turn before
                        // they attack and refuses it on ours ([ForcedAttackWindow]).
                        (it is MustAttackGroupEffect && ForcedAttackWindow.forcesThisTurn(it))
                }
            }
            modal(ability.effect, sink)
            out += AbilityReading(AbilityRef(AbilityKind.ACTIVATED, i + 1, faceName, describe { ability.description }), sink.findings)
        }

        // ── Triggered abilities ─────────────────────────────────────────────
        script.triggeredAbilities.forEachIndexed { i, trigger ->
            val sink = Sink()
            val reqs = listOfNotNull(trigger.targetRequirement) + trigger.additionalTargetRequirements
            abilityPolarity(trigger.effect, reqs, lookup, sink, card) {
                TargetPolarityAnalyzer.forRequirements(trigger.effect, reqs, lookup, source = card)
            }
            // "When this leaves the battlefield, return the exiled card" (O-Ring, Fiend Hunter, champion)
            // needs no intent: it never stands alone — it is the price of the entry's exile, with no
            // target to aim and no window to choose, and the entry trigger already carries the reading.
            // One that puts the cards into a hand stays flagged: that can be a payoff (Hoarding Dragon) —
            // unless what it hands back is what casting this card exiled as a cost (behold-and-exile,
            // "exile a creature you control"): that is a refund of the card's own price, not a payoff —
            // or the pile only ever holds an opponent's cards (Tidehollow Sculler, Deep-Cavern Bat):
            // their owner's hand is the opponent's, so it ends the entry's disruption, never our gain.
            if (TargetlessEntry.handsBackTheEntry(trigger) &&
                (!movesToHand(trigger.effect) || script.additionalCosts.any(::exilesAsCost) || opponentsPile)
            ) {
                sink += Finding(Check.INTENT, read = true, reason = "needs no intent: it only hands back what this permanent exiled, when it leaves")
            } else if (EffectWalker.hauntHost(trigger.effect) != null && script.triggeredAbilities.any {
                    Zone.EXILE in it.activeZones && (it.trigger as? EventPattern.ZoneChangeEvent)?.recordedAs == HAUNTED_CREATURE
                }
            ) {
                // The host's polarity is checked above and the linked payoff is read separately.
                sink += Finding(Check.INTENT, read = true, reason = "Links a creature to this card's death trigger in exile.")
            } else if ((trigger.trigger as? EventPattern.ZoneChangeEvent)?.recordedAs == null &&
                TargetlessEntry.dependsOnReanimation(trigger, script.triggeredAbilities)
            ) {
                sink += Finding(Check.INTENT, read = true, reason = "Leaving ends the entry's reanimation by exiling only the creature it returned.")
            } else {
                // Read as the slots readers see it: a captured collection spelled as what it holds.
                intent(
                    EffectWalker.readableEffect(trigger), sink, reqs, ownPile = ownPile,
                    turnAhead = EffectWalker.firesWithItsTurnAhead(trigger), pileCast = pileCast,
                    source = card, ownTriggeringEntity = triggeringEntityIsOurs(trigger),
                    opposingTriggeringEntity = EffectWalker.triggersOnOpposingCreature(trigger),
                )
            }
            modal(trigger.effect, sink)
            out += AbilityReading(AbilityRef(AbilityKind.TRIGGERED, i + 1, faceName, describe { trigger.description }), sink.findings)
        }

        // ── Saga chapters: triggered abilities (CR 714.2b), numbered by chapter ──
        script.sagaChapters.sortedBy { it.chapter }.forEach { chapter ->
            val sink = Sink()
            val reqs = EffectWalker.chapterTargets(chapter)
            abilityPolarity(chapter.effect, reqs, lookup, sink, card) {
                TargetPolarityAnalyzer.forRequirements(chapter.effect, reqs, lookup, source = card)
            }
            intent(chapter.effect, sink, reqs, ownPile = ownPile, turnAhead = true, pileCast = pileCast)
            modal(chapter.effect, sink)
            out += AbilityReading(AbilityRef(AbilityKind.CHAPTER, chapter.chapter, faceName, describe { chapter.effect.description }), sink.findings)
        }

        // ── State triggers ──────────────────────────────────────────────────
        script.stateTriggeredAbilities.forEachIndexed { i, trigger ->
            val sink = Sink()
            val reqs = trigger.targetRequirements
            abilityPolarity(trigger.effect, reqs, lookup, sink, card) {
                TargetPolarityAnalyzer.forRequirements(trigger.effect, reqs, lookup, source = card)
            }
            intent(trigger.effect, sink, reqs, ownPile, pileCast = pileCast)
            modal(trigger.effect, sink)
            out += AbilityReading(AbilityRef(AbilityKind.STATE_TRIGGER, i + 1, faceName, describe { trigger.description }), sink.findings)
        }

        // ── Static abilities: listed, not checked ───────────────────────────
        script.staticAbilities.forEachIndexed { i, static ->
            out += AbilityReading(
                AbilityRef(AbilityKind.STATIC, i + 1, faceName, describe { static.description }), emptyList(),
                body = isBodyStatic(static),
            )
        }
        // Closest to Oracle's own order — a permanent's triggers usually precede its activated
        // abilities — with the unchecked statics last so they don't push the findings down.
        return out.sortedBy { DISPLAY_ORDER.indexOf(it.ability.kind) }
    }

    private val DISPLAY_ORDER = listOf(
        AbilityKind.SPELL, AbilityKind.AS_ENTERS, AbilityKind.CHAPTER, AbilityKind.TRIGGERED, AbilityKind.STATE_TRIGGER, AbilityKind.ACTIVATED, AbilityKind.STATIC,
    )

    /** Polarity of an ability's slots, descending into a modal body's modes the way the AI does. */
    private fun abilityPolarity(
        effect: Effect,
        reqs: List<TargetRequirement>,
        lookup: CardLookup,
        sink: Sink,
        source: CardDefinition,
        read: () -> List<TargetPolarity>,
    ) {
        if (effect is ModalEffect && reqs.isEmpty()) {
            effect.modes.forEachIndexed { m, mode ->
                polarity(mode.effect, mode.targetRequirements, TargetPolarityAnalyzer.forMode(mode, lookup, source), lookup, sink, m + 1)
            }
        } else if (reqs.isNotEmpty()) {
            polarity(effect, reqs, read(), lookup, sink, null)
        }
    }

    /** Report each slot in [readings]; attribute each UNKNOWN one to the effect types that left it unread. */
    private fun polarity(
        effect: Effect?,
        reqs: List<TargetRequirement>,
        readings: List<TargetPolarity>,
        lookup: CardLookup,
        sink: Sink,
        mode: Int?,
    ) {
        for ((slot, reading) in readings.withIndex()) {
            val target = slot + 1
            if (reading != TargetPolarity.UNKNOWN) {
                sink += Finding(Check.POLARITY, read = true, reason = "target $target: ${polarityPhrase(reading)}", target = target, mode = mode)
                continue
            }
            val unread = "target $target: can't tell if this helps or hurts"
            if (effect == null) {
                sink += gap(Check.POLARITY, "target $target: no effect acts on this target", "(no effect)", null, target, mode)
                continue
            }
            val leaves = EffectWalker.payoffLeaves(effect)
            val probes = leaves.map { leaf ->
                leaf to (TargetPolarityAnalyzer.forRequirements(leaf, reqs, lookup).getOrNull(slot) ?: TargetPolarity.UNKNOWN)
            }
            val unknown = probes.filter { it.second == TargetPolarity.UNKNOWN }.map { it.first }
            val naming = unknown.filter { names(it, reqs[slot], slot) }
            val read = probes.filter { it.second != TargetPolarity.UNKNOWN }
            when {
                naming.isNotEmpty() -> labels(naming, pipelineOf = leaves).forEach { (label, leaf) ->
                    sink += gap(Check.POLARITY, unread, label, step(leaves, leaf), target, mode)
                }
                read.map { it.second }.distinct().size > 1 -> {
                    val label = "mixed(${read.map { label(it.first) }.distinct().sorted().joinToString("+")})"
                    sink += gap(Check.POLARITY, "target $target: its steps disagree — one helps, another hurts", label, null, target, mode)
                }
                unknown.isNotEmpty() -> labels(unknown).forEach { (label, leaf) ->
                    sink += gap(Check.POLARITY, unread, label, step(leaves, leaf), target, mode)
                }
                else -> sink += gap(Check.POLARITY, "target $target: no step of the effect names this target", "(slot named by no leaf)", null, target, mode)
            }
        }
    }

    /**
     * Intent per ability, not per leaf: a pipeline's plumbing ("shuffle", "select from the gathered
     * cards") earns no tag of its own and needs none when a sibling leaf reads the ability.
     */
    private fun intent(
        root: Effect,
        sink: Sink,
        reqs: List<TargetRequirement>,
        ownPile: Boolean = false,
        turnAhead: Boolean = false,
        pileCast: Set<IntentTag> = emptySet(),
        source: CardDefinition? = null,
        ownTriggeringEntity: Boolean = false,
        opposingTriggeringEntity: Boolean = false,
    ) {
        // "Target opponent gets a poison counter": the bound slot is a player, so the counter is a clock too.
        val playerSlots = reqs.filter { it is TargetPlayer || it is TargetOpponent }.mapNotNullTo(HashSet()) { it.id }
        val leases = TargetPolarityAnalyzer.counterLeases(root)
        // Marker counters this card places: kinds with no meaning beyond what the card gives them.
        val ownMarkers = source?.script?.triggeredAbilities.orEmpty().map { it.effect }
            .plus(source?.script?.activatedAbilities.orEmpty().map { it.effect })
            .flatMap { EffectWalker.leaves(it) }.filterIsInstance<AddCountersEffect>()
            .map { it.counterType }
            .filterTo(HashSet()) { it.ptDelta == null && TargetPolarityAnalyzer.counterPolarity(it) == null }
        val noIntent = { leaf: Effect ->
            needsNoIntent(leaf) || countsOnAPlayerSlot(leaf, playerSlots) ||
                // "Put a flood counter on target land. It's an Island … for as long as it has a flood
                // counter on it" (Eluge, Quicksilver Fountain): the counter only times the type change.
                (leaf is AddCountersEffect && (leaf.counterType to leaf.target) in leases) ||
                // "Put an ice counter on target permanent. Permanents with ice counters on them are snow"
                // (Rimefeather Owl): the marker only makes its bearer count, on either side of the table,
                // for a card that counts them. The slot reads FLEXIBLE and the simulation prices the count.
                (leaf is AddCountersEffect && source != null &&
                    TargetPolarityAnalyzer.counterCarrierPolarity(source, leaf.counterType) == TargetPolarity.FLEXIBLE) ||
                // An added basic land type is the land retype below without losing the old types.
                (leaf is AddSubtypeEffect && leaf.subtype in Subtype.ALL_BASIC_LAND_TYPES &&
                    (leaf.target is EffectTarget.ContextTarget || leaf.target is EffectTarget.BoundVariable)) ||
                // "Whenever a Werewolf you control enters, you may transform it" (Vildin-Pack Alpha):
                // flipping one of our own permanents is the self-transform below spelled through the
                // trigger — no target, nothing to time, its payoff the face the simulation then sees.
                (ownTriggeringEntity && leaf is TransformEffect && leaf.target == EffectTarget.TriggeringEntity) ||
                // "Whenever a creature you control becomes blocked, you may untap that creature and
                // remove it from combat" (Gustcloak Savior): the self-save below spelled through the
                // trigger — our own creature pulled out of a fight, and untapped to block again.
                (ownTriggeringEntity && ((leaf is RemoveFromCombatEffect && leaf.target == EffectTarget.TriggeringEntity) ||
                    (leaf is TapUntapEffect && !leaf.tap && leaf.target == EffectTarget.TriggeringEntity))) ||
                // "Remove target attacking creature you control from combat" (Reconnaissance): the same
                // save aimed at a slot only our side fills.
                (leaf is RemoveFromCombatEffect && TargetPolarityAnalyzer.targetsOwnSide(leaf.target, reqs)) ||
                // Damage confined to our creatures is a drawback, not offensive removal.
                // Polarity still reads the harm; simulation prices the damaged board.
                (leaf is DealDamageEffect && TargetPolarityAnalyzer.targetsOwnSide(leaf.target, reqs)) ||
                // "Target land you control becomes the basic land type of your choice until end of
                // turn" (Grixis Illusionist, Pixie Illusionist): fixing our own colours. Like an
                // untap of our own land, its payoff is the mana ability the land now has, which the
                // simulation sees on the board — nothing to answer, nothing to tag.
                // "Target land becomes an Island until end of turn" (Floodchaser, Streambed
                // Aquitects) on any land is the same rewrite: an opponent's land retyped opens a
                // landwalk or lifts an "can't attack unless defending player controls an Island" —
                // its payoff is the combat the simulation then sees, and polarity keeps both sides open.
                (leaf is SetLandTypeEffect && (TargetPolarityAnalyzer.targetsOwnSide(leaf.target, reqs) ||
                    leaf.target is EffectTarget.ContextTarget || leaf.target is EffectTarget.BoundVariable)) ||
                // "Skip your next turn" (Meditate, Magosi, the Waterveil's eon counter) is the price of
                // what it rides with; an opponent's skip reads as an extra turn (CardIntentAnalyzer).
                (leaf is SkipNextTurnEffect &&
                    (leaf.target == EffectTarget.Controller || leaf.target == EffectTarget.PlayerRef(Player.You))) ||
                // So are harmful counters confined to our creatures (Defiant Greatmaw's two -1/-1).
                (leaf is AddCountersEffect && CardIntentAnalyzer.harmsOwnTarget(leaf.counterType, leaf.target, reqs)) ||
                (leaf is AddDynamicCountersEffect && CardIntentAnalyzer.harmsOwnTarget(leaf.counterType, leaf.target, reqs)) ||
                // And a Cursed Role on our own creature (Spiteful Hexmage's "target creature you control").
                (leaf is CreateAuraTokenEffect && CardIntentAnalyzer.auraTokenHarmsOwnTarget(leaf, reqs)) ||
                untapsOwnTarget(leaf, reqs) ||
                // "When this Aura enters, if enchanted permanent is tapped, untap it. You control
                // enchanted permanent" (Volition Reins): the host it untaps is already ours, so
                // it is [untapsOwnTarget] spelled through the attachment — worth what tapping it
                // again buys, which the simulation sees on the board.
                (leaf is TapUntapEffect && !leaf.tap && leaf.target == EffectTarget.EnchantedPermanent &&
                    CardIntentAnalyzer.stealsItsHost(source, root)) ||
                untapsFriendlyHost(leaf, source) ||
                // A card exiled from our own graveyard is the price or fuel of what follows
                // (Patchwork Crawler, Trove Warden), not an answer.
                (leaf is MoveToZoneEffect &&
                    CardIntentAnalyzer.graveyardMoveOf(leaf, reqs) == CardIntentAnalyzer.GraveyardMove.OWN_EXILE) ||
                // Exiling a permanent we control (Identity Echo's polymorph) is the price of what
                // follows, like a sacrifice of our own choosing — no answer to anything.
                (leaf is MoveToZoneEffect && CardIntentAnalyzer.removesOurOwnPermanent(leaf, reqs)) ||
                // "Choose one — this creature becomes a 4/4 Rhino …, a 2/2 Bird …, or a 0/8 Plant"
                // (Skinshifter): a modal body whose every mode needs no intent needs none either.
                // So does a mode that walks gathered cards with such steps (Dust of Moments' "remove two
                // time counters from each permanent and each suspended card") — see [quietLoopStages].
                (leaf is ModalEffect && leaf.modes.all { mode ->
                    val stages = fired(EffectWalker.payoffLeaves(mode.effect))
                    val quiet = quietLoopStages(stages)
                    stages.all { stage -> needsNoIntent(stage) || quiet.any { it === stage } }
                })
        }
        val tags = CardIntentAnalyzer.analyzeEffect(root, reqs, turnAhead = turnAhead, ownPile = ownPile, pileCast = pileCast, source = source, opposingTriggeringEntity = opposingTriggeringEntity).tags
        // Card selection alone doesn't read an ability: scry is a rider on half the cards that
        // carry it, so a scry beside an unread payoff must not hide that payoff from the audit.
        // A targeted shuffle can be the entire ability (Soldier of Fortune).
        if ((tags - IntentTag.CARD_SELECTION).isNotEmpty() ||
            ((root is ShuffleLibraryEffect || root is ReplaceNextDrawWithEffect) && IntentTag.CARD_SELECTION in tags) ||
            (root is ModalEffect && IntentTag.CARD_SELECTION in tags && root.modes.all {
                CardIntentAnalyzer.reordersTargetLibraryTop(EffectWalker.leaves(it.effect))
            })
        ) {
            sink += Finding(Check.INTENT, read = true, reason = "knows what it's for: ${tags.sorted().joinToString(", ", transform = ::tagPhrase)}")
            return
        }
        if (CardIntentAnalyzer.givesOthersFreeEntry(root)) {
            sink += Finding(Check.INTENT, read = true, reason = "prices a free permanent for other players as a drawback")
            return
        }
        val unread = "no intent: the AI doesn't know what this effect is for"
        val before = sink.findings.size
        // A delayed trigger is read as the effect it fires (CardIntentAnalyzer), so an unread one is
        // labelled by that effect — the step it schedules, not the scheduling. Its price ("sacrifice
        // it at end step") needs no intent, like a gate's cost: EffectWalker.firedLeaves drops it.
        val leaves = fired(EffectWalker.payoffLeaves(root))
        // Untapping the defending creatures on attack has no target or choice.
        // The combat simulation sees those blockers before it assigns blocks.
        val defenders = (leaves.firstOrNull() as? GatherCardsEffect)
        val group = defenders?.source as? CardSource.BattlefieldMatching
        val untap = (leaves.lastOrNull() as? TapUntapCollectionEffect)
        if (leaves.size == 2 && group?.player == Player.DefendingPlayer && untap != null &&
            !untap.tap && untap.collectionName == defenders?.storeAs
        ) {
            sink += Finding(Check.INTENT, read = true, reason = "untaps the defending player's permanents before blocks")
            return
        }
        val blight = ownBlightStages(leaves)
        val quiet = quietLoopStages(leaves) + ownPhasingStages(leaves) + ownGiveawayStages(leaves)
        // "Attach all Auras enchanting target permanent to …" (Glamer Spinners): the gather of what
        // hangs off the target is only the collection the re-host below moves, which needs no intent.
        val rehosted = leaves.mapNotNullTo(HashSet()) { (it as? AttachToChosenHostEffect)?.from }
        // "… to another permanent with the same controller" (Simic Guildmage) finds the current host only to
        // note who controls it: a gather a [StorePlayerEffect] reads and no later step moves or walks.
        val noted = leaves.filterIsInstance<StorePlayerEffect>().mapNotNullTo(HashSet()) { store ->
            val named = when (val player = store.player) {
                is Player.ControllerOf -> player.entity
                is Player.OwnerOf -> player.entity
                else -> null
            }
            (named as? EffectTarget.PipelineTarget)?.collectionName
        } - leaves.mapNotNullTo(HashSet()) {
            (it as? MoveCollectionEffect)?.from ?: ((it as? ForEachEffect)?.space as? IterationSpace.Collection)?.collection
        }
        val unreadLeaves = leaves.filterNot {
            noIntent(it) || (it is GatherCardsEffect && it.storeAs in noted) || EffectWalker.selfAnimationSubtype(it, leaves) ||
                blight.any { stage -> stage === it } || quiet.any { stage -> stage === it } ||
                (it is GatherCardsEffect && it.source is CardSource.AttachedTo && it.storeAs in rehosted)
        }
        labels(unreadLeaves.filterNot { it is ForEachEffect }).filterNot { noIntentPipeline(it.first, unreadLeaves) }.forEach { (label, leaf) ->
            sink += gap(Check.INTENT, unread, label, step(leaves, leaf))
        }
        for (each in unreadLeaves.filterIsInstance<ForEachEffect>()) {
            // A loop can rebind target slots; the outer own-side filter proves nothing here.
            // Over the targets, though, `ContextTarget(0)` is each declared target in turn, so an
            // untap of it is our own permanent when every declaration is on our side.
            val ownTargets = each.space == IterationSpace.Targets && reqs.isNotEmpty() && reqs.all(TargetPolarityAnalyzer::isOwnSide)
            // "Put a loyalty counter on each planeswalker you control" (Way of the Mentor, Mila) is the
            // own-source loyalty counter spread over our side: no target, nothing to hold, and the
            // loyalty it adds is on the board the simulation prices when it next activates them. A
            // marker counter no reader gives a polarity ("put a spore counter on each Fungus you
            // control", Sporesower Thallid) is the same: fuel for our own permanents' abilities that
            // spend it, priced when they activate. Polar counters (+1/+1) are read by [CardIntentAnalyzer].
            val ownGroup = (each.space as? IterationSpace.Group)?.filter?.baseFilter?.controllerPredicate ==
                ControllerPredicate.ControlledByYou
            // Over one declared slot, `ContextTarget(0)` is each pick of that slot, so the body reads
            // against it as the ability's own leaves do (Steward of the Harvest exiling our own land cards).
            val oneSlot = each.space == IterationSpace.Targets && reqs.size == 1
            // Over each player, "you" in the body is the player iterated (ControllerOfTriggeringEntity's
            // land for Confounding Conundrum), so an own-permanents return is only ours over Players(You).
            val players = (each.space as? IterationSpace.Players)?.players
            val ownSide = players == null || players == Player.You
            val body = fired(EffectWalker.payoffLeaves(each.body)).filterNot {
                // A "sacrifice" aimed at the visited player is an edict on them unless only we are visited
                // (Season of Loss), so it is only our own price outside a loop over other players.
                // "Remove all gold counters from all creatures" as Aurification leaves, "remove all flood
                // counters from them" (Quicksilver Fountain): the card clearing its own markers.
                (it is RemoveCountersEffect && it.counterType in ownMarkers) ||
                    (it is RemoveAllCountersOfTypeEffect &&
                        (it.counterType in ownMarkers || it.counterType in CardIntentAnalyzer.MARKED_FOR_REMOVAL_COUNTERS)) ||
                    (oneSlot && noIntent(it)) || (needsNoIntent(it) && (ownSide || it !is ForceSacrificeEffect)) ||
                    countsOnAPlayerSlot(it, playerSlots) ||
                    (ownTargets && it is TapUntapEffect && !it.tap && it.target is EffectTarget.ContextTarget) ||
                    (ownGroup && it is AddCountersEffect && it.target == EffectTarget.IterationEntity &&
                        (it.counterType == CounterType.LOYALTY || TargetPolarityAnalyzer.counterPolarity(it.counterType) == null)) ||
                    // "Untap each other Merfolk you control" (Deepway Navigator), "untap all nonland
                    // permanents you control" (Dramatic Reversal): [untapsOwnTarget] over a group of
                    // ours — worth what tapping them again buys, which the simulation sees on the board.
                    (ownGroup && it is TapUntapEffect && !it.tap && it.target == EffectTarget.IterationEntity) ||
                    // "Each land you control becomes that type until end of turn" (Elsewhere Flask):
                    // the own-land retype the ability-level reading exempts, spread over our lands —
                    // colour fixing whose payoff is the mana ability the simulation sees on the board.
                    (ownGroup && it is SetLandTypeEffect && it.target == EffectTarget.IterationEntity)
            }
            // Over the owners of the source's exile pile, a pipeline out of that pile hands each owner
            // their own cards back (Induced Amnesia's "return the exiled cards to their owner's hand"):
            // the release half of an exile already read where it was made — no target, nothing to time.
            val releasesThePile = players == Player.OwnersOfLinkedExile
            // Tahngarth's Glare: the opponent returns the favour on our library. The
            // two halves share a selection intent, but only the first is our decision.
            val reciprocalOrder = players != null && !ownSide &&
                CardIntentAnalyzer.reordersTargetLibraryTop(leaves) &&
                CardIntentAnalyzer.reordersTargetLibraryTop(body, reciprocal = true)
            labels(body).filterNot {
                it.first in NO_INTENT_PIPELINES || (ownSide && noIntentPipeline(it.first, body)) ||
                    (reciprocalOrder && it.first == "Pipeline(TopOfLibrary→library)") ||
                    (releasesThePile && it.first.startsWith(LINKED_EXILE_PIPELINE))
            }.forEach { (label, _) ->
                sink += gap(Check.INTENT, unread, "ForEach>$label", step(leaves, each))
            }
        }
        // Every untagged step needed no tag: say so, so the ability reads as understood rather
        // than as one nobody asked about.
        if (sink.findings.size == before && tags.isNotEmpty()) {
            sink += Finding(Check.INTENT, read = true, reason = "knows what it's for: ${tags.sorted().joinToString(", ", transform = ::tagPhrase)}")
        } else if (sink.findings.size == before) {
            sink += Finding(Check.INTENT, read = true, reason = "needs no intent: it only grows or puts counters on, shifts the P/T of, untaps, attaches, moves, transforms or animates or sacrifices its own source or permanents of its choosing, adds counters for its controller or removes them from itself or pays its own, moves counters of any kind or removes them from a target, damages a player, makes one lose life or sets their life total, mills one, returns its controller's own permanents to hand, pairs two of its controller's creatures for soulbond, damages only its controller's permanents, retypes its controller's own lands, shuffles its controller's own library, exiles cards from its controller's own graveyard, discards from its controller's own hand, imprints a card from its controller's own hand, is an unless-clause its payer suffers as an upkeep cost or life loss, or hands its exile pile back to the cards' owners")
        }
    }

    private fun combat(ability: ActivatedAbility, sink: Sink) {
        val leaves = EffectWalker.leaves(ability.effect)
        for (leaf in leaves) {
            val parts = if (leaf is ForEachEffect) EffectWalker.leaves(leaf.body).map { "ForEach>" to it } else listOf("" to leaf)
            for ((prefix, part) in parts) {
                if (!combatShaped(part)) continue
                // "This creature loses hexproof until end of turn" (Xathrid Slyblade): a keyword its
                // own source gives up reaches no fight — it is the price of what rides beside it,
                // which carries the ability's reach. Neutral, not a trick combat has to see coming. Losing
                // defender is the exception: it lets the creature attack, a reach combat must see.
                if (part is RemoveKeywordEffect && part.target == EffectTarget.Self && part.keyword != Keyword.DEFENDER.name) {
                    sink += Finding(
                        Check.COMBAT, read = true, reason = "combat needs nothing from a keyword its own source loses",
                        effectType = prefix + label(part), step = step(leaves, leaf)?.index?.plus(1), stepText = stepText(leaf),
                    )
                    continue
                }
                if (CombatReach.of(part).isEmpty()) {
                    sink += gap(Check.COMBAT, "combat can't see this ${combatNoun(part)}", prefix + label(part), step(leaves, leaf))
                } else {
                    sink += Finding(
                        Check.COMBAT, read = true, reason = "combat sees this ${combatNoun(part)}",
                        effectType = prefix + label(part), step = step(leaves, leaf)?.index?.plus(1), stepText = stepText(leaf),
                    )
                }
            }
        }
    }

    /** Report each top-level until-end-of-turn leaf of [effect], read when [isRead] reads it. */
    private fun timing(effect: Effect, sink: Sink, isRead: (Effect) -> Boolean) {
        val leaves = EffectWalker.leaves(effect)
        // "If that creature would die this turn, exile it instead" rides on removal (Essence Burn,
        // Scorchmark, Bleed Dry): the creature dies as the effect resolves, so the rider's turn is
        // spent the moment it is cast and has no window of its own to wait for. When to cast it is
        // the removal's question, which the removal readers answer.
        val removal by lazy { IntentTag.REMOVAL in CardIntentAnalyzer.analyzeEffect(effect).tags }
        for (leaf in leaves) {
            val expiring = if (leaf is ForEachEffect) EffectWalker.leaves(leaf.body).firstOrNull(::endsThisTurn) else leaf.takeIf(::endsThisTurn)
            expiring ?: continue
            val label = if (leaf is ForEachEffect) "ForEach>${label(expiring)}" else label(leaf)
            // "Return target creature to its owner's hand. You may have Shapeshifters you control
            // become copies of that creature until end of turn" (Absorb Identity): the copies ride
            // on the bounce in the same way, so when to cast it is the removal's question too.
            // "A creature dealt damage this way can't block this turn" (Ballista Wielder, Blood
            // Aspirant) rides on the damage the same way: when to ping is the removal's question.
            // "… loses all abilities until end of turn. Target creature you control deals damage equal
            // to its power to that permanent" (Flourishing Grapple): the strip clears the way for the
            // damage as the spell resolves, so it too is spent on the removal's timing.
            // "Any number of target creatures each get +1/+1 and gain '{T}: This creature fights
            // another target creature'" (Setessan Tactics): the stats are the fights' setup, cast in
            // the removal's window (CardIntentAnalyzer withholds the trick reading from it).
            val ridesOnRemoval = (leaf is MarkExileOnDeathEffect || expiring is EachPermanentBecomesCopyOfTargetEffect ||
                (leaf is ForEachEffect && expiring is ModifyStatsEffect && grantsFightThisTurn(leaf.body)) ||
                // "Creatures your opponents control get -1/-1 until end of turn. Those creatures
                // attack this turn if able" (Suicidal Charge): a stat loss walked over a group is a
                // sweeper, and ExpiringGrantWindow.holds leaves a group shrink to the removal's
                // timing — whatever rides beside it on the same members.
                (leaf is ForEachEffect && leaf.space is IterationSpace.Group && expiring is ModifyStatsEffect &&
                    statsSign(expiring.powerModifier, expiring.toughnessModifier) == AmountSign.LOSS) ||
                expiring is CantBlockEffect || expiring is CantAttackEffect || expiring is RemoveAllAbilitiesEffect ||
                // "… deals 3 damage to target creature. Other creatures can't attack this turn"
                // (Intimidation Bolt): removal's window, minus our own turn before we attack, where
                // HoldPolicy refuses it (ForcedAttackWindow.benchesOwnAttackNow).
                expiring is CantAttackGroupEffect) && removal
            // "This land becomes a copy of target creature you control until end of turn. The legend
            // rule doesn't apply to permanents you control this turn" (Hall of Echoes): the waiver only
            // keeps a copied legend alive beside its original, so it lasts exactly as long as the copy
            // it rides on, and when to spend it is the copy's question, which the copy's reading answers.
            val ridesOnCopy = expiring is GrantStaticAbilityEffect && expiring.ability is LegendRuleDoesNotApplyTo &&
                leaves.any { it is EachPermanentBecomesCopyOfTargetEffect && isRead(it) }
            // "Until end of turn, whenever you tap a Mountain for mana, add an additional {R}" (High
            // Tide, Molten Tide) granted to its caster: the mana is spent in the window it is cast in,
            // on the spell it makes affordable, and the cast's simulation sees that spell become
            // castable. Cast with nothing to spend it on, it changes nothing and is passed. No window
            // to wait for.
            val spentWithCast = expiring is GrantStaticAbilityEffect && expiring.ability is AdditionalManaOnSourceTap &&
                expiring.target == EffectTarget.Controller
            // "You may cast spells this turn as though they had flash" (Borne Upon a Wind) granted to
            // its caster: the grant is spent in the window it is cast in, on the spells it makes
            // castable there — legal-action enumeration offers them at once and the evaluator weighs
            // each (FlashGrantSpendAiTest). When to cast the granter is the question of what it rides
            // beside (a cantrip's end-step hold), which that leaf's reading answers.
            val flashSpentWithCast = expiring is GrantFlashToSpellsEffect && expiring.target == EffectTarget.Controller
            // "Until end of turn, you may cast creature spells from your graveyard by foraging"
            // (Osteomancer Adept) is the same: the forage casts it makes legal are offered at once and
            // weighed like any other cast (ForageGraveyardCastAiTest).
            val forageCastSpentWithCast = expiring is GrantCastCreaturesFromGraveyardWithForageEffect ||
                (expiring is GrantStaticAbilityEffect && expiring.target == EffectTarget.Controller &&
                    expiring.ability is com.wingedsheep.sdk.scripting.MayCastFromGraveyard)
            // Preventing the other players from playing their graveyard cards for the turn
            // accompanies access to those cards. Strategist weighs the newly legal plays.
            val ridesOnGraveyardAccess = expiring is GrantStaticAbilityEffect &&
                (expiring.ability as? GraveyardPlayRule)?.mode == GraveyardPlayRule.Mode.PROHIBIT_OWN &&
                leaves.any { it is GrantStaticAbilityEffect && ExpiringGrantWindow.spentOnTheCastItGrants(it) }
            // Abeyance locks abilities for the same player and window as its casting restriction.
            val ridesOnCastLock = expiring is GrantStaticAbilityEffect &&
                expiring.ability is com.wingedsheep.sdk.scripting.PlayersCantActivateAbilities &&
                leaves.any { it is CantCastSpellsEffect && it.target == expiring.target && isRead(it) }
            // "Target creature becomes red until end of turn" (Crimson Wisps, Cerulean Wisps): a
            // colour fights nothing of its own. What it changes — a protection from a colour it
            // slips, a colour-matters payoff that now counts it — is on the board the moment it
            // resolves, where the cast's simulation prices it; no later window buys it more. When
            // to cast it is the question of what it rides beside, which that leaf's reading answers.
            // A colour word or basic land type rewritten until end of turn (Crystal Spray, Magical
            // Hack) is the same: the rewritten protection or landwalk is on the board as it resolves.
            val colourOnly = expiring is ChangeColorEffect || expiring is ChangeColorToChosenEffect ||
                // A colour added beside the others (Indigo Faerie) is the same.
                expiring is AddColorEffect ||
                expiring is ChangeWordInTextEffect ||
                // A non-creature card type added until end of turn (Argent Mutation's artifact) is the
                // same: what the type exposes or enables is on the board as it resolves.
                (expiring is AddCardTypeEffect && !expiring.cardType.equals("CREATURE", ignoreCase = true)) ||
                // Stripping artifact changes what removal and protection can see immediately.
                (expiring is GrantStaticAbilityEffect &&
                    (expiring.ability as? com.wingedsheep.sdk.scripting.RemoveCardType)?.cardType == "ARTIFACT")
            // "Until end of turn, this creature loses hexproof and gains first strike and deathtouch"
            // (Xathrid Slyblade): the keyword its own source gives up rides on the grant beside it,
            // so it is timed as the whole ability is.
            val ridesOnGrant = expiring is RemoveKeywordEffect && expiring.target == EffectTarget.Self &&
                expiring.keyword != Keyword.DEFENDER.name && isRead(effect)
            // "Counter target spell. Its controller can't cast spells this turn" (Render Silent): the
            // ban binds the countered spell's controller and is spent in the counter's own window —
            // a spell on the stack — so when to cast it is the counter's question, which the
            // counterspell readers answer.
            // "Counter target activated or triggered ability. If a permanent's ability is countered
            // this way, activated abilities of that permanent can't be activated this turn"
            // (Trickbind): the lock lands on the countered ability's source as the counter resolves,
            // so it too is spent in the counter's window.
            val ridesOnCounter = (
                (expiring is CantCastSpellsEffect && expiring.target == EffectTarget.TargetController) ||
                    (expiring is GrantStaticAbilityEffect && (expiring.target is EffectTarget.SourceOfAbility ||
                        leaves.filterIsInstance<GatherCardsEffect>().any { gathered ->
                            // Interdict saves the ability's source before countering it.
                            (gathered.source as? CardSource.Entity)?.entity is EffectTarget.SourceOfAbility &&
                                (expiring.target as? EffectTarget.PipelineTarget)?.collectionName == gathered.storeAs
                        }))
                ) && leaves.any { it is CounterEffect }
            // "Players can't gain life this turn. … deals 3 damage to target player" (Skullcrack): the
            // lock rides on the burn beside it — it keeps the damage from being gained back in the
            // same turn, so when to cast it is the damage's question, which the damage readers answer.
            val ridesOnDamage = expiring is LockLifeGainEffect && leaves.any { it is DealDamageEffect }
            // "Players dealt damage this way can't cast noncreature spells this turn" (Aurelia's
            // Fury): the ban binds only the players the division reached, so it is spent in the
            // damage's own window — when to cast it is the burn's question.
            val ridesOnDividedDamage = expiring is CantCastSpellsEffect &&
                leaves.any { it is DividedDamageEffect && it.storeDamagedAs != null }
            // "Until end of turn, this creature becomes an Angel, gets +3/+3, and gains flying and
            // lifelink" (Paragon of the Amesha): the source's own type change rides on the pump and
            // grants beside it, so it is timed as the whole ability is.
            val ridesOnSelfGrant = ((expiring is SetCreatureSubtypesEffect && expiring.target == EffectTarget.Self) ||
                EffectWalker.selfAnimationSubtype(expiring, leaves)) && isRead(effect)
            // "Target creature becomes a Frog with base power and toughness 3/3 until end of turn"
            // (Omnibian): the new type is gone at cleanup with the base set beside it on the same
            // creature, so it is timed as that is ([ExpiringGrantWindow]).
            val ridesOnBaseSet = expiring is SetCreatureSubtypesEffect &&
                leaves.any { it is SetBaseStatsEffect && it.duration == Duration.EndOfTurn && it.target == expiring.target && isRead(it) }
            // "This land becomes a 1/1 black Skeleton creature with '{B}: Regenerate this creature'
            // until end of turn" (Spawning Pool): the granted ability lives on the body the same effect
            // animates and leaves with it at cleanup, so it is timed as the animation is.
            val ridesOnAnimation = ExpiringGrantWindow.animationGrantTarget(expiring)?.let { host ->
                leaves.any { it is BecomeCreatureEffect && it.duration == Duration.EndOfTurn && it.target == host && isRead(it) }
            } == true
            if (isRead(leaf) || ExpiringGrantWindow.controlsVotes(expiring) || ridesOnRemoval || ridesOnCopy || spentWithCast || flashSpentWithCast || forageCastSpentWithCast || colourOnly || ridesOnGrant || ridesOnSelfGrant || ridesOnBaseSet || ridesOnAnimation || ridesOnCounter || ridesOnDamage || ridesOnDividedDamage || ridesOnCastLock || ridesOnGraveyardAccess) {
                sink += Finding(
                    Check.TIMING, read = true, reason = "knows when to spend this until-end-of-turn effect",
                    effectType = label, step = step(leaves, leaf)?.index?.plus(1), stepText = stepText(leaf),
                )
            } else {
                sink += gap(Check.TIMING, "no timing for this until-end-of-turn effect", label, step(leaves, leaf))
            }
        }
    }

    /** Whether [body] hands its target a fight until end of turn — "gain '{T}: This creature fights …'". */
    private fun grantsFightThisTurn(body: Effect): Boolean = EffectWalker.leaves(body).any { leaf ->
        leaf is GrantActivatedAbilityEffect && leaf.duration == Duration.EndOfTurn &&
            EffectWalker.leaves(leaf.ability.effect).any { it is FightEffect }
    }

    private fun modal(root: Effect, sink: Sink) {
        for (modal in EffectWalker.leaves(root).filterIsInstance<ModalEffect>()) {
            val extra = modal.additionalCostPerExtraMode ?: continue
            if (modal.chooseCount <= 1 && modal.dynamicChooseCount == null) continue
            if (escalateHasPicker(extra)) {
                sink += Finding(Check.MODAL, read = true, reason = "can pay for extra modes and choose more than one", effectType = label(extra))
            } else {
                sink += Finding(
                    Check.MODAL, read = false,
                    reason = "only ever chooses one mode: no way to pay the extra-mode cost",
                    effectType = label(extra), flag = Flag(Check.MODAL, "escalate>${label(extra)}"),
                )
            }
        }
    }

    // ── Findings ────────────────────────────────────────────────────────────

    /** An unread part, carrying the [Flag] the corpus audit counts. */
    private fun gap(check: Check, reason: String, effectType: String, step: IndexedValue<Effect>?, target: Int? = null, mode: Int? = null) =
        Finding(
            check = check, read = false, reason = reason, effectType = effectType,
            step = step?.index?.plus(1), stepText = step?.value?.let(::stepText),
            target = target, mode = mode, flag = Flag(check, effectType),
        )

    /** [leaf]'s position among [leaves], by identity — two equal leaves are still two steps. */
    private fun step(leaves: List<Effect>, leaf: Effect?): IndexedValue<Effect>? {
        leaf ?: return null
        val i = leaves.indexOfFirst { it === leaf }.takeIf { it >= 0 } ?: leaves.indexOf(leaf).takeIf { it >= 0 } ?: return null
        return IndexedValue(i, leaves[i])
    }

    private fun stepText(leaf: Effect): String? = describe { leaf.description }.takeIf { it.isNotBlank() }

    /** A description that cannot take the reading down with it — some render from runtime state. */
    private inline fun describe(text: () -> String): String = runCatching(text).getOrDefault("").trim()

    private fun polarityPhrase(polarity: TargetPolarity): String = when (polarity) {
        TargetPolarity.HARMFUL -> "reads as harmful — aimed at an opponent's side"
        TargetPolarity.BENEFICIAL -> "reads as helpful — aimed at your own side"
        TargetPolarity.FLEXIBLE -> "can help either side; compare targets by simulation"
        TargetPolarity.UNKNOWN -> "can't tell if this helps or hurts"
    }

    private fun tagPhrase(tag: IntentTag): String = when (tag) {
        IntentTag.EXILE_REMOVAL -> "exile removal"
        IntentTag.TOKEN_MAKER -> "makes tokens"
        IntentTag.COMBAT_TRICK -> "combat trick"
        IntentTag.EVASION_GRANT -> "grants evasion"
        IntentTag.COMBAT_ENHANCEMENT -> "makes a creature better in combat"
        IntentTag.EQUIPMENT_RELOCATION -> "moves Equipment onto a creature"
        IntentTag.PERMANENT_COPY -> "turns a permanent into a copy of another"
        IntentTag.SPELL_REDIRECT -> "changes the target of a spell or ability"
        IntentTag.SPELL_COPY -> "copies a spell or ability"
        IntentTag.CHANGE_X -> "changes X on a spell or ability"
        IntentTag.BECOME_MONARCH -> "becomes the monarch"
        IntentTag.PLANESWALK -> "changes the active planes"
        IntentTag.PLANAR_RULE -> "changes how a plane or the planar die works"
        IntentTag.CHAOS -> "triggers a plane’s chaos ability"
        IntentTag.SCHEME_MOTION -> "sets additional schemes in motion"
        IntentTag.OPEN_ATTRACTION -> "opens an Attraction"
        IntentTag.ROLL_DICE -> "rolls dice"
        IntentTag.MODIFY_DICE -> "changes or selects die results"
        IntentTag.VISIT_ATTRACTIONS -> "rolls to visit Attractions"
        IntentTag.CLAIM_PRIZE -> "claims an Attraction prize"
        IntentTag.PUT_STICKER -> "puts a sticker on an object"
        IntentTag.ABANDON_SCHEME -> "gives up an ongoing scheme"
        IntentTag.TAKE_INITIATIVE -> "takes the initiative"
        IntentTag.GRANT_DESIGNATION -> "gives a player the monarchy or initiative"
        IntentTag.CONJURE -> "conjures a card"
        IntentTag.GRAVEYARD_HATE -> "answers cards in graveyards, or creatures that would enter uncast"
        IntentTag.SACRIFICE_OUTLET -> "sacrifice outlet"
        IntentTag.LIFEGAIN -> "life gain"
        IntentTag.TAPPER -> "taps things"
        IntentTag.CAST_BAN -> "stops opponents casting spells"
        IntentTag.UPKEEP_TAX -> "adds a cost to keep a permanent during upkeep"
        IntentTag.SPELL_TAX -> "makes opponents' spells cost more"
        IntentTag.OWN_SPELL_TAX -> "makes its controller's own spells cost more, or forbids them (a drawback)"
        IntentTag.FORCED_ATTACK -> "makes an opponent's creatures attack"
        IntentTag.MILL -> "mills opponents toward running out of cards"
        IntentTag.TRIBAL_ENABLER -> "grants your creatures another creature type to enable tribal payoffs"
        IntentTag.DAMAGE_AMPLIFIER -> "amplifies damage from our sources"
        IntentTag.DAMAGE_TO_PLAYERS -> "damages or drains players"
        IntentTag.TRIGGER_LOCK -> "stops permanents entering or dying from triggering abilities"
        IntentTag.ACTIVATION_LOCK -> "stops activated abilities being activated"
        IntentTag.COUNTER_LOCK -> "stops counters being put on players or permanents"
        IntentTag.SEARCH_LOCK -> "stops opponents searching libraries"
        IntentTag.LIFEGAIN_LOCK -> "stops opponents gaining life, or turns their life gain into loss"
        IntentTag.PREVENTION_LOCK -> "stops damage being prevented"
        IntentTag.DRAW_LOCK -> "caps how many cards opponents can draw each turn"
        IntentTag.CAST_CAP -> "caps how many spells opponents can cast each turn"
        IntentTag.UNTAP_LOCK -> "caps how many permanents each player untaps"
        IntentTag.TOKEN_THEFT -> "takes the tokens opponents would create"
        IntentTag.ENTRY_THEFT -> "takes the creatures opponents would put onto the battlefield"
        IntentTag.DISCARD_SHIELD -> "puts cards an effect makes its controller discard back on their library"
        IntentTag.GAME_WIN -> "makes an opponent lose the game outright"
        IntentTag.GAME_END_DENIAL -> "stops its controller winning, or its opponents losing, while it is out"
        IntentTag.EXTRA_TURN -> "takes an extra turn"
        IntentTag.EXTRA_COMBAT -> "gets an additional combat phase"
        IntentTag.TURN_CONTROL -> "controls an opponent during their next turn"
        IntentTag.FREE_SPELL -> "casts a spell without paying its mana cost"
        IntentTag.HIDDEN_INFO -> "lets its controller look at hidden cards"
        IntentTag.OFF_TURN_PLAY -> "lets its controller cast spells or have mana on an opponent's turn"
        IntentTag.MANA_DENIAL -> "turns an opponent's land into another land type or stops their land plays"
        IntentTag.NO_HAND_SIZE_LIMIT -> "raises or removes the maximum hand size"
        IntentTag.BORROWED_ABILITIES -> "has the activated abilities of cards off the battlefield"
        IntentTag.RECOLOR -> "rewrites the colors or card types of cards and permanents across the board"
        IntentTag.SYMMETRIC_RULE -> "changes a rule for every player alike (doubled damage, tapped entries, kept mana)"
        IntentTag.IMPULSE -> "exiles cards to play this turn"
        IntentTag.COST_REDUCER -> "makes your spells or abilities cheaper"
        else -> tag.name.lowercase(Locale.ROOT).replace('_', ' ')
    }

    private fun combatNoun(leaf: Effect): String {
        val name = label(leaf)
        return when {
            name.contains("Counters") || name.contains("Stats") || name.contains("PowerToughness") -> "pump"
            name.contains("Block") -> "blocking change"
            name.contains("Animate") || name.contains("BecomeCreature") -> "animation"
            else -> "keyword grant"
        }
    }

    // ── Shapes ──────────────────────────────────────────────────────────────

    /** What an unread Aura does to its host: its static abilities and its triggers' leaves. */
    private fun auraFlags(script: CardScript): List<String> {
        val parts = script.staticAbilities.map { "Aura>${it::class.simpleName}" } +
            script.triggeredAbilities.flatMap { t -> EffectWalker.leaves(t.effect).map { "Aura>${label(it)}" } } +
            script.activatedAbilities.filterNot { it.isManaAbility }
                .flatMap { a -> EffectWalker.leaves(a.effect).map { "Aura>${label(it)}" } }
        return parts.distinct().ifEmpty { listOf("Aura>(nothing on the host)") }
    }

    /** Whether [leaf] names target slot [index] — by the requirement's bound name or its position. */
    private fun names(leaf: Effect, req: TargetRequirement, index: Int): Boolean {
        val text = leaf.toString()
        // A count-N requirement's picks are `id[0]`, `id[1]`, …
        return (req.id != null && ("BoundVariable(name=${req.id})" in text || "BoundVariable(name=${req.id}[" in text)) ||
            "ContextTarget(index=$index)" in text
    }

    /**
     * The leaves that need no intent tag: equip / attach, a card moving, untapping, transforming, animating, sacrificing or setting the base P/T of itself, proliferate (targeted or not), damage to a
     * player and life loss (commented inline below), and a counter the effect puts on its own source or its own
     * controller — a creature growing itself, a charge, oil, quest or loyalty counter, `{E}` for you. There is no target to choose and nothing
     * to hold it for, and its payoff is already on the board (the evaluator reads a grown creature's
     * projected stats) or belongs to the ability that later spends it, so it needs no intent tag. That
     * holds for a keyword counter on its own source too: unlike an until-end-of-turn
     * [com.wingedsheep.sdk.scripting.effects.GrantKeywordEffect] it lasts, so it has no window, and the
     * simulation spends a protective one against removal on the stack. A keyword counter on another
     * permanent stays flagged unless the reader tags it.
     */
    private fun fired(payoff: List<Effect>): List<Effect> = payoff.flatMap { leaf ->
        when (leaf) {
            is CreateDelayedTriggerEffect -> fired(EffectWalker.firedLeaves(leaf, payoff))
            // A reflexive trigger is read as the effect it fires, as CardIntentAnalyzer reads it: an
            // unread one is labelled by its payoff, and a payoff needing no intent reads it. The
            // action before "when you do" is left out, as the analyzer leaves it out: an optional one
            // is the payoff's price, like a gate's. A mandatory one (Etched Slith's +1/+1 counter, a
            // connive) is a real effect neither reads yet; reading it in the analyzer would let its tag
            // stand for the whole ability and hide an unread payoff (Obscura Interceptor's bounce).
            is ReflexiveTriggerEffect -> fired(EffectWalker.payoffLeaves(leaf.reflexiveEffect))
            else -> listOf(leaf)
        }
    }

    /** The trigger's event object is one of our own permanents ("whenever a creature you control enters"). */
    private fun triggeringEntityIsOurs(trigger: TriggeredAbility): Boolean = when (val event = trigger.trigger) {
        is EventPattern.ZoneChangeEvent -> event.filter?.controllerPredicate == ControllerPredicate.ControlledByYou
        // "Whenever a creature you control becomes blocked" (Gustcloak Savior): off a self or attached
        // binding the filter names the blockers instead, so only an any/other binding reads the blocked creature.
        is EventPattern.BecomesBlockedEvent -> trigger.binding != TriggerBinding.SELF && trigger.binding != TriggerBinding.ATTACHED &&
            event.filter?.controllerPredicate == ControllerPredicate.ControlledByYou
        else -> false
    }

    private fun phasesOutEveryBoard(effect: Effect): Boolean {
        val leaves = EffectWalker.payoffLeaves(effect)
        return leaves.any { it is PhaseOutEffect } && leaves.all { leaf ->
            (leaf as? GatherCardsEffect)?.let { (it.source as? CardSource.BattlefieldMatching)?.player == Player.Each }
                ?: ((leaf as? PhaseOutEffect)?.collectionName != null)
        }
    }

    private fun needsNoIntent(leaf: Effect): Boolean {
        // Self-imposed combat and untap drawbacks change the simulated body directly.
        if (leaf is RemoveKeywordEffect && leaf.target == EffectTarget.Self && leaf.keyword == Keyword.FLYING.name) return true
        if (leaf is GrantKeywordEffect && leaf.target == EffectTarget.Self &&
            (leaf.keyword == AbilityFlag.DOESNT_UNTAP.name || leaf.keyword == AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE.name)
        ) return true
        // "Flip a coin until you lose a flip" (Crazed Firecat) only counts the wins; the effect that
        // spends the count is a leaf of its own, read beside it.
        if (leaf is com.wingedsheep.sdk.scripting.effects.FlipCoinsUntilLossEffect) return true
        // A die total stored for a subsequent effect only computes a number. The
        // consuming effect (including conditional life loss) is audited separately.
        if (leaf is com.wingedsheep.sdk.scripting.effects.RollDiceEffect &&
            !leaf.planar && leaf.storeTotalAs != null && leaf.player == EffectTarget.Controller
        ) return true
        // "Shuffle your library" on its own (Madblind Mountain, the Shadowmoor "-blind" lands) only
        // randomizes the controller's own draws — no target, nothing to answer, nothing to hold.
        // Inside a pipeline it is plumbing, and the gather and move around it still name the pipeline.
        // Aimed shuffles have a separate card-selection reading.
        if (leaf is ShuffleLibraryEffect && (leaf.target == EffectTarget.Controller || leaf.target == EffectTarget.PlayerRef(Player.You))) return true
        // "This land enters tapped" — the price of an unrevealed card, unpaid life or an unbeheld
        // Jace (Auntie's Hovel, Multiversal Passage, Theorist's Sanctum): a turn's delay on the
        // permanent itself, which the board shows. No target, and it happens as the permanent enters.
        if (leaf is EnterTappedEffect) return true
        // "Pay any amount of life" as it enters (Nameless Race): the price of the body it buys, like
        // the life loss below; how much is the number asked for then, weighed against the board.
        if (leaf is PayAnyAmountOfLifeAsEntersEffect) return true
        // Values written down for another ability of the same permanent to read: the Forests
        // sacrificed to Wood Elemental, the life total Sigarda's Splendor compares at upkeep, the
        // colour Temple of the Dragon Queen taps for. What they are for is the ability reading them.
        if (leaf is RecordValueAsEnteredEffect || leaf is NoteNumberForSourceEffect || leaf is ChooseColorForTargetEffect) return true
        // "It becomes day" (Firmament Sage as it enters, The Celestus's "it becomes night"): a
        // designation on the game, not on anyone. Its payoff is the daybound faces that turn and the
        // day/night triggers that fire, which the simulation sees on the board; nothing to aim.
        if (leaf is SetDayNightEffect) return true
        // "All phased-out creatures phase in and all creatures with phasing phase out" (Time and
        // Tide): nothing to aim, and whose board gains is the one the simulation sees after it.
        // A linked group also returns automatically. The earlier phase-out selected
        // its members, and the simulation sees them restored under their controllers.
        if (leaf is PerformPhasingEffect || leaf is PhaseInLinkedToSourceEffect) return true
        // "That player chooses artifact, creature, land, or non-Aura enchantment. All nontoken
        // permanents of that type phase out" (Teferi's Realm): every branch empties every board alike.
        if (leaf is ChooseActionEffect && leaf.choices.isNotEmpty() && leaf.choices.all { phasesOutEveryBoard(it.effect) }) return true
        // "That player may pay {2} for each creature chosen this way. If the player does, untap those
        // creatures" (Dream Tides, Magnetic Mountain): the way out each player has of the card's lock,
        // which is what the card is for. Nothing to aim, and their own mana to weigh.
        if (leaf is GatedEffect && leaf.decisionMaker == EffectTarget.PlayerRef(Player.TriggeringPlayer) && leaf.otherwise == null &&
            EffectWalker.payoffLeaves(leaf.then).let { then -> then.isNotEmpty() && then.all { it is TapUntapCollectionEffect && !it.tap } }
        ) return true
        // A land taking on a basic land type itself (Multiversal Passage): its payoff is the mana
        // ability it then has. Retyping a target or our other lands is exempted in [intent].
        if (leaf is SetLandTypeEffect && leaf.target == EffectTarget.Self) return true
        // "Choose a basic land type" (Grixis Illusionist, Dream Thrush) only records a value the
        // next step reads: it does nothing of its own, and what the ability is for is that step's reading.
        if (leaf is ChooseOptionEffect) return true
        // Noting a player ("its controller", the winner of a bid) for a later step to name is the same.
        if (leaf is StorePlayerEffect) return true
        // "When this creature leaves the battlefield, that player gains 6 life" (Laquatus's Champion):
        // the drain its linked ability made is given back — the creature's drawback, nothing to aim.
        if (leaf is com.wingedsheep.sdk.scripting.effects.GainLifeEffect && CardIntentAnalyzer.compensatesAnotherPlayer(leaf)) return true
        // Equip / fortify / reconfigure moves the source onto a host and does nothing of its own:
        // what the Equipment is *for* is the card's reading of its "equipped creature" statics
        // (CardIntentAnalyzer tags those), and which creature gets it is the polarity check.
        if (leaf is AttachEquipmentEffect) return true
        // "Attach this Equipment to it" (Nim Deathmantle) is the same move of the source onto a
        // host, made by a trigger instead of an equip cost.
        if (leaf is AttachTargetEquipmentToCreatureEffect && leaf.equipmentTarget == EffectTarget.Self) return true
        // "Move target Aura attached to a creature onto another creature" (Autumn-Tail, Kitsune
        // Sage, Enchantment Alteration, Glamer Spinners) re-hosts an attachment and does nothing of
        // its own: what moves is worth what the Aura or Equipment does on its new host, which the
        // simulation sees on the board; whose permanent loses it is the polarity check's (either side).
        if (leaf is AttachToChosenHostEffect) return true
        // An Equipment unattaching itself ("unattach Elbrus, then transform it") is the same move
        // in reverse, with no target and nothing to hold: what it sets up is the effect beside it.
        if (leaf is UnattachEquipmentEffect && leaf.target == EffectTarget.Self) return true
        // "It becomes an Aura with enchant creature … attach this enchantment to it" (the Fate
        // Reforged "Form" cycle) is the same untargeted move onto a host: what the Aura is for is
        // the card's reading of its "enchanted creature" statics.
        if (leaf is BecomeAuraEffect) return true
        // "Target creature gains all creature types" (Oko, Lorwyn Liege's +2, Amoeboid Changeling) —
        // Changeling granted: its payoff is whatever typal effects then see the creature, which the
        // simulation prices on the board; which creature gets it is the polarity check's (a gift).
        if (leaf is GrantKeywordEffect && leaf.keyword == Keyword.CHANGELING.name) return true
        // "It gains vanishing" on the permanent itself (Maelstrom Djinn's face-up trigger): a clock
        // on its own body, the price of the body like a printed Vanishing N — nothing to aim or
        // time; the engine runs the countdown and the board shows its time counters.
        if (leaf is GrantKeywordEffect && leaf.keyword == Keyword.VANISHING.name && leaf.target == EffectTarget.Self) return true
        // "Put a charge counter on target artifact" (Surge Node): the counter does nothing of its
        // own — its payoff is the ability of the artifact that spends it, which the simulation
        // prices on the board; which artifact gets it is the polarity check's (a gift).
        if (leaf is AddCountersEffect && leaf.counterType == CounterType.CHARGE) return true
        if (leaf is AddDynamicCountersEffect && leaf.counterType == CounterType.CHARGE) return true
        // "Change the text of target spell or permanent by replacing all instances of one color word
        // with another" (Sleight of Mind, Trait Doctoring): the rewrite does nothing of its own — its
        // payoff is whatever the rewritten protection, landwalk or colour-matters text then does,
        // which the simulation prices on the board; which object gets it is the polarity check's
        // (either side, [TargetPolarity.FLEXIBLE]).
        if (leaf is ChangeWordInTextEffect) return true
        // "Target artifact creature becomes blue until end of turn" (Grand Architect, Chaoslace):
        // a colour does nothing of its own either — its payoff is the colour-matters lord, mana
        // ability or protection it then meets, which the simulation prices on the board; which
        // object gets it is the polarity check's.
        if (leaf is ChangeColorEffect) return true
        // "Becomes blue in addition to its other colors" (Indigo Faerie, Unctus): likewise.
        if (leaf is AddColorEffect) return true
        // "Becomes the color or colors of your choice" (Swirling Spriggan, Scuttlemutt): likewise —
        // which colours is the resolution's choice, against the board it then meets.
        if (leaf is ChangeColorToChosenEffect) return true
        // "Each opponent may search their library for a basic land card …" (Old-Growth Dryads): an
        // opponents-only iteration whose body is only their gain is the card's drawback, with
        // nothing to aim or hold; the rater prices it as one.
        if (leaf is ForEachEffect && CardIntentAnalyzer.giftsOnlyToOpponents(leaf)) return true
        // "Each of your teammates creates a token …" (Imperial Mask): a teammate's gain is never
        // ours, with no target to aim and no window to choose.
        if (leaf is ForEachEffect && CardIntentAnalyzer.giftsOnlyToTeammates(leaf)) return true
        // A card moving itself — "return this card to its owner's hand" when it dies, ninjutsu,
        // "shuffle it into its owner's library" — has no target to aim and is no spell to time:
        // whether it is worth doing is the simulation's call on the activation or trigger.
        if (leaf is MoveToZoneEffect && leaf.target == EffectTarget.Self) return true
        // A permanent untapping itself (a mana rock untapping for more, a boast's "untap it") has no
        // target and nothing to hold: the untap is worth what tapping it again buys (another mana
        // ability, or a blocker after it attacked), which the simulation already sees on the board.
        // Untapping a *chosen* target stays flagged unless our side can fill it ([untapsOwnTarget]) or it is a land (ramp).
        if (leaf is TapUntapEffect && !leaf.tap && leaf.target == EffectTarget.Self) return true
        // A creature removing itself from combat — "whenever this creature becomes blocked, you may
        // untap it and remove it from combat" (Gustcloak Runner, Gustcloak Cavalier) — saves it from
        // the blockers it drew, with no target and nothing to hold: whether to take the out is the
        // simulation's call on the fight it sees. [CardIntentAnalyzer] reads it as no answer to
        // anything; removing another creature from combat stays read as neutralizing it.
        if (leaf is RemoveFromCombatEffect && leaf.target == EffectTarget.Self) return true
        // A creature switching off its own regeneration — "{2}: this creature can't be regenerated
        // this turn. Only your opponents may activate this ability" (Clergy and Knight of the Holy
        // Nimbus) — is the handle the card leaves its opponents, never a payoff for its controller:
        // no target, and nothing of ours to time. Aimed at another creature it stays flagged.
        if (leaf is CantBeRegeneratedEffect && leaf.target == EffectTarget.Self) return true
        // A permanent transforming itself (a werewolf, a DFC's "transform this") has no target and is
        // no spell to time: its payoff is the face it becomes, which the simulation sees on the board.
        // Transforming another permanent stays flagged.
        if (leaf is TransformEffect && leaf.target == EffectTarget.Self) return true
        // A flip card likewise trades its own characteristics with no target to aim.
        if (leaf is FlipEffect && leaf.target == EffectTarget.Self) return true
        // A permanent becoming monstrous itself (CR 701.37b, the designation half of monstrosity) has
        // no target and nothing to hold: the counters beside it are read on their own leaf, and what
        // the designation unlocks — "as long as it's monstrous" statics, becomes-monstrous
        // triggers — is read on those abilities. Making another permanent monstrous stays flagged.
        if (leaf is com.wingedsheep.sdk.scripting.effects.BecomeMonstrousEffect && leaf.target == EffectTarget.Self) return true
        // A Case solving itself (CR 719.3b) is the same kind of designation: what it unlocks is read on
        // the "Solved" abilities.
        if (leaf is com.wingedsheep.sdk.scripting.effects.BecomeSolvedEffect && leaf.target == EffectTarget.Self) return true
        if (leaf is ReturnSelfFromExileTransformedEffect) return true
        // "Exile this, then return it transformed" (the FIN eikons, Conqueror's Galleon's end-of-combat
        // flip into a land) is the same self-transform as a new object: no target, nothing to time.
        if (leaf is ExileAndReturnTransformedEffect && leaf.target == EffectTarget.Self) return true
        // A permanent animating itself (a manland, "this artifact becomes a 3/3 until end of turn") has
        // no target and is no spell to hold: when to activate it is the timing check's question and
        // that it can block is CombatReach's; what it is worth is the creature the simulation then sees.
        // Animating another permanent stays flagged.
        if (leaf is BecomeCreatureEffect && leaf.target == EffectTarget.Self) return true
        // A permanent turning itself face down (Obscuring Aether, Wall of Deceit, Mischievous Quanar)
        // is the same self-animation spelled as a face change: it becomes a 2/2 creature the
        // simulation prices on the board. Turning another permanent face down stays flagged.
        if (leaf is TurnFaceDownEffect && leaf.target == EffectTarget.Self) return true
        // "When this Vehicle enters, it becomes an artifact creature until end of turn" (Fleetwheel
        // Cruiser) is the same self-animation spelled as crew's type change: the creature it becomes
        // is its printed body, which the simulation prices on the board and attacks with.
        if (leaf is AddCardTypeEffect && leaf.cardType.equals("CREATURE", ignoreCase = true) && leaf.target == EffectTarget.Self) return true
        // A permanent sacrificing itself has no target: on a trigger it is a drawback its controller
        // doesn't choose (Ball Lightning's end step, Glimmervoid with no artifacts, Skittering Horror);
        // on an activation its payoff is the permanent's own leaves trigger (Hopeful Vigil's scry) or
        // the board without its statics (Festival of Embers). Whether and when to activate it, in
        // response to removal too, is the simulation's call; no intent tag would change it.
        // Sacrificing another stays flagged.
        if (leaf == SacrificeSelfEffect) return true
        // The same self-sacrifice spelled as "sacrifice it" aimed at the source (Phantasmal
        // Shieldback, Skulking Ghost's "when this becomes the target of a spell or ability"): its
        // drawback, which CardIntentAnalyzer reads as no answer.
        if (leaf is SacrificeTargetEffect && leaf.target == EffectTarget.Self) return true
        // A permanent handing itself to an opponent — Avarice Amulet's "whenever equipped creature
        // dies, target opponent gains control of this Equipment", Jinxed Idol's "sacrifice a
        // creature: target opponent gains control of this" — is its drawback, or the shedding of
        // one: nothing of ours is gained, and whether to pass it is the simulation's call on the
        // board. A *targeted* hand-off — "target player gains control of target artifact, creature,
        // or land you control" (Bazaar Trader), "target opponent gains control of target permanent
        // you control" (Harmless Offering) — is the same call: whether to donate a Jinxed Idol or
        // lock in a creature held with Act of Treason is the board's, and [TargetPolarity] reads both
        // slots flexible so the simulation picks them. An untargeted hand-off of another permanent
        // (a group iteration, the enchanted creature) stays flagged.
        if (leaf is GiveControlToTargetPlayerEffect &&
            (leaf.permanent == EffectTarget.Self || leaf.permanent is EffectTarget.ContextTarget ||
                leaf.permanent is EffectTarget.BoundVariable)
        ) return true
        // "An opponent gains control of it" spelled as choose-then-give (Akroan Horse): the choice only
        // records which opponent the following step reads back through `Player.ChosenOpponent`. Setup,
        // never a payoff of its own — what the ability is for is the step that reads the choice.
        if (leaf is ChooseOpponentForSourceEffect) return true
        // Its controller sacrificing permanents of its own choosing — Lotus Field's two lands, Korvold's
        // "sacrifice another permanent", forage's Food — is the same price with the pick left to
        // resolution: no target, nothing to time, and what is lost is the board the simulation sees.
        // An edict aimed at another player is a ForceSacrificeEffect and reads as removal.
        if (leaf is SacrificeEffect) return true
        // The same price spelled as a ForceSacrificeEffect aimed at its controller ("sacrifice a
        // land" — Ruinous Minotaur): CardIntentAnalyzer reads it as no edict. Inside a loop over other
        // players the "controller" is the player visited; that loop guard is applied where loops are read.
        if (leaf is ForceSacrificeEffect && CardIntentAnalyzer.sacrificesOwnPermanents(leaf)) return true
        // "Sacrifice it" aimed at the permanent this card is attached to (Thirsting Axe, Breath of
        // Fury, Stitcher's Graft) is its controller sacrificing their own host — the card's drawback
        // or price, read by CardIntentAnalyzer as no answer: no target to aim, and whether to keep
        // the attachment is the simulation's call on the board.
        if (leaf is SacrificeTargetEffect && CardIntentAnalyzer.sacrificesOwnAttachedHost(leaf)) return true
        // Its controller paying their own counters on resolution — Greenbelt Rampager's "pay {E}{E}.
        // If you can't, return it to its owner's hand" — is the price of keeping the body, with no
        // target and nothing to time; the energy spent is on the board the simulation prices.
        // Making another player pay stays flagged.
        if (leaf is PayExactCountersEffect && leaf.player == Player.You) return true
        // "Forage" happened: the marker a forage's payment emits for "whenever you forage" triggers.
        // Bookkeeping, never a payoff of its own; the "if you do" rider beside it is read on its own leaf.
        if (leaf == ForagedEffect) return true
        // "This creature trained / evolved": the marker training's and evolve's own trigger emits
        // after its +1/+1 counter on the source, for "whenever this creature trains" payoffs.
        // Bookkeeping like forage's; the counter beside it is the ability, read on its own leaf.
        if (leaf is EmitKeywordCounterEventEffect) return true
        // "You paid this permanent's cumulative upkeep": the same kind of marker, for "whenever you pay
        // …" payoffs (Hibernation's End). The payment itself is read on the gate's own cost.
        if (leaf is com.wingedsheep.sdk.scripting.effects.EmitKeywordCostPaidEventEffect) return true
        // Champion's "championed" announcement (Mistbind Clique, Lightning Crafter) only tells
        // "whenever a permanent becomes championed" listeners what the ability's own gather / pick /
        // exile pipeline already moved; it does nothing of its own. The trade itself — exile one of
        // ours or sacrifice the champion — is read through those stages and SacrificeSelfEffect.
        if (leaf is EmitChampionedEventEffect) return true
        // A Role made on the source itself — Faunsbane Troll's Monster Role, Cursed Courtier's
        // Cursed Role — is a counter on itself by another name: self-growth or the card's drawback,
        // with no target to aim and nothing to time. A Role on another creature reads PUMP or NEUTRALIZE.
        if (leaf is CreateAuraTokenEffect && leaf.target == EffectTarget.Self) return true
        // "Exile that card with a dream counter on it instead of putting it into your graveyard"
        // (Goliath Daydreamer, All Hallow's Eve), with a rider or nothing in place of the counter
        // (Feather, Rod of Absorption, Sail into the West): where our own resolving spell goes, marked for another
        // ability of the card that later spends the pile. No target, nothing to time; that ability is read on its own.
        if (leaf is MarkSpellExileWithCountersEffect || leaf is com.wingedsheep.sdk.scripting.effects.MarkSpellExileOnResolveEffect) return true
        // Its controller losing the game (Phage the Untouchable entering from anywhere but the hand)
        // is the card's price, never a play: no target to aim, nothing to time, and no tag would
        // make the AI choose it. An opponent losing is GAME_WIN and never reaches here.
        if (leaf is LoseGameEffect && (leaf.target == EffectTarget.Controller || leaf.target == EffectTarget.PlayerRef(Player.You))) return true
        // A creature shifting its own P/T with a loss on either side — Flowstone's "+1/-1", Morphling's
        // "+1/-1", Blind Creeper's "-1/-1" drawback — has no target and is no trick to hold: it is a
        // trade on its own body the simulation prices on the board. A pure self pump already reads
        // PUMP; a target's shift, and a self shift with no side known to be a loss, stay flagged.
        if (leaf is ModifyStatsEffect && leaf.target == EffectTarget.Self &&
            (AmountSign.of(leaf.powerModifier) == AmountSign.LOSS || AmountSign.of(leaf.toughnessModifier) == AmountSign.LOSS)
        ) return true
        // A permanent setting its own base P/T (Bramblefort Fink's 10/10, Master of Winds' 4/1 or
        // 1/4, Surge Engine's 5/4, Ascendant Spirit's levels) has no target and is no trick to hold:
        // when to activate it is the timing check's question, and what it is worth is the body the
        // simulation then sees. Setting a target's base stays flagged (a gift or a curse by creature).
        if (leaf is SetBaseStatsEffect && leaf.target == EffectTarget.Self) return true
        // A permanent changing its own creature types (Warden of the First Tree's "becomes a Human
        // Warrior", Ascendant Spirit's levels) is the same self-levelling: no target, nothing to hold,
        // and its payoff is the abilities that then see the new type, which the simulation reads off
        // the board. A type change that is itself evasion (Boldwyr Intimidator) already reads as one;
        // changing a target's types stays flagged.
        if (leaf is SetCreatureSubtypesEffect && leaf.target == EffectTarget.Self) return true
        // A permanent stripping its own abilities — Retched Wretch's "return it to the battlefield
        // … and it loses all abilities" — has no target and nothing to hold: the price of its own
        // return, and what is left is the vanilla body the simulation sees. Stripping another stays flagged.
        if (leaf is RemoveAllAbilitiesEffect && leaf.target == EffectTarget.Self) return true
        // Damage to a player is a clock: the evaluator prices the life it takes on resolution, it
        // answers nothing on the board, and life lost now or one window later is the same life.
        // Which player a targeted one aims at is the polarity check's question, not intent's.
        if (leaf is DealDamageEffect && isPlayerTarget(leaf.target)) return true
        // The same clock counted per card left in a zone (Dragonhawk's "2 damage to each opponent
        // for each of those cards that are still exiled"): damage to a player, priced on resolution.
        if (leaf is DealDamagePerEntityInZoneEffect && isPlayerTarget(leaf.target)) return true
        // Life loss always lands on a player, so it is the same clock — or, on "you lose N life",
        // a drawback the simulation already prices on resolution. Either way there is nothing to tag.
        if (leaf is LoseLifeEffect) return true
        // "Your life total becomes 15" (Form of the Dinosaur), "becomes half your starting life
        // total", "the defending player's life total becomes 1" (Master of Cruelties): a life total
        // set is a gain or a loss by the total it replaces (rule 119.5), so it is the same clock or
        // drawback as the two above, and the evaluator prices the new total on resolution. Whether
        // a targeted one aims at the right player is the polarity check's question, not intent's.
        if (leaf is SetLifeTotalEffect) return true
        // "Damage can't be prevented this turn" (Insult, Skullcrack's rider) has no target and is a
        // rider on the damage beside it: what it buys is the damage the simulation already sees land.
        if (leaf is DamageCantBePreventedThisTurnEffect) return true
        // "Lands you control don't untap during your next untap step" (Hour of Devastation's god
        // spells: Bontu's Last Reckoning, Oketra's Last Mercy) binds its own controller: the price of
        // the card's payoff, with no target to aim and nothing to hold. Skipping an opponent's untap
        // (Exhaustion, Mana Vapors) is a tempo payoff and stays flagged.
        if (leaf is SkipUntapEffect && (leaf.target == EffectTarget.Controller || leaf.target == EffectTarget.PlayerRef(Player.You))) return true
        // "You skip your next draw step" (Fasting, Elfhame Sanctuary) binds its own controller the
        // same way: the price of the card's payoff. Skipping part of an opponent's turn is read.
        if (leaf is SkipStepOrPhaseEffect && (leaf.target == EffectTarget.Controller || leaf.target == EffectTarget.PlayerRef(Player.You))) return true
        // A self-binding restriction (Calamity's Wake) is generally a price. The controller of
        // a ban on a chosen name can pick an opposing card, so that one still reads CAST_BAN.
        if (leaf is CantCastSpellsEffect && !CardIntentAnalyzer.isDisruptiveCastBan(leaf)) return true
        // "You can't play lands this turn" (Rock Jockey) binds its controller the same way: a price.
        if (leaf is com.wingedsheep.sdk.scripting.effects.PreventLandPlaysThisTurnEffect &&
            !CardIntentAnalyzer.bansAnOpponent(leaf.target)
        ) return true
        // "Sacrifice it unless you pay {1}{U}" (an upkeep cost, a land's "sacrifice it unless you pay {1}") is a drawback its
        // controller chooses to pay or take: no target, nothing to hold, and whether to pay is the
        // simulation's call when the trigger resolves. A suffer that needs no intent of its own (life
        // loss, damage to a player) needs none behind an "unless" either, whoever pays. An opponent's
        // mana tax on *our* payoff (Rhystic Study's draw) is read by CardIntentAnalyzer as that payoff.
        // Icy Prison opens the upkeep payment to the table. Only the source is at stake.
        if (leaf is AnyPlayerMayPayEffect && leaf.consequence == null && leaf.storePayerAs == null &&
            leaf.consequenceIfNonePaid?.let(::harmsOnlyItsSource) == true
        ) return true
        if (leaf is PayOrSufferEffect) {
            val paidByController = leaf.player == EffectTarget.Controller || leaf.player == EffectTarget.PlayerRef(Player.You)
            // Scry/surveil needsNoIntent only because CardIntentAnalyzer reads them, and nothing reads inside a suffer.
            val suffer = EffectWalker.payoffLeaves(leaf.suffer)
            val blight = if (paidByController) ownBlightStages(suffer) else emptyList()
            return suffer.all {
                (it !is ScryEffect && it !is SurveilEffect && needsNoIntent(it)) || (paidByController && harmsOnlyItsSource(it)) ||
                    blight.any { stage -> stage === it }
            }
        }
        // Proliferate has no consistent window to hold it for (+1/+1 counters want precombat, poison or
        // loyalty don't care): which permanents and players get another counter is chosen at resolution,
        // and the counters it adds are on the board the simulation prices. A targeted one ("each kind of
        // counter on target permanent or player", Skyship Plunderer) aims its one holder by polarity —
        // TargetPolarityAnalyzer reads it either way, and the simulation weighs each candidate's counters.
        if (leaf is ProliferateEffect) return true
        // "Double the number of each kind of counter on target permanent" (Vorel of the Hull Clade,
        // Zimone, Paradox Sculptor) is that targeted proliferate many times over: more of whatever the
        // holder carries, which TargetPolarityAnalyzer reads FLEXIBLE for the simulation to weigh.
        if (leaf is DoubleCountersEffect && leaf.counterType == null) return true
        // Its controller venturing into the dungeon (Planar Ally's attack, Clattering Skeletons' ETB, Dungeon
        // Map) has no target to aim and no window to hold it for: which dungeon and room is chosen at
        // resolution, and the room's own trigger (a scry, a Treasure, a draw) is what the simulation prices.
        // A venture by another player stays flagged.
        if (leaf is VentureIntoTheDungeonEffect && (leaf.target == EffectTarget.Controller || leaf.target == EffectTarget.PlayerRef(Player.You))) return true
        // The Ring tempting its controller (Took Reaper's death, Call of the Ring's upkeep) has no target to aim
        // and no window to hold it for: the Ring-bearer is chosen at resolution, and what the Ring then does is
        // read where it acts (CombatMath's evasion), not by an intent tag. The Ring tempting another player stays flagged.
        if (leaf is TheRingTemptsYouEffect && (leaf.target == EffectTarget.Controller || leaf.target == EffectTarget.PlayerRef(Player.You))) return true
        // Scry and surveil are read (card selection); skipped here only so a sibling leaf is still asked about.
        // A dynamic "scry X" / "surveil X" is its pipeline, whose ScriedEvent / SurveiledEvent tail is that read.
        if (leaf is ScryEffect || leaf is SurveilEffect || leaf is EmitScriedEventEffect || leaf is EmitSurveiledEventEffect) return true
        // A permanent exploring itself (Jadelight Ranger) is read as card selection, and its +1/+1
        // counter is self-growth, which needs no tag: skipped so a sibling leaf is still asked about.
        // A target creature exploring reads as a pump too and never gets here.
        if (leaf is ExploreEffect && leaf.target == EffectTarget.Self) return true
        // A permanent removing counters from itself (a time/oil/charge tick, Clockwork Beast's
        // +1/+0 wearing off, a -1/-1 counter shed) has no target and nothing to hold: it is
        // bookkeeping or a grow the simulation sees on the board. Removing them from another stays flagged.
        if (leaf is RemoveCountersEffect && leaf.target == EffectTarget.Self) return true
        // "Remove all -1/-1 counters from this creature" (Ammit Eternal) is the same shed, every
        // counter of the kind at once: a recovery the simulation sees as the restored P/T.
        if (leaf is RemoveAllCountersOfTypeEffect && leaf.target == EffectTarget.Self) return true
        // Time counters put on or taken off another target (Timebender's "remove two time counters
        // from target permanent or suspended card" / "put two …"): a turn of delay on a suspended
        // card, a turn of life on a vanishing one — which side gains is the holder's call, as with
        // the counter moves below. The polarity reads the slot FLEXIBLE ([TargetPolarityAnalyzer]'s
        // two-sided counters) and the simulation, pricing suspended piles, picks the target.
        // An X of them (Timecrafting's "put X time counters on …") is the same two-sided move.
        if ((leaf is AddCountersEffect && TargetPolarityAnalyzer.counterPolarity(leaf.counterType) == TargetPolarity.FLEXIBLE) ||
            (leaf is AddDynamicCountersEffect && TargetPolarityAnalyzer.counterPolarity(leaf.counterType) == TargetPolarity.FLEXIBLE) ||
            (leaf is RemoveCountersEffect && TargetPolarityAnalyzer.counterPolarity(leaf.counterType) == TargetPolarity.FLEXIBLE)
        ) return true
        // Counters moved between permanents or taken off one, whatever their kind — The Ozolith
        // storing a leaving creature's counters and moving them on, Essence Channeler's "put its
        // counters on target creature you control", Etched Slith's "remove a counter from another
        // target permanent or opponent". No counter is made: what the move or removal is worth is the
        // counters' kinds on the board (+1/+1 and loyalty help their holder, -1/-1 and stun hurt it),
        // which no fixed tag can say. The polarity check reads the slot FLEXIBLE so the simulation
        // weighs each candidate's counters, and whether to do it is the simulation's call too.
        // Unlike a RemoveCountersEffect of a named kind on another target (read by its kind: a -1/-1
        // counter removed is a pump; any other kind stays flagged), these name no kind, so a target
        // does not make them taggable.
        // So do the steps of a loop over the kinds already on a permanent — "for each kind of counter
        // on target permanent, put another counter of that kind on it or remove one from it"
        // (Dramatist's Puppet, Quarry Hauler): the kind is whatever the iteration lands on — and the
        // one-kind form, "choose a counter on target permanent or player; give it another of that
        // kind" (Animation Module, Clockspinning), proliferate on one holder, whose kind is whatever
        // its controller picks among the ones already there.
        // The counted and chosen moves read the same way even when they do name a kind, because a
        // move of +1/+1 counters is a gain where they land and a loss where they leave, and which side
        // wins is the board's call: Tester of the Tangential's "move X +1/+1 counters", Goldberry's
        // per-kind prompts, Aetherborn Marauder gathering +1/+1 counters from your other permanents
        // (each prompt answered by simulating the board).
        // Stripping every counter of every kind off a target (Vampire Hexmage, Perfect Intimidation)
        // is the same call: a planeswalker's loyalty or a creature's +1/+1 counters lost is removal,
        // a creature's -1/-1 or stun counters shed is a rescue — the target polarity reads it
        // FLEXIBLE and the simulation picks the permanent whose counters make it worth it.
        if (leaf is RemoveAllCountersEffect ||
            leaf is MoveAllCountersEffect || leaf is PutSameCountersEffect ||
            leaf is MoveCountersEffect || leaf is MoveChosenCountersToTargetEffect ||
            leaf is MoveCountersEachKindMissingEffect ||
            leaf is RemoveAnyNumberOfCountersEffect || leaf is RemoveCountersOfIteratedKindEffect ||
            (leaf is AddCountersOfChosenKindEffect && leaf.kindFrom != CounterKindSource.LISTED_ABSENT)
        ) return true
        // "Remove any number of counters from among creatures you control" (Galloping Lizrog) takes
        // counters off its controller's own permanents to pay for a payoff beside it (the doubled
        // counters, read on their own leaf): no target, nothing to hold, and how many to move is the
        // DistributeDecision answered at resolution (the responders fill every share, i.e. move every
        // eligible counter, which suits a doubling payoff). From among others' stays flagged.
        if (leaf is RemoveCountersFromAmongEffect &&
            leaf.filter.controllerPredicate == ControllerPredicate.ControlledByYou
        ) return true
        val target = when (leaf) {
            is AddCountersEffect -> leaf.target
            is AddDynamicCountersEffect -> leaf.target
            // "Put up to X +1/+0 counters on this creature … no more than seven" (Clockwork Beast):
            // the cap only bounds the count; it is the same self-growth as a plain counter on Self.
            is AddCountersWithLimitEffect -> leaf.target
            // "Double the +1/+1 counters on this creature" (Dragonsguard Elite) grows its own source.
            is DoubleCountersEffect -> leaf.target
            // Adapt (Sharktocrab, Pteramander, Incubation Druid) is a +1/+1 counter on its own source
            // when it has none: the same self-growth as a plain counter on Self, with no target to aim;
            // when to activate it, mid-combat too, is the simulation's call.
            is AdaptEffect -> leaf.target
            // "A kind of counter it doesn't have, from among …" on its own source (Crystalline Giant).
            is AddCountersOfChosenKindEffect -> leaf.target
            else -> return false
        }
        // A counter on a player (poison, rad, energy) is a clock or a resource, like life loss: no
        // permanent to answer, nothing to hold, and which player gets it is the polarity check's question.
        if (isPlayerTarget(target)) return true
        // A keyword counter on its own source (a Dominus's indestructible counter, Mai's double strike,
        // Acrobatic Cheerleader's flying) grants a keyword that lasts, so there is no window to hold it
        // for and no target to aim: answering removal with it is the simulation's call, which it makes.
        return target == EffectTarget.Self
    }

    /**
     * Untapping a target our own side can fill ("untap target creature you control", Dauntless
     * Aven; "untap another target creature", Samut, Voice of Dissent) needs no intent for the reason
     * untapping the source itself doesn't (see [needsNoIntent]): the untap is worth what tapping that
     * permanent again buys — another attack's blocker, another activation — which the simulation
     * sees on the board. An untap reads as a gift (TargetPolarityAnalyzer), so a slot open to either
     * side is aimed at our own permanents, never handed to the opponent. Untapping a target land
     * reads as ramp (CardIntentAnalyzer); an untap confined to an opponent's permanents stays flagged.
     */
    private fun untapsOwnTarget(leaf: Effect, reqs: List<TargetRequirement>): Boolean =
        leaf is TapUntapEffect && !leaf.tap && TargetPolarityAnalyzer.ownSideCanFill(leaf.target, reqs)

    /**
     * "{2}{U}: Untap enchanted creature" (Crab Umbra), "untap equipped creature": [untapsOwnTarget]
     * spelled through the attachment, when the host is ours — an Equipment's always is, an Aura's
     * is when the AI reads the Aura as a gift (it then only ever enchants its own creature). The
     * untap is vigilance on demand, worth what tapping the host again buys, which the simulation
     * sees on the board. An untap through a curse (the host is theirs) stays flagged.
     */
    private fun untapsFriendlyHost(leaf: Effect, source: CardDefinition?): Boolean {
        if (leaf !is TapUntapEffect || leaf.tap || source == null) return false
        // "Whenever equipped creature attacks alone, untap it" (S.H.I.E.L.D. Spy Kit).
        if (source.isEquipment && source.script.triggeredAbilities.any {
                it.binding == TriggerBinding.ATTACHED && leaf.target in TargetPolarityAnalyzer.hostNames(it) &&
                    leaf in EffectWalker.payoffLeaves(it.effect)
            }
        ) return true
        return when (leaf.target) {
            EffectTarget.EquippedCreature -> source.isEquipment
            EffectTarget.EnchantedCreature, EffectTarget.EnchantedPermanent ->
                source.script.auraTarget != null &&
                    (com.wingedsheep.sdk.scripting.ControlEnchantedPermanent in source.script.staticAbilities ||
                    // FLEXIBLE too: beside a "tap enchanted creature" ability (Second Wind), the untap
                    // is activated only on a host we want untapped.
                    TargetPolarityAnalyzer.forSpell(source).singleOrNull() in
                    setOf(TargetPolarity.BENEFICIAL, TargetPolarity.FLEXIBLE))
            else -> false
        }
    }

    /** A counter placed on a bound target slot that only a player can fill (see [needsNoIntent]'s player counters). */
    private fun countsOnAPlayerSlot(leaf: Effect, playerSlots: Set<String>): Boolean {
        val target = when (leaf) {
            is AddCountersEffect -> leaf.target
            is AddDynamicCountersEffect -> leaf.target
            else -> return false
        }
        return (target as? EffectTarget.BoundVariable)?.name in playerSlots
    }

    /** An additional cost that exiles cards as it is paid — what a leaves trigger can later hand back. */
    private fun exilesAsCost(cost: AdditionalCost): Boolean = when (cost) {
        is AdditionalCost.Composite -> cost.steps.any(::exilesAsCost)
        is AdditionalCost.ExileFromStorage -> cost.linkToSource
        // A processor-style ExileFrom (destination = GRAVEYARD) exiles nothing a trigger could return.
        is AdditionalCost.Atom -> (cost.atom as? CostAtom.ExileFrom)?.exiles == true
        else -> false
    }

    private fun movesToHand(effect: Effect): Boolean = EffectWalker.leaves(effect).any { leaf ->
        leaf is MoveCollectionEffect && (leaf.destination as? CardDestination.ToZone)?.zone == Zone.HAND
    }

    /** A leaf that only sacrifices, taps or phases out its own source — the "suffer" of an upkeep cost. */
    /**
     * The stages of a blight of our own — "blight 1: put a -1/-1 counter on a creature you control"
     * (Shadow Urchin's attack trigger, Chaos Spewer's unpaid ETB): a gather of our creatures, our
     * pick of one, and -1/-1 counters on it. Like a sacrifice of our own choosing ([SacrificeEffect]
     * in [needsNoIntent]) it is a price with no target and nothing to time, and which creature
     * wears the counters is the simulation's pick at resolution. An opponent's blight (they choose,
     * among their creatures) is an answer and stays read as one.
     */
    private fun ownBlightStages(leaves: List<Effect>): List<Effect> {
        val ours = leaves.filterIsInstance<GatherCardsEffect>().filter { gather ->
            (gather.source as? CardSource.ControlledPermanents)?.player == Player.You
        }
        val picks = leaves.filterIsInstance<SelectFromCollectionEffect>().filter { select ->
            select.chooser == Chooser.Controller && ours.any { it.storeAs == select.from }
        }
        val counters = leaves.filterIsInstance<AddCountersToCollectionEffect>().filter { add ->
            add.counterType == CounterType.MINUS_ONE_MINUS_ONE && picks.any { it.storeSelected == add.collectionName }
        }
        if (counters.isEmpty()) return emptyList()
        val usedPicks = picks.filter { pick -> counters.any { it.collectionName == pick.storeSelected } }
        val usedGathers = ours.filter { gather -> usedPicks.any { it.from == gather.storeAs } }
        return usedGathers + usedPicks + counters
    }

    /**
     * The stages of handing over a permanent of our own choosing — "choose a creature you control …
     * that opponent gains control of that creature" (Risky Move): a gather of our permanents, our pick,
     * and the hand-off of what was picked. The untargeted spelling of the targeted hand-off
     * [needsNoIntent] exempts: a price with nothing to time, whose pick `DecisionResponder` makes
     * ([EffectWalker.givesPickAway]) by giving up what is worth least. A hand-off of a pick made by
     * another player, or from permanents that aren't ours, stays flagged.
     */
    private fun ownGiveawayStages(leaves: List<Effect>): List<Effect> {
        val ours = leaves.filterIsInstance<GatherCardsEffect>().filter { gather ->
            (gather.source as? CardSource.ControlledPermanents)?.player == Player.You
        }
        val picks = leaves.filterIsInstance<SelectFromCollectionEffect>().filter { select ->
            select.chooser == Chooser.Controller && ours.any { it.storeAs == select.from }
        }
        val gifts = leaves.filterIsInstance<GiveControlToTargetPlayerEffect>().filter { gift ->
            val given = (gift.permanent as? EffectTarget.PipelineTarget)?.collectionName
            picks.any { it.storeSelected == given }
        }
        val usedPicks = picks.filter { pick ->
            gifts.any { (it.permanent as? EffectTarget.PipelineTarget)?.collectionName == pick.storeSelected }
        }
        return ours.filter { gather -> usedPicks.any { it.from == gather.storeAs } } + usedPicks + gifts
    }

    private fun ownPhasingStages(leaves: List<Effect>): List<Effect> {
        // Taniwha phasing out our own lands is a mandatory drawback, not a tapper
        // or protection for a chosen target. Only exempt the gather and its own consumer.
        val own = leaves.filterIsInstance<GatherCardsEffect>().filter {
            val source = it.source as? CardSource.BattlefieldMatching
            source?.group?.baseFilter?.controllerPredicate == ControllerPredicate.ControlledByYou
        }
        val phase = leaves.filterIsInstance<PhaseOutEffect>().filter { effect ->
            own.any { it.storeAs == effect.collectionName }
        }
        return phase + own.filter { gather -> phase.any { it.collectionName == gather.storeAs } }
    }

    /**
     * The stages of a walk over gathered cards whose every step needs no intent — Dust of Moments'
     * "remove two time counters from each permanent and each suspended card": a gather per zone and
     * a [ForEachEffect] over each collection doing what Timebender's targeted mode does, a
     * two-sided time-counter move ([needsNoIntent]). The gathers only name what the loops walk, so
     * they need no intent when every loop they feed needs none, and the walk is worth what its
     * steps are worth on the board, which the cast's simulation prices. Any other pipeline stage
     * (a selection, a move) reads the gathered cards for something of its own and keeps the walk
     * flagged.
     */
    private fun quietLoopStages(leaves: List<Effect>): List<Effect> {
        if (leaves.any { it !is GatherCardsEffect && label(it) in PIPELINE_STAGES }) return emptyList()
        val loops = leaves.filterIsInstance<ForEachEffect>().filter { loop ->
            loop.space is IterationSpace.Collection &&
                fired(EffectWalker.payoffLeaves(loop.body)).let { body -> body.isNotEmpty() && body.all(::needsNoIntent) }
        }
        val walked = loops.mapTo(HashSet()) { (it.space as IterationSpace.Collection).collection }
        return leaves.filterIsInstance<GatherCardsEffect>().filter { it.storeAs in walked } + loops
    }

    private fun harmsOnlyItsSource(leaf: Effect): Boolean = when (leaf) {
        SacrificeSelfEffect -> true
        is SacrificeTargetEffect -> leaf.target == EffectTarget.Self
        is TapUntapEffect -> leaf.target == EffectTarget.Self
        is PhaseOutEffect -> leaf.collectionName == null && leaf.target == EffectTarget.Self
        else -> false
    }

    /** The targets [CardIntentAnalyzer] reads as a player rather than a permanent (its `hitsAnotherPermanent`). */
    private fun isPlayerTarget(target: EffectTarget): Boolean = when (target) {
        is EffectTarget.PlayerRef, is EffectTarget.ControllerOfPipelineTarget, EffectTarget.Controller, EffectTarget.TargetController,
        EffectTarget.ControllerOfTriggeringEntity, EffectTarget.ControllerOfDamageSource,
        is EffectTarget.LastDamageSourceController -> true
        else -> false
    }

    /**
     * Whether [leaf] of [spell] is an until-end-of-turn protective keyword grant (one creature's, or
     * the team's through a `ForEach` whose expiring leaves are all such grants) on a spell that also
     * does something lasting — a leaf with an intent reading that does not end this turn.
     */
    private fun protectionBesideLastingPayoff(spell: Effect, leaf: Effect): Boolean {
        // A keyword grant, or its chosen-color form (Feat of Resistance's "protection from the color
        // of your choice" beside its +1/+1 counter).
        fun protective(l: Effect) =
            (l is GrantKeywordEffect || l is GrantProtectionFromChosenColorEffect || l is GrantHexproofFromChosenColorEffect) &&
                endsThisTurn(l) && IntentTag.PROTECTION in CardIntentAnalyzer.analyzeEffect(l).tags
        val grant = if (leaf is ForEachEffect) {
            EffectWalker.leaves(leaf.body).filter(::endsThisTurn).let { it.isNotEmpty() && it.all(::protective) }
        } else {
            protective(leaf)
        }
        if (!grant) return false
        val all = EffectWalker.leaves(spell).flatMap { if (it is ForEachEffect) EffectWalker.leaves(it.body) else listOf(it) }
        return all.any { !endsThisTurn(it) && CardIntentAnalyzer.analyzeEffect(it).tags.isNotEmpty() }
    }

    /**
     * Whether [leaf] is an until-end-of-turn keyword or helpful activated-ability grant on a creature
     * that the same [spell] also gives +1/+1-style counters — counters that raise its stats and outlive the turn.
     */
    private fun grantBesideLastingCounters(spell: Effect, leaf: Effect): Boolean {
        if (!endsThisTurn(leaf)) return false
        val holder = when {
            leaf is GrantKeywordEffect -> leaf.target
            leaf is GrantActivatedAbilityEffect &&
                TargetPolarityAnalyzer.grantedActivatedPolarity(leaf.ability) == TargetPolarity.BENEFICIAL -> leaf.target
            else -> return false
        }
        fun raises(type: CounterType) = type.ptDelta?.let { (p, t) -> p >= 0 && t >= 0 && p + t > 0 } == true
        return EffectWalker.leaves(spell).any { other ->
            when (other) {
                is AddCountersEffect -> other.target == holder && raises(other.counterType)
                is AddDynamicCountersEffect -> other.target == holder && raises(other.counterType)
                else -> false
            }
        }
    }

    /** Haste granted until end of turn to a creature target (not `Self`). */
    private fun isHasteGrant(leaf: Effect): Boolean =
        leaf is GrantKeywordEffect && leaf.keyword == Keyword.HASTE.name && endsThisTurn(leaf) &&
            leaf.target != EffectTarget.Self

    /** Whether [effect] carries a `duration` of [Duration.EndOfTurn]. Effects share no interface for it. */
    private fun castsOnlyBeforeAttackers(script: CardScript): Boolean =
        script.castRestrictions.any {
            (it as? CastRestriction.OnlyIfCondition)?.condition == BeforeFirstCombatStepThisTurn(Step.DECLARE_ATTACKERS)
        }

    private fun endsThisTurn(effect: Effect): Boolean = property(effect, "getDuration") == Duration.EndOfTurn

    /** P/T, keyword, P/T-counter or blocking changes — the shapes a combat simulation must see. */
    private fun combatShaped(leaf: Effect): Boolean {
        val name = label(leaf)
        if (name.contains("Counters")) return (property(leaf, "getCounterType") as? CounterType)?.ptDelta != null
        return COMBAT_SHAPED.containsMatchIn(name)
    }

    private val COMBAT_SHAPED = Regex("Stats|PowerToughness|Keyword|Evasion|Protection|Hexproof|Indestructib|Block|Animate|^BecomeCreatureEffect$")

    /** The escalate cost shapes `TargetSelection.payEscalateCost` can pay (its `costType` branches). */
    private fun escalateHasPicker(atom: CostAtom): Boolean = when (atom) {
        is CostAtom.Discard, is CostAtom.TapPermanents, is CostAtom.Sacrifice, is CostAtom.ReturnToHand -> true
        is CostAtom.ExileFrom -> atom.zone == Zone.GRAVEYARD
        else -> false
    }

    private fun property(target: Any, getter: String): Any? =
        target.javaClass.methods.firstOrNull { it.name == getter && it.parameterCount == 0 }
            ?.let { runCatching { it.invoke(target) }.getOrNull() }

    private fun label(value: Any): String = value::class.simpleName ?: value.javaClass.name

    /**
     * Effect-type labels for [leaves], each with the leaf it stands for, and with each
     * library/graveyard/hand **pipeline** read as one type. A pipeline ("gather the cards in your
     * graveyard, choose one, move it to your hand") is lowered to a gather, a selection, a move and
     * some bookkeeping; none of the stages means anything alone, so they are named together as
     * `Pipeline(<from>→<to>)` — read off [pipelineOf], the whole effect, when [leaves] is only part
     * of it — and stand for the first stage.
     */
    private fun labels(leaves: List<Effect>, pipelineOf: List<Effect> = leaves): List<Pair<String, Effect>> {
        val stages = leaves.filter { label(it) in PIPELINE_STAGES }
        val plain = leaves.filterNot { label(it) in PIPELINE_STAGES }.map { label(it) to it }
        val all = if (stages.isEmpty()) plain else plain + (pipelineLabel(pipelineOf) to stages.first())
        return all.distinctBy { it.first }
    }

    private fun pipelineLabel(effects: List<Effect>): String {
        val from = effects.filterIsInstance<GatherCardsEffect>().map { gather ->
            when (val source = gather.source) {
                is CardSource.FromZone -> source.zone.name.lowercase()
                else -> label(source)
            }
        }.distinct().sorted().ifEmpty { listOf("?") }
        val to = effects.filterIsInstance<MoveCollectionEffect>().map { move ->
            when (val destination = move.destination) {
                is CardDestination.ToZone -> destination.zone.name.lowercase()
                else -> label(destination)
            }
        }.distinct().sorted().ifEmpty { listOf("?") }
        return "Pipeline(${from.joinToString("|")}→${to.joinToString("|")})"
    }

    /**
     * Library-to-graveyard pipelines without an offensive mill reading remain fuel, not a
     * win-condition claim: self-mill and incidental discarded library cards need no intent.
     * Explicit opponent-capable mills now read MILL before this exemption is consulted.
     */
    private val NO_INTENT_PIPELINES = setOf("Pipeline(TopOfLibrary→graveyard)")

    /** The label prefix of a pipeline whose cards come out of the source's linked-exile pile. */
    private const val LINKED_EXILE_PIPELINE = "Pipeline(FromLinkedExile→"

    /**
     * Whether the pipeline labelled [label], made of [stages], needs no intent tag: one of
     * [NO_INTENT_PIPELINES], or a return of its controller's own permanents to hand or library, or their exile. An own-side exile
     * is a drawback (Shaun takes back its tokens), not offensive removal. "Return a land
     * you control" (a karoo), "return a creature you control" (Whitemane Lion, Kazandu Stomper),
     * "return each other creature you control" (Denizen of the Deep), "put a creature you control on
     * top of its owner's library" (Nulltread Gargantuan) choose on resolution among
     * their own permanents: no target, a drawback or a re-buy of an enters trigger the simulation
     * prices on the board, and a flash rescue in response to removal is the simulation's call on
     * their spell (AmbushWindow leaves that window alone) — like a Restoration Angel blinking our
     * own creature. A bounce that can reach another player's permanents stays flagged.
     */
    private fun noIntentPipeline(label: String, stages: List<Effect>): Boolean {
        if (label in NO_INTENT_PIPELINES) return true
        // Loss of a linked store (Gustha's Scepter) and paying or defaulting on upkeep
        // with our own library (Thought Lash) are costs, with no target or payoff to pursue.
        if (label == LINKED_EXILE_PIPELINE + "graveyard)" && stages.filterIsInstance<GatherCardsEffect>().all {
                it.source is CardSource.FromLinkedExile
            }) return true
        if (label == "Pipeline(TopOfLibrary|library→exile)" && stages.filterIsInstance<GatherCardsEffect>().all {
                val source = it.source
                source == CardSource.FromZone(Zone.LIBRARY) || (source is CardSource.TopOfLibrary && source.player == Player.You)
            }) return true
        // A target player's own graveyard card put back on top of their library (Guiding Spirit): our
        // redraw or their dead draw. Which side it is aimed at is the polarity check's, and nothing is answered.
        if (label == "Pipeline(graveyard→library)") {
            val gathers = stages.filterIsInstance<GatherCardsEffect>().map { it.source }
            val moves = stages.filterIsInstance<MoveCollectionEffect>().map { it.destination as? CardDestination.ToZone }
            if (gathers.isNotEmpty() && moves.isNotEmpty() && gathers.all { from ->
                    from is CardSource.FromZone && moves.all { it?.player == from.player && it.placement == ZonePlacement.Top }
                }) return true
        }
        // A player's own tapped permanents gathered to be paid for and untapped (Dream Tides): what
        // is done with them is the gate's reading, in [needsNoIntent].
        if (label == "Pipeline(ControlledPermanents→?)" && stages.filterIsInstance<GatherCardsEffect>().all {
                (it.source as? CardSource.ControlledPermanents)?.player == Player.TriggeringPlayer
            } && stages.none { it is MoveCollectionEffect }) return true
        // An unconditional sacrifice of our entire matching group is an entry
        // drawback. There is no target to choose or opposing removal to pursue.
        if (label == "Pipeline(BattlefieldMatching→graveyard)" && stages.size == 2) {
            val gather = stages.first() as? GatherCardsEffect
            val source = gather?.source as? CardSource.BattlefieldMatching
            val move = stages.last() as? MoveCollectionEffect
            if (source?.group?.baseFilter?.controllerPredicate == ControllerPredicate.ControlledByYou &&
                move?.moveType == MoveType.Sacrifice && move.from == gather.storeAs
            ) return true
        }
        // Expiring a source's own tokens is cleanup, never a sweeper in hand.
        if (label == "Pipeline(BattlefieldMatching→graveyard)" && stages.any {
                it is GatherCardsEffect && StatePredicate.CreatedBySource in
                    (it.source as? CardSource.BattlefieldMatching)?.group?.baseFilter?.statePredicates.orEmpty()
            } && stages.any { it is MoveCollectionEffect && it.moveType == MoveType.Destroy }
        ) return true
        // "Each player returns each creature card from their graveyard to the battlefield" (Twilight's
        // Call, Pyrrhic Revival): every graveyard put back under its owners' control is a symmetric
        // swing, not a recursion of ours ([CardIntentAnalyzer]'s regrowth reading leaves it out, as it
        // does Living Death's). No target and nothing to hold: whose side comes out ahead is the
        // board after it resolves, which the cast's simulation prices.
        if (label == "Pipeline(graveyard→battlefield)") {
            val gathers = stages.filterIsInstance<GatherCardsEffect>()
            val moves = stages.filterIsInstance<MoveCollectionEffect>()
            return gathers.isNotEmpty() && moves.isNotEmpty() &&
                gathers.all { (it.source as? CardSource.FromZone)?.let { s -> s.zone == Zone.GRAVEYARD && s.player == Player.Each } == true } &&
                moves.all { it.underOwnersControl && (it.destination as? CardDestination.ToZone)?.zone == Zone.BATTLEFIELD }
        }
        // Soulbond's pairing (CR 702.95a) — "you may pair this creature with another unpaired
        // creature you control", or with the creature that just entered — moves nothing: it only
        // links two of its controller's creatures, and the executor refuses any other pair. Like
        // equip, what the pairing is *for* is the card's reading of its soulbond-pair statics, and
        // which partner gets the bonus is the simulation's call on the choice.
        if (stages.any { it is PairWithSourceEffect } && stages.none { it is MoveCollectionEffect }) return true
        // The source's own pile gathered and moved nowhere — turned face up or revealed in place
        // (The Creation of Avacyn's chapter II) — is information, not an action: what the pile is
        // for is read where it is filled or released, and a sibling leaf (the life it costs) is
        // still asked about on its own.
        if (label == LINKED_EXILE_PIPELINE + "?)") return true
        // A look at our own library top that only puts cards back or into our graveyard (Sage Owl,
        // Lluwen) reads as card selection: skipped like a scry leaf, so a sibling leaf is still asked about.
        if (label.startsWith("Pipeline(TopOfLibrary→") && CardIntentAnalyzer.selectsOwnLibraryTop(stages)) return true
        // The same arranging of a target player's library top (Architects of Will, Natural Selection).
        if (label.startsWith("Pipeline(TopOfLibrary→") && CardIntentAnalyzer.reordersTargetLibraryTop(stages)) return true
        // Fateseal — an opponent's top cards put back on the bottom or top of their library (Spin into Myth).
        if (label.startsWith("Pipeline(TopOfLibrary→") && CardIntentAnalyzer.fatesealsOpponentLibraryTop(stages)) return true
        // An opponent's top card put into that opponent's hand (Goblin Guide's attack trigger) is the
        // card's drawback: no target, nothing to time, and the card given is on the board the simulation sees.
        if (label.startsWith("Pipeline(TopOfLibrary→") && CardIntentAnalyzer.handsOpponentTheirOwnTop(stages)) return true
        // Cards exiled out of our own graveyard — forage's three, delve-like fuel (Specter of
        // Mortality) — are the price or fuel of what follows, as the single-card move is (see
        // [intent]'s OWN_EXILE). Playing them afterwards is a grant leaf, read and flagged on its own.
        if (label == "Pipeline(graveyard→exile)") {
            val sources = stages.filterIsInstance<GatherCardsEffect>().map { it.source }
            return sources.isNotEmpty() && sources.all { it is CardSource.FromZone && it.zone == Zone.GRAVEYARD && it.player == Player.You }
        }
        // "Mill seven cards. At the beginning of the next end step, exile seven cards from your
        // graveyard" (False Memories): fuel for the turn and the price of it, both read above on
        // their own. A target player's library or graveyard is not ours, and stays flagged.
        if (label == "Pipeline(TopOfLibrary|graveyard→exile|graveyard)") {
            return stages.filterIsInstance<GatherCardsEffect>().map { it.source }.all { source ->
                (source is CardSource.TopOfLibrary && source.isMill && source.player == Player.You) ||
                    (source is CardSource.FromZone && source.zone == Zone.GRAVEYARD && source.player == Player.You)
            }
        }
        // Our own library exiled whole (Leveler, Inverter of Truth: "exile all cards from your
        // library") is the card's drawback, never a search ([CardIntentAnalyzer.binnedLibraryGathers]);
        // Inverter's "then shuffle your graveyard into your library" only refills what it emptied.
        if (label.startsWith("Pipeline(library→exile") || label.startsWith("Pipeline(graveyard|library→exile")) {
            val gathers = stages.filterIsInstance<GatherCardsEffect>()
            val binned = CardIntentAnalyzer.binnedLibraryGathersOf(stages)
            return gathers.any { it in binned } && gathers.all { gather ->
                val source = gather.source as? CardSource.FromZone
                gather in binned || (source != null && source.zone == Zone.GRAVEYARD && source.player == Player.You)
            }
        }
        // A discard out of our own hand — Pale Rider of Trostad's and Bloodrage Brawler's "when this
        // enters, discard a card", Rotting Regisaur's upkeep, Song of Creation's "discard your hand" —
        // is the card's drawback or graveyard fuel, as a self-mill is: never the disruption
        // [IntentTag.DISCARD] reads off another player's hand. Which card goes is the simulation's
        // call when it resolves; the synergy reader already counts the graveyard it fills.
        if (label == "Pipeline(hand→graveyard)") {
            val sources = stages.filterIsInstance<GatherCardsEffect>().map { it.source }
            return sources.isNotEmpty() && sources.all { it is CardSource.FromZone && it.zone == Zone.HAND && it.player == Player.You }
        }
        // Imprint out of our own hand — Chrome Mox's and Semblance Anvil's "you may exile a nonland
        // card from your hand", filed under the source's linked-exile pile — is the price of what
        // the source's linked abilities read off that pile (its mana colours, its cost reduction).
        // Those statics and mana abilities carry the card's purpose and are read on their own.
        if (label == "Pipeline(hand→exile)") {
            val sources = stages.filterIsInstance<GatherCardsEffect>().map { it.source }
            return sources.isNotEmpty() &&
                sources.all { it is CardSource.FromZone && it.zone == Zone.HAND && it.player == Player.You } &&
                stages.filterIsInstance<MoveCollectionEffect>().let { moves -> moves.isNotEmpty() && moves.all { it.linkToSource } }
        }
        // "Sacrifice any number of permanents" (Shimatsu the Bloodcloaked) is [SacrificeEffect]'s price
        // with the count left open: every permanent it takes is our own pick among our own.
        if (label == "Pipeline(BattlefieldMatching→graveyard)") {
            val moves = stages.filterIsInstance<MoveCollectionEffect>()
            val sources = stages.filterIsInstance<GatherCardsEffect>().map { it.source }
            return moves.isNotEmpty() && moves.all { it.moveType == MoveType.Sacrifice } &&
                sources.all { it is CardSource.BattlefieldMatching && it.player == Player.You } &&
                stages.filterIsInstance<SelectFromCollectionEffect>().all { it.chooser == Chooser.Controller }
        }
        if (label != "Pipeline(BattlefieldMatching→hand)" && label != "Pipeline(BattlefieldMatching→exile)" &&
            label != "Pipeline(BattlefieldMatching→library)"
        ) return false
        val sources = stages.filterIsInstance<GatherCardsEffect>().map { it.source }
        return sources.isNotEmpty() && sources.all { source ->
            source is CardSource.BattlefieldMatching &&
                (source.player == Player.You || source.filter.controllerPredicate == ControllerPredicate.ControlledByYou ||
                    // "Exile those tokens when Mysterio leaves the battlefield", Tetravus taking its
                    // Tetravites back: the source's own creations are its drawback, whoever controls them.
                    StatePredicate.CreatedBySource in source.filter.statePredicates)
        }
    }

    private val PIPELINE_STAGES = setOf(
        "GatherCardsEffect", "MoveCollectionEffect", "SelectFromCollectionEffect", "FilterCollectionEffect",
        "RevealCollectionEffect", "ShuffleLibraryEffect", "EmitLibrarySearchedEventEffect",
        "PairWithSourceEffect",
    )

    // ─────────────────────────────────────────────────────────────────────────
    // Report
    // ─────────────────────────────────────────────────────────────────────────

    data class Group(val key: String, val cards: List<String>)

    data class Report(
        val totalCards: Int,
        val readFully: Int,
        /** Sorted by card count, descending, then key. */
        val groups: List<Group>,
        val chooseNModals: Int,
        val crewOrSaddle: Int,
        /** Every flagged card's flag keys, by card name — the per-card drill-down. */
        val flagsByCard: Map<String, List<String>>,
    ) {
        val fraction: Double get() = if (totalCards == 0) 1.0 else readFully.toDouble() / totalCards

        /**
         * The baseline-comparable form: one `key<TAB>value` line per number, groups sorted by key so
         * two runs diff line by line.
         */
        fun summaryTsv(): String = buildString {
            appendLine("# AI card-reading audit. Compare runs line by line; see docs/ai/reading-audit.md.")
            appendLine("cards\t$totalCards")
            appendLine("read-fully\t$readFully")
            appendLine("fraction\t${String.format(Locale.ROOT, "%.4f", fraction)}")
            appendLine("info.choose-n-modal\t$chooseNModals")
            appendLine("info.crew-or-saddle\t$crewOrSaddle")
            for (g in groups.sortedBy { it.key }) appendLine("group\t${g.key}\t${g.cards.size}")
        }

        fun markdown(examples: Int = 5): String = buildString {
            appendLine("# AI card-reading audit")
            appendLine()
            appendLine("Cards audited: $totalCards. Read fully: $readFully (${String.format(Locale.ROOT, "%.1f", fraction * 100)}%).")
            appendLine("Choose-N modal cards (read, informational): $chooseNModals. Crew/saddle cards (filled, informational): $crewOrSaddle.")
            appendLine()
            appendLine("A card lands in every group it has a flag in. Groups sorted by card count.")
            appendLine()
            appendLine("| # | Group | Cards | Examples |")
            appendLine("|---|-------|------:|----------|")
            groups.forEachIndexed { i, g ->
                appendLine("| ${i + 1} | `${g.key}` | ${g.cards.size} | ${g.cards.take(examples).joinToString(", ")} |")
            }
        }

        /** One line per flagged card: `name<TAB>key; key; …`, sorted by name. */
        fun cardsTsv(): String = buildString {
            for ((name, keys) in flagsByCard) appendLine("$name\t${keys.joinToString("; ")}")
        }

        fun headline(top: Int = 10): String = buildString {
            appendLine("AI reading audit: $readFully / $totalCards cards read fully (${String.format(Locale.ROOT, "%.1f", fraction * 100)}%), ${groups.size} groups")
            groups.take(top).forEach { appendLine("  %5d  %s".format(it.cards.size, it.key)) }
        }
    }

    /**
     * Every card in [cards] (deduplicated by name), sorted by name, mapped to its distinct flag keys —
     * empty for a card read fully. [report] and `AiReadingRatchetTest` both build on this.
     */
    fun cardFlags(cards: List<CardDefinition>, lookup: CardLookup): Map<String, List<String>> =
        cards.distinctBy { it.name }.sortedBy { it.name }
            .associateTo(linkedMapOf()) { card -> card.name to audit(card, lookup).map { it.key }.distinct() }

    /** Audit every card in [cards] (deduplicated by name) and group the flags by effect type. */
    fun report(cards: List<CardDefinition>, lookup: CardLookup): Report {
        val unique = cards.distinctBy { it.name }.sortedBy { it.name }
        val byKey = sortedMapOf<String, MutableList<String>>()
        val flagsByCard = sortedMapOf<String, List<String>>()
        var readFully = 0
        for ((name, keys) in cardFlags(unique, lookup)) {
            if (keys.isEmpty()) readFully++ else flagsByCard[name] = keys
            keys.forEach { byKey.getOrPut(it) { mutableListOf() } += name }
        }
        val groups = byKey.map { (k, v) -> Group(k, v) }.sortedWith(compareByDescending<Group> { it.cards.size }.thenBy { it.key })
        return Report(
            totalCards = unique.size,
            readFully = readFully,
            groups = groups,
            chooseNModals = unique.count(::isChooseN),
            crewOrSaddle = unique.count(::hasCrewOrSaddle),
            flagsByCard = flagsByCard,
        )
    }
}
