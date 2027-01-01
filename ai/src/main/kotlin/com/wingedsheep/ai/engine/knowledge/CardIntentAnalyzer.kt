package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.sdk.scripting.effects.VariantDeckEffect
import com.wingedsheep.sdk.scripting.effects.VariantDeckEffect.Operation as DeckOperation
import com.wingedsheep.sdk.scripting.effects.BecomeArtifactEffect
import com.wingedsheep.sdk.scripting.effects.ProvokeEffect
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.JoinAttackOf
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.ReplaceDamageWith
import com.wingedsheep.sdk.scripting.ReplaceLandManaColor
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.effects.AddManaEqualToManaCostEffect
import com.wingedsheep.sdk.scripting.effects.PayOrSufferEffect
import com.wingedsheep.sdk.scripting.conditions.IsYourTurn
import com.wingedsheep.sdk.scripting.conditions.PlayerAttackedWithCreaturesThisTurn
import com.wingedsheep.sdk.scripting.effects.ManaSpellRider
import com.wingedsheep.sdk.scripting.effects.GrantNextSpellRiderEffect
import com.wingedsheep.sdk.scripting.effects.GrantFlashToSpellsEffect
import com.wingedsheep.sdk.scripting.effects.GrantCastCreaturesFromGraveyardWithForageEffect
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.PlayerDesignation
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardFace
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.ActivatedAbilityReach
import com.wingedsheep.sdk.scripting.CascadeMayPutOntoBattlefield
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.IncreaseActivatedAbilityCost
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.GraveyardPlayRule
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.MayCastWithoutPayingManaCost
import com.wingedsheep.sdk.scripting.AssignDamageEqualToToughness
import com.wingedsheep.sdk.scripting.CanAttackDespiteDefender
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.ReduceActivatedAbilityCost
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.RedirectZoneChangeWith
import com.wingedsheep.sdk.scripting.ReplaceLifeGainWith
import com.wingedsheep.sdk.scripting.PermanentsEnterTapped
import com.wingedsheep.sdk.scripting.ReplacementEffect
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.GrantCantWinGame
import com.wingedsheep.sdk.scripting.GrantCantLoseGame
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.CantBeBlockedByCreaturesWithLessPower
import com.wingedsheep.sdk.scripting.CantBeBlockedByFewerThan
import com.wingedsheep.sdk.scripting.CantBeBlockedByMoreThan
import com.wingedsheep.sdk.scripting.CantBeBlockedUnlessAllDefendersBlock
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.CantBeBlockedIfDefenderControls
import com.wingedsheep.sdk.scripting.AttackTax
import com.wingedsheep.sdk.scripting.BlockTax
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.LoyaltyActivationPermission
import com.wingedsheep.sdk.scripting.RemoveKeywordStatic
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantAttackOrBlockUnlessPay
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.CanBlockAdditionalForCreatureGroup
import com.wingedsheep.sdk.scripting.CanBlockAnyNumber
import com.wingedsheep.sdk.scripting.RegenerateInsteadOfDestruction
import com.wingedsheep.sdk.scripting.CanBlockAsThough
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.CantAttackUnlessPermanentCost
import com.wingedsheep.sdk.scripting.CantAttackUnlessCoAttacker
import com.wingedsheep.sdk.scripting.CantBlockUnless
import com.wingedsheep.sdk.scripting.CantBlockUnlessCoBlocker
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.MustBlock
import com.wingedsheep.sdk.scripting.MustBeBlocked
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.GrantAdditionalTypesToGroup
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.KeywordGrantReach
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.GrantMayCastFromLinkedExile
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.ReplaceDrawWith
import com.wingedsheep.sdk.scripting.MayPlayCardsFromExile
import com.wingedsheep.sdk.scripting.costs.PermanentCostAction
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.UntapLimitPerStep
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType
import com.wingedsheep.sdk.scripting.UntapDuringOtherUntapSteps
import com.wingedsheep.sdk.scripting.UntapFilteredDuringOtherUntapSteps
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import com.wingedsheep.sdk.scripting.UntapSelfDuringOtherUntapSteps
import com.wingedsheep.sdk.scripting.GrantChosenSubtype
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.GrantCyclingToCardsInHand
import com.wingedsheep.sdk.scripting.SuppressZoneChangeTriggers
import com.wingedsheep.sdk.scripting.LookAtFaceDownCreatures
import com.wingedsheep.sdk.scripting.MayLookAtLinkedExile
import com.wingedsheep.sdk.scripting.LookAtTopOfLibrary
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.PlayersCantGetCounters
import com.wingedsheep.sdk.scripting.RestrictCardsDrawnPerTurn
import com.wingedsheep.sdk.scripting.RestrictSpellsCastPerTurn
import com.wingedsheep.sdk.scripting.CantReceiveCounters
import com.wingedsheep.sdk.scripting.RedirectEntryController
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.effects.LockLifeGainEffect
import com.wingedsheep.sdk.scripting.effects.LoseLifeEffect
import com.wingedsheep.sdk.scripting.effects.MassAnimateEffect
import com.wingedsheep.sdk.scripting.effects.WardCounterEffect
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.effects.EndingScope
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.effects.TransformEffect
import com.wingedsheep.sdk.scripting.targets.TargetOpponent
import com.wingedsheep.sdk.scripting.targets.TargetOther
import com.wingedsheep.sdk.scripting.targets.TargetPlayer
import com.wingedsheep.sdk.scripting.targets.TargetPlayerOrPlaneswalker
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty
import java.util.concurrent.ConcurrentHashMap

/**
 * Derives a [CardIntent] from a [CardDefinition] — structurally, for every card the engine can
 * load, with no per-card table.
 *
 * ## What it reads
 *
 * Two passes over the definition, because the two carry different information:
 *
 *  1. **Effects**, via [EffectWalker] — the same traversal
 *     [com.wingedsheep.ai.engine.LimitedCardRater] uses. This is what recognizes "destroys a
 *     permanent", "taps something", "draws two".
 *  2. **Structure**, read directly — static abilities (an anthem is not an effect), activation
 *     costs (a sacrifice outlet is defined by its *cost*), mana abilities (a rock is a permanent
 *     that makes mana), and where an ability lives (repeatable or not).
 *
 * ## What it does not read
 *
 * Modal interiors, `ForEach` bodies and pipeline stages are leaves to the walk — see [EffectWalker]
 * for why widening it is a separate change. This analyzer opens the first two itself in [tagsOf]: a
 * `ForEach` reads as its body, and a modal spell as the union of its modes (a cast of one reads as
 * the modes it chose — [analyzeModes]). A card whose whole payoff is inside a pipeline still reads
 * as uninterpretable and gets [CardIntent.UNKNOWN]'s flat prior, which is exactly the value the AI
 * gave *every* non-creature permanent before this existed. The failure mode is "no better than
 * before", never "confidently wrong".
 *
 * ## Faces
 *
 * A multi-face card splits its rules text across [CardDefinition.script] and one or more
 * [CardFace.script]s — a Room (CR 709.5), a split card (709), an Adventure (715), an Omen, a modal
 * DFC (712). Reading only the top level reported a Room as uninterpretable altogether, which is how
 * `Unholy Annex // Ritual Chamber` — a repeatable draw engine — priced identically to a vanilla
 * enchantment.
 *
 * There is no single right answer for such a card, so there are three entry points and each
 * answers a different question:
 *
 *  - [analyze] — "what can this *card* do, anywhere?" Every face unioned. A tag is already an
 *    anywhere-on-this-card claim within one script, so this is the same reading widened. It is what
 *    a card in hand is worth deciding about: casting `Virtue of Loyalty` as its Adventure half is a
 *    real option, and hiding that would make the AI blind to it.
 *  - [analyzeSelf] — "what is this card doing as a *permanent*?" Top level only. In every layout
 *    the SDK has, the face that can sit on the battlefield is the top-level one and the extra faces
 *    are spells that never stay there (an Adventure/Omen/modal-DFC back resolves to exile, library
 *    or graveyard; neither half of a split card is a permanent). So an already-spent Adventure must
 *    not inflate the enchantment it left behind.
 *  - [analyzeFace] — "what is this one face doing?" A Room is the exception to [analyzeSelf]: its
 *    top-level script is empty and its halves are permanents, so a Room permanent is read per
 *    *unlocked* door.
 *
 * `IntentCatalog.forPermanent` is the seam that picks between the last two; nothing else should
 * have to know which layout it is holding.
 *
 * ## Purity and caching
 *
 * Each entry point is a pure function of the definition, so results are memoized process-wide by
 * card name. A card name resolves to one canonical [CardDefinition] in a
 * [com.wingedsheep.engine.registry.CardRegistry] (later printings are `Printing` rows, not
 * duplicate definitions), so the name is a sound key and the cost is paid once per process rather
 * than once per game — which matters when the arena plays a thousand of them. The three readings
 * get three caches rather than one keyed by a synthesized string, so no naming convention has to
 * hold for them to stay apart.
 */
object CardIntentAnalyzer {

    /** What a prevention shield's reaction is read as making (see the [PreventDamageEffect] branch of [tagsOf]). */
    private val SHIELD_REACTION_PAYOFFS = setOf(IntentTag.TOKEN_MAKER, IntentTag.LIFEGAIN)

    private val cardCache = ConcurrentHashMap<String, CardIntent>()
    private val selfCache = ConcurrentHashMap<String, CardIntent>()
    private val inPlayCache = ConcurrentHashMap<String, CardIntent>()
    private val ownSweepCache = ConcurrentHashMap<String, Boolean>()
    private val faceCache = ConcurrentHashMap<FaceKey, CardIntent>()
    private val castFaceCache = ConcurrentHashMap<FaceKey, CardIntent>()

    private data class FaceKey(val cardName: String, val faceName: String)
    private val sagaInPlayCache = ConcurrentHashMap<Pair<String, Int>, CardIntent>()

    /** The [CardIntent] for [card] — its own script and every face's — computing it on first sight. */
    fun analyze(card: CardDefinition): CardIntent =
        cardCache.getOrPut(card.name) { compute(card, listOf(card.script) + card.cardFaces.map { it.script }) }

    /**
     * The [CardIntent] of [card] read as the permanent it becomes: its top-level script alone,
     * with the spell faces (Adventure, Omen, modal-DFC back) left out.
     *
     * For a single-face card this is exactly [analyze]. For a Room it is empty and useless — use
     * [analyzeFace] per unlocked door instead.
     */
    fun analyzeSelf(card: CardDefinition): CardIntent =
        if (card.cardFaces.isEmpty()) analyze(card)
        else selfCache.getOrPut(card.name) { compute(card, listOf(card.script)) }

    /**
     * [analyzeSelf] for a permanent already on the battlefield: its "when this enters" triggers
     * left out, because they have already happened.
     *
     * The board value a noncreature permanent earns from its prior is a claim about what it *does
     * from here on*. Ajani's Anguish's prior is a removal spell's, and read whole it kept that
     * value after its enter trigger had dealt its damage — so casting it for X=1 at an empty board
     * scored a permanent worth a removal spell plus the one damage, and the AI fired it the first
     * turn it could (2026-11-02 user report). The cast's leaf already counts what the trigger did:
     * the simulation resolves it.
     *
     * An O-Ring keeps its value through `BoardPresence`'s own linked-exile floor, which reads the
     * card it is holding rather than the trigger that took it. For a Room it is no different from
     * [analyzeSelf] (empty); use [analyzeFace] per unlocked door.
     */
    fun analyzeInPlay(card: CardDefinition): CardIntent = inPlayCache.getOrPut(card.name) {
        inPlayOf(card, spentChapters = 1)
    }

    /**
     * [analyzeInPlay] for a Saga carrying [loreCounters] lore counters: every chapter numbered at
     * or below that count has already triggered (CR 714.2b), so the Saga is worth only the chapters
     * still ahead of it. A Saga about to sacrifice itself after its last chapter reads as nothing
     * more than the permanent it is; one whose removal chapter is still to come reads as removal.
     */
    fun analyzeSagaInPlay(card: CardDefinition, loreCounters: Int): CardIntent {
        if (card.sagaChapters.isEmpty()) return analyzeInPlay(card)
        val spent = loreCounters.coerceAtLeast(0)
        return sagaInPlayCache.getOrPut(card.name to spent) { inPlayOf(card, spentChapters = spent) }
    }

    private fun inPlayOf(card: CardDefinition, spentChapters: Int): CardIntent {
        // Read while the entry that gave the counters is still there to weigh their fading against.
        val script = HostCounterFade.without(card.script)
        // Its own enter triggers, and triggers that function only in exile (a suspend card's "when the last
        // time counter is removed from this card while it's exiled"), are behind it.
        val spentTriggers = script.triggeredAbilities.filter { isOwnEntry(it) || it.activeZones == setOf(Zone.EXILE) }
        // An ability activated only from another zone — "{1}{W}, Discard this card: …" from the
        // hand (Gideon's Memorial), a graveyard return — is no longer the permanent's to use.
        val offBoard = script.activatedAbilities.filter { it.activateFromZone != Zone.BATTLEFIELD }
        // A Saga's chapter I triggers as it enters, like an ETB; the later ones are still to come.
        val spent = script.sagaChapters.filter { it.chapter <= spentChapters }
        // What it did as it entered ([OnEnterRun]: Ixidron turning the other creatures face down) is
        // done too — except an emblem opening the card's own exile pile (Tibalt, Cosmic Impostor),
        // which keeps making cards of everything its later abilities exile.
        val spentEntries = script.replacementEffects.filter { it is OnEnterRun && pilePermissionTags(emblemStatics(it.effect)).isEmpty() }
        if (spentTriggers.isEmpty() && offBoard.isEmpty() && spent.isEmpty() && spentEntries.isEmpty()) return analyzeSelf(card)
        return compute(
            card,
            listOf(
                script.copy(
                    triggeredAbilities = script.triggeredAbilities - spentTriggers.toSet(),
                    activatedAbilities = script.activatedAbilities - offBoard.toSet(),
                    sagaChapters = script.sagaChapters - spent.toSet(),
                    replacementEffects = script.replacementEffects - spentEntries.toSet(),
                ),
            ),
        )
    }

    /** "When this enters" — bound to the permanent itself, on its way onto the battlefield. */
    private fun isOwnEntry(trigger: TriggeredAbility): Boolean {
        if (trigger.binding != TriggerBinding.SELF) return false
        val pattern = trigger.trigger as? EventPattern.ZoneChangeEvent ?: return false
        return pattern.to == Zone.BATTLEFIELD
    }

    /**
     * The [CardIntent] of one face of [card], read as what that face contributes on its own.
     *
     * This is the reading a Room's battlefield value needs: a locked door's text does not exist
     * (CR 709.5), so a permanent is worth what its *unlocked* faces do, not what the card as a
     * whole could do. The face is analyzed against the card's own type line and keywords, which is
     * sound for a Room because both halves share the printed type line (CR 709.5a) — and it is the
     * card that is (or is not) a permanent.
     */
    fun analyzeFace(card: CardDefinition, face: CardFace): CardIntent =
        faceCache.getOrPut(FaceKey(card.name, face.name)) { compute(card, listOf(face.script)) }

    /**
     * The [CardIntent] of casting [face] of [card] on its own — a split or aftermath half (CR
     * 709.3: only the chosen half is on the stack), an Adventure, Omen or prepare spell, a modal
     * DFC's back or a Room door: whatever face `CastSpell.faceIndex` puts on the stack. Unlike [analyzeFace], the face is read with
     * its *own* type line, cost and keywords: a split card's halves need not share them, so
     * Bustle (a sorcery) is no instant because Hustle, its first face, is one.
     */
    fun analyzeCastFace(card: CardDefinition, face: CardFace): CardIntent =
        castFaceCache.getOrPut(FaceKey(card.name, face.name)) {
            compute(
                card.copy(typeLine = face.typeLine, manaCost = face.manaCost, keywords = face.keywords, cardFaces = emptyList()),
                listOf(face.script),
            )
        }

    /**
     * What one [effect] does, with no card behind it — the reading an ability *already on the
     * stack* needs.
     *
     * A triggered or activated ability on the stack is its own object: it carries its effect and
     * no card (see `StackResolver.putActivatedAbility`), so [analyze] cannot reach it and reading
     * the source card instead would answer a different question — an Icy Manipulator's tap ability
     * is not everything Icy Manipulator does. Only the effect-derived half of a [CardIntent] is
     * knowable here; the rest keeps [CardIntent.UNKNOWN]'s values, and `speed` in particular is
     * meaningless for something that is already resolving.
     *
     * Not memoized, unlike the card readings: an ability on the stack is a fresh object each time
     * (its effect can be rewritten by text-changing effects and X), so there is no sound key. The
     * fold is one pass over an effect tree and the only caller walks a stack of at most a few.
     */
    fun analyzeEffect(
        effect: Effect,
        requirements: List<TargetRequirement> = emptyList(),
        turnAhead: Boolean = false,
        ownPile: Boolean = false,
        pileCast: Set<IntentTag> = emptySet(),
        /**
         * The card the effect is printed on, when known: a creature-type change reads through that
         * card's own statics ([TypeEvasion]), and a land-type change through its own attack
         * restriction or landwalk ([LandTypeAttackEnabler]). The card-level readings don't pass it:
         * [TypeEvasion]'s cards already carry a [CantBeBlockedBy] tagging them
         * [IntentTag.EVASION_GRANT], while a land-type enabler (Sealock Monster) opens its own
         * attack rather than evading blockers, so its card-level intent stays the combat restriction.
         */
        source: CardDefinition? = null,
        /** The effect is a trigger's whose triggering entity is an opponent's creature ([EffectWalker.triggersOnOpposingCreature]). */
        opposingTriggeringEntity: Boolean = false,
    ): CardIntent {
        val tags = pipelineTags(effect, turnAhead = turnAhead, ownPile = ownPile, pileCast = pileCast).toMutableSet()
        var removalReach: Reach? = null
        val refunds = refundsOf(effect)
        val leaves = readingLeaves(effect, requirements)
        tags += contextualTags(source, leaves, requirements)
        // Read the action from the activator's perspective. An opponent can turn off the
        // host's protection. That doesn't make the creature a removal pick in draft.
        if (effect is RemoveKeywordEffect && effect.target == EffectTarget.Self && effect.keyword != Keyword.DEFENDER.name &&
            source?.script?.activatedAbilities?.any {
                it.effect == effect && com.wingedsheep.sdk.scripting.ActivationRestriction.AnyPlayerMay in it.restrictions
            } == true
        ) tags += IntentTag.NEUTRALIZE
        if (source != null && banksForReturn(EffectWalker.leaves(effect), source)) tags += IntentTag.RECURSION
        for (leaf in leaves) {
            tags += refundedTagsOf(leaf, refunds)
            if (opposingTriggeringEntity) tags += opposingTriggeringEntityTags(leaf)
            // "Target creature becomes a Coward" beside "Cowards can't block Warriors" is the
            // single-creature can't-block ([CantBlockEffect]'s evasion grant); "becomes a Warrior"
            // is the evasion itself ([GrantEvasionKeywordEffect]'s).
            if (leaf is SetCreatureSubtypesEffect && TypeEvasion.of(source, leaf) != null) tags += IntentTag.EVASION_GRANT
            // "Target land becomes an Island" beside the card's own "can't attack unless defending
            // player controls an Island" or islandwalk (Sealock Monster): the type opens that attack
            // on the defending player — see [LandTypeAttackEnabler].
            if (leaf is AddSubtypeEffect && LandTypeAttackEnabler.of(source, leaf)) tags += IntentTag.EVASION_GRANT
            if (leaf is AttachEquipmentEffect && stealsItsHost(source, effect)) tags += IntentTag.REMOVAL
            // "Whenever a creature an opponent controls enters, you may attach Prison Term to that
            // creature": moving an Aura that cripples its host ([TargetPolarityAnalyzer.cursesHost])
            // onto another creature locks that creature down, as the Aura's own cast does.
            if (leaf is AttachEquipmentEffect && source?.isAura == true &&
                TargetPolarityAnalyzer.cursesHost(source.script.staticAbilities)
            ) tags += IntentTag.NEUTRALIZE
            // "{T}: This creature deals 1 damage to itself" beside "whenever this creature is dealt
            // damage, it deals that much damage to the chosen player" (Stuffy Doll): the self-damage
            // is how the card fires its own trigger, so it is for whatever that trigger is for.
            if (leaf is DealDamageEffect && leaf.target == EffectTarget.Self) tags += ownDamageTriggerTags(source)
            removalReach = largest(removalReach, reachOf(leaf))
        }
        return CardIntent.UNKNOWN.copy(
            tags = tags,
            removalReach = removalReach?.toughness,
            removalReachIsDamage = removalReach?.isDamage == true,
        )
    }

    /**
     * What a leaf aimed at "that creature" is for when the trigger only ever binds an opponent's
     * creature ([EffectWalker.triggersOnOpposingCreature]) — the reading [tagsOf] gives the same leaf
     * aimed at another permanent, which it can't give "that creature" on its own (Gustcloak Savior's
     * is our own blocked attacker). "Whenever a creature attacks you …, remove that creature from
     * combat" (Lost in the Woods) shuts that attacker off for the fight: [IntentTag.NEUTRALIZE].
     */
    private fun opposingTriggeringEntityTags(leaf: Effect): Set<IntentTag> = when {
        leaf is RemoveFromCombatEffect && leaf.target == EffectTarget.TriggeringEntity -> setOf(IntentTag.NEUTRALIZE)
        else -> emptySet()
    }

    /**
     * What [source]'s own "whenever this is dealt damage" triggers are for — the payoff damage it
     * deals itself cashes in. Empty without a source or such a trigger: damage to itself alone is a
     * price, not a purpose.
     */
    private fun ownDamageTriggerTags(source: CardDefinition?): Set<IntentTag> =
        source?.script?.triggeredAbilities.orEmpty()
            .filter { it.binding == TriggerBinding.SELF && (it.trigger as? EventPattern.DamageReceivedEvent)?.recipient == null }
            .flatMapTo(mutableSetOf()) { analyzeEffect(it.effect, listOfNotNull(it.targetRequirement) + it.additionalTargetRequirements).tags }

    /**
     * Whether [source] takes control of whatever it is attached to ([ControlEnchantedPermanent]):
     * attaching it elsewhere — "whenever a creature an opponent controls enters, attach this Aura
     * to that creature" (Illusory Gains) — steals the new host, as the static's own reading does.
     * When [effect] transforms the source first, the face that gets attached is its back face:
     * "transform it. If you do, attach it to target creature that player controls" (Soul Seizer,
     * whose back face Ghastly Haunting reads "you control enchanted creature").
     */
    internal fun stealsItsHost(source: CardDefinition?, effect: Effect): Boolean {
        fun steals(face: CardDefinition?) = face?.script?.staticAbilities?.contains(ControlEnchantedPermanent) == true
        if (steals(source)) return true
        val transformsSelf = gateInteriorLeaves(effect).any { it is TransformEffect && it.target == EffectTarget.Self }
        return transformsSelf && steals(source?.backFace)
    }

    /**
     * What casting [card] with the modes at [modeIndices] does — the reading a *cast* of a modal
     * spell needs, where [analyze] answers what the card could do with any of them.
     *
     * The two differ exactly where timing is decided: a charm that can counter a spell *or* shrink
     * a creature is not dead on an empty stack once the shrink is the mode chosen, and a charm whose
     * chosen mode is "creatures you control get +1/+2 until end of turn" is a combat trick to hold,
     * which no union of its modes can say. Read as the card with that spell effect, so speed and
     * everything structural come from the card as before.
     *
     * Null when [card] is not a single-face modal spell or an index names no mode — the caller then
     * keeps the card's own reading. Not memoized: a few modes are one cheap pass.
     */
    fun analyzeModes(card: CardDefinition, modeIndices: List<Int>): CardIntent? {
        if (card.cardFaces.isNotEmpty() || modeIndices.isEmpty()) return null
        val modal = card.script.spellEffect as? ModalEffect ?: return null
        val chosen = modeIndices.map { modal.modes.getOrNull(it)?.effect ?: return null }
        val effect = chosen.singleOrNull() ?: CompositeEffect(chosen)
        return compute(card, listOf(card.script.copy(spellEffect = effect)))
    }

    /**
     * The intent [scripts] add up to, read as belonging to [card].
     *
     * Every caller passes the scripts that are in force for what it is asking about — the whole
     * card for [analyze], the top level for [analyzeSelf], one face for [analyzeFace] — and
     * nothing here reads [card] for anything
     * but its printed characteristics (type line, keywords), which faces share.
     */
    private fun compute(card: CardDefinition, printed: List<CardScript>): CardIntent {
        val scripts = printed.map(HostCounterFade::without)
        // Every effect the card can produce, flattened. A tag answers "does this card do X
        // anywhere?", so where in the script the effect sat does not change the answer — the
        // origin discounts [EffectWalker.slots] carries are the rater's concern, not this one's.
        // One walk per script: a slot's effect can be built fresh by each [EffectWalker.slots] call
        // ([EffectWalker.readableEffect]), so the turn-ahead roots must come from the same list.
        // The kicked branch too (Unstable Footing): it is what the card does when paid for.
        val slots = scripts.associateWith { EffectWalker.slots(it) + listOfNotNull(EffectWalker.kickerSlot(it)) }
        val roots = scripts.flatMap { script ->
            slots.getValue(script).map { it.effect } +
                script.stateTriggeredAbilities.map { it.effect } +
                script.replacementEffects.mapNotNull(::repeatingRiderOf)
        }
        val turnAheadRoots = scripts.flatMap { script -> slots.getValue(script).filter { it.turnAhead }.map { it.effect } }
        val leaves = scripts.flatMap { script ->
            slots.getValue(script).flatMap { readingLeaves(it.effect, it.targets) } +
                script.stateTriggeredAbilities.flatMap { readingLeaves(it.effect, it.targetRequirements) } +
                script.replacementEffects.mapNotNull(::repeatingRiderOf).flatMap { readingLeaves(it) }
        }

        val tags = mutableSetOf<IntentTag>()
        var removalReach: Reach? = null
        var cardsDrawn: Int? = null
        var expiringPump = false
        var pumpToughness = 0
        var expiringGroupPump = false
        // Hand selection reads gated interiors too — see [gateInteriorLeaves] for why only here.
        val handLeaves = scripts.flatMap { script ->
            slots.getValue(script).map { it.effect } +
                script.stateTriggeredAbilities.map { it.effect }
        }.flatMap { gateInteriorLeaves(it) }
        var gathersLibraryTop = false
        var movesToHand = false
        val wishFilters = mutableListOf<GameObjectFilter>()
        // "Return Cerebral Eruption to its owner's hand" beside a reveal of the library's top card:
        // the spell itself going back is a rebuy, not a card selected out of the library.
        val selfPiles = handLeaves.filterIsInstance<GatherCardsEffect>()
            .filter { it.source == CardSource.Entity(EffectTarget.Self) }.map { it.storeAs }.toSet()
        for (effect in handLeaves) {
            if (effect is GatherCardsEffect && effect.source is CardSource.TopOfLibrary) gathersLibraryTop = true
            wishFilterOf(effect)?.let { wishFilters += it }
            // A card moved into an opponent's hand ("that player puts it into their hand" — Goblin
            // Guide) is their card, not one we selected.
            if (effect is MoveCollectionEffect && effect.from !in selfPiles &&
                (effect.destination as? CardDestination.ToZone)?.let { it.zone == Zone.HAND && it.player !in OPPONENT_PLAYERS } == true
            ) {
                movesToHand = true
            }
        }

        val ownPile = stashesOwnCards(scripts)
        val pileCast = pileCastTags(scripts)
        for (root in roots) tags += pipelineTags(root, turnAhead = turnAheadRoots.any { it === root }, ownPile = ownPile, pileCast = pileCast)
        if (roots.any { banksForReturn(EffectWalker.leaves(it), card) }) tags += IntentTag.RECURSION
        if (roots.any(::isExpiringProtectionTrick)) expiringPump = true
        // "Transform it. If you do, attach it to target creature that player controls" (Soul Seizer):
        // the face it attaches as takes control of its host, so the attach is a steal.
        if (roots.any { root -> EffectWalker.payoffLeaves(root).any { it is AttachEquipmentEffect } && stealsItsHost(card, root) }) {
            tags += IntentTag.REMOVAL
        }
        // "Discard a card: draw a card" (Murmuring Volume) trades a card for a card: it filters the
        // hand, it gains none. Its draw reads as the card selection it is.
        val rummageLeaves = scripts.flatMap { it.activatedAbilities }.filter(::isRummage)
            .flatMap { readingLeaves(it.effect, it.targetRequirements) }
        val refunds = roots.flatMapTo(HashSet<Effect>()) { refundsOf(it) }
        val chosenCollections = roots.flatMapTo(HashSet()) { TargetPolarityAnalyzer.allChosenTargets(it) }
        val perTargetTricks = mutableListOf<Effect>()
        for (slot in slots.values.flatten().filter { it.opposingTriggeringEntity }) {
            for (leaf in readingLeaves(slot.effect, slot.targets)) tags += opposingTriggeringEntityTags(leaf)
        }
        for (slot in slots.values.flatten()) {
            tags += contextualTags(card, readingLeaves(slot.effect, slot.targets), slot.targets)
        }
        for (effect in leaves) {
            tags += if (rummageLeaves.any { it === effect }) asRummage(tagsOf(effect)) else refundedTagsOf(effect, refunds)
            removalReach = largest(removalReach, reachOf(effect))
            drawsOf(effect)?.let { cardsDrawn = maxOf(cardsDrawn ?: 0, it) }
            if (isExpiringPump(effect)) {
                expiringPump = true
                pumpToughness = maxOf(pumpToughness, expiringToughnessOf(effect))
            }
            if (isExpiringGroupPump(effect)) expiringGroupPump = true
            // Replacing every creature's types can switch tribal bonuses on or off mid-combat.
            if (isExpiringCopy(effect) || chosenGroupRetype(effect)?.duration == Duration.EndOfTurn) expiringPump = true
            // "Any number of target creatures you control each get +1/+0 … until end of turn" (Rabid
            // Attack), "any number of target creatures you control each become a copy of that
            // creature until end of turn" (Polymorphous Rush): the single-target trick run once per
            // chosen target, so it is the same trick, held for the same fight.
            perTargetTricks += perTargetBody(effect, chosenCollections)
        }
        // Unless the spell is removal — "… each get +1/+1 and gain '{T}: This creature fights another
        // target creature'" (Setessan Tactics): the stats are the setup for the fights, whose timing
        // the removal owns, as for the base P/T below.
        if (IntentTag.REMOVAL !in tags) for (member in perTargetTricks) {
            if (isExpiringPump(member)) {
                expiringPump = true
                pumpToughness = maxOf(pumpToughness, expiringToughnessOf(member))
            }
            if (isExpiringCopy(member)) expiringPump = true
        }
        // Moving Auras onto a creature (Bruna) is no free equip: drop the Equipment-mover read
        // unless another ability really moves Equipment.
        if (IntentTag.EQUIPMENT_RELOCATION in tags) {
            // Each root with the targets declared beside it, so a targeted Aura (Aura Finesse) is seen.
            val slotTargets = slots.values.flatten().associate { it.effect to it.targets }
            val movers = roots.filter { attachesOthers(leavesWithForEach(it)) }
            if (movers.isNotEmpty() && movers.all { attachesOnlyAuras(it, slotTargets[it].orEmpty()) }) {
                tags -= IntentTag.EQUIPMENT_RELOCATION
            }
        }
        // A replacing base P/T until end of turn is a body for this turn's fight, like a copy —
        // unless it is the setup for removal (a fight beside it), whose timing the removal owns.
        // Set beside "loses all abilities" on the same creature (Gift of Tusks' vanilla 3/3) it is a
        // creature shut off, as Turn to Frog's 1/1 is: worth casting outside a fight to silence an
        // ability or finish a damaged creature, which [ExpiringGrantWindow] judges by its target.
        val shutOff = if (IntentTag.NEUTRALIZE !in tags) emptySet() else leaves.filterIsInstance<RemoveAllAbilitiesEffect>()
            .filter { it.duration == Duration.EndOfTurn }.mapTo(HashSet()) { it.target }
        val bodies = leaves.filterNot { it is SetBaseStatsEffect && it.target in shutOff }
        val setToughness = if (IntentTag.REMOVAL in tags) null else bodies.mapNotNull(::expiringBaseToughnessOf).maxOrNull()
        if (IntentTag.REMOVAL !in tags && bodies.any(::isExpiringBaseStats)) expiringPump = true
        // "Switch target creature's power and toughness until end of turn" (Twisted Image, Strange
        // Inversion): the same body reshaped for this turn — a 0/4 wall swinging for four, a blocker
        // shrunk mid-fight, an X/0 killed — spent in a fight or a response, or wasted at cleanup.
        if (IntentTag.REMOVAL !in tags && leaves.any(::isExpiringSwitch)) expiringPump = true

        var anthemBonus = 0
        var anthemFilter: GroupFilter? = null
        for (script in scripts) for (static in script.staticAbilities) {
            // A curse Aura's granted ability is the opponent's consolation, not our payoff.
            if (static is GrantActivatedAbility && TargetPolarityAnalyzer.cursesHost(script.staticAbilities)) continue
            // On an Aura the tax lands on what it enchants (Brainwash, Oppressive Rays): a price on
            // the host's attacks, not a drawback of the card's own body — a soft Pacifism, aimed by
            // the polarity reader.
            if (static is CantAttackOrBlockUnlessPay && script.isAura) {
                tags += IntentTag.NEUTRALIZE
                continue
            }
            // "Enchanted creature attacks each combat if able" on an Aura that gives nothing else
            // (Bloodshed Fever, Skin Invasion): the polarity reader aims it at an opponent's creature,
            // which then runs into our blockers every turn — the lasting form of the one-shot
            // [MarkMustAttackEffect]. Beside a gift (Furor of the Bitten's +2/+2) it is the gift's price.
            if (static is MustAttack && static.filter.scope == Scope.AttachedTo && script.isAura) {
                if (script.staticAbilities.none { TargetPolarityAnalyzer.staticPolarity(it) == TargetPolarity.BENEFICIAL }) {
                    tags += IntentTag.FORCED_ATTACK
                }
                continue
            }
            // "Enchanted creature gets +2/+2 and can't block" (Maniacal Rage, Undying Rage; Copper
            // Carapace's equipped creature): beside a
            // power boost the lost blocks are the pump's price, as the polarity reader prices them
            // ([TargetPolarityAnalyzer.pumpsHostPower]) — never a Pacifism the Aura is for.
            if (static is CantBlock && static.filter.scope == Scope.AttachedTo &&
                TargetPolarityAnalyzer.pumpsHostPower(script.staticAbilities)
            ) continue
            tags += tagsOf(static)
            val bonus = anthemBonusOf(static)
            if (bonus > anthemBonus) {
                anthemBonus = bonus
                anthemFilter = (static as ModifyStats).filter
            }
        }

        for (script in scripts) for (replacement in script.replacementEffects) {
            tags += standingReplacementTags(replacement)
            // "Prevent all damage that would be dealt by enchanted creature" (Defang): the host
            // stays on the battlefield and deals nothing — a Pacifism the polarity reader already
            // aims at an opponent's creature ([TargetPolarityAnalyzer.hostDamagePrevention]).
            if (script.isAura && TargetPolarityAnalyzer.hostDamagePrevention(replacement)) tags += IntentTag.NEUTRALIZE
            // "… deals double that damage to enchanted player instead" (Curse of Bloodletting): the
            // Curse sits on an opponent, so every source's damage to them is amplified.
            if (script.isAura && DamageAmplifiers.cursesHost(replacement)) tags += IntentTag.DAMAGE_AMPLIFIER
            // "If a card would be put into enchanted player's graveyard from anywhere, instead …"
            // (Wheel of Sun and Moon): the enchanted opponent's graveyard stays empty.
            if (script.isAura && TargetPolarityAnalyzer.hostGraveyardDenial(replacement)) tags += IntentTag.GRAVEYARD_HATE
        }
        // Printed exalted is a standing trigger for the team, not part of the card's own body: it
        // pumps whichever creature attacks alone, and it does so from a land or an enchantment too
        // (Cathedral of War, Angelic Benediction).
        if (Keyword.EXALTED in card.keywords) tags += IntentTag.COMBAT_ENHANCEMENT
        // Printed bushido grows its holder in every fight it is in, so nobody blocks or attacks into it.
        if (Keyword.BUSHIDO in card.keywords) tags += IntentTag.COMBAT_ENHANCEMENT

        val activated = scripts.flatMap { it.activatedAbilities }
        if (activated.any { it.isManaAbility }) tags += IntentTag.RAMP
        if (card.typeLine.isCreature && activated.any(::untapsItself)) tags += IntentTag.COMBAT_ENHANCEMENT
        // "Sacrifice a creature: Add {R}" (Thermopod, Ashnod's Altar) is as much an outlet as one that isn't mana.
        if (activated.any { sacrificesOthers(it.cost) }) {
            tags += IntentTag.SACRIFICE_OUTLET
        }
        // An Aura/Equipment whose whole point is the creature it sits on is a pump, not an anthem —
        // when it raises it: Dead Weight's -2/-2 is removal ([tagsOf]).
        if (scripts.any { it.isAura && it.staticAbilities.any { static -> static is ModifyStats && (static.powerBonus > 0 || static.toughnessBonus > 0) } }) {
            tags += IntentTag.PUMP
        }
        // "Enchanted artifact is a creature with base power and toughness 5/5" (Ensoul Artifact,
        // Mightstone's Animation): the Aura's point is the body it raises on our permanent — a pump
        // of the host, as the polarity reader already aims it ([TargetPolarityAnalyzer.animatesHost]).
        if (scripts.any { it.isAura && TargetPolarityAnalyzer.animatesHost(it.staticAbilities) }) tags += IntentTag.PUMP
        // "All lands are Islands in addition to their other types" beside the card's own islandwalk
        // (Stormtide Leviathan): every defending player now controls an Island, so the landwalk it
        // carries makes it unblockable — evasion the printed keyword alone wouldn't promise.
        if (scripts.any { script -> script.staticAbilities.any { grantsOwnLandwalkLand(it, card.keywords) } }) {
            tags += IntentTag.EVASION_GRANT
        }
        // "Enchanted permanent doesn't untap during its controller's untap step" (Ice Over, Dehydration):
        // the standing form of the one-shot lock [GrantKeywordEffect] reads — the tapper's payoff on
        // what the Aura enchants. On an Equipment (Vulshok Gauntlets) or the creature itself it is a price.
        if (scripts.any { it.isAura && it.staticAbilities.any(::locksEnchantedTapped) }) tags += IntentTag.TAPPER

        // A combat trick is an instant pump that *expires*. A "+1/+1 counter at instant speed" is
        // a permanent investment you can make whenever you like, and holding it for combat is not
        // the same decision — so it stays PUMP and never reaches [HoldPolicy]'s no-window verdict.
        // A protective keyword that wears off at cleanup (Withstand Death's indestructible) is the
        // same trick without the stats: spent on a fight or on removal on the stack, or wasted.
        val speed = speedOf(card, scripts, tags)
        if (speed == Speed.INSTANT && expiringPump) tags += IntentTag.COMBAT_TRICK

        val repeatable = repeatableOf(card, scripts)
        val arrivalTags = arrivalTagsOf(card, scripts, tags)
        val intent = CardIntent(
            tags = tags,
            speed = speed,
            removalReach = removalReach?.toughness,
            removalReachIsDamage = removalReach?.isDamage == true,
            cardsDrawn = cardsDrawn,
            affectsOpponent = tags.any { it in OPPONENT_FACING },
            repeatable = repeatable,
            staticPriorValue = CardIntent.UNKNOWN.staticPriorValue,
            anthemBonus = anthemBonus,
            anthemFilter = anthemFilter,
            pumpToughness = pumpToughness,
            setToughness = setToughness,
            entersTapped = scripts.any(::alwaysEntersTapped),
            flashPermanent = card.typeLine.isPermanent && Keyword.FLASH in card.keywords,
            hasHaste = Keyword.HASTE in card.keywords,
            targetsOnlyOurPermanents = targetsOnlyOurPermanents(scripts),
            protectionOnlyFromBlink = (roots.any { EffectWalker.blinkMoves(it).isNotEmpty() } ||
                leaves.any { it === DELAYED_BLINK || it === OWN_STASH || it === OWN_BOUNCE }) &&
                leaves.none { it !== DELAYED_BLINK && it !== OWN_STASH && it !== OWN_BOUNCE && IntentTag.PROTECTION in tagsOf(it) } &&
                scripts.flatMap { it.staticAbilities }.none { IntentTag.PROTECTION in tagsOf(it) },
            combatEnhancementOnlyFromUntap = leaves.any(::untapsOurCreatures) &&
                leaves.none { !untapsOurCreatures(it) && IntentTag.COMBAT_ENHANCEMENT in tagsOf(it) } &&
                scripts.flatMap { it.staticAbilities }.none { IntentTag.COMBAT_ENHANCEMENT in tagsOf(it) },
            expiringGroupPump = expiringGroupPump,
            selectsIntoHand = (gathersLibraryTop || wishFilters.isNotEmpty()) && movesToHand,
            wishFilters = if (movesToHand) wishFilters else emptyList(),
            arrivalTags = arrivalTags.takeIf { it != tags },
            grantsInstantSpeedLoyalty = leaves.any { it is GrantLoyaltyActivationPermissionEffect && it.instantSpeed },
            counterTax = counterTaxOf(leaves),
            cashableTags = activated.filterNot { it.isManaAbility }.flatMapTo(HashSet()) {
                val cashed = effectTags(it.effect, it.targetRequirements, ownPile, pileCast)
                if (isRummage(it)) asRummage(cashed) else cashed
            } +
                // A Saga chapter still to come is a one-shot payoff waiting on the board too — paid
                // out by the next lore counter rather than an activation. [analyzeSagaInPlay] has
                // already dropped the chapters that have triggered.
                scripts.flatMap { it.sagaChapters }.flatMapTo(HashSet()) {
                    effectTags(it.effect, EffectWalker.chapterTargets(it), ownPile)
                },
            repeatableTags = repeatableTagsOf(card, scripts, ownPile, pileCast),
            spentTags = spentTagsOf(card, scripts, ownPile, pileCast),
        )
        return intent.copy(staticPriorValue = priorValueOf(card, intent, scripts))
    }

    /**
     * [CardIntent.counterTax]: the generic mana every counter among [leaves] asks for, when each one
     * is a fixed "unless its controller pays {N}". Null when there is no counter, or when any of
     * them is a hard counter or a dynamic tax — a card this cannot read whole is not a tax counter.
     */
    private fun counterTaxOf(leaves: List<Effect>): Int? {
        val counters = leaves.filterIsInstance<CounterEffect>()
        if (counters.isEmpty()) return null
        val taxes = counters.map { (it.condition as? CounterCondition.UnlessPaysMana)?.cost?.cmc ?: return null }
        return taxes.max()
    }

    /**
     * [CardIntent.arrivalTags]: [tags] less whatever only a later event of the permanent's own can
     * cash in.
     *
     * Built by subtraction rather than by re-deriving the set: the tags the deferred slots add are
     * taken away only when no slot that can fire this turn adds them too, so a card that draws on
     * entering *and* on attacking keeps [IntentTag.DRAW]. Everything that is not a deferred slot —
     * static abilities, ETBs, "whenever you cast" triggers, activations with no tap symbol — is
     * left exactly as [tags] read it.
     */
    private fun arrivalTagsOf(card: CardDefinition, scripts: List<CardScript>, tags: Set<IntentTag>): Set<IntentTag> {
        if (!card.typeLine.isPermanent) return tags
        // A creature without haste cannot pay a tap or untap cost on the turn it arrives (CR 302.6).
        val sick = card.typeLine.isCreature && Keyword.HASTE !in card.keywords
        val deferred = mutableListOf<Pair<Effect, List<TargetRequirement>>>()
        val immediate = mutableListOf<Pair<Effect, List<TargetRequirement>>>()
        for (script in scripts) {
            script.spellEffect?.let { immediate += it to script.targetRequirements }
            immediate += script.stateTriggeredAbilities.map { it.effect to it.targetRequirements }
            immediate += script.replacementEffects.filterIsInstance<OnEnterRun>().map { it.effect to emptyList() }
            for (trigger in script.triggeredAbilities) {
                val slot = trigger.effect to trigger.allTargetRequirements
                if (waitsForALaterEventOfItsOwn(trigger)) deferred += slot else immediate += slot
            }
            for (ability in script.activatedAbilities.filterNot { it.isManaAbility }) {
                val slot = ability.effect to ability.targetRequirements
                if (sick && tapsOrUntapsItself(ability.cost)) deferred += slot else immediate += slot
            }
            // Chapter I triggers as the Saga enters; every later chapter waits for a later turn's
            // lore counter (CR 714.3b).
            for (chapter in script.sagaChapters) {
                val slot = chapter.effect to EffectWalker.chapterTargets(chapter)
                if (chapter.chapter > 1) deferred += slot else immediate += slot
            }
        }
        // A mana ability is [IntentTag.RAMP] — and a summoning-sick dork's taps for nothing yet.
        val manaAbilities = scripts.flatMap { it.activatedAbilities }.filter { it.isManaAbility }
        val sickRamp = sick && manaAbilities.isNotEmpty() && manaAbilities.all { tapsOrUntapsItself(it.cost) }
        if (deferred.isEmpty() && !sickRamp) return tags
        val ownPile = stashesOwnCards(scripts)
        val pileCast = pileCastTags(scripts)
        fun tagsOfRoots(roots: List<Pair<Effect, List<TargetRequirement>>>) =
            roots.flatMapTo(HashSet()) { (effect, requirements) -> effectTags(effect, requirements, ownPile, pileCast) }
        val later = tagsOfRoots(deferred) + if (sickRamp) setOf(IntentTag.RAMP) else emptySet()
        val onlyLater = later - tagsOfRoots(immediate) -
            scripts.flatMap { it.staticAbilities }.flatMapTo(HashSet()) { tagsOf(it) }
        return tags - onlyLater
    }

    /** [EffectWalker.leaves] that also opens `for each` bodies, where a group attach sits. */
    private fun leavesWithForEach(effect: Effect): List<Effect> =
        EffectWalker.leaves(effect).flatMap { if (it is ForEachEffect) leavesWithForEach(it.body) else listOf(it) }

    private fun attachesOthers(leaves: List<Effect>): Boolean =
        leaves.any { it is AttachTargetEquipmentToCreatureEffect && it.equipmentTarget != EffectTarget.Self }

    /**
     * Whether [effect] attaches permanents gathered off the battlefield, and every one it gathers
     * is an Aura — Bruna, Light of Alabaster's "attach to it any number of Auras on the
     * battlefield". The attach leaf is the one free equips use, so without this the card would read
     * as an Equipment mover asking for the deck's Equipment; its fuel is Auras.
     *
     * So does one whose every moved object is a declared target only an Aura can fill — Aura
     * Finesse's "attach target Aura you control to target creature": the kind moved is the target
     * filter's, read off [targets], not the leaf's name.
     */
    internal fun attachesOnlyAuras(effect: Effect, targets: List<TargetRequirement> = emptyList()): Boolean {
        val leaves = leavesWithForEach(effect)
        if (!attachesOthers(leaves)) return false
        val moved = leaves.filterIsInstance<AttachTargetEquipmentToCreatureEffect>()
            .filter { it.equipmentTarget != EffectTarget.Self }
        if (moved.all { slotOf(it.equipmentTarget, targets)?.let(::namesOnlyAuras) == true }) return true
        val gathered = leaves.filterIsInstance<GatherCardsEffect>()
            .mapNotNull { (it.source as? CardSource.BattlefieldMatching)?.filter }
        return gathered.isNotEmpty() && gathered.all { filter ->
            filter.cardPredicates.any { it is CardPredicate.HasSubtype && it.subtype == Subtype.AURA }
        }
    }

    /**
     * What a standing replacement effect — printed on a permanent, or held by an emblem — is for:
     * damage amplified ([DamageAmplifiers]); a damage-prevention shield over us and our permanents
     * (Protection of the Hekma, Gideon's Intervention, Ajani Steadfast's emblem — [DamageShields])
     * or a second life for us ("if you would lose the game, instead …", Exquisite Archangel —
     * [LossShields]), both protection the way a protective static is; a discarded card that becomes
     * our next draw (Library of Leng — [DiscardShields]); and "your opponents can't gain life" /
     * "if an opponent would gain life, that player loses that much life instead" (Archfiend of
     * Despair, Tainted Remedy — [LifeGainLocks]), whose replacement is read like any effect; and
     * "damage can't be prevented" (Leyline of Punishment — [PreventionLocks]).
     */
    private fun standingReplacementTags(replacement: ReplacementEffect): Set<IntentTag> = buildSet {
        if (DamageAmplifiers.reads(replacement)) add(IntentTag.DAMAGE_AMPLIFIER)
        // "If a source would deal damage to a permanent or player, it deals double that damage …
        // instead" (Furnace of Rath, Dictate of the Twin Gods): every player's damage grows alike.
        if (DamageAmplifiers.symmetric(replacement)) add(IntentTag.SYMMETRIC_RULE)
        addAll(entryTaxTags(replacement))
        if (growsAllEntrants(replacement)) add(IntentTag.ANTHEM)
        if (DamageShields.reads(replacement) || LossShields.reads(replacement)) add(IntentTag.PROTECTION)
        if (DiscardShields.reads(replacement)) add(IntentTag.DISCARD_SHIELD)
        if (PreventionLocks.reads(replacement)) add(IntentTag.PREVENTION_LOCK)
        // "If you would draw a card, draw two cards instead" (Thought Reflection, Vnwxt): every
        // draw of ours becomes more cards — a standing draw engine.
        if (replacement is ReplaceDrawWith && (replacement.appliesTo as? EventPattern.DrawEvent)?.player == Player.You &&
            EffectWalker.leaves(replacement.replacementEffect).any { (drawsOf(it) ?: 0) > 1 }
        ) add(IntentTag.DRAW)
        if (LifeGainLocks.reads(replacement)) {
            add(IntentTag.LIFEGAIN_LOCK)
            if (replacement is ReplaceLifeGainWith) EffectWalker.leaves(replacement.replacementEffect).forEach { addAll(tagsOf(it)) }
        }
    }

    /**
     * A standing "… enter the battlefield tapped" over other permanents ([PermanentsEnterTapped]).
     * Over every player's (Root Maze's "artifacts and lands enter tapped") it slows its controller
     * as much as the opponent — [IntentTag.SYMMETRIC_RULE]. Over the opponents' lands alone (Kismet,
     * Loxodon Gatekeeper) their mana arrives a turn late — [IntentTag.MANA_DENIAL]. One that puts
     * permanents onto the battlefield tapped and attacking is a token rider, not a tax.
     */
    private fun entryTaxTags(replacement: ReplacementEffect): Set<IntentTag> {
        if (replacement !is PermanentsEnterTapped || replacement.attackDefender != null) return emptySet()
        val event = replacement.appliesTo as? EventPattern.ZoneChangeEvent ?: return emptySet()
        if (event.to != Zone.BATTLEFIELD) return emptySet()
        return when (event.filter.controllerPredicate) {
            null -> setOf(IntentTag.SYMMETRIC_RULE)
            ControllerPredicate.ControlledByOpponent, ControllerPredicate.Not(ControllerPredicate.ControlledByYou) ->
                if (CardPredicate.IsLand in event.filter.cardPredicates) setOf(IntentTag.MANA_DENIAL) else emptySet()
            else -> emptySet()
        }
    }

    /**
     * The rider of a zone-change replacement that watches other objects — "if a nontoken creature
     * an opponent controls would die, instead exile that card and create a 2/2 black Zombie"
     * (Kalitas, Traitor of Ghet), "… and you gain 2 life" (The Darkness Crystal). It happens each
     * time a matching object moves, so it is read like a triggered ability's effect: the Zombie is
     * token making, the life is life gain. A self-only replacement's rider (Ugin's Nexus, Darigaaz)
     * is the card's own leave-play consolation and stays out.
     */
    private fun repeatingRiderOf(replacement: ReplacementEffect): Effect? =
        (replacement as? RedirectZoneChangeWith)?.takeUnless { it.selfOnly }?.additionalEffect

    /**
     * A trigger bound to the permanent itself whose event is the permanent fighting or leaving —
     * attacking, blocking, being blocked or unblocked, dealing damage, or leaving the battlefield.
     * None of those can happen to a no-haste body before the opponent's turn, and the ones that
     * can (blocking, dying in a block) happen *in* the ambush rather than before it.
     */
    private fun waitsForALaterEventOfItsOwn(trigger: TriggeredAbility): Boolean {
        if (trigger.binding != TriggerBinding.SELF) return false
        return when (val pattern = trigger.trigger) {
            is EventPattern.AttackEvent, is EventPattern.BlockEvent, is EventPattern.BecomesBlockedEvent,
            is EventPattern.BecomesUnblockedEvent, is EventPattern.BlocksOrBecomesBlockedByEvent,
            is EventPattern.DealsDamageEvent -> true
            is EventPattern.ZoneChangeEvent -> pattern.from == Zone.BATTLEFIELD
            else -> false
        }
    }

    private fun tapsOrUntapsItself(cost: AbilityCost): Boolean = when (cost) {
        AbilityCost.Tap, AbilityCost.Untap -> true
        is AbilityCost.Composite -> cost.costs.any { tapsOrUntapsItself(it) }
        else -> false
    }

    /**
     * The leaves this analyzer reads: [EffectWalker.payoffLeaves] — every "if you do" gate opened
     * onto its payoff — with a reflexive trigger ("you may sacrifice a creature. When you do, …")
     * read as the effect it fires. The action before "when you do" is the price, like a gate's.
     *
     * The reflexive payoff is read here and not in [EffectWalker.payoffLeaves] because its targets
     * are chosen when it triggers, against its own requirements: a polarity reader matching its
     * `ContextTarget(0)` against the outer ability's slots would read the wrong target.
     *
     * A delayed trigger is read the same way, as the effect it fires ([EffectWalker.firedLeaves]):
     * "draw a card at the beginning of the next upkeep" is a draw and "destroy that creature at end
     * of combat" is removal, only later. Its price — "sacrifice it at the beginning of the next end
     * step" — is left out, as a gate's cost is.
     */
    private fun readingLeaves(effect: Effect, requirements: List<TargetRequirement> = emptyList()): List<Effect> {
        storedGroupPump(effect)?.let { return listOf(it) }
        if (delayedGroupBlink(effect)) return listOf(DELAYED_BLINK)
        val leaves = EffectWalker.payoffLeaves(effect).map(EffectWalker::targetGroupMember)
        // "Exile target creature you control. Return it at the beginning of the next end step"
        // (Liberate, Niko): a blink of ours too, only slower — [DELAYED_BLINK], not removal. Aimed at
        // anyone's creature (Galepowder Mage, Otherworldly Journey, Long Road Home) it still takes a
        // blocker away for the turn — [TEMPORARY_EXILE], removal that comes back, never the exile
        // for good [IntentTag.EXILE_REMOVAL] claims — and, where our own creatures can fill the slot,
        // it is the same slow blink of ours: saving one is what the card is mostly cast for.
        val (ownPairs, otherPairs) = EffectWalker.delayedBlinks(leaves).chunked(2)
            .partition { (exile, _) ->
                // "Exile this permanent and return it …" (Frenetic Sliver, Ætherling) saves the source itself.
                (exile as MoveToZoneEffect).target == EffectTarget.Self ||
                    TargetPolarityAnalyzer.targetsOwnSide(exile.target, requirements)
            }
        val tempoPairs = otherPairs.filter { (exile, _) -> slotOf((exile as MoveToZoneEffect).target, requirements) != null }
        val delayed = ownPairs.flatten()
        val tempo = tempoPairs.flatten()
        val blinksOurs = delayed.isNotEmpty() || tempoPairs.any { (exile, _) ->
            TargetPolarityAnalyzer.ownSideCanFill((exile as MoveToZoneEffect).target, requirements)
        }
        val blinks = EffectWalker.blinkMoves(effect) + delayed + tempo
        val payoff = leaves.filterNot { leaf -> blinks.any { it === leaf } }
        // "Exile up to five target creature cards from graveyards … put the pile of your choice onto
        // the battlefield under your control" (Boneyard Parley): graveyard cards brought back onto
        // our side, a reanimation whoever owned them — read as the single-card return it adds up to.
        val reanimates = reanimatesChosenGraveyardTargets(effect, requirements)
        val stored by lazy { storedAmounts(effect) }
        return (if (blinksOurs) listOf(DELAYED_BLINK) else emptyList()) +
            (if (tempo.isEmpty()) emptyList() else listOf(TEMPORARY_EXILE)) +
            (if (reanimates) listOf(REANIMATE_FROM_A_GRAVEYARD) else emptyList()) +
            // Hour of Eternity's exile-and-copy pipeline: the single-card exile to use, below.
            (if (exilesChosenGraveyardTargetsToUse(effect, requirements)) listOf(RECAST_FROM_OUR_GRAVEYARD) else emptyList()) +
            (if (exiledCardHitsSource(effect, requirements)) listOf(GRAVEYARD_HATE_LEAF) else emptyList()) +
            // Wildest Dreams' "return X target cards from your graveyard to your hand" pipeline.
            (if (returnsChosenGraveyardTargetsToHand(effect, requirements)) listOf(RECAST_FROM_OUR_GRAVEYARD) else emptyList()) +
            (if (recyclesChosenGraveyardTargets(effect, requirements)) {
                val owner = TargetPolarityAnalyzer.objectFilter(requirements.single())?.baseFilter?.controllerPredicate
                listOf(if (owner == ControllerPredicate.OwnedByOpponent) GRAVEYARD_HATE_LEAF else RECYCLE_INTO_LIBRARY)
            } else emptyList()) +
            // Harness the Storm's "you may cast target card … from your graveyard (you still pay its costs)".
            (if (castsChosenGraveyardTargetsPaying(effect, requirements)) listOf(RECAST_FROM_OUR_GRAVEYARD) else emptyList()) +
            payoff.flatMap { leaf ->
            when (leaf) {
                is ReflexiveTriggerEffect -> readingLeaves(leaf.reflexiveEffect, leaf.reflexiveTargetRequirements)
                // A suspended battlefield target can return when the counters run out. The
                // conditional exile is the gate's action and is absent from payoffLeaves.
                is GrantSuspendEffect -> {
                    val slot = slotOf(leaf.target, requirements)
                    if (slot != null && TargetPolarityAnalyzer.objectFilter(slot)?.zone == Zone.BATTLEFIELD &&
                        !TargetPolarityAnalyzer.isOwnSide(slot)
                    ) listOf(TEMPORARY_EXILE) else listOf(leaf)
                }
                is CreateDelayedTriggerEffect -> EffectWalker.firedLeaves(leaf, payoff).flatMap { readingLeaves(it) }
                // Damage to a slot only a player fills ("target player", "target opponent": Lava
                // Spike, Risk Factor) is a clock on that player, not an answer to a permanent.
                is DealDamageEffect -> when {
                    TargetPolarityAnalyzer.targetsOwnSide(leaf.target, requirements) -> emptyList()
                    slotOf(leaf.target, requirements) is TargetOpponent ->
                        listOf(leaf.copy(target = EffectTarget.PlayerRef(Player.TargetOpponent)))
                    slotOf(leaf.target, requirements) is TargetPlayer ->
                        listOf(leaf.copy(target = EffectTarget.PlayerRef(Player.TargetPlayer)))
                    // "Target player or planeswalker" (Skullcrack, Unstable Footing's kicker): a clock on
                    // the player. It can't touch a creature, so it is never read as creature removal.
                    slotOf(leaf.target, requirements) is TargetPlayerOrPlaneswalker ->
                        listOf(leaf.copy(target = EffectTarget.PlayerRef(Player.TargetPlayer)))
                    else -> listOf(leaf)
                }
                // "Put two -1/-1 counters on target creature you control" (Defiant Greatmaw, Exemplar
                // of Strength): a drawback paid on our own board, like damage to our own creature —
                // no answer to anything. Aimed anywhere else it is the removal [tagsOf] reads.
                is AddCountersEffect -> if (harmsOwnTarget(leaf.counterType, leaf.target, requirements)) emptyList()
                    else listOf(leaf)
                is AddDynamicCountersEffect -> if (harmsOwnTarget(leaf.counterType, leaf.target, requirements)) emptyList()
                    else listOf(leaf)
                is AddCountersWithLimitEffect -> if (harmsOwnTarget(leaf.counterType, leaf.target, requirements)) emptyList()
                    else listOf(leaf)
                // Taking a +1/+1 counter off our own creature is the same price; off an opponent's
                // (Bloodcrazed Hoplite) it is the shrink [tagsOf] reads as removal.
                is RemoveCountersEffect -> if (losesOwnBenefit(leaf.counterType, leaf.target, requirements)) emptyList()
                    else listOf(leaf)
                is RemoveAllCountersOfTypeEffect -> if (losesOwnBenefit(leaf.counterType, leaf.target, requirements)) emptyList()
                    else listOf(leaf)
                // An attack requirement on a creature we must supply restricts our own attacks.
                is GoadEffect -> if (TargetPolarityAnalyzer.targetsOwnSide(leaf.target, requirements)) {
                    listOf(leaf.copy(target = EffectTarget.Self))
                } else listOf(leaf)
                // "Create a Cursed Role token attached to target creature you control" (Spiteful
                // Hexmage): the same price paid on our own board. On anyone's creature it is the
                // answer [auraTokenTags] reads.
                is CreateAuraTokenEffect -> if (auraTokenHarmsOwnTarget(leaf, requirements)) emptyList()
                    else listOf(leaf)
                // "Can't attack", "can't block" and detain's granted activation lock bench an
                // opposing permanent — the tapper and evasion payoffs [tagsOf] reads. On our own
                // creature they are a price: a slot kept to our side, a creature this pipeline just
                // returned to our battlefield (Extraction Specialist), or one this ability steals
                // (Opportunistic Dragon, Possession Engine) is not a blocker taken from them.
                is CantAttackEffect -> if (benchesOwnPermanent(leaf.target, requirements, payoff)) emptyList() else listOf(leaf)
                is CantBlockEffect -> if (benchesOwnPermanent(leaf.target, requirements, payoff)) emptyList() else listOf(leaf)
                // A death trigger granted to an opponent's creature pays each of *their* opponents.
                // The source's controller is among those players only when the slot proves the side.
                is GrantTriggeredAbilityEffect -> {
                    val filter = slotOf(leaf.target, requirements)?.let(TargetPolarityAnalyzer::objectFilter)
                    if (filter != null && filter.alternatives.isEmpty() && opponentsOnly(filter.baseFilter.controllerPredicate)) {
                        listOf(leaf) + deathRewardsOpponents(leaf.ability)
                    } else listOf(leaf)
                }
                is GrantStaticAbilityEffect ->
                    if (leaf.ability is PreventActivatedAbilities && benchesOwnPermanent(leaf.target, requirements, payoff)) emptyList()
                    else listOf(leaf)
                // Pulling our own attacker out of combat (Reconnaissance) saves it — no answer to
                // anything; [tagsOf] reads the move off any other creature as one.
                is RemoveFromCombatEffect -> if (TargetPolarityAnalyzer.targetsOwnSide(leaf.target, requirements)) emptyList()
                    else listOf(leaf)
                // "Target creature you control … loses all abilities, and gains flying" (Dance of the
                // Skywise): a trade our own creature makes for a bigger body, not a creature shut off.
                is RemoveAllAbilitiesEffect -> if (TargetPolarityAnalyzer.targetsOwnSide(leaf.target, requirements)) emptyList()
                    else listOf(leaf)
                // "After that turn, that player takes an extra turn" aimed at a target opponent
                // (Emrakul, the Promised End) is the price of the hijack, not a turn of ours.
                is TakeExtraTurnEffect -> if (namesAnOpponentSlot(leaf.target, requirements)) emptyList()
                    else listOf(leaf)
                is MoveToZoneEffect -> when (graveyardMoveOf(leaf, requirements)) {
                    // Exiled from any graveyard to be used — a token copy (The Scarab God, Abyssal
                    // Harvester), a copy of it (Dimir Doppelganger), a cast (Reenact the Crime): the
                    // card is ours to use again, a recursion whoever owned it.
                    GraveyardMove.HATE -> if (usesTheExiledCard(payoff)) listOf(RECAST_FROM_OUR_GRAVEYARD)
                        else listOf(GRAVEYARD_HATE_LEAF)
                    // Exiled from our own graveyard to be cast from exile (Daring Waverider, The
                    // Dawning Archaic, Seifer Almasy): a spell of ours again — recursion. Otherwise
                    // it is the price or the fuel of what follows (Patchwork Crawler's abilities,
                    // Trove Warden's stored pile), not an answer to anything.
                    GraveyardMove.OWN_EXILE ->
                        if (usesTheExiledCard(payoff)) listOf(RECAST_FROM_OUR_GRAVEYARD) else emptyList()
                    // "{2}, {T}: Exile target creature you control" linked to this permanent
                    // (Endless Sands, Safe Haven): a stash of our own creature to bring back later,
                    // not removal — [OWN_STASH].
                    null -> when {
                        isOwnStash(leaf, requirements) -> listOf(OWN_STASH)
                        // "{U}, {T}: Return target permanent you control to its owner's hand"
                        // (Vedalken Mastermind, Tolarian Sentinel): our own permanent pulled out of
                        // harm's way, or re-bought — [OWN_BOUNCE], never removal.
                        bouncesOurOwnPermanent(leaf, requirements) -> listOf(OWN_BOUNCE)
                        // "Exile target creature or planeswalker you control. Reveal cards until …"
                        // (Identity Echo): a permanent of ours taken off the battlefield is the price
                        // or fuel of what follows, never an answer to the opponent's board.
                        // Returned straight away ("… then return it to the battlefield under your
                        // control", Cloudshift, Thassa) it is a blink of ours: it saves the creature.
                        removesOurOwnPermanent(leaf, requirements) ->
                            if (returnedStraightAway(effect, leaf)) listOf(DELAYED_BLINK) else emptyList()
                        else -> listOf(withSourceZone(leaf, requirements))
                    }
                }
                // "Untap target land" / "untap two target lands" (Arbor Elf, Hope Tender): see [untapsATargetLand].
                // Only when the untap is the ability's whole payoff: beside another step on the same
                // land (Wakeroot Elemental's "untap target land you control. It becomes a 5/5
                // Elemental"), the untap sets that step up, and reading it as ramp would hide it.
                // "End the turn" beside another payoff — Hurkyl's Final Meditation's mass bounce,
                // Ultima's wrath — is how that payoff is delivered, not what the card is for: read the
                // card by the payoff, so it keeps its own window. Alone, or beside only the delayed
                // trigger it schedules (Glorious End), it is the card — see [tagsOf].
                // "End the combat phase" (Mandate of Peace) is a fog whatever stands beside it.
                is EndTurnOrPhaseEffect -> if (leaf.scope != EndingScope.COMBAT_PHASE && payoff.any { it !is EndTurnOrPhaseEffect && it !is CreateDelayedTriggerEffect }) emptyList() else listOf(leaf)
                is TapUntapEffect -> if (payoff.size == 1 && untapsATargetLand(leaf, requirements)) listOf(UNTAP_OUR_LANDS) else listOf(leaf)
                // "Untap up to two target creatures and up to two target lands" (Nissa, Genesis Mage):
                // the pipeline gathers every chosen target and untaps the lot. With a land slot among
                // them it is "untap target land" again — the lands tap for mana once more — and the
                // creature slots ride along; the untap is still the ability's whole payoff.
                is TapUntapCollectionEffect ->
                    if (!leaf.tap && payoff.filterIsInstance<GatherCardsEffect>().any { gather ->
                        val lands = gather.source as? CardSource.BattlefieldMatching
                        gather.storeAs == leaf.collectionName && lands?.group?.baseFilter == GameObjectFilter.BasicLand &&
                            (lands.player == Player.TargetPlayer || lands.player is Player.BoundVariable)
                    }) listOf(UNTAP_OUR_LANDS)
                    // Land selection on resolution refunds mana just like a targeted land untap.
                    else if (!leaf.tap && leaf.collectionName in closedCollections(payoff) {
                            it is CardSource.BattlefieldMatching && it.group.baseFilter == GameObjectFilter.Land &&
                                (it.player == Player.Each || it.player == Player.You || it.player == Player.Any)
                        }
                    ) listOf(UNTAP_OUR_LANDS)
                    else if (!leaf.tap && leaf.collectionName in TargetPolarityAnalyzer.allChosenTargets(effect) &&
                        payoff.count { it !is GatherCardsEffect } == 1 && requirements.any(::isUntappableLandSlot)
                    ) listOf(UNTAP_OUR_LANDS) else listOf(leaf)
                is ForEachEffect -> when {
                    // "If the card a player revealed has the name they chose, that player puts it
                    // into their hand" (Conundrum Sphinx): a for-each over cards revealed off a
                    // library top, moving each one on — the dig [digTags] reads, never the bounce an
                    // unplaced move of `IterationEntity` to hand reads as on the battlefield.
                    leaf.space is IterationSpace.Collection &&
                        EffectWalker.payoffLeaves(leaf.body).let { moves ->
                            moves.all { it is MoveToZoneEffect && it.target == EffectTarget.IterationEntity &&
                                (it.destination == Zone.HAND || it.destination == Zone.LIBRARY) } &&
                                moves.any { it is MoveToZoneEffect && it.destination == Zone.HAND }
                        } &&
                        (leaf.space as IterationSpace.Collection).collection in collectionsFromTop(leaves) { true } ->
                        emptyList()
                    // "Target player shuffles up to three target cards from their graveyard into
                    // their library" (Memory's Journey, Loaming Shaman): our own graveyard recycled
                    // or theirs emptied, as the player slot is named — recursion or graveyard hate,
                    // never the tuck an unplaced move to library reads as on the battlefield.
                    leaf.space is IterationSpace.TargetsOf &&
                        requirements.indexOfFirst { it.id == (leaf.space as IterationSpace.TargetsOf).group }
                            .let { it >= 0 && TargetPolarityAnalyzer.recycledGraveyardOfTargetPlayer(leaf.body, requirements, it) != null } ->
                        listOf(GRAVEYARD_HATE_LEAF, RECYCLE_INTO_LIBRARY)
                    payoff.size == 1 && leaf.space == IterationSpace.Targets &&
                        EffectWalker.payoffLeaves(leaf.body).let { body ->
                            body.size == 1 && body.all { it is TapUntapEffect && untapsATargetLand(it, requirements, eachTarget = true) }
                        } -> listOf(UNTAP_OUR_LANDS)
                    // "Return two target Pirate cards from your graveyard to your hand" (March of the
                    // Drowned) runs its body once per target, each seeing it as `ContextTarget(0)`.
                    // With one declared slot that is every pick of that slot, so the body reads
                    // against it — a return out of our graveyard is the recursion it is, not the
                    // bounce an unplaced move to hand reads as. (TargetPolarityAnalyzer does the same.)
                    leaf.space == IterationSpace.Targets && requirements.size == 1 &&
                        EffectWalker.payoffLeaves(leaf.body).all { it is MoveToZoneEffect } ->
                        readingLeaves(leaf.body, requirements)
                    // The same return spelled `Effects.ForEachTargetOf` (Ghoulcaller's Chant, Inscription
                    // of Insight) visits one declaration's picks as `IterationEntity`: read each move
                    // against that declaration's slot, so a card out of our graveyard is recursion.
                    iteratedSlot(leaf, requirements) >= 0 &&
                        EffectWalker.payoffLeaves(leaf.body).all { it is MoveToZoneEffect && it.target == EffectTarget.IterationEntity } -> {
                        val slot = iteratedSlot(leaf, requirements)
                        EffectWalker.payoffLeaves(leaf.body).flatMap {
                            readingLeaves((it as MoveToZoneEffect).copy(target = EffectTarget.ContextTarget(slot)), requirements)
                        }
                    }
                    // "Exile any number of target creatures. For each creature exiled this way, its
                    // controller creates a 4/4 Sphinx" (Hour of Need) gathers each target as
                    // `ContextTarget(0)` and exiles it behind an "if you do" gate, to ask what left:
                    // the single-target exile or destroy it amounts to, beside whatever the gate pays
                    // off (the token). [TargetPolarityAnalyzer.pipelineRemovals] reads the same shape.
                    leaf.space == IterationSpace.Targets && requirements.size == 1 &&
                        TargetPolarityAnalyzer.pipelineRemovals(leaf.body, requirements).isNotEmpty() ->
                        TargetPolarityAnalyzer.pipelineRemovals(leaf.body, requirements).flatMap { (slot, move) ->
                            readingLeaves(
                                MoveToZoneEffect(
                                    target = EffectTarget.ContextTarget(slot),
                                    destination = (move.destination as CardDestination.ToZone).zone,
                                    byDestruction = move.moveType == MoveType.Destroy,
                                    fromZone = Zone.BATTLEFIELD,
                                ),
                                requirements,
                            )
                        } + readingLeaves(leaf.body, requirements).filter { it !is GatedEffect }
                    // "One or two target creatures each get +2/+1 until end of turn" (Appeal to
                    // Eirdu, Coordinated Assault's "+1/+0 and gain first strike") runs its pump once
                    // per target, each seeing it as `ContextTarget(0)`: every target gets the same
                    // stats and keywords, so it reads as the pump it is — an expiring one a combat
                    // trick, like the single-target form. "Untap up to two target creatures. They
                    // each get +2/+2" (Synchronized Strike) readies each pumped creature to block or
                    // attack again: a rider on the same trick, not a second payoff.
                    leaf.space == IterationSpace.Targets &&
                        EffectWalker.payoffLeaves(leaf.body).let { body ->
                            body.any { it is ModifyStatsEffect } && body.all {
                                (it is ModifyStatsEffect && it.target == EffectTarget.ContextTarget(0)) ||
                                    (it is GrantKeywordEffect && it.target == EffectTarget.ContextTarget(0)) ||
                                    (it is TapUntapEffect && !it.tap && it.target == EffectTarget.ContextTarget(0))
                            }
                        } -> readingLeaves(leaf.body, requirements)
                    else -> listOf(leaf)
                }
                is GatherCardsEffect -> {
                    val source = leaf.source as? CardSource.TopOfLibrary
                    val slot = when (val player = source?.player) {
                        is Player.BoundVariable -> requirements.firstOrNull { it.id == player.name }
                        is Player.ContextPlayer -> requirements.getOrNull(player.index)
                        Player.TargetPlayer -> requirements.firstOrNull { it is TargetPlayer }
                        else -> null
                    }
                    // A restriction can confine an otherwise generic player target to our own
                    // side. Do not claim an offensive clock without understanding that condition.
                    if (source?.isMill == true && slot is TargetPlayer && slot.restriction != null) {
                        listOf(leaf.copy(source = source.copy(player = Player.You)))
                    } else listOf(leaf)
                }
                // "Destroy another target creature. If a creature is destroyed this way, …" (Noxious
                // Gearhulk) moves the gathered chosen target itself, to track what left: read as the
                // single-target destroy or exile it amounts to, with its own-side checks above.
                // Over several permanent slots of which only one can reach other players'
                // permanents ("choose target nonland permanent you control and up to two target
                // nonland permanents you don't control. Destroy one of them at random", Capricious
                // Efreet), it is the removal aimed at that slot: our own one is the price.
                is MoveCollectionEffect -> {
                    val slots = TargetPolarityAnalyzer.permanentSlots(requirements)
                    val slot = slots.singleOrNull()
                        ?: slots.filterNot { TargetPolarityAnalyzer.isOwnSide(requirements[it]) }.singleOrNull()
                    val zone = (leaf.destination as? CardDestination.ToZone)?.zone
                    // A destroy pipeline may gather a single target to retain its controller or
                    // power for a later payoff (Kaervek's Purge). It still removes that target.
                    if (slots.size > 1 && leaf.moveType == MoveType.Destroy &&
                        leaf.from in TargetPolarityAnalyzer.allChosenTargets(effect) &&
                        slots.none { TargetPolarityAnalyzer.isOwnSide(requirements[it]) }
                    ) return@flatMap slots.map { MoveToZoneEffect(EffectTarget.ContextTarget(it), Zone.GRAVEYARD, byDestruction = true) }
                    // Tracking the exiled permanent's controller for compensation leaves the
                    // exile itself intact. pipelineRemovals excludes blinks and recasts.
                    val removesTrackedTarget = slot != null && (leaf.moveType == MoveType.Destroy || zone == Zone.EXILE) &&
                        TargetPolarityAnalyzer.pipelineRemovals(effect, requirements)
                            .any { (index, move) -> index == slot && move == leaf }
                    if (slot != null && zone != null &&
                        (removesTrackedTarget || TargetPolarityAnalyzer.removesChosenTargets(leaf, effect))
                    ) {
                        readingLeaves(
                            MoveToZoneEffect(
                                target = EffectTarget.ContextTarget(slot),
                                destination = zone,
                                byDestruction = leaf.moveType == MoveType.Destroy,
                                fromZone = Zone.BATTLEFIELD,
                            ),
                            requirements,
                        )
                    } else if (bouncesChosenTargets(leaf, effect, requirements)) {
                        // "Return X target nonland permanents to their owners' hands" (Turbulent
                        // Dreams) moves its targets together: the single-target bounce on each slot.
                        slots.flatMap { bounced ->
                            readingLeaves(
                                MoveToZoneEffect(EffectTarget.ContextTarget(bounced), Zone.HAND, fromZone = Zone.BATTLEFIELD),
                                requirements,
                            )
                        }
                    } else chosenGraveyardExileSlot(leaf, effect, requirements)?.let { graveyardSlot ->
                        // "Exile X target cards from target player's graveyard. For each card exiled
                        // this way, …" (Suffer the Past): the single-card graveyard exile it is.
                        readingLeaves(
                            MoveToZoneEffect(
                                target = EffectTarget.ContextTarget(graveyardSlot),
                                destination = Zone.EXILE,
                                fromZone = Zone.GRAVEYARD,
                            ),
                            requirements,
                        )
                    } ?: listOf(leaf)
                }
                // "You may pay any amount of {E}. The creature gets -1/-1 until end of turn for each
                // {E} paid this way" (Die Young): the stats read through the number the pipeline
                // stored, so the negated count is the shrink it is — see [storedAmounts].
                is ModifyStatsEffect -> {
                    val power = resolveStored(leaf.powerModifier, stored)
                    val toughness = resolveStored(leaf.toughnessModifier, stored)
                    if (power === leaf.powerModifier && toughness === leaf.toughnessModifier) listOf(leaf)
                    else listOf(leaf.copy(powerModifier = power, toughnessModifier = toughness))
                }
                is GatedEffect -> punisherBranchLeaves(leaf, requirements)
                    ?: hostTaxSuffer(leaf)?.let { readingLeaves(it, requirements) } ?: listOf(leaf)
                is ChooseActionEffect -> punisherChoiceLeaves(leaf, requirements) ?: listOf(leaf)
                is AnyPlayerMayPayEffect -> unlessManaPaid(leaf)?.let { readingLeaves(it, requirements) }
                    ?: opponentOfferLeaves(leaf, requirements)
                    // Ice Cave offers every player except the caster the same counter.
                    ?: leaf.consequence?.takeIf {
                        leaf.manaCostOfSpell == EffectTarget.TriggeringEntity && leaf.except == Player.TriggeringPlayer &&
                            it is CounterEffect && it.targetSource == CounterTargetSource.TriggeringEntity
                    }?.let { listOf(it) } ?: listOf(leaf)
                // "Tap target creature unless its controller pays 2 life" (Vectis Dominator),
                // "counter target black spell unless its controller pays {B} or {3}" (Thrull Wizard):
                // a tax the target's controller pays to buy the target out. Like an opponent's mana
                // tax, the card is for the suffer; the payment only discounts how often it lands.
                is PayOrSufferEffect -> opponentPunisherLeaves(leaf, requirements)
                    ?: hostTaxSuffer(leaf)?.let { readingLeaves(it, requirements) }
                    ?: leaf.suffer.takeIf { controllerCanPay(leaf) }?.let { readingLeaves(it, requirements) }
                    ?: leaf.suffer.takeIf { sparesAChosenPermanent(leaf) }?.let { readingLeaves(it, requirements) }
                    ?: listOf(leaf)
                else -> listOf(leaf)
            }
        }
    }

    /**
     * The branches of an offer only our opponents answer — "any opponent may have you put that card
     * into your graveyard. If a player does, this deals damage to that player … Otherwise, put that
     * card into your hand" (Sin Prodder), "any opponent may sacrifice a creature. If a player does,
     * tap this creature, you gain 3 life, and you draw a card" (Clackbridge Troll). Like
     * [punisherBranchLeaves], whichever branch the opponents pick is ours, so the card is for what
     * either does. The player who accepted ([AnyPlayerMayPayEffect.storePayerAs]) is an opponent, so a
     * step aimed at them is read as one aimed at an opponent. Tapping the source itself is the
     * price of the deal (the Troll and Desecration Demon tap), not a tapper, and is dropped.
     *
     * The branches are returned whether or not each reads alone — unlike [punisherBranchLeaves],
     * which wants every branch to pay off: an offer only opponents answer costs us nothing either
     * way, so an offer with one payoff branch (Clackbridge Troll's "if a player does, … draw a card")
     * is for that payoff, and a branch that moves the gathered cards into our hand reads as card draw
     * only beside the gather ([digTags]), never on its own. Null — the offer
     * stays an unread leaf — for an offer our controller may answer too (Aether Rift's "unless any
     * player pays", Prowling Pangolin's), and when no branch holds a step.
     */
    private fun opponentOfferLeaves(offer: AnyPlayerMayPayEffect, requirements: List<TargetRequirement>): List<Effect>? {
        if (offer.eligiblePlayers != Player.EachOpponent) return null
        val payer = offer.storePayerAs?.let { EffectTarget.PipelineTarget(it) }
        val branches = listOfNotNull(offer.consequence, offer.consequenceIfNonePaid).map { branch ->
            readingLeaves(branch, requirements).map { leaf ->
                when {
                    leaf is TapUntapEffect && leaf.tap && leaf.target == EffectTarget.Self -> null
                    payer == null -> leaf
                    leaf is DealDamageEffect && leaf.target == payer -> leaf.copy(target = EffectTarget.PlayerRef(Player.EachOpponent))
                    leaf is LoseLifeEffect && leaf.target == payer -> leaf.copy(target = EffectTarget.PlayerRef(Player.EachOpponent))
                    else -> leaf
                }
            }.filterNotNull()
        }
        return branches.flatten().takeIf { it.isNotEmpty() }
    }

    /**
     * The ways out of an unless-clause an opponent pays — "draw a card unless target opponent
     * sacrifices a creature or pays 3 life" (Indulgent Tormentor), "target opponent loses 3 life
     * unless they sacrifice a creature" — read as the branches of [punisherChoiceLeaves]: the
     * payer either takes the suffer or pays one of the costs, and every one of those is ours. A
     * sacrifice they pay is the edict ([ForceSacrificeEffect]) it amounts to, life they pay is the
     * life they lose, and a suffer aimed at the payer reads as aimed at an opponent.
     *
     * A mana payment is a tax, not a branch: whether the payer spends the mana (tempo they lose)
     * or takes the suffer, the card is for the suffer — Rhystic Study is card draw, Smothering Tithe
     * ramp, Kazuul a token maker, Isolation Cell a drain. The tax only discounts how often the payoff
     * lands, which the simulation prices when the trigger resolves.
     *
     * Null — the clause stays an unread leaf — when it is paid by our controller (an upkeep cost),
     * and when the suffer or any non-mana cost reads as nothing for us.
     */
    private fun opponentPunisherLeaves(punisher: PayOrSufferEffect, requirements: List<TargetRequirement>): List<Effect>? {
        if (!paidByAnOpponent(punisher.player, null)) return null
        val opponent = EffectTarget.PlayerRef(Player.EachOpponent)
        val suffer = readingLeaves(punisher.suffer, requirements).map { leaf ->
            when {
                leaf is LoseLifeEffect && leaf.target == punisher.player -> leaf.copy(target = opponent)
                leaf is DealDamageEffect && leaf.target == punisher.player -> leaf.copy(target = opponent)
                else -> leaf
            }
        }
        // A mana payment is the tax on the suffer, not a branch of its own (see above): it drops out.
        val payments = paymentOptions(punisher.cost).mapNotNull { option ->
            paymentLeaf(option, opponent)
                ?: if (option is PayCost.Atom && option.atom is CostAtom.Mana) null else return null
        }
        val branches = listOf(suffer) + payments.map(::listOf)
        return if (branches.all { leaves -> leaves.any { tagsOf(it).isNotEmpty() } }) branches.flatten() else null
    }

    /** Each cost a payer may choose among: a [PayCost.Choice]'s options, flattened, or the one cost. */
    private fun paymentOptions(cost: PayCost): List<PayCost> = when (cost) {
        is PayCost.Choice -> cost.options.flatMap(::paymentOptions)
        else -> listOf(cost)
    }

    /** What paying [cost] does to the [payer], as the effect it amounts to — null when it isn't one we read (mana). */
    private fun paymentLeaf(cost: PayCost, payer: EffectTarget): Effect? = when (cost) {
        is PayCost.DynamicLife -> LoseLifeEffect(cost.amount, payer)
        is PayCost.Atom -> when (val atom = cost.atom) {
            is CostAtom.PayLife -> LoseLifeEffect(atom.amount, payer)
            is CostAtom.Sacrifice -> ForceSacrificeEffect(atom.filter, atom.count, payer)
            // An opponent who buys their way past a shield with cards from their own graveyard
            // gives up those cards even when they can still attack.
            is CostAtom.ExileFrom -> GRAVEYARD_HATE_LEAF.takeIf {
                atom.zone == Zone.GRAVEYARD && !atom.anyPlayersZone && atom.count > 0
            }
            else -> null
        }
        else -> null
    }

    /**
     * The branches of a punisher written as a choice another player makes — "that source's
     * controller loses that much life unless they sacrifice that many permanents" (Archfiend of
     * Spite), as a [ChooseActionEffect] the damage source's controller answers. Like
     * [punisherBranchLeaves], the card does whichever branch the decider picks, so it is for what
     * either branch does; the decider takes the branch worse for us, which is the value readers'
     * question. Life the decider loses is the clock it is, so a [LoseLifeEffect] aimed at the
     * deciding player is read as one aimed at an opponent — for a choice only another player makes,
     * the loser is that player, not our controller.
     *
     * Null — the choice stays an unread leaf — for a choice our controller makes (its branches are
     * modes, opened by [EffectWalker.payoffLeaves]) and when any branch reads as nothing for us: a
     * tax the decider can always buy their way out of.
     */
    private fun punisherChoiceLeaves(choice: ChooseActionEffect, requirements: List<TargetRequirement>): List<Effect>? {
        if (EffectWalker.choosesOwnBranch(choice)) return null
        val branches = choice.choices.map { option ->
            readingLeaves(option.effect, requirements).map { leaf ->
                if (leaf is LoseLifeEffect && leaf.target == choice.player)
                    leaf.copy(target = EffectTarget.PlayerRef(Player.EachOpponent))
                else leaf
            }
        }
        return if (branches.size >= 2 && branches.all { leaves -> leaves.any { tagsOf(it).isNotEmpty() } }) branches.flatten() else null
    }

    /**
     * The branches of a punisher — a gate another player decides between two payoffs of ours:
     * "target opponent may have you draw three cards. If the player doesn't, you mill three cards,
     * then this creature deals damage to that player …" (Combustible Gearhulk), Risk Factor's four
     * damage or three cards, Clash of Elements' top or bottom of the library. The card does one
     * branch, the decider's pick, so it is for whatever either branch does — as a modal spell is for
     * any of its modes; how much that is worth (the decider takes the branch worse for us) is the
     * value readers' question. Read against [requirements], so damage to the targeted opponent is
     * the clock it is, not removal.
     *
     * A branch may say what it does only as a pipeline: "discards two cards at random unless that
     * player has Skullscorch deal 4 damage to them" is damage or a gather → discard.
     *
     * Null — the gate stays an unread leaf — when either branch does nothing for us: that is a tax
     * ("… unless its controller pays {1}", Crystal Shard), and the decider can always buy their way
     * out of the payoff. A branch that wins us the game never happens — no decider ends the game
     * against themselves — so the card does the other one.
     *
     * Every decided gate with an `otherwise` among the cards is decided by another player; a
     * future one its controller decides would be a modal choice, read the same way here but
     * priced at its best branch, not its weakest, by the rater.
     */
    private fun punisherBranchLeaves(gate: GatedEffect, requirements: List<TargetRequirement>): List<Effect>? {
        val otherwise = gate.otherwise ?: return null
        if (gate.decisionMaker == null) return null
        val branches = listOf(gate.then, otherwise).map { it to readingLeaves(it, requirements) }
            .filterNot { (_, leaves) -> leaves.any { IntentTag.GAME_WIN in tagsOf(it) } }
        val leaves = branches.flatMap { it.second }
        return when {
            branches.size < 2 -> leaves
            branches.all { (branch, read) ->
                read.any { tagsOf(it).isNotEmpty() } || pipelineTags(branch).isNotEmpty()
            } -> leaves
            else -> null
        }
    }

    /**
     * Whether [untap] untaps a target land: its slot's requirement is a land on the battlefield
     * that any player — or we — control. The slot is ours to aim, and the land we aim it at is our
     * own: it taps for mana again, which is the payoff of "untap all lands you control" one land at
     * a time, so [readingLeaves] reads it as [UNTAP_OUR_LANDS]. A land an opponent controls, or a
     * slot that can hold a creature too, stays unread: that untap is a tempo or combat play.
     *
     * Under a for-each over the targets ([eachTarget]), `ContextTarget(0)` is bound to each chosen
     * target in turn, so every declared slot has to be a land.
     */
    private fun untapsATargetLand(untap: TapUntapEffect, requirements: List<TargetRequirement>, eachTarget: Boolean = false): Boolean {
        if (untap.tap) return false
        val slots = when (val target = untap.target) {
            is EffectTarget.ContextTarget -> if (eachTarget) requirements else listOfNotNull(requirements.getOrNull(target.index))
            // A count-N requirement's handles are `id[0]`, `id[1]`, …: each is a pick of that slot.
            is EffectTarget.BoundVariable -> listOfNotNull(requirements.firstOrNull { it.id == target.name.substringBefore('[') })
            else -> emptyList()
        }
        return slots.isNotEmpty() && slots.all(::isUntappableLandSlot)
    }

    /** A slot [untapsATargetLand] reads: a land on the battlefield that any player — or we — control. */
    private fun isUntappableLandSlot(requirement: TargetRequirement): Boolean {
        val filter = (((requirement as? TargetOther)?.baseRequirement ?: requirement) as? TargetObject)?.filter
            ?: return false
        val base = filter.baseFilter
        return filter.zone == Zone.BATTLEFIELD && filter.alternatives.isEmpty() && base.anyOf.isEmpty() &&
            (CardPredicate.IsLand in base.cardPredicates || CardPredicate.IsBasicLand in base.cardPredicates) &&
            (base.controllerPredicate == null || base.controllerPredicate == ControllerPredicate.ControlledByYou)
    }

    /**
     * "Put target face-up exiled card into its owner's graveyard" (Pull from Eternity), "its owner
     * shuffles it into their library" (Riftsweeper): a card its owner may still have a use for in
     * exile — suspended, on an adventure, plotted — loses that use. No permanent leaves the
     * battlefield, so it reads as graveyard hate does. Exiled cards only we can own are not that.
     */
    private fun takesFromExile(move: MoveToZoneEffect, requirements: List<TargetRequirement>): Boolean {
        if (move.destination != Zone.GRAVEYARD && move.destination != Zone.LIBRARY) return false
        val slot = when (val target = move.target) {
            is EffectTarget.BoundVariable -> requirements.firstOrNull { it.id == target.name }
            is EffectTarget.ContextTarget -> requirements.getOrNull(target.index)
            else -> null
        }
        val filter = (slot as? TargetObject)?.filter ?: return false
        return filter.zone == Zone.EXILE && !TargetPolarityAnalyzer.ownGraveyardOnly(filter)
    }

    /** What a single-card move out of a graveyard, or out of exile, is — see [graveyardMoveOf]. */
    enum class GraveyardMove {
        /** A card of a graveyard (or exile, see [takesFromExile]) that may be an opponent's, put where it is no longer of use. */
        HATE,

        /** A card only our own graveyard can supply, exiled. */
        OWN_EXILE,
    }

    /**
     * What [move] is when it takes a card out of a graveyard into exile or a library, or null when
     * it does neither (a return to hand or battlefield is recursion, read by [withSourceZone]).
     *
     * The move rarely says where its card comes from: `Effects.Exile` leaves `fromZone` unset and
     * the target *requirement* is what puts the card in a graveyard. A slot any graveyard can fill
     * — "exile target card from a graveyard" (Scavenging Ooze), "from an opponent's graveyard"
     * (Carrion Locust) — is [GraveyardMove.HATE]: it took no permanent off the board, so it is not
     * removal. Into a library out of our own graveyard (Mortuary Mire) stays the recursion it is.
     */
    /**
     * Whether [payoff] goes on to use the card a graveyard exile took — cast it, play it, or copy
     * it — so the exile is the way in rather than the point: recursion, not hate. Casting any
     * number of them, or of their copies, under a budget (Uldaros Theorix) is the same use.
     */
    internal fun usesTheExiledCard(payoff: List<Effect>): Boolean = payoff.any {
        it is GrantFreeCastTargetFromExileEffect || it is GrantMayPlayFromExileEffect ||
            it is GrantPlayWithoutPayingCostEffect || it is CastFromCollectionWithoutPayingCostEffect ||
            it is CastAnyNumberFromCollectionWithoutPayingCostEffect ||
            it is CreateTokenCopyOfTargetEffect && it.target != EffectTarget.Self ||
            it is EachPermanentBecomesCopyOfTargetEffect
    }

    /**
     * Whether [effect] puts its own chosen targets — or the cards split, picked or piled from among
     * them — onto the battlefield under our control: "exile up to five target creature cards from
     * graveyards. An opponent separates those cards into two piles. Put all cards from the pile of
     * your choice onto the battlefield under your control" (Boneyard Parley). Whatever the pile
     * steps in between (Fact or Fiction's split, a tracked exile), the chosen cards end up ours.
     *
     * Read through a gate we decide ([EffectWalker.payoffLeaves]): "you may pay {W/B}{W/B}. If you
     * do, return target creature card … from your graveyard to the battlefield tapped and
     * attacking" (Alesha, Who Smiles at Death) is the same return behind its price.
     */
    internal fun putsChosenTargetsOntoOurBattlefield(effect: Effect): Boolean {
        // A delayed trigger carrying the gathered targets returns them later (Rescue from the Underworld).
        val leaves = EffectWalker.leavesThroughDelayed(effect, EffectWalker::payoffLeaves)
        val chosen = leaves.mapNotNullTo(HashSet()) { leaf ->
            (leaf as? GatherCardsEffect)?.takeIf {
                val named = (it.source as? CardSource.Entity)?.entity
                it.source == CardSource.ChosenTargets || named is EffectTarget.ContextTarget || named is EffectTarget.BoundVariable
            }?.storeAs
        }
        if (chosen.isEmpty()) return false
        expandDerivedCollections(leaves, chosen)
        return leaves.any { leaf ->
            val move = leaf as? MoveCollectionEffect ?: return@any false
            val to = move.destination as? CardDestination.ToZone ?: return@any false
            move.from in chosen && move.faceDown == null && !move.underOwnersControl &&
                to.zone == Zone.BATTLEFIELD && to.player == Player.You
        }
    }

    /**
     * [putsChosenTargetsOntoOurBattlefield] over target slots that all sit in a graveyard: a
     * reanimation onto our side. Slots on the battlefield would make the same pipeline a blink.
     */
    internal fun reanimatesChosenGraveyardTargets(effect: Effect, requirements: List<TargetRequirement>): Boolean {
        val objects = requirements.map { ((it as? TargetOther)?.baseRequirement ?: it) as? TargetObject }
        if (objects.isEmpty() || objects.any { it?.filter?.zone != Zone.GRAVEYARD }) return false
        return putsChosenTargetsOntoOurBattlefield(effect)
    }

    /**
     * Whether [effect] casts its own chosen graveyard targets on resolution, paying their costs —
     * "you may cast target card with the same name as that spell from your graveyard" (Harness the
     * Storm), "you may cast target instant or sorcery card from your graveyard" (Chandra, Flame's
     * Catalyst): the card comes back through the stack, the recursion a return to hand is
     * ([RECAST_FROM_OUR_GRAVEYARD]). The free cast of the same slot already reads as
     * [IntentTag.FREE_SPELL] — the mana it saves *and* the card — so only the paid cast is this.
     *
     * So is the paid cast granted rather than made on resolution — "you may cast target instant or
     * sorcery card from your graveyard this turn. If that spell would be put into your graveyard,
     * exile it instead" (Jace, Telepath Unbound; Vohar, Vodalian Desecrator): a
     * [GrantMayPlayFromExileEffect] over the chosen graveyard card, which we then cast from where it
     * lies, paying its costs. The exile rider only decides where the card goes after its one use.
     */
    internal fun castsChosenGraveyardTargetsPaying(effect: Effect, requirements: List<TargetRequirement>): Boolean =
        TargetPolarityAnalyzer.castGraveyardSlots(effect, requirements).isNotEmpty() &&
            gateInteriorLeaves(effect).any {
                (it is CastFromCollectionWithoutPayingCostEffect && it.payManaCost) ||
                    (it is GrantMayPlayFromExileEffect && !it.ownerControls && it.recipient == EffectTarget.Controller)
            }

    /**
     * Whether [effect] returns its own chosen targets, every one a graveyard card, to our hand —
     * "Return X target cards from your graveyard to your hand" (Wildest Dreams) gathers its targets
     * and moves the lot: the single-card return to hand ([IntentTag.RECURSION]) it adds up to.
     */
    internal fun returnsChosenGraveyardTargetsToHand(effect: Effect, requirements: List<TargetRequirement>): Boolean {
        val objects = requirements.map { ((it as? TargetOther)?.baseRequirement ?: it) as? TargetObject }
        if (objects.isEmpty() || objects.any { it?.filter?.zone != Zone.GRAVEYARD }) return false
        val leaves = EffectWalker.leaves(effect)
        val chosen = leaves.mapNotNullTo(HashSet()) { leaf ->
            (leaf as? GatherCardsEffect)?.takeIf { it.source == CardSource.ChosenTargets }?.storeAs
        }
        if (chosen.isEmpty()) return false
        expandDerivedCollections(leaves, chosen)
        return leaves.any { leaf ->
            val move = leaf as? MoveCollectionEffect ?: return@any false
            val to = move.destination as? CardDestination.ToZone ?: return@any false
            move.from in chosen && to.zone == Zone.HAND && to.player == Player.You
        }
    }

    /**
     * Whether [move] returns [effect]'s own chosen permanents to hand together — "return target
     * creature and target land to their owners' hands" (Churning Eddy). The same move over
     * graveyard targets is [returnsChosenGraveyardTargetsToHand].
     */
    internal fun bouncesChosenTargets(
        move: MoveCollectionEffect,
        effect: Effect,
        requirements: List<TargetRequirement>,
    ): Boolean = (move.destination as? CardDestination.ToZone)?.zone == Zone.HAND &&
        move.from in TargetPolarityAnalyzer.allChosenTargets(effect) &&
        TargetPolarityAnalyzer.permanentSlots(requirements).isNotEmpty()

    /** Putting the selected graveyard cards on top sets up a redraw, or spoils an opponent's draw. */
    internal fun recyclesChosenGraveyardTargets(effect: Effect, requirements: List<TargetRequirement>): Boolean {
        if (requirements.singleOrNull()?.let(TargetPolarityAnalyzer::objectFilter)?.zone != Zone.GRAVEYARD) return false
        val chosen = TargetPolarityAnalyzer.allChosenTargets(effect)
        return EffectWalker.payoffLeaves(effect).filterIsInstance<MoveCollectionEffect>().any { move ->
            val to = move.destination as? CardDestination.ToZone
            move.from in chosen && to?.zone == Zone.LIBRARY &&
                (to.placement == ZonePlacement.Top || to.placement == ZonePlacement.Shuffled)
        }
    }

    /**
     * Whether [effect] exiles its own chosen targets out of a graveyard and goes on to use the
     * exiled cards ([usesTheExiledCard]) — "exile X target creature cards from your graveyard. For
     * each card exiled this way, create a token that's a copy of that card" (Hour of Eternity). The
     * pipeline spelling of the single-card exile-and-copy (The Scarab God): the exile is the way in,
     * so the cards are ours to use again — recursion, not hate.
     */
    internal fun exilesChosenGraveyardTargetsToUse(effect: Effect, requirements: List<TargetRequirement>): Boolean {
        val objects = requirements.map { ((it as? TargetOther)?.baseRequirement ?: it) as? TargetObject }
        if (objects.isEmpty() || objects.any { it?.filter?.zone != Zone.GRAVEYARD }) return false
        val leaves = EffectWalker.leaves(effect)
        val chosen = leaves.mapNotNullTo(HashSet()) { leaf ->
            (leaf as? GatherCardsEffect)?.takeIf { it.source == CardSource.ChosenTargets }?.storeAs
        }
        if (chosen.isEmpty()) return false
        expandDerivedCollections(leaves, chosen)
        val exiles = leaves.any { leaf ->
            leaf is MoveCollectionEffect && leaf.from in chosen && leaf.faceDown == null &&
                (leaf.destination as? CardDestination.ToZone)?.zone == Zone.EXILE
        }
        return exiles && usesTheExiledCard(leaves.flatMap { leaf ->
            if (leaf is ForEachEffect) EffectWalker.payoffLeaves(leaf.body) else listOf(leaf)
        })
    }

    /** A graveyard card deals its power to the activating creature. The exile is the payoff. */
    internal fun exiledCardHitsSource(effect: Effect, requirements: List<TargetRequirement>): Boolean {
        val steps = (effect as? CompositeEffect)?.effects ?: return false
        if (steps.size != 3 || requirements.size != 1) return false
        val gather = steps[0] as? GatherCardsEffect ?: return false
        val target = (gather.source as? CardSource.Entity)?.entity ?: return false
        val filter = slotOf(target, requirements)?.let(TargetPolarityAnalyzer::objectFilter) ?: return false
        if (filter.zone != Zone.GRAVEYARD || TargetPolarityAnalyzer.ownGraveyardOnly(filter)) return false
        val exile = steps[1] as? MoveCollectionEffect ?: return false
        val damage = steps[2] as? DealDamageEffect ?: return false
        val card = damage.damageSource as? EffectTarget.PipelineTarget ?: return false
        return exile.from == gather.storeAs && exile.storeMovedAs == card.collectionName &&
            (exile.destination as? CardDestination.ToZone)?.zone == Zone.EXILE && exile.faceDown == null &&
            damage.target == EffectTarget.Self && damage.amount == DynamicAmount.EntityProperty(card, EntityNumericProperty.Power)
    }

    /**
     * The one graveyard-card slot whose chosen targets [move] exiles, when [effect] gathers its
     * chosen targets to move them itself and names no permanent slot — null otherwise.
     */
    private fun chosenGraveyardExileSlot(
        move: MoveCollectionEffect,
        effect: Effect,
        requirements: List<TargetRequirement>,
    ): Int? {
        if ((move.destination as? CardDestination.ToZone)?.zone != Zone.EXILE) return null
        if (move.from !in TargetPolarityAnalyzer.allChosenTargets(effect)) return null
        if (TargetPolarityAnalyzer.permanentSlots(requirements).isNotEmpty()) return null
        return requirements.indices.singleOrNull { slot ->
            TargetPolarityAnalyzer.objectFilter(requirements[slot])?.zone == Zone.GRAVEYARD
        }
    }

    /** The requirement slot a `ForEachTargetOf` loop visits, or -1 for any other loop. */
    private fun iteratedSlot(loop: ForEachEffect, requirements: List<TargetRequirement>): Int {
        val space = loop.space as? IterationSpace.TargetsOf ?: return -1
        return requirements.indexOfFirst { it.id == space.group }
    }

    internal fun graveyardMoveOf(move: MoveToZoneEffect, requirements: List<TargetRequirement>): GraveyardMove? {
        if (takesFromExile(move, requirements)) return GraveyardMove.HATE
        if (move.destination != Zone.EXILE && move.destination != Zone.LIBRARY) return null
        // "Exile the enchanted card" of an Aura on a graveyard card (Spellweaver Volute): the card its
        // ability just used, not a permanent removed. An Aura's host has no target slot to read.
        if (move.destination == Zone.EXILE && move.fromZone == Zone.GRAVEYARD && move.target in ATTACHED_HOSTS) {
            return GraveyardMove.OWN_EXILE
        }
        val slot = when (val target = move.target) {
            is EffectTarget.BoundVariable -> requirements.firstOrNull { it.id == target.name }
            is EffectTarget.ContextTarget -> requirements.getOrNull(target.index)
            else -> null
        } ?: return null
        val filter = (slot as? TargetObject)?.filter
        val fromGraveyard = move.fromZone == Zone.GRAVEYARD || (move.fromZone == null && filter?.zone == Zone.GRAVEYARD)
        if (!fromGraveyard) return null
        val own = TargetPolarityAnalyzer.ownGraveyardOnly(filter)
        return when {
            !own -> GraveyardMove.HATE
            move.destination == Zone.EXILE -> GraveyardMove.OWN_EXILE
            else -> null
        }
    }

    /**
     * [move] with the zone its target comes from filled in from that target's requirement, when the
     * move leaves it unsaid: `Effects.Move(target, Zone.BATTLEFIELD)` over "target creature card in
     * your graveyard" (Reaping Willow, a reflexive "when you do, return target creature card")
     * names no `fromZone`, and only the requirement puts the card in a graveyard. Read so, it is the
     * recursion it is; unread, it was no move [tagsOf] could call.
     */
    private fun withSourceZone(move: MoveToZoneEffect, requirements: List<TargetRequirement>): MoveToZoneEffect {
        // "Put target creature card exiled with Shelob onto the battlefield under your control": a
        // creature someone else lost, now ours — the reanimation the same move out of a graveyard is.
        if (TargetPolarityAnalyzer.takesExiledCard(move, requirements)) return move.copy(fromZone = Zone.GRAVEYARD)
        // Only a return to hand, battlefield or library: exiling a graveyard card is graveyard hate,
        // which [tagsOf] must not read as getting the card back.
        if (move.fromZone != null || (move.destination != Zone.HAND && move.destination != Zone.BATTLEFIELD && move.destination != Zone.LIBRARY)) return move
        val slot = when (val target = move.target) {
            is EffectTarget.BoundVariable -> requirements.firstOrNull { it.id == target.name }
            is EffectTarget.ContextTarget -> requirements.getOrNull(target.index)
            else -> null
        } ?: return move
        val filter = (slot as? TargetObject)?.filter
        val zone = filter?.zone ?: return move
        // Into a library from any graveyard is graveyard hate, not getting our card back.
        if (move.destination == Zone.LIBRARY && !TargetPolarityAnalyzer.ownGraveyardOnly(filter)) return move
        return if (zone == Zone.GRAVEYARD) move.copy(fromZone = zone) else move
    }

    /**
     * [EffectWalker.leaves], plus the interiors of the gated effects it stops at — the action of an
     * "if you do" ([Gate.DoAction]) and the branches of any gate the walk does not already open.
     *
     * Extrapolate the Impossible is the shape that needs it: "you may reveal two cards from outside
     * the game; an opponent chooses one; put it into your hand" lowers to `May(IfYouDo(reveal, then
     * = put into hand))`, and [EffectWalker] treats the `IfYouDo` as a leaf, so the card read as
     * doing nothing at all. Used for [CardIntent.selectsIntoHand] / [CardIntent.wishFilters] and [wishTags],
     * and by [TargetPolarityAnalyzer.castGraveyardSlots] ("you may cast target card … If you do", Ogre
     * Battlecaster): widening the shared walk would move every tag and the rater's numbers with it,
     * which is a separate change.
     */
    internal fun gateInteriorLeaves(effect: Effect): List<Effect> =
        EffectWalker.leaves(effect).flatMap { leaf ->
            if (leaf !is GatedEffect) return@flatMap listOf(leaf)
            listOfNotNull((leaf.gate as? Gate.DoAction)?.action, leaf.then, leaf.otherwise)
                .flatMap { gateInteriorLeaves(it) }
        }

    /** Every tag [root] reads as: its leaves' own, plus what the pipeline among them adds up to ([pipelineTags]). */
    private fun effectTags(
        root: Effect,
        requirements: List<TargetRequirement> = emptyList(),
        ownPile: Boolean = false,
        pileCast: Set<IntentTag> = emptySet(),
    ): Set<IntentTag> =
        refundsOf(root).let { refunds ->
            readingLeaves(root, requirements).flatMapTo(HashSet()) { refundedTagsOf(it, refunds) }
        } + pipelineTags(root, ownPile = ownPile, pileCast = pileCast)

    /**
     * The draws and library gathers in [root] that are not the card's own card draw or tutor:
     * [handRefundDraws], [refundSearches] and [binnedLibraryGathers] — and the exiles that take a
     * card from a hand rather than a permanent ([handHostages]).
     */
    private fun refundsOf(root: Effect): List<Effect> =
        handRefundDraws(root) + refundSearches(root) + binnedLibraryGathers(root) + handHostages(root)

    /**
     * "Exile a nonland card from their hand until this leaves the battlefield" (Brain Maggot,
     * Kitesail Freebooter, Deep-Cavern Bat): an exile of a card a pipeline in [root] picked from a
     * hand. It takes no permanent, so it is hand disruption ([handDisruptionTags]) and not removal.
     */
    internal fun handHostages(root: Effect): List<MoveUntilSourceLeavesEffect> {
        val leaves = readingLeaves(root)
        val exiles = leaves.filterIsInstance<MoveUntilSourceLeavesEffect>().filter { it.target is EffectTarget.PipelineTarget }
        if (exiles.isEmpty()) return emptyList()
        val hands = closedCollections(leaves) { it is CardSource.FromZone && it.zone == Zone.HAND }
        return exiles.filter { (it.target as EffectTarget.PipelineTarget).collectionName in hands }
    }

    /**
     * [tagsOf], except that a draw or search in [refunds] ([refundsOf]) is
     * not the card's own card draw or tutor.
     */
    private fun refundedTagsOf(leaf: Effect, refunds: Collection<Effect>): Set<IntentTag> = when {
        leaf is DrawCardsEffect && leaf in refunds -> tagsOf(leaf) - IntentTag.DRAW
        leaf is GatherCardsEffect && leaf in refunds -> tagsOf(leaf) - IntentTag.TUTOR
        leaf is MoveUntilSourceLeavesEffect && leaf in refunds -> emptySet()
        else -> tagsOf(leaf)
    }

    /**
     * "Exile all cards from your library face down" (Inverter of Truth, Leveler): our own library
     * gathered only to be exiled, with nothing picked out of it and nothing played or moved on from
     * where it went, finds no card we need — not a tutor. A self-mill into the graveyard is fuel,
     * not this.
     */
    internal fun binnedLibraryGathers(root: Effect): List<GatherCardsEffect> = binnedLibraryGathersOf(readingLeaves(root))

    /** [binnedLibraryGathers] over a pipeline's own [leaves]. */
    internal fun binnedLibraryGathersOf(leaves: List<Effect>): List<GatherCardsEffect> {
        if (usesTheExiledCard(leaves)) return emptyList()
        return leaves.filterIsInstance<GatherCardsEffect>().filter { gather ->
            val source = gather.source as? CardSource.FromZone
            if (source == null || source.zone != Zone.LIBRARY || !searchesOwnZones(gather, source.player)) return@filter false
            val sources = setOf(gather.storeAs)
            val moves = leaves.filterIsInstance<MoveCollectionEffect>().filter { it.from == gather.storeAs }
            val movedOn = moves.mapNotNullTo(HashSet()) { it.storeMovedAs }
            moves.isNotEmpty() &&
                moves.all { (it.destination as? CardDestination.ToZone)?.zone == Zone.EXILE } &&
                leaves.none { it !is MoveCollectionEffect && derivedCollections(it, sources).isNotEmpty() } &&
                leaves.none { derivedCollections(it, movedOn).isNotEmpty() || (it is MoveCollectionEffect && it.from in movedOn) }
        }
    }

    /**
     * "That player shuffles, then draws a card for each card exiled from their hand this way" (Lost
     * Legacy, The Stone Brain): a draw for a player other than the controller, sized by the cards a
     * pipeline in [root] took out of a hand, gives back what the answer stripped. It is the
     * answer's price — neither card draw for us nor a loot that makes the hand gather our own.
     * "Discard any number of cards, then draw that many" draws for the controller and stays a draw.
     */
    internal fun handRefundDraws(root: Effect): List<DrawCardsEffect> {
        val leaves = readingLeaves(root)
        val fromHand = leaves.mapNotNullTo(HashSet()) { leaf ->
            val zones = when (val source = (leaf as? GatherCardsEffect)?.source) {
                is CardSource.FromZone -> listOf(source.zone)
                is CardSource.FromMultipleZones -> source.zones
                else -> return@mapNotNullTo null
            }
            leaf.storeAs.takeIf { Zone.HAND in zones }
        }
        if (fromHand.isEmpty()) return emptyList()
        expandDerivedCollections(leaves, fromHand)
        val sizes = fromHand.mapTo(HashSet()) { "${it}_count" }
        return leaves.filterIsInstance<DrawCardsEffect>().filter { draw ->
            draw.target != EffectTarget.Controller &&
                (draw.count as? DynamicAmount.VariableReference)?.variableName in sizes
        }
    }

    /**
     * "Exile target creature you control" into a pile linked to this permanent (Endless Sands, Safe
     * Haven, Synod Sanctum): a stash of our own permanent to bring back later, not removal. Shared by
     * the intent reader and [com.wingedsheep.ai.engine.LimitedCardRater] so the two never disagree.
     */
    internal fun isOwnStash(leaf: MoveToZoneEffect, requirements: List<TargetRequirement>): Boolean =
        leaf.linkToSource && leaf.destination == Zone.EXILE &&
            TargetPolarityAnalyzer.targetsOwnSide(leaf.target, requirements)

    /**
     * An exile or destroy aimed at a slot only our own permanents can fill ("target creature you
     * control"): what it takes away is ours, so it is no removal. A bounce of our own permanent is a
     * save or a re-buy, read elsewhere, and is left alone here.
     */
    internal fun removesOurOwnPermanent(leaf: MoveToZoneEffect, requirements: List<TargetRequirement>): Boolean =
        (leaf.destination == Zone.EXILE || leaf.destination == Zone.GRAVEYARD) &&
            (leaf.fromZone == null || leaf.fromZone == Zone.BATTLEFIELD) &&
            TargetPolarityAnalyzer.targetsOwnSide(leaf.target, requirements)

    /**
     * A return to hand aimed at a slot only our own permanents can fill ("target permanent you
     * control", "target creature you own"): a save or a re-buy of ours, never removal.
     */
    internal fun bouncesOurOwnPermanent(leaf: MoveToZoneEffect, requirements: List<TargetRequirement>): Boolean =
        leaf.destination == Zone.HAND &&
            (leaf.fromZone == null || leaf.fromZone == Zone.BATTLEFIELD) &&
            TargetPolarityAnalyzer.slotOf(leaf.target, requirements)
                ?.let { TargetPolarityAnalyzer.returnsToOurHand(requirements[it]) } == true

    /** Ghostway saves our team. Follow the actual exiled cards through the delayed trigger's carry. */
    private fun delayedGroupBlink(root: Effect): Boolean {
        if (root !is CompositeEffect || root.effects.size != 3) return false
        val gather = root.effects[0] as? GatherCardsEffect ?: return false
        val source = gather.source as? CardSource.BattlefieldMatching ?: return false
        if (source.group.scope != Scope.Battlefield || source.filter.controllerPredicate != ControllerPredicate.ControlledByYou) return false
        val exile = root.effects[1] as? MoveCollectionEffect ?: return false
        if (exile.from != gather.storeAs || (exile.destination as? CardDestination.ToZone)?.zone != Zone.EXILE) return false
        val moved = exile.storeMovedAs ?: return false
        val delayed = root.effects[2] as? CreateDelayedTriggerEffect ?: return false
        if (delayed.step != Step.END || delayed.trigger != null || moved !in delayed.carryCollections) return false
        val returns = (delayed.effect as? CompositeEffect)?.effects?.singleOrNull() as? MoveCollectionEffect ?: return false
        return returns.from == moved && returns.filter == null && returns.faceDown == null &&
            (returns.destination as? CardDestination.ToZone)?.zone == Zone.BATTLEFIELD
    }

    /**
     * Whether [exile] is followed, later in the same sequence of [root] and unconditionally, by a move of
     * its target back onto the battlefield — the second half of a blink. A return behind a condition
     * is not one: it may never happen.
     */
    private fun returnedStraightAway(root: Effect, exile: MoveToZoneEffect): Boolean {
        if (root !is CompositeEffect) return false
        val index = root.effects.indexOfFirst { it === exile }
        if (index >= 0) {
            // A later step, not only the next one: Don & Leo exile an artifact and a creature, then
            // return both.
            return root.effects.drop(index + 1).any { next ->
                next is MoveToZoneEffect && next.destination == Zone.BATTLEFIELD && next.target == exile.target &&
                    (next.fromZone == null || next.fromZone == Zone.EXILE)
            }
        }
        return root.effects.any { returnedStraightAway(it, exile) }
    }

    /**
     * What the gather → move pipelines in [root] add up to, which no single leaf of them says.
     *
     * Internal so [com.wingedsheep.ai.engine.LimitedCardRater] can price the same reading: its leaf
     * fold sees a gather and a move, each worth nothing alone.
     */
    internal fun pipelineTags(
        root: Effect,
        turnAhead: Boolean = false,
        ownPile: Boolean = false,
        pileCast: Set<IntentTag> = emptySet(),
    ): Set<IntentTag> = buildSet {
        // Untapping the source in exchange for untapping an opposing permanent (Soldevi Golem)
        // makes our otherwise locked creature available for combat again.
        val exchange = if (root is GatedEffect && root.gate is Gate.MayDecide && root.otherwise == null) root.then else root
        if (exchange is CompositeEffect && exchange.effects.size == 2 &&
            exchange.effects.all { it is TapUntapEffect && !it.tap } &&
            exchange.effects.any { it is TapUntapEffect && it.target == EffectTarget.Self } &&
            exchange.effects.any { it is TapUntapEffect && hitsAnotherPermanent(it.target) }
        ) add(IntentTag.COMBAT_ENHANCEMENT)
        addAll(digTags(root, turnAhead))
        addAll(pileFillTags(root, pileCast))
        addAll(pileReleaseTags(root, pileCast))
        addAll(destroyAllTags(root))
        addAll(handDisruptionTags(root, eachPlayer = null))
        addAll(symmetricDiscardTags(root))
        val stages = readingLeaves(root)
        // A creature that sets its own base power and toughness from an entry sacrifice
        // (Dracoplasm) can convert an existing board into a single larger threat.
        if (stages.any { it is MoveCollectionEffect && it.moveType == MoveType.Sacrifice } &&
            stages.any { it is SetBaseStatsEffect && it.target == EffectTarget.Self && it.duration == Duration.Permanent }
        ) add(IntentTag.SACRIFICE_OUTLET)
        // A destroy operation on all the chosen targets can be behind an "if you do" gate.
        if (stages.any { gather ->
                gather is GatherCardsEffect && gather.source == CardSource.ChosenTargets &&
                    stages.any { it is MoveCollectionEffect && it.moveType == MoveType.Destroy && it.from == gather.storeAs }
            }) add(IntentTag.REMOVAL)
        if (trackedBlinkTargets(root).isNotEmpty()) add(IntentTag.PROTECTION)
        // A caster can assign enemies to the group that sacrifices (Virtus's Maneuver).
        val foes = stages.filterIsInstance<FilterCollectionEffect>().mapNotNull { split ->
            val excluded = (split.collectionFilter as? CollectionFilter.ExcludeOtherCollection)?.otherCollectionName
            split.storeMatching.takeIf { excluded != null && casterLabelsPlayers(stages, Player.InCollection(excluded)) }
        }
        // Tariff collects the unpaid permanents across players, then sacrifices them together.
        if (stages.any { move ->
                move is MoveCollectionEffect && move.moveType == MoveType.Sacrifice &&
                    stages.any { loop ->
                        if (loop !is ForEachEffect || move.from !in loop.collectCollections.values) false
                        else {
                            val group = (loop.space as? IterationSpace.Players)?.players
                            group in SYMMETRIC_PLAYERS || (group is Player.InCollection && group.collection in foes)
                        }
                    }
            }) add(IntentTag.REMOVAL)
        addAll(discardPunisherTags(root, eachPlayer = null))
        addAll(regrowthTags(root, ownPile))
        if (phasesOutAnotherPlayersBoard(readingLeaves(root))) add(IntentTag.TAPPER)
        if (refilledOwnGraveyards(readingLeaves(root)).isNotEmpty()) add(IntentTag.RECURSION)
        addAll(wishTags(root))
        addAll(graveyardExileTags(root, pileCast = pileCast))
        addAll(targetGraveyardShuffleTags(root))
        addAll(libraryExileTags(root))
        addAll(revealUntilMillTags(root))
        addAll(handToBattlefieldTags(root))
        addAll(suspendTags(root))
        addAll(manifestTags(root))
        addAll(ownBoardCounterTags(root))
        addAll(collectionPayoffTags(root))
        if (revealsAnotherHand(readingLeaves(root))) add(IntentTag.HIDDEN_INFO)
        if (looksAtLibraryTop(readingLeaves(root))) add(IntentTag.HIDDEN_INFO)
        if (selectsOwnLibraryTop(readingLeaves(root))) add(IntentTag.CARD_SELECTION)
        if (reordersTargetLibraryTop(readingLeaves(root))) add(IntentTag.CARD_SELECTION)
        if (fatesealsOpponentLibraryTop(readingLeaves(root))) add(IntentTag.CARD_SELECTION)
        if (EffectWalker.blinkMoves(root).isNotEmpty()) add(IntentTag.PROTECTION)
        if (reshufflesItselfIntoPlay(root)) add(IntentTag.PROTECTION)
        // "Exile up to two target creatures you control, then return those cards to the battlefield"
        // (Displace, Ghostly Flicker, Illusionist's Stratagem) as a gather → exile → return pipeline:
        // the blink [EffectWalker.blinkMoves] reads in its single-move spelling, a save and an ETB re-buy.
        if (TargetPolarityAnalyzer.blinksChosenTargets(root)) add(IntentTag.PROTECTION)
        // Exile it, its owner may cast it again (Airbend, Release to the Wind): a bounce that skips
        // the hand, so it reads as a bounce's MoveToZone does in [tagsOf] — tempo removal.
        if (TargetPolarityAnalyzer.ownerRecastsChosenTargets(root)) add(IntentTag.REMOVAL)
        if (TargetPolarityAnalyzer.ownersPutTargetsOnTop(root)) add(IntentTag.REMOVAL)
        // readingLeaves opens the reflexive payoff but discards its composite boundary. Keep
        // composition readings here too: Escape Protocol's exile-and-return is one blink.
        EffectWalker.payoffLeaves(root).filterIsInstance<ReflexiveTriggerEffect>().forEach {
            addAll(pipelineTags(it.reflexiveEffect))
        }
    }

    /**
     * What a static "you may cast spells from among cards exiled with this permanent"
     * ([GrantMayCastFromLinkedExile]) makes of the cards [scripts] put in that pile — the reading
     * [pileFillTags] hands an exile into the pile. Empty when no face carries the grant.
     *
     * A pile it can cast from on any later turn is [IntentTag.DRAW]: the cards wait in exile instead
     * of in hand, as a lasting impulse grant's do ([isLastingImpulse]). One it can only cast from on
     * the turn the cards arrive ([GrantMayCastFromLinkedExile.exiledThisTurnOnly]) is not — cards
     * that must be spent before cleanup are not banked. Cast without paying the mana cost, either
     * one is [IntentTag.FREE_SPELL].
     */
    fun pileCastTags(scripts: List<CardScript>): Set<IntentTag> = buildSet {
        addAll(pilePermissionTags(scripts.flatMap { it.staticAbilities }))
        // The same permission on an emblem the card gives us ("you may play cards exiled with
        // Tibalt, Cosmic Impostor") opens the pile its other abilities fill.
        for (script in scripts) for (slot in EffectWalker.slots(script)) addAll(pilePermissionTags(emblemStatics(slot.effect)))
        if (banksOwnLibraryForHand(scripts)) add(IntentTag.DRAW)
        if (banksLibrariesForBattlefield(scripts)) add(IntentTag.FREE_SPELL)
        // "{X}, {T}: Copy the exiled card. You may cast the copy without paying its mana cost"
        // (Isochron Scepter, Elite Arcanist): an ability casting the pile — or copies of it — for
        // free makes every card put there a banked [IntentTag.FREE_SPELL].
        for (script in scripts) for (slot in EffectWalker.slots(script)) {
            val leaves = throughPlayerLoops(EffectWalker.leaves(slot.effect)) { EffectWalker.payoffLeaves(it) }
            addAll(linkedCastTags(leaves))
        }
    }

    /** What the pile permissions among [statics] make of the source's exile pile — see [pileCastTags]. */
    private fun pilePermissionTags(statics: List<StaticAbility>): Set<IntentTag> = buildSet {
        // "During your turn, if an opponent lost life this turn, you may … cast spells from among
        // cards exiled with this" (Theater of Horrors): a condition on the grant is still the grant.
        val grants = statics.map { (it as? ConditionalStaticAbility)?.ability ?: it }
        for (grant in grants.filterIsInstance<GrantMayCastFromLinkedExile>()) {
            if (!grant.exiledThisTurnOnly) add(IntentTag.DRAW)
            if (grant.withoutPayingManaCost) add(IntentTag.FREE_SPELL)
        }
        // "You may play cards exiled with this creature" (Evendo Brushrazer): the play-permission
        // spelling of the same grant, its pile named by `exiledWithSource()` in the filter. A
        // condition on it ("during your turn, as long as …") is still the grant, as above.
        val playsThePile = grants.filterIsInstance<MayPlayCardsFromExile>()
            .any { Zone.EXILE in it.zones && namesLinkedPile(it.filter) }
        if (playsThePile) add(IntentTag.DRAW)
    }

    /** The statics of every emblem [effect] gives its controller. */
    private fun emblemStatics(effect: Effect): List<StaticAbility> =
        EffectWalker.payoffLeaves(effect).filterIsInstance<CreatePermanentEmblemEffect>().flatMap { it.ownedStaticAbilities }

    /**
     * [leaves] with every loop over players opened onto its body's [walk]: "each player exiles the
     * top three cards of their library" (Knowledge Pool's imprint) fills the pile one player at a
     * time, and "that player exiles it … may cast a spell from among other cards exiled with this"
     * casts from it in the triggering player's frame. Who the body's `you` is changes nothing about
     * the pile the cards go into or come out of.
     */
    private fun throughPlayerLoops(leaves: List<Effect>, walk: (Effect) -> List<Effect>): List<Effect> =
        leaves.flatMap { leaf ->
            if (leaf is ForEachEffect && leaf.space is IterationSpace.Players) throughPlayerLoops(walk(leaf.body), walk)
            else listOf(leaf)
        }

    /** How the controller can use the cards or copies gathered from this source's linked pile. */
    private fun linkedCastTags(leaves: List<Effect>): Set<IntentTag> {
        if (leaves.none { it is CastFromCollectionWithoutPayingCostEffect || it is GrantMayPlayFromExileEffect }) {
            return emptySet()
        }
        val pile = linkedPile(leaves, includeCopies = true)
        if (pile.isEmpty()) return emptySet()
        return buildSet {
            for (leaf in leaves) when (leaf) {
                is CastFromCollectionWithoutPayingCostEffect -> if (leaf.from in pile) {
                    if (!leaf.payManaCost) add(IntentTag.FREE_SPELL)
                    else if (leaf.caster == Chooser.Controller) add(IntentTag.IMPULSE)
                }
                is GrantMayPlayFromExileEffect -> if (leaf.from in pile && grantsToUs(leaf)) add(IntentTag.IMPULSE)
                else -> Unit
            }
        }
    }

    /** Whether [filter] (or one of its `or` branches) is "cards exiled with this" ([StatePredicate.ExiledWithSource]). */
    internal fun namesLinkedPile(filter: GameObjectFilter): Boolean =
        StatePredicate.ExiledWithSource in filter.statePredicates || filter.anyOf.any(::namesLinkedPile)

    /**
     * Whether [scripts] stock their linked-exile pile only off **their controller's own library
     * top** and have an ability that puts the pile into a hand — "whenever this attacks, exile the
     * top card of your library face down … sacrifice this: put all cards exiled with this into their
     * owners' hands" (Bomat Courier). The cards are ours, so "their owners' hands" is our hand: the
     * pile is a draw banked in exile, which the fill ([pileFillTags]) and the release
     * ([pileReleaseTags]) both read as [IntentTag.DRAW].
     *
     * Our own hand set aside in the same pile (Moonring Mirror's swap) comes back to us too, and an
     * exile that replaces our draw (Asmodeus the Archfiend) fills it like a trigger would.
     *
     * Conservative like [stashesOwnCards]: any other way of filling the pile — a single-card or
     * spell exile, exile-until-leaves, a zone-change redirect, a top-of-library exile that can reach
     * another player's library — may hand an opponent their own card back, and answers false.
     */
    private fun banksOwnLibraryForHand(scripts: List<CardScript>): Boolean =
        banksLibraryTop(scripts, Zone.HAND) { it == Player.You }

    /**
     * Whether [scripts] stock their linked-exile pile only off library tops that include **ours**
     * and have an ability that puts the pile's cards onto the battlefield — "{T}: Each player exiles
     * the top card of their library face down … Sacrifice this: each player … puts all permanent
     * cards among them onto the battlefield" (Pyxis of Pandemonium). Our share of the pile enters
     * under our control without its mana cost being paid: a banked [IntentTag.FREE_SPELL], which
     * the fill ([pileFillTags]) and the release ([pileReleaseTags]) both read. Every player's share
     * comes back to them alike, so the symmetry costs us nothing we gain.
     */
    private fun banksLibrariesForBattlefield(scripts: List<CardScript>): Boolean =
        banksLibraryTop(scripts, Zone.BATTLEFIELD) { it == Player.You || it == Player.Each }

    /**
     * Whether every filler of [scripts]' linked-exile pile is a library top [whose] accepts and some
     * ability moves the pile to [releaseZone]. Conservative: any other way of filling the pile — a
     * single-card or spell exile, exile-until-leaves, a zone-change redirect, another player's
     * library alone — answers false.
     */
    private fun banksLibraryTop(scripts: List<CardScript>, releaseZone: Zone, whose: (Player) -> Boolean): Boolean {
        var filled = false
        var released = false
        for (script in scripts) {
            if (script.replacementEffects.any {
                    (it is RedirectZoneChange && it.linkToSource) || (it is RedirectZoneChangeWith && it.linkToSource)
                }
            ) return false
            val drawReplacements = script.replacementEffects.filterIsInstance<ReplaceDrawWith>().map { it.replacementEffect }
            for (effect in EffectWalker.slots(script).map { it.effect } + drawReplacements) {
                val leaves = EffectWalker.payoffLeaves(effect)
                val ownTop = collectionsFromTop(leaves, whose = whose)
                val ownHand = if (releaseZone != Zone.HAND) emptySet() else {
                    closedCollections(leaves) { (it as? CardSource.FromZone)?.let { s -> s.zone == Zone.HAND && s.player == Player.You } == true }
                }
                for (leaf in leaves) when {
                    leaf is MoveCollectionEffect && leaf.linkToSource -> when (leaf.from) {
                        in ownTop -> filled = true
                        !in ownHand -> return false
                    }
                    leaf is MoveToZoneEffect && leaf.linkToSource -> return false
                    leaf is ExileUntilLeavesEffect -> return false
                    leaf is ExileTargetSpellEffect && leaf.linkToSource -> return false
                }
                if (releasesPile(leaves, releaseZone)) released = true
            }
        }
        return filled && released
    }

    private fun banksForReturn(leaves: List<Effect>, source: CardDefinition): Boolean {
        // Purgatory stores a dead creature until a later ability can put it back.
        if (leaves.none { it is MoveCollectionEffect && it.linkToSource }) return false
        val dead = closedCollections(leaves) { it == CardSource.Entity(EffectTarget.TriggeringEntity) }
        return leaves.any { it is MoveCollectionEffect && it.linkToSource && it.from in dead &&
            (it.destination as? CardDestination.ToZone)?.zone == Zone.EXILE } &&
            leaves.any { it is FilterCollectionEffect && StatePredicate.InZone(Zone.GRAVEYARD) in it.filter.statePredicates } &&
            source.script.triggeredAbilities.any { releasesPile(gateInteriorLeaves(it.effect), Zone.BATTLEFIELD) }
    }

    /** Whether [leaves] gather the source's linked-exile pile and move those cards to [zone]. */
    private fun releasesPile(leaves: List<Effect>, zone: Zone): Boolean {
        val pile = linkedPile(leaves)
        if (pile.isEmpty()) return false
        return leaves.any { leaf ->
            (leaf is MoveCollectionEffect && leaf.from in pile &&
                (leaf.destination as? CardDestination.ToZone)?.zone == zone) ||
                // One card at a time (Expert-Level Safe).
                (leaf is ForEachEffect && (leaf.space as? IterationSpace.Collection)?.collection in pile &&
                    EffectWalker.payoffLeaves(leaf.body).any {
                        it is MoveToZoneEffect && it.target == EffectTarget.IterationEntity && it.destination == zone
                    })
        }
    }

    /**
     * The release half of [banksOwnLibraryForHand]: an ability putting the pile into a hand when
     * [pileCast] says the pile is a banked draw — or onto the battlefield when it is a banked free
     * permanent ([banksLibrariesForBattlefield]). A pile the card may cast from ([pileCastTags]'s
     * grant) is ours to cast too, so handing it over is the same draw.
     */
    private fun pileReleaseTags(root: Effect, pileCast: Set<IntentTag>): Set<IntentTag> = buildSet {
        val leaves = readingLeaves(root)
        // Moving the previously exiled cards to the bottom ends an exile-until-leaves
        // without returning them (Trial of a Time Lord). The vote gates the outcome.
        val moves = leaves.filterIsInstance<MoveCollectionEffect>()
        if (leaves.any { it is VoteEffect } && moves.any {
                it.destination == CardDestination.ToZone(Zone.LIBRARY, Player.You, ZonePlacement.Bottom) &&
                    it.from in linkedPile(leaves)
            }) add(IntentTag.REMOVAL)
        val returns = moves.filter { it.underOwnersControl &&
            (it.destination as? CardDestination.ToZone)?.zone == Zone.BATTLEFIELD }
        if (returns.isNotEmpty()) {
            // Exchanging the last cast creature for the new arrival delays both sides'
            // creatures. It doesn't permanently remove the occupant of the pile.
            val entering = closedCollections(leaves) { it == CardSource.Entity(EffectTarget.TriggeringEntity) }
            if (moves.any { it.linkToSource && it.from in entering &&
                    (it.destination as? CardDestination.ToZone)?.zone == Zone.EXILE } &&
                returns.any { it.from in linkedPile(leaves) }) add(IntentTag.SYMMETRIC_RULE)
            // Blinking a previously recorded permanent back to its owner ends our
            // control of it. Returning marked exiled cards instead recovers them.
            val recorded = closedCollections(leaves) { it is CardSource.SourceLinkedBattlefield }
            val marked = closedCollections(leaves) { source ->
                source is CardSource.FromZone && source.zone == Zone.EXILE && source.player == Player.Each &&
                    source.filter.statePredicates.any { it is StatePredicate.HasCounter }
            }
            if (returns.any { it.from in recorded }) add(IntentTag.CONTROL_TRANSFER)
            if (returns.any { it.from in marked }) add(IntentTag.RECURSION)
        }
        if (IntentTag.DRAW in pileCast && releasesPile(leaves, Zone.HAND)) add(IntentTag.DRAW)
        // The battlefield release of a banked pile (Pyxis of Pandemonium): see [banksLibrariesForBattlefield].
        if (IntentTag.FREE_SPELL in pileCast && releasesPile(leaves, Zone.BATTLEFIELD)) add(IntentTag.FREE_SPELL)
    }

    /**
     * "Exile the top two cards of target opponent's library" into a pile this permanent can cast
     * from (Maralen, Fae Ascendant; Theater of Horrors; Rona, Disciple of Gix; Jacob Hauken): a
     * gather off any player's library top, moved to exile linked to the source. The move alone is
     * plumbing; with the card's own cast-from-the-pile grant it is what [pileCast] says the pile is
     * worth ([pileCastTags]) — the impulse draw split across two abilities.
     */
    private fun pileFillTags(root: Effect, pileCast: Set<IntentTag>): Set<IntentTag> {
        // A creature can be given both the pile and the ability to cast its contents
        // (Massimo). Only follow grants to the very permanent that received the cards.
        val stages = readingLeaves(root)
        if (stages.any { it is LinkCollectionToPermanentEffect }) {
            val chosen = closedCollections(stages) { it == CardSource.ChosenTargets }
            val holders = stages.filterIsInstance<LinkCollectionToPermanentEffect>()
                .filter { it.from in chosen }.map { it.permanent }
            val granted = stages.filterIsInstance<GrantTriggeredAbilityEffect>().filter { it.target in holders }
                .flatMap { linkedCastTags(EffectWalker.payoffLeaves(it.ability.effect)) }
            if (granted.isNotEmpty()) return granted.toSet()
        }
        if (pileCast.isEmpty()) return emptySet()
        val leaves = throughPlayerLoops(stages) { readingLeaves(it) }
        val fromAnyTop = collectionsFromTop(leaves) { true }
        val fillsThePile = leaves.any {
            it is MoveCollectionEffect && it.linkToSource && it.from in fromAnyTop &&
                (it.destination as? CardDestination.ToZone)?.zone == Zone.EXILE
        }
        if (fillsThePile) return pileCast
        // "When this enters, you may exile an instant card from your hand" (Elite Arcanist,
        // Isochron Scepter's imprint): a card of our own hand banked in the pile is no new card —
        // not [IntentTag.DRAW] — but a free cast stored for later when the pile is cast for free.
        if (IntentTag.FREE_SPELL !in pileCast) return emptySet()
        val ownHand = closedCollections(leaves) { (it as? CardSource.FromZone)?.let { s -> s.zone == Zone.HAND && s.player == Player.You } == true }
        val banksOwnHand = leaves.any {
            it is MoveCollectionEffect && it.linkToSource && it.from in ownHand &&
                (it.destination as? CardDestination.ToZone)?.zone == Zone.EXILE
        }
        return if (banksOwnHand) setOf(IntentTag.FREE_SPELL) else emptySet()
    }

    /**
     * "That player reveals a card at random from their hand" (Merfolk Spy, Hired Torturer): cards
     * gathered from a hand that isn't its controller's and only revealed — moved nowhere. Nothing
     * changes hands; the payoff is the better-informed play [IntentTag.HIDDEN_INFO] reads, which no
     * board simulation sees. A pipeline that also moves those cards (a discard, an exile) is the
     * disruption [handDisruptionTags] reads instead.
     */
    private fun revealsAnotherHand(leaves: List<Effect>): Boolean {
        val hand = closedCollections(leaves) { (it as? CardSource.FromZone)?.let { s -> s.zone == Zone.HAND && s.player != Player.You } == true }
        if (hand.isEmpty()) return false
        if (leaves.any { it is MoveCollectionEffect && it.from in hand }) return false
        return leaves.any { it is RevealCollectionEffect && it.from in hand }
    }

    /**
     * "Look at the top card of target player's library" (Merfolk Observer, Mishra's Bauble): cards
     * gathered off a library top — no mill, scry or surveil — and moved nowhere. Nothing changes
     * zones; the payoff is knowing the next draw, the better-informed play [IntentTag.HIDDEN_INFO]
     * reads. A pipeline that moves those cards on is a dig, a mill or card selection, read elsewhere.
     */
    private fun looksAtLibraryTop(leaves: List<Effect>): Boolean {
        val top = closedCollections(leaves) {
            (it as? CardSource.TopOfLibrary)?.let { s -> !s.isMill && !s.isScry && !s.isSurveil } == true
        }
        if (top.isEmpty()) return false
        return leaves.none { it is MoveCollectionEffect && it.from in top }
    }

    /** Whether every payoff step of [effect] is its holder sacrificing itself ("sacrifice it"). */
    private fun sacrificesItsHolder(effect: Effect): Boolean {
        val leaves = EffectWalker.payoffLeaves(effect)
        return leaves.isNotEmpty() && leaves.all { it is SacrificeTargetEffect && it.target == EffectTarget.Self }
    }

    /**
     * Whether a granted trigger is a cost on the permanent holding it: one that only hurts it, or does
     * unless its controller pays — "sacrifice this creature unless you pay {1}" (Magus of the
     * Tabernacle), "destroy this creature unless you pay {1}" (The Tabernacle at Pendrell Vale).
     */
    private fun taxesItsHolder(ability: TriggeredAbility): Boolean {
        val harm = (ability.effect as? PayOrSufferEffect)?.suffer ?: ability.effect
        return harm is SacrificeSelfEffect || sacrificesItsHolder(harm) ||
            TargetPolarityAnalyzer.grantedTriggerPolarity(ability.copy(effect = harm)) == TargetPolarity.HARMFUL
    }

    /**
     * "Sacrifice this unless you …": a cost its holder's controller meets or loses it to, written as a
     * pay-or-suffer (Coral Net's grant) or as an optional action with the sacrifice for declining
     * (Gurzigost's upkeep).
     */
    internal fun sacrificesUnlessPaid(effect: Effect): Boolean {
        fun ours(player: EffectTarget?) = player == EffectTarget.Controller || player == EffectTarget.PlayerRef(Player.You)
        val unpaid = when (effect) {
            is PayOrSufferEffect -> effect.suffer.takeIf { ours(effect.player) }
            is GatedEffect -> effect.otherwise.takeIf {
                (effect.gate is Gate.MayPay || effect.gate is Gate.MayDecide) &&
                    (effect.decisionMaker == null || ours(effect.decisionMaker))
            }
            else -> null
        } ?: return false
        return unpaid is SacrificeSelfEffect || sacrificesItsHolder(unpaid)
    }

    private fun linkedPile(leaves: List<Effect>, includeCopies: Boolean = false): Set<String> =
        closedCollections(leaves, includeCopies) { it is CardSource.FromLinkedExile }

    /** The collections [leaves] gather from a source [accepts], with everything derived from them. */
    private fun closedCollections(
        leaves: List<Effect>,
        includeCopies: Boolean = false,
        accepts: (CardSource) -> Boolean
    ): Set<String> {
        val names = leaves.mapNotNullTo(HashSet()) { leaf -> (leaf as? GatherCardsEffect)?.takeIf { accepts(it.source) }?.storeAs }
        return expandDerivedCollections(leaves, names, includeCopies)
    }

    /** Expand [names] in place to include downstream slots, optionally following copied cards too. */
    internal fun expandDerivedCollections(
        leaves: List<Effect>,
        names: MutableSet<String>,
        includeCopies: Boolean = false
    ): Set<String> {
        if (names.isEmpty()) return names
        do {
            val before = names.size
            for (leaf in leaves) {
                names += derivedCollections(leaf, names)
                if (includeCopies && leaf is CopyCollectionIntoCollectionEffect && leaf.from in names) names += leaf.storeAs
            }
        } while (names.size != before)
        return names
    }

    /**
     * Whether everything [scripts] exile "with this" is their controller's own: every pile filler is
     * a single-target exile aimed only at "… you control" ("{2}, {T}: Exile target creature you
     * control" — Endless Sands, Safe Haven), or the spell's own "exile any number of … from your
     * hand / graveyard" discount cost, which only ever takes the caster's cards (Gorex, the
     * Tombshell), or a pipeline exile of cards gathered from our own hand, library or graveyard (Bane
     * Alley Broker). Such a pile holds our own cards, so returning it "under its owner's control" or to
     * "its owner's hand" brings them back to us ([regrowthTags]).
     *
     * Conservative: any other way of filling the pile — a group exile, a pipeline exile of anything else, exile-until-leaves,
     * an exiled spell, a zone-change redirect — may reach another player's cards and answers false.
     */
    fun stashesOwnCards(scripts: List<CardScript>): Boolean {
        var filled = false
        for (script in scripts) {
            if (script.additionalCosts.any { it is AdditionalCost.AnyNumberForCostReduction && it.action == PermanentCostAction.EXILE }) {
                filled = true
            }
            if (script.replacementEffects.any {
                    (it is RedirectZoneChange && it.linkToSource) || (it is RedirectZoneChangeWith && it.linkToSource)
                }
            ) return false
            for (slot in EffectWalker.slots(script)) {
                val leaves = EffectWalker.leaves(slot.effect)
                // Cards gathered from our own hand, library or graveyard are ours whoever ends up
                // controlling the pile ("draw a card, then exile a card from your hand face down" —
                // Bane Alley Broker). The battlefield is left out: a permanent we control may be
                // borrowed.
                val ownCards by lazy {
                    closedCollections(leaves) { source ->
                        when (source) {
                            is CardSource.FromZone -> source.player == Player.You &&
                                source.zone in setOf(Zone.HAND, Zone.LIBRARY, Zone.GRAVEYARD)
                            is CardSource.TopOfLibrary -> source.player == Player.You
                            else -> false
                        }
                    }
                }
                for (leaf in leaves) {
                    when {
                        leaf is MoveToZoneEffect && leaf.linkToSource -> {
                            if (!TargetPolarityAnalyzer.targetsOwnSide(leaf.target, slot.targets)) return false
                            filled = true
                        }
                        leaf is MoveCollectionEffect && leaf.linkToSource -> {
                            if (leaf.from !in ownCards) return false
                            filled = true
                        }
                        leaf is ExileUntilLeavesEffect -> return false
                        leaf is ExileTargetSpellEffect && leaf.linkToSource -> return false
                    }
                }
            }
        }
        return filled
    }

    /**
     * Whether everything [scripts] exile "with this" is an opponent's card out of a hidden or
     * graveyard zone — "target opponent reveals their hand … exile that card" (Tidehollow Sculler,
     * Deep-Cavern Bat, Kitesail Freebooter's pipeline spelling): every pile filler is a pipeline
     * exile of cards gathered from the hand, library or graveyard of an opponent (a `TargetOpponent`
     * slot, an opponent, or each opponent). Returning such a pile "to its owner's hand" hands the
     * opponent their card back — the release that ends the disruption the entry read as, never card
     * advantage for us. The mirror of [stashesOwnCards]; a pile of our own (Hoarding Dragon's tutor)
     * answers false, so its return to hand stays a payoff to read.
     *
     * Conservative: any other way of filling the pile answers false.
     */
    fun stashesOpponentsCards(scripts: List<CardScript>): Boolean {
        var filled = false
        for (script in scripts) {
            if (script.additionalCosts.any { it is AdditionalCost.AnyNumberForCostReduction && it.action == PermanentCostAction.EXILE }) {
                return false
            }
            if (script.replacementEffects.any {
                    (it is RedirectZoneChange && it.linkToSource) || (it is RedirectZoneChangeWith && it.linkToSource)
                }
            ) return false
            for (slot in EffectWalker.slots(script)) {
                val leaves = EffectWalker.leaves(slot.effect)
                fun opponent(player: Player): Boolean = when (player) {
                    Player.AnOpponent, Player.EachOpponent, Player.TargetOpponent, Player.ChosenOpponent -> true
                    is Player.BoundVariable -> slot.targets.firstOrNull { it.id == player.name } is TargetOpponent
                    is Player.ContextPlayer -> slot.targets.getOrNull(player.index) is TargetOpponent
                    else -> false
                }
                val opponentsCards by lazy {
                    closedCollections(leaves) { source ->
                        source is CardSource.FromZone && opponent(source.player) &&
                            source.zone in setOf(Zone.HAND, Zone.LIBRARY, Zone.GRAVEYARD)
                    }
                }
                for (leaf in leaves) {
                    when {
                        leaf is MoveCollectionEffect && leaf.linkToSource -> {
                            if (leaf.from !in opponentsCards) return false
                            filled = true
                        }
                        leaf is MoveToZoneEffect && leaf.linkToSource -> return false
                        leaf is ExileUntilLeavesEffect -> return false
                        leaf is ExileTargetSpellEffect && leaf.linkToSource -> return false
                    }
                }
            }
        }
        return filled
    }

    /**
     * "Return all nonland permanent cards from your graveyard to the battlefield" (Return to the
     * Light Realms), "return up to two creature cards from your graveyard to your hand" — a gather
     * from **our own graveyard** whose cards, or the ones picked from among them, are moved onto the
     * battlefield, into our hand or onto our library's top — reads as [IntentTag.RECURSION], as the single-card
     * `MoveToZoneEffect` spelling of the same return does in [tagsOf].
     *
     * The source's linked-exile pile counts as that stock too, onto our battlefield only: "put a
     * creature card exiled with this permanent onto the battlefield under your control" (Tomb of the
     * Dusk Rose).
     *
     * Only our graveyard, every graveyard, or that pile — and only to our side. "Put a creature card from a
     * graveyard onto the battlefield under your control" (Entering, Victor) can take back our own, as the
     * single-card "target creature card from a graveyard" (Rise from the Grave) reads — but only onto our
     * battlefield under our control: every graveyard returned to its owners (Living Death) is a reset.
     * Reanimating only an opponent's creature is a steal, and a graveyard exiled is graveyard hate, both read
     * (or not) elsewhere.
     *
     * "Under its owner's control" hands the pile back to whoever owned each card — a release, not a
     * recursion — unless [ownPile]: the card only ever stashes its controller's own cards there
     * ([stashesOwnCards]: Endless Sands, Safe Haven, Gorex), so the cards coming back — onto the
     * battlefield or into hand — are ours.
     */
    /**
     * Whether [root] gathers from **our own graveyard** and its [regrowthTags] reading returns those
     * cards to us — "return a card at random from your graveyard to your hand" (Fossil Find). Narrower
     * than [IntentTag.RECURSION] in [pipelineTags], which also covers graveyard refills into the
     * library, linked-exile releases and every-graveyard reanimation.
     */
    internal fun regrowsOwnGraveyard(root: Effect): Boolean =
        readingLeaves(root).any { leaf ->
            val source = (leaf as? GatherCardsEffect)?.source as? CardSource.FromZone
            source != null && source.zone == Zone.GRAVEYARD && source.player == Player.You
        } && IntentTag.RECURSION in regrowthTags(root)

    /**
     * "Choose a land that player controls … the chosen permanents phase out" (Equipoise): another
     * player's permanents gone until they untap — the tempo a tapper buys. Every player's board
     * phasing out at once (Teferi's Realm) is a symmetric reset, never this.
     */
    private fun phasesOutAnotherPlayersBoard(leaves: List<Effect>): Boolean {
        val theirs = leaves.mapNotNullTo(HashSet()) { leaf ->
            (leaf as? GatherCardsEffect)?.takeIf {
                val player = (it.source as? CardSource.BattlefieldMatching)?.player
                player == Player.TargetPlayer || player in OPPONENT_PLAYERS
            }?.storeAs
        }
        if (theirs.isEmpty()) return false
        expandDerivedCollections(leaves, theirs)
        return leaves.any { it is PhaseOutEffect && it.collectionName in theirs }
    }

    /** Payoffs whose side or meaning depends on the slot's targets or on the source's own rules. */
    private fun contextualTags(
        source: CardDefinition?,
        leaves: List<Effect>,
        requirements: List<TargetRequirement>,
    ): Set<IntentTag> = buildSet {
        addAll(markerCounterTags(source, leaves, requirements))
        // The Fourteenth Doctor stocks the exact zone its copy replacement reads on entry.
        // Self-mill by itself earns neither a copy nor an opponent-mill payoff.
        if (source?.script?.replacementEffects?.any {
                it is EntersAsCopy && it.copyFromZone == Zone.GRAVEYARD &&
                    StatePredicate.PutIntoGraveyardFromLibraryThisTurn in it.copyFilter.statePredicates
            } == true
        ) {
            val top = collectionsFromTop(leaves) { it == Player.You }
            if (leaves.any {
                    it is MoveCollectionEffect && it.from in top && it.destination == CardDestination.ToZone(Zone.GRAVEYARD)
                }) add(IntentTag.PERMANENT_COPY)
        }
        // A roll can enable the source's own "whenever you roll" combat abilities.
        // Read the actual grants, without treating every roll as a combat trick.
        if (source != null && leaves.any { it is com.wingedsheep.sdk.scripting.effects.RollDiceEffect &&
                !it.planar && it.player == EffectTarget.Controller }) {
            for (ability in source.script.triggeredAbilities) {
                val trigger = ability.trigger as? EventPattern.DieRolledEvent ?: continue
                if (trigger.player != Player.You) continue
                for (grant in readingLeaves(ability.effect).filterIsInstance<GrantKeywordEffect>()) {
                    if (grant.target == EffectTarget.Self) addAll(keywordTags(grant.keyword))
                }
            }
        }
        for (effect in leaves.filterIsInstance<AmplifyDamageThisTurnEffect>()) {
            // Doubling a chosen source can amplify one of ours without amplifying theirs.
            val target = effect.onlyFromSource ?: continue
            if (effect.multiplier > 1 && effect.appliesTo == EventPattern.DamageEvent() &&
                TargetPolarityAnalyzer.ownSideCanFill(target, requirements)
            ) add(IntentTag.DAMAGE_AMPLIFIER)
        }
        for (loop in leaves.filterIsInstance<ForEachEffect>()) {
            val player = (loop.space as? IterationSpace.Players)?.players ?: continue
            val opponent = player in OPPONENT_PLAYERS ||
                (player is Player.BoundVariable && requirements.any { it.id == player.name && it is TargetOpponent })
            if (opponent && visitedPlayerLosesLifeOrPermanents(loop.body)) {
                add(IntentTag.DAMAGE_TO_PLAYERS)
                add(IntentTag.REMOVAL)
            }
            // In an upkeep loop "you" is the player whose lands were kept tapped.
            // Their selected untap is the exception to the same source's untap lock.
            if (player != Player.TriggeringPlayer || source == null) continue
            val body = EffectWalker.leaves(loop.body)
            val gather = body.filterIsInstance<GatherCardsEffect>().singleOrNull() ?: continue
            val pool = gather.source as? CardSource.BattlefieldMatching ?: continue
            val pick = body.filterIsInstance<SelectFromCollectionEffect>().singleOrNull() ?: continue
            if (pool.player == Player.You && gather.storeAs == pick.from &&
                body.any { it is TapUntapEffect && !it.tap && it.target == EffectTarget.PipelineTarget(pick.storeSelected) } &&
                source.script.staticAbilities.any {
                    it is GrantKeyword && it.keyword == AbilityFlag.DOESNT_UNTAP.name && it.filter == pool.group
                }
            ) add(IntentTag.UNTAP_LOCK)
        }
        // targetGroupMember binds each untap to its declaration, including X targets.
        // A noncreature artifact can provide mana or another tap activation (Synod Artificer).
        for (untap in leaves.filterIsInstance<TapUntapEffect>()) {
            val slot = (untap.target as? EffectTarget.BoundVariable)?.name ?: continue
            val target = requirements.singleOrNull { it.id == slot } as? TargetObject ?: continue
            if (!untap.tap && target.filter.baseFilter == GameObjectFilter.Artifact.notCreature()) {
                add(IntentTag.RAMP)
            }
        }
        // A land that buys back its own tap for mana (Forsaken City).
        if (source?.isLand == true && source.script.activatedAbilities.any { it.isManaAbility } &&
            leaves.any { it is TapUntapEffect && !it.tap && it.target == EffectTarget.Self }
        ) add(IntentTag.RAMP)
        if (TargetPolarityAnalyzer.flashbackTutorSlot(leaves, requirements) != null) add(IntentTag.TUTOR)
        // The upkeep choice determines which permanents escape the source's normal untap cap.
        if (EffectWalker.untapSelection(leaves)?.chooser == Chooser.TriggeringPlayer &&
            source?.script?.staticAbilities?.any { it is UntapLimitPerStep && it.players == Player.Each } == true
        ) add(IntentTag.UNTAP_LOCK)
        fun ourGraveyard(target: EffectTarget): Boolean {
            val filter = slotOf(target, requirements)?.let(TargetPolarityAnalyzer::objectFilter) ?: return false
            return filter.zone == Zone.GRAVEYARD && !filter.isUnion && TargetPolarityAnalyzer.ownGraveyardOnly(filter)
        }
        // Encore makes copies, unearth returns the original. As with a static grant, read the
        // activation itself only when our graveyard supplies the card that gets to activate it.
        fun readGrant(grant: GrantActivatedAbilityEffect) {
            val ability = grant.ability
            if (ability.activateFromZone == Zone.GRAVEYARD && !ability.isManaAbility) {
                addAll(effectTags(ability.effect, ability.targetRequirements))
            }
        }
        for (leaf in leaves) when (leaf) {
            is GrantActivatedAbilityEffect -> if (ourGraveyard(leaf.target)) readGrant(leaf)
            is ForEachEffect -> {
                val space = leaf.space as? IterationSpace.Collection ?: continue
                val grants = EffectWalker.payoffLeaves(leaf.body).filterIsInstance<GrantActivatedAbilityEffect>()
                if (grants.isEmpty()) continue
                val ours = closedCollections(leaves) {
                    it is CardSource.FromZone && it.zone == Zone.GRAVEYARD && it.player == Player.You
                }
                if (space.collection in ours) grants.filter { it.target == EffectTarget.IterationEntity }.forEach(::readGrant)
            }
            is GrantSuspendEffect -> if (ourGraveyard(leaf.target)) {
                add(IntentTag.RECURSION)
                add(IntentTag.FREE_SPELL)
            }
            is PhaseOutEffect -> {
                val cards = leaf.collectionName ?: continue
                // A delayed phase-out of "those planeswalkers" saves the targets we chose.
                if (requirements.isNotEmpty() && requirements.all(TargetPolarityAnalyzer::isOwnSide) &&
                    cards in closedCollections(leaves) { it == CardSource.ChosenTargets }
                ) add(IntentTag.PROTECTION)
                // Phasing out the rest of the battlefield under a ban on phasing in takes
                // opposing permanents out of play for as long as the source remains.
                if (source?.script?.staticAbilities?.contains(com.wingedsheep.sdk.scripting.CantPhaseIn) == true &&
                    boardGroups(leaves, eachPlayer = null).first[cards] == true
                ) {
                    add(IntentTag.NEUTRALIZE)
                    add(IntentTag.SWEEPER)
                }
            }
            else -> Unit
        }
    }

    /**
     * "You may pay {U}. If you don't, destroy target Knight" (Knight of the Mists): our own payment
     * calls off what would be done to a chosen permanent. The card is for that removal; paying only
     * matters when the sole legal target is ours.
     */
    internal fun sparesAChosenPermanent(leaf: PayOrSufferEffect): Boolean {
        val target = EffectWalker.payoffLeaves(leaf.suffer).filterIsInstance<MoveToZoneEffect>().singleOrNull()?.target
        return leaf.player == EffectTarget.Controller &&
            (target is EffectTarget.ContextTarget || target is EffectTarget.BoundVariable)
    }

    // Mana can prevent the payoff but doesn't change what the card does or who benefits.
    internal fun unlessManaPaid(offer: AnyPlayerMayPayEffect): Effect? =
        offer.consequenceIfNonePaid?.takeIf {
            offer.consequence == null && offer.storePayerAs == null && (offer.cost as? PayCost.Atom)?.atom is CostAtom.Mana
        }

    internal fun controllerCanPay(offer: PayOrSufferEffect): Boolean {
        if (offer.player == EffectTarget.TargetController) return true
        val payer = (offer.player as? EffectTarget.PlayerRef)?.player as? Player.ControllerOf ?: return false
        return payer.entity is EffectTarget.BoundVariable || payer.entity is EffectTarget.ContextTarget
    }

    /** A card in a collection can be a recipient, a source of keywords, or the basis of a count. */
    private fun collectionPayoffTags(root: Effect): Set<IntentTag> = buildSet {
        val leaves = EffectWalker.payoffLeaves(root)
        if (leaves.none { it is GatherCardsEffect }) return@buildSet

        for (loop in leaves.filterIsInstance<ForEachEffect>()) when (val space = loop.space) {
            is IterationSpace.Collection -> {
                val equipment = closedCollections(leaves) {
                    it is CardSource.BattlefieldMatching && filterMentions(it.filter, CardPredicate.HasSubtype(Subtype.EQUIPMENT))
                }
                if (space.collection in equipment && EffectWalker.payoffLeaves(loop.body).any {
                        it is AttachToChosenHostEffect && it.attachment == EffectTarget.IterationEntity &&
                            it.hostZone == Zone.BATTLEFIELD && StatePredicate.IsSource in it.hostFilter.statePredicates
                    }) add(IntentTag.EQUIPMENT_RELOCATION)
            }
            is IterationSpace.KeywordCounterKinds -> {
                val body = EffectWalker.payoffLeaves(loop.body)
                val ours = closedCollections(body) {
                    it is CardSource.BattlefieldMatching && it.filter.controllerPredicate == ControllerPredicate.ControlledByYou
                }
                if (body.any { it is AddCountersOfChosenKindEffect && it.kindFrom == CounterKindSource.ITERATION &&
                        (it.target as? EffectTarget.PipelineTarget)?.collectionName in ours }) {
                    for (keyword in space.keywords) addAll(keywordTags(keyword.name))
                }
            }
            else -> Unit
        }
        // A +1/+1 counter for each card exiled this way is a lasting pump. Count only cards
        // downstream of the tracked exile, since an unrelated exile can just be a cost.
        for (counter in leaves.filterIsInstance<AddDynamicCountersEffect>()) {
            if (counter.target != EffectTarget.Self || counter.counterType != CounterType.PLUS_ONE_PLUS_ONE) continue
            val count = (counter.amount as? DynamicAmount.VariableReference)?.variableName ?: continue
            val exiled = leaves.mapNotNullTo(HashSet()) {
                if (it is MoveCollectionEffect && (it.destination as? CardDestination.ToZone)?.zone == Zone.EXILE)
                    it.storeMovedAs else null
            }
            if (expandDerivedCollections(leaves, exiled).any { count == "${it}_count" }) add(IntentTag.PUMP)
        }
    }

    private fun regrowthTags(root: Effect, ownPile: Boolean = false): Set<IntentTag> {
        val leaves = readingLeaves(root)
        val ourGraveyard = leaves.mapNotNullTo(HashSet()) { leaf ->
            val source = (leaf as? GatherCardsEffect)?.source ?: return@mapNotNullTo null
            leaf.storeAs.takeIf {
                when (source) {
                    is CardSource.FromZone -> source.zone == Zone.GRAVEYARD && source.player == Player.You
                    is CardSource.FromMultipleZones -> source.player == Player.You && Zone.GRAVEYARD in source.zones &&
                        source.zones.all { it == Zone.GRAVEYARD || it == Zone.HAND }
                    else -> false
                }
            }
        }
        // A delayed trigger can capture our discarded cards instead of gathering them.
        // Only the cards still in our graveyard supply this return.
        val discarded = (root as? CreateDelayedTriggerEffect)?.trigger?.event as? EventPattern.DiscardEvent
        if (discarded?.player == Player.You && discarded.batch) {
            leaves.filterIsInstance<FilterCollectionEffect>().filter {
                it.from == IterationSpace.TRIGGER_CAPTURED_COLLECTION &&
                    StatePredicate.InZone(Zone.GRAVEYARD) in it.filter.statePredicates
            }.mapTo(ourGraveyard) { it.storeMatching }
        }
        // Returning a selection straight from all graveyards to hand recovers our cards too.
        val sharedGraves = leaves.filterIsInstance<GatherCardsEffect>().filter {
            val from = it.source as? CardSource.FromZone
            from?.zone == Zone.GRAVEYARD && from.player == Player.Each
        }.map { it.storeAs }
        if (sharedGraves.isNotEmpty() && leaves.any { it is MoveCollectionEffect && it.from in sharedGraves &&
                (it.destination as? CardDestination.ToZone)?.zone == Zone.HAND }
        ) return setOf(IntentTag.RECURSION, IntentTag.SYMMETRIC_RULE)
        // A card exiled to pay the activation cost or a permanent just sacrificed
        // can also supply a body without spending a card from hand.
        val forOurBattlefield = leaves.mapNotNullTo(HashSet()) { leaf ->
            (leaf as? GatherCardsEffect)?.takeIf {
                it.source == CardSource.ExiledAsCost || it.source == CardSource.SacrificedThisWay
            }?.storeAs
        }
        // A player loop can collect the chosen graveyard cards before the return. A return
        // to hand reaches us only if we participated. A return to our side can take their cards.
        for (loop in leaves.filterIsInstance<ForEachEffect>()) {
            val players = (loop.space as? IterationSpace.Players)?.players ?: continue
            if (loop.collectCollections.isEmpty()) continue
            val graveyard = closedCollections(readingLeaves(loop.body)) {
                it is CardSource.FromZone && it.player == Player.You && it.zone == Zone.GRAVEYARD
            }
            for ((each, all) in loop.collectCollections) if (each in graveyard) {
                if (players in SYMMETRIC_PLAYERS || players == Player.You || casterLabelsPlayers(leaves, players)) {
                    ourGraveyard += all
                }
                if (players in OPPONENT_PLAYERS) forOurBattlefield += all
            }
        }
        // A discarded card or the source itself can be cast again directly through a
        // one-card collection. The payoff walk also opens explicit graveyard guards
        // (Sproutback Trudge). Paying for the card distinguishes this from a free cast.
        if (leaves.any { it is CastFromCollectionWithoutPayingCostEffect || it is GrantMayPlayFromExileEffect ||
                it is ShufflePileEffect }) {
            val recovered = closedCollections(leaves) {
                it == CardSource.Entity(EffectTarget.Self) || it == CardSource.Entity(EffectTarget.TriggeringEntity) ||
                    // The source, if it is still the card in our graveyard (Hildibrand Manderville).
                    (it is CardSource.FromZone && it.zone == Zone.GRAVEYARD && it.player == Player.You &&
                        it.filter == GameObjectFilter.Any.sourceItself())
            }
            if (leaves.any { it is CastFromCollectionWithoutPayingCostEffect && it.from in recovered &&
                    it.payManaCost && it.caster == Chooser.Controller }) return setOf(IntentTag.RECURSION)
            if (leaves.any { it is GrantMayPlayFromExileEffect && it.from in recovered && grantsToUs(it) }) {
                return setOf(IntentTag.RECURSION)
            }
            // Shuffle the dying creature into a small pile placed on top of the library.
            val piles = leaves.filterIsInstance<ShufflePileEffect>().map { it.storeAs }.filter { it in recovered }
            if (leaves.any { it is MoveCollectionEffect && it.from in piles &&
                    it.destination == CardDestination.ToZone(Zone.LIBRARY, Player.You, ZonePlacement.Top) }) {
                return setOf(IntentTag.RECURSION)
            }
        }
        // The pile this permanent exiled is a stock to bring back too, whoever owned the cards — but
        // only onto our battlefield (Tomb of the Dusk Rose). A hand is always its owner's, so
        // "return the exiled cards to their owners' hands" (Angel of Serenity, Ashiok's Erasure) can
        // hand an opponent their card back: an exile-until's release, not a recursion.
        // A pile the same resolution fills is an exile-and-return (Ghostly Flicker, Another Round):
        // a blink of what was just exiled, not a recursion of what was stored earlier.
        val fillsThePile = leaves.any { leaf ->
            (leaf is MoveCollectionEffect && leaf.linkToSource) || (leaf is MoveToZoneEffect && leaf.linkToSource)
        }
        val linkedExile = if (fillsThePile) HashSet() else
            leaves.mapNotNullTo(HashSet()) { leaf ->
                (leaf as? GatherCardsEffect)?.takeIf { it.source is CardSource.FromLinkedExile }?.storeAs
            }
        // "When enchanted creature dies, return that card to the battlefield under its owner's control"
        // (Gift of Immortality): the dying card itself, gathered as the trigger's object, put straight
        // back — the single-card `MoveToZoneEffect` return from the graveyard (Unholy Indenture) in its
        // pipeline spelling.
        // A reanimation onto our side can also choose from all graveyards or an opponent's.
        leaves.mapNotNullTo(forOurBattlefield) { leaf ->
            val source = (leaf as? GatherCardsEffect)?.source as? CardSource.FromZone ?: return@mapNotNullTo null
            leaf.storeAs.takeIf { source.zone == Zone.GRAVEYARD &&
                (source.player == Player.Each || source.player in OPPONENT_PLAYERS ||
                    source.player is Player.BoundVariable || source.player is Player.ContextPlayer) }
        }
        val triggeringCard = leaves.mapNotNullTo(HashSet()) { leaf ->
            (leaf as? GatherCardsEffect)
                ?.takeIf { (it.source as? CardSource.Entity)?.entity == EffectTarget.TriggeringEntity }?.storeAs
        }
        // A returning Aura can gather itself, then check it is still in the graveyard.
        // Only the matching output of that filter establishes this origin.
        val self = leaves.mapNotNullTo(HashSet()) { leaf ->
            (leaf as? GatherCardsEffect)?.takeIf { (it.source as? CardSource.Entity)?.entity == EffectTarget.Self }?.storeAs
        }
        // Returning our commander to hand also recovers a card outside the hand without a draw.
        val command = closedCollections(leaves) { it is CardSource.FromZone && it.zone == Zone.COMMAND && it.player == Player.You }
        if (command.isNotEmpty() && leaves.any { it is MoveCollectionEffect && it.from in command &&
                it.destination == CardDestination.ToZone(Zone.HAND) }) return setOf(IntentTag.RECURSION)
        // "Choose up to seven face-up exiled cards you own … put the chosen cards on top of your
        // library" (Mirror of Fate): our own exile is a stock to bring back too, as our graveyard is —
        // the cards come home onto our library's top, into our hand or onto our battlefield.
        val ourExile = leaves.mapNotNullTo(HashSet()) { leaf ->
            val source = (leaf as? GatherCardsEffect)?.source as? CardSource.FromZone ?: return@mapNotNullTo null
            leaf.storeAs.takeIf { source.zone == Zone.EXILE && source.player == Player.You }
        }
        if (ourGraveyard.isEmpty() && forOurBattlefield.isEmpty() && linkedExile.isEmpty() && triggeringCard.isEmpty() && self.isEmpty() &&
            ourExile.isEmpty()) return emptySet()
        fun closed(seed: MutableSet<String>): Set<String> {
            expandDerivedCollections(leaves, seed)
            return seed
        }
        expandDerivedCollections(leaves, ourGraveyard)
        val fromGraveyard = includePlayerPicks(leaves, ourGraveyard)
        val fromLinkedExile = closed(linkedExile)
        val fromOtherGraveyards = closed(forOurBattlefield)
        val fromOurExile = closed(ourExile)
        // A graveyard check on a dead creature can be a separate filter before the move.
        val dead = leaves.filterIsInstance<FilterCollectionEffect>().filter {
            (it.from in triggeringCard || it.from in self) && StatePredicate.InZone(Zone.GRAVEYARD) in it.filter.statePredicates
        }.map { it.storeMatching }
        if (leaves.any { it is MoveCollectionEffect && it.from in dead &&
                it.destination == CardDestination.ToZone(Zone.BATTLEFIELD) &&
                it.entersWith?.faceDownCardTypes == setOf(CardType.LAND) }
        ) return setOf(IntentTag.RECURSION, IntentTag.RAMP)
        val returnsThem = leaves.any { leaf ->
            val move = (leaf as? MoveCollectionEffect)?.takeIf { it.faceDown == null } ?: return@any false
            val to = move.destination as? CardDestination.ToZone ?: return@any false
            if (to.player != Player.You) return@any false
            when (move.from) {
                // "Put an artifact card from your graveyard on top of your library" (Sequestered
                // Stash) is a regrowth paid for with the next draw, as the single-card move is.
                in fromGraveyard -> to.zone == Zone.HAND || to.zone == Zone.BATTLEFIELD ||
                    (to.zone == Zone.LIBRARY && to.placement == ZonePlacement.Top)
                in fromOurExile -> to.zone == Zone.HAND || to.zone == Zone.BATTLEFIELD ||
                    (to.zone == Zone.LIBRARY && to.placement == ZonePlacement.Top)
                // Onto our battlefield under our control only: "each player returns the creature cards from
                // their graveyard" (Living Death) hands every card back to its owner — a symmetric reset.
                in fromOtherGraveyards -> to.zone == Zone.BATTLEFIELD && !move.underOwnersControl
                // The dying card returned (Gift of Immortality), whoever's control it comes back under.
                in triggeringCard, in dead -> to.zone == Zone.BATTLEFIELD
                // "Under their owners' control" hands the pile back (Lagrella), unless only our
                // own cards were ever stashed in it (Endless Sands, Safe Haven). Its owner's hand is
                // ours on the same terms (Gorex, the Tombshell's own graveyard cards).
                in fromLinkedExile -> (to.zone == Zone.BATTLEFIELD && (!move.underOwnersControl || ownPile)) ||
                    (to.zone == Zone.HAND && ownPile)
                else -> false
            }
        }
        return if (returnsThem) setOf(IntentTag.RECURSION) else emptySet()
    }

    /**
     * "Shuffle your graveyard into your library" (Feldon's Cane), "its owner shuffles their graveyard
     * into their library" (Emrakul, the Aeons Torn and the other Eldrazi titans, Gaea's Blessing's
     * trigger): our whole graveyard gathered and shuffled back into our own library. Those are spent
     * cards to draw again and a deck-out staved off — [IntentTag.RECURSION], as one card of our
     * graveyard put into our library is (Mortuary Mire), and as [TargetPolarityAnalyzer]'s refill
     * slots read "target player shuffles their graveyard" aimed at ourselves.
     *
     * Only a graveyard that is ours: `You`, the source's controller, or the source's owner (whose
     * deck the card is). Another player's graveyard shuffled away is graveyard hate
     * ([graveyardExileTags] reads "each player shuffles their graveyard", Survive), never this.
     *
     * Returns the gathered collections so [GraveyardSynergy] can tell the refill apart from a
     * graveyard put to use.
     */
    internal fun refilledOwnGraveyards(leaves: List<Effect>): Set<String> {
        val graveyardOf = HashMap<String, Player>()
        for (leaf in leaves) {
            val source = (leaf as? GatherCardsEffect)?.source as? CardSource.FromZone ?: continue
            if (source.zone == Zone.GRAVEYARD && source.filter == GameObjectFilter.Any && isOwnPlayer(source.player)) {
                graveyardOf[leaf.storeAs] = source.player
            }
        }
        if (graveyardOf.isEmpty()) return emptySet()
        return leaves.mapNotNullTo(HashSet()) { leaf ->
            val move = leaf as? MoveCollectionEffect ?: return@mapNotNullTo null
            val player = graveyardOf[move.from] ?: return@mapNotNullTo null
            val to = move.destination as? CardDestination.ToZone ?: return@mapNotNullTo null
            move.from.takeIf { to.zone == Zone.LIBRARY && to.player == player }
        }
    }

    /** `You`, the source's controller, or the source's owner — a player reference that is us. */
    private fun isOwnPlayer(player: Player): Boolean =
        player == Player.You || player == Player.ControllerOfSource ||
            (player is Player.OwnerOf && player.entity == EffectTarget.Self)

    /**
     * "Choose a sorcery card you own from outside the game, reveal that card, and put it into your
     * hand" (Burning Wish), "reveal two cards you own from outside the game; an opponent chooses one
     * of them; put that card into your hand" (Extrapolate the Impossible): a gather from our own
     * sideboard ([wishFilterOf]) whose cards, or the ones picked from among them, end in our hand is
     * a search for the card we need — [IntentTag.TUTOR], from outside the game instead of the library.
     * "Shuffle up to four cards you own from outside the game into your library" (Research //
     * Development) is the same search, its finds drawn later — a tutor as a library search that puts
     * the card on top is one, though not a card gained in hand ([CardIntent.wishFilters]).
     * Read over [gateInteriorLeaves]: Extrapolate's reveal is the action of an "if you do".
     */
    private fun wishTags(root: Effect): Set<IntentTag> {
        val leaves = gateInteriorLeaves(root)
        val wished = leaves.mapNotNullTo(HashSet()) { leaf ->
            (leaf as? GatherCardsEffect)?.takeIf { wishFilterOf(it) != null }?.storeAs
        }
        if (wished.isEmpty()) return emptySet()
        expandDerivedCollections(leaves, wished)
        val toUs = leaves.any { leaf ->
            val move = leaf as? MoveCollectionEffect ?: return@any false
            val to = move.destination as? CardDestination.ToZone ?: return@any false
            move.from in wished && (to.zone == Zone.HAND || to.zone == Zone.LIBRARY) && to.player == Player.You
        }
        if (toUs) return setOf(IntentTag.TUTOR)
        // A temporary right to play from the sideboard is spent in the same window
        // as impulse draw, and has the full sideboard filter as its choice pool.
        return if (leaves.any { it is GrantMayPlayFromExileEffect && it.from in wished && grantsToUs(it) })
            setOf(IntentTag.IMPULSE) else emptySet()
    }

    /**
     * "Its owner shuffles it into their library. If that player does, they reveal cards until a card
     * named Mirror-Mad Phantasm is revealed and put that card onto the battlefield" (Mirror-Mad
     * Phantasm): the source leaves for its own library and a dig of that library puts the card found
     * back into play — a blink spelled through the library, answered removal fizzling on a new object,
     * so [IntentTag.PROTECTION] as [EffectWalker.blinkMoves] reads. The cards binned on the way are
     * self-mill fuel, no MILL claim ([revealUntilMillTags] reads only an opponent's library).
     */
    private fun reshufflesItselfIntoPlay(root: Effect): Boolean {
        // The shuffle is usually the action an "if that player does" gate ([Gate.DoAction]) checks.
        val shufflesSelf = gateInteriorLeaves(root).any {
            it is MoveToZoneEffect && it.target == EffectTarget.Self && it.destination == Zone.LIBRARY &&
                it.placement == ZonePlacement.Shuffled
        }
        if (!shufflesSelf) return false
        val leaves = readingLeaves(root)
        val dug = collectionsFromTop(leaves) { it == Player.You || (it as? Player.OwnerOf)?.entity == EffectTarget.Self }
        return leaves.any {
            it is MoveCollectionEffect && it.from in dug && it.faceDown == null &&
                (it.destination as? CardDestination.ToZone)?.zone == Zone.BATTLEFIELD
        }
    }

    /**
     * "When this creature dies, exile it with three time counters on it and it gains suspend"
     * (Epochrasite), "{2}, Exile a nonland card from your hand: put four time counters on the exiled
     * card … it gains suspend" (Jhoira of the Ghitu) — a [GrantSuspendEffect] on a card of our own:
     * the source, the card its cost exiled, or a card from our hand or library.
     * Suspend counts the card down in exile and then
     * lets its owner cast it without paying its mana cost, so this is a [IntentTag.FREE_SPELL] banked
     * for a later turn. Neither leaf says it alone: the gather and exile are how a removal starts too.
     *
     * Suspend handed to someone else's card — the spell Delay counters — is the price of the
     * counter, the opponent's card given back for free, and earns nothing here.
     */
    private fun suspendTags(root: Effect): Set<IntentTag> {
        val leaves = readingLeaves(root)
        // Removing time counters from our suspended cards brings the same cast forward.
        val accelerated = leaves.mapNotNull { leaf ->
            if (leaf is RemoveCountersEffect && leaf.counterType == CounterType.TIME)
                (leaf.target as? EffectTarget.PipelineTarget)?.collectionName
            else null
        }
        if (accelerated.isNotEmpty()) {
            val suspended = closedCollections(leaves) {
                it is CardSource.FromZone && it.zone == Zone.EXILE && it.player == Player.You &&
                    StatePredicate.IsSuspended in it.filter.statePredicates
            }
            if (accelerated.any { it in suspended }) return setOf(IntentTag.FREE_SPELL)
        }
        if (leaves.none { it is GrantSuspendEffect || (it is ForEachEffect && it.space is IterationSpace.Collection) }) return emptySet()
        val ours = closedCollections(leaves) {
            it == CardSource.Entity(EffectTarget.Self) || it == CardSource.ExiledAsCost ||
                (it is CardSource.FromZone && it.player == Player.You && it.zone == Zone.HAND)
        } + collectionsFromTop(leaves) { it == Player.You }
        val suspendsOurs = leaves.any { leaf ->
            when (leaf) {
                is GrantSuspendEffect -> leaf.target == EffectTarget.Self ||
                    (leaf.target as? EffectTarget.PipelineTarget)?.collectionName in ours
                is ForEachEffect -> (leaf.space as? IterationSpace.Collection)?.collection in ours &&
                    EffectWalker.payoffLeaves(leaf.body).any { it is GrantSuspendEffect && it.target == EffectTarget.IterationEntity }
                else -> false
            }
        }
        return if (suspendsOurs) setOf(IntentTag.FREE_SPELL) else emptySet()
    }

    /**
     * "Put a creature card from your hand onto the battlefield" (Kinscaer Sentry, Goblin Lackey,
     * Kaalia), "you may put a land card from your hand onto the battlefield" (Arboreal Grazer,
     * Burgeoning) — cards from our hand or the defending player's hand (Zara) move onto our
     * battlefield, either directly or after a selection. A gather alone can also start a discard.
     *
     * A land-only gather is an extra land drop, [IntentTag.RAMP]. Anything else is a permanent that
     * skipped its mana cost — the payoff [IntentTag.FREE_SPELL] names for a spell cast for free.
     * A face-down move (manifest) is a 2/2, not the card, and stays unread.
     *
     * A gather from **another player's library** moved onto our battlefield ("search that player's
     * library for a card … you may put it onto the battlefield under your control", Sphinx
     * Ambassador) reads the same: the card is ours for free. It is no tutor — the search is of their
     * library, not ours ([searchesOwnZones]) — and no disruption alone, since what it takes we play.
     */
    private fun handToBattlefieldTags(root: Effect): Set<IntentTag> {
        val leaves = readingLeaves(root)
        val fromHand = handOrTheirLibraryCards(leaves)
        // A shared reveal puts just the land half on the battlefield. Each player keeps
        // their own cards, so it accelerates both sides and never steals the opponent's cards.
        val sharedTops = leaves.filterIsInstance<GatherCardsEffect>().filter {
            (it.source as? CardSource.TopOfLibrary)?.player in SYMMETRIC_PLAYERS
        }.map { it.storeAs }
        // Show and Tell collects each player's choice privately before a single simultaneous move.
        // Only a loop including us, choosing from each player's own hand, also gives us a free play.
        val shared = mutableMapOf<String, Boolean>()
        for (loop in leaves.filterIsInstance<ForEachEffect>()) {
            if (loop.collectCollections.isEmpty() || (loop.space as? IterationSpace.Players)?.players !in SYMMETRIC_PLAYERS) continue
            val choices = handOrTheirLibraryCards(readingLeaves(loop.body), ownHandOnly = true)
            for ((each, all) in loop.collectCollections) choices[each]?.let { shared[all] = it }
        }
        // A filter on the collected choices (e.g. lowest mana value) narrows the
        // participants without changing whose hands the winning cards came from.
        for (filter in leaves.filterIsInstance<FilterCollectionEffect>()) {
            shared[filter.from]?.let { shared[filter.storeMatching] = it }
        }
        return leaves.flatMapTo(HashSet()) { leaf ->
            val move = leaf as? MoveCollectionEffect ?: return@flatMapTo emptySet()
            if (move.underOwnersControl && (move.destination as? CardDestination.ToZone)?.zone == Zone.BATTLEFIELD &&
                leaves.any { it is FilterCollectionEffect && it.from in sharedTops &&
                    it.storeMatching == move.from && it.filter == GameObjectFilter.Land }
            ) return@flatMapTo setOf(IntentTag.RAMP, IntentTag.SYMMETRIC_RULE)
            val cards = if (move.underOwnersControl) shared else fromHand
            val landOnly = cards[move.from] ?: return@flatMapTo emptySet()
            val to = move.destination as? CardDestination.ToZone ?: return@flatMapTo emptySet()
            if (move.faceDown != null || to.zone != Zone.BATTLEFIELD || to.player != Player.You) emptySet()
            else setOf(if (landOnly) IntentTag.RAMP else IntentTag.FREE_SPELL)
        }
    }

    /**
     * The collections [handToBattlefieldTags] follows — gathered from a hand or another player's
     * library, and every one picked from them — each with whether it holds only lands.
     *
     * A loop over permanents that hands its finds out ([ForEachEffect.collectCollections]) hands these
     * out too: "for each tapped nonland permanent target opponent controls, search that player's
     * library for a card with the same name … put those cards onto the battlefield under your control"
     * (Dichotomancy) searches inside the loop and moves every find at once after it. A loop over
     * players is left alone: `you` in its body is each player in turn.
     */
    private fun handOrTheirLibraryCards(leaves: List<Effect>, ownHandOnly: Boolean = false): Map<String, Boolean> {
        val cards = HashMap<String, Boolean>()
        for (leaf in leaves) {
            if (leaf is ForEachEffect && leaf.collectCollections.isNotEmpty() && leaf.space !is IterationSpace.Players) {
                val inner = handOrTheirLibraryCards(readingLeaves(leaf.body), ownHandOnly)
                for ((each, all) in leaf.collectCollections) inner[each]?.let { cards[all] = it }
            }
            val source = (leaf as? GatherCardsEffect)?.source as? CardSource.FromZone ?: continue
            if (ownHandOnly && (source.zone != Zone.HAND || source.player != Player.You)) continue
            val hand = source.zone == Zone.HAND &&
                (source.player == Player.You || source.player == Player.DefendingPlayer)
            val theirLibrary = source.zone == Zone.LIBRARY && source.player != Player.You
            if (hand || theirLibrary) cards[leaf.storeAs] = isLandOnly(source.filter)
        }
        if (cards.isEmpty()) return cards
        do {
            val before = cards.size
            for (leaf in leaves) for (from in sourcesOf(leaf)) {
                val landOnly = cards[from] ?: continue
                derivedCollections(leaf, setOf(from)).forEach { cards.putIfAbsent(it, landOnly) }
            }
        } while (cards.size != before)
        return cards
    }

    /**
     * "Bolster 1" (Dromoka Captain, Sandcrafter Mage), "put a +1/+1 counter on a creature you
     * control with the least toughness" — a gather of **our own** creatures, narrowed or picked,
     * then a stat-raising counter on what is left: the lasting [IntentTag.PUMP] a targeted +1/+1
     * counter on our creature reads as in [counterTags], spelled as a pipeline because the pick is
     * made on resolution. When our choice determines the affected sector, we can
     * put the boost where it helps our creatures even if other creatures share it.
     */
    private fun ownBoardCounterTags(root: Effect): Set<IntentTag> {
        val leaves = readingLeaves(root)
        val ours = HashSet<String>()
        for (leaf in leaves) {
            if (leaf !is GatherCardsEffect) continue
            // A board gather with a controller filter also names our creatures, including
            // a group narrowed to a type picked during resolution (Littjara).
            val filter = when (val source = leaf.source) {
                is CardSource.ControlledPermanents -> source.filter.takeIf { source.player == Player.You }
                is CardSource.BattlefieldMatching -> source.filter.takeIf {
                    source.player == Player.Each && (it.controllerPredicate == ControllerPredicate.ControlledByYou ||
                        (root is ChooseActionEffect && EffectWalker.choosesOwnBranch(root) &&
                            !opponentsOnly(it.controllerPredicate) && it.statePredicates.any { p -> p is StatePredicate.InSector }))
                }
                else -> null
            }
            if (filter != null && SynergyAxes.couldBeCreature(filter)) ours += leaf.storeAs
        }
        if (ours.isEmpty()) return emptySet()
        do {
            val before = ours.size
            for (leaf in leaves) if (sourcesOf(leaf).any { it in ours }) ours += derivedCollections(leaf, ours)
        } while (ours.size != before)
        val pumps = leaves.any { leaf ->
            leaf is AddCountersToCollectionEffect && leaf.collectionName in ours &&
                leaf.counterType.ptDelta?.let { (power, toughness) -> power >= 0 && toughness >= 0 && power + toughness > 0 } == true
        }
        return if (pumps) setOf(IntentTag.PUMP) else emptySet()
    }

    /**
     * "Manifest the top card of your library" (Soul Summons, the Fate Reforged "Form" cycle),
     * "manifest dread" (Duskmourn) — a gather from a library top, our hand or chosen targets whose cards, or the one
     * picked from among them, move onto our battlefield **face down**: each is a 2/2 creature body
     * whatever card it is, the payoff [IntentTag.TOKEN_MAKER] names for a token. Neither leaf says it
     * (the gather alone is a mill's start, the move alone a cheat's). A manifest under another
     * player's control (Reality Shift's "its controller manifests") is that player's gift, not ours.
     */
    private fun manifestTags(root: Effect): Set<IntentTag> {
        val leaves = readingLeaves(root)
        val seed = closedCollections(leaves) {
            it == CardSource.ChosenTargets ||
                (it is CardSource.TopOfLibrary && !it.isScry && !it.isSurveil) ||
                (it is CardSource.FromZone && it.zone == Zone.HAND && it.player == Player.You)
        }
        return if (makesFaceDownCreatures(leaves, seed)) setOf(IntentTag.TOKEN_MAKER) else emptySet()
    }

    /** An opposing graveyard card turned into a face-down creature gives us the body, not its owner. */
    internal fun takesGraveyardTargetsFaceDown(effect: Effect, requirements: List<TargetRequirement>): Boolean {
        if (requirements.isEmpty() || requirements.any { TargetPolarityAnalyzer.objectFilter(it)?.zone != Zone.GRAVEYARD }) return false
        val leaves = readingLeaves(effect)
        return makesFaceDownCreatures(leaves, closedCollections(leaves) { it == CardSource.ChosenTargets })
    }

    private fun makesFaceDownCreatures(leaves: List<Effect>, seed: Set<String>): Boolean =
        seed.isNotEmpty() && leaves.any { leaf ->
            leaf is MoveCollectionEffect && leaf.from in seed && leaf.faceDown != null &&
                !leaf.underOwnersControl &&
                // A face-down type override can still produce a creature (Cybership) or only a land.
                leaf.entersWith?.faceDownCardTypes?.contains(CardType.CREATURE) != false &&
                (leaf.destination as? CardDestination.ToZone)?.let { it.zone == Zone.BATTLEFIELD && it.player == Player.You } == true
        }

    internal fun manifestsFromHand(body: Effect): Boolean {
        val leaves = readingLeaves(body)
        val hand = closedCollections(leaves) { it is CardSource.FromZone && it.zone == Zone.HAND && it.player == Player.You }
        return leaves.any {
            it is MoveCollectionEffect && it.from in hand && it.faceDown == FaceDownMode.MANIFEST &&
                it.destination == CardDestination.ToZone(Zone.BATTLEFIELD)
        }
    }

    private fun isLandOnly(filter: GameObjectFilter): Boolean =
        filter.anyOf.isEmpty() &&
            (CardPredicate.IsLand in filter.cardPredicates || CardPredicate.IsBasicLand in filter.cardPredicates)

    /**
     * "Look at the top four cards of your library, then put them back in any order" (Sage Owl),
     * "mill four cards, then you may put a creature or land card from among them on top of your
     * library" (Lluwen) — a gather from **our own** library top whose cards only go back to that
     * library or into our graveyard, arranged or picked on the way: scry's card flow
     * ([IntentTag.CARD_SELECTION]), spelled as a pipeline. A move to a hand, the battlefield or exile
     * is a draw, a cheat or an impulse, read elsewhere; a random bottom with no pick arranges nothing.
     *
     * Internal so the reading audit can skip such a pipeline the way it skips a scry leaf.
     */
    internal fun selectsOwnLibraryTop(leaves: List<Effect>): Boolean {
        val ours = collectionsFromTop(leaves) { it == Player.You }
        if (ours.isEmpty()) return false
        val moves = leaves.filterIsInstance<MoveCollectionEffect>().filter { it.from in ours }
        val zones = moves.map { (it.destination as? CardDestination.ToZone)?.zone }
        if (Zone.LIBRARY !in zones) return exilesPickFromOwnTop(leaves, ours, moves)
        // Ancestral Knowledge puts the remainder back after exiling a chosen subset.
        if (Zone.EXILE in zones) return exilesPickFromOwnTop(leaves, ours, moves.filter {
            (it.destination as? CardDestination.ToZone)?.zone != Zone.LIBRARY
        })
        if (zones.any { it != Zone.LIBRARY && it != Zone.GRAVEYARD }) return false
        return leaves.any { it is SelectFromCollectionEffect && it.from in ours } ||
            moves.any { it.order == CardOrder.ControllerChooses || it.order == CardOrder.OwnerChooses }
    }

    /**
     * "Look at the top card of your library. You may exile that card" (Puresight Merrow): a pick
     * off our own library top whose chosen cards go to the graveyard or exile, and whose rest stay
     * where they were — the card we don't want is filtered away before we draw it, scry's card flow
     * with a harsher bin. Exile that keeps the cards in reach — a play grant, a cast, a pile linked
     * to the source for later — is an impulse or a stash, read elsewhere, never this.
     */
    private fun exilesPickFromOwnTop(leaves: List<Effect>, ours: Set<String>, moves: List<MoveCollectionEffect>): Boolean {
        if (moves.isEmpty()) return false
        val picks = leaves.filterIsInstance<SelectFromCollectionEffect>().filter { it.from in ours }
        val chosen = picks.map { it.storeSelected }.toSet()
        // Every move takes picked cards; the cards not picked stay on top.
        if (picks.isEmpty() || moves.any { it.from !in chosen }) return false
        if (moves.any { move ->
                val zone = (move.destination as? CardDestination.ToZone)?.zone
                (zone != Zone.EXILE && zone != Zone.GRAVEYARD) || move.linkToSource || move.storeMovedAs != null
            }
        ) return false
        return leaves.none {
            (it is GrantMayPlayFromExileEffect && it.from in ours) ||
                (it is CastAnyNumberFromCollectionWithoutPayingCostEffect && it.from in ours)
        }
    }

    /**
     * "Look at the top three cards of target player's library, then put them back in any order"
     * (Architects of Will, Natural Selection): a gather off a *target* player's library top whose
     * every move puts the cards back into that same library in an order someone chooses. No
     * card changes zone; the library is only arranged — scry's card flow ([IntentTag.CARD_SELECTION])
     * on ourselves, setting up our draws, and the same arranging on an opponent, burying what they want.
     *
     * Internal so the reading audit can skip such a pipeline the way it skips a scry leaf, and
     * [TargetPolarityAnalyzer] can read its player slot as usable on either side.
     */
    internal fun reordersTargetLibraryTop(leaves: List<Effect>, reciprocal: Boolean = false): Boolean {
        val targeted = setOf(Player.TargetPlayer, Player.TargetOpponent, Player.You)
        val gathers = leaves.filterIsInstance<GatherCardsEffect>().filter {
            val top = it.source as? CardSource.TopOfLibrary
            top != null && ((reciprocal && top.player == Player.ControllerOfSource) ||
                top.player in targeted || top.player is Player.BoundVariable ||
                top.player is Player.ContextPlayer) && !top.isMill && !top.isScry && !top.isSurveil
        }
        // The random split leaves a second collection. We still decide the order of
        // the cards returned to the top (Orcish Librarian), even with no player slot.
        if (gathers.isEmpty()) return ordersRandomRemainder(leaves)
        return gathers.all { gather ->
            val player = (gather.source as CardSource.TopOfLibrary).player
            // "You may put that card on the bottom of that player's library" (Precognition): a pick we
            // make off the look, the rest left where it was.
            val picks = leaves.filterIsInstance<SelectFromCollectionEffect>().filter { it.from == gather.storeAs }
            val piles = setOf(gather.storeAs) + picks.flatMap { listOfNotNull(it.storeSelected, it.storeRemainder) }
            val moves = leaves.filterIsInstance<MoveCollectionEffect>().filter { it.from in piles }
            // A pick from the revealed cards can go to the graveyard while the rest go back on top.
            val split = picks.singleOrNull()
            if (split?.chooser == Chooser.Controller && split.selection !is SelectionMode.Random &&
                moves.size == 2 && moves.all { move ->
                    val to = move.destination as? CardDestination.ToZone
                    to != null && to.player == player && (
                        (move.from == split.storeSelected && to.zone == Zone.GRAVEYARD) ||
                            (move.from == split.storeRemainder && to.zone == Zone.LIBRARY && to.placement == ZonePlacement.Top)
                        )
                }
            ) return@all true
            moves.isNotEmpty() && moves.all { move ->
                val to = move.destination as? CardDestination.ToZone
                to != null && to.zone == Zone.LIBRARY && to.player == player &&
                    (to.placement == ZonePlacement.Top || to.placement == ZonePlacement.Bottom) &&
                    (move.order == CardOrder.ControllerChooses || move.order == CardOrder.OwnerChooses)
            } && picks.none { it.selection is SelectionMode.Random || it.chooser != Chooser.Controller }
        }
    }

    private fun ordersRandomRemainder(leaves: List<Effect>): Boolean {
        val top = leaves.filterIsInstance<GatherCardsEffect>().singleOrNull() ?: return false
        if ((top.source as? CardSource.TopOfLibrary)?.player != Player.You) return false
        val split = leaves.filterIsInstance<SelectFromCollectionEffect>().singleOrNull() ?: return false
        if (split.from != top.storeAs || split.selection !is SelectionMode.Random) return false
        return leaves.filterIsInstance<MoveCollectionEffect>().any { move ->
            val destination = move.destination as? CardDestination.ToZone
            move.from == split.storeRemainder && destination?.zone == Zone.LIBRARY &&
                destination.placement == ZonePlacement.Top && destination.player == Player.You &&
                move.order in setOf(CardOrder.ControllerChooses, CardOrder.OwnerChooses)
        }
    }

    /**
     * Fateseal (CR 701.29) — "look at the top N cards of an opponent's library, then put any number
     * of them on the bottom of that library and the rest on top in any order" (Mesmeric Sliver,
     * Spin into Myth, `Patterns.Library.fateseal`): a gather off an opponent's library top whose
     * every card goes back into that same library, top or bottom, with us picking which. Scry's card
     * flow pointed at their draws — a card they wanted buried, a blank left on top — so it reads as
     * [IntentTag.CARD_SELECTION], as arranging a target player's top does ([reordersTargetLibraryTop]).
     *
     * Internal so the reading audit can skip such a pipeline the way it skips a scry leaf, and
     * [TargetPolarityAnalyzer] can read a trigger granting it as its holder's gain.
     */
    internal fun fatesealsOpponentLibraryTop(leaves: List<Effect>): Boolean {
        val gathers = leaves.filterIsInstance<GatherCardsEffect>().filter {
            val top = it.source as? CardSource.TopOfLibrary
            top != null && top.player in OPPONENT_PLAYERS && !top.isMill && !top.isScry && !top.isSurveil
        }
        if (gathers.isEmpty()) return false
        return gathers.all { gather ->
            val player = (gather.source as CardSource.TopOfLibrary).player
            val pile = expandDerivedCollections(leaves, mutableSetOf(gather.storeAs))
            val moves = leaves.filterIsInstance<MoveCollectionEffect>().filter { it.from in pile }
            val picks = leaves.filterIsInstance<SelectFromCollectionEffect>().filter { it.from in pile }
            moves.any { (it.destination as? CardDestination.ToZone)?.placement == ZonePlacement.Bottom } &&
                moves.all { move ->
                    val to = move.destination as? CardDestination.ToZone
                    to != null && to.zone == Zone.LIBRARY && to.player == player
                } &&
                picks.isNotEmpty() && picks.all { it.chooser == Chooser.Controller }
        }
    }

    /**
     * "Defending player reveals the top card of their library. If it's a land card, that player puts
     * it into their hand" (Goblin Guide): cards off an opponent's library top whose every move lands
     * in that opponent's own hand. A card handed to the opponent is the card's drawback, never our
     * card selection; the reading audit skips such a pipeline the way it skips a self-discard.
     */
    internal fun handsOpponentTheirOwnTop(leaves: List<Effect>): Boolean {
        val theirs = collectionsFromTop(leaves) { it in OPPONENT_PLAYERS }
        if (theirs.isEmpty()) return false
        val moves = leaves.filterIsInstance<MoveCollectionEffect>().filter { it.from in theirs }
        return moves.isNotEmpty() && moves.all { move ->
            (move.destination as? CardDestination.ToZone)?.let { it.zone == Zone.HAND && it.player in OPPONENT_PLAYERS } == true
        }
    }

    /**
     * Whether every payoff step of a granted trigger [ability] deals damage to, or drains life from,
     * the controller of the permanent holding it ("this land deals 1 damage to you").
     */
    private fun damagesHoldersController(ability: TriggeredAbility): Boolean {
        fun isHolders(target: EffectTarget) = target == EffectTarget.Controller || target == EffectTarget.PlayerRef(Player.You)
        val leaves = EffectWalker.payoffLeaves(ability.effect)
        return leaves.isNotEmpty() && leaves.all {
            (it is DealDamageEffect && isHolders(it.target)) || (it is LoseLifeEffect && isHolders(it.target))
        }
    }

    /**
     * Whether [effect] makes its own controller sacrifice ("sacrifice a land" — Ruinous Minotaur):
     * the card's price, not an edict. Only outside a loop over players: there `you` is the player
     * visited, and [visitedPlayerSacrificeTags] reads the edict.
     */
    internal fun sacrificesOwnPermanents(effect: ForceSacrificeEffect): Boolean =
        effect.target == EffectTarget.Controller || effect.target == EffectTarget.PlayerRef(Player.You)

    /**
     * "Search target player's library for up to five cards and exile them" (Supreme Inquisitor):
     * cards taken out of another player's library for good, by us — the exile form of milling them
     * toward an empty library, [IntentTag.MILL] — and so is "target opponent exiles the top card
     * of their library" (Thought Harvester), the top-of-library form. Not our tutor ([searchesOwnZones]); a search we
     * hand to its owner (Settle the Wreckage), or cards exiled to be played (a theft, see
     * [usesTheExiledCard]), are not this.
     */
    private fun libraryExileTags(root: Effect): Set<IntentTag> {
        val leaves = readingLeaves(root)
        if (usesTheExiledCard(leaves)) return emptySet()
        val seed = leaves.mapNotNullTo(HashSet()) { leaf ->
            val gather = leaf as? GatherCardsEffect ?: return@mapNotNullTo null
            val fromOpponentsLibrary = when (val source = gather.source) {
                is CardSource.FromZone -> source.zone == Zone.LIBRARY && canMillOpponent(source.player)
                // "Target opponent exiles the top card of their library" (Thought Harvester,
                // Dimensional Infiltrator): the same depletion, one card off the top.
                is CardSource.TopOfLibrary -> !source.isScry && !source.isSurveil &&
                    canMillOpponent(source.player) && ((source.count as? DynamicAmount.Fixed)?.amount ?: 1) > 0
                else -> false
            }
            gather.storeAs.takeIf { fromOpponentsLibrary && gather.searcher == Player.You }
        }
        if (seed.isEmpty()) return emptySet()
        expandDerivedCollections(leaves, seed)
        val exiles = leaves.any { leaf ->
            leaf is MoveCollectionEffect && leaf.from in seed &&
                (leaf.destination as? CardDestination.ToZone)?.zone == Zone.EXILE
        }
        return if (exiles) setOf(IntentTag.MILL) else emptySet()
    }

    /**
     * Whether what [exile] puts into exile goes back onto the battlefield under its owners' control
     * later in the same [leaves] — "each player exiles all creature cards from their graveyard, …,
     * then puts all cards they exiled this way onto the battlefield" (Living End, Living Death).
     * Exile is only a stop on the way: nobody loses a card, and nothing stays there for a processor.
     * Put onto **our** side instead (Ghastly Conscription), the cards are taken from their owner.
     */
    internal fun bringsBack(leaves: List<Effect>, exile: MoveCollectionEffect): Boolean {
        if ((exile.destination as? CardDestination.ToZone)?.zone != Zone.EXILE) return false
        val exiled = expandDerivedCollections(leaves, hashSetOf(exile.storeMovedAs ?: exile.from))
        return leaves.any { leaf ->
            leaf is MoveCollectionEffect && leaf !== exile && leaf.from in exiled && leaf.underOwnersControl &&
                (leaf.destination as? CardDestination.ToZone)?.zone == Zone.BATTLEFIELD
        }
    }

    /**
     * Whether [leaves] put the cards gathered from **every** graveyard back onto the battlefield
     * (Living End, Twilight's Call): our own graveyard pays off as much as anyone's, which is why
     * such a card is cast off a stocked one. [GraveyardSynergy] reads it as a payoff.
     */
    internal fun returnsEveryGraveyard(leaves: List<Effect>): Boolean {
        val gathered = closedCollections(leaves) {
            it is CardSource.FromZone && it.zone == Zone.GRAVEYARD && it.player == Player.Each
        }
        return leaves.any { leaf ->
            leaf is MoveCollectionEffect && leaf.from in gathered &&
                (leaf.destination as? CardDestination.ToZone)?.zone == Zone.BATTLEFIELD
        }
    }

    /**
     * "Exile target player's graveyard" (Tormod's Crypt, Bojuka Bog), "exile each opponent's
     * graveyard" — a gather from a graveyard that is not only ours whose cards, or the ones picked
     * from among them, go to exile — reads as [IntentTag.GRAVEYARD_HATE], as the single-card
     * `MoveToZoneEffect` spelling does in [readingLeaves]. Our own graveyard exiled is a cost or
     * fuel (delve, escape-likes), never an answer.
     */
    private fun graveyardExileTags(
        root: Effect,
        eachPlayer: Player? = null,
        pileCast: Set<IntentTag> = emptySet()
    ): Set<IntentTag> {
        val leaves = readingLeaves(root)
        // Exiled to be cast from exile (Mnemonic Betrayal, Shadow of the Enemy): a theft, not hate.
        if (usesTheExiledCard(leaves)) return emptySet()
        // Inside "each player …" / "each opponent …" ([eachPlayer]), `You` is the player iterated,
        // whose graveyard is an opponent's too.
        val iteratesOpponents = eachPlayer == Player.Each || eachPlayer in OPPONENT_PLAYERS
        val seed = opposingGraveyardCards(leaves, iteratesOpponents)
        if (seed.isEmpty()) return emptySet()
        // "Each player shuffles their graveyard into their library" (Survive) takes every
        // opponent's graveyard away as surely as an exile does. A lone
        // player's graveyard shuffled back (Elixir of Immortality, Gaea's Blessing) is a refill.
        val takenTo = if (iteratesOpponents) setOf(Zone.EXILE, Zone.LIBRARY) else setOf(Zone.EXILE)
        return buildSet {
            for (move in leaves.filterIsInstance<MoveCollectionEffect>()) {
                if (move.from !in seed) continue
                val zone = (move.destination as? CardDestination.ToZone)?.zone ?: continue
                if (zone !in takenTo || bringsBack(leaves, move)) continue
                // A later chapter can cast the cards put aside now (King Narfi's Betrayal).
                val banked = zone == Zone.EXILE && move.linkToSource && pileCast.isNotEmpty()
                add(if (banked) IntentTag.RECURSION else IntentTag.GRAVEYARD_HATE)
            }
        }
    }

    /** A player loop can choose from each graveyard and exile the combined picks afterwards. */
    private fun opposingGraveyardCards(leaves: List<Effect>, iteratesOpponents: Boolean): Set<String> {
        val sources = leaves.mapNotNullTo(HashSet()) { leaf ->
            val source = (leaf as? GatherCardsEffect)?.source as? CardSource.FromZone ?: return@mapNotNullTo null
            leaf.storeAs.takeIf { source.zone == Zone.GRAVEYARD && (source.player != Player.You || iteratesOpponents) }
        }
        for (loop in leaves.filterIsInstance<ForEachEffect>()) {
            val players = (loop.space as? IterationSpace.Players)?.players ?: continue
            if (loop.collectCollections.isEmpty()) continue
            val inner = opposingGraveyardCards(readingLeaves(loop.body), players in SYMMETRIC_PLAYERS || players in OPPONENT_PLAYERS)
            sources += loop.collectCollections.filterKeys { it in inner }.values
        }
        return expandDerivedCollections(leaves, sources)
    }

    /**
     * "Target player shuffles their graveyard into their library" (Quest for Ancient Secrets,
     * Clear the Mind, Repopulate): all or a subset of a target player's graveyard shuffled
     * into that same player's library. Named on ourselves it is the refill [refilledOwnGraveyards]
     * reads — [IntentTag.RECURSION]; named on an opponent it takes away every card their
     * recursion wanted — [IntentTag.GRAVEYARD_HATE], as the per-card spelling reads (Memory's
     * Journey). "Target opponent shuffles …" is only the hate. Which player to name is
     * [TargetPolarityAnalyzer]'s refill-slot call.
     */
    private fun targetGraveyardShuffleTags(root: Effect): Set<IntentTag> {
        val leaves = readingLeaves(root)
        val graveyardOf = HashMap<String, Player>()
        for (leaf in leaves) {
            val source = (leaf as? GatherCardsEffect)?.source as? CardSource.FromZone ?: continue
            if (source.zone == Zone.GRAVEYARD &&
                (source.player == Player.TargetPlayer || source.player == Player.TargetOpponent || source.player is Player.BoundVariable)
            ) graveyardOf[leaf.storeAs] = source.player
        }
        // A player chosen on resolution can also be an opponent. Cards we choose in that
        // graveyard and put on the bottom of its owner's library are no longer available there.
        for (pick in leaves.filterIsInstance<SelectTargetEffect>()) {
            if (pick.requirement !is TargetPlayer && pick.requirement !is TargetOpponent) continue
            val player = Player.InCollection(pick.storeAs)
            val pool = closedCollections(leaves) { it is CardSource.FromZone && it.zone == Zone.GRAVEYARD && it.player == player }
            if (leaves.any { it is MoveCollectionEffect && it.from in pool &&
                    it.destination == CardDestination.ToZone(Zone.LIBRARY, player, ZonePlacement.Bottom) }
            ) return setOf(IntentTag.GRAVEYARD_HATE)
        }
        // Returning the top card of our graveyard to the bottom of our library (Soldevi Digger).
        val own = leaves.filterIsInstance<GatherCardsEffect>().filter {
            it.source == CardSource.FromZone(Zone.GRAVEYARD)
        }.map { it.storeAs }
        if (own.isNotEmpty() && leaves.filterIsInstance<FilterCollectionEffect>().any { filter ->
                filter.from in own && filter.collectionFilter == CollectionFilter.LastAdded && leaves.any {
                    it is MoveCollectionEffect && it.from == filter.storeMatching &&
                        it.destination == CardDestination.ToZone(Zone.LIBRARY, Player.You, ZonePlacement.Bottom)
                }
            }) return setOf(IntentTag.RECURSION)
        if (graveyardOf.isEmpty()) return emptySet()
        val shuffled = leaves.mapNotNullTo(HashSet()) { leaf ->
            val move = leaf as? MoveCollectionEffect ?: return@mapNotNullTo null
            val player = graveyardOf[move.from] ?: return@mapNotNullTo null
            val to = move.destination as? CardDestination.ToZone ?: return@mapNotNullTo null
            player.takeIf { to.zone == Zone.LIBRARY && to.player == player }
        }
        return buildSet {
            if (shuffled.isNotEmpty()) add(IntentTag.GRAVEYARD_HATE)
            if (Player.TargetPlayer in shuffled || shuffled.any { it is Player.BoundVariable }) add(IntentTag.RECURSION)
        }
    }

    /** In the body of a player loop, “you” is the visited player, including a chosen target. */
    internal fun visitedPlayerDiscardsIndividually(root: Effect): Boolean {
        val leaves = gateInteriorLeaves(root)
        val theirHand = leaves.filterIsInstance<GatherCardsEffect>().mapNotNullTo(HashSet()) { gather ->
            val source = gather.source as? CardSource.FromZone
            gather.storeAs.takeIf { source?.zone == Zone.HAND && source.player == Player.You }
        }
        if (theirHand.isEmpty()) return false
        expandDerivedCollections(leaves, theirHand)
        // Sirocco offers a separate life payment for every matching card. The discard
        // branch gathers that iteration's card rather than moving the entire hand at once.
        for (loop in leaves.filterIsInstance<ForEachEffect>()) {
            val collection = (loop.space as? IterationSpace.Collection)?.collection ?: continue
            if (collection !in theirHand) continue
            val body = gateInteriorLeaves(loop.body)
            val individual = body.filterIsInstance<GatherCardsEffect>()
                .filter { (it.source as? CardSource.Entity)?.entity == EffectTarget.IterationEntity }
                .map { it.storeAs }
            if (body.any { it is MoveCollectionEffect && it.from in individual && it.moveType == MoveType.Discard }) {
                return true
            }
        }
        return false
    }

    /** A visited target forced to lose a card from hand, with no replacement draw. */
    internal fun disruptsVisitedHand(root: Effect): Boolean =
        IntentTag.DISCARD in handDisruptionTags(root, Player.TargetPlayer)

    /**
     * "Target player discards two cards" (Mind Rot), "each opponent discards a card" (Rank Rat),
     * "target opponent reveals their hand; you choose a nonland card from it; exile that card"
     * (Null Summoner), "search target player's graveyard, hand, and library for all cards with that
     * name and exile them" (Cranial Extraction) — a gather from **another player's hand** whose cards (or the ones picked
     * from among them) are moved to a graveyard, exile or a library — reads as [IntentTag.DISCARD].
     * `Patterns.Hand` lowers every one of these to the same gather → select → move pipeline, so no
     * single leaf says it.
     *
     * Whose hand it is decides it. An opponent's ([OPPONENT_PLAYERS]) always; `Player.You` only
     * inside an iteration over opponents ([eachPlayer]), where it is the player iterated. A target
     * player slot is aimed at an opponent too — unless the same effect has that player draw: "target
     * player draws three cards, then discards a card" is a loot its caster points at themselves. Our own
     * hand is a cost or a loot, never an answer, so it stays unread.
     *
     * A symmetric "each player discards" is read by [symmetricDiscardTags], which sets [symmetric]
     * once it has ruled out a wheel.
     */
    private fun handDisruptionTags(root: Effect, eachPlayer: Player?, symmetric: Boolean = false): Set<IntentTag> {
        val leaves = readingLeaves(root)
        // A refund ("draws a card for each card exiled from their hand this way") is the answer's
        // price, not the loot that would make a target player's hand our own.
        val refunds = handRefundDraws(root)
        val drawers = leaves.mapNotNull {
            when {
                it is DrawCardsEffect && it !in refunds -> it.target
                it is DrawUpToEffect -> it.target
                else -> null
            }
        }
        val draws = drawers.isNotEmpty()
        // "Target player … discards a card. If they can't, you draw a card" (Brain Pry): a draw by the
        // controller, outside any loop that makes `you` the visited player, is not the target's refill.
        val theyDraw = draws && (eachPlayer != null ||
            drawers.any { it != EffectTarget.Controller && it != EffectTarget.PlayerRef(Player.You) })
        val theirHand = handCollections(leaves, eachPlayer, theyDraw, symmetric)
        // "Each player discards a card" written as a loop that has each player pick their card, in
        // turn order, and hands the picks out to discard all at once after it (Creeping Dread,
        // Liliana, Waker of the Dead, Kroxa's "each opponent discards a card"): the loop's hand
        // collections, read in its frame, become the aggregates it collects them into — as
        // [boardGroups] follows a collecting loop's permanents. Over every player, `you` in the
        // body is an opponent in turn only once [symmetricDiscardTags] has ruled out a wheel.
        for (loop in leaves.filterIsInstance<ForEachEffect>()) {
            val players = (loop.space as? IterationSpace.Players)?.players ?: continue
            if (loop.collectCollections.isEmpty()) continue
            val inner = handCollections(readingLeaves(loop.body), players, draws, symmetric && players in SYMMETRIC_PLAYERS)
            for ((each, all) in loop.collectCollections) if (each in inner) theirHand += all
        }
        if (theirHand.isEmpty()) return emptySet()
        expandDerivedCollections(leaves, theirHand)
        val takesThem = leaves.any {
            (it is MoveCollectionEffect && it.from in theirHand &&
                (it.destination as? CardDestination.ToZone)?.zone in HAND_DISRUPTION_DESTINATIONS) ||
                (it is MoveUntilSourceLeavesEffect && it.destination in HAND_DISRUPTION_DESTINATIONS &&
                    (it.target as? EffectTarget.PipelineTarget)?.collectionName in theirHand)
        }
        return if (takesThem) setOf(IntentTag.DISCARD) else emptySet()
    }

    /**
     * The collections of [leaves] gathered from another player's hand ([isAnotherPlayersHand]),
     * with every collection split or narrowed out of them — [handDisruptionTags]'s seed.
     */
    private fun handCollections(leaves: List<Effect>, eachPlayer: Player?, draws: Boolean, symmetric: Boolean): HashSet<String> {
        val theirHand = leaves.mapNotNullTo(HashSet()) { leaf ->
            // "Search target player's graveyard, hand, and library for all cards with that name"
            // (Cranial Extraction, Dispossess, Necromentia): a several-zone search that reaches the
            // hand strips it the same way.
            val (zones, player) = when (val source = (leaf as? GatherCardsEffect)?.source) {
                is CardSource.FromZone -> listOf(source.zone) to source.player
                is CardSource.FromMultipleZones -> source.zones to source.player
                else -> return@mapNotNullTo null
            }
            leaf.storeAs.takeIf { Zone.HAND in zones && isAnotherPlayersHand(player, eachPlayer, draws, symmetric) }
        }
        expandDerivedCollections(leaves, theirHand)
        return theirHand
    }

    /**
     * "Each opponent loses 3 life unless that player sacrifices a nonland permanent or discards a
     * card" (Torment of Hailfire, Torment of Scarabs' upkeep trigger) — an unless-clause an opponent
     * pays out of their hand — reads as [IntentTag.DISCARD], the same punisher
     * [EachPlayerDiscardsOrLoseLifeEffect] reads as: whichever they pick, the card or the life is
     * theirs to lose. The payer decides it, as in [handDisruptionTags]: an opponent by name, the
     * enchanted player (a Curse's victim), a target player slot, or `you` inside an iteration over
     * opponents. Our own "unless" is an upkeep cost and stays unread.
     *
     * The same punisher written as the opponent's choice between branches — "target opponent loses
     * 3 life unless they sacrifice a nonland permanent or discard a card" as a [ChooseActionEffect]
     * that player makes (Thornplate Intimidator) — reads the same when one branch takes a card from
     * their hand.
     */
    private fun discardPunisherTags(root: Effect, eachPlayer: Player?): Set<IntentTag> {
        val punishes = readingLeaves(root).any { leaf ->
            (leaf is PayOrSufferEffect && paidByAnOpponent(leaf.player, eachPlayer) && offersDiscard(leaf.cost)) ||
                // "Target player discards their hand unless they pay 7 life" (Tyrannize): the discard
                // is the suffer rather than the payment — their hand, or the life that buys it out,
                // is theirs to lose either way, so the suffer's own hand disruption reads it.
                (leaf is PayOrSufferEffect && paidByAnOpponent(leaf.player, eachPlayer) &&
                    IntentTag.DISCARD in handDisruptionTags(leaf.suffer, eachPlayer)) ||
                (leaf is ChooseActionEffect && !EffectWalker.choosesOwnBranch(leaf) && paidByAnOpponent(leaf.player, eachPlayer) &&
                    leaf.choices.any { IntentTag.DISCARD in handDisruptionTags(it.effect, eachPlayer) })
        }
        return if (punishes) setOf(IntentTag.DISCARD) else emptySet()
    }

    private fun paidByAnOpponent(payer: EffectTarget, eachPlayer: Player?): Boolean = when (payer) {
        is EffectTarget.ContextTarget, is EffectTarget.BoundVariable -> true
        is EffectTarget.PlayerRef -> payer.player in OPPONENT_PLAYERS || payer.player == Player.EnchantedPlayer ||
            payer.player == Player.TriggeringPlayer || payer.player == Player.ControllerOfTriggeringEntity ||
            (payer.player == Player.You && eachPlayer != null && !includesYou(eachPlayer))
        // "Unless that creature's controller pays {3}" (Kazuul): the controller of whatever triggered
        // it, an opponent's attacker or damage source — like [Player.TriggeringPlayer].
        EffectTarget.ControllerOfTriggeringEntity -> true
        EffectTarget.Controller -> eachPlayer != null && !includesYou(eachPlayer)
        else -> false
    }

    private fun offersDiscard(cost: PayCost): Boolean = when (cost) {
        is PayCost.Atom -> cost.atom is CostAtom.Discard || cost.atom is CostAtom.DiscardHand
        is PayCost.Choice -> cost.options.any(::offersDiscard)
        else -> false
    }

    /** Whether a gather from [player]'s hand reaches someone other than the ability's controller — see [handDisruptionTags]. */
    private fun isAnotherPlayersHand(player: Player, eachPlayer: Player?, draws: Boolean, symmetric: Boolean): Boolean = when (player) {
        in OPPONENT_PLAYERS -> true
        Player.You -> eachPlayer != null && (!includesYou(eachPlayer) || symmetric ||
            ((eachPlayer == Player.TriggeringPlayer || eachPlayer is Player.BoundVariable ||
                eachPlayer is Player.ContextPlayer || eachPlayer == Player.TargetPlayer) && !draws))
        // "That player discards that many cards" off a combat-damage trigger (Dreamstealer,
        // Hypnotic Specter): the player the trigger names is the one hit, as [losesAnOpponent]
        // reads them. An any-player trigger (Necrogen Mists, Oppression) names its controller too,
        // but those are the discard deck's locks, not a wheel's price.
        // "Its owner's graveyard, hand, and library" (Surgical Extraction), "then that player discards
        // a card" beside a bounce (Recoil): the owner of the target, which is aimed across the table.
        // An upkeep or end-step discard can also name the active player directly.
        Player.ActivePlayer, Player.TargetPlayer, Player.EachTargetedPlayer, Player.TriggeringPlayer,
        is Player.ContextPlayer, is Player.BoundVariable -> !draws
        // Warped Devotion names the owner of the permanent that triggered it.
        is Player.OwnerOf -> !draws && (player.entity is EffectTarget.ContextTarget ||
            player.entity == EffectTarget.TriggeringEntity)
        else -> false
    }

    /**
     * Each player discarding a card disrupts opposing hands, even when the controller draws
     * afterward (Kefka). A refill for the discarding players makes it a wheel instead (Flux).
     */
    private fun symmetricDiscardTags(root: Effect): Set<IntentTag> {
        val leaves = readingLeaves(root)
        val iterations = leaves.filterIsInstance<ForEachEffect>()
        val symmetric = iterations.filter { (it.space as? IterationSpace.Players)?.players in SYMMETRIC_PLAYERS }
        if (symmetric.isEmpty()) return emptySet()
        val refills = leaves.any { it is DrawUpToEffect || (it is DrawCardsEffect && it.target != EffectTarget.Controller) } ||
            iterations.any { loop -> readingLeaves(loop.body).any { it is DrawCardsEffect || it is DrawUpToEffect } }
        if (refills) return emptySet()
        val discards = symmetric.any {
            IntentTag.DISCARD in handDisruptionTags(it.body, (it.space as IterationSpace.Players).players, symmetric = true)
        } ||
            // The picks collected out of the loop and discarded together after it (Creeping Dread):
            // the move is outside the body, so the whole effect is read, the loop in its own frame.
            (symmetric.any { it.collectCollections.isNotEmpty() } &&
                IntentTag.DISCARD in handDisruptionTags(root, eachPlayer = null, symmetric = true))
        return if (discards) setOf(IntentTag.DISCARD) else emptySet()
    }

    /** The iteration spaces that visit every player, opponents included — "each player". */
    private val SYMMETRIC_PLAYERS: Set<Player> = setOf(
        Player.Each, Player.ActivePlayerFirst, Player.EachStartingWithYou, Player.EachStartingWithNextOpponent,
    )

    // A choice made by the spell controller for every seat, storing that seat in a group
    // on one branch, lets us include ourselves and leave out opponents (friend or foe).
    private fun casterLabelsPlayers(stages: List<Effect>, group: Player): Boolean {
        if (group !is Player.InCollection) return false
        return stages.filterIsInstance<ForEachEffect>().any { loop ->
            (loop.space as? IterationSpace.Players)?.players in SYMMETRIC_PLAYERS &&
                group.collection in loop.collectCollections.values &&
                EffectWalker.leaves(loop.body).filterIsInstance<ChooseActionEffect>().any { choice ->
                    choice.player == EffectTarget.PlayerRef(Player.ControllerOfSource) &&
                        choice.choices.any {
                            val store = it.effect as? StorePlayerEffect
                            store?.player == Player.You && loop.collectCollections[store.storeAs] == group.collection
                        }
                }
        }
    }

    private val HAND_DISRUPTION_DESTINATIONS = setOf(Zone.GRAVEYARD, Zone.EXILE, Zone.LIBRARY)

    /**
     * "Destroy all creatures" — a gather of the battlefield moved to the graveyard by destruction or
     * sacrifice, to exile, to hand, or into the library — reads as a wrath: [IntentTag.REMOVAL] and [IntentTag.SWEEPER], as the `ForEach`
     * spelling of the same card does in [tagsOf]. `Effects.DestroyAll` lowers to this shape.
     *
     * The gathered collection is followed through the steps that split or narrow it, as [digTags]
     * does. Narrowed by a filter, a pile or the remainder of a pick ("choose one to save, destroy the
     * rest"), it is still a group; the *picked* side of a selection (Haphazard Bombardment destroying
     * one of its aimed permanents) is spot removal, so it keeps [IntentTag.REMOVAL] alone.
     *
     * A gather of only our own permanents is a drawback or a cost, not an answer, and stays unread.
     */
    private fun destroyAllTags(root: Effect): Set<IntentTag> = destroyAll(root, eachPlayer = null).tags

    /**
     * [destroyAllTags]'s reading, plus whether a whole group it wipes can hold our own creatures.
     *
     * [eachPlayer] is the iteration a `ForEach` over players runs the pipeline in, or null outside
     * one. Inside it, `Player.You` is the *iterated* player, so "gather the creatures you control,
     * destroy them" spans every player the iteration visits — the Winnowing shape Unstable
     * Glyphbridge and Tragic Arrogance are written in. Outside it, the same gather is our own side
     * only, a drawback or a cost, and stays unread.
     */
    private fun destroyAll(root: Effect, eachPlayer: Player?): DestroyAllReading {
        val leaves = readingLeaves(root)
        val (groups, ours) = boardGroups(leaves, eachPlayer)
        if (groups.isEmpty()) return DestroyAllReading.NONE
        var reading = DestroyAllReading.NONE
        for (leaf in leaves) {
            // "Exile all artifacts your opponents control until this leaves the battlefield"
            // (Consulate Crackdown), "exile each creature with odd mana value" (Extinction Event):
            // the exile-all, a wrath that leaves nothing to recur — or one exiled pick, spot removal.
            // A pile the same effect brings back (Planar Guide's end-step return, Flickerform) is a
            // blink, not removal.
            val exiles = leaf is MoveCollectionEffect &&
                (leaf.destination as? CardDestination.ToZone)?.zone == Zone.EXILE &&
                leaves.none { other ->
                    other !== leaf && other is MoveCollectionEffect && other.from == leaf.from &&
                        (other.destination as? CardDestination.ToZone)?.zone != Zone.EXILE
                }
            val from = when {
                exiles && (leaf as MoveCollectionEffect).from in groups -> leaf.from
                leaf is MoveCollectionEffect && leaf.from in groups &&
                    (leaf.destination as? CardDestination.ToZone)?.zone == Zone.GRAVEYARD &&
                    (leaf.moveType == MoveType.Destroy || leaf.moveType == MoveType.Sacrifice) -> leaf.from
                // "Return all non-Elemental creatures to their owners' hands" (Sunderflock,
                // Aetherize, Hurkyl's Recall): the bounce-all, as the group-targeted bounce reads
                // in [tagsOf] — tempo removal, a wrath when it is still a whole group.
                leaf is MoveCollectionEffect && leaf.from in groups && leaf.faceDown == null &&
                    (leaf.destination as? CardDestination.ToZone)?.zone == Zone.HAND -> leaf.from
                // "Each player shuffles all permanents they own into their library" (Warp World, The
                // Great Aurora): the tuck-all — the bounce-all into the library instead of the hand,
                // a reset the caster reaches for when behind on board.
                leaf is MoveCollectionEffect && leaf.from in groups && leaf.faceDown == null &&
                    (leaf.destination as? CardDestination.ToZone)?.zone == Zone.LIBRARY -> leaf.from
                // Each owner orders their share of one battlefield group on their library
                // (Harmonic Convergence). Every member of the gathered group is moved.
                leaf is ForEachEffect && (leaf.space as? IterationSpace.Players)?.players in SYMMETRIC_PLAYERS -> {
                    val body = EffectWalker.leaves(leaf.body)
                    val split = body.filterIsInstance<FilterCollectionEffect>().singleOrNull() ?: continue
                    if (split.from !in groups || split.filter != GameObjectFilter.Any.ownedByYou()) continue
                    val move = body.filterIsInstance<MoveCollectionEffect>().singleOrNull() ?: continue
                    if (move.from != split.storeMatching ||
                        (move.destination as? CardDestination.ToZone)?.zone != Zone.LIBRARY) continue
                    split.from
                }
                // "Each opponent blights 1", "target opponent blights 2" (High Perfect Morcant,
                // Champion of the Weird): a -1/-1 counter on a creature they pick — the edict's
                // shrinking cousin, the same answer [counterTags] reads in a targeted -1/-1 counter.
                leaf is AddCountersToCollectionEffect && leaf.collectionName in groups &&
                    TargetPolarityAnalyzer.counterPolarity(leaf.counterType) == TargetPolarity.HARMFUL &&
                    leaf.counterType.ptDelta != null -> leaf.collectionName
                // "Exile all nonland permanents target player controls. Return the exiled cards at
                // the beginning of the next end step" (Sudden Disappearance): one player's board
                // taken away for the turn — removal that comes back, as the single-creature
                // [TEMPORARY_EXILE] reads, never the wrath or the exile for good. A pile that can
                // hold our own creatures (Planar Guide) is a blink of ours instead.
                leaf is MoveCollectionEffect && leaf.from in groups && leaf.from !in ours &&
                    (leaf.destination as? CardDestination.ToZone)?.zone == Zone.EXILE -> {
                    reading = DestroyAllReading(reading.tags + IntentTag.REMOVAL, reading.hitsOwnSide)
                    continue
                }
                else -> continue
            }
            val exile = if (exiles) setOf(IntentTag.EXILE_REMOVAL) else emptySet()
            reading = if (groups[from] == true) {
                DestroyAllReading(reading.tags + setOf(IntentTag.REMOVAL, IntentTag.SWEEPER) + exile, reading.hitsOwnSide || from in ours)
            } else {
                DestroyAllReading(setOf(IntentTag.REMOVAL) + reading.tags + exile, reading.hitsOwnSide)
            }
        }
        return reading
    }

    /** Whether every alternative of [filter] is one named object, at least one of them not the source itself. */
    private fun namesSingleTargets(filter: GameObjectFilter): Boolean {
        val alternatives = filter.anyOf.ifEmpty { listOf(filter) }
        return alternatives.any { branch -> branch.statePredicates.any { it is StatePredicate.IsEntity } } &&
            alternatives.all { branch ->
                branch.statePredicates.any { it is StatePredicate.IsEntity || it == StatePredicate.IsSource }
            }
    }

    /**
     * The battlefield groups [destroyAll] reads a wipe off: collection name -> whether it is still a
     * whole group rather than a picked few, and the collections that can hold our own creatures.
     *
     * A loop over players that hands its per-player collections out ([ForEachEffect.collectCollections])
     * hands its groups out too: "each player chooses an artifact, a creature, an enchantment and a
     * planeswalker they control, then sacrifices the rest" (Cataclysmic Gearhulk, Mythos of
     * Snapdax, Single Combat) gathers each player's permanents inside the loop, read in the loop's
     * frame, and sacrifices the unchosen rest of all of them at once after it.
     */
    private fun boardGroups(leaves: List<Effect>, eachPlayer: Player?): Pair<HashMap<String, Boolean>, HashSet<String>> {
        val groups = HashMap<String, Boolean>()
        val ours = HashSet<String>()
        for (leaf in leaves) {
            val loop = leaf as? ForEachEffect
            val players = (loop?.space as? IterationSpace.Players)?.players
            // A group loop can mark the visited permanent conditionally (e.g. on tails)
            // and destroy the marked group together after the last visit.
            val group = (loop?.space as? IterationSpace.Group)?.filter
            if (loop != null && group != null && loop.collectCollections.isNotEmpty()) {
                // Inside a loop over players, "you control" is the visited player's (Giant Albatross).
                val visitedPlayers = eachPlayer != null && group.scope == Scope.Battlefield &&
                    group.baseFilter.controllerPredicate == ControllerPredicate.ControlledByYou
                if (onlyOurCreatures(group) && !visitedPlayers) continue
                val marked = closedCollections(readingLeaves(loop.body)) { it == CardSource.Entity(EffectTarget.IterationEntity) }
                for ((each, all) in loop.collectCollections) {
                    if (each !in marked) continue
                    groups[all] = !pickedByTheFight(group)
                    if (groupHitsYou(group) && (!visitedPlayers || includesYou(eachPlayer))) ours += all
                }
                continue
            }
            if (loop != null && players != null && loop.collectCollections.isNotEmpty()) {
                val (inner, innerOurs) = boardGroups(readingLeaves(loop.body), players)
                for ((each, all) in loop.collectCollections) {
                    val whole = inner[each] ?: continue
                    groups[all] = (groups[all] ?: false) || whole
                    if (each in innerOurs) ours += all
                }
                continue
            }
            if (leaf !is GatherCardsEffect) continue
            // "Destroy each creature blocking or blocked by it" (Abu Ja'far), "put it and each
            // creature blocking or blocked by it on top of their owners' libraries" (Vortex
            // Elemental): the creatures in combat with the source are the opponent's few, picked
            // by the fight rather than by a target — spot removal, never a whole group.
            if (leaf.source == CardSource.LastKnownCombatPairedWithSource) {
                groups[leaf.storeAs] = groups[leaf.storeAs] ?: false
                continue
            }
            // "Destroy all Auras attached to target land" (Street Sweeper), "exile it and all Auras
            // attached to it" (Silence the Believers): what hangs off one permanent is a few, picked
            // by that host — spot removal of the attachments, never a whole group. Attachments
            // confined to our own (Orzhov Charm returning "all Auras you control attached to it")
            // are the rescue's passengers, not an answer.
            val attached = leaf.source as? CardSource.AttachedTo
            if (attached != null) {
                if (attached.zone == Zone.BATTLEFIELD &&
                    attached.filter.controllerPredicate != ControllerPredicate.ControlledByYou
                ) groups[leaf.storeAs] = groups[leaf.storeAs] ?: false
                continue
            }
            val (player, filter) = when (val source = leaf.source) {
                is CardSource.BattlefieldMatching -> {
                    if (source.group.scope != Scope.Battlefield) {
                        // A named object is at most spot removal. Returning our own source is a self-bounce.
                        if (source.group.scope != Scope.Self && source.player != Player.You) {
                            groups.putIfAbsent(leaf.storeAs, false)
                        }
                        continue
                    }
                    source.player to source.filter
                }
                is CardSource.ControlledPermanents -> source.player to source.filter
                // "Defending player exiles two permanents they control" (Bane of Bala Ged), and the
                // zone-gathered sweepers/edicts (Sunfall, Flood of Tears, Doomfall): the battlefield
                // gathered as a zone is the same board, an edict when its player picks.
                is CardSource.FromZone -> if (source.zone == Zone.BATTLEFIELD) source.player to source.filter else continue
                // "Each player shuffles all cards from their hand and all permanents they own into
                // their library" (The Great Aurora): the board pooled with other zones is still the
                // whole board — the hand half rides along in the same move.
                is CardSource.FromMultipleZones -> if (Zone.BATTLEFIELD in source.zones) source.player to source.filter else continue
                else -> continue
            }
            // "Destroy the creature enchanted Equipment is attached to" (Artificer's Hex): a filter
            // reaching through the source's own host names one permanent at most — spot removal
            // aimed by where the Aura was cast, never a whole group.
            if (TargetPolarityAnalyzer.carriesSourceHost(filter)) {
                groups[leaf.storeAs] = groups[leaf.storeAs] ?: false
                continue
            }
            // "Exile Mangara and target permanent" (Mangara of Corondor): a filter whose every
            // alternative names one object — the target, the source — is spot removal plus its
            // price, never a whole group.
            if (namesSingleTargets(filter)) {
                groups[leaf.storeAs] = groups[leaf.storeAs] ?: false
                continue
            }
            val ownOnly = player == Player.You || filter.controllerPredicate == ControllerPredicate.ControlledByYou
            if (ownOnly && eachPlayer == null) continue
            // "Exile those tokens when Mysterio leaves the battlefield", Tetravus taking its
            // Tetravites back: the source's own creations, wherever they now sit, are its upkeep or
            // its drawback — never an answer to anyone's board.
            if (StatePredicate.CreatedBySource in filter.statePredicates) continue
            // An upkeep loop over the active player evaluates "you control" for that player
            // (Noetic Scales). It can clear the opposing board just as it can clear ours.
            // In an opponent loop the same gather belongs to the visited opponent.
            // A later selection can narrow each group before the results are pooled.
            val visitedOpponent = eachPlayer == Player.EachOpponent && ownOnly
            if (filter.controllerPredicate == ControllerPredicate.ControlledByYou &&
                eachPlayer != Player.ActivePlayer && !visitedOpponent
            ) continue
            groups[leaf.storeAs] = true
            // "Exile all attacking creatures target player controls" (Settle the Wreckage) answers
            // the player you point it at — one-sided, like a target-opponent gather.
            val opponentsOnly = visitedOpponent || opponentsOnly(filter.controllerPredicate) ||
                filter.controllerPredicate == ControllerPredicate.ControlledByTargetPlayer ||
                filter.controllerPredicate is ControllerPredicate.ControlledByReferencedPlayer ||
                (player == Player.You && eachPlayer != null && !includesYou(eachPlayer)) ||
                // "… target player controls" spelled as the gather's player (Sudden Disappearance),
                // the same one-sided aim as the target-player controller predicate above.
                player == Player.TargetPlayer ||
                player in OPPONENT_PLAYERS
            if (!opponentsOnly && SynergyAxes.couldBeCreature(filter)) ours += leaf.storeAs
        }
        do {
            val before = groups.toMap()
            for (leaf in leaves) {
                // The *picked* side of a choice is a few, not the group: a selection's chosen cards,
                // or the one-per-category picks of a per-category edict (Perilous Predicament
                // sacrificing an artifact creature and a nonartifact creature is spot removal).
                val picked = when (leaf) {
                    is SelectFromCollectionEffect -> leaf.storeSelected.takeIf { leaf.from in groups }
                    is ChooseOnePerCategoryEffect -> leaf.storeAs.takeIf { leaf.from in groups }
                    is VoteEffect -> leaf.storeWinnersAs.takeIf { leaf.from in groups }
                    else -> null
                }
                for (name in derivedCollections(leaf, groups.keys)) {
                    val parentIsGroup = sourcesOf(leaf).any { groups[it] == true }
                    groups[name] = (groups[name] ?: false) || (parentIsGroup && name != picked)
                    if (sourcesOf(leaf).any { it in ours }) ours += name
                }
            }
        } while (groups != before)
        return groups to ours
    }

    private data class DestroyAllReading(val tags: Set<IntentTag>, val hitsOwnSide: Boolean) {
        companion object {
            val NONE = DestroyAllReading(emptySet(), hitsOwnSide = false)
        }
    }

    /** Whether an iteration over [players] visits our side: ours, or a teammate's (see [runsForYou]). */
    private fun includesYou(players: Player): Boolean = players != Player.EachOtherPlayer && players !in OPPONENT_PLAYERS

    /** The players that are always an opponent of the ability's controller; shared with [SynergyAxes]. */
    internal val OPPONENT_PLAYERS: Set<Player> = setOf(
        Player.EachOpponent, Player.AnOpponent, Player.TargetOpponent, Player.ChosenOpponent,
        Player.DefendingPlayer, Player.EachDefendingPlayer, Player.EachAttackedPlayer,
    )

    /**
     * Whether [card] has a sweeper that can also hit its own controller's creatures — Wrath of God,
     * Pyroclasm, Bane of the Living's "all creatures get -X/-X", Unstable Glyphbridge — rather than
     * a one-sided one (Plague Wind, Massacre Wurm) that only clears the opponent's board, or a wipe
     * of something no creature is (Global Ruin's lands, an artifact wipe).
     *
     * Reads the spell and its triggered abilities, not its activated ones: a symmetric activation
     * (Pestilence, Thrashing Wumpus) is a choice the controller makes each turn, and a creature
     * deck can simply not use it, while a wrath on resolution or an enters-the-battlefield wipe
     * happens whether the deck likes it or not. This is the deckbuilder's question — "does this
     * fight the rest of my deck?" — and nothing else reads it.
     */
    fun sweepsOwnSide(card: CardDefinition): Boolean = ownSweepCache.getOrPut(card.name) {
        (listOf(card.script) + card.cardFaces.map { it.script }).any { script ->
            EffectWalker.slots(script).any { it.origin != EffectWalker.Origin.ACTIVATED && ownSideSweep(it.effect) } ||
                script.stateTriggeredAbilities.any { ownSideSweep(it.effect) }
        }
    }

    private fun ownSideSweep(root: Effect): Boolean {
        if (destroyAll(root, eachPlayer = null).hitsOwnSide) return true
        return readingLeaves(root).any { leaf ->
            when {
                leaf is ForEachEffect -> when (val space = leaf.space) {
                    is IterationSpace.Group -> IntentTag.SWEEPER in tagsOf(leaf) && groupHitsYou(space.filter)
                    is IterationSpace.Players ->
                        includesYou(space.players) &&
                            (destroyAll(leaf.body, eachPlayer = space.players).hitsOwnSide || ownSideSweep(leaf.body))
                    else -> false
                }
                IntentTag.SWEEPER !in tagsOf(leaf) -> false
                else -> (groupTargetOf(leaf) as? EffectTarget.GroupRef)?.let { groupHitsYou(it.filter) } ?: false
            }
        }
    }

    /** The same counter on either side can pay us in tokens when the bearer dies. */
    internal fun rewardsMarkedDeath(source: CardDefinition, type: CounterType): Boolean =
        source.script.triggeredAbilities.any { ability ->
            val death = ability.trigger as? EventPattern.ZoneChangeEvent ?: return@any false
            death.from == Zone.BATTLEFIELD && death.to == Zone.GRAVEYARD &&
                death.filter.statePredicates.any { it is StatePredicate.HasCounter && it.counterType == type } &&
                (ability.effect as? CreateTokenEffect)?.count ==
                    com.wingedsheep.sdk.dsl.DynamicAmounts.countersOnTriggering(type)
        }

    /**
     * What putting a marker counter on another permanent is for, when only [source]'s other abilities
     * say ([TargetPolarityAnalyzer.markerCounterPolarity]). "Put a fate counter on another target
     * creature" beside "exile target creature that has a fate counter on it" (Triad of Fates) is the
     * targeting half of that removal. A counter whose bearers [source]'s static gives defender
     * (Aurification's gold counter) locks the creature down and leaves it on the battlefield.
     *
     * No target is needed when the permanents marked can only be someone else's: "put a slime counter
     * on each creature you don't control" beside "-1/-1 for each slime counter on them" (Toxrill) is
     * the sweep a -1/-1 counter on each of them would be, and "choose four nonenchantment permanents
     * you don't control and put an aim counter on each" (Haphazard Bombardment) picks what its end
     * step destroys.
     *
     * "Put a spore counter on each Fungus" beside "+1/+1 for each spore counter on it" (Thelon of
     * Havenwood) is the growth a +1/+1 counter on each of them would be.
     */
    private fun markerCounterTags(source: CardDefinition?, leaves: List<Effect>, requirements: List<TargetRequirement>): Set<IntentTag> {
        if (source == null) return emptySet()
        val tags = HashSet<IntentTag>()
        fun mark(type: CounterType, wholeGroup: Boolean) {
            if (TargetPolarityAnalyzer.counterPolarity(type) != null ||
                TargetPolarityAnalyzer.markerCounterPolarity(source, type, TargetPolarityAnalyzer.NO_DEFINITIONS) != TargetPolarity.HARMFUL
            ) return
            val locks = TargetPolarityAnalyzer.counterCarrierPolarity(source, type) == TargetPolarity.HARMFUL &&
                !TargetPolarityAnalyzer.counterShrinksCarrier(source, type)
            tags += if (locks) IntentTag.NEUTRALIZE else IntentTag.REMOVAL
            if (wholeGroup && !locks) tags += IntentTag.SWEEPER
        }
        for (leaf in leaves) when (leaf) {
            is AddDynamicCountersEffect -> if (leaf.target == EffectTarget.Self) {
                // A marker on the source grows it when its printed P/T bonus counts that marker.
                val count = DynamicAmount.EntityProperty(EffectTarget.Self, EntityNumericProperty.CounterCount(leaf.counterType))
                if (source.script.staticAbilities.any {
                        it is GrantDynamicStats && it.filter.scope == Scope.Self &&
                            (it.powerBonus == count || it.toughnessBonus == count) && !isStatPenalty(it)
                    }
                ) tags += IntentTag.PUMP
            }
            is AddCountersEffect -> {
                if (!hitsAnotherPermanent(leaf.target)) continue
                if (rewardsMarkedDeath(source, leaf.counterType)) tags += IntentTag.TOKEN_MAKER
                if (!TargetPolarityAnalyzer.targetsOwnSide(leaf.target, requirements)) mark(leaf.counterType, wholeGroup = false)
                if (!TargetPolarityAnalyzer.ownSideCanFill(leaf.target, requirements)) continue
                // A static granting a keyword to our creatures with that marker makes placing
                // the marker on one of ours the same grant (e.g. a divinity counter).
                for (grant in source.script.staticAbilities.filterIsInstance<GrantKeyword>()) {
                    val filter = grant.filter.baseFilter
                    if ((filter.controllerPredicate == null || filter.controllerPredicate == ControllerPredicate.ControlledByYou) &&
                        filter.statePredicates.any { it is StatePredicate.HasCounter && it.counterType == leaf.counterType }
                    ) tags += keywordTags(grant.keyword)
                }
            }
            is ForEachEffect -> {
                val group = (leaf.space as? IterationSpace.Group)?.filter ?: continue
                val placed = EffectWalker.payoffLeaves(leaf.body)
                    .filterIsInstance<AddCountersEffect>()
                    .filter { it.target == EffectTarget.IterationEntity }
                if (opponentsOnly(group.baseFilter.controllerPredicate)) {
                    placed.forEach { mark(it.counterType, wholeGroup = true) }
                } else if (placed.any { TargetPolarityAnalyzer.counterGrowsCarrier(source, it.counterType) }) {
                    tags += IntentTag.PUMP
                }
            }
            is AddCountersToCollectionEffect -> {
                val theirs = closedCollections(leaves) {
                    it is CardSource.BattlefieldMatching && opponentsOnly(it.filter.controllerPredicate)
                }
                if (leaf.collectionName in theirs) mark(leaf.counterType, wholeGroup = false)
                // A choice shared around the table can still pick opposing permanents. When an
                // activation destroys the marked group, placing a marker selects a future victim.
                if (leaf.collectionName in boardGroups(leaves, eachPlayer = null).first &&
                    source.script.activatedAbilities.any { removesGatheredBearers(it.effect, leaf.counterType) }
                ) tags += IntentTag.REMOVAL
            }
            else -> {}
        }
        return tags
    }

    /**
     * Whether [effect] removes permanents it gathers off the battlefield by their [type] counter —
     * "if two or more permanents you don't control have an aim counter on them, destroy one of those
     * permanents at random" (Haphazard Bombardment).
     */
    internal fun removesGatheredBearers(effect: Effect, type: CounterType): Boolean {
        val leaves = readingLeaves(effect)
        fun selectsBearers(filter: GameObjectFilter) =
            filter.statePredicates.any { it is StatePredicate.HasCounter && it.counterType == type }
        // A group destruction or theft can visit each bearer directly without gathering a collection.
        for (loop in leaves.filterIsInstance<ForEachEffect>()) {
            val group = (loop.space as? IterationSpace.Group)?.filter ?: continue
            if (group.scope == Scope.Battlefield && selectsBearers(group.baseFilter) &&
                EffectWalker.payoffLeaves(loop.body).any {
                    (it is MoveToZoneEffect && it.target == EffectTarget.IterationEntity && it.byDestruction) ||
                        (it is GainControlEffect && it.target == EffectTarget.IterationEntity &&
                            group.baseFilter.controllerPredicate != ControllerPredicate.ControlledByYou)
                }
            ) return true
        }
        val bearers = closedCollections(leaves) { source ->
            source is CardSource.BattlefieldMatching && selectsBearers(source.filter)
        }
        return leaves.any { it is MoveCollectionEffect && it.from in bearers } && IntentTag.REMOVAL in destroyAllTags(effect)
    }

    /** A harmful counter (see [TargetPolarityAnalyzer.counterPolarity]) put on a target only our side can fill. */
    internal fun harmsOwnTarget(type: CounterType, target: EffectTarget, requirements: List<TargetRequirement>): Boolean =
        TargetPolarityAnalyzer.counterPolarity(type) == TargetPolarity.HARMFUL &&
            TargetPolarityAnalyzer.targetsOwnSide(target, requirements)

    /** Taking a beneficial counter (+1/+1) off a creature on our own side: a price, never removal. */
    private fun losesOwnBenefit(type: CounterType, target: EffectTarget, requirements: List<TargetRequirement>): Boolean =
        TargetPolarityAnalyzer.counterPolarity(type) == TargetPolarity.BENEFICIAL &&
            TargetPolarityAnalyzer.targetsOwnSide(target, requirements)

    /**
     * Whether every removal step of a group loop's [body] lands on a declared target — "each
     * creature you control with a +1/+1 counter on it deals damage equal to its power to that
     * creature" (Nissa's Judgment): the group is the biters, not the victims, so it is one-target
     * removal rather than a wrath.
     */
    private fun bitesOnlyAChosenTarget(body: Effect): Boolean {
        val removal = EffectWalker.payoffLeaves(body).filter { IntentTag.REMOVAL in effectTags(it) }
        return removal.isNotEmpty() && removal.all {
            val target = groupTargetOf(it)
            target is EffectTarget.ContextTarget || target is EffectTarget.BoundVariable
        }
    }

    /** The target of the leaf shapes [removalTags] reads a group off. */
    private fun groupTargetOf(effect: Effect): EffectTarget? = when (effect) {
        is MoveToZoneEffect -> effect.target
        is MoveUntilSourceLeavesEffect -> effect.target
        is PutOnLibraryPositionOfChoiceEffect -> effect.target
        is DealDamageEffect -> effect.target
        is ModifyStatsEffect -> effect.target
        is SetBaseStatsEffect -> effect.target
        is AddCountersEffect -> effect.target
        is AddDynamicCountersEffect -> effect.target
        is AddCountersWithLimitEffect -> effect.target
        else -> null
    }

    /**
     * A group confined to the creatures in a block with one named creature — "each creature it
     * blocked this combat" (Cathedral Membrane), "all creatures that blocked or were blocked by
     * it this turn" (Gaze of the Gorgon), "each creature blocking or blocked by this creature",
     * "each creature that dealt damage to this creature this turn" (Giant Albatross):
     * the few the fight picked, not a whole side of the board. Spot removal, never a sweeper.
     */
    private fun pickedByTheFight(group: GroupFilter): Boolean =
        group.baseFilter.statePredicates.any {
            it is StatePredicate.BlockPairedWithEntity ||
                it == StatePredicate.IsBlockedBySource ||
                it == StatePredicate.IsBlockingSource ||
                it == StatePredicate.IsCombatPairedWithSource ||
                it == StatePredicate.DealtDamageToSourceThisTurn ||
                it is StatePredicate.IsBlockingEntity
        }

    /**
     * A permanent's own "if this would be put into a graveyard [from the battlefield], put it on top
     * of its owner's library / into its owner's hand instead" — the card comes back to be cast
     * again rather than being lost. A shuffle into the library (Progenitus) or the bottom (Nissa's
     * Chosen) doesn't return it.
     */
    internal fun keepsItsCardOnDeath(replacement: ReplacementEffect): Boolean {
        if (replacement !is RedirectZoneChange || !replacement.selfOnly) return false
        val event = replacement.appliesTo as? EventPattern.ZoneChangeEvent ?: return false
        if (event.to != Zone.GRAVEYARD || (event.from != null && event.from != Zone.BATTLEFIELD)) return false
        return when (replacement.newDestination) {
            Zone.HAND -> true
            Zone.LIBRARY -> replacement.placement == com.wingedsheep.sdk.scripting.effects.ZonePlacement.Default
            else -> false
        }
    }

    /** A battlefield group only our own permanents fill — "Sliver creatures you control", "Ninjas you control". */
    private fun grantsOnlyToOwnGroup(group: GroupFilter): Boolean =
        group.scope == Scope.Battlefield && group.baseFilter.controllerPredicate == ControllerPredicate.ControlledByYou

    /** The helpful triggers [script]'s statics hand to each of our own creatures — "Ninjas you control have", "All Slivers have". */
    private fun triggersGivenToOurCreatures(script: CardScript): List<TriggeredAbility> =
        script.staticAbilities.filterIsInstance<GrantTriggeredAbility>()
            .filter { grantsOnlyToOwnGroup(it.filter) || sharedWithCreatureType(it.filter) }
            .map { it.ability }
            .filter { TargetPolarityAnalyzer.grantedTriggerPolarity(it) == TargetPolarity.BENEFICIAL }

    /** The activated twin of [triggersGivenToOurCreatures]: "All Sliver creatures have '{T}: …'" (Psionic Sliver). */
    private fun activationsGivenToOurCreatures(script: CardScript): List<ActivatedAbility> =
        script.staticAbilities.filterIsInstance<GrantActivatedAbility>()
            .filter { it.recipientZone == Zone.BATTLEFIELD && (grantsOnlyToOwnGroup(it.filter) || sharedWithCreatureType(it.filter)) }
            .map { it.ability }
            .filter { TargetPolarityAnalyzer.grantedActivatedPolarity(it) != TargetPolarity.HARMFUL }

    private fun groupHitsYou(group: GroupFilter): Boolean =
        !opponentsOnly(group.baseFilter.controllerPredicate) && SynergyAxes.couldBeCreature(group.baseFilter)

    /** "… an opponent controls" or "… you don't control": from our seat, both name the other side's permanents. */
    internal fun someoneElses(predicate: ControllerPredicate?): Boolean =
        predicate == ControllerPredicate.ControlledByOpponent ||
            predicate is ControllerPredicate.Not && predicate.predicate == ControllerPredicate.ControlledByYou

    /** [someoneElses], or the same of ownership: "… an opponent owns", "cards you don't own". */
    internal fun someoneElsesOrOwned(predicate: ControllerPredicate?): Boolean =
        someoneElses(predicate) || predicate == ControllerPredicate.OwnedByOpponent ||
            predicate is ControllerPredicate.Not && predicate.predicate == ControllerPredicate.OwnedByYou

    /** Whether a filter with [predicate] only matches permanents an opponent controls. */
    internal fun opponentsOnly(predicate: ControllerPredicate?): Boolean = when (predicate) {
        ControllerPredicate.ControlledByOpponent,
        ControllerPredicate.ControlledByTargetOpponent,
        ControllerPredicate.ControlledByDefendingPlayer -> true
        is ControllerPredicate.Not -> predicate.predicate == ControllerPredicate.ControlledByYou
        is ControllerPredicate.And -> predicate.predicates.any(::opponentsOnly)
        else -> false
    }

    /** The collections [leaf] reads from, for the steps [derivedCollections] follows. */
    private fun sourcesOf(leaf: Effect): List<String> = when (leaf) {
        is SelectFromCollectionEffect -> listOf(leaf.from)
        is FilterCollectionEffect -> listOf(leaf.from)
        is ChoosePileEffect -> leaf.piles
        is VoteEffect -> listOfNotNull(leaf.from)
        is ChooseOnePerCategoryEffect -> listOf(leaf.from)
        is MoveCollectionEffect -> listOf(leaf.from)
        is ShufflePileEffect -> leaf.from
        else -> emptyList()
    }

    /**
     * "Look at the top N cards of your library and put one of them into your hand" — a gather from
     * our own library top, and a move of those same cards (or the ones picked from among them) into
     * our hand — reads as [IntentTag.DRAW].
     *
     * Neither leaf says it alone: the gather is plumbing every mill, impulse and scry shares, and
     * the move to hand is how a regrowth ends too. So the move must carry the gathered cards: the
     * named collection is followed through every step that splits or narrows it (a selection, a
     * pile, a filter). Grapple with the Past mills and then returns a card from the *graveyard* —
     * a different collection — and stays unread here.
     *
     * A lasting impulse grant reads the same off **any** player's library top: "exile cards equal to
     * its power from the top of its owner's library; you may cast spells from among them" (Dead
     * Man's Chest, an opponent's library) hands us cards as surely as an impulse off our own does.
     * A move into a hand stays own-library only: whose hand the cards land in is the question there.
     *
     * So does casting them on the spot: "exile the top card of each player's library, then you may
     * cast any number of spells from among those cards without paying their mana costs" (Etali,
     * Primal Storm; Gix's and Kotis's spins on it) puts spells on the stack that never cost a card
     * from hand — the impulse with its window closed at resolution instead of at cleanup, which is
     * no loss, since nothing waits to be spent later.
     *
     * So does offering them one at a time: "for each of those cards, put that card into your hand
     * unless any opponent pays 3 life" (Sword-Point Diplomacy) — a for-each over the gathered cards
     * whose body moves each into our hand, directly or behind an opponents' punisher payment. The
     * opponent picks which, but either branch is ours: the card, or the life it cost them.
     *
     * [turnAhead] — the slot is a trigger at the start of our own turn ([EffectWalker.firesWithItsTurnAhead]) —
     * lets a "this turn" impulse read as a draw too: see [isLastingImpulse].
     */
    private fun digTags(root: Effect, turnAhead: Boolean = false): Set<IntentTag> {
        val leaves = readingLeaves(root)
        val fromOurTop = collectionsFromTop(leaves) { it == Player.You }
        val fromLibrary = collectionsFromTop(leaves, includeBottom = true) { true }
        // Seek adds cards to our hand without giving us a choice of what to take.
        val sought = leaves.filterIsInstance<SelectFromCollectionEffect>().filter { pick ->
            pick.selection is SelectionMode.Random && leaves.any { gather ->
                gather is GatherCardsEffect && gather.storeAs == pick.from && gather.isBlindLibraryPool()
            }
        }.map { it.storeSelected }
        val movesThemToOurHand = leaves.any {
            it is MoveCollectionEffect && (it.from in fromOurTop || it.from in sought) &&
                (it.destination as? CardDestination.ToZone)?.let { to -> to.zone == Zone.HAND && to.player == Player.You } == true
        }
        // A later Saga chapter can grant access to cards banked by an earlier chapter.
        val grants = leaves.filterIsInstance<GrantMayPlayFromExileEffect>().filter(::grantsToUs)
        val playable = if (grants.isEmpty()) emptySet() else
            fromLibrary + linkedPile(leaves) + closedCollections(leaves) {
                it == CardSource.ExiledAsCost || (it is CardSource.FromZone && it.zone == Zone.GRAVEYARD && it.player == Player.You)
            } +
                opposingGraveyardCards(leaves, iteratesOpponents = false)
        // Casting a card already in our exile pile (e.g. a foretold card) for free
        // saves its mana cost. Merely naming an exiled card confers no such benefit.
        val freeFromExile = grants.filter { it.withoutPayingManaCost }
        val exiled = if (freeFromExile.isEmpty()) emptySet() else closedCollections(leaves) {
            it is CardSource.FromZone && it.zone == Zone.EXILE && it.player == Player.You
        }
        // A live play window can supply its own cards without capturing a pile at resolution.
        val accessible = grants.filter { it.from in playable || (it.from == null && it.includeMatchingExiledCards != null) }
        val grantsThemToUs = accessible.any { isLastingImpulse(it, turnAhead) }
        val grantsThemThisTurn = accessible.isNotEmpty()
        val castsThemNow = leaves.any { it is CastAnyNumberFromCollectionWithoutPayingCostEffect && it.from in fromLibrary }
        // A single spell from the revealed cards, cast now at its normal cost (Nathan Drake).
        // We need mana left to use the opportunity, even when the card belongs to an opponent.
        val paidCastNow = leaves.any {
            it is CastFromCollectionWithoutPayingCostEffect && it.payManaCost &&
                it.caster == Chooser.Controller && it.from in fromLibrary
        }
        val offersThemToOurHand = EffectWalker.payoffLeaves(root).any {
            it is ForEachEffect && (it.space as? IterationSpace.Collection)?.collection in fromOurTop &&
                EffectWalker.payoffLeaves(it.body).any(::putsTheIteratedCardIntoHand)
        }
        // "Put any number of creature and/or land cards from among them onto the battlefield"
        // (Nissa, Genesis Mage's −10, Collected Company, Animist's Awakening): the cards come off our
        // library top into play instead of into hand — card advantage that skips the casting. A
        // face-down move (manifest, cloak) is a 2/2 rather than the card itself, and stays unread.
        // A stolen reveal is also a card for us, provided it doesn't enter for its owner.
        val putsThemOntoOurBattlefield = leaves.any {
            when (it) {
                is MoveCollectionEffect -> it.from in fromLibrary && it.faceDown == null &&
                    (!it.underOwnersControl || it.from in fromOurTop) &&
                    (it.destination as? CardDestination.ToZone)?.let { to -> to.zone == Zone.BATTLEFIELD && to.player == Player.You } == true
                is MoveToZoneEffect -> it.destination == Zone.BATTLEFIELD && it.controllerOverride == EffectTarget.Controller &&
                    (it.target as? EffectTarget.PipelineTarget)?.collectionName in fromLibrary
                else -> false
            }
        }
        return when {
            movesThemToOurHand || grantsThemToUs || castsThemNow || offersThemToOurHand || putsThemOntoOurBattlefield ->
                setOf(IntentTag.DRAW)
            freeFromExile.any { it.from in exiled } -> setOf(IntentTag.FREE_SPELL)
            grantsThemThisTurn || paidCastNow -> setOf(IntentTag.IMPULSE)
            else -> emptySet()
        } + stolenSearchTags(leaves, turnAhead)
    }

    /**
     * "Search target opponent's library for a card and exile it … You may play that card for as long
     * as it remains exiled" (Praetor's Grasp): a search we make of another player's library, whose
     * find we may play from then on, is the card we went looking for — [IntentTag.TUTOR], out of
     * their deck. A search of our own library reads so at its gather ([tagsOf]).
     *
     * "Until end of turn, you may play that card" (Thada Adel, Acquisitor's combat-damage trigger)
     * is the same tutor when the grant comes with its turn ahead ([turnAhead]: the second main
     * phase still to come, see [isLastingImpulse]). Made with no main phase sure to follow, the
     * this-turn theft is a card to spend now, not one banked: [IntentTag.IMPULSE], as the
     * this-turn exile off a library top reads in [digTags].
     */
    private fun stolenSearchTags(leaves: List<Effect>, turnAhead: Boolean = false): Set<IntentTag> {
        val found = leaves.mapNotNullTo(HashSet()) { leaf ->
            (leaf as? GatherCardsEffect)?.takeIf {
                val source = it.source as? CardSource.FromZone
                it.search && it.searcher == Player.You && source?.zone == Zone.LIBRARY && source.player != Player.You
            }?.storeAs
        }
        if (found.isEmpty()) return emptySet()
        expandDerivedCollections(leaves, found)
        val grants = leaves.filter { it is GrantMayPlayFromExileEffect && it.from in found }.map { it as GrantMayPlayFromExileEffect }
        return when {
            grants.any { isLastingImpulse(it, turnAhead) } -> setOf(IntentTag.TUTOR)
            grants.any(::grantsToUs) -> setOf(IntentTag.IMPULSE)
            else -> emptySet()
        }
    }

    /**
     * The body step of a for-each over our gathered cards that puts the one iterated into its owner's
     * (our) hand — directly, or as what happens when no opponent pays to stop it (the punisher shape;
     * an opponent paying spends a resource of theirs, so either branch is a payoff of ours).
     */
    private fun putsTheIteratedCardIntoHand(leaf: Effect): Boolean = when (leaf) {
        is MoveToZoneEffect -> leaf.target == EffectTarget.IterationEntity && leaf.destination == Zone.HAND
        is AnyPlayerMayPayEffect -> leaf.eligiblePlayers == Player.EachOpponent &&
            leaf.consequenceIfNonePaid?.let { EffectWalker.payoffLeaves(it).any(::putsTheIteratedCardIntoHand) } == true
        else -> false
    }

    /**
     * "Target player reveals cards from the top of their library until they reveal a land card, then
     * puts those cards into their graveyard" (Balustrade Spy; Tunnel Vision; Sméagol, Helpful Guide's
     * "and the rest into their graveyard"): a [GatherUntilMatchEffect] off a library that can be an
     * opponent's, whose cards — or the ones split from them — are binned. A mill of unknown depth,
     * read as [IntentTag.MILL] like the fixed-count mill ([CardSource.TopOfLibrary.isMill]) is, under
     * the same [canMillOpponent] line. Inside "each opponent …" ([eachPlayer], Consuming
     * Aberration) `You` is the opponent visited. Our own library binned is self-mill fuel, no MILL
     * claim; revealed cards put onto the battlefield, into a hand or back into the library
     * (Polymorph, Madcap Experiment, Aurora Awakener) are no mill either.
     */
    private fun revealUntilMillTags(root: Effect, eachPlayer: Player? = null): Set<IntentTag> {
        val leaves = readingLeaves(root)
        val iteratesOpponents = eachPlayer in OPPONENT_PLAYERS
        val revealed = HashSet<String>()
        for (leaf in leaves) {
            if (leaf is GatherUntilMatchEffect && (canMillOpponent(leaf.player) || (iteratesOpponents && leaf.player == Player.You))) {
                revealed += listOf(leaf.storeMatch, leaf.storeRevealed)
            }
        }
        if (revealed.isEmpty()) return emptySet()
        expandDerivedCollections(leaves, revealed)
        val binned = leaves.any {
            it is MoveCollectionEffect && it.from in revealed &&
                (it.destination as? CardDestination.ToZone)?.zone == Zone.GRAVEYARD
        }
        return if (binned) setOf(IntentTag.MILL) else emptySet()
    }

    /**
     * "Each player mills five cards" (Chill of Foreboding), "each opponent mills two": a fixed mill
     * inside a loop over players whose `You` is the player visited ([players]). It reaches every
     * opponent's library — [IntentTag.MILL], the same claim [canMillOpponent] reads off a
     * target-player mill — whatever it also bins of ours as fuel.
     */
    private fun eachPlayerMillTags(body: Effect, players: Player): Set<IntentTag> {
        if (players !in SYMMETRIC_PLAYERS && players !in OPPONENT_PLAYERS) return emptySet()
        val mills = readingLeaves(body).any { leaf ->
            val source = (leaf as? GatherCardsEffect)?.source as? CardSource.TopOfLibrary
            source != null && source.isMill && source.player == Player.You &&
                ((source.count as? DynamicAmount.Fixed)?.amount ?: 1) > 0
        }
        return if (mills) setOf(IntentTag.MILL) else emptySet()
    }

    /** The collections gathered from the library top of a player [whose] accepts, and every one split or narrowed from them. */
    private fun collectionsFromTop(
        leaves: List<Effect>,
        includeBottom: Boolean = false,
        whose: (Player) -> Boolean,
    ): Set<String> {
        val names = HashSet<String>()
        for (leaf in leaves) when (leaf) {
            is GatherCardsEffect -> when (val source = leaf.source) {
                is CardSource.TopOfLibrary -> if (whose(source.player)) names += leaf.storeAs
                is CardSource.BottomOfLibrary -> if (includeBottom && whose(source.player)) names += leaf.storeAs
                else -> Unit
            }
            // "Reveal cards from the top of your library until you reveal X permanent cards" (Aurora
            // Awakener, Sanar): a dig of unknown depth, the same cards off the same top.
            is GatherUntilMatchEffect -> if (whose(leaf.player)) names += listOf(leaf.storeMatch, leaf.storeRevealed)
            // "Each opponent exiles cards from the top of their library until …" (Dream Harvest).
            is ExileLibraryUntilManaValueEffect -> if (whose(leaf.players)) names += leaf.storeAs
            // "Each player reveals the top card of their library" written as a loop over players that
            // collects each one's pile (Conundrum Sphinx): `you` in the body is the player visited,
            // so a pile off their top counts as ours when the loop visits us.
            is ForEachEffect -> {
                val players = (leaf.space as? IterationSpace.Players)?.players
                if (players != null && leaf.collectCollections.isNotEmpty()) {
                    val visitsWhose = whose(players) || (includesYou(players) && whose(Player.You))
                    val inner = collectionsFromTop(EffectWalker.payoffLeaves(leaf.body), includeBottom) {
                        if (it == Player.You) visitsWhose else whose(it)
                    }
                    for ((each, all) in leaf.collectCollections) if (each in inner) names += all
                }
            }
            else -> {}
        }
        if (names.isEmpty()) return names
        expandDerivedCollections(leaves, names)
        return includePlayerPicks(leaves, names)
    }

    // Each player can pick from the same revealed or graveyard cards, excluding earlier picks.
    // Only imported slots retain their outer meaning across a player iteration.
    private fun includePlayerPicks(leaves: List<Effect>, names: MutableSet<String>): Set<String> {
        for (loop in leaves.filterIsInstance<ForEachEffect>()) {
            val space = loop.space as? IterationSpace.Players ?: continue
            val inherited = space.readsCollections.filterTo(HashSet()) { it in names }
            if (inherited.isEmpty()) continue
            expandDerivedCollections(EffectWalker.payoffLeaves(loop.body), inherited)
            val before = names.size
            for ((each, all) in loop.collectCollections) if (each in inherited) names += all
            if (before != names.size) expandDerivedCollections(leaves, names)
        }
        return names
    }

    /**
     * An impulse draw whose cards we can still play after this turn — "until the end of your next
     * turn", "for as long as it remains exiled" — is a draw, the cards only waiting in exile instead
     * of in hand. One that closes this turn ("until end of turn") is not
     * read as one: a DRAW reading earns the idle-mana and end-step windows, and cards that must be
     * spent before cleanup are worth nothing cast into them.
     *
     * Unless the grant is made at the start of our own turn ([turnAhead]: an "at the beginning of
     * your upkeep" trigger, Vance's Blasting Cannons): the ability is never ours to time, and both
     * main phases of the turn are still ahead to spend the card in, as a card drawn that turn is.
     *
     * "Until your next end step" is a draw from any source (Dragonhawk, Fate's Tempest): granted on
     * our turn before the end step, a main phase is still ahead or under way; granted in our end
     * step or on an opponent's turn, the window runs through our whole next turn.
     */
    private fun isLastingImpulse(grant: GrantMayPlayFromExileEffect, turnAhead: Boolean = false): Boolean =
        grantsToUs(grant) &&
            when (val expiry = grant.expiry) {
                MayPlayExpiry.EndOfTurn -> turnAhead
                is MayPlayExpiry.UntilControllerStep -> !expiry.includeCurrentTurn || expiry.step == Step.END ||
                    (turnAhead && expiry.step == Step.CLEANUP)
                else -> true
            }

    /**
     * Whether [grant] lets its controller play the cards — an impulse of ours, whatever its window.
     * A gate counts as open when our own turn opens it: "during your turn", or "during any turn you
     * attacked with this creature" (Goblin Researcher), or an attack with enough creatures
     * (Boros Strike-Captain). The legality check still enforces the actual threshold. Any
     * other condition may never hold, so the grant stays unread.
     */
    private fun grantsToUs(grant: GrantMayPlayFromExileEffect): Boolean =
        grant.recipient == EffectTarget.Controller && !grant.ownerControls &&
            grant.condition.let { gate ->
                gate == null || gate == IsYourTurn ||
                    (gate is PlayerAttackedWithCreaturesThisTurn && gate.player == Player.You &&
                        (gate.atLeast == 1 || gate.filter == GameObjectFilter.Creature))
            }

    /** The collections [leaf] stores from one of [sources] — the pipeline steps that split or narrow a collection. */
    internal fun derivedCollections(leaf: Effect, sources: Set<String>): List<String> = when (leaf) {
        is SelectFromCollectionEffect -> if (leaf.from in sources) listOfNotNull(leaf.storeSelected, leaf.storeRemainder) else emptyList()
        is FilterCollectionEffect -> if (leaf.from in sources) listOfNotNull(leaf.storeMatching, leaf.storeNonMatching) else emptyList()
        is ChoosePileEffect -> if (leaf.piles.any { it in sources }) listOf(leaf.storeChosenAs, leaf.storeOtherAs) else emptyList()
        // A vote selects from its candidates, including every winner of a tie.
        is VoteEffect -> if (leaf.from in sources) listOfNotNull(leaf.storeWinnersAs) else emptyList()
        is ChooseOnePerCategoryEffect -> if (leaf.from in sources) listOf(leaf.storeAs) else emptyList()
        is MoveCollectionEffect -> if (leaf.from in sources) listOfNotNull(leaf.storeMovedAs) else emptyList()
        // A shuffled pile is the same cards as the collections it joins (Jeskai Infiltrator).
        is ShufflePileEffect -> if (leaf.from.any { it in sources }) listOf(leaf.storeAs) else emptyList()
        // A later step re-gathering a stored collection by name ("an opponent chooses one of them"
        // after the reveal, Extrapolate the Impossible) carries the same cards on.
        is GatherCardsEffect -> {
            val source = leaf.source
            if (source is CardSource.FromVariable && source.variableName in sources) listOf(leaf.storeAs) else emptyList()
        }
        else -> emptyList()
    }

    /**
     * The filter of a gather from its controller's own sideboard — "from outside the game". A gather
     * pooling the sideboard with other zones of ours is a wish too: "reveal an Eldrazi card you own
     * from outside the game or choose a face-up Eldrazi card you own in exile" (Coax from the Blind
     * Eternities, Karn, the Great Creator's −2) is one pick across both, the outside-the-game half
     * the wish. [HoldPolicy]'s dead-wish check reads only the sideboard, so a pick that could only
     * come from exile is not counted live there — conservative, never a wish thrown away.
     * A gather that also pools the library (Turtles Forever) is a library tutor, not a wish: the
     * library half keeps it live, and [DeadSearch] owns library deadness.
     */
    private fun wishFilterOf(effect: Effect): GameObjectFilter? {
        if (effect !is GatherCardsEffect) return null
        return when (val source = effect.source) {
            is CardSource.FromZone ->
                source.filter.takeIf { source.zone == Zone.SIDEBOARD && source.player == Player.You }
            is CardSource.FromMultipleZones ->
                source.filter.takeIf {
                    Zone.SIDEBOARD in source.zones && Zone.LIBRARY !in source.zones && source.player == Player.You
                }
            else -> null
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    // Effect → tags
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * The tags one effect leaf reads as on its own, for [com.wingedsheep.ai.engine.LimitedCardRater]:
     * a leaf the rater prices by its own fields (a -N/-N) asks here whether it is an answer.
     */
    internal fun leafTags(effect: Effect): Set<IntentTag> = tagsOf(effect)

    /** An exile that carries the cards it actually moved into a later step's return. */
    internal fun trackedBlinkTargets(root: Effect): Set<EffectTarget> {
        val stages = EffectWalker.payoffLeaves(root)
        val returns = stages.filterIsInstance<CreateDelayedTriggerEffect>()
            .filter { it.step != null && it.carryCollections.isNotEmpty() }
            .flatMap { delay ->
                EffectWalker.payoffLeaves(delay.effect).filterIsInstance<MoveCollectionEffect>()
                    .filter { (it.destination as? CardDestination.ToZone)?.zone == Zone.BATTLEFIELD &&
                        it.from in delay.carryCollections }
                    .map { it.from }
            }
        if (returns.isEmpty()) return emptySet()
        val exiles = stages.filterIsInstance<MoveCollectionEffect>().filter {
            it.storeMovedAs in returns && (it.destination as? CardDestination.ToZone)?.zone == Zone.EXILE
        }
        return stages.filterIsInstance<GatherCardsEffect>().mapNotNullTo(mutableSetOf()) { gather ->
            val entity = (gather.source as? CardSource.Entity)?.entity ?: return@mapNotNullTo null
            val cards = expandDerivedCollections(stages, hashSetOf(gather.storeAs))
            entity.takeIf { exiles.any { it.from in cards } }
        }
    }

    private fun tagsOf(effect: Effect): Set<IntentTag> = when {
        effect === DELAYED_BLINK -> setOf(IntentTag.PROTECTION)
        effect === OWN_STASH -> setOf(IntentTag.PROTECTION)
        effect === OWN_BOUNCE -> setOf(IntentTag.PROTECTION)
        effect === TEMPORARY_EXILE -> setOf(IntentTag.REMOVAL)
        effect === GRAVEYARD_HATE_LEAF -> setOf(IntentTag.GRAVEYARD_HATE)
        else -> leafTagsOf(effect)
    }

    /**
     * "At the beginning of combat on each opponent's turn, they may pay {2}. If they don't, creatures they
     * control can't attack Jaces you control this turn" (Jace, Multiverse Architect), Champions of Minas
     * Tirith: they pay for this turn's attack on us or don't make it. The active player deciding is what
     * tells it from a tax some chosen player buys out of; whether it comes back each turn is the
     * trigger's to say (the [TriggeredAbility] overload). The grant's own reading says whether it is us
     * it shields.
     */
    internal fun taxesAttacksOnUs(gate: GatedEffect): Boolean {
        val unpaid = gate.otherwise ?: return false
        return gate.gate is Gate.MayPay && gate.decisionMaker == EffectTarget.PlayerRef(Player.ActivePlayer) &&
            EffectWalker.leaves(unpaid).any {
                it is GrantStaticAbilityEffect && it.ability is CantAttackYou && IntentTag.PROTECTION in tagsOf(it)
            }
    }

    /** An attack tax ([taxesAttacksOnUs]) charged again each turn the permanent stays on the battlefield. */
    internal fun taxesAttacksOnUs(trigger: TriggeredAbility): Boolean =
        Zone.BATTLEFIELD in trigger.activeZones && canFireMoreThanOnce(trigger) &&
            EffectWalker.leaves(trigger.effect).any { it is GatedEffect && taxesAttacksOnUs(it) }

    /** Upkeep choices that unlock attackers, payments to avert a forced attack, and payments to be allowed to attack us. */
    private fun paymentChoiceIntent(effect: GatedEffect): IntentTag? {
        if (effect.gate !is Gate.MayPay) return null
        val paid = EffectWalker.leaves(effect.then)
        val payer = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        if (effect.decisionMaker == payer && paid.any { it is DrawCardsEffect && it.target == payer }) {
            return IntentTag.DRAW
        }
        if (paid.any { it is TapUntapEffect && !it.tap && it.target == EffectTarget.EnchantedCreature }) {
            // Its controller buying it back each upkeep is the way out of a lock (Paralyze), not a boost.
            return if (effect.decisionMaker == EffectTarget.PlayerRef(Player.TriggeringPlayer)) IntentTag.UNTAP_LOCK
            else IntentTag.COMBAT_ENHANCEMENT
        }
        if (effect.decisionMaker != EffectTarget.PlayerRef(Player.ActivePlayer)) return null
        val unpaid = effect.otherwise
        if (unpaid != null && EffectWalker.leaves(unpaid).any { it is MarkMustAttackEffect }) {
            return IntentTag.FORCED_ATTACK
        }
        if (taxesAttacksOnUs(effect)) return IntentTag.PROTECTION
        val paidUntap = paid.filterIsInstance<ForEachEffect>().any { each ->
            EffectWalker.leaves(each.body).any { it is TapUntapEffect && !it.tap && it.target == EffectTarget.IterationEntity }
        }
        return if (paidUntap) IntentTag.UNTAP_LOCK else null
    }

    private fun leafTagsOf(effect: Effect): Set<IntentTag> = when (effect) {
        // "If a source you control would deal damage this turn, it deals double that damage
        // instead" (Insult): a one-sided multiplier for the turn — the same payoff a DoubleDamage
        // permanent reads as, cashed in by what attacks or burns after it resolves.
        is AmplifyDamageThisTurnEffect ->
            if (DamageAmplifiers.reads(effect)) setOf(IntentTag.DAMAGE_AMPLIFIER) else emptySet()
        is ReflexiveTriggerEffect -> analyzeEffect(effect.reflexiveEffect, effect.reflexiveTargetRequirements).tags
        // "The next time you would draw a card this turn, gain 5 life instead" (Words of Worship);
        // "until end of turn, if target player would draw a card, … you draw a card" (Plagiarize):
        // the shield is for what it does in the draw's place — life, a token, a draw of the caster's.
        is ReplaceNextDrawWithEffect ->
            // Replacing a draw with a previously selected card changes quality, not hand size.
            if (releasesPile(readingLeaves(effect.replacementEffect), Zone.HAND)) setOf(IntentTag.CARD_SELECTION)
            else analyzeEffect(effect.replacementEffect).tags
        is ChangeSpellTargetEffect -> setOf(IntentTag.SPELL_REDIRECT)
        is OpenLifeBidEffect -> effectTags(effect.onWin)
        is MoveToZoneEffect -> when {
            // A group-targeted move is a wrath; a single-target one is spot removal. Both only
            // count as removal when they take *someone else's* permanent off the battlefield.
            effect.destination == Zone.BATTLEFIELD -> setOfNotNull(
                IntentTag.RECURSION.takeIf { effect.fromZone == Zone.GRAVEYARD }
            )

            effect.fromZone == Zone.GRAVEYARD -> setOf(IntentTag.RECURSION)
            !hitsAnotherPermanent(effect.target) -> emptySet()
            effect.destination == Zone.EXILE ->
                removalTags(effect.target) + IntentTag.EXILE_REMOVAL

            else -> removalTags(effect.target)
        }

        // "Return this card from your graveyard to the battlefield attached to a creature …"
        // (Reins of the Vinesteed, Takklemaggot, One Last Job's Aura/Equipment mode): the card comes
        // back to the battlefield from the graveyard — recursion, like a reanimating MoveToZone.
        is PutOntoBattlefieldAttachedToChosenEffect -> setOf(IntentTag.RECURSION)
        is PutOntoBattlefieldAsNonAuraEffect ->
            if (effect.fromZone == Zone.GRAVEYARD) setOf(IntentTag.RECURSION) else emptySet()

        is MoveUntilSourceLeavesEffect -> when {
            !hitsAnotherPermanent(effect.target) -> emptySet()
            effect.destination == Zone.EXILE -> removalTags(effect.target) + IntentTag.EXILE_REMOVAL
            else -> removalTags(effect.target)
        }
        is ExileUntilLeavesEffect -> setOf(IntentTag.REMOVAL, IntentTag.EXILE_REMOVAL)
        // A tuck whose owner picks the top or bottom of their library (Dire Downdraft, Aether
        // Gust) takes the permanent away like the tuck above: removal, paid back at most as a draw.
        is PutOnLibraryPositionOfChoiceEffect ->
            if (hitsAnotherPermanent(effect.target)) removalTags(effect.target) else emptySet()
        is PhaseOutUntilLeavesEffect -> setOf(IntentTag.REMOVAL)
        // A creature can dodge removal by phasing itself out, or a spell can temporarily
        // clear a blocker. Group choices and simultaneous phasing need board context.
        is PhaseOutEffect -> when {
            effect.collectionName != null -> emptySet()
            effect.cantPhaseIn != null -> setOf(IntentTag.NEUTRALIZE)
            effect.target == EffectTarget.Self || effect.target == EffectTarget.EnchantedCreature ->
                setOf(IntentTag.PROTECTION)
            else -> setOf(IntentTag.PROTECTION, IntentTag.TAPPER)
        }
        // "Players and permanents can't be the targets of spells or activated abilities" (Peace Talks).
        is ProhibitTargetingEffect -> setOf(IntentTag.PROTECTION)
        // "Whenever this creature deals damage to an opponent, sacrifice a land" (Ruinous Minotaur):
        // its controller giving up their own permanent is the card's price; only an edict aimed at
        // another player is removal.
        is ForceSacrificeEffect -> if (sacrificesOwnPermanents(effect)) emptySet() else setOf(IntentTag.REMOVAL)
        // "When this creature becomes the target of a spell or ability, sacrifice it" (Phantasmal
        // Shieldback, the Illusions): the source sacrificing itself is its drawback, never an answer.
        is SacrificeTargetEffect ->
            if (effect.target == EffectTarget.Self || sacrificesOwnAttachedHost(effect)) emptySet() else setOf(IntentTag.REMOVAL)
        is GainControlByRankEffect -> setOf(IntentTag.CONTROL_TRANSFER)
        is PayOrSufferEffect -> when {
            effect.player == EffectTarget.Controller &&
                (effect.suffer as? LoseLifeEffect)?.target == EffectTarget.Controller -> setOf(IntentTag.UPKEEP_TAX)
            effect.player == EffectTarget.Controller && readingLeaves(effect.suffer).any {
                it is MoveCollectionEffect && (it.destination as? CardDestination.ToZone)?.zone == Zone.HAND
            } -> setOf(IntentTag.UPKEEP_TAX)
            else -> emptySet()
        }
        is GainControlEffect -> setOf(IntentTag.REMOVAL)
        // Passing each permanent around the table, undoing theft and lending an equipped creature
        // can all help us. Giving our own permanent away for good is usually a price.
        is GiveControlToTargetPlayerEffect -> {
            val recipient = (effect.newController as? EffectTarget.PlayerRef)?.player
            val rotates = recipient is Player.Neighbor && recipient.from == Player.ControllerOfIterationEntity
            val restores = recipient == Player.OwnerOfIterationEntity ||
                (recipient is Player.OwnerOf && recipient.entity == EffectTarget.IterationEntity)
            val lends = effect.permanent == EffectTarget.EquippedCreature && effect.duration == Duration.EndOfTurn
            if (lends || (effect.permanent == EffectTarget.IterationEntity && (rotates || restores))) {
                setOf(IntentTag.CONTROL_TRANSFER)
            } else emptySet()
        }
        // "Exchange control of target artifact you control and target artifact or creature you don't
        // control" (Shrewd Negotiation, Switcheroo, Chromeshell Crab): their permanent is taken as
        // [GainControlEffect] takes it; ours, handed back, is the price — a steal, priced as removal.
        is ExchangeControlEffect -> setOf(IntentTag.REMOVAL)
        // Offer a creature with little text to take an opposing threat's abilities away.
        is com.wingedsheep.sdk.scripting.effects.ExchangeTextBoxesEffect -> setOf(IntentTag.NEUTRALIZE)
        is FightEffect -> setOf(IntentTag.REMOVAL, IntentTag.FIGHT)
        // "Each of those creatures deals damage equal to its toughness to the other" (Grim Contest):
        // removal by one of our creatures, priced like a fight but feeding no fight payoff.
        is MutualDamageEffect -> setOf(IntentTag.REMOVAL)

        // Damage to a *player* is a clock, not an answer — a permanent that pings the opponent for
        // 1 each upkeep must not be priced as repeatable removal.
        is DealDamageEffect -> when {
            namesAPlayer(effect.target) -> setOf(IntentTag.DAMAGE_TO_PLAYERS)
            effect.target == EffectTarget.Self -> emptySet()
            else -> removalTags(effect.target)
        }
        // "Each opponent loses life equal to …" (Throne of the God-Pharaoh), "target player loses 2
        // life": the same clock on a player as face damage, minus the source. Life its controller
        // loses is the card's price, not its point. "Each player loses 2 life" (Rabid Bloodsucker)
        // drains the opponents too — the same symmetric read [DealDamageEffect] gives "each player".
        is LoseLifeEffect ->
            if (losesAnOpponent(effect.target) || effect.target == EffectTarget.PlayerRef(Player.Each)) setOf(IntentTag.DAMAGE_TO_PLAYERS)
            else emptySet()

        // "That player can't gain life for the rest of the game" (Stigma Lasher), "your opponents
        // can't gain life this turn" (Roiling Vortex): the effect-level twin of the standing
        // [LifeGainLocks] replacement — a lock on an opponent (or every player) is a lifegain hoser;
        // one over its controller alone is a price.
        is LockLifeGainEffect ->
            if (losesAnOpponent(effect.target) || effect.target == EffectTarget.PlayerRef(Player.Each)) setOf(IntentTag.LIFEGAIN_LOCK)
            else emptySet()

        is DividedDamageEffect -> setOf(IntentTag.REMOVAL)

        is ModifyStatsEffect -> {
            val shrinks = AmountSign.of(effect.toughnessModifier) == AmountSign.LOSS
            when {
                // "-N/-N" is removal by another name, and reaches exactly N toughness. A dynamic
                // "-X/-X" (Death Wind's X, Defile's Swamp count) is the same answer with a reach
                // no static reader can bound — read like X burn, which leaves reach null too.
                shrinks && hitsAnotherPermanent(effect.target) -> removalTags(effect.target)

                shrinks -> emptySet()
                // "Target creature an opponent controls gets -2/-0 until end of turn" (Ominous
                // Sphinx, Dizzy Spell): a cut to power alone answers nothing — the creature lives —
                // but blunts it as an attacker or blocker for the fight: a combat effect, the
                // opposing side of a first-strike grant. A creature's cut to its own power is a price.
                AmountSign.of(effect.powerModifier) == AmountSign.LOSS && hitsAnotherPermanent(effect.target) ->
                    setOf(IntentTag.COMBAT_ENHANCEMENT)
                // "+X/+X where X is …" is a pump whenever X cannot go negative — see [AmountSign].
                raises(effect.powerModifier) || raises(effect.toughnessModifier) -> setOf(IntentTag.PUMP)
                else -> emptySet()
            }
        }

        // "Target creature has base toughness 0 until end of turn" kills anything not propped up
        // by counters or a pump — removal with no toughness defence, like destroy.
        // A base of 1/1 or smaller that leaves it alive (Warkite Marauder's 0/1), or no power and
        // little toughness (Sorceress Queen's 0/2), shuts the creature off for the duration — the
        // same line the polarity reader draws for a small base.
        // Any other base — a fixed 4/4 (Square Up), X/X (Mirror Entity), or the source's own power
        // and toughness (Exuberant Wolfbear) — *replaces* the creature's stats for a fight: a combat
        // enhancement, never a pump a plan may add on top. Whose creature gets it is the polarity
        // reader's call (a large base on its own reads flexible there).
        is SetBaseStatsEffect -> when {
            !hitsAnotherPermanent(effect.target) -> emptySet()
            effect.toughness?.let(::fixed) == 0 -> removalTags(effect.target)
            setsSmallBase(effect) -> setOf(IntentTag.NEUTRALIZE)
            else -> setOf(IntentTag.COMBAT_ENHANCEMENT)
        }

        // "Untap up to two target lands you control. They become 5/5 Elemental creatures with flying
        // and haste until end of turn" (Nissa, Steward of Elements), "target land becomes a 3/3
        // creature" (Nissa of Shadowed Boughs, Sylvan Awakening's each-land body): another permanent
        // turned into a creature for the turn's fight — a combat enhancement, like a base P/T it
        // takes from something bigger. The source animating itself (a manland) is just a body.
        is BecomeCreatureEffect -> if (hitsAnotherPermanent(effect.target)) setOf(IntentTag.COMBAT_ENHANCEMENT) else emptySet()
        // "Each noncreature artifact you control becomes a 4/4 artifact creature until end of turn"
        // (Cyberdrive Awakener): the same, over our whole group. Over every player's permanents
        // (Titania's Song lingering after it leaves) it is the board-wide type rewrite the
        // enchantment itself was, as [GrantCardType] reads it.
        is MassAnimateEffect ->
            if (effect.filter.controllerPredicate == ControllerPredicate.ControlledByYou) setOf(IntentTag.COMBAT_ENHANCEMENT)
            else setOf(IntentTag.RECOLOR)

        // "Switch this creature's power and toughness until end of turn" (Turtleshell Changeling,
        // Wandering Fumarole's granted {0}), "switch target creature's power and toughness"
        // (Strange Inversion, Transmutation): the creature's stats reshaped for the fight — a 0/4
        // wall swings for four, a 1/4 blocks as a 4/1 — like a base P/T taken for the turn.
        is SwitchPowerToughnessEffect -> setOf(IntentTag.COMBAT_ENHANCEMENT)
        is AnimateLandEffect -> if (hitsAnotherPermanent(effect.target)) setOf(IntentTag.COMBAT_ENHANCEMENT) else emptySet()

        // "Target creature loses all abilities" strips its evasion, deathtouch and triggers: still on
        // the battlefield, shut off — the Pacifism reading without the static.
        is RemoveAllAbilitiesEffect -> if (hitsAnotherPermanent(effect.target)) setOf(IntentTag.NEUTRALIZE) else emptySet()
        // "Becomes a Treasure artifact and loses all other card types and abilities" (Kitesail
        // Larcenist): shut off the same way. A creature that already died and comes back to us as a
        // Treasure (Vraska, the Silencer) is a reward, not an answer.
        is BecomeArtifactEffect ->
            if (TargetPolarityAnalyzer.stripsToNoncreature(effect) && hitsAnotherPermanent(effect.target) &&
                effect.target != EffectTarget.TriggeringEntity
            ) setOf(IntentTag.NEUTRALIZE) else emptySet()
        // "Turn target creature with a morph ability face down" (Backslide, Master of the Veil): it
        // becomes a 2/2 with no name, types or abilities until its controller pays to unmorph it —
        // shut off like the loss of all abilities. The source turning itself face down (Obscuring
        // Aether, Wall of Deceit) is a self-animation into that 2/2 body, not an answer.
        is TurnFaceDownEffect -> if (hitsAnotherPermanent(effect.target)) setOf(IntentTag.NEUTRALIZE) else emptySet()
        // "Creatures your opponents control lose hexproof and indestructible until end of turn"
        // (Bonds of Mortality), "target creature loses flying until end of turn": one keyword taken
        // off another permanent opens it to the fight or the removal it shrugged off — a combat
        // enhancement for our side, as a cut to its power alone is. The source losing one of its own
        // keywords is a body, not a plan — except defender: "this creature loses defender until end
        // of turn" (Loyal Gyrfalcon) opens an attack it didn't have, the granted haste's reading.
        is RemoveKeywordEffect ->
            if (hitsAnotherPermanent(effect.target) || effect.keyword == Keyword.DEFENDER.name) {
                setOf(IntentTag.COMBAT_ENHANCEMENT)
            } else emptySet()

        // "Untap target attacking creature an opponent controls and remove it from combat" (Spires
        // of Orazca, Labyrinth of Skophos): the attacker deals no damage and the blocker blocks
        // nothing — one creature shut off for the combat, still on the battlefield. Our own creature
        // pulled out is dropped by [readingLeaves]; the source itself (Gustcloak Runner) is no answer,
        // and neither is the creature that triggered it (Gustcloak Savior's own blocked attacker).
        is RemoveFromCombatEffect ->
            if (hitsAnotherPermanent(effect.target) && effect.target != EffectTarget.TriggeringEntity) setOf(IntentTag.NEUTRALIZE)
            else emptySet()

        // Explore looks at the top card and keeps it or bins it — a scry's card flow — and the land
        // it finds goes to hand or the explorer gets a +1/+1 counter. That counter on another
        // creature is a pump (Enter the Unknown); on the explorer itself it is self-growth, which
        // needs no tag (Jadelight Ranger).
        is ExploreEffect -> setOf(IntentTag.CARD_SELECTION) + counterTags(CounterType.PLUS_ONE_PLUS_ONE, effect.target)

        // "Take an extra turn after this one": a whole turn for its controller, or for the player it
        // targets, who is the controller whenever it is cast to be played.
        is TakeExtraTurnEffect -> if (takesTheTurnOurselves(effect.target)) setOf(IntentTag.EXTRA_TURN) else emptySet()
        // "Target opponent skips their next turn" (Ral Zarek, Guest Lecturer): a turn the opponent
        // loses is one more of ours before theirs — an extra turn by another name. Our own skip
        // (Meditate, Magosi, the Waterveil's eon counter) is the price of what it rides with, and
        // [com.wingedsheep.ai.audit.AiReadingAudit] reads it as needing no intent.
        is SkipNextTurnEffect -> if (bansAnOpponent(effect.target)) setOf(IntentTag.EXTRA_TURN) else emptySet()
        // "After this phase, there is an additional combat phase" (Relentless Assault, Aurelia),
        // "after the second main phase this turn" (World at War): phases are only ever added to the
        // active player's turn, so the extra attack is always the caster's own.
        // The extra beginning phase grants another draw step, without another combat or main.
        AddBeginningPhaseEffect -> setOf(IntentTag.DRAW)
        is AddCombatPhaseEffect -> setOf(IntentTag.EXTRA_COMBAT)
        // "You control target player during that player's next turn" (Mindslaver, Worst Fears): a
        // turn of an opponent's decisions made for them. A chosen target player is cast at an
        // opponent, like a cast ban's ([bansAnOpponent]).
        is HijackNextTurnEffect -> if (bansAnOpponent(effect.target)) setOf(IntentTag.TURN_CONTROL) else emptySet()

        is com.wingedsheep.sdk.scripting.effects.RollDiceEffect -> when {
            effect.visitAttractions -> setOf(IntentTag.ROLL_DICE, IntentTag.VISIT_ATTRACTIONS)
            effect.planar -> setOf(IntentTag.ROLL_DICE, IntentTag.PLANAR_RULE)
            else -> setOf(IntentTag.ROLL_DICE)
        }
        is com.wingedsheep.sdk.scripting.effects.PutStickerEffect -> when (effect.kind) {
            com.wingedsheep.sdk.model.StickerKind.NAME, com.wingedsheep.sdk.model.StickerKind.ART ->
                setOf(IntentTag.PUT_STICKER)
            else -> setOf(IntentTag.PUT_STICKER, IntentTag.COMBAT_ENHANCEMENT)
        }
        is AddCountersEffect -> counterTags(effect.counterType, effect.target)
        is AddDynamicCountersEffect -> counterTags(effect.counterType, effect.target)
        // "Put up to X +1/+0 counters on it, total can't exceed seven" (Clockwork Beast): the cap only bounds the count.
        is AddCountersWithLimitEffect -> counterTags(effect.counterType, effect.target)
        // "Move any number of +1/+1 counters from target creature onto another target creature"
        // (Bioshift, Scrounging Bandar): the counters land where they are moved to, so the card is
        // what putting them there is — the counters leaving their source are the price of it.
        is MoveCountersEffect -> counterTags(effect.counterType, effect.destination)
        // "Move all counters from The Ozolith onto target creature", "move all counters from target
        // creature onto another target creature" (Fate Transfer): the counters are whatever the
        // source holds, known only on the board. Landing on a creature they grow it — the stored
        // +1/+1 counters The Ozolith hands on — so the move is a pump; when the source is a chosen
        // target too, its -1/-1 counters can be pushed onto an opposing creature instead, and the
        // same spell is removal.
        is MoveAllCountersEffect -> when {
            !hitsAnotherPermanent(effect.destination) -> emptySet()
            effect.source is EffectTarget.ContextTarget || effect.source is EffectTarget.BoundVariable ->
                setOf(IntentTag.PUMP, IntentTag.REMOVAL)
            else -> setOf(IntentTag.PUMP)
        }
        // "Create a Sorcerer Role token attached to target creature you control" (Spellbook Vendor),
        // "… a Cursed Role token attached to target creature an opponent controls" (Diminisher
        // Witch): the token does to its creature what the Aura does — see [auraTokenTags].
        is CreateAuraTokenEffect -> auraTokenTags(effect)
        // "Remove a -1/-1 counter from another target creature you control" (Defiant Greatmaw),
        // "remove all -1/-1 counters from it" (Hapatra's Mark): the stats the counter took come
        // back, a lasting pump. Taking a +1/+1 counter off another creature (Bloodcrazed Hoplite) is
        // removal; a keyword counter names no purpose a tag holds.
        is RemoveCountersEffect -> removedCounterTags(effect.counterType, effect.target)
        is RemoveAllCountersOfTypeEffect -> removedCounterTags(effect.counterType, effect.target)
        // Divided among the targets (each a permanent), and doubling what one holds: the counter
        // decides it, as for a plain placement.
        is DistributeCountersAmongTargetsEffect -> counterTags(effect.counterType, EffectTarget.ContextTarget(0))
        // Divided at resolution among the permanents a filter matches, no targets (Vastwood Hydra's
        // dying gift to "any number of creatures you control"): the same placement on other
        // permanents, so the counter decides it the same way.
        is DistributeCountersAmongFilteredEffect -> counterTags(effect.counterType, EffectTarget.ContextTarget(0))
        is DoubleCountersEffect -> effect.counterType?.let { counterTags(it, effect.target) } ?: emptySet()
        // "A kind it doesn't have, from among …" reads by the listed kinds when they agree. A kind
        // chosen among those already on the recipient (Animation Module) names none — proliferate's
        // one-kind form, whose worth is the board's counters, so it needs no tag.
        is AddCountersOfChosenKindEffect ->
            effect.kinds.map { counterTags(it, effect.target) }.distinct().singleOrNull() ?: emptySet()

        is ChainCopyEffect -> effectTags(effect.action)
        is TapUntapEffect -> if (effect.tap) setOf(IntentTag.TAPPER) else emptySet()
        // "Creatures target opponent controls don't untap during their next untap step" (Imaginary
        // Threats, Exhaustion): keeps their permanents tapped — the tapper's payoff, a turn later.
        // A chosen target player reads like a cast ban's ([bansAnOpponent]): it is cast at an
        // opponent. The god spells' "lands you control don't untap" price binds its controller,
        // which `AiReadingAudit` reads as needing no intent.
        is SkipUntapEffect -> if (bansAnOpponent(effect.target)) setOf(IntentTag.TAPPER) else emptySet()
        // "Target opponent skips their next combat phase" (Stonehorn Dignitary), "that player skips
        // their next untap step" (Shisato, Yosei), Fatespinner's chosen part: a part of an opponent's
        // turn taken away. A skipped combat is a turn of their attacks shut off — a fog for a whole
        // turn; a skipped untap step keeps their permanents tapped, the tapper's payoff; a skipped draw
        // step is a draw denied; skipped main phases are a turn of spells they can't cast at sorcery
        // speed. On its own controller (Fasting, Elfhame Sanctuary) it is a price, read by the audit.
        is SkipStepOrPhaseEffect -> if (losesAnOpponent(effect.target)) when (effect.part) {
            TurnPart.COMBAT_PHASE -> setOf(IntentTag.PROTECTION)
            TurnPart.UNTAP_STEP -> setOf(IntentTag.TAPPER)
            TurnPart.DRAW_STEP -> setOf(IntentTag.DRAW_LOCK)
            TurnPart.MAIN_PHASE -> setOf(IntentTag.CAST_BAN)
            // Nothing is taken from a player whose upkeep doesn't happen: their triggers there are
            // as often a price as a gain.
            TurnPart.UPKEEP_STEP -> emptySet()
        } else emptySet()
        is TapUntapCollectionEffect -> if (effect.tap) setOf(IntentTag.TAPPER) else emptySet()

        is DrawCardsEffect, is DrawUpToEffect -> setOf(IntentTag.DRAW)
        // Surveil is scry whose bottom is the graveyard: the same look at the top, the same card flow.
        is ScryEffect, is SurveilEffect -> setOf(IntentTag.CARD_SELECTION)
        is LookAtTargetHandEffect -> setOf(IntentTag.HIDDEN_INFO)
        is BecomeBlockedEffect -> setOf(IntentTag.PROTECTION)
        is SetLandTypeEffect -> if (effect.duration == Duration.EndOfTurn && effect.target == EffectTarget.IterationEntity)
            setOf(IntentTag.RECOLOR) else emptySet()
        // Both players see the other's top card and may put their own on the bottom.
        is ClashEffect -> setOf(IntentTag.HIDDEN_INFO, IntentTag.CARD_SELECTION)
        // An aimed shuffle resets a stacked library, just as reordering its top changes the next draw.
        is ShuffleLibraryEffect -> if (effect.target == EffectTarget.Controller ||
            effect.target == EffectTarget.PlayerRef(Player.You)) emptySet() else setOf(IntentTag.CARD_SELECTION)
        // "Copy that card and you may cast the copy" (God-Eternal Kefnet, Shiko): the copy is a
        // spell the controller gets on top of the cards they hold — card advantage, read as a draw.
        is CopyCardIntoCollectionEffect, is CopyCollectionIntoCollectionEffect -> setOf(IntentTag.DRAW)
        // "This creature becomes prepared" hands its controller a copy of the creature's prepare
        // spell to cast from exile — a spell on top of the cards in hand, the same card advantage
        // as the copy above. A creature with no prepare spell can't become prepared, so the leaf
        // only ever pays off; which creature it readies is the polarity check's question.
        is BecomePreparedEffect -> setOf(IntentTag.DRAW)
        // Discover N exiles down to a nonland card of mana value N or less, which its controller
        // casts free or puts into their hand: either way one more card than they had, like the
        // free cast off the library top that [digTags] reads as a draw.
        is DiscoverEffect -> setOf(IntentTag.DRAW)
        // Cascade is the same free cast off the library top, bounded by the spell's own mana
        // value instead of a number: one more spell than its controller held.
        is CascadeEffect -> setOf(IntentTag.DRAW)
        // "Whenever this creature becomes the target of a spell or ability …, counter that spell or
        // ability" (Glyph Keeper) shields the permanent from what targets it — ward-like
        // protection, not a counterspell: it never answers a spell aimed elsewhere, and reading it
        // as one would mark the creature a dead card on an empty stack.
        is CounterEffect ->
            if (effect.targetSource == CounterTargetSource.TargetingSource) setOf(IntentTag.PROTECTION)
            else setOf(IntentTag.COUNTERSPELL)
        is BecomeCreatureTypeEffect -> setOf(IntentTag.TRIBAL_ENABLER)
        is CounterAllOnStackEffect -> setOf(IntentTag.COUNTERSPELL)
        // Outright exile answers the spell (Mindbreak Trap, Brazen Bluff). Temporary exile on
        // a flash body must leave it available as a blocker even with an empty stack.
        is ExileTargetSpellEffect -> if (
            effect.spell == CounterTargetSource.Chosen && !effect.linkToSource &&
            !effect.makePlotted && effect.fixedAlternativeManaCost == null
        ) setOf(IntentTag.COUNTERSPELL) else emptySet()
        // "Return target spell to its owner's hand" (Failure, Reprieve) answers a spell on the stack
        // the way a counter does — its caster gets the card back, not the tempo or the mana.
        ReturnSpellToOwnersHandEffect -> setOf(IntentTag.COUNTERSPELL)
        // "Return target spell or permanent to its owner's hand" (Venser, Shaper Savant,
        // Unsubstantiate) reaches the battlefield too, so it is a bounce first: removal, the way a
        // single-target return of a permanent to hand reads above. Not [IntentTag.COUNTERSPELL] —
        // that would brand the card dead on an empty stack, where its permanent half is live.
        is ReturnSpellOrPermanentToOwnersHandEffect -> removalTags(effect.target)
        // "End the turn" as a card's whole payoff (Time Stop, Discontinuity, Glorious End) exiles
        // every spell and ability on the stack — a counter-everything that can't be stopped — and
        // takes the attackers out of combat with it. What it answers is already on the stack or in
        // the fight, so ending our own main phase for nothing is no play ([HoldPolicy]). Beside
        // another payoff it is a rider and never reaches here ([readingLeaves]).
        // "End the combat phase" (Mandate of Peace) is a fog that also takes the attackers out of combat.
        is EndTurnOrPhaseEffect ->
            setOf(if (effect.scope == EndingScope.COMBAT_PHASE) IntentTag.PROTECTION else IntentTag.COUNTERSPELL)
        // Reversing direction changes the turn sequence for the whole table. Nobody gets an extra turn.
        ReverseTurnOrderEffect -> setOf(IntentTag.SYMMETRIC_RULE)
        // "You may choose new targets for target spell" (Insidious Will, Sideswipe) is the all-targets
        // form of the same redirect.
        is ChangeTargetEffect, is ChangeTriggeringObjectTargetsEffect -> setOf(IntentTag.SPELL_REDIRECT)
        // "Copy target spell", "copy target activated or triggered ability", "when you next cast an
        // instant or sorcery spell this turn, copy it": see [IntentTag.SPELL_COPY].
        is CopyTargetSpellEffect, is CopyTargetSpellOrAbilityEffect, is CopyTargetTriggeredAbilityEffect,
        is CopyEachTargetSpellEffect, is CopyForOtherPossibleTargetsEffect, is CopyNextSpellCastEffect,
        is CopyEachSpellCastEffect -> setOf(IntentTag.SPELL_COPY)
        // Moving to an unknown plane has no guaranteed payoff. Read the operation without
        // assigning draft value for a supplementary deck that does not exist in Limited.
        is VariantDeckEffect -> setOf(when (effect.operation) {
            DeckOperation.OPEN_ATTRACTION -> IntentTag.OPEN_ATTRACTION
            DeckOperation.CLAIM_PRIZE -> IntentTag.CLAIM_PRIZE
            DeckOperation.PLANESWALK, DeckOperation.MERGE, DeckOperation.ADD_PLANE -> IntentTag.PLANESWALK
            DeckOperation.CHAOS, DeckOperation.NEXT_CHAOS -> IntentTag.CHAOS
            DeckOperation.REPEAT, DeckOperation.TRIPLE -> IntentTag.SCHEME_MOTION
            DeckOperation.ABANDON -> IntentTag.ABANDON_SCHEME
            DeckOperation.RECORD_MODE, DeckOperation.BLANKS_CHAOS, DeckOperation.ROLL,
            DeckOperation.WALK_CHAOS -> IntentTag.PLANAR_RULE
        })
        is TakeDesignationEffect -> when {
            effect.target != EffectTarget.Controller -> setOf(IntentTag.GRANT_DESIGNATION)
            effect.designation == PlayerDesignation.MONARCH -> setOf(IntentTag.BECOME_MONARCH)
            else -> setOf(IntentTag.TAKE_INITIATIVE)
        }
        is ChangeSpellXEffect -> setOf(IntentTag.CHANGE_X)
        is ConjureEffect -> if (effect.destination == Zone.HAND && effect.player == EffectTarget.Controller)
            setOf(IntentTag.CONJURE, IntentTag.DRAW) else setOf(IntentTag.CONJURE)
        // "The next time you cast an instant or sorcery spell from your hand this turn, put that card
        // into your hand instead of into your graveyard as it resolves" (Soulfire Grand Master) gets
        // the spell card back — the single-card return to hand. Sending it to exile or the bottom of
        // the library instead is a cost of a cast-this-way grant, never a payoff.
        is GrantNextSpellResolveDestinationEffect ->
            if (effect.destination == AfterResolveDestination.HAND) setOf(IntentTag.RECURSION) else emptySet()
        // "Its controller gains life equal to its toughness" (Condemn, Swords to Plowshares, Path-
        // style removal): the life goes to the controller of what the card answers — the opponent's
        // compensation, the answer's price, never a gain of ours.
        is GainLifeEffect -> if (compensatesAnotherPlayer(effect)) emptySet() else setOf(IntentTag.LIFEGAIN)
        // "Each other player loses 2 life. You gain life equal to the life lost this way" (Urborg
        // Syphon-Mage), "target player loses 2 life and you gain 2 life": a gain and a clock at once.
        is DrainLifeEffect -> buildSet {
            add(IntentTag.LIFEGAIN)
            val from = (effect.from as? EffectTarget.PlayerRef)?.player
            if (losesAnOpponent(effect.from) || from == Player.EachOtherPlayer || from == Player.Each) add(IntentTag.DAMAGE_TO_PLAYERS)
        }
        // An exchange is carried out as a gain for the player whose total goes up (rule 701.12c),
        // and its controller only casts it to be that player: Psychic Transfer at 4 against 9.
        // A redistribution can give us the highest available total, just as an exchange can.
        is ExchangeLifeTotalsEffect, RedistributeLifeTotalsEffect -> setOf(IntentTag.LIFEGAIN)
        // "Exchange your life total with this creature's toughness" (Tree of Redemption) is the same
        // swap against a stat: its controller only makes it when the total goes up (rule 701.12g).
        // Pointed at an opponent's life (Tree of Perdition) it is only made to drop that total — a
        // clock on the player, the reading "target opponent loses life" gets.
        is ExchangeLifeAndStatEffect -> when {
            effect.player == EffectTarget.Controller || effect.player == EffectTarget.PlayerRef(Player.You) ->
                setOf(IntentTag.LIFEGAIN)
            losesAnOpponent(effect.player) -> setOf(IntentTag.DAMAGE_TO_PLAYERS)
            else -> emptySet()
        }
        // "Your life total becomes 26" (Providence) is carried out as a gain of the difference
        // (rule 119.5), and a fixed total above the starting 20 is one its controller only casts
        // when it is a gain. A total set at or below 20 (Rebirth, Form of the Dragon, Angel of
        // Grace), one that hangs on the board, or another player's is no gain to read here.
        is SetLifeTotalEffect -> if (setsOwnLifeAboveStart(effect)) setOf(IntentTag.LIFEGAIN) else emptySet()
        // "Choose a creature token you control. Create a token that's a copy of it" (populate: Wake
        // the Reflections, Muster the Departed) copies a permanent of our own picked on resolution —
        // another body of ours, as the targeted copy is.
        is CreateTokenEffect, is CreatePredefinedTokenEffect, is InvestigateEffect, is CreateTokenCopyOfTargetEffect,
        is CreateTokenCopyOfChosenPermanentEffect -> setOf(IntentTag.TOKEN_MAKER)
        // Amass makes the Army token when there is none and grows it when there is: either way a
        // creature body on the battlefield, the same payoff as the token it creates.
        is AmassEffect -> setOf(IntentTag.TOKEN_MAKER)

        is AddManaEffect, is AddColorlessManaEffect, is AddDynamicManaEffect,
        is AddManaOfChoiceEffect, is AddNotedManaEffect, is AddOneManaOfEachColorAmongEffect, is AddManaEqualToManaCostEffect,
        is PlayAdditionalLandsEffect -> setOf(IntentTag.RAMP)
        // "You have no maximum hand size for the rest of the game" (Praetor's Counsel, Tamiyo the
        // Moon Sage's −8 emblem), "…until your next turn" (Enter the Infinite): the static's one-shot form.
        is RemoveMaximumHandSizeEffect ->
            if (effect.target == EffectTarget.Controller || effect.target == EffectTarget.PlayerRef(Player.You)) {
                setOf(IntentTag.NO_HAND_SIZE_LIMIT)
            } else {
                emptySet()
            }
        // "The next spell you cast this turn costs {1} less" (Hardened Berserker, Peerless Samurai),
        // "spells you cast this turn cost {X} less" (Will, Scion of Peace): a discount on our own
        // spells, as the static form reads. The tax mirror aimed at the opponents ("your opponents'
        // noncreature spells cost {2} more") is disruption, one on our own spells is a drawback; one
        // on every player, or on whoever's draw step it is (Academy Loremaster), taxes us alike and
        // earns no tag.
        is ModifySpellCostsEffect -> when {
            !effect.increase && effect.player == Player.You -> setOf(IntentTag.COST_REDUCER)
            // A shared discount for a name we choose can be aimed at a spell in hand.
            !effect.increase && effect.player == Player.Each &&
                effect.spellFilter.cardPredicates.any { it is CardPredicate.NameEqualsChosen } -> setOf(IntentTag.COST_REDUCER)
            effect.increase && effect.player in OPPONENT_PLAYERS -> setOf(IntentTag.SPELL_TAX)
            effect.increase && effect.player == Player.You -> setOf(IntentTag.OWN_SPELL_TAX)
            else -> emptySet()
        }

        // "Spells you cast this turn can be cast as though they had flash" / "the next creature spell
        // you cast this turn can …" (Quicken, Savage Summoning): our own spells at instant speed —
        // the effect form of the controller-only flash static. Granted to someone else it's no payoff.
        is GrantFlashToSpellsEffect ->
            if (effect.target == EffectTarget.Controller) setOf(IntentTag.OFF_TURN_PLAY) else emptySet()
        // "The next spell you cast this turn gets <rider>" (Mistrise Village, Savage Summoning): read
        // as what the rider does to our spell.
        is GrantNextSpellRiderEffect -> nextSpellRiderTags(effect.rider)

        is RegenerateEffect, is HealDamageEffect -> setOf(IntentTag.PROTECTION)
        // Shutting off regeneration lets lethal combat damage stick. It does not kill on its own.
        is CantBeRegeneratedEffect -> setOf(IntentTag.COMBAT_ENHANCEMENT)
        is UnattachEquipmentEffect -> setOf(IntentTag.EQUIPMENT_RELOCATION)
        is AddCardTypeEffect -> when {
            // A sleeping enchantment can put itself out of reach of creature removal.
            effect.cardType == "ENCHANTMENT" && effect.target == EffectTarget.Self -> setOf(IntentTag.PROTECTION)
            effect.cardType == "SNOW" || effect.cardType == "ARTIFACT" -> setOf(IntentTag.RECOLOR)
            // Animating a Vehicle gives us its printed body for combat without paying crew.
            effect.cardType.equals("Creature", ignoreCase = true) && hitsAnotherPermanent(effect.target) ->
                setOf(IntentTag.COMBAT_ENHANCEMENT)
            else -> emptySet()
        }
        // The stored payment is delayed mana, even if the separate tap ability restricts spending.
        is NoteManaSpentEffect -> setOf(IntentTag.RAMP)
        // "You gain protection from everything until your next turn" (The One Ring, Teferi's
        // Protection): the player-side shield, read as [GrantHexproofToController]'s static form is.
        is com.wingedsheep.sdk.scripting.effects.GrantPlayerProtectionEffect ->
            // Protection from a player also reaches permanents (Guardian Archon's "target permanent
            // you control"): the same shield, on something that can be in a fight.
            if (effect.target == EffectTarget.Controller || effect.target == EffectTarget.PlayerRef(Player.You) ||
                (effect.fromPlayer != null && effect.target !is EffectTarget.PlayerRef)
            ) {
                setOf(IntentTag.PROTECTION)
            } else {
                emptySet()
            }
        // A shield is protection; the reaction it carries ("for each 1 damage prevented this way,
        // create a 2/1 Inkling", Inkshield; "you gain that much life", Awe Strike) is a payoff the
        // card makes on top of it. Only the board payoffs are read off it: everything else in a
        // reaction happens only if the shield fires, so reading Deflecting Palm's reflected damage as
        // burn, or New Way Forward's draw as a cantrip, would aim the card at a face or at the
        // opponent's end step, where it does nothing.
        is PreventDamageEffect -> setOf(IntentTag.PROTECTION) +
            (effect.onPrevented?.let { reaction -> EffectWalker.leaves(reaction).flatMapTo(mutableSetOf()) { tagsOf(it) } }
                ?.intersect(SHIELD_REACTION_PAYOFFS) ?: emptySet())
        // "All damage that would be dealt this turn to you and permanents you control is dealt to
        // enchanted creature instead" (Saving Grace, Gideon's Sacrifice, Glarecaster): a shield over
        // what it protects, the damage soaked by a body chosen for it — a prevention that lands elsewhere.
        // Harm's Way, Jade Monolith, Beacon of Destiny: the same shield keyed to a source chosen on
        // resolution. What the redirected damage hits is a bonus; the card is bought to stop a hit.
        is RedirectNextDamageEffect, is RedirectDamageFromChosenSourceEffect -> setOf(IntentTag.PROTECTION)

        // "Target creature an opponent controls doesn't untap during its controller's next untap
        // step" (Kefnet's Monument, Barl's Cage): keeps a chosen permanent tapped — the tapper's
        // payoff, as [SkipUntapEffect] reads it; which side it lands on is the polarity check's. On
        // the source or its host ("it doesn't untap", Stitcher's Graft's attacker) it is a price.
        is GrantKeywordEffect ->
            if (effect.keyword == Keyword.CUMULATIVE_UPKEEP.name) setOf(IntentTag.UPKEEP_TAX)
            else if (effect.keyword == AbilityFlag.CANT_PHASE_OUT.name) setOf(IntentTag.PROTECTION)
            else if (effect.keyword in LOCKED_TAPPED_FLAGS &&
                (effect.target is EffectTarget.BoundVariable || effect.target is EffectTarget.ContextTarget ||
                    // "Whenever this blocks a creature, that creature doesn't untap…" (Wall of Frost,
                    // Cleric of Chill Depths): the trigger's own object is the creature it fought.
                    effect.target == EffectTarget.TriggeringEntity)
            ) setOf(IntentTag.TAPPER)
            // "This creature gains reach until end of turn" (Death-Hood Cobra, Wall of Tanglecord):
            // reach is a blocker's keyword, not a gift to an attacker, so it isn't a combat
            // enhancement — it opens fliers to the creature as blockers, the one-shot form of the
            // standing grant [GrantKeyword] reads as more blocks.
            // "Enchanted creature gains defender until end of turn" (Gelid Shackles): "can't attack
            // this turn" by another name, read as [CantAttackEffect] is.
            else if (effect.keyword == Keyword.DEFENDER.name && hitsAnotherPermanent(effect.target)) setOf(IntentTag.TAPPER)
            else keywordTags(effect.keyword).ifEmpty {
                if (effect.keyword == Keyword.REACH.name) setOf(IntentTag.EXTRA_BLOCKING) else emptySet()
            }
        // "It gains rebound" / "that spell gains lifelink" (Narset Transcendent's −2, Ojer Pakpatiq):
        // a keyword handed to one of our spells on the stack, read for what it does to the spell.
        // "This creature can block an additional creature this turn" (Coastline Chimera, Act of
        // Heroism's grant): a static handed out for a while reads as the static itself would — but
        // only its extra-blocking and evasion halves are taken here; every other granted static is its own shape
        // (a forced attack, an activation lock, a cast permission) and stays unread until read.
        //
        // "Its activated abilities can't be activated" handed to another permanent for a while —
        // detain's second half (Azorius Arrester, Lyev Skyknight), a lock scoped to the holder
        // itself — reads as [IntentTag.TAPPER], not [IntentTag.ACTIVATION_LOCK]: it shuts down one
        // chosen permanent for a turn, the Icy Manipulator's payoff (a tapped permanent can't use
        // its tap abilities or fight either), while ACTIVATION_LOCK is the standing, board-wide
        // hoser lock the draft heuristic prices low.
        // "Spells you control can't be countered this turn", "creatures you control can't be the
        // targets of blue or black spells this turn" (Autumn's Veil, Veil of Summer, Display of
        // Dominance): a shield over our side, held by HoldPolicy for the spell it answers.
        is GrantSpellsCantBeCounteredEffect ->
            if (ExpiringGrantWindow.shieldsFromSpellsThisTurn(effect)) setOf(IntentTag.PROTECTION) else emptySet()
        is GrantStaticAbilityEffect -> {
            val ability = effect.ability
            val grant = (ability as? ConditionalStaticAbility)?.ability ?: ability
            if (grant is com.wingedsheep.sdk.scripting.RollAdditionalDice) setOf(IntentTag.MODIFY_DICE)
            else if (grant is AttackTax) setOf(IntentTag.PROTECTION)
            else if (grant is com.wingedsheep.sdk.scripting.CantEnterTheBattlefield) setOf(IntentTag.SYMMETRIC_RULE)
            else if ((grant is AdditionalManaOnSourceTap || grant is ReduceActivatedAbilityCost) &&
                effect.target == EffectTarget.Controller
            ) tagsOf(grant)
            else if (grant is com.wingedsheep.sdk.scripting.RemoveCardType && (grant.cardType == "SNOW" || grant.cardType == "ARTIFACT"))
                setOf(IntentTag.RECOLOR)
            else if (grant is com.wingedsheep.sdk.scripting.CantAttackUnless && effect.target == EffectTarget.Self)
                setOf(IntentTag.COMBAT_RESTRICTION)
            else if (grant is com.wingedsheep.sdk.scripting.CreaturesDamagedBySourceAreDoomed && grant.cantBeRegenerated)
                setOf(IntentTag.COMBAT_ENHANCEMENT)
            // Removing a keyword from the creature that receives the static is the same loss
            // as RemoveKeywordEffect, including a rider that bars regaining that keyword.
            else if (grant is RemoveKeywordStatic && grant.filter.scope == Scope.Self &&
                hitsAnotherPermanent(effect.target) && keywordTags(grant.keyword).isNotEmpty()
            ) setOf(IntentTag.COMBAT_ENHANCEMENT)
            else if (ability is ReplaceLandManaColor && ability.produces == null &&
                ability.filter.controllerPredicate == ControllerPredicate.ControlledByYou
            ) setOf(IntentTag.RAMP)
            else if (ability is ReplaceLandManaColor) setOf(IntentTag.MANA_DENIAL, IntentTag.SYMMETRIC_RULE)
            else if (grant is GrantKeyword && grant.keyword in LOCKED_TAPPED_FLAGS &&
                hitsAnotherPermanent(effect.target)
            ) setOf(IntentTag.TAPPER)
            else if (ExpiringGrantWindow.shieldsFromSpellsThisTurn(effect)) setOf(IntentTag.PROTECTION)
            else if (ExpiringGrantWindow.permitsTargetingSource(effect)) setOf(IntentTag.COMBAT_ENHANCEMENT)
            else if (ability is PreventActivatedAbilities && StatePredicate.IsSource in ability.filter.statePredicates &&
                hitsAnotherPermanent(effect.target)
            ) setOf(IntentTag.TAPPER)
            // Sen Triplets: a turn-long grant onto a target opponent — "that player can't …
            // activate abilities" (the holder is the static's "you") and "plays with their hand
            // revealed" — and, to us, "you may play lands and cast spells from that player's hand":
            // their cards played as ours, read as the extra cards a play-from-top permission is.
            else if (ability is com.wingedsheep.sdk.scripting.PlayersCantActivateAbilities && ability.affected == Player.You &&
                bansAnOpponent(effect.target)
            ) setOf(IntentTag.ACTIVATION_LOCK)
            else if (ability is com.wingedsheep.sdk.scripting.PlayWithHandRevealed && bansAnOpponent(effect.target)) {
                setOf(IntentTag.HIDDEN_INFO)
            } else if (ability is com.wingedsheep.sdk.scripting.PlayFromHandOf && bansAnOpponent(ability.handOwner)) {
                setOf(IntentTag.DRAW)
            } else if (ability is GraveyardPlayRule) {
                when (ability.mode) {
                    GraveyardPlayRule.Mode.OTHERS_AS_OWN -> setOf(IntentTag.RECURSION)
                    GraveyardPlayRule.Mode.PROHIBIT_OWN -> setOf(IntentTag.GRAVEYARD_HATE)
                }
            }
            // "You may cast a creature spell from your graveyard this turn" (Chainer, Nightmare Adept;
            // Liliana, Untouched by Death; Bilbo, Thief in the Night, who holds it himself): the
            // printed permission for a while, the same recursion. Likewise a keyword granted
            // to our spells for the turn retains its usual payoff.
            else if ((ability is MayCastFromGraveyard || ability is GrantKeywordToOwnSpells) &&
                (effect.target == EffectTarget.Controller || effect.target == EffectTarget.Self)
            ) tagsOf(ability)
            // "You can't lose the game this turn and your opponents can't win the game this turn"
            // (Angel's Grace): the Platinum Angel lock its caster holds for the turn — the same shield.
            else if ((ability is GrantCantLoseGame || ability is GrantCantWinGame) &&
                (effect.target == EffectTarget.Controller || effect.target == EffectTarget.PlayerRef(Player.You))
            ) tagsOf(ability)
            // "Until your next turn, creatures can't attack you" (Chronomantic Escape): a fog over a
            // whole turn of their attacks, held by its caster — the Moat lock for a while, a shield.
            else if ((ability is com.wingedsheep.sdk.scripting.CantBeAttackedBy ||
                    (ability is CantAttackYou && ability.protectedPlayer == Player.You)) &&
                (effect.target == EffectTarget.Controller || effect.target == EffectTarget.PlayerRef(Player.You))
            ) setOf(IntentTag.PROTECTION)
            // An evasion static handed out — "gains \"This creature can't be blocked.\"" (Surge
            // Engine), "can't be blocked by creatures with power 2 or less this turn" (Chomping
            // Kavu) — is the evasion the printed static is.
            else tagsOf(ability).filterTo(mutableSetOf()) { it == IntentTag.EXTRA_BLOCKING || it == IntentTag.EVASION_GRANT }
        }
        // "Target spell can't be countered" (Vexing Shusher): the one-spell form of the counter
        // shield above, raised in response to the counterspell it answers.
        is com.wingedsheep.sdk.scripting.effects.MakeSpellUncounterableEffect -> setOf(IntentTag.PROTECTION)
        is GrantKeywordToSpellEffect ->
            runCatching { Keyword.valueOf(effect.keyword) }.getOrNull()?.let(::ownSpellKeywordTags) ?: emptySet()
        is GrantEvasionKeywordEffect -> if (ExpiringGrantWindow.shieldsPlayerThisTurn(effect)) {
            setOf(IntentTag.PROTECTION)
        } else setOf(IntentTag.EVASION_GRANT)
        is GrantCantBeBlockedByChosenColorEffect, is GrantCantBeBlockedExceptByEffect ->
            setOf(IntentTag.EVASION_GRANT)
        // "Target creature you control gains protection from (hexproof from) the color of your
        // choice" (Center Soul, Gods Willing, Mother of Runes): the chosen-color form of the
        // `PROTECTION_FROM_<X>` grant [keywordTags] reads — the same shield.
        is GrantProtectionFromChosenColorEffect, is GrantProtectionFromColorlessOrChosenColorEffect,
        is GrantHexproofFromChosenColorEffect -> setOf(IntentTag.PROTECTION)
        // "Target creature must be blocked this turn if able" / "all creatures able to block it do
        // so" (Magitek Scythe, Lure effects): the attacker picks its fight, or drags every blocker
        // off the rest of the team. Read for our attacker; nobody lures their opponent's creature.
        is BecomeBlockedEffect -> setOf(IntentTag.PROTECTION)
        is SwapBlockingAssignmentsEffect, is MustBeBlockedEffect -> setOf(IntentTag.COMBAT_ENHANCEMENT)
        // "Creatures your opponents control block this turn if able" (Brutal Hordechief): the lure
        // turned on a whole side — their creatures thrown into blocks they would not choose.
        is MustBlockGroupEffect ->
            if (opponentsOnly(effect.filter.baseFilter.controllerPredicate)) setOf(IntentTag.COMBAT_ENHANCEMENT) else emptySet()
        // "You choose which creatures block this combat and how those creatures block" (Odric,
        // Master Tactician), "you choose how those creatures block" (Brutal Hordechief), Master
        // Warcraft: the attacker picks every fight — blockers kept home or sent where they die.
        // Taking over only your own declarations changes nothing.
        is ControlCombatDeclarationsEffect ->
            if (effect.declaringPlayers != Player.You) setOf(IntentTag.COMBAT_ENHANCEMENT) else emptySet()
        // "Target creature blocks this turn if able" (Peema Aether-Seer, Culvert Ambusher): the
        // other half of a lure — the attacker drags an opposing creature into a block it would not
        // choose, onto a deathtoucher or a bigger attacker. Read for our attack, like the lure.
        is MarkMustBlockEffect -> if (hitsAnotherPermanent(effect.target)) setOf(IntentTag.COMBAT_ENHANCEMENT) else emptySet()
        is ReselectAttackDefenderEffect -> setOf(IntentTag.COMBAT_ENHANCEMENT)
        // "Target creature defending player controls blocks it this combat if able" (Impetuous
        // Devils, Avalanche Tusker): the same lure, pinned to the attacker that names it.
        is ForceBlockEffect -> if (hitsAnotherPermanent(effect.target)) setOf(IntentTag.COMBAT_ENHANCEMENT) else emptySet()
        // Provoke: the same pinned lure, reaching tapped creatures too.
        is ProvokeEffect -> if (hitsAnotherPermanent(effect.target)) setOf(IntentTag.COMBAT_ENHANCEMENT) else emptySet()
        // "This creature can attack this turn as though it didn't have defender" (Hightide Hermit,
        // Roving Keep): the one-turn form of the static [CanAttackDespiteDefender] — a wall turned
        // attacker for the fight, to be activated before attacks.
        is CanAttackDespiteDefenderThisTurnEffect -> setOf(IntentTag.COMBAT_ENHANCEMENT)
        // "Attach target Equipment you control to target creature you control", "attach any number
        // of Equipment you control to it": a free equip, see [IntentTag.EQUIPMENT_RELOCATION].
        // An Equipment attaching only itself (Pre-War Formalwear) moves no other Equipment.
        is AttachTargetEquipmentToCreatureEffect ->
            if (effect.equipmentTarget == EffectTarget.Self) emptySet() else setOf(IntentTag.EQUIPMENT_RELOCATION)
        // "This becomes a copy of target creature", "each other creature you control becomes a copy
        // of it": see [IntentTag.PERMANENT_COPY].
        is EachPermanentBecomesCopyOfTargetEffect -> setOf(IntentTag.PERMANENT_COPY)
        // "Creatures your opponents control can't block this turn" / "creatures you control can't be
        // blocked this turn": a turn of team-wide evasion, the same alpha-strike payoff.
        is CantBlockGroupEffect, is CantBeBlockedGroupEffect,
        com.wingedsheep.sdk.scripting.effects.RestrictBlockingToSameSectorEffect -> setOf(IntentTag.EVASION_GRANT)
        // "Target creature can't block this turn" (Earthshaker Khenra, Gilded Cerodon): one blocker
        // taken out of the opponent's defence — the single-creature form of the team-wide evasion
        // above. "This creature can't block" on its own source is a drawback, not a payoff.
        is CantBlockEffect -> if (hitsAnotherPermanent(effect.target)) setOf(IntentTag.EVASION_GRANT) else emptySet()
        is CantAttackGroupEffect -> attackLockTags(effect.filter)
        // "Target creature can't attack" — detain's first half (Azorius Arrester, Martial Law),
        // Inaction Injunction: one attacker kept out of combat until it matters, the payoff a tapper
        // buys by tapping it. "This creature can't attack" on its own source is a drawback.
        is CantAttackEffect -> if (hitsAnotherPermanent(effect.target)) setOf(IntentTag.TAPPER) else emptySet()
        // "Whenever this becomes the target of a spell an opponent controls, counter that spell
        // unless its controller discards a card" (Reality Smasher; Amulet of Safekeeping): Ward's
        // tax on answering our permanent, the same [IntentTag.PROTECTION] the keyword reads as.
        is WardCounterEffect -> setOf(IntentTag.PROTECTION)
        // "You may cast an instant or sorcery spell from your hand without paying its mana cost"
        // (Wildfire Eternal, Omnispell Adept), "… cast it without paying its mana cost" off the top
        // of a library or out of exile: a spell for free, see [IntentTag.FREE_SPELL]. A cast that
        // still pays the spell's mana cost is only a zone it may be cast from, and earns no tag.
        is CastFromCollectionWithoutPayingCostEffect -> if (effect.payManaCost) emptySet() else setOf(IntentTag.FREE_SPELL)
        // "You may cast any number of / up to one of those cards without paying their mana costs"
        // (Diluvian Primordial's opponents' graveyard spells): the same free spells, several at once.
        is CastAnyNumberFromCollectionWithoutPayingCostEffect ->
            if (effect.payManaCost) emptySet() else setOf(IntentTag.FREE_SPELL)
        // "Until end of turn, you may cast cards exiled this way without paying their mana costs"
        // (Dream Harvest, Mind's Desire, a hideaway land's "play the exiled card without paying its
        // mana cost"): the same free spell, granted for later in the turn instead of cast now.
        // Handed back to each card's owner, it is theirs to cast, not ours.
        is GrantPlayWithoutPayingCostEffect -> if (effect.ownerControls) emptySet() else setOf(IntentTag.FREE_SPELL)
        is GrantFreeCastTargetFromExileEffect -> setOf(IntentTag.FREE_SPELL)
        // Paying life in place of mana saves mana but still spends a resource.
        is GrantAlternativeCastThisTurnEffect ->
            setOf(if (effect.alternativeCost == null) IntentTag.FREE_SPELL else IntentTag.COST_REDUCER)
        is GrantNextSpellAffinityEffect -> setOf(IntentTag.COST_REDUCER)

        is CantCastSpellsEffect -> if (isDisruptiveCastBan(effect)) setOf(IntentTag.CAST_BAN) else emptySet()
        // "Target player can't play lands this turn" (Turf Wound, Moonhold): an opponent's land drop
        // denied — mana they never develop, [IntentTag.MANA_DENIAL]. Rock Jockey's "you can't play
        // lands this turn" binds its controller: the price of its body, not its point.
        is com.wingedsheep.sdk.scripting.effects.PreventLandPlaysThisTurnEffect ->
            if (bansAnOpponent(effect.target)) setOf(IntentTag.MANA_DENIAL) else emptySet()

        // "Creatures target opponent controls attack this turn if able" (Imaginary Threats), "each
        // creature your opponents control attacks … if able" (Kardur): an attack the
        // opponent didn't choose. A requirement on our own creatures is a price, not a payoff.
        // "Each creature attacks this turn if able" (Goblin Diplomats) binds every creature, but on
        // the opponent's turn before they attack — the only window [ForcedAttackWindow] rewards —
        // ours can't attack at all, so it is the same forced attack of theirs.
        is MustAttackGroupEffect -> effect.filter.baseFilter.controllerPredicate.let { controller ->
            // Two chosen players can be made to attack one another. A named player bound to
            // our own side still only restricts our attacks.
            val chosen = (controller as? ControllerPredicate.ControlledByReferencedPlayer)?.target
            if (controller == null || opponentsOnly(controller) || controller == ControllerPredicate.ControlledByTargetPlayer ||
                chosen is EffectTarget.BoundVariable || chosen is EffectTarget.ContextTarget
            ) setOf(IntentTag.FORCED_ATTACK) else emptySet()
        }
        // "Target creature an opponent controls attacks this turn / during its controller's next turn
        // if able" (Alluring Siren, Nettling Imp, Gideon, Battle-Forged): the single-creature form —
        // an attack its controller didn't choose, into our blockers or onto our planeswalker. Only a
        // chosen target reads; a mark on our own new token (Legion Warboss, encore) is a price. The
        // group form ("creatures your opponents control attack this turn") reads at the ForEach.
        is MarkMustAttackEffect -> when (effect.target) {
            // An Aura's "{1}{R}: Enchanted creature attacks this turn if able" (Nettling Curse) is the
            // activated twin of the enchanted-creature [MustAttack] static.
            is EffectTarget.ContextTarget, is EffectTarget.BoundVariable, EffectTarget.EnchantedCreature ->
                setOf(IntentTag.FORCED_ATTACK)
            EffectTarget.Self -> setOf(IntentTag.COMBAT_RESTRICTION)
            else -> emptySet()
        }
        // Suspect both gives menace and prevents the creature from blocking. Either side
        // of the exchange can clear a path for attackers.
        is SuspectEffect -> setOf(IntentTag.EVASION_GRANT)
        is GoadEffect -> if (effect.remove) emptySet() else when (effect.target) {
            EffectTarget.Self -> setOf(IntentTag.COMBAT_RESTRICTION)
            is EffectTarget.ContextTarget, is EffectTarget.BoundVariable, EffectTarget.IterationEntity ->
                setOf(IntentTag.FORCED_ATTACK)
            else -> emptySet()
        }

        // "Each token that would be created under an opponent's control this turn is created under
        // your control instead" (Crafty Cutpurse): the opponent's tokens become ours for the turn;
        // "if a creature would enter under an opponent's control this turn, it enters under your
        // control instead" (Gather Specimens): so do their creatures. Only a redirect toward its
        // controller from the opponents' side reads; other granted replacement kinds are still unread.
        is GrantReplacementEffectEffect -> when (val replacement = effect.replacement) {
            is com.wingedsheep.sdk.scripting.ReplaceGameLossWith ->
                if (LossShields.reads(replacement)) setOf(IntentTag.PROTECTION) else emptySet()
            // Devour granted on the stack offers growth as that creature enters (Jund).
            is EntersWithDevour -> counterTags(replacement.counterType, effect.target)
            is ReplaceDamageWith -> when {
                (replacement.appliesTo as? EventPattern.DamageEvent)?.recipient == Recipient.You &&
                    replacement.replacementEffect is RemoveCountersEffect -> setOf(IntentTag.PROTECTION)
                // "The next time damage would be dealt to target creature this turn, destroy that
                // creature instead" (Kill-Suit Cultist): it turns any damage into a kill.
                effect.target != EffectTarget.Self && TargetPolarityAnalyzer.removesWhatWouldBeDamaged(replacement) ->
                    setOf(IntentTag.REMOVAL)
                else -> emptySet()
            }
            is RedirectEntryController -> when {
                replacement.wouldBeController != com.wingedsheep.sdk.scripting.references.Player.EachOpponent -> emptySet()
                replacement.filter == com.wingedsheep.sdk.scripting.GameObjectFilter.Token ->
                    setOf(IntentTag.TOKEN_THEFT)
                else -> setOf(IntentTag.ENTRY_THEFT)
            }
            // "Until end of turn, if a creature would enter and it wasn't cast, exile it instead"
            // (Hallowed Moonlight, Mistcaller): a reanimation, flicker or token answered as it happens.
            is RedirectZoneChange ->
                if (exilesEnteringCreatures(replacement)) setOf(IntentTag.GRAVEYARD_HATE) else emptySet()
            // "This turn, each creature you control enters with an additional +1/+1 counter on it"
            // (Zameck Guildmage, Combine Guildmage): the creatures we put down this turn arrive
            // bigger — the lasting growth the next-spell rider of the same counter reads as.
            is EntersWithCounters -> when {
                countersOwnEnteringCreatures(replacement) -> setOf(IntentTag.PUMP)
                // "Whenever you cast a Vampire creature spell, it gains bloodthirst 3" (Bloodlord of
                // Vaasgoth): the spell's own enters-with counters, granted to it on the stack — the
                // same growth as putting the counters on the spell (Runadi, Behemoth Caller).
                replacement.selfOnly && !replacement.otherOnly &&
                    replacement.placedBy == com.wingedsheep.sdk.scripting.references.Player.You &&
                    effect.target != EffectTarget.Self -> counterTags(replacement.counterType, effect.target)
                else -> emptySet()
            }
            // "Until end of turn, damage that would reduce your life total to less than 1 reduces it
            // to 1 instead" (Angel's Grace, Angel of Grace): Ali from Cairo's floor for a turn — burn
            // and combat damage can't finish us off, the shield the printed floor is.
            is com.wingedsheep.sdk.scripting.LifeLossFloor ->
                if (ExpiringGrantWindow.floorsOwnLifeThisTurn(effect)) setOf(IntentTag.PROTECTION) else emptySet()
            else -> emptySet()
        }

        // A tutor is a search of our own library by us ([searchesOwnZones]). Searching another
        // player's (Cranial Extraction, Supreme Inquisitor, Invasive Surgery's delirium exile) is
        // disruption; a search we hand to someone else (Settle the Wreckage's basic lands for the
        // attacker's controller) is their gain, not ours.
        is GatherCardsEffect -> when (val source = effect.source) {
            is CardSource.FromZone ->
                if (source.zone == Zone.LIBRARY && searchesOwnZones(effect, source.player) && !effect.isBlindLibraryPool())
                    setOf(IntentTag.TUTOR) else emptySet()
            // "Search your library and/or graveyard for a card named …" (Vraska's Scorn, the
            // planeswalker-deck tutors): a search of our own zones that reaches the library is a
            // tutor. Searching an opponent's (Cranial Extraction, Lobotomy) is disruption, not this.
            is CardSource.FromMultipleZones ->
                if (Zone.LIBRARY in source.zones && searchesOwnZones(effect, source.player)) setOf(IntentTag.TUTOR) else emptySet()
            is CardSource.TopOfLibrary -> if (source.isMill && canMillOpponent(source.player) &&
                ((source.count as? DynamicAmount.Fixed)?.amount ?: 1) > 0
            ) setOf(IntentTag.MILL) else emptySet()
            else -> emptySet()
        }

        // A secret bid charges each bidder in their own context, including opponents.
        is SecretChoiceEffect -> {
            val loss = (effect.choice as? SecretChoice.Number)?.eachEffect as? LoseLifeEffect
            if (Player.Each in effect.participants && loss?.target == EffectTarget.Controller)
                setOf(IntentTag.DAMAGE_TO_PLAYERS) else emptySet()
        }
        is EachPlayerDiscardsOrLoseLifeEffect -> setOf(IntentTag.DISCARD)
        is ReturnSameNamedFromGraveyardEffect -> setOf(IntentTag.RECURSION)
        // "Return this card to the battlefield (transformed) attached to target opponent" (Accursed
        // Witch, Radiant Grace, Gryff's Boon, Dragon Wings): our own card back out of the graveyard
        // as an Aura — the single-card return a graveyard-to-battlefield [MoveToZoneEffect] reads
        // as. Whom it lands on is the polarity reader's question, read off what the Aura does.
        is ReturnSelfToBattlefieldAttachedEffect -> setOf(IntentTag.RECURSION)
        // "Return it to the battlefield transformed" out of the graveyard (Harvest Hand, Skin
        // Invasion, the Ojer gods): our own card back onto the battlefield as its other face — the
        // single-card return a graveyard-to-battlefield [MoveToZoneEffect] reads as.
        is ReturnSelfFromZoneTransformedEffect ->
            if (effect.fromZone == Zone.GRAVEYARD) setOf(IntentTag.RECURSION) else emptySet()

        // A wrath is "for each creature: destroy it" — an iteration, not a group-targeted move, so
        // the shape only shows up here. [EffectWalker] deliberately treats a ForEach as a leaf (see
        // there for why), which makes this the analyzer's own reading of the node: interpret the
        // body, and promote it to a sweeper when the iteration spans a whole group of permanents.
        is ForEachEffect -> {
            val inner = effectTags(effect.body)
            val space = effect.space
            when {
                chosenGroupRetype(effect) != null -> inner + IntentTag.TRIBAL_ENABLER
                ExpiringGrantWindow.bansEachOpponentThisTurn(effect) -> inner + IntentTag.CAST_BAN
                space is IterationSpace.Group && space.filter.baseFilter.controllerPredicate == ControllerPredicate.ControlledByYou &&
                    EffectWalker.payoffLeaves(effect.body).any { it is GoadEffect && it.target == EffectTarget.IterationEntity } ->
                    inner - IntentTag.FORCED_ATTACK + IntentTag.COMBAT_RESTRICTION
                space is IterationSpace.Group && IntentTag.REMOVAL in inner && !bitesOnlyAChosenTarget(effect.body) &&
                    !pickedByTheFight(space.filter) -> inner + IntentTag.SWEEPER
                // Sky Swallower hands our other permanents to one opponent. The simulation sees
                // what we give up and the transfer earns no removal credit.
                space is IterationSpace.Group && space.filter.baseFilter.controllerPredicate == ControllerPredicate.ControlledByYou &&
                    (effect.body as? GiveControlToTargetPlayerEffect)?.permanent == EffectTarget.IterationEntity ->
                    inner + IntentTag.CONTROL_TRANSFER
                // "For each nonland permanent, choose a player at random. Then each player gains
                // control of each permanent for which they were chosen" (Scrambleverse): their
                // permanents handed out one by one to a player picked per visit — some land with us,
                // taken as [GainControlEffect] takes them — a steal, priced as removal.
                space is IterationSpace.Group && redistributesControl(space.filter, effect.body) -> inner + IntentTag.REMOVAL
                // "For each player, destroy the creatures they control (but one)": the pipeline
                // gathers `You` — the iterated player — so it only reads as a wrath in the
                // iteration's frame. See [destroyAll].
                // Over opponents only, the body's `you` is the opponent visited: what it gains is
                // theirs, not ours (see [OPPONENT_GIFTS]) — unless a leaf hands it to the source's
                // controller by name (Adeline's tokens, Garruk, Veiled Butcher's draw).
                // Over teammates only, the same gains go to a teammate (Imperial Mask's copies).
                space is IterationSpace.Players -> (if (runsForYou(space.players)) inner else otherPlayersIterationTags(effect.body, space.players, inner)) +
                    destroyAll(effect.body, eachPlayer = space.players).tags +
                    handDisruptionTags(effect.body, eachPlayer = space.players) +
                    (if ((space.players == Player.TargetPlayer || space.players == Player.TargetOpponent) &&
                        visitedPlayerDiscardsIndividually(effect.body)) setOf(IntentTag.DISCARD) else emptySet()) +
                    discardPunisherTags(effect.body, eachPlayer = space.players) +
                    graveyardExileTags(effect.body, eachPlayer = space.players) +
                    revealUntilMillTags(effect.body, eachPlayer = space.players) +
                    eachPlayerMillTags(effect.body, space.players) +
                    visitedPlayerSacrificeTags(effect.body, space.players) +
                    // "Each player loses 1 life for each creature they control" (Stronghold
                    // Discipline): a loop over every player visits the opponents too, so the life
                    // each visited player loses by its own `you` is the same symmetric clock a
                    // direct "each player loses N life" reads as.
                    (if (space.players == Player.Each) visitedOpponentLossTags(effect.body) else emptySet())
                // Untapping lands and creatures together on both sides refreshes both players,
                // even when only a particular subtype of land or color of creature qualifies.
                // Refreshing everyone's artifacts (Blinkmoth Infusion) can also give opposing
                // creatures a block or opposing mana rocks another activation.
                space is IterationSpace.Group &&
                    (symmetricLandAndCreatureUntap(space.filter) ||
                        space.filter == GroupFilter(GameObjectFilter.Artifact)) &&
                    effect.body == TapUntapEffect(EffectTarget.IterationEntity, tap = false) ->
                    inner + IntentTag.SYMMETRIC_RULE
                // "Untap all lands you control" (Emrakul, the Exigent Doom's cast trigger): every
                // land of ours taps for mana again, the same payoff as the mana it makes.
                space is IterationSpace.Group && untapsOurLands(space.filter, effect.body) -> inner + IntentTag.RAMP
                // "Untap all creatures you control" (Jace, Ingenious Mind-Mage; an extra combat's
                // "untap all creatures that attacked"): our attackers stand back up to block or attack
                // again — the vigilance a granted keyword gives, read the same way.
                space is IterationSpace.Group && untapsOurCreatures(space.filter, effect.body) -> inner + IntentTag.COMBAT_ENHANCEMENT
                // "Creatures your opponents control attack this turn if able" (Bident of Thassa,
                // Grisly Anglerfish): each of their creatures marked — the forced attack of
                // [MustAttackGroupEffect], spelled per creature.
                space is IterationSpace.Group && opponentsOnly(space.filter.baseFilter.controllerPredicate) &&
                    EffectWalker.payoffLeaves(effect.body).any { it is MarkMustAttackEffect && it.target == EffectTarget.IterationEntity } ->
                    inner + IntentTag.FORCED_ATTACK
                else -> inner
            }
        }

        // An emblem, or a "for the rest of the game / this turn, whenever …" trigger, is the
        // ability it grants: "whenever you cast a spell, draw a card" (Chandra, Chill of Compliance)
        // is card draw and "… deals 5 damage to any target" (Chandra, Torch of Defiance) removal,
        // each paid out later, as a delayed trigger is read as the effect it fires.
        // Temporary grants have the same payoff; HoldPolicy excludes them from automatic
        // end-step card-flow windows because their event still needs to happen.
        // "Whenever a card is put into an opponent's graveyard from anywhere this turn, that player
        // loses 1 life" (Duskmantle Guildmage): "that player" is the owner of a card the trigger only
        // sees in an opponent's graveyard, so the loss is theirs — a drain like any other.
        is CreateGlobalTriggeredAbilityEffect ->
            effectTags(effect.ability.effect) +
                (if (drainsOwnerOfOpponentsCards(effect.ability)) setOf(IntentTag.DAMAGE_TO_PLAYERS) else emptySet())

        // "Target instant or sorcery card in your graveyard gains flashback" (Stingcaster Mage,
        // Snapcaster Mage): the card can be cast again from the graveyard — a recursion, paid for
        // with its own mana cost.
        is GrantFlashbackEffect -> setOf(IntentTag.RECURSION)
        // Harmonize (Songcrafter Mage) and escape (Desdemona, Freedom's Edge) granted the same way:
        // the card is cast again from the graveyard, paid with its cost (plus a tap or an exile).
        is GrantHarmonizeEffect, is GrantEscapeEffect -> setOf(IntentTag.RECURSION)

        // "Until end of turn, you may cast creature spells from your graveyard by foraging"
        // (Osteomancer Adept): the creature cards in the graveyard come back as spells — a recursion,
        // paid for with their mana costs and a forage.
        is GrantCastCreaturesFromGraveyardWithForageEffect -> setOf(IntentTag.RECURSION)

        // The borrowed abilities depend on the donor, as with a static ability that borrows them.
        is GainAllActivatedAbilitiesOfEffect -> setOf(IntentTag.BORROWED_ABILITIES)

        // "Target land gains '{T}: Add {C}{C}'" (Emrakul, the Exigent Doom): a mana ability handed
        // to a permanent is a mana source, as a mana rock is. Any other helpful ability granted for
        // more than a turn is the holder's own ability from then on, read as if printed:
        // Quicksmith Spy's artifact gaining "{T}: Draw a card" for as long as you control the Spy
        // is a card-advantage engine. A turn-long grant still waits on its activation, so the
        // HoldPolicy card-flow windows must not cash it.
        is GrantActivatedAbilityEffect -> when {
            effect.ability.isManaAbility -> setOf(IntentTag.RAMP)
            // "Until end of turn, this land becomes a 1/4 Elemental creature with '{0}: Switch this
            // creature's power and toughness until end of turn'" (Wandering Fumarole): a trick the
            // holder plays on its own stats in this turn's fight — a combat enhancement, as the same
            // ability printed on Turtleshell Changeling is. It waits on combat, not on card flow.
            effect.duration == Duration.EndOfTurn && grantsOwnFightTrick(effect.ability) ->
                setOf(IntentTag.COMBAT_ENHANCEMENT)
            // "Until end of turn, … gain '{T}: This creature fights another target creature'"
            // (Setessan Tactics): the holder's fight for this turn is removal waiting on its
            // activation, as the same fight printed on the creature is. Only the fight's own tags —
            // the turn-long grant's card flow stays out, as for a group's grant below.
            effect.duration == Duration.EndOfTurn && EffectWalker.leaves(effect.ability.effect).any { it is FightEffect } ->
                setOf(IntentTag.REMOVAL, IntentTag.FIGHT)
            effect.duration != Duration.EndOfTurn &&
                TargetPolarityAnalyzer.grantedActivatedPolarity(effect.ability) == TargetPolarity.BENEFICIAL ->
                analyzeEffect(effect.ability.effect, effect.ability.targetRequirements).tags
            // "Target creature gains '{T}: Return target nonland permanent to its owner's hand' until
            // end of turn" (Retraction Helix): the holder's ability for this turn does what it would
            // printed — a bounce here. As for a group's grant below, its card flow stays out.
            effect.duration == Duration.EndOfTurn &&
                TargetPolarityAnalyzer.grantedActivatedPolarity(effect.ability) == TargetPolarity.BENEFICIAL ->
                analyzeEffect(effect.ability.effect, effect.ability.targetRequirements).tags -
                    setOf(IntentTag.DRAW, IntentTag.TUTOR, IntentTag.CARD_SELECTION)
            else -> emptySet()
        }

        // "Until end of turn, colorless creatures you control gain '{T}: This creature deals damage
        // equal to its power to target creature'" (Gruesome Slaughter), "Wizards you control gain
        // '{T}: Counter target spell'" (Psychic Trance): a helpful ability handed to a group of ours
        // does what the same ability printed on each of them does — removal, a counterspell, a mana
        // source. A grant to an opponent's group is theirs to use, and reads as nothing of ours. A
        // turn-long grant still waits on its activation, so its card flow (a granted "{T}: Draw a
        // card") stays out of the tags the HoldPolicy card-flow windows cash.
        is GrantActivatedAbilityToGroupEffect -> when {
            opponentsOnly(effect.filter.baseFilter.controllerPredicate) -> emptySet()
            effect.ability.isManaAbility -> setOf(IntentTag.RAMP)
            TargetPolarityAnalyzer.grantedActivatedPolarity(effect.ability) == TargetPolarity.BENEFICIAL ->
                analyzeEffect(effect.ability.effect, effect.ability.targetRequirements).tags.let {
                    if (effect.duration == Duration.EndOfTurn) it - setOf(IntentTag.DRAW, IntentTag.TUTOR, IntentTag.CARD_SELECTION) else it
                }
            else -> emptySet()
        }

        // "You get an emblem with 'Creatures you control get +2/+2'" (Ajani Resolute) is an anthem
        // nothing can remove; its keywords and statics read as the same grants printed on a lord.
        // Its replacement effects read as the same shields printed on a permanent (Ajani Steadfast's
        // "prevent all but 1 of that damage" over us and our planeswalkers is protection), and an
        // ability it holds or hands our permanents as that ability does: a mana ability ramps
        // (Liliana of the Dark Realms' Swamps), any other reads as its effect (Karn's ping, Mu
        // Yanling's Islands drawing).
        is CreatePermanentEmblemEffect -> buildSet {
            val bonus = effect.powerBonus >= 0 && effect.toughnessBonus >= 0 && effect.powerBonus + effect.toughnessBonus > 0
            if (bonus) add(IntentTag.ANTHEM)
            effect.grantedKeywords.forEach { addAll(keywordTags(it)) }
            effect.ownedStaticAbilities.forEach { addAll(tagsOf(it)) }
            // "You may play cards exiled with Tibalt": cards banked in its pile, read as [pileCastTags] does.
            addAll(pilePermissionTags(effect.ownedStaticAbilities))
            effect.ownedReplacementEffects.forEach { addAll(standingReplacementTags(it)) }
            (effect.ownedActivatedAbilities + effect.grantedActivatedAbilities).forEach { ability ->
                if (ability.isManaAbility) add(IntentTag.RAMP)
                else addAll(analyzeEffect(ability.effect, ability.targetRequirements).tags)
            }
        }

        // "Target creature gains 'When this creature dies, return it to the battlefield'" (Feign
        // Death, Undying Malice, earthbend's return): the creature outlives the removal aimed at it,
        // so the grant is protection, as a regeneration shield is.
        // Its "that player loses the game" handed to a creature (Vraska, Scheming Gorgon's −10)
        // is the win it threatens, as the same trigger printed on Phage is.
        // A trigger granted for good that serves the creature holding it is that creature's own
        // ability from then on, read as if printed: Cherished Hatchling's Dinosaurs gaining "when this
        // creature enters, you may have it fight another target creature" are fight removal. Only a
        // permanent grant — one until end of turn still waits on its event, so the HoldPolicy card-flow
        // windows must not see it as the payoff — and only a helpful one, which is ours to hold.
        is GrantTriggeredAbilityEffect -> buildSet {
            // Provoke chooses a blocker when the recipient attacks, even for a temporary grant.
            if (EffectWalker.leaves(effect.ability.effect).any { it is ProvokeEffect }) {
                add(IntentTag.COMBAT_ENHANCEMENT)
            }
            // An added upkeep payment to keep a creature alive puts its controller under a tax.
            if (EffectWalker.leaves(effect.ability.effect).filterIsInstance<GatedEffect>().any { gate ->
                    gate.gate is Gate.MayPay && gate.otherwise?.let { unpaid ->
                        isSelfSacrifice(unpaid) || (unpaid is MoveToZoneEffect && unpaid.target == EffectTarget.Self &&
                            unpaid.destination == Zone.GRAVEYARD)
                    } == true
                }) add(IntentTag.UPKEEP_TAX)
            if (sacrificesUnlessPaid(effect.ability.effect)) add(IntentTag.UPKEEP_TAX)
            if (returnsItselfWhenItLeaves(effect.ability)) add(IntentTag.PROTECTION)
            val ability = effect.ability
            val granted = analyzeEffect(ability.effect, ability.allTargetRequirements).tags
            if (IntentTag.GAME_WIN in granted) add(IntentTag.GAME_WIN)
            val helpful = TargetPolarityAnalyzer.grantedTriggerPolarity(ability) == TargetPolarity.BENEFICIAL
            if (effect.duration == Duration.Permanent && helpful) addAll(granted)
            // "Target creature gains 'whenever this creature deals combat damage to a player, draw
            // a card' until end of turn" (Sygg, Wanderwine Wisdom; Commando Raid): a payoff for
            // this turn's attack connecting — a combat enhancement, like a keyword that pays off on
            // a hit. The granted effect itself waits on combat damage, so it is not read as a draw
            // the HoldPolicy card-flow windows could cash. Any trigger only a fight fires is the
            // same — "whenever this creature attacks, create a 1/1 Soldier that's tapped and
            // attacking" (Launch the Fleet): this turn's attack is what pays it off.
            else if (helpful && ExpiringGrantWindow.firesOnlyInAFight(ability)) add(IntentTag.COMBAT_ENHANCEMENT)
            // "Until end of turn, creatures you control gain 'whenever this creature deals damage to
            // an opponent, you may return target creature that player controls to its owner's hand'"
            // (Arm with Aether): any damage, not only combat's, but a creature's damage to a player is
            // this turn's attack connecting, so the grant is the same payoff for the hit.
            else if (helpful && hitsAnOpponent(ability)) add(IntentTag.COMBAT_ENHANCEMENT)
            // "Until end of turn, face-up nontoken creatures you control gain 'When this creature
            // dies, manifest the top card of your library'" (Whisperwood Elemental): the death it
            // waits on is the creature's own, so what the trigger does is what the grant is for —
            // read as if printed. Its payoff still waits on that event, and the HoldPolicy windows
            // read any granted trigger as one that waits (`createsTemporaryTrigger`).
            // A self-return (Feign Death) is already read above as the protection it is.
            // Untargeted, its polarity reads neutral; only a harmful one (a curse) is the opponent's.
            // "Target land has 'at the beginning of your upkeep, this land deals 1 damage to you'"
            // (Obsidian Fireheart's blaze): a trigger handed to another permanent that only burns or
            // drains the holder's own controller is a recurring clock on that player.
            else if (hitsAnotherPermanent(effect.target) && damagesHoldersController(ability)) add(IntentTag.DAMAGE_TO_PLAYERS)
            else if (firesWhenItDies(ability) && !returnsItselfWhenItLeaves(ability) &&
                TargetPolarityAnalyzer.grantedTriggerPolarity(ability) != TargetPolarity.HARMFUL
            ) addAll(granted)
        }

        // "That player loses the game" aimed away from its controller, or "you win the game": the
        // game itself. A loss its controller suffers is the card's price, not its point.
        is LoseGameEffect -> if (losesAnOpponent(effect.target)) setOf(IntentTag.GAME_WIN) else emptySet()
        is WinGameEffect -> if (effect.target == EffectTarget.Controller || effect.target == EffectTarget.PlayerRef(Player.You)) {
            setOf(IntentTag.GAME_WIN)
        } else emptySet()

        // A gate another player decides whose branches [readingLeaves] did not open as a punisher
        // ([punisherBranchLeaves]): a tax the decider can pay off, so the card does only what both
        // branches do — which, with one branch empty, is nothing.
        is GatedEffect -> {
            val otherwise = effect.otherwise
            val payment = paymentChoiceIntent(effect)
            if (payment != null) setOf(payment)
            // An opponent paying to avoid damage makes this reach conditional.
            else if (effect.gate is Gate.MayPay && otherwise is DealDamageEffect &&
                otherwise.target == effect.decisionMaker && effect.decisionMaker == EffectTarget.PlayerRef(Player.ChosenOpponent)
            ) setOf(IntentTag.DAMAGE_TO_PLAYERS)
            else if (effect.decisionMaker == null || otherwise == null) emptySet()
            else effectTags(effect.then) intersect effectTags(otherwise)
        }

        // "Choose one —": the card can do whatever any one mode does, so it carries every mode's
        // tags — a charm with a removal mode is removal in hand, as a ForEach body is read above.
        // A tag *also* answers "is this card dead here?" for exactly one consumer: a counterspell
        // with nothing on the stack is a discard ([HoldPolicy]). That is only true of a modal
        // spell when every mode counters, so [IntentTag.COUNTERSPELL] alone needs all of them.
        // A cast with its modes chosen is read off those modes instead — [analyzeModes].
        is ModalEffect -> {
            // Each mode reads against its own targets: "return target creature card from your
            // graveyard to your hand" is recursion only once its slot puts the card in a graveyard.
            val perMode = effect.modes.map { mode -> effectTags(mode.effect, mode.targetRequirements) }
            val union = perMode.flatMapTo(HashSet()) { it }
            if (perMode.all { IntentTag.COUNTERSPELL in it }) union else union - IntentTag.COUNTERSPELL
        }

        // "Choose up to five {P} worth of modes" (the Bloomburrow Seasons) can spend its budget on
        // any one mode, so it reads as the union of its modes exactly as "choose one" does.
        is BudgetModalEffect -> {
            val perMode = effect.modes.map { mode -> effectTags(mode.effect) }
            val union = perMode.flatMapTo(HashSet()) { it }
            if (perMode.all { IntentTag.COUNTERSPELL in it }) union else union - IntentTag.COUNTERSPELL
        }

        else -> emptySet()
    }

    /** Whether [group] is lands we control and nothing else's — "lands you control". */
    private fun grantsOurLands(group: GroupFilter): Boolean {
        val filter = group.baseFilter
        return filter.anyOf.isEmpty() && CardPredicate.IsLand in filter.cardPredicates &&
            filter.controllerPredicate == ControllerPredicate.ControlledByYou
    }

    private fun symmetricLandAndCreatureUntap(group: GroupFilter): Boolean {
        val filter = group.baseFilter
        if (group.scope != Scope.Battlefield || filter.controllerPredicate != null || filter.statePredicates.isNotEmpty()) return false
        val either = filter.cardPredicates.singleOrNull() as? CardPredicate.Or ?: return false
        fun hasType(branch: CardPredicate, type: CardPredicate) =
            branch == type || (branch is CardPredicate.And && type in branch.predicates)
        return either.predicates.size == 2 && either.predicates.any { hasType(it, CardPredicate.IsLand) } &&
            either.predicates.any { hasType(it, CardPredicate.IsCreature) }
    }

    /**
     * Whether [body], run over each permanent of [group], untaps lands of ours and nothing else's —
     * "untap all lands you control". Untapping a group that can hold creatures or an opponent's
     * lands is a combat or tempo play, not mana, and stays unread.
     */
    private fun untapsOurLands(group: GroupFilter, body: Effect): Boolean {
        val filter = group.baseFilter
        if (filter.anyOf.isNotEmpty() || CardPredicate.IsLand !in filter.cardPredicates) return false
        // A global land untap (Llanowar Druid) also refreshes our matching lands.
        if (filter.controllerPredicate != null && filter.controllerPredicate != ControllerPredicate.ControlledByYou) return false
        return EffectWalker.payoffLeaves(body).any { it is TapUntapEffect && !it.tap && it.target == EffectTarget.IterationEntity }
    }

    /**
     * Whether [body] untaps our creatures, either alone or with the rest of our nonland
     * permanents. A symmetric untap (Intruder Alarm's "untap all
     * creatures") helps the opponent's board as much as ours and stays unread.
     */
    private fun untapsOurCreatures(effect: Effect): Boolean {
        val space = (effect as? ForEachEffect)?.space as? IterationSpace.Group ?: return false
        return untapsOurCreatures(space.filter, effect.body)
    }

    /**
     * Whether [body], iterated over [group], hands each visited permanent to a player chosen inside
     * the iteration (a pipeline, bound or context slot, not a named opponent) — Scrambleverse's redistribution.
     * The group must reach past our own side, so opponents' permanents are among those moved; an
     * opponent named outright (Rohgahh of Kher Keep's Kobolds to the chosen opponent) is a giveaway.
     */
    private fun redistributesControl(group: GroupFilter, body: Effect): Boolean {
        if (group.baseFilter.controllerPredicate == ControllerPredicate.ControlledByYou) return false
        return EffectWalker.payoffLeaves(body).any {
            it is GiveControlToTargetPlayerEffect && it.permanent == EffectTarget.IterationEntity &&
                (it.newController is EffectTarget.PipelineTarget || it.newController is EffectTarget.BoundVariable)
        }
    }

    private fun untapsOurCreatures(group: GroupFilter, body: Effect): Boolean {
        val filter = group.baseFilter
        if (filter.anyOf.isNotEmpty() || (CardPredicate.IsCreature !in filter.cardPredicates &&
                filter.cardPredicates != GameObjectFilter.NonlandPermanent.cardPredicates)) return false
        if (filter.controllerPredicate != ControllerPredicate.ControlledByYou) return false
        return EffectWalker.payoffLeaves(body).any { it is TapUntapEffect && !it.tap && it.target == EffectTarget.IterationEntity }
    }

    /**
     * Whether resolving [card] as a spell costs its controller the game, unconditionally — Glorious
     * End's "at the beginning of your next end step, you lose the game". Only a plain sequence and
     * the delayed trigger it schedules are followed: a loss behind a payment or a condition (a Pact's
     * "if you don't [pay], you lose the game") is a price the AI can still choose to pay, and a
     * permanent's own trigger (Phage) is not what the cast does.
     */
    internal fun spellCostsItsControllerTheGame(card: CardDefinition): Boolean =
        card.script.spellEffect?.let(::losesItsControllerTheGame) ?: false

    /** Whether [card]'s spell is "end the turn" and nothing more — Time Stop, Discontinuity. */
    internal fun spellOnlyEndsTheTurn(card: CardDefinition): Boolean =
        card.script.spellEffect == EndTurnOrPhaseEffect()

    private fun losesItsControllerTheGame(effect: Effect): Boolean = when (effect) {
        is CompositeEffect -> effect.effects.any(::losesItsControllerTheGame)
        is CreateDelayedTriggerEffect -> losesItsControllerTheGame(effect.effect)
        is LoseGameEffect -> effect.target == EffectTarget.Controller || effect.target == EffectTarget.PlayerRef(Player.You)
        else -> false
    }

    /**
     * Like Nevermore, a symmetric ban on a chosen name lets us shut off an opposing card.
     * [CastBanWindow] still looks for an opponent-wide ban before rewarding a whole turn of denial.
     */
    internal fun isDisruptiveCastBan(ban: CantCastSpellsEffect): Boolean =
        bansAnOpponent(ban.target) || (ban.target == EffectTarget.PlayerRef(Player.Each) &&
            ban.spellFilter.cardPredicates.any { it is CardPredicate.NameEqualsChosen })

    /**
     * Whether a cast ban on [target] is aimed at an opponent: each opponent, the defending player, or
     * a chosen target player (whom the polarity reader aims at an opponent). "You" and "each player"
     * bind the controller too, which makes the ban a price the card pays rather than what it is for.
     */
    internal fun bansAnOpponent(target: EffectTarget): Boolean = when (target) {
        is EffectTarget.ContextTarget, is EffectTarget.BoundVariable -> true
        is EffectTarget.PlayerRef -> target.player in OPPONENT_PLAYERS
        else -> false
    }

    /**
     * Whether a [LoseGameEffect] aimed at [target] costs an opponent the game: a chosen target
     * player, an opponent, or the player a trigger names ("whenever this creature deals damage to
     * an opponent, that player loses the game"), or the controller of the permanent a trigger
     * names ("whenever enchanted land becomes tapped, its controller loses 2 life", Contaminated
     * Ground). Its controller losing is a price, not a win.
     */
    private fun losesAnOpponent(target: EffectTarget): Boolean = when (target) {
        is EffectTarget.ContextTarget, is EffectTarget.BoundVariable, EffectTarget.ControllerOfTriggeringEntity -> true
        // "Each other player loses X life" (Bond of Agony): everyone but us, so every opponent.
        is EffectTarget.PlayerRef -> target.player in OPPONENT_PLAYERS || target.player == Player.EachOtherPlayer ||
            target.player == Player.TriggeringPlayer || target.player == Player.TargetedByLinkedAbility
        else -> false
    }

    /**
     * Whether the life of [effect] goes to the player the card acts against: the controller of what a
     * removal spell answers (Condemn), or the player its linked ability drained — "when this creature
     * leaves the battlefield, that player gains 6 life" (Laquatus's Champion) gives back what its
     * enters ability took. Either way it is the card's price, never a gain of ours.
     */
    internal fun compensatesAnotherPlayer(effect: GainLifeEffect): Boolean =
        effect.target == EffectTarget.TargetController || effect.target == EffectTarget.PlayerRef(Player.TargetedByLinkedAbility)

    /**
     * Whether [ability], granted to a creature, only reshapes that creature's own stats for a
     * fight — "{0}: Switch this creature's power and toughness until end of turn" (Wandering
     * Fumarole), "{R}: This creature gets +1/+0 until end of turn": every step it takes is a P/T
     * change on its holder, so it is spent in this turn's combat or not at all. Public for
     * [ExpiringGrantWindow], which reads the same grant's timing.
     */
    /**
     * "{2}{U}: Untap this creature" (Vigilant Drake, Galvanic Alchemist's soulbond grant): an
     * ability whose whole effect untaps its own holder, paid for without tapping it, lets the
     * creature attack and still block — vigilance bought with mana, a combat enhancement.
     */
    internal fun untapsItself(ability: ActivatedAbility): Boolean {
        if (ability.isManaAbility || tapsOrUntapsItself(ability.cost)) return false
        val leaves = EffectWalker.leaves(ability.effect)
        return leaves.isNotEmpty() && leaves.all { it is TapUntapEffect && !it.tap && it.target == EffectTarget.Self }
    }

    fun grantsOwnFightTrick(ability: ActivatedAbility): Boolean {
        if (ability.isManaAbility) return false
        val leaves = EffectWalker.leaves(ability.effect)
        return leaves.isNotEmpty() && leaves.all {
            (it is SwitchPowerToughnessEffect && it.target == EffectTarget.Self) ||
                (it is ModifyStatsEffect && it.target == EffectTarget.Self &&
                    it.duration == Duration.EndOfTurn && raises(it.powerModifier))
        }
    }

    /**
     * Whether [replacement] is a floating battlefield-entry exile — "if a creature would enter
     * [and it wasn't cast], exile it instead" (Containment Priest's shape, granted by Mistcaller and
     * Hallowed Moonlight): a creature reanimated, flickered or made as a token goes to exile instead.
     * Not one scoped to our own creatures, nor an ability the moving object itself gained
     * (`selfOnly`), which answer nothing of the opponent's.
     */
    internal fun exilesEnteringCreatures(replacement: ReplacementEffect): Boolean {
        if (replacement !is RedirectZoneChange || replacement.selfOnly || replacement.newDestination != Zone.EXILE) return false
        val event = replacement.appliesTo as? EventPattern.ZoneChangeEvent ?: return false
        if (event.to != Zone.BATTLEFIELD) return false
        val filter = event.filter
        val ownOnly = filter.controllerPredicate == ControllerPredicate.ControlledByYou ||
            filter.controllerPredicate == ControllerPredicate.OwnedByYou
        return !ownOnly && com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsCreature in filter.cardPredicates
    }

    /**
     * Whether [ability] makes the owner of each card of an opponent's put into a graveyard lose
     * life — "whenever a card is put into an opponent's graveyard from anywhere this turn, that
     * player loses 1 life" (Duskmantle Guildmage). The trigger's filter limits it to cards an
     * opponent owns, so [Player.OwnerOfTriggeringEntity] is always an opponent.
     */
    internal fun drainsOwnerOfOpponentsCards(ability: TriggeredAbility): Boolean {
        val event = ability.trigger as? EventPattern.ZoneChangeEvent ?: return false
        if (event.to != Zone.GRAVEYARD || event.filter.controllerPredicate != ControllerPredicate.OwnedByOpponent) return false
        return readingLeaves(ability.effect).any {
            it is LoseLifeEffect &&
                ((it.target as? EffectTarget.PlayerRef)?.player as? Player.OwnerOf)?.entity == EffectTarget.TriggeringEntity
        }
    }

    /**
     * Whether [ability] makes our opponents lose life each time we gain it — "whenever you gain life
     * this turn, each opponent loses that much life" (Vizkopa Guildmage). Spent by any life we gain
     * while it lasts: lifelink in a fight, a lifegain spell or trigger.
     */
    internal fun drainsOpponentsOnOwnLifeGain(ability: TriggeredAbility): Boolean {
        val event = ability.trigger as? EventPattern.LifeGainEvent ?: return false
        if (event.player != Player.You) return false
        return readingLeaves(ability.effect).any {
            it is LoseLifeEffect && it.target == EffectTarget.PlayerRef(Player.EachOpponent)
        }
    }

    private val ownCreatureEntry = EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Creature.youControl(), to = Zone.BATTLEFIELD)

    /** Standing bonus for every future creature. A tribal filter or a payment-dependent count needs its own fuel. */
    internal fun growsAllEntrants(replacement: ReplacementEffect): Boolean {
        if (replacement !is EntersWithCounters && replacement !is EntersWithDynamicCounters) return false
        if (replacement.appliesTo != ownCreatureEntry || Zone.BATTLEFIELD !in replacement.activeZones) return false
        return when (replacement) {
            is EntersWithCounters -> replacement.condition == null && countersOwnEnteringCreatures(replacement)
            is EntersWithDynamicCounters -> replacement.otherOnly &&
                replacement.counterType == CounterType.PLUS_ONE_PLUS_ONE && when (val amount = replacement.count) {
                    is DynamicAmount.Fixed -> amount.amount > 0
                    is DynamicAmount.EntityProperty -> amount.entity == EffectTarget.GrantingSource &&
                        (amount.numericProperty == EntityNumericProperty.Power || amount.numericProperty == EntityNumericProperty.Toughness)
                    else -> false
                }
            else -> false
        }
    }

    /**
     * Whether [replacement] puts +1/+1 counters on every creature of ours that enters — "each
     * creature you control enters with an additional +1/+1 counter on it" (Zameck Guildmage's
     * grant for the turn). A self-only one is a card's own entry, not a grant over what follows.
     */
    internal fun countersOwnEnteringCreatures(replacement: ReplacementEffect): Boolean {
        if (replacement !is EntersWithCounters || replacement.selfOnly || replacement.count <= 0) return false
        if (replacement.placedBy != Player.You || replacement.counterType != CounterType.PLUS_ONE_PLUS_ONE) return false
        val event = replacement.appliesTo as? EventPattern.ZoneChangeEvent ?: return false
        if (event.to != Zone.BATTLEFIELD) return false
        return event.filter.controllerPredicate == ControllerPredicate.ControlledByYou &&
            com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsCreature in event.filter.cardPredicates
    }

    /**
     * Whether [ability], bound to the creature holding it, fires when that creature deals damage of
     * any kind to an opponent or a player ("whenever this creature deals damage to an opponent").
     */
    private fun hitsAnOpponent(ability: TriggeredAbility): Boolean {
        if (ability.binding != TriggerBinding.SELF) return false
        val pattern = ability.trigger as? EventPattern.DealsDamageEvent ?: return false
        return pattern.recipient == com.wingedsheep.sdk.scripting.events.Recipient.Opponent ||
            pattern.recipient == com.wingedsheep.sdk.scripting.events.Recipient.AnyPlayer ||
            pattern.recipient == com.wingedsheep.sdk.scripting.events.Recipient.AnotherPlayer
    }

    /**
     * Whether [ability] is a trigger of the permanent itself leaving the battlefield that gets that
     * same card back — "when this creature dies, return it to the battlefield" (Feign Death) or
     * "… to its owner's hand" (Verdant Rebirth, Ashnod's Intervention). Either way the removal
     * aimed at it costs its controller nothing but tempo.
     */
    internal fun returnsItselfWhenItLeaves(ability: TriggeredAbility): Boolean {
        if (ability.binding != TriggerBinding.SELF) return false
        val pattern = ability.trigger as? EventPattern.ZoneChangeEvent ?: return false
        if (pattern.from != Zone.BATTLEFIELD) return false
        return EffectWalker.payoffLeaves(ability.effect).any {
            it is MoveToZoneEffect && it.target == EffectTarget.Self &&
                (it.destination == Zone.BATTLEFIELD || it.destination == Zone.HAND)
        }
    }

    /** Rewards given to every opponent of the creature that carries this death trigger. */
    internal fun deathRewardsOpponents(ability: TriggeredAbility): List<Effect> {
        if (!firesWhenItDies(ability)) return emptyList()
        val loop = EffectWalker.payoffLeaves(ability.effect).singleOrNull() as? ForEachEffect ?: return emptyList()
        if ((loop.space as? IterationSpace.Players)?.players != Player.EachOpponent) return emptyList()
        return EffectWalker.payoffLeaves(loop.body).takeIf { rewards ->
            rewards.all {
                (it is DrawCardsEffect && it.target == EffectTarget.Controller) ||
                    (it is GainLifeEffect && it.target == EffectTarget.Controller)
            }
        }.orEmpty()
    }

    /** Whether [ability] is a "when this creature dies, …" trigger on the permanent holding it. */
    internal fun firesWhenItDies(ability: TriggeredAbility): Boolean {
        if (ability.binding != TriggerBinding.SELF) return false
        val pattern = ability.trigger as? EventPattern.ZoneChangeEvent ?: return false
        return pattern.from == Zone.BATTLEFIELD && pattern.to == Zone.GRAVEYARD
    }

    /**
     * What an iteration over opponents' *own* gains reads as: nothing. "Each opponent may search
     * their library for a basic land card and put it onto the battlefield" (Old-Growth Dryads),
     * "each opponent draws a card" — the body's `you` is the opponent being visited, so a tutor,
     * ramp, draw or token it makes is theirs: a drawback of the card, never its point. What it
     * takes from them (a discard, a sacrifice, life) stays read.
     */
    private val OPPONENT_GIFTS: Set<IntentTag> = setOf(
        IntentTag.DRAW, IntentTag.IMPULSE, IntentTag.TUTOR, IntentTag.CARD_SELECTION, IntentTag.RAMP, IntentTag.LIFEGAIN,
        IntentTag.TOKEN_MAKER, IntentTag.RECURSION, IntentTag.PROTECTION, IntentTag.PUMP, IntentTag.ANTHEM,
    )

    /** Each other player may put a card into play. The simultaneous move is a cost to us,
     * just like a gift inside a player loop. Do not credit our side with a free permanent. */
    internal fun givesOthersFreeEntry(root: Effect): Boolean {
        val leaves = EffectWalker.payoffLeaves(root)
        if (leaves.size != 2) return false
        val loop = leaves.first() as? ForEachEffect ?: return false
        val players = (loop.space as? IterationSpace.Players)?.players ?: return false
        if (includesYou(players)) return false
        val move = leaves.last() as? MoveCollectionEffect ?: return false
        if (!move.underOwnersControl || (move.destination as? CardDestination.ToZone)?.zone != Zone.BATTLEFIELD) return false
        val choices = closedCollections(readingLeaves(loop.body)) {
            it is CardSource.FromZone && it.player == Player.You && it.zone in setOf(Zone.HAND, Zone.GRAVEYARD)
        }
        return loop.collectCollections.any { (each, all) -> each in choices && all == move.from }
    }

    /**
     * Whether [effect] iterates over opponents only and everything its body does is a gain for the
     * opponent visited — [OPPONENT_GIFTS] — so the whole node is a drawback to its controller
     * (Old-Growth Dryads). [com.wingedsheep.ai.engine.LimitedCardRater] prices it as one.
     */
    internal fun giftsOnlyToOpponents(effect: ForEachEffect): Boolean {
        val space = effect.space as? IterationSpace.Players ?: return false
        return !includesYou(space.players) && bodyOnlyGifts(effect)
    }

    /**
     * The same gain handed to our teammates (Imperial Mask's copies): no drawback, and no payoff of
     * ours either. Outside team play the loop visits nobody.
     */
    internal fun giftsOnlyToTeammates(effect: ForEachEffect): Boolean =
        (effect.space as? IterationSpace.Players)?.players == Player.EachTeammate && bodyOnlyGifts(effect)

    /** Whether all the body of [effect] does is a gain for the player visited, none of it ours by name. */
    private fun bodyOnlyGifts(effect: ForEachEffect): Boolean {
        if (readingLeaves(effect.body).any(::giftsTheSourceController)) return false
        val inner = effectTags(effect.body)
        return inner.isNotEmpty() && inner.all { it in OPPONENT_GIFTS }
    }

    /** Whether [players] is us and our opponents alike, in whatever order. */
    internal fun reachesEveryPlayer(players: Player): Boolean = players in SYMMETRIC_PLAYERS

    /** Whether a loop over [players] hands what its body's `you` gains to the ability's controller. */
    internal fun runsForYou(players: Player): Boolean = includesYou(players) && players != Player.EachTeammate

    /**
     * The tags of a body that never visits us: the visited player's gains dropped, ours by name kept.
     * When they are opponents, the life one loses by its own `you` is read as the clock it is.
     */
    private fun otherPlayersIterationTags(body: Effect, players: Player, inner: Set<IntentTag>): Set<IntentTag> =
        (inner - OPPONENT_GIFTS) + readingLeaves(body).filter(::giftsTheSourceController).flatMap { tagsOf(it) } +
            (if (includesYou(players)) emptySet() else visitedOpponentLossTags(body)) +
            // An emblem pumping each creature attacking the visited opponent pumps *our* attackers
            // (Garruk, Apex Predator's −8): the pump is ours, not a gift to them.
            (if (visitedPlayerArmsTheirAttackers(body)) setOf(IntentTag.PUMP) else emptySet())

    /**
     * Life the opponent visited loses by its own `you`. Inside an iteration over players `you` is
     * rebound to the player visited, so "lose life" aimed at the controller is theirs to lose — and
     * an emblem or rest-of-game trigger created there is theirs too: "target opponent gets an emblem
     * with 'Whenever a player draws a card, you lose 2 life'" (Ob Nixilis Reignited's −8) drains
     * that opponent on every draw. [TargetPolarityAnalyzer] reads the same loss as harm to a
     * targeted visited player.
     */
    private fun visitedOpponentLossTags(body: Effect): Set<IntentTag> =
        if (visitedPlayerLosesLife(body)) setOf(IntentTag.DAMAGE_TO_PLAYERS) else emptySet()

    /**
     * "Each player sacrifices a creature" (Season of Loss), "each opponent … sacrifices a creature"
     * (Momentum Breaker): inside an iteration over players a sacrifice aimed at `you` is the visited
     * player's, so a loop that visits an opponent is an edict — [IntentTag.REMOVAL] — which
     * [sacrificesOwnPermanents] leaves untagged on the leaf.
     */
    private fun visitedPlayerSacrificeTags(body: Effect, players: Player): Set<IntentTag> =
        if (players != Player.You && players != Player.EachTeammate &&
            readingLeaves(body).any { it is ForceSacrificeEffect && sacrificesOwnPermanents(it) }) {
            setOf(IntentTag.REMOVAL)
        } else emptySet()

    /** The source controller can make the visited player lose life or sacrifice their own permanents. */
    internal fun visitedPlayerLosesLifeOrPermanents(body: Effect): Boolean {
        val offer = EffectWalker.leaves(body).singleOrNull() as? GatedEffect ?: return false
        if (offer.gate !is Gate.MayDecide || offer.decisionMaker != EffectTarget.PlayerRef(Player.ControllerOfSource) ||
            !visitedPlayerLosesLife(offer.then)
        ) return false
        val alternative = EffectWalker.leaves(offer.otherwise ?: return false)
        val permanents = closedCollections(alternative) {
            it is CardSource.BattlefieldMatching && it.player == Player.You
        }
        return alternative.any { it is MoveCollectionEffect && it.moveType == MoveType.Sacrifice && it.from in permanents }
    }

    /** Whether the player an iteration over players visits loses life in [body] by its own `you`. */
    internal fun visitedPlayerLosesLife(body: Effect): Boolean =
        readingLeaves(body)
            .flatMap { leaf -> if (leaf is CreateGlobalTriggeredAbilityEffect) readingLeaves(leaf.ability.effect) else listOf(leaf) }
            .any { it is LoseLifeEffect && (it.target == EffectTarget.Controller || it.target == EffectTarget.PlayerRef(Player.You)) }

    /**
     * Whether [body] hands the player an iteration over players visits a rest-of-game trigger that
     * pumps each creature attacking them — "target opponent gets an emblem with 'Whenever a creature
     * attacks you, it gets +5/+5 and gains trample until end of turn'" (Garruk, Apex Predator's −8).
     * Inside the iteration the trigger's `you` is that player, so every attack on them hits harder:
     * harm to the visited player, as [visitedPlayerLosesLife] is.
     */
    internal fun visitedPlayerArmsTheirAttackers(body: Effect): Boolean =
        readingLeaves(body).filterIsInstance<CreateGlobalTriggeredAbilityEffect>().any { grant ->
            val attack = grant.ability.trigger as? EventPattern.AttackEvent ?: return@any false
            val attacksThem = attack.filter?.statePredicates.orEmpty()
                .any { it == StatePredicate.IsAttackingPlayer(EffectTarget.Controller) }
            attacksThem && readingLeaves(grant.ability.effect).any {
                it is ModifyStatsEffect && it.target == EffectTarget.TriggeringEntity
            }
        }

    /**
     * Whether [leaf] names the source's controller as the one who gains — "for each opponent,
     * create a 1/1 token" under `ControllerOfSource` (Adeline, Resplendent Cathar), "you draw a
     * card" for each opponent who didn't discard (Garruk, Veiled Butcher). Inside an iteration
     * over players `you` is rebound to the player visited, so only this spelling reaches us.
     */
    internal fun giftsTheSourceController(leaf: Effect): Boolean {
        val recipient = when (leaf) {
            is DrawCardsEffect -> leaf.target
            is GainLifeEffect -> leaf.target
            is CreateTokenEffect -> leaf.controller
            is CreatePredefinedTokenEffect -> leaf.controller
            is CreateTokenCopyOfTargetEffect -> leaf.controller
            else -> null
        }
        return recipient == EffectTarget.PlayerRef(Player.ControllerOfSource)
    }

    /**
     * Counters put on [target]: +1/+1 is a [IntentTag.PUMP] that never wears off, -1/-1 on someone
     * else's creature is removal by another name, and a keyword counter reads as the keyword does.
     *
     * A counter on the card's own source or on a player is left untagged, as the audit leaves it:
     * a creature growing itself has no target to choose and no window to time, and tagging a
     * self-grown flash creature [IntentTag.PUMP] would make [AmbushWindow] stop holding it.
     */
    private fun counterTags(type: CounterType, target: EffectTarget): Set<IntentTag> {
        if (type == CounterType.MAGNET && hitsAnotherPermanent(target)) return setOf(IntentTag.COMBAT_ENHANCEMENT)
        if (type == CounterType.WIND && target == EffectTarget.TriggeringEntity) return setOf(IntentTag.UNTAP_LOCK)
        if (type == CounterType.MUSIC && hitsAnotherPermanent(target)) return setOf(IntentTag.UPKEEP_TAX)
        // "Target player gets a poison counter" (Hand of the Praetors), "its controller gets a
        // poison counter" (Relic Putrescence's tap trigger): ten of them lose the game, so each one
        // is the same clock on an opponent as face damage. One on its own controller is a price.
        if (type == CounterType.POISON) {
            return if (losesAnOpponent(target)) setOf(IntentTag.DAMAGE_TO_PLAYERS) else emptySet()
        }
        if (!hitsAnotherPermanent(target)) return emptySet()
        type.ptDelta?.let { (power, toughness) ->
            return when {
                toughness < 0 && power <= 0 -> removalTags(target)
                power >= 0 && toughness >= 0 && (power > 0 || toughness > 0) -> setOf(IntentTag.PUMP)
                else -> emptySet()
            }
        }
        if (type == CounterType.SHIELD) return setOf(IntentTag.PROTECTION)
        // Level counters on another permanent (Venerated Teacher's "two level counters on each
        // creature you control with level up") climb a leveler's striations: a lasting growth.
        if (type == CounterType.LEVEL) return setOf(IntentTag.PUMP)
        // A marker whose only meaning is "this one gets destroyed" picks the victim of the card's
        // removal: marking it is the targeting half of that removal.
        if (type in MARKED_FOR_REMOVAL_COUNTERS) return setOf(IntentTag.REMOVAL)
        return keywordTags(type.name)
    }

    /**
     * What a predefined Aura token does to the object it is created attached to: what the same
     * Aura cast onto that object would ([staticTags] over its statics). A Cursed Role's base 1/1
     * shuts the creature off ([IntentTag.NEUTRALIZE]); every other Role is a lasting
     * [IntentTag.PUMP] (+1/+1 with trample, ward {1}, an attack scry or a drain when it leaves,
     * or Young Hero's +1/+1 counter on each attack); a Settlement hands its land a mana ability
     * ([IntentTag.RAMP], as a granted one reads). A Mask grants umbra armor ([IntentTag.PROTECTION]).
     *
     * Named by token rather than read off its definition: this fold is memoized by card name with
     * no token registry, where [TargetPolarityAnalyzer] reads the Role through a [CardLookup]. The
     * tokens are a fixed family with rules-defined text, like Treasure's;
     * `AuraTokenReadingAiTest` holds this table to their definitions' own polarity, so an Aura
     * token added later without a line here fails there instead of reading as nothing.
     *
     * A token attached to the source itself is untagged, like a counter on it ([counterTags]):
     * Faunsbane Troll's Monster Role is self-growth with no target to choose, Cursed Courtier's
     * Cursed Role its drawback.
     */
    private fun auraTokenTags(effect: CreateAuraTokenEffect): Set<IntentTag> {
        if (!hitsAnotherPermanent(effect.target)) return emptySet()
        return when (effect.tokenName) {
            CURSED_ROLE -> setOf(IntentTag.NEUTRALIZE)
            "Monster Role", "Royal Role", "Sorcerer Role", "Virtuous Role", "Wicked Role", "Young Hero Role" -> setOf(IntentTag.PUMP)
            "Mark of the Rani" -> setOf(IntentTag.FORCED_ATTACK)
            "Contract" -> setOf(IntentTag.DAMAGE_TO_PLAYERS)
            "Selenia's Curse" -> setOf(IntentTag.DAMAGE_AMPLIFIER)
            // The attached creature's death pays the Aura controller a Treasure.
            "Smoke Blessing" -> setOf(IntentTag.TOKEN_MAKER, IntentTag.RAMP)
            "Settlement" -> setOf(IntentTag.RAMP)
            "Mask" -> setOf(IntentTag.PROTECTION) // Umbra armor saves the enchanted permanent.
            else -> emptySet()
        }
    }

    private const val CURSED_ROLE = "Cursed Role"

    /**
     * A Cursed Role put on a creature only our side can fill (Spiteful Hexmage's "target creature
     * you control"): the card's price, no answer — the Aura-token twin of [harmsOwnTarget].
     */
    internal fun auraTokenHarmsOwnTarget(effect: CreateAuraTokenEffect, requirements: List<TargetRequirement>): Boolean =
        effect.tokenName == CURSED_ROLE && TargetPolarityAnalyzer.targetsOwnSide(effect.target, requirements)

    /** Taking a P/T-lowering counter off another permanent gives its stats back: a pump. */
    private fun removedCounterTags(type: CounterType, target: EffectTarget): Set<IntentTag> {
        if (!hitsAnotherPermanent(target)) return emptySet()
        // "Remove up to four charge counters from target noncreature artifact" (Gremlin Mine): a
        // charge counter is the fuel its holder's own abilities spend (a Trigon's, a Ratchet Bomb's
        // count), so draining it shuts that one permanent down without removing it — detain's
        // payoff, which [tagsOf] reads as [IntentTag.TAPPER] too. The polarity reader aims it at
        // an opponent's artifact (the opposite of a charge counter's BENEFICIAL).
        if (type == CounterType.CHARGE) return setOf(IntentTag.TAPPER)
        val (power, toughness) = type.ptDelta ?: return emptySet()
        return when {
            power <= 0 && toughness <= 0 && (power < 0 || toughness < 0) -> setOf(IntentTag.PUMP)
            // Taking a +1/+1 counter off another creature (Bloodcrazed Hoplite) shrinks it for good —
            // the mirror of putting a -1/-1 counter on it, which [counterTags] reads as removal.
            toughness > 0 && power >= 0 -> removalTags(target)
            else -> emptySet()
        }
    }

    /**
     * Counter kinds with no rule of their own that the cards placing them destroy their holders by
     * (Tetzimoc, Primal Death's prey counters, Corrosion's rust counters). Harmful to their holder; placing one is removal.
     */
    val MARKED_FOR_REMOVAL_COUNTERS: Set<CounterType> = setOf(
        CounterType.PREY, CounterType.RUST, CounterType.FUSE, CounterType.MINE
    )

    // "That player reveals … until …, then puts them into their graveyard" off a combat-damage
    // trigger (Mirko Vosk, Mind Drinker): the player the trigger names is the one hit, as
    // [isAnotherPlayersHand] reads the discard twin. Off an attack trigger the defending player is
    // always an opponent (Trepanation Blade's "defending player reveals … until a land").
    private fun canMillOpponent(player: Player): Boolean = when (player) {
        Player.Each, Player.EachOpponent, Player.TargetOpponent, Player.TargetPlayer, Player.TriggeringPlayer, Player.DefendingPlayer,
        // A curse's "that player mills" (Curse of the Bloody Tome): its enchant slot reads HARMFUL, so
        // the AI casts it on an opponent.
        Player.EnchantedPlayer,
        Player.EachTargetedPlayer, is Player.ContextPlayer, is Player.BoundVariable -> true
        else -> false
    }

    /**
     * A base P/T change to fixed values of 1 or less, or to no power and at most 2 toughness — see
     * [IntentTag.NEUTRALIZE]; the polarity reader's `baseStatsPolarity` draws the same line.
     */
    private fun setsSmallBase(effect: SetBaseStatsEffect): Boolean {
        val set = listOfNotNull(effect.power, effect.toughness)
        val small = set.isNotEmpty() && set.all { amount -> fixed(amount)?.let { it <= 1 } == true }
        val toothless = effect.power?.let(::fixed) == 0 && effect.toughness?.let(::fixed)?.let { it <= 2 } == true
        return small || toothless
    }

    /** Whether [target] is bound to a "target opponent" requirement. */
    private fun namesAnOpponentSlot(target: EffectTarget, requirements: List<TargetRequirement>): Boolean =
        slotOf(target, requirements) is TargetOpponent

    /**
     * Whether damage aimed at [target] lands on a player — a named one ("each opponent", "that
     * player", "you") or a slot only a player fills ("target player", "target opponent"). Damage
     * to a player is a clock, not an answer to a permanent; the rater prices it so too.
     */
    fun damagesAPlayer(target: EffectTarget, requirements: List<TargetRequirement>): Boolean =
        namesAPlayer(target) || slotOf(target, requirements).let { it is TargetPlayer || it is TargetOpponent }

    /** Whether [target] is "you", the ability's own controller: damage there is a price to rate, not a clock. */
    fun hurtsItsController(target: EffectTarget): Boolean =
        target == EffectTarget.Controller || target == EffectTarget.PlayerRef(Player.You)

    private fun namesAPlayer(target: EffectTarget): Boolean = when (target) {
        is EffectTarget.PlayerRef, is EffectTarget.ControllerOfPipelineTarget, EffectTarget.Controller, EffectTarget.TargetController,
        EffectTarget.ControllerOfTriggeringEntity, EffectTarget.ControllerOfDamageSource,
        is EffectTarget.LastDamageSourceController -> true
        // "… to the player or planeswalker it's attacking" (Hellrider, Mage Slayer): the defender an
        // attacker was declared against — a clock on the opponent, never an answer to a creature.
        is EffectTarget.AttackedBy -> true
        else -> false
    }

    /** See the `CantAttackEffect` case of [readingLeaves]: the benched permanent is ours. */
    private fun benchesOwnPermanent(target: EffectTarget, requirements: List<TargetRequirement>, payoff: List<Effect>): Boolean =
        target is EffectTarget.PipelineTarget ||
            TargetPolarityAnalyzer.targetsOwnSide(target, requirements) ||
            payoff.any { it is GainControlEffect && it.target == target }

    /** Whether only an Aura can fill [requirement] ("target Aura you control"). */
    private fun namesOnlyAuras(requirement: TargetRequirement): Boolean {
        val filter = ((requirement as? TargetOther)?.baseRequirement ?: requirement) as? TargetObject ?: return false
        if (filter.filter.alternatives.isNotEmpty()) return false
        return filter.filter.baseFilter.cardPredicates.any { it is CardPredicate.HasSubtype && it.subtype == Subtype.AURA }
    }

    /** The requirement [target] is bound to, or null when it names no declared slot. */
    private fun slotOf(target: EffectTarget, requirements: List<TargetRequirement>): TargetRequirement? = when (target) {
        is EffectTarget.BoundVariable -> requirements.firstOrNull { it.id == target.name.substringBefore('[') }
        is EffectTarget.ContextTarget -> requirements.getOrNull(target.index)
        else -> null
    }

    /**
     * What a next-spell rider does for the spell it rides: "can't be countered" protects it, entry
     * counters or an entry keyword grow the creature, a trigger is read as its effect, the commander
     * scry as card selection.
     */
    private fun nextSpellRiderTags(rider: ManaSpellRider): Set<IntentTag> = when (rider) {
        is ManaSpellRider.MakesSpellUncounterable -> setOf(IntentTag.PROTECTION)
        is ManaSpellRider.EntersWithCountersWhenSpent ->
            if (rider.counterType == CounterType.PLUS_ONE_PLUS_ONE) setOf(IntentTag.PUMP) else emptySet()
        is ManaSpellRider.GrantsKeywordWhenSpent -> setOf(IntentTag.PUMP)
        is ManaSpellRider.TriggersWhenSpent -> EffectWalker.leaves(rider.effect).flatMapTo(mutableSetOf()) { tagsOf(it) }
        is ManaSpellRider.ScryOnSharedTypeWithCommander -> setOf(IntentTag.CARD_SELECTION)
    }

    /**
     * Whether [effect] sets its controller's own life total to a fixed number above the starting 20
     * (Providence's 26), or back up to their own starting life total (Resolute Archangel, Oketra's
     * Last Mercy, Long Rest: "your life total becomes your starting life total") — the gain
     * [leafTagsOf] reads it as. The reset is cast or triggered when behind, where it restores the
     * life lost; a format's starting total (40 in Commander) is the game's, never a hard-coded 20.
     *
     * So does one set to the size of its own library (Invincible Hymn). Any other dynamic total is left unread: "your life total becomes the number of permanents you
     * control" (Touch of the Eternal) is a heavy loss while the board is small and a stabiliser
     * only once the board outnumbers the life left — a gain or a loss by the position, which the
     * evaluator prices when the set resolves. Calling it life gain would draft it into lifegain
     * decks and hold it as a lifegain card.
     */
    private fun setsOwnLifeAboveStart(effect: SetLifeTotalEffect): Boolean {
        val ours = effect.target == EffectTarget.Controller || effect.target == EffectTarget.PlayerRef(Player.You)
        return ours && when (val amount = effect.amount) {
            is DynamicAmount.Fixed -> amount.amount > STARTING_LIFE
            is DynamicAmount.StartingDeckSize -> amount.player == Player.You
            is DynamicAmount.StartingLifeTotal -> amount.player == Player.You
            // "Your life total becomes the number of cards in your library" (Invincible Hymn): the
            // library is the deck less what was drawn, so it stays at or above the starting total for
            // most of a game — the stabiliser cast when behind, not a board-dependent swing.
            is DynamicAmount.AggregateZone -> amount == DynamicAmount.AggregateZone(Player.You, Zone.LIBRARY)
            else -> false
        }
    }

    /**
     * Whether an extra turn aimed at [target] goes to its controller. A player slot is theirs to aim
     * (Time Warp's "target player"), and one only an opponent can fill was dropped in [readingLeaves].
     */
    private fun takesTheTurnOurselves(target: EffectTarget): Boolean =
        target == EffectTarget.Controller || target == EffectTarget.PlayerRef(Player.You) ||
            target is EffectTarget.ContextTarget || target is EffectTarget.BoundVariable

    /** Spot removal or a wrath, depending on whether the effect names a group. */
    /**
     * "Sacrifice it" aimed at the permanent this card is attached to — Thirsting Axe's equipped
     * creature, Breath of Fury's enchanted creature, Stitcher's Graft's host as it becomes unattached.
     * Its controller sacrifices it, and a player can sacrifice only their own permanents (an
     * opponent's host is left alone), so it is the card's drawback or its price, never an answer.
     * [com.wingedsheep.ai.audit.AiReadingAudit] reads the same leaf as needing no intent.
     */
    fun sacrificesOwnAttachedHost(effect: SacrificeTargetEffect): Boolean =
        !effect.sacrificedByItsController &&
            // "Whenever equipped creature deals combat damage, … sacrifice it" names the damage's source.
            (effect.target in ATTACHED_HOSTS || effect.target == EffectTarget.DamageSource)

    /**
     * The suffer of a tax on the permanent this card is attached to — "at the beginning of the
     * upkeep of enchanted permanent's controller, that player sacrifices it unless they pay {X}"
     * (Soul Tithe), "destroy that land unless that player pays {1} or 1 life" (Erosion) — or null.
     *
     * [leaf] is an unless-clause another player answers: a [PayOrSufferEffect], or a decided
     * [GatedEffect] with one branch empty, whose other branch only destroys, exiles or sacrifices the
     * attached host. A one-shot tax ("counter it unless its controller pays {1}") can be bought out
     * once and stays unread ([punisherBranchLeaves]); this one recurs every turn the Aura stays, so
     * the host's controller either pays it forever or loses the permanent — soft removal, read as
     * its suffer. Paid by our own controller it is an upkeep cost, not this.
     */
    fun hostTaxSuffer(leaf: Effect): Effect? {
        fun ours(player: EffectTarget?) =
            player == null || player == EffectTarget.Controller || player == EffectTarget.PlayerRef(Player.You)
        val suffer = when (leaf) {
            is PayOrSufferEffect -> leaf.suffer.takeUnless { ours(leaf.player) }
            is GatedEffect -> {
                val otherwise = leaf.otherwise
                when {
                    ours(leaf.decisionMaker) || otherwise == null -> null
                    EffectWalker.payoffLeaves(leaf.then).isEmpty() -> otherwise
                    EffectWalker.payoffLeaves(otherwise).isEmpty() -> leaf.then
                    else -> null
                }
            }
            else -> null
        } ?: return null
        val leaves = EffectWalker.payoffLeaves(suffer)
        return suffer.takeIf { leaves.isNotEmpty() && leaves.all(::removesAttachedHost) }
    }

    /** "Destroy / exile / sacrifice enchanted permanent" — the attached host leaving the battlefield for good. */
    private fun removesAttachedHost(leaf: Effect): Boolean = when (leaf) {
        is SacrificeTargetEffect -> leaf.target in ATTACHED_HOSTS && leaf.sacrificedByItsController
        is MoveToZoneEffect -> leaf.target in ATTACHED_HOSTS &&
            (leaf.destination == Zone.GRAVEYARD || leaf.destination == Zone.EXILE)
        else -> false
    }

    private val ATTACHED_HOSTS: Set<EffectTarget> = setOf(
        EffectTarget.EquippedCreature,
        EffectTarget.EnchantedCreature,
        EffectTarget.EnchantedPermanent,
        EffectTarget.AttachedToTriggeringPermanent,
    )

    private fun removalTags(target: EffectTarget): Set<IntentTag> =
        if (targetsAGroup(target)) setOf(IntentTag.REMOVAL, IntentTag.SWEEPER)
        else setOf(IntentTag.REMOVAL)

    private fun targetsAGroup(target: EffectTarget): Boolean = target is EffectTarget.GroupRef

    /** Whether a granted ability's payoff puts a growing stat counter (+1/+1, +1/+0 …) on its holder. */
    internal fun growsItsHolder(effect: Effect): Boolean = EffectWalker.payoffLeaves(effect).any { leaf ->
        val (type, target) = when (leaf) {
            is AddCountersEffect -> leaf.counterType to leaf.target
            is AddDynamicCountersEffect -> leaf.counterType to leaf.target
            is AddCountersWithLimitEffect -> leaf.counterType to leaf.target
            else -> return@any false
        }
        val delta = type.ptDelta ?: return@any false
        target == EffectTarget.Self && delta.first >= 0 && delta.second >= 0 && (delta.first > 0 || delta.second > 0)
    }

    /**
     * Whether an effect aimed at [target] lands on a permanent that is not the card itself — the
     * precondition for calling anything "removal".
     *
     * Two exclusions. A **player** target is a clock, not an answer. And **[EffectTarget.Self]** is
     * the card sacrificing or exiling itself — so "put this into your graveyard" is a sacrifice
     * clause, not removal, while Wrath of God's per-creature "destroy it"
     * ([EffectTarget.IterationEntity]) is.
     */
    private fun hitsAnotherPermanent(target: EffectTarget): Boolean = when (target) {
        // "… deals 2 damage to enchanted artifact's controller" (Gremlin Infestation): a player.
        is EffectTarget.PlayerRef, is EffectTarget.ControllerOfPipelineTarget, EffectTarget.Controller, EffectTarget.TargetController,
        EffectTarget.ControllerOfTriggeringEntity, EffectTarget.ControllerOfDamageSource,
        is EffectTarget.LastDamageSourceController, EffectTarget.Self -> false
        else -> true
    }

    /** The keyword a grant's string names: the bare name, or the counted `<KEYWORD>_<n>` form ("has absorb 1"). */
    internal fun grantedKeyword(name: String): Keyword? {
        val upper = name.uppercase()
        val bare = upper.substringBeforeLast('_').takeIf { upper.substringAfterLast('_', "").toIntOrNull() != null }
        return Keyword.entries.firstOrNull { it.name == upper || it.name == bare }
    }

    private fun keywordTags(keyword: String): Set<IntentTag> {
        // A keyword string also carries an [AbilityFlag]'s name: "can't be blocked" is the purest
        // evasion there is, and "can't be blocked by more than one creature" is menace's cousin.
        if (keyword in EVASION_FLAGS) return setOf(IntentTag.EVASION_GRANT)
        if (keyword in COMBAT_FLAGS) return setOf(IntentTag.COMBAT_ENHANCEMENT)
        // "Target creature gains protection from red" (Crimson Acolyte, Sygg's "protection from
        // each color"): `Effects.GrantProtectionFromColor` grants it as a `PROTECTION_FROM_<X>`
        // string, the keyword's scoped form — the same shield as [Keyword.PROTECTION].
        if (keyword.startsWith(PROTECTION_FROM)) return setOf(IntentTag.PROTECTION)
        val parsed = grantedKeyword(keyword) ?: return emptySet()
        return when (parsed) {
            in EVASION_KEYWORDS -> setOf(IntentTag.EVASION_GRANT)
            in PROTECTIVE_KEYWORDS -> setOf(IntentTag.PROTECTION)
            in COMBAT_KEYWORDS -> setOf(IntentTag.COMBAT_ENHANCEMENT)
            else -> emptySet()
        }
    }

    /** The toughness an effect answers by size, and whether it does so with damage rather than -N/-N. */
    private data class Reach(val toughness: Int, val isDamage: Boolean)

    /** The reach that answers more; shrinking wins a tie, since absorb can't reduce it. */
    private fun largest(a: Reach?, b: Reach?): Reach? =
        listOfNotNull(a, b).maxWithOrNull(compareBy({ it.toughness }, { !it.isDamage }))

    /** The largest creature this effect answers by damage or shrinking, if it answers by size. */
    private fun reachOf(effect: Effect): Reach? = when (effect) {
        // Face damage answers no creature, so it contributes no reach — same exclusion as the tag.
        is DealDamageEffect ->
            if (hitsAnotherPermanent(effect.target)) fixed(effect.amount)?.let { Reach(it, isDamage = true) } else null

        // A dynamic total (Huatli's X, Ureni's land count) is only known on the board, so it
        // claims no fixed reach — not the placeholder 0 its `totalDamage` carries.
        is DividedDamageEffect ->
            (effect.dynamicTotal?.let(::fixed) ?: effect.totalDamage.takeIf { effect.dynamicTotal == null })
                ?.let { Reach(it, isDamage = true) }
        is ModifyStatsEffect -> fixed(effect.toughnessModifier)?.takeIf { it < 0 }?.let { Reach(-it, isDamage = false) }
        is AddCountersEffect ->
            effect.counterType.ptDelta?.second?.takeIf { it < 0 && hitsAnotherPermanent(effect.target) }
                ?.let { Reach(-it * effect.count, isDamage = false) }
        // The largest creature any one mode answers, the union [tagsOf] reads for the tags.
        is ModalEffect -> effect.modes.flatMap { readingLeaves(it.effect) }.map { reachOf(it) }.fold(null, ::largest)
        is BudgetModalEffect -> effect.modes.flatMap { readingLeaves(it.effect) }.map { reachOf(it) }.fold(null, ::largest)
        else -> null
    }

    /** How much toughness an [isExpiringPump] effect grants. Zero for a power-only trick. */
    private fun expiringToughnessOf(effect: Effect): Int =
        ((effect as? ModifyStatsEffect)?.let { fixed(it.toughnessModifier) } ?: 0).coerceAtLeast(0)

    /** A stat boost that goes away at cleanup — the thing a combat trick is made of. */
    private fun isExpiringPump(effect: Effect): Boolean {
        if (effect !is ModifyStatsEffect) return false
        if (effect.duration != Duration.EndOfTurn) return false
        return raises(effect.powerModifier) || raises(effect.toughnessModifier)
    }

    /**
     * The leaves of a loop over the spell's own chosen targets that land on the target it visits:
     * `ForEachTarget`'s body aimed at `ContextTarget(0)`, or a loop over a collection gathered
     * straight from [CardSource.ChosenTargets] ([chosenCollections]) aimed at `IterationEntity`.
     * Each is the single-target effect it repeats on every target. Any other loop, or a body leaf
     * aimed elsewhere, is not this shape: empty.
     */
    private fun perTargetBody(effect: Effect, chosenCollections: Set<String>): List<Effect> {
        if (effect !is ForEachEffect) return emptyList()
        val visited = when (val space = effect.space) {
            IterationSpace.Targets -> EffectTarget.ContextTarget(0)
            is IterationSpace.TargetsOf -> EffectTarget.IterationEntity
            is IterationSpace.Collection -> EffectTarget.IterationEntity.takeIf { space.collection in chosenCollections }
            else -> null
        } ?: return emptyList()
        return readingLeaves(effect.body).filter { leaf ->
            when (leaf) {
                is ModifyStatsEffect -> leaf.target == visited
                is EachPermanentBecomesCopyOfTargetEffect -> leaf.affected == visited
                else -> false
            }
        }
    }

    /**
     * One permanent turned into a copy until end of turn — "until end of turn, it becomes a copy of
     * up to one other target creature" (Fleeting Reflection). Like [isExpiringPump] it is a body for
     * this turn's fight, so an instant carrying one is a combat trick, with no toughness of its own
     * to count. The group form ("each Shapeshifter you control becomes a copy", Absorb Identity)
     * rides on whatever else the spell does.
     */
    private fun isExpiringCopy(effect: Effect): Boolean =
        effect is EachPermanentBecomesCopyOfTargetEffect && effect.duration == Duration.EndOfTurn &&
            effect.affected != null

    /**
     * Another creature given a base power and toughness until end of turn that *replaces* its stats
     * for a fight — "up to two target creatures each have base power and toughness 3/3 and gain
     * flying until end of turn" (Phantasmal Form), alone or run once per target through a `ForEach`.
     * The [IntentTag.COMBAT_ENHANCEMENT] reading of [tagsOf], with a duration: like [isExpiringCopy]
     * it is spent in this turn's fight, so an instant carrying one is a combat trick. A base of 0
     * toughness (removal) or one small enough to neutralize is not this shape.
     */
    private fun isExpiringBaseStats(effect: Effect): Boolean = when (effect) {
        is SetBaseStatsEffect -> effect.duration == Duration.EndOfTurn && hitsAnotherPermanent(effect.target) &&
            effect.toughness?.let(::fixed) != 0 && !setsSmallBase(effect)
        is ForEachEffect -> effect.space == IterationSpace.Targets && readingLeaves(effect.body).any(::isExpiringBaseStats)
        else -> false
    }

    /** A [SwitchPowerToughnessEffect] on a chosen creature that ends this turn (see [isExpiringBaseStats]). */
    private fun isExpiringSwitch(effect: Effect): Boolean =
        effect is SwitchPowerToughnessEffect && effect.duration == Duration.EndOfTurn && hitsAnotherPermanent(effect.target)

    /** The fixed toughness an [isExpiringBaseStats] effect sets, or null when it sets none or not a number. */
    private fun expiringBaseToughnessOf(effect: Effect): Int? = when {
        !isExpiringBaseStats(effect) -> null
        effect is SetBaseStatsEffect -> effect.toughness?.let(::fixed)
        effect is ForEachEffect -> readingLeaves(effect.body).mapNotNull(::expiringBaseToughnessOf).maxOrNull()
        else -> null
    }

    /**
     * A protective keyword granted until end of turn — "target creature gains indestructible until
     * end of turn". Like [isExpiringPump] it buys something only before cleanup, so an instant
     * carrying one is held for a fight or a response ([IntentTag.COMBAT_TRICK]), with no toughness.
     * The chosen-color shields ("protection from the color of your choice until end of turn",
     * Center Soul, Gods Willing) are the same trick: the color is picked against the threat.
     */
    private fun isExpiringProtection(effect: Effect): Boolean = when (effect) {
        is GrantKeywordEffect -> effect.duration == Duration.EndOfTurn && IntentTag.PROTECTION in keywordTags(effect.keyword)
        is GrantProtectionFromChosenColorEffect -> effect.duration == Duration.EndOfTurn
        is GrantProtectionFromColorlessOrChosenColorEffect -> effect.duration == Duration.EndOfTurn
        is GrantHexproofFromChosenColorEffect -> effect.duration == Duration.EndOfTurn
        else -> false
    }

    /**
     * An ability whose payoff ends at cleanup: an [isExpiringProtection] grant (one creature's or,
     * through a group `ForEach`, the team's), and every other leaf is one too — another expiring
     * keyword or pump, or a rider spent on resolution (a scry, a little life). Anything else may
     * last — Snakeskin Veil's +1/+1 counter, Oblivion's Hunger's draw, Royal Treatment's Role — and
     * a spell with a lasting payoff is worth casting whenever, so it is no trick to hold.
     */
    private fun isExpiringProtectionTrick(root: Effect): Boolean {
        val leaves = readingLeaves(root).flatMap { if (it is ForEachEffect) readingLeaves(it.body) else listOf(it) }
        // "… gains protection from creatures your opponents control until end of turn. Untap it."
        // (Crypsis): untapping the shielded creature is spent on resolution — it can block or be
        // used again in the same fight the shield is for.
        val shielded = leaves.filter(::isExpiringProtection).mapNotNull { (it as? GrantKeywordEffect)?.target }
        // "Clash with an opponent. If you win, return Redeem the Lost to its owner's hand": the
        // spell going back is a rebuy the cast earns whenever it is cast, so it changes nothing
        // about which window to cast the shield in.
        val selfPiles = leaves.filterIsInstance<GatherCardsEffect>()
            .filter { it.source == CardSource.Entity(EffectTarget.Self) }.map { it.storeAs }.toSet()
        return leaves.any(::isExpiringProtection) && leaves.all { leaf ->
            isExpiringPump(leaf) || isExpiringProtection(leaf) ||
                (leaf is GrantKeywordEffect && leaf.duration == Duration.EndOfTurn) ||
                (leaf is TapUntapEffect && !leaf.tap && leaf.target in shielded) ||
                (leaf is GatherCardsEffect && leaf.storeAs in selfPiles) ||
                (leaf is MoveCollectionEffect && leaf.from in selfPiles &&
                    (leaf.destination as? CardDestination.ToZone)?.zone == Zone.HAND) ||
                tagsOf(leaf).let { it.isNotEmpty() && it.all { tag -> tag in SPENT_ON_RESOLUTION } }
        }
    }

    /**
     * Whether a stat modifier only ever adds. A dynamic "+X" (a count, a mana value) counts: reading
     * only [DynamicAmount.Fixed] left Accelerated Mutation's +X/+X out of [IntentTag.COMBAT_TRICK].
     */
    private fun raises(amount: DynamicAmount): Boolean = AmountSign.of(amount) == AmountSign.GAIN

    /**
     * A dynamic stat grant that can only take away: neither amount can raise, and one lowers
     * ("gets -1/-1 for each card in your hand", "-X/-0"). On [Scope.Self] it is the creature's own
     * printed drawback, read by the evaluator through projected P/T — shared with the reading audit.
     */
    internal fun isStatPenalty(static: GrantDynamicStats): Boolean {
        val power = AmountSign.of(static.powerBonus)
        val toughness = AmountSign.of(static.toughnessBonus)
        return power != AmountSign.GAIN && toughness != AmountSign.GAIN &&
            (power == AmountSign.LOSS || toughness == AmountSign.LOSS)
    }

    /** Our whole library gathered unseen, for a random pick (seek): no search, no look, no choice. */
    private fun GatherCardsEffect.isBlindLibraryPool(): Boolean {
        val zone = source as? CardSource.FromZone ?: return false
        return zone.zone == Zone.LIBRARY && zone.player == Player.You &&
            !revealed && !search && lookAudience == com.wingedsheep.sdk.scripting.effects.LookAudience.None
    }

    /**
     * Whether [gather] is a player searching their own zones for themselves: the searcher owns
     * the zones searched, and is us or a player the card names — "target player searches their
     * library for a basic land" (Restorative Technique, the same tutor Fertilid's Favor spells as
     * a `ForEachPlayer`), "that player searches their library for a card" (Mornsong Aria).
     * A searcher other than the zones' owner is rummaging through someone else's: inside a
     * `ForEachPlayer` body [Player.You] is the iterated player, and Invasive Surgery's
     * `searcher = ControllerOfSource` is its caster searching the countered spell's controller's
     * zones — disruption, whoever's spell it was. A search handed back as the price of what the
     * card took from that player (Settle the Wreckage) is read in [refundSearches].
     */
    private fun searchesOwnZones(gather: GatherCardsEffect, owner: Player): Boolean =
        gather.searcher == owner && owner in SELF_SEARCHERS

    private val SELF_SEARCHERS = setOf(Player.You, Player.TargetPlayer, Player.TriggeringPlayer)

    /**
     * "Exile all attacking creatures target player controls. That player may search their library
     * for that many basic land cards" (Settle the Wreckage): a search for another player whose
     * size is the count of cards the same effect exiled or destroyed is that player's refund —
     * the answer's price, as [handRefundDraws] reads Lost Legacy's draws — not our tutor.
     */
    internal fun refundSearches(root: Effect): List<GatherCardsEffect> {
        val leaves = readingLeaves(root)
        val removed = leaves.mapNotNullTo(HashSet()) { leaf ->
            (leaf as? MoveCollectionEffect)?.from?.takeIf {
                (leaf.destination as? CardDestination.ToZone)?.zone.let { it == Zone.EXILE || it == Zone.GRAVEYARD }
            }
        }
        if (removed.isEmpty()) return emptyList()
        fun sizedByRemoved(amount: DynamicAmount): Boolean = when (amount) {
            is DynamicAmount.DistinctEntitiesInCollections -> amount.collections.any { it in removed }
            is DynamicAmount.VariableReference -> amount.variableName.removeSuffix("_count") in removed
            else -> false
        }
        return leaves.filterIsInstance<GatherCardsEffect>().filter { gather ->
            gather.searcher != Player.You && leaves.any { leaf ->
                leaf is SelectFromCollectionEffect && leaf.from == gather.storeAs &&
                    (leaf.selection as? SelectionMode.ChooseUpTo)?.count?.let(::sizedByRemoved) == true
            }
        }
    }

    private fun chosenGroupRetype(effect: Effect): SetCreatureSubtypesEffect? {
        if (effect !is ForEachEffect) return null
        val group = (effect.space as? IterationSpace.Group)?.filter ?: return null
        if (group != GroupFilter.AllCreatures && group != GroupFilter.AllCreaturesYouControl) return null
        return (effect.body as? SetCreatureSubtypesEffect)?.takeIf {
            it.target == EffectTarget.IterationEntity && it.fromChosenValueKey != null
        }
    }

    /**
     * A group `ForEach` whose body pumps each member until end of turn — the lowered form of
     * "creatures you control get +2/+1 until end of turn". Only the group's own members are
     * pumped ([EffectTarget.IterationEntity]); a body aimed anywhere else is not this shape.
     *
     * A team grant of a keyword that only changes a fight — "creatures you control gain trample
     * until end of turn" (Waxing Moon), first strike, double strike, deathtouch — is the same trick
     * without the stats (`Patterns.Group.grantKeywordToAll` lowers it the same way): spent in this
     * turn's combat, or not at all.
     *
     * So is a team grant of a fight trick — "until end of turn, attacking creatures you control gain
     * '{R}: This creature gets +1/+0 until end of turn'" (Dragonrage, Shade's Breath): the pump each
     * member can buy for itself ([grantsOwnFightTrick]) is gone at cleanup, spent in this turn's
     * combat or not at all. A grant to an opponent's group is theirs to fight with, not ours.
     */
    private fun isExpiringGroupPump(effect: Effect): Boolean =
        (effect is GrantActivatedAbilityToGroupEffect && effect.duration == Duration.EndOfTurn &&
            !opponentsOnly(effect.filter.baseFilter.controllerPredicate) && grantsOwnFightTrick(effect.ability)) ||
        effect is ForEachEffect && effect.space is IterationSpace.Group &&
            readingLeaves(effect.body).any { leaf ->
                when (leaf) {
                    is ModifyStatsEffect -> isExpiringPump(leaf) && leaf.target == EffectTarget.IterationEntity
                    is GrantKeywordEffect -> leaf.duration == Duration.EndOfTurn &&
                        leaf.target == EffectTarget.IterationEntity && leaf.keyword in FIGHT_ONLY_KEYWORDS
                    else -> false
                }
            }

    /** Keywords whose whole payoff is a combat they change — see [isExpiringGroupPump]. */
    private val FIGHT_ONLY_KEYWORDS = setOf(
        Keyword.TRAMPLE, Keyword.FIRST_STRIKE, Keyword.DOUBLE_STRIKE, Keyword.DEATHTOUCH,
    ).map { it.name }.toSet()

    /**
     * An activated ability that pays for its draw with as many discarded cards ("{2}, {T}, Discard a
     * card: Draw a card", Murmuring Volume; Solitary Cell's "discard a legendary card"): card for
     * card, a filter of the hand, never card advantage.
     */
    private fun isRummage(ability: ActivatedAbility): Boolean {
        val discarded = discardedBy(ability.cost)
        if (discarded == 0) return false
        val draws = EffectWalker.leaves(ability.effect).filterIsInstance<DrawCardsEffect>()
        if (draws.isEmpty()) return false
        val drawn = draws.sumOf { fixed(it.count) ?: return false }
        return drawn <= discarded
    }

    private fun discardedBy(cost: AbilityCost): Int = when (cost) {
        is AbilityCost.Atom -> (cost.atom as? CostAtom.Discard)?.count ?: 0
        is AbilityCost.Composite -> cost.costs.sumOf { discardedBy(it) }
        else -> 0
    }

    private fun asRummage(tags: Set<IntentTag>): Set<IntentTag> =
        if (IntentTag.DRAW in tags) tags - IntentTag.DRAW + IntentTag.CARD_SELECTION else tags

    private fun drawsOf(effect: Effect): Int? = when (effect) {
        is DrawCardsEffect -> fixed(effect.count)
        is DrawUpToEffect -> effect.maxCards
        else -> null
    }

    private fun fixed(amount: DynamicAmount): Int? = (amount as? DynamicAmount.Fixed)?.amount

    // ═════════════════════════════════════════════════════════════════════════
    // Static abilities
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * A static that gives lands a basic land type the card's own landwalk names ("all lands are
     * Islands" beside islandwalk) — see the evasion read in [analyze].
     */
    private fun grantsOwnLandwalkLand(static: StaticAbility, keywords: Set<Keyword>): Boolean =
        static is GrantAdditionalTypesToGroup &&
            CardPredicate.IsLand in static.filter.baseFilter.cardPredicates &&
            static.addSubtypes.any { subtype -> runCatching { Keyword.valueOf("${subtype.uppercase()}WALK") }.getOrNull() in keywords }

    /** Whether [filter] names [predicate] anywhere — directly, inside an `Or`, or in an `anyOf` branch. */
    private fun filterMentions(filter: GameObjectFilter, predicate: CardPredicate): Boolean {
        fun inPredicate(p: CardPredicate): Boolean =
            p == predicate || (p is CardPredicate.Or && p.predicates.any(::inPredicate))
        return filter.cardPredicates.any(::inPredicate) || filter.anyOf.any { filterMentions(it, predicate) }
    }

    /** An untap filter that reaches creatures alone (Drumbellower, Ivorytusk Fortress) — no land or rock. */
    private fun untapsCreaturesOnly(filter: GameObjectFilter): Boolean =
        filter.anyOf.isEmpty() && CardPredicate.IsCreature in filter.cardPredicates

    /** An Aura's "enchanted permanent doesn't untap" — see [analyze]. */
    private fun locksEnchantedTapped(static: StaticAbility): Boolean =
        static is GrantKeyword && static.keyword in LOCKED_TAPPED_FLAGS && static.filter.scope == Scope.AttachedTo

    /** The tags one static ability reads as, for [com.wingedsheep.ai.engine.LimitedCardRater]. */
    internal fun staticTags(static: StaticAbility): Set<IntentTag> = tagsOf(static)

    private fun tagsOf(static: StaticAbility): Set<IntentTag> = when (static) {
        is com.wingedsheep.sdk.scripting.ModifyDieRoll,
        is com.wingedsheep.sdk.scripting.RollAdditionalDice -> setOf(IntentTag.MODIFY_DICE)
        // Only damage checks see these altered source colors. The rule applies on both sides.
        is com.wingedsheep.sdk.scripting.ColorlessDamageSources -> setOf(IntentTag.SYMMETRIC_RULE)
        is com.wingedsheep.sdk.scripting.SacrificePerManaSymbol ->
            setOf(IntentTag.SPELL_TAX, IntentTag.SYMMETRIC_RULE)
        is ReplaceLandManaColor -> setOf(IntentTag.MANA_DENIAL, IntentTag.SYMMETRIC_RULE)
        is ConditionalStaticAbility -> tagsOf(static.ability)
        // "As long as this card is in your graveyard and you control a Plains, creatures you control
        // have first strike" (Valor, Anger, Brawn): the same plan, run from another zone.
        is com.wingedsheep.sdk.scripting.ZoneScopedStaticAbility -> tagsOf(static.ability)
        // "You can't lose the game and your opponents can't win the game" (Platinum Angel, Gideon of
        // the Trials' emblem): a shield over its controller rather than any permanent — the game
        // can't be taken from them while it holds. Pointed the other way — Abyssal Persecutor's "you
        // can't win the game and your opponents can't lose the game" — it is the body's price.
        is GrantCantLoseGame ->
            setOf(if (static.affected == Player.You) IntentTag.PROTECTION else IntentTag.GAME_END_DENIAL)
        is GrantCantWinGame ->
            setOf(if (static.affected == Player.EachOpponent) IntentTag.PROTECTION else IntentTag.GAME_END_DENIAL)
        // "You don't lose the game for having 0 or less life" (Phyrexian Unlife, Lich, Marina
        // Vendrell's Grimoire): the narrower shield — damage and drain can't finish its controller
        // off. Phyrexian Unlife's "damage is dealt to you as though its source had infect" beside it
        // is that shield's price, not a plan, so it earns no tag of its own.
        com.wingedsheep.sdk.scripting.GrantCantLoseGameFromLife -> setOf(IntentTag.PROTECTION)
        // "All damage is dealt [to you] as though its source had wither/infect" (Phyrexian Unlife's
        // price; Everlasting Torment's symmetric rule over every creature): it changes the form of
        // everyone's damage alike, so it is no plan of its controller's.
        is com.wingedsheep.sdk.scripting.DamageAsThoughSourceHad -> emptySet()
        // "You can't lose life" (the loss half of Platinum Emperion's "your life total can't
        // change"): burn, drain and combat damage can't lower its controller's total — the same
        // shield. Over every player it still shields us; over the opponents alone it is a price.
        is com.wingedsheep.sdk.scripting.PlayersCantLoseLife ->
            if (static.affected == Player.EachOpponent) emptySet() else setOf(IntentTag.PROTECTION)
        // "You have hexproof" (Leyline of Sanctity, Aegis of the Gods, Shalai) and "you have shroud"
        // (True Believer): the same shield over its controller — no burn, discard or drain aimed at
        // them gets through. The player-level form of the hexproof [keywordTags] reads on a creature.
        com.wingedsheep.sdk.scripting.GrantHexproofToController,
        com.wingedsheep.sdk.scripting.GrantShroudToController -> setOf(IntentTag.PROTECTION)
        // "Spells and abilities your opponents control can't cause you to sacrifice permanents"
        // (Tajuru Preserver, Sigarda, Host of Herons) and "…discard cards" (Tamiyo, Collector of
        // Tales): edicts, annihilator and discard aimed at its controller come to nothing — a
        // shield over its controller's permanents and hand, as player hexproof is over them.
        is com.wingedsheep.sdk.scripting.OpponentsCantCauseYouTo -> setOf(IntentTag.PROTECTION)
        is CanBlockAdditionalForCreatureGroup ->
            if (static.count > 0 || static.dynamicCount != null) setOf(IntentTag.EXTRA_BLOCKING) else emptySet()
        // "This creature can block Dragons as though it had reach" (Dragon Hunter), "… creatures with
        // shadow as though they didn't have shadow" (Aetherflame Wall): attackers it otherwise
        // couldn't block become blockable — more blocks open to it, as an extra block is.
        is CanBlockAsThough -> setOf(IntentTag.EXTRA_BLOCKING)
        // "This creature can block any number of creatures" (Palace Guard, Ironfist Crusher): the
        // unbounded form of an extra block — every attacker it can stop, it can stop at once.
        is CanBlockAnyNumber -> setOf(IntentTag.EXTRA_BLOCKING)
        is CantBeBlocked -> setOf(IntentTag.EVASION_GRANT)
        // "You may have this creature assign its combat damage as though it weren't blocked" (Thorn
        // Elemental, Spinebiter, Lone Wolf; Zilortha's team-wide form): a chump block no longer stops
        // its damage reaching the player — evasion in all but name.
        is com.wingedsheep.sdk.scripting.AssignCombatDamageAsUnblocked -> setOf(IntentTag.EVASION_GRANT)
        // "Your opponents can't untap more than two permanents during their untap steps" (Dovin
        // Baan's emblem): keeps the opponents' permanents tapped — the tapper's payoff, as a
        // "doesn't untap" lock reads. A symmetric cap (Stoic Angel, Damping Field, Winter Orb) binds
        // its controller too: a lock, not a tapper plan ([IntentTag.UNTAP_LOCK]).
        is UntapLimitPerStep -> when {
            static.players in OPPONENT_PLAYERS -> setOf(IntentTag.TAPPER)
            static.players == Player.Each -> setOf(IntentTag.UNTAP_LOCK)
            else -> emptySet()
        }
        // "Untap all permanents you control during each other player's untap step" (Seedborn Muse,
        // Teferi, Who Slows the Sunset's emblem) and its filtered form — "… all creatures and lands
        // you control" (Prophet of Kruphix), "… creatures" (Drumbellower), "… artifacts" (Unwinding
        // Clock). An untapped creature attacks and still blocks, as vigilance does
        // ([IntentTag.COMBAT_ENHANCEMENT]); an untapped land or rock is mana — and a tap ability —
        // ready on their turn ([IntentTag.OFF_TURN_PLAY]).
        is UntapDuringOtherUntapSteps -> setOf(IntentTag.COMBAT_ENHANCEMENT, IntentTag.OFF_TURN_PLAY)
        is UntapFilteredDuringOtherUntapSteps -> buildSet {
            if (filterMentions(static.filter, CardPredicate.IsCreature)) add(IntentTag.COMBAT_ENHANCEMENT)
            if (!untapsCreaturesOnly(static.filter)) add(IntentTag.OFF_TURN_PLAY)
        }
        // "Untap this permanent during each other player's untap step" (Bender's Waterskin,
        // Endbringer) and the same granted to an enchanted land (Urban Burgeoning): the one
        // permanent's tap — mana or an ability — is ready again on every opponent's turn.
        is UntapSelfDuringOtherUntapSteps -> setOf(IntentTag.OFF_TURN_PLAY)
        // "[group] have '<static ability>'": each holder carries the ability as if printed on it, so
        // it reads as the ability does — Urban Burgeoning's granted untap, and Bludgeon Brawl's
        // artifacts each turned into an Equipment whose "Equipped creature gets +X/+0" is a pump.
        is GrantStaticAbility -> tagsOf(static.ability)
        // "[group] have '<replacement>'": each holder has the replacement as its own, so it reads as
        // the same replacement printed would — and a body's shield over itself ("prevent all damage
        // that would be dealt to this creature"), handed to every creature of ours, shields our side.
        is com.wingedsheep.sdk.scripting.GrantReplacementEffect -> buildSet {
            addAll(standingReplacementTags(static.replacement))
            if (DamageShields.selfShieldValue(static.replacement) > 0.0 && grantsOnlyToOwnGroup(static.filter)) {
                add(IntentTag.PROTECTION)
            }
            // "All Slivers have 'If this permanent would be put into a graveyard, you may put it on
            // top of its owner's library instead'" (Pulmonic Sliver): each of our dying holders comes
            // back as our next draw instead of being lost — a card returned, read as recursion.
            if (keepsItsCardOnDeath(static.replacement) && !opponentsOnly(static.filter.baseFilter.controllerPredicate)) {
                add(IntentTag.RECURSION)
            }
        }
        // "You may cast creature spells as though they had flash" (Prophet of Kruphix, Vedalken
        // Orrery): a card held up and cast on the opponent's turn. A grant to every player (Quick
        // Sliver's "any player may cast Sliver spells …") is as much theirs, so reads as no plan.
        is GrantFlashToSpellType -> if (static.controllerOnly) setOf(IntentTag.OFF_TURN_PLAY)
            else setOf(IntentTag.SYMMETRIC_RULE, IntentTag.OFF_TURN_PLAY)
        // "Can't be blocked by artifact creatures" (Audacious Infiltrator, Fen Hauler): partial
        // evasion is still evasion — the creature gets through whatever the filter shuts out.
        is CantBeBlockedBy -> setOf(IntentTag.EVASION_GRANT)
        // "Can't be blocked by more than one creature" (Sinuous Predator, Norwood Riders): no gang
        // block can bring it down, so it gets through at its own size — partial evasion too.
        is CantBeBlockedByMoreThan -> setOf(IntentTag.EVASION_GRANT)
        // "Creatures with power less than this creature's power can't block it" (Howlgeist) or
        // "... can't block creatures you control" (Champion of Lambholt): every smaller blocker is
        // shut out, self-scoped or across the team.
        is CantBeBlockedByCreaturesWithLessPower -> setOf(IntentTag.EVASION_GRANT)
        // "Can't be blocked except by three or more creatures" (Troll of Khazad-dûm) and "can't be
        // blocked unless all creatures defending player controls block it" (Tromokratis): menace
        // pushed further — a board has to spend several bodies, or all of them, to stop it.
        is CantBeBlockedByFewerThan, is CantBeBlockedUnlessAllDefendersBlock -> setOf(IntentTag.EVASION_GRANT)
        // "Can't be blocked except by creatures with flying or reach" (Orchard Spirit, Elven Riders):
        // the inverse spelling of [CantBeBlockedBy] — every creature outside the filter is shut out.
        is CantBeBlockedExceptBy -> setOf(IntentTag.EVASION_GRANT)
        // "Can't be blocked as long as defending player controls an artifact" (Scrapdiver Serpent,
        // Neurok Spy): landwalk spelled over any permanent kind — unblockable against the boards
        // that hold one, which the combat simulation checks per defender.
        is CantBeBlockedIfDefenderControls -> setOf(IntentTag.EVASION_GRANT)
        is ModifyStats -> when {
            // A creature's own printed penalty ("this creature gets -2/-2 as long as …", the Djinn
            // of Invasion) is its drawback, never a pump or an answer.
            static.filter.scope == Scope.Self && static.powerBonus <= 0 && static.toughnessBonus <= 0 -> emptySet()
            // An Aura's "enchanted creature gets -2/-2" (Dead Weight) answers what it enchants; a
            // power-only cut (Aether Meltdown's -4/-0) blunts it in every fight without answering
            // it — the lasting form of the one-shot "-2/-0" [leafTagsOf] reads the same way.
            static.filter.scope == Scope.AttachedTo && static.powerBonus <= 0 && static.toughnessBonus <= 0 -> when {
                static.toughnessBonus < 0 -> setOf(IntentTag.REMOVAL)
                static.powerBonus < 0 -> setOf(IntentTag.COMBAT_ENHANCEMENT)
                else -> emptySet()
            }
            static.filter.scope != Scope.Battlefield -> setOf(IntentTag.PUMP)
            static.powerBonus > 0 || static.toughnessBonus > 0 -> setOf(IntentTag.ANTHEM)
            static.powerBonus < 0 || static.toughnessBonus < 0 -> setOf(IntentTag.REMOVAL)
            else -> emptySet()
        }

        // The dynamic "+X/+X" reads as [ModifyStats] does, by the sign of each amount ([AmountSign]):
        // only a grant that cannot take anything away is a pump or an anthem. "This creature gets
        // -1/-1 for each card in your hand" (Grim Strider, Geralf's Masterpiece) is its drawback; an
        // Aura's "-X/-X for each …" (Exotic Curse) answers what it enchants, its "-X/-0" blunts it;
        // "creatures your opponents control get -1/-1 for each …" (Toxrill) is a sweeper.
        is com.wingedsheep.sdk.scripting.ShareStickerAbilities,
        com.wingedsheep.sdk.scripting.GrantStickerKicker -> setOf(IntentTag.COMBAT_ENHANCEMENT)
        is GrantDynamicStats -> {
            val toughness = AmountSign.of(static.toughnessBonus)
            val penalty = isStatPenalty(static)
            when {
                penalty && static.filter.scope == Scope.Self -> emptySet()
                penalty -> when {
                    toughness == AmountSign.LOSS -> setOf(IntentTag.REMOVAL)
                    static.filter.scope == Scope.AttachedTo -> setOf(IntentTag.COMBAT_ENHANCEMENT)
                    else -> emptySet()
                }
                static.filter.scope == Scope.Battlefield -> setOf(IntentTag.ANTHEM)
                else -> setOf(IntentTag.PUMP)
            }
        }

        // A standing reach grant to other creatures (Geist Trappers' "both creatures have reach"
        // while soulbond-paired) opens fliers to them as blockers — more blocks, as Dragon Hunter's
        // [CanBlockAsThough] is; the one-shot "gains reach until end of turn" reads the same.
        is GrantKeyword -> if (static.reach == KeywordGrantReach.OWNED_CARDS_OFF_BATTLEFIELD) {
            // "Creature cards you own that aren't on the battlefield have flash" (Teferi, Mage of
            // Zhalfir) is [GrantFlashToSpellType]'s plan; no other keyword does anything for a card
            // that isn't on the battlefield yet.
            if (static.keyword == Keyword.FLASH.name) setOf(IntentTag.OFF_TURN_PLAY) else emptySet()
        } else keywordTags(static.keyword).ifEmpty {
            when {
                static.keyword == Keyword.REACH.name && static.filter.scope != Scope.Self -> setOf(IntentTag.EXTRA_BLOCKING)
                // "Snow permanents don't untap during their controllers' untap steps" (Freyalise's
                // Radiance): both sides' permanents stay tapped, a lock rather than a tapper.
                static.keyword in LOCKED_TAPPED_FLAGS && static.filter.scope == Scope.Battlefield &&
                    static.filter.baseFilter.controllerPredicate == null &&
                    StatePredicate.IsAttachedToBySource !in static.filter.baseFilter.statePredicates -> setOf(IntentTag.UNTAP_LOCK)
                else -> emptySet()
            }
        }
        // "Dragons you control have ward {1}" (Dragon's Disciple), "enchanted creature has ward {2}":
        // the keyword grant above, in the form that carries its cost — a shield like granted hexproof.
        is com.wingedsheep.sdk.scripting.GrantWard -> keywordTags(Keyword.WARD.name)
        // "Creatures your opponents control lose first strike and can't have or gain first strike"
        // (the Born of the Gods Archetypes), "… lose flying": strips a keyword from the opposing
        // board, which tilts every combat our way.
        // "Enchanted creature loses flying" (Grounded): the same strip aimed at the one creature the
        // Aura enchants, as Bonds of Mortality's one-shot strip reads — a helpful keyword taken away.
        is RemoveKeywordStatic -> when {
            opponentsOnly(static.filter.baseFilter.controllerPredicate) -> setOf(IntentTag.COMBAT_ENHANCEMENT)
            static.filter.scope == Scope.AttachedTo && keywordTags(static.keyword).isNotEmpty() -> setOf(IntentTag.COMBAT_ENHANCEMENT)
            else -> emptySet()
        }
        // "Enchanted creature has protection from white" (the Ward cycle, Spectra Ward), from a card
        // type, from the chosen color or from the colors of permanents you control: the static form
        // of the one-shot protection grants [leafTagsOf] reads as a shield, as a granted hexproof is.
        is com.wingedsheep.sdk.scripting.GrantProtection,
        is com.wingedsheep.sdk.scripting.GrantProtectionFromCardType,
        is com.wingedsheep.sdk.scripting.GrantProtectionFromToGroup,
        is com.wingedsheep.sdk.scripting.GrantProtectionFromChosenColorToGroup,
        is com.wingedsheep.sdk.scripting.GrantProtectionFromControlledColors -> setOf(IntentTag.PROTECTION)
        // "As long as a creature card with flying is in a graveyard, this creature has flying. The same
        // is true for …" (Cairn Wanderer, Eater of Virtue, Soulflayer's delved cards): each listed
        // keyword reads as the grant it may become; a "landwalk" family is evasion, a "protection" or
        // "hexproof" family a shield.
        is com.wingedsheep.sdk.scripting.GainKeywordsOfCards ->
            static.keywords.flatMapTo(mutableSetOf()) { keywordTags(it.name) } +
                static.families.map {
                    when (it) {
                        com.wingedsheep.sdk.scripting.KeywordFamily.LANDWALK -> IntentTag.EVASION_GRANT
                        com.wingedsheep.sdk.scripting.KeywordFamily.PROTECTION,
                        com.wingedsheep.sdk.scripting.KeywordFamily.COLOR_PROTECTION,
                        com.wingedsheep.sdk.scripting.KeywordFamily.HEXPROOF -> IntentTag.PROTECTION
                    }
                }
        // "Whenever you tap a land for mana, add one mana of any type that land produced" (Zendikar
        // Resurgent, Mirari's Wake, Mana Flare): every tap of a matching source makes extra mana — a
        // mana engine, [IntentTag.RAMP]. One that pumps only an opponent's lands is theirs.
        is AdditionalManaOnSourceTap ->
            if (someoneElses(static.sourceFilter.controllerPredicate)) emptySet()
            else setOf(IntentTag.RAMP)
        // "Whenever enchanted land is tapped for mana, its controller adds an additional one mana of
        // any color" (Fertile Ground, Verdant Haven, Wild Growth): the Aura's polarity names our own
        // land, so every tap of it makes extra mana — [IntentTag.RAMP], as the global bonus above.
        is com.wingedsheep.sdk.scripting.AdditionalManaOnTap -> setOf(IntentTag.RAMP)
        // "If you tap a permanent for mana, it produces twice as much of that mana instead" (Mana
        // Reflection, Nyxbloom Ancient): every tap of ours makes more — a mana engine, as above.
        is com.wingedsheep.sdk.scripting.MultiplyManaOnSourceTap ->
            if (someoneElses(static.sourceFilter.controllerPredicate)) emptySet()
            else setOf(IntentTag.RAMP)
        // "Enchanted creature has 'Whenever this creature deals combat damage to a player, you may
        // draw a card'" (Sixth Sense): a trigger handed to the host for good that serves whoever
        // controls it is that creature's own ability from then on — read as if printed, as the
        // one-shot [GrantTriggeredAbilityEffect] is. A harmful grant (a curse's upkeep drain) is
        // read by the Aura's polarity instead, and tags nothing here.
        // "Sliver creatures you control have 'When this creature enters, you may exile target
        // creature an opponent controls until this creature leaves the battlefield'" (Constricting
        // Sliver), "Ninjas you control have 'whenever this creature deals combat damage to a player,
        // draw a card'" (Ingenious Infiltrator): a lord's helpful trigger handed to each of our own
        // creatures is the same ability printed on each of them — read as the Aura's grant above.
        // "All Slivers have 'When this permanent enters, draw a card'" (Dormant Sliver) reaches both
        // sides, but a grant to a creature type is played in a deck of that type: ours carry it, as
        // the activated form below reads. Any other grant reaching both sides stays unread, unless
        // it costs each holder something ([taxesItsHolder]): "all creatures have 'At the beginning of
        // your upkeep, sacrifice this creature unless you pay {1}'" (Magus of the Tabernacle) is a
        // rule over every player alike.
        // "Enchanted creature has 'Whenever you gain life, put that many +1/+1 counters on this
        // creature'" (Sunbond): "this creature" in a trigger handed to the host is the host, so a
        // stat counter it puts there grows the creature the Aura sits on — the Aura's lasting
        // [IntentTag.PUMP], which the printed reading (a counter on itself) leaves untagged.
        // A trigger the permanent grants itself ("LEVEL 7+ … 'At the beginning of each end step, if
        // it's not your turn, take an extra turn after this one'", Lighthouse Chronologist; a
        // leveler's striation, a condition-gated self-grant) is its own ability, read as if printed —
        // whatever its polarity, as a printed trigger's is never asked: Lord of Shatterskull Pass's
        // "LEVEL 6+ … whenever this creature attacks, it deals 6 damage to each creature defending
        // player controls" is the sweeper the same trigger printed on Swathcutter Giant reads as.
        is GrantTriggeredAbility ->
            if (static.filter.scope == Scope.AttachedTo && sacrificesUnlessPaid(static.ability.effect))
                setOf(IntentTag.NEUTRALIZE, IntentTag.UPKEEP_TAX)
            else if (static.filter.scope == Scope.AttachedTo && taxesItsHolder(static.ability) &&
                EffectWalker.leaves(static.ability.effect).any { it is GatedEffect && it.gate is Gate.MayPay }
            ) setOf(IntentTag.NEUTRALIZE)
            else if (static.filter.scope == Scope.Self)
                analyzeEffect(static.ability.effect, static.ability.allTargetRequirements).tags
            else if ((static.filter.scope == Scope.AttachedTo || grantsOnlyToOwnGroup(static.filter)) &&
                TargetPolarityAnalyzer.grantedTriggerPolarity(static.ability) == TargetPolarity.BENEFICIAL
            ) analyzeEffect(static.ability.effect, static.ability.allTargetRequirements).tags.let { tags ->
                if (!growsItsHolder(static.ability.effect)) tags
                else tags + if (static.filter.scope == Scope.AttachedTo) IntentTag.PUMP else IntentTag.COMBAT_ENHANCEMENT
            }
            // "Whenever enchanted creature attacks or blocks, its controller loses 2 life" (Sinister
            // Possession, Contaminated Bond): a harmful trigger handed to the host — the Aura's
            // polarity puts it on an opponent's creature — whose `you` is the host's controller, so
            // every attack or block drains that opponent: [IntentTag.DAMAGE_TO_PLAYERS], as the same
            // loss read over an iteration of opponents is ([visitedPlayerLosesLife]).
            else if (static.filter.scope == Scope.AttachedTo &&
                TargetPolarityAnalyzer.grantedTriggerPolarity(static.ability) == TargetPolarity.HARMFUL &&
                visitedPlayerLosesLife(static.ability.effect)
            ) setOf(IntentTag.DAMAGE_TO_PLAYERS)
            // "Each creature your opponents control … has 'When this creature becomes the target of a
            // spell or ability, sacrifice it'" (Dismiss into Dream): a trigger handed only to the
            // opposing board that sacrifices its own holder turns every targeted spell or ability
            // into removal — the lasting [IntentTag.REMOVAL] a "creatures your opponents control get
            // -1/-1" static reads as.
            else if (static.filter.scope == Scope.Battlefield &&
                opponentsOnly(static.filter.baseFilter.controllerPredicate) &&
                sacrificesItsHolder(static.ability.effect)
            ) setOf(IntentTag.REMOVAL)
            // "All Sliver creatures have 'Whenever this creature is dealt damage, put a +1/+1 counter
            // on it'" (Fungus Sliver, Vampiric Sliver): a trigger handed to a whole creature type is
            // played in a deck of that type, so it reads as if printed on each of our creatures — and
            // one that grows its holder makes every creature of the type a better attacker and
            // blocker, the [IntentTag.COMBAT_ENHANCEMENT] the same grant to our own group reads as.
            else if (sharedWithCreatureType(static.filter) && (growsItsHolder(static.ability.effect) ||
                    TargetPolarityAnalyzer.grantedTriggerPolarity(static.ability) == TargetPolarity.BENEFICIAL)
            ) analyzeEffect(static.ability.effect, static.ability.allTargetRequirements).tags.let { tags ->
                if (growsItsHolder(static.ability.effect)) tags + IntentTag.COMBAT_ENHANCEMENT else tags
            }
            else if (static.filter.scope == Scope.Battlefield && static.filter.baseFilter.controllerPredicate == null &&
                taxesItsHolder(static.ability)
            ) setOf(IntentTag.SYMMETRIC_RULE)
            else emptySet()
        // "Enchanted creature has '{T}, Discard a card: Draw a card'" (Prophetic Ravings), an
        // Equipment's granted activation: the static form of [GrantActivatedAbilityEffect] — a mana
        // ability is a mana source, any other helpful ability is the host's own from then on, read
        // as if printed (a rummage stays card selection). A harmful grant, or any grant beside a curse
        // (skipped by the caller), is the Aura's polarity's to read, and tags nothing here.
        // A mana ability the permanent grants itself ("as long as this creature is renowned, it has
        // '{T}: Add one mana of any color'", Honored Hierarch) is its own mana source, as a printed one is.
        is GrantActivatedAbility -> when {
            // "Each creature card in your graveyard has unearth {2}{B}" (Sedris, the Traitor King;
            // Mishra, Tamer of Mak Fawa): the ability lands on our own graveyard cards, so it is ours
            // to activate from there — read as its effect, the unearth's return reading as recursion.
            // An opponent's graveyard granted anything is theirs to use, and tags nothing here.
            static.recipientZone == Zone.GRAVEYARD ->
                if (static.filter.baseFilter.controllerPredicate == ControllerPredicate.OwnedByYou &&
                    !static.ability.isManaAbility
                ) analyzeEffect(static.ability.effect, static.ability.targetRequirements).tags else emptySet()
            static.ability.isManaAbility && (static.filter.scope == Scope.Self ||
                (static.filter.scope == Scope.Battlefield &&
                    static.filter.baseFilter.controllerPredicate == ControllerPredicate.ControlledByYou)) ->
                setOf(IntentTag.RAMP)
            // "Creatures you control have '{T}: Target player mills X cards, where X is this
            // creature's toughness'" (Phenax, God of Deception): the lasting form of a group grant to
            // our own side — every creature we control carries the ability, read as its effect.
            static.filter.scope == Scope.Battlefield &&
                static.filter.baseFilter.controllerPredicate == ControllerPredicate.ControlledByYou &&
                !static.ability.isManaAbility &&
                TargetPolarityAnalyzer.grantedActivatedPolarity(static.ability) == TargetPolarity.BENEFICIAL ->
                analyzeEffect(static.ability.effect, static.ability.targetRequirements).tags
                    .let { if (isRummage(static.ability)) asRummage(it) else it }
            // "All Slivers have '{3}, Sacrifice this permanent: Destroy target permanent'" (Necrotic
            // Sliver, Frenetic Sliver): a grant to a whole creature type is played in a deck of that
            // type, so our own creatures carry the ability, read as if printed on each of them. Only
            // one that plainly hurts its user tags nothing: an activation is its controller's choice,
            // so one the polarity reader can't call ("each player discards a card", Mindlash Sliver;
            // Dementia Sliver's random reveal) still does for us what the printed ability would. An
            // ability that blinks its holder is a save whatever the rest of it does: the holder only
            // uses it when it is about to be lost anyway.
            sharedWithCreatureType(static.filter) -> when {
                static.ability.isManaAbility -> setOf(IntentTag.RAMP)
                static.ability.effect == MoveToZoneEffect(EffectTarget.Self, Zone.HAND) -> setOf(IntentTag.PROTECTION)
                TargetPolarityAnalyzer.grantedActivatedPolarity(static.ability) != TargetPolarity.HARMFUL ||
                    blinksItsHolder(static.ability.effect) ->
                    analyzeEffect(static.ability.effect, static.ability.targetRequirements).tags
                        .let { if (isRummage(static.ability)) asRummage(it) else it }
                else -> emptySet()
            }
            // "As long as this creature is paired with another creature, each of those creatures
            // has '{R}: This creature gets +1/+0 until end of turn'" (Stonewright, Stern Mentor,
            // Galvanic Alchemist): soulbond hands the ability to both halves of our own pair, so it
            // reads as the Aura's grant to our host does — as if printed on each of them.
            // A non-mana ability the permanent grants itself — a leveler's striation ("LEVEL 2-3 …
            // '{U}{U}, {T}: Copy target instant or sorcery spell'", Echo Mage; Enclave Cryptologist's
            // loot) or any condition-gated self-grant — is its own ability, read as if printed.
            static.filter.scope != Scope.AttachedTo && static.filter.scope != Scope.SoulbondPair &&
                static.filter.scope != Scope.Self -> emptySet()
            static.ability.isManaAbility -> setOf(IntentTag.RAMP)
            untapsItself(static.ability) -> setOf(IntentTag.COMBAT_ENHANCEMENT)
            TargetPolarityAnalyzer.grantedActivatedPolarity(static.ability) == TargetPolarity.BENEFICIAL ->
                analyzeEffect(static.ability.effect, static.ability.targetRequirements).tags
                    .let { if (isRummage(static.ability)) asRummage(it) else it }
            else -> emptySet()
        }
        // "Each creature card in your hand has cycling {1}{U}" (Rhet-Tomb Mystic), "each Sliver card in
        // each player's hand has slivercycling {3}" (Homing Sliver): a dead draw becomes another card.
        // It costs the card it is on, so the drawing form is selection as a rummage is, never [DRAW];
        // the searching form finds the card we need. A grant to every player is ours when it names a
        // creature type (played in a deck of that type), else a rule both sides use alike.
        is GrantCyclingToCardsInHand -> when {
            static.players == Player.You ||
                (static.players == Player.Each && static.filter.cardPredicates.any { it is CardPredicate.HasSubtype }) ->
                setOf(if (static.cycling.searchFilter == null) IntentTag.CARD_SELECTION else IntentTag.TUTOR)
            static.players == Player.Each -> setOf(IntentTag.SYMMETRIC_RULE)
            else -> emptySet()
        }
        // On the creature itself it is a drawback, usually conditional (Giant Turtle: "can't attack if
        // it attacked during your last turn"), as "can't block" is below.
        is CantAttack -> if (static.filter.scope == Scope.Self) setOf(IntentTag.COMBAT_RESTRICTION) else attackLockTags(static.filter)
        // "Your opponents can't block with creatures with even mana values" (Void Winnower), "creatures
        // your opponents control can't block": a lasting [CantBlockGroupEffect] on their side of the
        // table — evasion for every attacker you have, as the one-shot form reads.
        // "Creatures can't attack you unless their controller pays {2}/{W/P} for each" (Ghostly
        // Prison, Propaganda, Norn's Annex): a price on every attack aimed at its controller — the
        // softer form of Moat's lock, a shield all the same.
        is AttackTax -> setOf(IntentTag.PROTECTION)
        is CantBlock -> when {
            static.filter == GroupFilter.AllCreatures -> setOf(IntentTag.SYMMETRIC_RULE, IntentTag.EVASION_GRANT)
            static.filter.scope == Scope.Self -> setOf(IntentTag.COMBAT_RESTRICTION)
            static.filter.scope == Scope.Battlefield && opponentsOnly(static.filter.baseFilter.controllerPredicate) ->
                setOf(IntentTag.EVASION_GRANT)
            static.filter.scope == Scope.Battlefield && static.filter.baseFilter.controllerPredicate == null ->
                setOf(IntentTag.SYMMETRIC_RULE)
            else -> neutralizeTags(static.filter)
        }
        is CantAttackUnlessCoAttacker -> if (static.filter.scope == Scope.Self) setOf(IntentTag.COMBAT_RESTRICTION) else emptySet()
        // "This creature can't attack unless you control an artifact" (Desperate Castaways, Gadrak):
        // a condition on its own attacks — the same drawback on the body as needing a co-attacker.
        is CantAttackUnless -> if (static.filter.scope == Scope.Self) setOf(IntentTag.COMBAT_RESTRICTION) else emptySet()
        // "This creature can't attack or block unless you pay {2}" (Qal Sisma Behemoth, Myr
        // Prototype): a mana price on its own combat — the drawback of an oversized body. Scoped
        // to itself by construction; the Aura form (Brainwash) is skipped where the card is read.
        is CantAttackOrBlockUnlessPay -> setOf(IntentTag.COMBAT_RESTRICTION)
        // "This creature can't attack unless you sacrifice two Islands" (Leviathan) / "return an
        // enchantment you control to its owner's hand" (Floodtide Serpent): a permanent price on its
        // own attacks — the same drawback on an oversized body as a mana price.
        is CantAttackUnlessPermanentCost -> setOf(IntentTag.COMBAT_RESTRICTION)
        is CantBlockUnlessCoBlocker -> if (static.filter.scope == Scope.Self) setOf(IntentTag.COMBAT_RESTRICTION) else emptySet()
        // "This creature can't block unless you control another Wolf or Werewolf" (Howlpack Wolf):
        // the blocking half of [CantAttackUnless] — a condition on its own blocks, a drawback.
        is CantBlockUnless -> if (static.filter.scope == Scope.Self) setOf(IntentTag.COMBAT_RESTRICTION) else emptySet()
        // "This creature can't block artifact creatures" (Hinterland Drake), "can block only
        // creatures with flying" (Cloud Sprite): a narrower "can't block" on its own body.
        is CanOnlyBlockCreaturesWith -> when {
            static.filter.scope == Scope.Self -> setOf(IntentTag.COMBAT_RESTRICTION)
            // Dense Canopy limits which attackers flyers can block on both sides of the table.
            static.filter.scope == Scope.Battlefield && static.filter.baseFilter.controllerPredicate == null &&
                static.blockerFilter.controllerPredicate == null -> setOf(IntentTag.SYMMETRIC_RULE)
            else -> emptySet()
        }
        // "This creature attacks or blocks each combat if able" (Relentless Raptor, Juggernaut) binds
        // its own combat choices the way "can't block" does: a drawback on the body, not a payoff.
        // "Creatures enchanted player controls attack each combat if able" (Curse of the Nightly
        // Hunt): a lasting [MustAttackGroupEffect] on the side the curse is cast on — their attacks
        // into our blockers, not a choice they made.
        is com.wingedsheep.sdk.scripting.Goaded -> when {
            static.filter.scope == Scope.AttachedTo || opponentsOnly(static.filter.baseFilter.controllerPredicate) ->
                setOf(IntentTag.FORCED_ATTACK)
            static.filter.scope == Scope.Self -> setOf(IntentTag.COMBAT_RESTRICTION)
            else -> emptySet()
        }
        is MustAttack -> when {
            static.joins == JoinAttackOf.Source && static.filter == GroupFilter.AllCreaturesYouControl -> setOf(IntentTag.COMBAT_RESTRICTION)
            static.filter.scope == Scope.Self -> setOf(IntentTag.COMBAT_RESTRICTION)
            // "Creatures your opponents control attack each combat if able" (Fumiko the Lowblood).
            static.filter.reachesEnchantedPlayer() ||
                opponentsOnly(static.filter.baseFilter.controllerPredicate) -> setOf(IntentTag.FORCED_ATTACK)
            else -> emptySet()
        }
        is MustBlock -> when {
            static.filter.scope == Scope.Self -> setOf(IntentTag.COMBAT_RESTRICTION)
            static.filter == GroupFilter.AllCreatures -> setOf(IntentTag.SYMMETRIC_RULE)
            else -> emptySet()
        }
        // "This creature must be blocked if able" (Gaea's Protector), "equipped creature … must be
        // blocked by an Eldrazi if able" (Slayer's Cleaver), "All Walls able to block this creature
        // do so" (Marble Priest): the lasting form of the one-shot [MustBeBlockedEffect] — it pulls
        // blockers where we want them. A battlefield-wide lure binds both teams' attackers alike.
        is MustBeBlocked ->
            if (static.filter?.scope == Scope.Battlefield) emptySet() else setOf(IntentTag.COMBAT_ENHANCEMENT)
        // "Spells your opponents cast that target a Merfolk you control cost {2} more" and its
        // activated-ability twin are a ward-like tax on answering our permanents (Kopala, Warden
        // of Waves; Sphinx of New Prahv) — Ward is a [PROTECTIVE_KEYWORDS] member, so the same tag.
        is ModifySpellCost -> when {
            static.target is SpellCostTarget.OpponentsCastTargeting && taxes(static.modification) ->
                setOf(IntentTag.PROTECTION)
            // A minimum spares every spell already at or above it, even with an unrestricted filter.
            static.target is SpellCostTarget.AnyCaster && static.modification is CostModification.MinimumMana ->
                setOf(IntentTag.SPELL_TAX)
            // Defense Grid taxes anyone responding off-turn, even with an unrestricted spell filter.
            static.target is SpellCostTarget.AnyCaster && taxes(static.modification) &&
                (static.gating as? CostGating.OnlyIf)?.conditionFromCaster == true -> setOf(IntentTag.SPELL_TAX)
            // "Equipment spells you cast cost {1} less": a discount on our own spells only.
            static.target is SpellCostTarget.YouCast && !taxes(static.modification) ->
                setOf(IntentTag.COST_REDUCER)
            // "Face-down creature spells you cast cost {1} less" (Obscuring Aether, Dream Chisel):
            // the same discount, on the morphs and other face-down spells we cast.
            static.target == SpellCostTarget.FaceDownYouCast && !taxes(static.modification) ->
                setOf(IntentTag.COST_REDUCER)
            // "Instant and sorcery spells cost {2} less to cast" (Arcane Melee), "creature spells of
            // the chosen type cost {2} less" (Urza's Incubator): a discount every caster shares, but
            // the one who builds a deck around it gets the most out of it — still our cost reducer.
            static.target is SpellCostTarget.AnyCaster && !taxes(static.modification) ->
                setOf(IntentTag.COST_REDUCER)
            // "Noncreature spells your opponents cast cost {1} more" (Thalia, God-Pharaoh's Statue):
            // every spell of theirs that matches is slower, which no board simulation sees.
            static.target is SpellCostTarget.OpponentsCast && taxes(static.modification) ->
                setOf(IntentTag.SPELL_TAX)
            // "Nonartifact spells cost {1} more" (Lodestone Golem), "noncreature spells cost {1}
            // more" (Thalia, Guardian of Thraben), "white spells cost {3} more" (Gloom): a tax on
            // every caster, but one that spares a class of spells — the class its controller's
            // deck is built from. A hoser that lands on the opponent, so the same tag. An
            // unfiltered tax (Sphere of Resistance) slows both sides alike and earns none.
            (static.target as? SpellCostTarget.AnyCaster)?.filter.let { it != null && it != GameObjectFilter.Any } &&
                taxes(static.modification) -> setOf(IntentTag.SPELL_TAX)
            // "Creature spells you cast cost {1} more" (Geist-Fueled Scarecrow, the Leeches): the
            // price of the body, a drawback on our own spells — never disruption, never a discount.
            ownSpellsOnly(static.target) && taxes(static.modification) -> setOf(IntentTag.OWN_SPELL_TAX)
            else -> emptySet()
        }
        is com.wingedsheep.sdk.scripting.GrantAlternativeCastingCost ->
            if (!static.controllerOnly) setOf(IntentTag.SYMMETRIC_RULE) else emptySet()
        // "You may cast spells from your hand without paying their mana costs" (Omniscience,
        // Omnipresence, Fires of Invention): a free spell every time, ours alone. A symmetric grant
        // (Weftwalking's "each player") pays the opponent as well and earns no tag.
        is MayCastWithoutPayingManaCost ->
            if (static.controllerOnly) setOf(IntentTag.FREE_SPELL) else emptySet()
        // "Each creature you control with toughness greater than its power assigns combat damage
        // equal to its toughness" (Ghalta the Immovable, Arcades) and "can attack as though it
        // didn't have defender": better in a fight without a point of +N/+N. Doran's every-creature
        // form helps the opponent's walls just as much and earns no tag.
        is AssignDamageEqualToToughness ->
            if (onlyOurCreatures(static.filter)) setOf(IntentTag.COMBAT_ENHANCEMENT) else emptySet()
        is CanAttackDespiteDefender ->
            if (onlyOurCreatures(static.filter) || sharedWithCreatureType(static.filter)) {
                setOf(IntentTag.COMBAT_ENHANCEMENT)
            } else emptySet()
        is GrantKeywordToOwnSpells -> ownSpellKeywordTags(static.keyword)
        is LoyaltyActivationPermission -> if (static.instantSpeed) setOf(IntentTag.OFF_TURN_PLAY) else emptySet()
        is BlockTax -> if (static.lifePerBlocker > 0 || static.amountPerBlocker != DynamicAmount.Fixed(0)) {
            setOf(IntentTag.EVASION_GRANT)
        } else emptySet()
        // "Activated abilities of Equipment you control that target this creature cost {1} less",
        // "Abilities you activate cost {1} less": every printed reduction discounts the
        // controller's own permanents or activations, so only an opponents' reach is excluded.
        is ReduceActivatedAbilityCost ->
            if (static.reach != ActivatedAbilityReach.ACTIVATED_BY_OPPONENTS) setOf(IntentTag.COST_REDUCER) else emptySet()
        is com.wingedsheep.sdk.scripting.FreeFirstOnceOnlyAbilityEachTurn -> setOf(IntentTag.COST_REDUCER)
        is IncreaseActivatedAbilityCost -> when {
            static.targeting != null && static.reach == ActivatedAbilityReach.ACTIVATED_BY_OPPONENTS ->
                setOf(IntentTag.PROTECTION)
            // "Activated abilities of enchanted creature cost {3} more to activate" (Oppressive
            // Rays): the Aura prices the host's abilities — mana ones included — out of reach, the
            // ability half of a Pacifism. Which creature it belongs on is the polarity reader's call.
            static.filter.scope == Scope.AttachedTo -> setOf(IntentTag.NEUTRALIZE)
            else -> emptySet()
        }
        // "Activated abilities of sources with the chosen name can't be activated" (Phyrexian
        // Revoker, Pithing Needle), "…of creatures" (Cursed Totem): a standing activation lock. On an
        // Aura ("its activated abilities can't be activated", Arrest) it is the ability half of
        // neutralizing what it enchants.
        is PreventActivatedAbilities ->
            if (StatePredicate.IsAttachedToBySource in static.filter.statePredicates) setOf(IntentTag.NEUTRALIZE)
            else setOf(IntentTag.ACTIVATION_LOCK)
        // "Creatures you control are the chosen type" (Xenograft): every creature joins the tribe.
        // "Lands you control are the chosen basic land type in addition to their other types"
        // (Realmwright): each land gains that type's intrinsic mana ability, so every land taps for
        // the chosen colour — colour fixing, a mana source, [IntentTag.RAMP].
        is GrantChosenSubtype -> when {
            static.filter == GroupFilter.AllCreaturesYouControl -> setOf(IntentTag.TRIBAL_ENABLER)
            grantsOurLands(static.filter) -> setOf(IntentTag.RAMP)
            else -> emptySet()
        }
        // "Creatures you control are Slivers in addition to their other creature types" (Hivestone):
        // Xenograft with the type printed rather than chosen.
        is GrantSubtype -> if (CreatureTypeSynergy.grantedToOurCreatures(static) != null) setOf(IntentTag.TRIBAL_ENABLER) else emptySet()
        // "Lands you control are every basic land type in addition to their other types" (Prismatic
        // Omen): Realmwright's fixing with the types printed rather than chosen — each added basic
        // type brings its intrinsic mana ability, so every land of ours taps for those colours: [IntentTag.RAMP].
        // A grant reaching every player's lands (Urborg's "each land is a Swamp") fixes them as much as us.
        is GrantAdditionalTypesToGroup ->
            if (grantsOurLands(static.filter) && static.addSubtypes.isNotEmpty() &&
                static.addSubtypes.all { it in com.wingedsheep.sdk.core.Subtype.ALL_BASIC_LAND_TYPES }
            ) setOf(IntentTag.RAMP)
            // "All Forests and all Saprolings are … creatures and … lands" (Life and Limb) rewrites
            // card types across the board, as [GrantCardType] does one type at a time.
            else if (static.addCardTypes.any { rewritesCardType(it, static.filter) }) setOf(IntentTag.RECOLOR)
            else emptySet()
        // "All Forests are 1/1 creatures that are still lands" (Living Lands, Kormus Bell): the same
        // board-wide rewrite. One on our own lands or on an Aura's host keeps its own reading.
        is com.wingedsheep.sdk.scripting.AnimateLandGroup ->
            if (rewritesCardType("CREATURE", static.filter)) setOf(IntentTag.RECOLOR) else emptySet()
        // "Creatures entering the battlefield don't cause abilities to trigger" (Torpor Orb, Tocatli
        // Honor Guard, Hushbringer) and its opponents-only form (Elesh Norn, Mother of Machines).
        is SuppressZoneChangeTriggers -> setOf(IntentTag.TRIGGER_LOCK)
        // "Each opponent who controls more lands than you can't play lands" (Ward of Bones): the
        // opponents' land drops denied, [IntentTag.MANA_DENIAL]. A lock on every player (Worms of the
        // Earth) binds its controller too: a symmetric prison piece, not a payoff of its own.
        is com.wingedsheep.sdk.scripting.PlayersCantPlayLands ->
            // A filtered lock (Tomik's "can't play lands from graveyards") denies a zone, not mana.
            if (static.affected == com.wingedsheep.sdk.scripting.references.Player.EachOpponent &&
                static.landFilter == com.wingedsheep.sdk.scripting.GameObjectFilter.Any
            ) setOf(IntentTag.MANA_DENIAL)
            else if (static.affected == Player.Each) setOf(IntentTag.SYMMETRIC_RULE)
            else emptySet()
        // "Enchanted land is an Island" (Spreading Seas), "…is the chosen type" (Phantasmal Terrain,
        // Convincing Mirage): the opponent's land taps for the wrong colour — mana denial.
        is com.wingedsheep.sdk.scripting.SetEnchantedLandType,
        com.wingedsheep.sdk.scripting.SetEnchantedLandTypeFromChosen -> setOf(IntentTag.MANA_DENIAL)
        // The same overwrite as a static on the enchanted land: one type is that mana denial, several
        // basic types ("is a Mountain, Forest, and Plains", Lush Growth) tap for several colours —
        // colour fixing on our own land, [IntentTag.RAMP] as Realmwright's chosen type is.
        // Board-wide, one type over lands we don't only control ourselves — Blood Moon's and Magus of
        // the Moon's "nonbasic lands are Mountains", Harbinger of the Seas's "… are Islands",
        // Conversion's "all Mountains are Plains" — is the same denial on every such land at once:
        // the deck built around it runs basics, the opponent's duals and utility lands are stripped.
        is com.wingedsheep.sdk.scripting.SetLandTypesForGroup -> when {
            static.filter.scope == Scope.Battlefield && static.landTypes.size == 1 &&
                static.filter.baseFilter.controllerPredicate != ControllerPredicate.ControlledByYou -> setOf(IntentTag.MANA_DENIAL)
            static.filter.scope != com.wingedsheep.sdk.scripting.filters.unified.Scope.AttachedTo || static.landTypes.isEmpty() -> emptySet()
            static.landTypes.size == 1 -> setOf(IntentTag.MANA_DENIAL)
            static.landTypes.all { it in com.wingedsheep.sdk.core.Subtype.ALL_BASIC_LAND_TYPES } -> setOf(IntentTag.RAMP)
            else -> emptySet()
        }
        // "You have no maximum hand size" (Spellbook, Reliquary Tower), "Players have…" (Folio of
        // Fancies): its controller keeps every card past seven. An opponents-only grant is no gain.
        is com.wingedsheep.sdk.scripting.ModifyMaximumHandSize ->
            if (includesYou(static.player) && ((static.amount as? DynamicAmount.Fixed)?.amount ?: 0) > 0)
                setOf(IntentTag.NO_HAND_SIZE_LIMIT) else emptySet()
        is com.wingedsheep.sdk.scripting.NoMaximumHandSize ->
            if (includesYou(static.player)) setOf(IntentTag.NO_HAND_SIZE_LIMIT) else emptySet()
        // "You may look at face-down creatures you don't control any time" (Keeper of the Lens),
        // "…at the top card of your library any time" (Lens of Clarity), "your opponents play with
        // their hands revealed" (Telepathy, Seer's Vision): information, nothing more. The
        // every-player form (Revelation) shows our hand as much as theirs and earns no tag.
        is LookAtFaceDownCreatures, is LookAtTopOfLibrary,
        com.wingedsheep.sdk.scripting.RevealChosenOpponentDraws,
        is MayLookAtLinkedExile, com.wingedsheep.sdk.scripting.OpponentsPlayWithHandsRevealed -> setOf(IntentTag.HIDDEN_INFO)
        // "Play with the top card of your library revealed" (Skill Borrower, Conspicuous Snoop,
        // Vampire Nocturnus): its controller always knows the next draw — information, like Lens of
        // Clarity's peek, even though the opponent sees it too.
        com.wingedsheep.sdk.scripting.RevealTopOfLibrary -> setOf(IntentTag.HIDDEN_INFO)
        // "Has all activated abilities of …" cards in graveyards, exile or on top of the library
        // (Necrotic Ooze, Skill Borrower, Myr Welder): abilities borrowed from cards off the board.
        is com.wingedsheep.sdk.scripting.HasAllActivatedAbilitiesOfCards -> setOf(IntentTag.BORROWED_ABILITIES)
        // "All cards that aren't on the battlefield, spells, and permanents are [the chosen color /
        // colorless]" (Painter's Servant, Mycosynth Lattice): a recolor reaching past the
        // battlefield. The battlefield-only attached form (an aura's "enchanted land is the chosen
        // color") is read elsewhere; a whole group recolored there ("All Slivers are colorless",
        // Ghostflame Sliver) switches the same color checks, for the permanents it names.
        is com.wingedsheep.sdk.scripting.GrantChosenColor ->
            if (static.offBattlefield != null) setOf(IntentTag.RECOLOR) else emptySet()
        is com.wingedsheep.sdk.scripting.SetColors ->
            if (static.offBattlefield != null || static.filter.scope == Scope.Battlefield) setOf(IntentTag.RECOLOR) else emptySet()
        // "All permanents are enchantments in addition to their other types" (Enchanted Evening),
        // "… are artifacts" (Encroaching Mycosynth): a board-wide type rewrite —
        // the same kind of rule change as a recolor, its payoff the type checks it switches on
        // (enchantment and artifact removal, "for each artifact you control"). A grant on the source
        // or its host (a man-land, an animation Aura) keeps its own reading, and a LAND grant is mana
        // (Ashaya's "nontoken creatures you control are Forest lands"), not a rewrite.
        // A battlefield-wide CREATURE grant (March of the Machines' "each noncreature artifact is an
        // artifact creature") is the same rewrite: its payoff is the
        // creature checks it switches on across the board — bodies out of our artifacts, and 0-cost
        // ones of theirs dying as 0/0s. One narrowed to the source's host, or to one side's permanents
        // (Starfield of Nyx's "enchantments you control"), keeps its own reading.
        is com.wingedsheep.sdk.scripting.GrantCardType ->
            if (rewritesCardType(static.cardType, static.filter)) setOf(IntentTag.RECOLOR) else emptySet()
        // Leyline of Singularity turns on the legend rule for both sides through a supertype rewrite.
        is com.wingedsheep.sdk.scripting.GrantSupertype ->
            if (static.supertype == "LEGENDARY" && static.filter.baseFilter.controllerPredicate == null &&
                rewritesCardType(static.supertype, static.filter)
            ) setOf(IntentTag.RECOLOR) else emptySet()
        // "You may cast creature spells from the top of your library" (Garruk's Horde, Elven Chorus),
        // "…play lands and cast spells from the top of your library" (Future Sight, Courser of
        // Kruphix's lands): every card played off the top is one we never had to draw — a standing
        // stream of extra cards, read as card draw. A permission's cast-this-way rider (Mikey & Don's
        // counter, Thundermane Dragon's haste) adds what it does for the creatures cast through it.
        is com.wingedsheep.sdk.scripting.CastSpellTypesFromTopOfLibrary ->
            setOf(IntentTag.DRAW) + (static.castThisWayRider?.let(::nextSpellRiderTags) ?: emptySet())
        is com.wingedsheep.sdk.scripting.PlayLandsAndCastFilteredFromTopOfLibrary ->
            setOf(IntentTag.DRAW) + (static.castThisWayRider?.let(::nextSpellRiderTags) ?: emptySet())
        com.wingedsheep.sdk.scripting.PlayFromTopOfLibrary -> setOf(IntentTag.DRAW)
        // "Players can't get counters" (Solemnity) and a battlefield-wide "can't have counters put
        // on them" lock counters out; an Aura's or the creature's own (Blossombind) is read by
        // whatever else the card does to what it enchants.
        is com.wingedsheep.sdk.scripting.PlayersCantActivateAbilities ->
            if (static.affected == Player.Each) setOf(IntentTag.SYMMETRIC_RULE)
            else if (static.affected == Player.EachOpponent) setOf(IntentTag.ACTIVATION_LOCK)
            else emptySet()
        is com.wingedsheep.sdk.scripting.CantBeTargetedBy ->
            if (static.filter == GroupFilter.AllCreatures) setOf(IntentTag.SYMMETRIC_RULE) else emptySet()
        is PlayersCantGetCounters -> setOf(IntentTag.COUNTER_LOCK)
        // "Players can't search libraries" (Leonin Arbiter, Stranglehold's opponents-only form) and
        // Ashiok, Dream Render's own-library ban: the opponents' tutors and fetches find nothing (or
        // cost the opt-out's tax first). One over its controller alone is a price.
        is com.wingedsheep.sdk.scripting.PlayersCantSearchLibraries ->
            if (static.affected == Player.Each || static.affected in OPPONENT_PLAYERS) setOf(IntentTag.SEARCH_LOCK)
            else emptySet()
        // "Each player can't draw more than one card each turn" (Spirit of the Labyrinth), "each
        // opponent …" (Narset, Parter of Veils): a draw cap over the opponents. One over its
        // controller alone is a price, not a lock.
        is RestrictCardsDrawnPerTurn ->
            if (static.affected == Player.Each || static.affected in OPPONENT_PLAYERS) setOf(IntentTag.DRAW_LOCK)
            else emptySet()
        // "Your opponents can't cast spells with the chosen name" (Gideon's Intervention), "…during
        // your turn" (Dragonlord Dromoka): the standing form of a cast ban. A ban that binds us too
        // ("each player") is a symmetric price — unless it names a card its controller chose
        // (Nevermore's "spells with the chosen name"): we name what the opponent wants to cast, so
        // it is the same ban. An Aura's on its enchanted player is the polarity reader's question.
        // One over its controller alone (Steel Golem's "you can't cast creature spells", Experimental
        // Frenzy's "… from your hand") is the price of the card, as a tax on our own spells is.
        is PlayersCantCastSpells -> when {
            static.affected in OPPONENT_PLAYERS ||
                (static.affected == Player.Each &&
                    (static.spellFilter.cardPredicates.any {
                        it is CardPredicate.NameEqualsChosenComponent ||
                            (it is CardPredicate.ManaValueEqualsDynamic && it.amount is DynamicAmount.CastChoice)
                    } ||
                        (static.conditionFromCaster && static.condition != null))) ->
                setOf(IntentTag.CAST_BAN)
            static.affected == Player.You -> setOf(IntentTag.OWN_SPELL_TAX)
            else -> emptySet()
        }
        // "Each player can't cast more than one spell each turn" (Rule of Law, High Noon), "enchanted
        // player can't …" (Curse of Exhaustion, which the polarity reader aims at an opponent): a
        // cast cap over the opponents. One over its controller alone is a price, not a lock. Unlike a
        // symmetric ban above, a symmetric cap still reads: as with DRAW_LOCK, it hurts the side that
        // chains spells, while a full ban stops our own plays too.
        is RestrictSpellsCastPerTurn ->
            if (static.affected == Player.Each || static.affected == Player.EnchantedPlayer ||
                static.affected in OPPONENT_PLAYERS) setOf(IntentTag.CAST_CAP)
            else emptySet()
        // "As you cascade, you may put a land card from among the exiled cards onto the battlefield
        // tapped" (Averna, the Chaos Bloom): every cascade we resolve also drops a land — an extra
        // land onto our battlefield, as a land-only put from hand reads. Another filter would put a
        // permanent that skipped its mana cost.
        is CascadeMayPutOntoBattlefield ->
            setOf(if (isLandOnly(static.filter)) IntentTag.RAMP else IntentTag.FREE_SPELL)
        // A board-wide prohibition is a lock; "this creature can't have counters put on it"
        // (Melira's Keepers) shields the creature itself from -1/-1 counters and infect.
        is CantReceiveCounters -> when (static.filter.scope) {
            Scope.Battlefield -> setOf(IntentTag.COUNTER_LOCK)
            Scope.Self -> setOf(IntentTag.PROTECTION)
            else -> emptySet()
        }
        // "You may cast spells that have cycling from your graveyard" (Abandoned Sarcophagus): a
        // standing permission to cast cards back out of our graveyard is recursion, every turn.
        is MayCastFromGraveyard -> setOf(IntentTag.RECURSION)
        // "You may cast this card from your graveyard or from exile" (Squee, the Immortal; Eternal
        // Scourge): the card comes back to be cast again after it dies or is exiled — recursion of itself.
        // Cast out of the library during a search (Panglacial Wurm), it hasn't been anywhere yet.
        is MayCastSelfFromZones -> if (static.whileSearching) emptySet() else setOf(IntentTag.RECURSION)
        // "Enchanted creature loses all abilities" (Lignify) and "creatures enchanted player
        // controls lose all abilities and have base power and toughness 1/1" (Overwhelming
        // Splendor) leave the creatures on the battlefield, no longer threats worth the name, and so
        // does a toothless "has base power and toughness 0/2" (Illusory Wrappings, Reduce in Stature).
        // The graveyard form (Yixlid Jailer) touches no permanent: it answers flashback, unearth and
        // recursion before they are used, as exiling the graveyard would.
        is LoseAllAbilities ->
            if (static.affectedZone == Zone.GRAVEYARD) setOf(IntentTag.GRAVEYARD_HATE)
            else neutralizeTags(static.filter)
        // "You control enchanted creature" (Control Magic, Illusory Gains): the host changes sides,
        // taken as [GainControlEffect] takes it — a steal, priced as removal.
        ControlEnchantedPermanent -> setOf(IntentTag.REMOVAL)
        // "Other creatures have base power and toughness 1/1" (Godhead of Awe): a battlefield-wide
        // shrink that reaches the opponent's creatures leaves every threat across the table a 1/1 — the answer
        // Pacifism gives, to the whole board at once. A shrink kept to our own side ("other creatures
        // you control") is a drawback or a build-around, never an answer, and reads nothing.
        is SetBasePowerToughnessStatic -> when {
            !static.shrinksToSmallBase() -> emptySet()
            static.filter.scope == Scope.Battlefield &&
                static.filter.baseFilter.controllerPredicate != ControllerPredicate.ControlledByYou ->
                // A whole board at once, not one target: never counted as a one-card answer.
                setOf(IntentTag.NEUTRALIZE, IntentTag.SWEEPER)
            else -> neutralizeTags(static.filter)
        }
        // A composite static is each of its parts (a conditional one is read above, by the
        // ability it gates). Where one part makes its group creatures, the base power and toughness
        // beside it are those new bodies' stats, not a shrink of creatures already there.
        is CompositeStaticAbility -> {
            val animates = static.abilities.any {
                (it is com.wingedsheep.sdk.scripting.GrantCardType && it.cardType == "CREATURE") ||
                    (it is GrantAdditionalTypesToGroup && "CREATURE" in it.addCardTypes)
            }
            static.abilities.filterNot { animates && it is SetBasePowerToughnessStatic }
                .flatMapTo(HashSet()) { tagsOf(it) }
        }
        // "Creature spells can't be countered" (Gaea's Herald), "… you control can't be countered"
        // (Destiny Spinner): the standing form of Autumn's Veil's shield over our spells. A form with
        // no controller scope ("Spells can't be countered") shields the opponents' spells too, but
        // is still read as protection on purpose: its controller builds around it. One aimed at the
        // opponents' spells alone would only blank our own counterspells, and reads nothing.
        is com.wingedsheep.sdk.scripting.GrantCantBeCountered ->
            if (someoneElses(static.filter.controllerPredicate)) emptySet()
            else setOf(IntentTag.PROTECTION)
        // Every player's spells and permanents read the same color word. Their own colors stay put.
        com.wingedsheep.sdk.scripting.ChangeAllColorWordsToChosenColor -> setOf(IntentTag.SYMMETRIC_RULE)
        // "Players don't lose unspent mana as steps and phases end" (Upwelling): every player
        // banks mana across steps and turns alike — a symmetric rule, not ramp of ours.
        com.wingedsheep.sdk.scripting.LoseLifeForUnspentMana -> setOf(IntentTag.SYMMETRIC_RULE)
        com.wingedsheep.sdk.scripting.PreventManaPoolEmptying -> setOf(IntentTag.SYMMETRIC_RULE)
        else -> emptySet()
    }

    /** Whether giving [filter]'s group [cardType] is a board-wide type rewrite: see [GrantCardType]'s reading. */
    private fun rewritesCardType(cardType: String, filter: GroupFilter): Boolean =
        filter.scope == Scope.Battlefield && cardType != "LAND" &&
            StatePredicate.IsAttachedToBySource !in filter.baseFilter.statePredicates &&
            (cardType != "CREATURE" || filter.baseFilter.controllerPredicate == null)

    /**
     * A static that reaches only creatures on our side: the source itself, what it is attached to
     * (an Aura's or Equipment's host — who that is the polarity reader's question), or a battlefield
     * group restricted to creatures we control.
     */
    private fun onlyOurCreatures(filter: GroupFilter): Boolean = when (filter.scope) {
        Scope.Self, Scope.AttachedTo -> true
        // "The creature this is attached to" (Warmonger's Chariot, Animate Wall) is the host, read
        // as [Scope.AttachedTo] is.
        Scope.Battlefield -> filter.baseFilter.controllerPredicate == ControllerPredicate.ControlledByYou ||
            StatePredicate.IsAttachedToBySource in filter.baseFilter.statePredicates
        else -> false
    }

    /**
     * A keyword our own spells are granted ("creature spells you cast have convoke", "instant and
     * sorcery spells you control have split second") read for what it does to the spell:
     * - convoke, improvise and delve pay for the spell with something other than mana — a discount;
     * - storm, replicate, casualty, conspire and demonstrate copy the spell, and rebound casts it again — a second helping of it;
     * - split second stops the opponent answering it — protection for the spell on the stack;
     * - cascade and ripple cast more spells for free;
     * - lifelink gains life off the spell's damage.
     * Anything else (a spell's deathtouch) is left unread.
     */
    private fun ownSpellKeywordTags(keyword: Keyword): Set<IntentTag> = when (keyword) {
        Keyword.CONVOKE, Keyword.IMPROVISE, Keyword.DELVE, Keyword.ASSIST -> setOf(IntentTag.COST_REDUCER)
        Keyword.STORM, Keyword.REPLICATE, Keyword.CASUALTY, Keyword.CONSPIRE, Keyword.REBOUND,
        Keyword.DEMONSTRATE -> setOf(IntentTag.SPELL_COPY)
        Keyword.CASCADE, Keyword.RIPPLE -> setOf(IntentTag.FREE_SPELL)
        Keyword.SUNBURST -> setOf(IntentTag.PUMP)
        Keyword.SPLIT_SECOND -> setOf(IntentTag.PROTECTION)
        Keyword.LIFELINK -> setOf(IntentTag.LIFEGAIN)
        else -> emptySet()
    }

    /** A [ModifySpellCost] reach that touches only its controller's own spells. */
    internal fun ownSpellsOnly(target: SpellCostTarget): Boolean =
        target is SpellCostTarget.YouCast || target is SpellCostTarget.YouCastFromZones ||
            target == SpellCostTarget.FaceDownYouCast

    /** Exhaustive, so a new cost-increase variant has to decide whether it reads as a tax. */
    internal fun taxes(modification: CostModification): Boolean = when (modification) {
        is CostModification.IncreaseGeneric, is CostModification.IncreaseGenericBy,
        is CostModification.IncreaseGenericIfAnyTargetMatches,
        is CostModification.IncreaseGenericPerOtherSpellThisTurn,
        is CostModification.IncreaseColored, is CostModification.IncreaseManaPerUnit,
        is CostModification.IncreaseLife, is CostModification.MinimumMana -> true
        is CostModification.ReduceGeneric, is CostModification.ReduceGenericBy,
        is CostModification.ReduceColored, is CostModification.ReduceColoredPerUnit,
        is CostModification.ReduceColoredIfAnyTargetMatches -> false
    }

    /** A group lock can shield us for a turn or indefinitely (Moat). */
    private fun attackLockTags(filter: GroupFilter): Set<IntentTag> =
        if (filter.scope == Scope.Battlefield &&
            filter.baseFilter.controllerPredicate != ControllerPredicate.ControlledByYou
        ) setOf(IntentTag.PROTECTION)
        else neutralizeTags(filter)

    /**
     * [IntentTag.NEUTRALIZE] for a "can't attack / can't block" that lands on the **attached**
     * creature, and nothing for any other scope.
     *
     * The scope is the whole test, and both rejections are load-bearing. [Scope.Source] is a
     * creature's own printed drawback (Juggernaut can't block) — reading that as an answer would
     * tag a sizeable slice of the catalog's creatures as removal. [Scope.Battlefield] is a
     * symmetric lock (Meekstone, Blazing Archon) whose worth is a board-wide question this tag's
     * one consumer — a per-target trade — cannot ask.
     *
     * Two static abilities, not one: Pacifism prints them separately, and a card that only takes
     * blocking away (Dead Weight-style "can't block") is still the same decision about the same
     * kind of trade.
     */
    private fun neutralizeTags(filter: GroupFilter): Set<IntentTag> =
        if (filter.scope == Scope.AttachedTo || filter.reachesEnchantedPlayer()) setOf(IntentTag.NEUTRALIZE) else emptySet()
    /**
     * Total P+T a battlefield-wide anthem hands to each creature it covers. Zero for an
     * Aura/Equipment bonus, which lands on one creature and is therefore already visible in that
     * creature's projected power and toughness.
     */
    private fun anthemBonusOf(static: StaticAbility): Int = when {
        static !is ModifyStats -> 0
        static.filter.scope != Scope.Battlefield -> 0
        static.powerBonus <= 0 && static.toughnessBonus <= 0 -> 0
        else -> maxOf(0, static.powerBonus) + maxOf(0, static.toughnessBonus)
    }

    // ═════════════════════════════════════════════════════════════════════════
    // Speed / repeatability
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * [CardIntent.targetsOnlyOurPermanents] — see there for why a consumer cannot get this from
     * [IntentTag.REMOVAL].
     *
     * Requirements are read **flat**, across the spell effect and every triggered and activated
     * ability, without matching each one back to the effect that consumes it. The question is "could
     * any of this card's targeting point across the table", and a flat scan answers exactly that;
     * matching bound variables to requirements would be the beginning of the `hitsAnotherPermanent`
     * repair this field exists to avoid.
     *
     * [TargetObject] is the only requirement kind considered, which is the one that targets a
     * permanent — [com.wingedsheep.sdk.scripting.targets.TargetCreature] and friends are factory
     * functions that build one. A player target says nothing about whose board is affected.
     *
     * A filter carrying [TargetFilter.alternatives] is declined outright rather than descended into:
     * "target creature you control **or** artifact an opponent controls" is a real shape, and every
     * caller of this is better served by a false negative than by a wrong true.
     */
    private fun targetsOnlyOurPermanents(scripts: List<CardScript>): Boolean {
        val permanentTargets = scripts
            .flatMap(::targetRequirementsOf)
            .filterIsInstance<TargetObject>()
        return permanentTargets.isNotEmpty() && permanentTargets.all { requirement ->
            requirement.filter.alternatives.isEmpty() &&
                requirement.filter.baseFilter.controllerPredicate == ControllerPredicate.ControlledByYou
        }
    }

    /** Every target requirement on [script], wherever it is declared. */
    private fun targetRequirementsOf(script: CardScript): List<TargetRequirement> =
        script.targetRequirements +
            script.triggeredAbilities.flatMap {
                listOfNotNull(it.targetRequirement) + it.additionalTargetRequirements
            } +
            script.activatedAbilities.flatMap { it.targetRequirements }

    private fun speedOf(card: CardDefinition, scripts: List<CardScript>, tags: Set<IntentTag>): Speed {
        if (!card.typeLine.isPermanent) {
            return if (card.typeLine.isInstant || Keyword.FLASH in card.keywords) Speed.INSTANT
            else Speed.SORCERY
        }
        if (Keyword.FLASH in card.keywords) return Speed.INSTANT
        if (scripts.any { script -> script.activatedAbilities.any { !it.isManaAbility } }) return Speed.ACTIVATED
        if (scripts.any { it.staticAbilities.isNotEmpty() } || IntentTag.ANTHEM in tags || Keyword.EXALTED in card.keywords ||
            IntentTag.DAMAGE_AMPLIFIER in tags || IntentTag.LIFEGAIN_LOCK in tags ||
            IntentTag.PREVENTION_LOCK in tags || IntentTag.SYMMETRIC_RULE in tags ||
            scripts.any { script -> script.replacementEffects.any { DamageShields.reads(it) || it is PermanentsEnterTapped } }
        ) return Speed.STATIC
        return Speed.SORCERY
    }

    /**
     * Whether [script] makes its permanent enter tapped **every time**, with no choice attached.
     *
     * `unlessCondition` and `payLifeCost` are both rejected rather than approximated: a shock land
     * is normally played untapped and a "unless you control two or fewer other lands" land is
     * untapped exactly on the turns that matter most, so reading either as an unconditional
     * tapland would price the *better* card as the worse one. See [CardIntent.entersTapped].
     */
    private fun alwaysEntersTapped(script: CardScript): Boolean =
        script.replacementEffects.filterIsInstance<EntersTapped>()
            .any { it.unlessCondition == null && it.payLifeCost == null }

    /**
     * Whether the card's payoff can happen more than once.
     *
     * Two things that look repeatable and are not. An activated ability that eats its own source
     * (Mind Stone's "{1}, {T}, Sacrifice: draw a card") is a one-shot with extra steps — that is
     * exactly the difference between a mana rock and an engine. And a permanent's *own* enter- or
     * leave-the-battlefield trigger fires once per object (Banishing Light), so counting it would
     * make every ETB permanent in the catalog read as a repeatable one.
     */
    private fun repeatableOf(card: CardDefinition, scripts: List<CardScript>): Boolean {
        if (!card.typeLine.isPermanent) return false
        return scripts.any { script ->
            script.activatedAbilities.any(::activatesRepeatedly) ||
                script.triggeredAbilities.any { triggersRepeatedly(it, isAura = script.auraTarget != null) }
        }
    }

    /** A non-mana battlefield activation that neither costs nor spends its own source. */
    private fun activatesRepeatedly(ability: ActivatedAbility): Boolean =
        ability.activateFromZone == Zone.BATTLEFIELD && !ability.isManaAbility &&
            !consumesSource(ability.cost) && !sacrificesOwnSource(ability.effect)

    /**
     * A trigger that can fire again ([canFireMoreThanOnce]) and doesn't spend its own source. One that
     * functions only in exile (Riftmarked Knight's "while it's exiled") is over once the permanent is in play.
     */
    private fun triggersRepeatedly(ability: TriggeredAbility, isAura: Boolean): Boolean =
        ability.activeZones != setOf(Zone.EXILE) &&
            canFireMoreThanOnce(ability, isAura) && !sacrificesOwnSource(ability.effect)

    /**
     * [CardIntent.repeatableTags]: what the abilities that pass [activatesRepeatedly] and
     * [triggersRepeatedly] do — so a repeatable equip beside a one-shot "you may sacrifice this
     * Equipment. If you do, it deals 2 damage" (Throwing Knife) is not read as repeatable removal.
     * An Equipment's or Aura's helpful granted ability counts as its own (Viridian Longbow's ping).
     */
    private fun repeatableTagsOf(
        card: CardDefinition,
        scripts: List<CardScript>,
        ownPile: Boolean,
        pileCast: Set<IntentTag>,
    ): Set<IntentTag> = abilityTagsBySpend(card, scripts, ownPile, pileCast, spent = false)

    /**
     * [CardIntent.spentTags]: what the battlefield abilities that use up their own source do —
     * "sacrifice this: …" (Pyrite Spellbomb), "you may sacrifice this Equipment. If you do, …"
     * (Throwing Knife), an equipped creature's "{T}, Sacrifice Blazing Torch: …". Each pays off once.
     */
    private fun spentTagsOf(
        card: CardDefinition,
        scripts: List<CardScript>,
        ownPile: Boolean,
        pileCast: Set<IntentTag>,
    ): Set<IntentTag> = abilityTagsBySpend(card, scripts, ownPile, pileCast, spent = true)

    /**
     * The tags of a permanent's battlefield abilities that recur (`spent = false`) or use up their
     * source (`spent = true`). Triggers read through [EffectWalker.readableEffect], as [tags] does;
     * a granted ability is read by [tagsOf] (its scope and polarity), its spend by the granter cost.
     */
    private fun abilityTagsBySpend(
        card: CardDefinition,
        scripts: List<CardScript>,
        ownPile: Boolean,
        pileCast: Set<IntentTag>,
        spent: Boolean,
    ): Set<IntentTag> {
        if (!card.typeLine.isPermanent) return emptySet()
        return scripts.flatMapTo(HashSet()) { script ->
            val isAura = script.auraTarget != null
            val activated = script.activatedAbilities.filter {
                if (spent) it.activateFromZone == Zone.BATTLEFIELD && !it.isManaAbility &&
                    (consumesSource(it.cost) || sacrificesOwnSource(it.effect))
                else activatesRepeatedly(it)
            }.flatMap { effectTags(it.effect, it.targetRequirements, ownPile, pileCast) }
            val triggered = script.triggeredAbilities.filter {
                if (spent) sacrificesOwnSource(EffectWalker.readableEffect(it)) else triggersRepeatedly(it, isAura)
            }.flatMap { trigger ->
                val body = EffectWalker.readableEffect(trigger)
                val tags = effectTags(body, trigger.allTargetRequirements, ownPile, pileCast)
                // Wild Evocation gives every upkeep player the cast. It is still a free cast,
                // but keeping the enchantment around gives us no recurring advantage.
                val players = ((body as? ForEachEffect)?.space as? IterationSpace.Players)?.players
                val shared = players in SYMMETRIC_PLAYERS || (players == Player.TriggeringPlayer &&
                    (trigger.trigger as? EventPattern.StepEvent)?.player == Player.Each)
                if (!spent && shared) tags - IntentTag.FREE_SPELL else tags
            }
            val granted = script.staticAbilities.filter {
                when (it) {
                    is GrantActivatedAbility -> !it.ability.isManaAbility && spendsGranter(it.ability.cost) == spent
                    is GrantTriggeredAbility -> !spent
                    else -> false
                }
            }.flatMap { tagsOf(it) }
            activated + triggered + granted
        }
    }

    /** Whether [filter] reaches every permanent of a creature type, whoever controls it ("All Slivers"). */
    private fun sharedWithCreatureType(filter: GroupFilter): Boolean =
        filter.scope == Scope.Battlefield && filter.baseFilter.controllerPredicate == null &&
            filter.baseFilter.cardPredicates.any { it is CardPredicate.HasSubtype }

    /** Whether [effect] exiles the permanent holding the ability and returns it at the next end step. */
    private fun blinksItsHolder(effect: Effect): Boolean =
        EffectWalker.delayedBlinks(EffectWalker.payoffLeaves(effect))
            .any { it is MoveToZoneEffect && it.target == EffectTarget.Self }

    /** A granted activation whose cost sacrifices or exiles the permanent granting it (Blazing Torch). */
    private fun spendsGranter(cost: AbilityCost): Boolean = when (cost) {
        AbilityCost.SacrificeGrantingPermanent, AbilityCost.ExileGrantingPermanent -> true
        is AbilityCost.Composite -> cost.costs.any { spendsGranter(it) }
        else -> false
    }

    /**
     * Whether resolving [effect] always sacrifices the ability's own source — "you may sacrifice
     * this Equipment. If you do, …" (Throwing Knife's [Gate.MayPay] or [Gate.DoAction] price), a
     * "you may sacrifice this", or a bare "sacrifice this" among its steps. Such an ability pays off
     * once, whatever its trigger or cost. A sacrifice behind a condition — an Ordeal's "then if it
     * has three or more +1/+1 counters on it, sacrifice this" — is the payoff's end, not every
     * firing's price, so it doesn't count.
     */
    private fun sacrificesOwnSource(effect: Effect): Boolean = EffectWalker.fold(effect, SpendsSource)

    private object SpendsSource : EffectWalker.Fold<Boolean> {
        override fun leaf(effect: Effect): Boolean =
            isSelfSacrifice(effect) || (effect is GatedEffect && effect.decisionMaker == null && when (val gate = effect.gate) {
                is Gate.MayPay -> EffectWalker.leaves(gate.cost).any(::isSelfSacrifice)
                is Gate.DoAction -> EffectWalker.leaves(gate.action).any(::isSelfSacrifice)
                else -> false
            })
        override fun composite(parts: List<Boolean>): Boolean = parts.any { it }
        override fun conditional(thenValue: Boolean, elseValue: Boolean?): Boolean = false
        override fun may(thenValue: Boolean): Boolean = thenValue
    }

    private fun isSelfSacrifice(leaf: Effect): Boolean =
        leaf is SacrificeSelfEffect || (leaf is SacrificeTargetEffect && leaf.target == EffectTarget.Self)

    /** "At the beginning of the end step, sacrifice this creature" — a body that leaves the turn it arrives. */
    private fun sacrificesItselfAtEndStep(scripts: List<CardScript>): Boolean = scripts.any { script ->
        script.triggeredAbilities.any { trigger ->
            (trigger.trigger as? EventPattern.StepEvent)?.step == com.wingedsheep.sdk.core.Step.END &&
                EffectWalker.leaves(trigger.effect).any {
                    it is SacrificeSelfEffect || (it is SacrificeTargetEffect && it.target == EffectTarget.Self)
                }
        }
    }

    private fun consumesSource(cost: AbilityCost): Boolean = when (cost) {
        AbilityCost.SacrificeSelf, AbilityCost.ExileSelf, AbilityCost.ReturnSelfToHand,
        is AbilityCost.PutSelfIntoLibrary -> true
        is AbilityCost.Composite -> cost.costs.any { consumesSource(it) }
        else -> false
    }

    /**
     * False for a trigger that fires on the event that put the object into its current state, and
     * then not again while it stays there: "when *this* permanent enters/leaves the battlefield",
     * and a Room half's "when you unlock this door" (CR 709.5h). Counting either would read every
     * ETB permanent, and every already-open Room door, as an engine.
     *
     * A door can in principle be re-locked and unlocked again (CR 709.5g, the SDK's
     * `LockDoorEffect`), so "fires once" is a claim about the common case, not an invariant. That
     * is the right way round for a prior: under-reading a rare re-unlock costs the AI nothing it
     * had, while over-reading every spent door as repeatable value is the bug this exists to avoid.
     */
    private fun canFireMoreThanOnce(ability: TriggeredAbility, isAura: Boolean = false): Boolean {
        // "When enchanted creature dies / leaves the battlefield" (Dead Man's Chest): the host
        // leaves once and the Aura goes to the graveyard with it, so it never fires again. An
        // Equipment's "equipped creature dies" can re-equip and fire again, so only an Aura's counts.
        if (isAura && ability.binding == TriggerBinding.ATTACHED) {
            val pattern = ability.trigger
            if (pattern is EventPattern.ZoneChangeEvent && pattern.from == Zone.BATTLEFIELD) return false
        }
        if (ability.binding != TriggerBinding.SELF) return true
        return when (val pattern = ability.trigger) {
            is EventPattern.ZoneChangeEvent ->
                pattern.to != Zone.BATTLEFIELD && pattern.from != Zone.BATTLEFIELD

            is EventPattern.DoorUnlockedEvent -> false
            // "When you cast this spell" (cascade on Stormcaller's Boon) fires once, from the
            // stack, before the permanent ever reaches the battlefield.
            is EventPattern.CastThisSpellEvent -> false
            else -> true
        }
    }

    private fun sacrificesOthers(cost: AbilityCost): Boolean = when (cost) {
        // "Sacrifice a land" (Hammer of Purphoros) is no outlet: nothing it eats dies.
        is AbilityCost.Atom -> CardAsks.sacrificesCreatures(cost.atom)
        is AbilityCost.Composite -> cost.costs.any { sacrificesOthers(it) }
        else -> false
    }

    // ═════════════════════════════════════════════════════════════════════════
    // The prior
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * How much this card is worth *sitting on a battlefield*, before anything board-dependent.
     *
     * Non-permanents get `0.0`: they are never on a battlefield, so the only consumer that reads
     * this ([com.wingedsheep.ai.engine.evaluation.BoardPresence]) would never ask. Anything the
     * analyzer could not interpret gets the historical flat `0.5`, so unrecognized permanents are
     * valued exactly as they were before Phase 6.
     *
     * The ladder below is a set of independent claims and the highest one wins, so adding a card
     * shape can only ever raise a value, never silently lower an unrelated one. It is calibrated
     * against the card-advantage cost of *casting removal* at the permanent, not against sibling
     * targets — see [CardIntent.staticPriorValue].
     */
    private fun priorValueOf(card: CardDefinition, intent: CardIntent, scripts: List<CardScript>): Double {
        if (!card.typeLine.isPermanent) return 0.0
        if (card.typeLine.isCreature) {
            // Price targeted removal activations that remain available on the battlefield.
            // Off-zone abilities and self-consuming costs cannot keep answering opposing threats.
            // A lord handing the activation to each of our creatures (Psionic Sliver) has it too.
            val repeatableRemoval = scripts.any { script ->
                (script.activatedAbilities + activationsGivenToOurCreatures(script)).any { ability ->
                    activatesRepeatedly(ability) &&
                        IntentTag.REMOVAL in analyzeEffect(ability.effect, ability.targetRequirements).tags &&
                        TargetPolarityAnalyzer.forRequirements(ability.effect, ability.targetRequirements)
                            .withIndex().any { (index, polarity) ->
                                !TargetPolarityAnalyzer.isOwnSide(ability.targetRequirements[index]) &&
                                    (polarity == TargetPolarity.HARMFUL || polarity == TargetPolarity.FLEXIBLE)
                            }
                }
            }
            // A graveyard answered every turn (Scavenging Ooze, Ashnod's Harvester) keeps a
            // recursion deck honest, but answers nothing on the board — a third of removal's term.
            // A static that answers them all while it stands (Yixlid Jailer) is the same thing.
            val repeatableHate = !repeatableRemoval && scripts.any { script ->
                script.staticAbilities.any { IntentTag.GRAVEYARD_HATE in staticTags(it) } ||
                    script.activatedAbilities.any { ability ->
                        activatesRepeatedly(ability) &&
                            IntentTag.GRAVEYARD_HATE in analyzeEffect(ability.effect, ability.targetRequirements).tags
                    }
            }
            val amplifier = if (IntentTag.DAMAGE_AMPLIFIER in intent.tags) 1.5 else 0.0
            // A creature that counters whatever targets it (Glyph Keeper) shrugs off the first
            // removal spell aimed at it, a soft hexproof the keyword-only body value can't see.
            // Below hexproof's 1.5: it guards once a turn and turns away its controller's own
            // pump spells too.
            // So does one that regenerates whenever it would be destroyed (Mossbridge Troll, Knight
            // of the Holy Nimbus — CR 701.19b's static regeneration, never spent): it walks away
            // from destroy removal and lethal combat damage alike, tapped and out of combat.
            val shieldsItself = scripts.any { script ->
                script.replacementEffects.any(::regeneratesItself) || script.triggeredAbilities.any(::countersWhatTargetsIt)
            }
            // A body that hands its controller a card again and again (Dark Confidant's upkeep,
            // a combat-damage draw, Fireglass Mentor's second-main impulse) is a card-advantage
            // engine the creature's stats can't see: kill it and the stream stops. Below repeatable
            // removal: a card a turn is worth less than answering a threat a turn. An ETB or
            // leaves-play draw has already paid out, or pays out in the removal, so it is not counted,
            // and neither is a body that sacrifices itself at the end step (Frostbite Pyromental):
            // it is gone before the stream can run twice.
            // A free permanent or spell every time it fires (Kinscaer Sentry and Goblin Lackey
            // putting a creature from hand onto the battlefield, Goliath Daydreamer recasting a
            // spell) is the same engine paid in mana instead of cards, and so is a card back from
            // the graveyard or a stash every time it fires (Gorex, the Tombshell's attack trigger).
            // Only a trigger that works from the battlefield is a reason to keep this permanent
            // alive: a graveyard-only self-return (Bloodghast) streams from the graveyard instead.
            val ownPile = stashesOwnCards(scripts)
            // A lord handing such a trigger to each of our creatures (Opaline Sliver, Ingenious
            // Infiltrator) is the engine itself: kill it and every one of them stops drawing.
            val repeatableDraw = !repeatableRemoval && !sacrificesItselfAtEndStep(scripts) && scripts.any { script ->
                (script.triggeredAbilities + triggersGivenToOurCreatures(script)).any { trigger ->
                    Zone.BATTLEFIELD in trigger.activeZones && canFireMoreThanOnce(trigger) && analyzeEffect(
                        trigger.effect,
                        trigger.allTargetRequirements,
                        turnAhead = EffectWalker.firesWithItsTurnAhead(trigger),
                        ownPile = ownPile,
                    ).tags.let {
                        IntentTag.DRAW in it || IntentTag.FREE_SPELL in it || IntentTag.IMPULSE in it ||
                            IntentTag.RECURSION in it
                    }
                } || (script.activatedAbilities + activationsGivenToOurCreatures(script)).any { ability ->
                    ability.activateFromZone == Zone.BATTLEFIELD && !ability.isManaAbility &&
                        !consumesSource(ability.cost) && !isRummage(ability) &&
                        (analyzeEffect(ability.effect, ability.targetRequirements).tags
                            .let { IntentTag.DRAW in it || IntentTag.IMPULSE in it || IntentTag.FREE_SPELL in it } ||
                            // The spell card back each activation (Soulfire Grand Master returning
                            // the next instant or sorcery to hand) is a card gained for no card
                            // spent — unlike a graveyard return paid for by a discard (Undertaker).
                            EffectWalker.leaves(ability.effect).any {
                                (it is GrantNextSpellResolveDestinationEffect &&
                                    it.destination == AfterResolveDestination.HAND) ||
                                    // A graveyard card made castable each activation (Dralnu, Lich
                                    // Lord's {T}: flashback until end of turn) is the same spell
                                    // again for no card spent, as the trigger twin (Archmage's
                                    // Newt) already counts.
                                    ExpiringGrantWindow.spentOnTheCastItGrants(it)
                            })
                }
            }
            // A second life (Exquisite Archangel, Enduring Angel — [LossShields]): while it stands,
            // the opponent's lethal turn only resets us, so it is worth repeatable removal's term.
            val lossShield = scripts.any { script -> script.replacementEffects.any(LossShields::reads) }
            // Removing the source stops future counters. Creatures already in play keep theirs.
            val growsEntrants = scripts.any { it.replacementEffects.any(::growsAllEntrants) }
            // Every attack on us paid for or called off while this stands (Champions of Minas Tirith): the
            // noncreature rung for protection is 1.0 over a permanent nothing reads, less the share of
            // attacks that get bought — the discount LimitedCardRater gives the same tax.
            val attackTax = scripts.any { script -> script.triggeredAbilities.any { taxesAttacksOnUs(it) } }
            val ability = when {
                repeatableRemoval || lossShield -> 1.5
                shieldsItself || repeatableDraw || growsEntrants -> 1.0
                attackTax -> 0.6
                repeatableHate -> 0.5
                else -> 0.0
            }
            return CardIntent.UNKNOWN.staticPriorValue + maxOf(ability, amplifier)
        }
        return priorLadder(intent).maxOfOrNull { it.value } ?: CardIntent.UNKNOWN.staticPriorValue
    }

    /**
     * "If this creature would be destroyed, regenerate it" — static regeneration over the permanent
     * itself (CR 701.19b), never a lord's over other creatures.
     */
    fun regeneratesItself(replacement: ReplacementEffect): Boolean =
        replacement is RegenerateInsteadOfDestruction &&
            replacement.appliesTo.filter == GameObjectFilter.Any.sourceItself()

    /** "Whenever this becomes the target of a spell or ability, counter that spell or ability" (Glyph Keeper). */
    fun countersWhatTargetsIt(trigger: TriggeredAbility): Boolean = EffectWalker.leaves(trigger.effect).any {
        it is CounterEffect && it.targetSource == CounterTargetSource.TargetingSource
    }

    /** One rung of [priorLadder]: the claim in words, and what it prices the permanent at. */
    data class PriorRung(val claim: String, val value: Double)

    /**
     * Every rung of a non-creature permanent's prior ladder that [intent] reaches — the highest is
     * [CardIntent.staticPriorValue]. Public so a developer view can say *which* claim priced the
     * card; [priorValueOf] is its only in-game reader.
     */
    fun priorLadder(intent: CardIntent): List<PriorRung> {
        val tags = intent.tags
        val repeatable = intent.repeatable
        val removal = IntentTag.REMOVAL in tags || IntentTag.EXILE_REMOVAL in tags
        return buildList {
            // Removal that can answer a *new* permanent every turn is the strongest thing a
            // non-creature permanent does.
            // The removal itself must recur: a one-shot "sacrifice this: deal 2 damage" beside a
            // repeatable equip is removal once ([CardIntent.repeatableTags]).
            if (IntentTag.REMOVAL in intent.repeatableTags || IntentTag.EXILE_REMOVAL in intent.repeatableTags) {
                add(PriorRung("repeatable removal", 4.0))
            }
            // A repeatable tapper answers the same permanent every turn, and an O-Ring answers one
            // permanent for as long as it lives. Different mechanisms, comparable worth — and both
            // are things you spend a Disenchant on.
            if (repeatable && IntentTag.TAPPER in tags) add(PriorRung("repeatable tapper", 3.5))
            // Removal the permanent can only use by spending itself (Throwing Knife, Pyrite
            // Spellbomb) is one answer waiting on the board, a card's worth like the one-shot rungs
            // below — not the O-Ring that holds a permanent away for as long as it stays.
            val removalTags = setOf(IntentTag.REMOVAL, IntentTag.EXILE_REMOVAL)
            val spentRemoval = removalTags.any { it in intent.spentTags } && removalTags.none { it in intent.repeatableTags }
            if (removal) add(if (spentRemoval) PriorRung("one-shot removal", 1.0) else PriorRung("removal", 3.5))
            if (repeatable && IntentTag.MILL in tags) add(PriorRung("repeatable mill win condition", 2.0))
            if (repeatable && IntentTag.DRAW in tags) add(PriorRung("repeatable card draw", 3.0))
            // A card a turn that must be spent the turn it comes (Birgi, Ark of Hunger): an engine,
            // but only on turns with mana to play what it exiles — below a draw engine.
            if (repeatable && IntentTag.IMPULSE in tags) add(PriorRung("repeatable impulse draw", 2.0))
            if (repeatable && IntentTag.TOKEN_MAKER in tags) add(PriorRung("repeatable token maker", 3.0))
            if (IntentTag.ANTHEM in tags) add(PriorRung("anthem", 3.0))
            if (IntentTag.DAMAGE_AMPLIFIER in tags) add(PriorRung("amplifies our damage", 2.0))
            // A standing "cast spells without paying their mana costs" (Omniscience, Omnipresence)
            // is a free spell every turn it stays: an engine as strong as an amplifier, and the
            // permanent the opponent most wants gone. A one-shot free cast is priced by its cast.
            if (IntentTag.FREE_SPELL in intent.repeatableTags ||
                (IntentTag.FREE_SPELL in tags && intent.speed == Speed.STATIC)
            ) add(PriorRung("casts our spells for free", 2.0))
            if (IntentTag.SACRIFICE_OUTLET in tags) add(PriorRung("sacrifice outlet", 1.5))
            if (IntentTag.EVASION_GRANT in tags || IntentTag.PROTECTION in tags) add(PriorRung("grants evasion or protection", 1.5))
            // A mana rock is worth about a land, and an untapped land is 0.6.
            if (IntentTag.RAMP in tags) add(PriorRung("mana source", 0.7))
            if (repeatable) add(PriorRung("repeatable ability", 1.5))
            // An Aura that stops a creature attacking and blocking answers it for as long as it
            // stays, like an O-Ring that leaves the body on the board.
            if (IntentTag.NEUTRALIZE in tags) add(PriorRung("neutralizes a creature", 3.0))
            if (IntentTag.TAPPER in tags) add(PriorRung("tapper", 1.5))
            // A drawback (its own combat restriction, a tax on its controller's spells) is no
            // effect worth a removal spell.
            if (intent.speed == Speed.STATIC && tags.any { it !in DRAWBACK_TAGS }) add(PriorRung("static effect", 1.0))
            // A one-shot payoff still waiting to be cashed — a Spellbomb, a Bauble, an Omen, an
            // incubator — is a card's worth of value sitting on the board, below any repeatable
            // engine but above a permanent nothing reads (0.5).
            // Only an activated ability's payoff is still waiting: an ETB has already paid out by
            // the time the permanent is on the board.
            val cashable = intent.cashableTags
            if (IntentTag.DRAW in cashable || IntentTag.TOKEN_MAKER in cashable) add(PriorRung("one-shot card or token", 1.0))
            if (IntentTag.TUTOR in cashable || IntentTag.RECURSION in cashable) add(PriorRung("one-shot tutor or recursion", 0.8))
            if (IntentTag.CARD_SELECTION in cashable) add(PriorRung("one-shot card selection", 0.7))
            if (IntentTag.IMPULSE in cashable) add(PriorRung("one-shot impulse draw", 0.7))
            if (IntentTag.LIFEGAIN in cashable) add(PriorRung("one-shot life gain", 0.6))
            // A graveyard answer waiting on the board (Tormod's Crypt): real against recursion, idle
            // against anything else. A repeatable one is priced by the generic repeatable rung.
            if (IntentTag.GRAVEYARD_HATE in cashable) add(PriorRung("one-shot graveyard hate", 0.6))
            if (IntentTag.PUMP in tags) add(PriorRung("pump", 1.0))
        }
    }

    /**
     * "Untap all lands you control", the shape [untapsOurLands] reads as ramp. [readingLeaves] reads
     * an untap aimed at a target land ([untapsATargetLand]) as this: the land is ours, and it taps
     * for mana again — one land of the group, the same payoff.
     */
    private val UNTAP_OUR_LANDS: Effect = ForEachEffect(
        IterationSpace.Group(GroupFilter(GameObjectFilter.Land.youControl())),
        TapUntapEffect(EffectTarget.IterationEntity, tap = false),
    )

    /**
     * What [readingLeaves] reads an exile-then-return-at-the-end-step of our own permanent as
     * (Liberate, Niko, Light of Hope): the blink an immediate exile-and-return is
     * ([pipelineTags]'s PROTECTION), only coming back later. Also an immediate blink of ours whose
     * return names a controller (Cloudshift's "under your control"), which [EffectWalker.blinkMoves]
     * leaves out because aimed at anyone's creature it would be a theft. Compared by identity.
     */
    private val DELAYED_BLINK: Effect = CompositeEffect(
        listOf(MoveToZoneEffect(EffectTarget.Self, Zone.EXILE), MoveToZoneEffect(EffectTarget.Self, Zone.BATTLEFIELD)),
    )

    /**
     * What [readingLeaves] reads an exile-then-return-at-the-end-step of a creature anyone may
     * control as (Galepowder Mage, Otherworldly Journey, Long Road Home): a blocker or attacker
     * taken away for the turn — [IntentTag.REMOVAL] — that comes back, so never the permanent
     * answer [IntentTag.EXILE_REMOVAL] promises. Compared by identity.
     */
    private val TEMPORARY_EXILE: Effect = CompositeEffect(
        listOf(MoveToZoneEffect(EffectTarget.ContextTarget(0), Zone.EXILE)),
    )

    /**
     * What [readingLeaves] reads "exile target creature you control" linked to this permanent as
     * (Endless Sands, Safe Haven): our creature stashed out of harm's way until the card returns it
     * ([stashesOwnCards]) — a slow blink, [IntentTag.PROTECTION], never removal. Compared by identity.
     */
    private val OWN_STASH: Effect = CompositeEffect(
        listOf(MoveToZoneEffect(EffectTarget.Self, Zone.EXILE, linkToSource = true)),
    )

    /**
     * What [readingLeaves] reads "return target permanent you control to its owner's hand" as
     * (Vedalken Mastermind, Tolarian Sentinel): our permanent saved from an answer, or re-bought for
     * its enter trigger — [IntentTag.PROTECTION], never the removal a bounce of theirs is. Compared
     * by identity.
     */
    private val OWN_BOUNCE: Effect = CompositeEffect(
        listOf(MoveToZoneEffect(EffectTarget.Self, Zone.HAND)),
    )

    /**
     * What [readingLeaves] reads a single graveyard card exiled or tucked from a graveyard that may
     * be an opponent's as ([GraveyardMove.HATE]): [IntentTag.GRAVEYARD_HATE], never the removal its
     * move would read as on the battlefield. Compared by identity.
     */
    private val GRAVEYARD_HATE_LEAF: Effect =
        MoveToZoneEffect(EffectTarget.Self, Zone.EXILE, fromZone = Zone.GRAVEYARD)

    /**
     * The own-graveyard half of a recycle into a target player's library
     * ([TargetPolarityAnalyzer.recycledGraveyardOfTargetPlayer]): our cards out of the graveyard
     * and back where we can draw them — [IntentTag.RECURSION], as a single own-graveyard card put
     * into our library is (Mortuary Mire).
     */
    private val RECYCLE_INTO_LIBRARY: Effect =
        MoveToZoneEffect(EffectTarget.Self, Zone.LIBRARY, fromZone = Zone.GRAVEYARD)

    /**
     * What a [reanimatesChosenGraveyardTargets] pipeline reads as: a card out of a graveyard onto
     * our battlefield — [IntentTag.RECURSION], as the single-card return is in [tagsOf].
     */
    private val REANIMATE_FROM_A_GRAVEYARD: Effect =
        MoveToZoneEffect(EffectTarget.Self, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)

    /**
     * What [readingLeaves] reads a card exiled from our own graveyard and then granted a cast from
     * exile as: the return a recursion's `MoveToZoneEffect` out of the graveyard is
     * ([IntentTag.RECURSION]), only by way of exile. A pipeline returning its graveyard targets to
     * our hand ([returnsChosenGraveyardTargetsToHand]) is that return outright.
     */
    private val RECAST_FROM_OUR_GRAVEYARD: Effect =
        MoveToZoneEffect(EffectTarget.Self, Zone.HAND, fromZone = Zone.GRAVEYARD)

    /** Tags that name what a card costs its controller rather than what it does for them. */
    private val DRAWBACK_TAGS = setOf(IntentTag.COMBAT_RESTRICTION, IntentTag.OWN_SPELL_TAX)

    private val OPPONENT_FACING = setOf(
        IntentTag.CAST_BAN,
        IntentTag.SPELL_TAX,
        IntentTag.FORCED_ATTACK,
        IntentTag.GRAVEYARD_HATE,
        IntentTag.MILL,
        IntentTag.REMOVAL,
        IntentTag.EXILE_REMOVAL,
        IntentTag.SWEEPER,
        IntentTag.NEUTRALIZE,
        IntentTag.COUNTERSPELL,
        IntentTag.DISCARD,
        IntentTag.TAPPER,
        IntentTag.MANA_DENIAL,
    )

    /** Whether the granted [keyword], as a [GrantKeyword] names it, only helps a creature get past blockers. */
    internal fun isEvasionKeyword(keyword: String): Boolean =
        keyword in EVASION_FLAGS || EVASION_KEYWORDS.any { it.name == keyword }

    private val EVASION_KEYWORDS = setOf(
        Keyword.FLYING, Keyword.MENACE, Keyword.FEAR, Keyword.INTIMIDATE, Keyword.SHADOW,
        Keyword.SKULK, Keyword.TRAMPLE, Keyword.HORSEMANSHIP,
    ) + Keyword.LANDWALK

    private val EVASION_FLAGS = setOf(
        AbilityFlag.CANT_BE_BLOCKED.name, AbilityFlag.CANT_BE_BLOCKED_BY_MORE_THAN_ONE.name,
    )

    /**
     * Flags that change how a creature fights rather than whether it can be blocked: "assigns combat
     * damage equal to its toughness rather than its power" (Plagon, Bill the Pony) turns a wall into
     * an attacker — a combat enhancement, like a granted first strike.
     */
    private val COMBAT_FLAGS = setOf(AbilityFlag.ASSIGNS_COMBAT_DAMAGE_AS_TOUGHNESS.name)

    /** The flags that keep a tapped permanent tapped through its controller's untap step. */
    private val LOCKED_TAPPED_FLAGS = setOf(AbilityFlag.DOESNT_UNTAP.name, AbilityFlag.CANT_BECOME_UNTAPPED.name)

    /** The starting life total (rule 103.4) — see [setsOwnLifeAboveStart]. */
    private const val STARTING_LIFE = 20

    /** Riders that leave nothing behind once resolved — see [isExpiringProtectionTrick]. */
    private val SPENT_ON_RESOLUTION = setOf(IntentTag.CARD_SELECTION, IntentTag.LIFEGAIN)

    /**
     * Keywords that win or open a fight without a printed pump — see
     * [IntentTag.COMBAT_ENHANCEMENT]. Exalted's +1/+1 only reaches a creature attacking alone, so it
     * reads as a combat edge rather than a pump. Haste is here because it is spent attacking this turn;
     * reach (a blocker's keyword), defender, banding and the like are not gifts a controller hands
     * its attacker.
     */
    private val COMBAT_KEYWORDS = setOf(
        Keyword.BANDING, Keyword.FLANKING, Keyword.PROVOKE,
        Keyword.FIRST_STRIKE, Keyword.DOUBLE_STRIKE, Keyword.DEATHTOUCH, Keyword.LIFELINK,
        Keyword.VIGILANCE, Keyword.HASTE,
        // Damage dealt as -1/-1 counters (Barbed Bloodletter's "gains wither"): the blocker it
        // fights stays shrunk, and infect's poison is the fight's whole point.
        Keyword.WITHER, Keyword.INFECT,
        // A copy attacking each other opponent: spent attacking, as haste is.
        Keyword.MYRIAD,
        // +1/+1 to whichever of our creatures attacks alone, every turn (CR 702.83a).
        Keyword.EXALTED,
        // +N/+N whenever it blocks or becomes blocked (CR 702.45a).
        Keyword.BUSHIDO,
        // N less damage from every source (Lymph Sliver): its holder wins fights it would have lost.
        Keyword.ABSORB,
    )

    private val PROTECTIVE_KEYWORDS = setOf(
        Keyword.HEXPROOF, Keyword.SHROUD, Keyword.INDESTRUCTIBLE, Keyword.PROTECTION,
        Keyword.WARD,
        // "Another target creature you control gains persist until end of turn" (Rhys, the
        // Evermore): the creature comes back when it dies — a death shield, as regeneration is.
        Keyword.PERSIST, Keyword.UNDYING,
        // "Auras attached to permanents you control have umbra armor" (Umbra Mystic): each enchanted
        // permanent survives a destruction by spending an Aura instead — a death shield too.
        Keyword.UMBRA_ARMOR,
    )

    /** The prefix of a scoped protection grant's keyword string — see [keywordTags]. */
    private const val PROTECTION_FROM = "PROTECTION_FROM_"
}
