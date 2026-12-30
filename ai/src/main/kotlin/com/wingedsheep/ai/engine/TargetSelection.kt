package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.EffectWalker
import com.wingedsheep.sdk.scripting.effects.ChangeWordInTextEffect
import com.wingedsheep.engine.handlers.effects.permanent.types.ChangeWordInTextExecutor
import com.wingedsheep.sdk.scripting.effects.DividedDamageEffect
import com.wingedsheep.sdk.scripting.effects.PreventDamageEffect
import com.wingedsheep.engine.handlers.effects.AnnouncedDivision
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.HostAnimation
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.engine.mechanics.AbsorbInstances
import com.wingedsheep.engine.mechanics.combat.CombatDefenders
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ActivationModalTargetContinuation
import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.AttachToChosenHostContinuation
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.StormCopyTargetContinuation
import com.wingedsheep.engine.core.Suspension
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.core.CopyAbilityTargetContinuation
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.engine.core.TriggerModalTargetSelectionContinuation
import com.wingedsheep.engine.core.TriggeredAbilityContinuation
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.legalactions.ModalLegalEnumeration
import com.wingedsheep.engine.legalactions.ModalEnumerationMode
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.legalactions.TargetInfo
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.engine.state.components.player.PlayerLostComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.effects.ModifyStatsEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * Picking targets for a spell or ability without simulating anything.
 *
 * Lifted out of `Strategist` in Phase 7, where it gained a second caller: a rollout
 * ([com.wingedsheep.ai.engine.rollout.PlayoutPolicy]) has to fill targets on every spell it plays
 * and is forbidden from simulating to do it — anything that simulates *inside* a playout makes the
 * playout quadratic. The Strategist still refines the targets it actually commits to by simulation
 * (`chooseCommittedTargets`); this is the heuristic floor both paths start from.
 *
 * The one thing everything here protects is that an action the AI submits is *legal*. Phase 1
 * measured the AI proposing ~0.9 illegal actions per game, 889 of 945 being "No valid targets
 * available", and [fillableRequirements] is where that was fixed.
 */
object TargetSelection {

    /**
     * Heuristic desirability of a target: higher = better. Opponent removal targets rank highest.
     *
     * @param intents Phase 6's card knowledge. On [IntentCatalog.NONE] an opponent's non-creature
     *   permanent falls back to the pre-Phase-6 flat `0.0`.
     */
    fun rank(
        state: GameState,
        entityId: EntityId,
        playerId: EntityId,
        intents: IntentCatalog = IntentCatalog.NONE,
    ): Double {
        val projected = state.projectedState
        val isPlayer = state.getEntity(entityId)?.get<PlayerComponent>() != null
        // A player is its own side: it has no controller, so reading one off the projection
        // scored every player as ours and left "target player" to list order.
        val controller = if (isPlayer) entityId else projected.getController(entityId)
        // CR 810 — a teammate's permanent is not an opponent's, so removal must not rank it as
        // one. In a game without teams this is exactly the old `controller != playerId`.
        val isOpponent = controller != null && state.isOpponentTo(controller, playerId)

        val card = state.getEntity(entityId)?.get<CardComponent>()

        return if (isPlayer) {
            // Player target — prefer opponent
            if (isOpponent) 5.0 else -5.0
        } else if (projected.isCreature(entityId)) {
            val value = if (card != null) {
                BoardPresence.permanentValue(state, projected, entityId, card, intents)
            } else 0.0
            // Opponent creatures: higher value = better target for removal
            // Friendly creatures rank below opponents in this removal-oriented fallback.
            if (isOpponent) value + 10.0 else -value
        } else if (card != null && intents.isEnabled && entityId !in state.getBattlefield()) {
            // A card off the battlefield — in a graveyard, a recursion's or a graveyard hate
            // spell's target — has no board presence to read, and [BoardPresence.permanentValue]
            // priced a creature card there below a land. It is worth what it would be once it
            // lands: [BoardPresence.spellValue]'s printed-stats reading, a land a flat little. It is
            // nobody's permanent, so it keeps the sign of one of ours. An instant or sorcery never
            // lands; in a graveyard it is worth a little more than a land, the dearest most — the
            // best to cast again for free. On the stack it stays unranked.
            -(BoardPresence.spellValue(state, projected, card, playerId, intents)
                ?: when {
                    card.isLand -> OFF_BATTLEFIELD_LAND
                    inAGraveyardOrExile(state, entityId) ->
                        OFF_BATTLEFIELD_SPELL + card.manaValue * OFF_BATTLEFIELD_SPELL_PER_MANA
                    else -> 0.0
                })
        } else if (card != null && intents.isEnabled) {
            // Phase 6. This branch used to be a flat `0.0`, which meant an opponent's Oblivion
            // Ring ranked exactly as high as an untapped Forest and *equally* as high as nothing —
            // the AI could not aim a Disenchant. It is the same shape as the creature branch above:
            // the permanent's board value, with the +10 that keeps any opponent permanent ahead of
            // any of ours.
            val value = BoardPresence.permanentValue(state, projected, entityId, card, intents)
            if (isOpponent) value + 10.0 else -value
        } else {
            0.0
        }
    }

    /**
     * Rank candidates for this action, reading the activated effect rather than its source card.
     * A pure, fixed stat boost wants a friendly creature; removal keeps the usual ranking.
     * Unknown, mixed, granted and multi-requirement abilities keep the existing fallback.
     * Resolve the ability once per action, outside the candidate sorting hot path.
     */
    fun ranker(
        state: GameState,
        action: LegalAction,
        playerId: EntityId,
        intents: IntentCatalog = IntentCatalog.NONE,
        /**
         * [com.wingedsheep.ai.engine.AiProfile.targetPolarityFromEffect]: rank by the polarity
         * [polarities] derives from the effect, for spells and abilities alike, instead of only
         * recognising a fixed stat boost on an activated ability.
         */
        polarityFromEffect: Boolean = false,
    ): (EntityId) -> Double {
        val activation = action.action as? ActivateAbility
        val name = activation?.let { state.getEntity(it.sourceId)?.get<CardComponent>()?.name }
        val ability = if (name != null) intents.activatedAbility(name, activation.abilityId) else null
        if (polarityFromEffect) {
            // An Aura that helps one kind of host and hurts the rest (Sea Legs): each candidate is
            // ranked on its own side — our Pirates as gifts, their non-Pirates as curses — and
            // every candidate on its wrong side behind all of those.
            hostSplitPolarity(state, action, intents)?.let { polarityOf ->
                return { entityId -> sidedRank(state, entityId, playerId, intents, polarityOf(entityId)) }
            }
            // Changing a word does nothing to a target without one: those go last on either side.
            changeableWords(state, action, ability?.effect, intents)?.let { words ->
                return { entityId ->
                    val inert = ChangeWordInTextExecutor.relevantWords(state, entityId).none(words::contains)
                    rank(state, entityId, playerId, intents) - if (inert) NO_CHANGEABLE_WORD else 0.0
                }
            }
            // One polarity per action: a multi-slot action whose slots disagree ("target creature
            // you control fights target creature you don't") reads UNKNOWN here and keeps the
            // removal ranking; [slotRanker] then gives a slot read as beneficial its own order.
            val polarity = polarities(state, action, intents).distinct().singleOrNull()
            if (polarity == TargetPolarity.BENEFICIAL) {
                // An Aura that raises a body on its host (Animate Artifact) is wasted on a permanent it
                // does nothing for: behind every host of ours that gets one, ahead of theirs.
                hostAnimation(state, action, intents)?.let { animation ->
                    return { entityId ->
                        val manaValue = state.getEntity(entityId)?.get<CardComponent>()?.manaValue ?: 0
                        if (animation.raisesBody(state.projectedState, entityId, manaValue) || isTheirs(state, entityId, playerId)) {
                            -rank(state, entityId, playerId, intents)
                        } else 0.0
                    }
                }
                // Our best permanent first, theirs last; ourselves ahead of an opponent.
                return { entityId -> -rank(state, entityId, playerId, intents) }
            }
            if (polarity == TargetPolarity.HARMFUL) {
                val hit = activation?.sourceId?.takeIf {
                    ability != null && CardIntentAnalyzer.exiledCardHitsSource(ability.effect, ability.targetRequirements)
                }
                return { entityId -> harmfulRank(state, entityId, playerId, intents, hit) }
            }
        }
        val effect = ability?.effect as? ModifyStatsEffect
        val requirement = ability?.targetRequirements?.singleOrNull()
        val targetsRequirement = when (val target = effect?.target) {
            is EffectTarget.BoundVariable -> target.name == requirement?.id
            is EffectTarget.ContextTarget -> target.index == 0 && requirement != null
            else -> false
        }
        val power = (effect?.powerModifier as? DynamicAmount.Fixed)?.amount
        val toughness = (effect?.toughnessModifier as? DynamicAmount.Fixed)?.amount
        val beneficial = targetsRequirement && power != null && toughness != null &&
            power >= 0 && toughness >= 0 && (power > 0 || toughness > 0)
        return { entityId ->
            val value = rank(state, entityId, playerId, intents)
            if (beneficial && state.projectedState.isCreature(entityId)) -value else value
        }
    }

    /**
     * The words [action] can replace in its target's text ([ChangeWordInTextEffect]: Alter Reality,
     * Glamerdye, Crystal Spray), or null when it changes none. "Target spell or permanent" is nearly
     * the whole table, and the usual ranking put our creatures and every spell behind the lands, so
     * the few targets the simulation tries left out the Terror to turn off and the protection to turn.
     */
    private fun changeableWords(
        state: GameState,
        action: LegalAction,
        activated: Effect?,
        intents: IntentCatalog,
    ): List<String>? {
        val effect = activated ?: (action.action as? CastSpell)
            ?.takeIf { !it.castFaceDown && it.faceIndex == null && !it.castFused }
            ?.let { state.getEntity(it.cardId)?.get<CardComponent>()?.name }
            ?.let(intents::definition)?.script?.spellEffect
            ?: return null
        val change = EffectWalker.leaves(effect).filterIsInstance<ChangeWordInTextEffect>().firstOrNull() ?: return null
        return ChangeWordInTextExecutor.wordsFor(change.categories)
    }

    /** Puts a target with no word to change behind every target with one, on its own side of the table. */
    private const val NO_CHANGEABLE_WORD = 1000.0

    /**
     * The polarity of each candidate for [action]'s enchant slot, when it casts an Aura whose effect
     * turns on the host's creature or card type ([HostSplit]) — read off the candidate's projected
     * types, so a changeling or a granted type counts. Null for any other action.
     */
    fun hostSplitPolarity(state: GameState, action: LegalAction, intents: IntentCatalog): ((EntityId) -> TargetPolarity)? {
        if (!intents.isEnabled) return null
        val cast = action.action as? CastSpell ?: return null
        if (cast.castFaceDown || cast.faceIndex != null || cast.castFused) return null
        val name = state.getEntity(cast.cardId)?.get<CardComponent>()?.name ?: return null
        val split = intents.spellHostSplit(name) ?: return null
        val projected = state.projectedState
        return { entityId -> split.polarityFor(split.trait.of(projected, entityId)) }
    }

    private fun hostAnimation(state: GameState, action: LegalAction, intents: IntentCatalog): HostAnimation? {
        val cast = action.action as? CastSpell ?: return null
        if (cast.castFaceDown || cast.faceIndex != null || cast.castFused) return null
        val name = state.getEntity(cast.cardId)?.get<CardComponent>()?.name ?: return null
        return intents.spellHostAnimation(name)
    }

    /** [rank] read for a candidate of one-sided [polarity], [RIGHT_SIDE] ahead when it sits on that side. */
    private fun sidedRank(
        state: GameState,
        entityId: EntityId,
        playerId: EntityId,
        intents: IntentCatalog,
        polarity: TargetPolarity,
    ): Double {
        val value = rank(state, entityId, playerId, intents)
        return if (polarity == TargetPolarity.BENEFICIAL) {
            -value + if (isTheirs(state, entityId, playerId)) 0.0 else RIGHT_SIDE
        } else {
            value + if (isOurs(state, entityId, playerId)) 0.0 else RIGHT_SIDE
        }
    }

    /**
     * [rank] for a harmful slot. A card in a graveyard is nobody's permanent, so [rank] orders every
     * one of them least valuable first, whoever owns it — right for our own card, but graveyard hate
     * ("exile target card from a graveyard", Scavenging Ooze; Junktroller's tuck) wants the
     * opponent's best card. An opponent's graveyard card ranks by its value, ahead of all of ours.
     */
    private fun harmfulRank(
        state: GameState, entityId: EntityId, playerId: EntityId, intents: IntentCatalog, hit: EntityId?,
    ): Double {
        val value = rank(state, entityId, playerId, intents)
        val owner = state.getEntity(entityId)?.get<OwnerComponent>()?.playerId ?: return value
        if (entityId !in state.getZone(owner, Zone.GRAVEYARD) || !state.isOpponentTo(owner, playerId)) return value
        // Keep a safe enemy target first even when the search can simulate only one candidate.
        val safe = hit != null && !exiledCardKills(state, entityId, hit, intents)
        return -value + OPPONENT_GRAVEYARD_CARD + if (safe) RIGHT_SIDE else 0.0
    }

    private fun exiledCardKills(state: GameState, card: EntityId, source: EntityId, intents: IntentCatalog): Boolean {
        val projected = state.projectedState
        if (projected.hasKeyword(source, Keyword.INDESTRUCTIBLE)) return false
        val power = intents.predicates?.amounts?.offBattlefieldStat(state, card, true, projected) ?: return false
        val damage = power - AbsorbInstances.total(state, projected, source)
        if (damage <= 0) return false
        if (state.getEntity(card)?.get<CardComponent>()?.baseKeywords?.contains(Keyword.DEATHTOUCH) == true) return true
        val marked = state.getEntity(source)?.get<DamageComponent>()?.amount ?: 0
        return damage + marked >= (projected.getToughness(source) ?: return false)
    }

    /** Puts an opponent's graveyard card ahead of ours in [harmfulRank], as [rank]'s +10 does for permanents. */
    private const val OPPONENT_GRAVEYARD_CARD = 10.0

    /** Puts every right-side candidate of a [hostSplitPolarity] slot ahead of every wrong-side one. */
    private const val RIGHT_SIDE = 1_000.0

    /**
     * Whether [entityId] is a permanent on our side whose "you can't win the game / your opponents
     * can't lose the game" (Abyssal Persecutor — [IntentTag.GAME_END_DENIAL]) is all that keeps an
     * opponent already at 0 or less life, or at the poison threshold, in the game. Destroying,
     * bouncing or exiling it is then no harm to us: the state-based action that follows its leaving
     * can end the game in our favour.
     *
     * Only [aimsOnlyAtTheWrongSide] reads it: such a harmful slot is no longer vetoed, and the
     * simulation judges what the effect does to the permanent — a Murder that wins the game beats
     * a Shock that only dents our own 6/6, and a second denier (their Platinum Angel) shows up as
     * no win at all. The opponent check runs first, so no intents are read while every opponent is
     * alive.
     */
    fun holdsOffOurWin(state: GameState, entityId: EntityId, playerId: EntityId, intents: IntentCatalog): Boolean {
        if (!intents.isEnabled) return false
        val poisonThreshold = (state.format as? Format.TwoHeadedGiant)?.poisonThreshold ?: 10
        val opponentIsOut = state.getOpponents(playerId).any { opponent ->
            val player = state.getEntity(opponent) ?: return@any false
            !player.has<PlayerLostComponent>() &&
                ((player.get<LifeTotalComponent>() != null && state.lifeTotal(opponent) <= 0) ||
                    state.teamPoison(opponent) >= poisonThreshold)
        }
        if (!opponentIsOut || entityId !in state.getBattlefield() || sideOf(state, entityId, playerId) != Side.OURS) return false
        val container = state.getEntity(entityId) ?: return false
        val name = container.get<CardComponent>()?.name ?: return false
        return intents.forPermanent(container, name, entrySpent = true).any { IntentTag.GAME_END_DENIAL in it.tags }
    }

    /**
     * The ranking for one slot of a multi-slot action. [ranker] reads one polarity per action, so
     * a slot whose own reading is [TargetPolarity.BENEFICIAL] beside a harmful one ("target creature
     * you control deals damage equal to its power to target creature you don't control") would
     * keep the removal ranking, which orders our own creatures worst first. That slot ranks our
     * best first instead; every other slot, and an action's only slot, keeps [actionRanker].
     */
    fun slotRanker(
        state: GameState,
        playerId: EntityId,
        intents: IntentCatalog,
        actionRanker: (EntityId) -> Double,
        slotPolarities: List<TargetPolarity>,
        index: Int,
    ): (EntityId) -> Double =
        if (slotPolarities.size > 1 && slotPolarities.getOrNull(index) == TargetPolarity.BENEFICIAL) { entityId -> -rank(state, entityId, playerId, intents) }
        else actionRanker

    /**
     * [TargetPolarity] of each of [action]'s target slots, in [targetInfosFor] order — or empty
     * when it cannot be read: no card knowledge, a choose-N modal spell whose modes are not yet
     * chosen, a face-down cast, or a definition whose requirements do not line up one-to-one with the slots
     * the enumerator offered. Empty means UNKNOWN everywhere, never "no targets".
     */
    fun polarities(state: GameState, action: LegalAction, intents: IntentCatalog): List<TargetPolarity> {
        if (!intents.isEnabled || action.modalEnumeration != null) return emptyList()
        val read = when (val base = action.action) {
            is CastSpell -> if (base.castFaceDown) emptyList()
                else state.getEntity(base.cardId)?.get<CardComponent>()?.name?.let { name ->
                    val transformed = castsTransformed(state, base)
                    // A choose-one modal (or tiered) spell is offered once per mode, with that
                    // mode pre-chosen: its slots are the mode's, and the card has none of its own.
                    if (base.chosenModes.isNotEmpty() && base.faceIndex == null && !base.castFused) {
                        intents.spellModeTargetPolarities(name, base.chosenModes, transformed)
                    } else {
                        intents.spellTargetPolarities(name, transformed, base.faceIndex, base.castFused)
                    }
                }.orEmpty().let { printed ->
                    // Awaken (CR 702.113b) appends "target land you control" after the printed
                    // slots, and puts +1/+1 counters on it — a slot that helps its target.
                    if (base.useAlternativeCost && base.alternativeCostType == AlternativeCostType.AWAKEN) {
                        printed + TargetPolarity.BENEFICIAL
                    } else printed
                }
            is ActivateAbility -> state.getEntity(base.sourceId)?.get<CardComponent>()?.name
                ?.let { intents.abilityTargetPolarities(it, base.abilityId) }.orEmpty()
            else -> emptyList()
        }
        val slots = (targetInfosFor(action) ?: autoSelectedPlayerSlot(action))?.size ?: return emptyList()
        return if (read.size == slots) read else emptyList()
    }

    /**
     * Whether [cast] puts its card on the stack **back face up**, so the spell's targets and
     * abilities are the back face's: a disturb cast (Mischievous Catgeist as Catlike Curiosity), a
     * modal DFC's back face, or a "cast it transformed" permission. Mirrors the engine's own
     * transformed-face routing in `CastSpellHandler`.
     */
    private fun castsTransformed(state: GameState, cast: CastSpell): Boolean {
        if (cast.useAlternativeCost && cast.alternativeCostType in TRANSFORMED_ALT_COSTS) return true
        return state.mayPlayPermissions.any {
            it.castTransformed && it.controllerId == cast.playerId && cast.cardId in it.cardIds
        }
    }

    private val TRANSFORMED_ALT_COSTS = setOf(AlternativeCostType.DISTURB, AlternativeCostType.MODAL_BACK_FACE)

    /**
     * Whether [action] has a mandatory target slot whose **every** legal target is on the wrong side
     * of the table for what the effect does to it — a Blossombind with only our own creatures to
     * enchant, a Prohibit with only our own spell on the stack, a Giant Growth with only theirs.
     *
     * Such an action can only be cast *at* us, so it is not a candidate: the right play is to hold
     * the card. The leaf score cannot be trusted to say so on its own — Prohibit at a spell above
     * its mana-value cap resolves to nothing, and nothing is exactly what a one-ply evaluator fails
     * to price against keeping the card.
     *
     * An optional slot never vetoes: it can be left empty. A target whose side cannot be read (an
     * ownerless object) is never "wrong", so one of those anywhere keeps the action.
     *
     * An activated ability that acts on the permanent its source is attached to is aimed the same
     * way, with no slot to fill: Strands of Undeath's "{B}: Regenerate enchanted creature" while it
     * enchants an opponent's creature only ever spends our mana on their board.
     */
    fun aimsOnlyAtTheWrongSide(
        state: GameState,
        action: LegalAction,
        playerId: EntityId,
        intents: IntentCatalog,
    ): Boolean {
        if (actsOnTheWrongSideOfItsHost(state, action, playerId, intents)) return true
        // Sea Legs with only our non-Pirates and their Pirates to enchant helps nobody we want helped.
        hostSplitPolarity(state, action, intents)?.let { polarityOf ->
            val info = targetInfosFor(action)?.singleOrNull() ?: return false
            return info.minTargets > 0 && info.validTargets.isNotEmpty() && info.validTargets.all { id ->
                when (polarityOf(id)) {
                    TargetPolarity.HARMFUL -> sideOf(state, id, playerId) == Side.OURS && !holdsOffOurWin(state, id, playerId, intents)
                    TargetPolarity.BENEFICIAL -> sideOf(state, id, playerId) == Side.THEIRS
                    TargetPolarity.FLEXIBLE, TargetPolarity.UNKNOWN -> false
                }
            }
        }
        val polarities = polarities(state, action, intents)
        if (polarities.isEmpty()) return false
        val infos = targetInfosFor(action) ?: autoSelectedPlayerSlot(action) ?: return false
        val taken by lazy(LazyThreadSafetyMode.NONE) { takenSlots(state, action, intents) }
        return infos.zip(polarities).withIndex().any { (index, slot) ->
            val (info, polarity) = slot
            info.minTargets > 0 && info.validTargets.isNotEmpty() && when (polarity) {
                TargetPolarity.HARMFUL -> info.validTargets.all {
                    sideOf(state, it, playerId) == Side.OURS && !holdsOffOurWin(state, it, playerId, intents)
                }
                TargetPolarity.BENEFICIAL -> info.validTargets.all { sideOf(state, it, playerId, index in taken) == Side.THEIRS }
                TargetPolarity.FLEXIBLE, TargetPolarity.UNKNOWN -> false
            }
        }
    }

    /**
     * The one slot of an action the enumerator already aimed: a single player requirement with a
     * single legal player is offered with that player chosen and no target info at all. That player
     * is the slot's only legal target, so the wrong-side check still applies — Psychic Transfer with
     * the opponent behind Leyline of Sanctity is offered pre-aimed at ourselves.
     */
    private fun autoSelectedPlayerSlot(action: LegalAction): List<TargetInfo>? {
        if (action.targetRequirements != null || action.validTargets != null) return null
        val targets = when (val base = action.action) {
            is CastSpell -> base.targets
            is ActivateAbility -> base.targets
            else -> return null
        }
        val player = (targets.singleOrNull() as? ChosenTarget.Player)?.playerId ?: return null
        return listOf(TargetInfo(index = 0, description = "", minTargets = 1, maxTargets = 1, validTargets = listOf(player), targetZone = null))
    }

    private fun actsOnTheWrongSideOfItsHost(
        state: GameState,
        action: LegalAction,
        playerId: EntityId,
        intents: IntentCatalog,
    ): Boolean {
        if (!intents.isEnabled) return false
        val activation = action.action as? ActivateAbility ?: return false
        val source = state.getEntity(activation.sourceId) ?: return false
        val host = source.get<AttachedToComponent>()?.targetId ?: return false
        val name = source.get<CardComponent>()?.name ?: return false
        return when (intents.abilityHostPolarity(name, activation.abilityId)) {
            TargetPolarity.HARMFUL -> sideOf(state, host, playerId) == Side.OURS
            TargetPolarity.BENEFICIAL -> sideOf(state, host, playerId) == Side.THEIRS
            TargetPolarity.FLEXIBLE, TargetPolarity.UNKNOWN -> false
        }
    }

    /**
     * [TargetPolarity] of each requirement of [decision], indexed by
     * [com.wingedsheep.engine.core.TargetRequirementInfo.index] — read off the continuation that
     * asked it, when that continuation carries the effect the targets are for: a triggered ability
     * being put on the stack ([TriggeredAbilityContinuation]), or one mode of a modal triggered
     * ability ([TriggerModalTargetSelectionContinuation] — Proud Pack-Rhino's "put a shield counter
     * on target permanent"), or one mode of a modal activated ability
     * ([ActivationModalTargetContinuation] — Kargan Intimidator's "target creature becomes a Coward",
     * read against the source card so its own "Cowards can't block Warriors" names the side), or a
     * copy's new targets ([StormCopyTargetContinuation] — Fork, a
     * storm copy; the ability-copy continuations — Lithoform Engine, Echo). Empty — UNKNOWN everywhere — for any other question, and for a
     * trigger whose dependent targets are asked one slot at a time.
     */
    fun decisionPolarities(
        state: GameState,
        decision: ChooseTargetsDecision,
        intents: IntentCatalog,
    ): Map<Int, TargetPolarity> {
        if (!intents.isEnabled) return emptyMap()
        val suspension = state.peekContinuation() as? Suspension ?: return emptyMap()
        if (suspension.question.id != decision.id) return emptyMap()
        val read = when (val answer = suspension.answer) {
            is TriggeredAbilityContinuation ->
                if (answer.sequentialTargets != null) emptyList()
                else intents.effectTargetPolarities(answer.effect, answer.targetRequirements, answer.sourceName)
            is TriggerModalTargetSelectionContinuation -> {
                val mode = answer.chosenModeIndices.getOrNull(answer.currentOrdinal)
                    ?.let(answer.modes::getOrNull)
                if (mode == null) emptyList()
                else intents.effectTargetPolarities(mode.effect, mode.targetRequirements)
            }
            is ActivationModalTargetContinuation -> {
                val mode = answer.selectedIndices.getOrNull(answer.ordinal)?.let(answer.modal.modes::getOrNull)
                val name = state.getEntity(answer.action.sourceId)?.get<CardComponent>()?.name
                if (mode == null) emptyList()
                else intents.effectTargetPolarities(mode.effect, mode.targetRequirements, name)
            }
            // "Choose new targets for the copy" (Fork, Double Major, a storm copy; Lithoform Engine,
            // Echo copying an ability): the copy is ours, so each slot wants what the copied effect
            // does to it — the copy of their Shock at their creature, of their Giant Growth on ours.
            is StormCopyTargetContinuation -> answer.spellEffect?.let {
                copySlots(intents.effectTargetPolarities(it, answer.spellTargetRequirements, answer.spellName),
                    answer.spellTargetRequirements, decision.targetRequirements.size)
            } ?: emptyList()
            // "Attach this Aura to another instant card in a graveyard" (Spellweaver Volute): the new
            // host is picked for what the Aura does with it, as the one it was cast on was. An Aura
            // moved between permanents keeps the open reading its simulation settles.
            is AttachToChosenHostContinuation -> graveyardAuraName(state, answer, intents)
                ?.let(intents::spellTargetPolarities).orEmpty()
            is CopyAbilityTargetContinuation -> abilityCopySlots(state, answer.abilityEntityId, answer.targetRequirements, decision, intents)
            else -> emptyList()
        }
        return decision.targetRequirements.mapNotNull { req ->
            read.getOrNull(req.index)?.let { req.index to it }
        }.toMap()
    }

    /**
     * The size of the prevention shield a triggered ability divides among the targets [decision]
     * asks for (Angel of Salvation), or null when it divides none.
     */
    fun dividedPreventionPool(state: GameState, decision: ChooseTargetsDecision, intents: IntentCatalog): Int? =
        dividedPool<PreventDamageEffect>(state, decision, intents)

    /** The damage a triggered ability divides among the targets [decision] asks for (Magmatic Core), or null. */
    fun dividedDamagePool(state: GameState, decision: ChooseTargetsDecision, intents: IntentCatalog): Int? =
        dividedPool<DividedDamageEffect>(state, decision, intents)

    /** The amount the engine will divide, should the trigger [decision] is for announce a division of kind [E]. */
    private inline fun <reified E : Effect> dividedPool(
        state: GameState,
        decision: ChooseTargetsDecision,
        intents: IntentCatalog,
    ): Int? {
        val suspension = state.peekContinuation() as? Suspension ?: return null
        if (suspension.question.id != decision.id) return null
        val trigger = suspension.answer as? TriggeredAbilityContinuation ?: return null
        val division = AnnouncedDivision.of(trigger.effect) as? E ?: return null
        val amounts = intents.predicates?.amounts ?: return null
        val context = EffectContext.forTriggeredAbility(trigger.onStack(), emptyList(), emptyList()).forAbilityResolution(state)
        return AnnouncedDivision.total(state, division, context, amounts)
    }

    private fun abilityCopySlots(
        state: GameState,
        abilityId: EntityId,
        requirements: List<TargetRequirement>,
        decision: ChooseTargetsDecision,
        intents: IntentCatalog,
    ): List<TargetPolarity> {
        val ability = state.getEntity(abilityId) ?: return emptyList()
        val effect = ability.get<ActivatedAbilityOnStackComponent>()?.effect
            ?: ability.get<TriggeredAbilityOnStackComponent>()?.effect
            ?: return emptyList()
        return copySlots(intents.effectTargetPolarities(effect, requirements), requirements, decision.targetRequirements.size)
    }

    /**
     * Per-requirement [polarities] spread over a copy prompt's [slots]: the prompt asks one slot
     * per original target, so a requirement for two targets covers two slots, the last requirement
     * whatever is left — the alignment the engine's copy prompt uses. Unread when they don't line up.
     */
    private fun copySlots(polarities: List<TargetPolarity>, requirements: List<TargetRequirement>, slots: Int): List<TargetPolarity> {
        if (polarities.size != requirements.size) return emptyList()
        if (slots == requirements.size) return polarities
        var left = slots
        return requirements.indices.flatMap { group ->
            val covered = if (group == requirements.lastIndex) left else minOf(requirements[group].count, left)
            left -= covered
            List(covered.coerceAtLeast(0)) { polarities[group] }
        }.takeIf { it.size == slots } ?: emptyList()
    }

    /**
     * What slot [index] of a spell copy's "choose new targets" question keeps when left empty: the
     * original spell's target in that slot (CR 707.10c). Null for any other question, or when the
     * original is gone.
     */
    fun keptCopyTarget(state: GameState, decision: ChooseTargetsDecision, index: Int): EntityId? {
        val suspension = state.peekContinuation() as? Suspension ?: return null
        if (suspension.question.id != decision.id) return null
        val copy = suspension.answer as? StormCopyTargetContinuation ?: return null
        return when (val kept = state.getEntity(copy.sourceId)?.get<TargetsComponent>()?.targets?.getOrNull(index)) {
            is ChosenTarget.Player -> kept.playerId
            is ChosenTarget.Permanent -> kept.entityId
            is ChosenTarget.Card -> kept.cardId
            is ChosenTarget.Spell -> kept.spellEntityId
            null -> null
        }
    }

    /**
     * The first [limit] of [ranked] worth simulating for a slot of [polarity] — except that a slot
     * whose effect can work on either side ([TargetPolarity.FLEXIBLE], [TargetPolarity.UNKNOWN], or no reading) takes
     * the sides in turn, best of each first, so the simulation always gets to compare our best
     * candidate with theirs.
     *
     * [ranked] is ordered by a removal-oriented ranking that puts every opposing permanent ahead
     * of every one of ours. Cut straight to the top few, an unread slot would never be *tried* on
     * our side: the simulation that could tell a gift from a curse only ever saw curses' targets.
     * One candidate per side is kept even when [limit] is smaller, since a single candidate is no
     * comparison at all. A slot with a read polarity keeps the plain cut — its pool is already the
     * right side.
     */
    fun simulationCandidates(
        state: GameState,
        ranked: List<EntityId>,
        limit: Int,
        playerId: EntityId,
        polarity: TargetPolarity?,
    ): List<EntityId> {
        if (polarity == TargetPolarity.BENEFICIAL || polarity == TargetPolarity.HARMFUL) return ranked.take(limit)
        // groupBy keeps first-appearance order, so the top-ranked candidate's side leads.
        val sides = ranked.groupBy { sideOf(state, it, playerId) }.values.map { ArrayDeque(it) }
        if (sides.size < 2) return ranked.take(limit)
        val interleaved = ArrayList<EntityId>(ranked.size)
        while (interleaved.size < ranked.size) {
            for (side in sides) side.removeFirstOrNull()?.let(interleaved::add)
        }
        return interleaved.take(maxOf(limit, sides.size))
    }

    /**
     * Whether [entityId] sits on our side of the table for [playerId] — the side a
     * [TargetPolarity.BENEFICIAL] slot wants. A teammate's permanent is ours (CR 810).
     */
    fun isOurs(state: GameState, entityId: EntityId, playerId: EntityId, taken: Boolean = false): Boolean =
        sideOf(state, entityId, playerId, taken) == Side.OURS

    /** Whether [entityId] sits on an opponent's side for [playerId]. */
    fun isTheirs(state: GameState, entityId: EntityId, playerId: EntityId, taken: Boolean = false): Boolean =
        sideOf(state, entityId, playerId, taken) == Side.THEIRS

    private enum class Side { OURS, THEIRS, NEITHER }

    /**
     * Which side of the table [entityId] sits on for [playerId]: a player is its own side, a
     * permanent its projected controller's, and a spell on the stack its caster's (the projection
     * covers the battlefield only, so the stack falls back to [ControllerComponent]). A teammate
     * is ours (CR 810).
     *
     * [taken]: the slot's effect puts its graveyard or exiled card under our control whoever owns it
     * ([takenSlots]), so a card in any graveyard or in exile is ours to take.
     */
    private fun sideOf(state: GameState, entityId: EntityId, playerId: EntityId, taken: Boolean = false): Side {
        if (taken && inAGraveyardOrExile(state, entityId)) return Side.OURS
        val controller = when {
            state.getEntity(entityId)?.get<PlayerComponent>() != null -> entityId
            else -> state.projectedState.getController(entityId)
                ?: state.getEntity(entityId)?.get<ControllerComponent>()?.playerId
        } ?: return Side.NEITHER
        return when {
            controller == playerId || controller in state.teamOf(playerId) -> Side.OURS
            state.isOpponentTo(controller, playerId) -> Side.THEIRS
            else -> Side.NEITHER
        }
    }

    private fun inAGraveyardOrExile(state: GameState, entityId: EntityId): Boolean {
        val owner = state.getEntity(entityId)?.get<OwnerComponent>()?.playerId ?: return false
        return entityId in state.getZone(owner, Zone.GRAVEYARD) || entityId in state.getZone(owner, Zone.EXILE)
    }

    /**
     * The target slots of [action], in [targetInfosFor] order, whose graveyard card comes under our
     * control whoever owns it — Rise from the Grave, Boneyard Parley, or a cast out of an opponent's
     * graveyard (Tinybones). Read for a plain cast and a
     * printed activated ability; empty for anything else (a modal, face-down, split, fused or
     * transformed cast), which keeps the owner-sided reading.
     */
    fun takenSlots(state: GameState, action: LegalAction, intents: IntentCatalog): Set<Int> =
        readSlots(state, action, intents, intents::spellTakenSlots, intents::abilityTakenSlots)

    /**
     * The target slots of [action] that matter only for a creature able to block
     * ([IntentCatalog.spellBlockerSlots]), read for the same actions as [takenSlots].
     */
    fun blockerSlots(state: GameState, action: LegalAction, intents: IntentCatalog): Set<Int> =
        readSlots(state, action, intents, intents::spellBlockerSlots, intents::abilityBlockerSlots)

    private fun readSlots(
        state: GameState,
        action: LegalAction,
        intents: IntentCatalog,
        ofSpell: (String) -> Set<Int>,
        ofAbility: (String, AbilityId) -> Set<Int>,
    ): Set<Int> {
        if (!intents.isEnabled || action.modalEnumeration != null) return emptySet()
        return when (val base = action.action) {
            is CastSpell -> {
                if (base.castFaceDown || base.faceIndex != null || base.castFused || base.chosenModes.isNotEmpty() ||
                    castsTransformed(state, base)) return emptySet()
                state.getEntity(base.cardId)?.get<CardComponent>()?.name?.let(ofSpell).orEmpty()
            }
            is ActivateAbility -> state.getEntity(base.sourceId)?.get<CardComponent>()?.name
                ?.let { ofAbility(it, base.abilityId) }.orEmpty()
            else -> emptySet()
        }
    }

    /**
     * [takenSlots] for a triggered ability's target decision ("when this enters, put target creature
     * card from a graveyard onto the battlefield under your control"), keyed by requirement index
     * as [decisionPolarities] is.
     */
    fun decisionTakenSlots(state: GameState, decision: ChooseTargetsDecision, intents: IntentCatalog): Set<Int> {
        if (!intents.isEnabled) return emptySet()
        val suspension = state.peekContinuation() as? Suspension ?: return emptySet()
        if (suspension.question.id != decision.id) return emptySet()
        return when (val answer = suspension.answer) {
            is TriggeredAbilityContinuation ->
                if (answer.sequentialTargets != null) emptySet()
                else intents.effectTakenSlots(answer.effect, answer.targetRequirements)
            is TriggerModalTargetSelectionContinuation ->
                answer.chosenModeIndices.getOrNull(answer.currentOrdinal)?.let(answer.modes::getOrNull)
                    ?.let { intents.effectTakenSlots(it.effect, it.targetRequirements) }.orEmpty()
            is AttachToChosenHostContinuation -> graveyardAuraName(state, answer, intents)
                ?.let(intents::spellTakenSlots).orEmpty()
            // A copy's slots are re-aligned by [copySlots]; a copied reanimation keeps the owner-sided reading.
            else -> emptySet()
        }
    }

    /** [blockerSlots] for a triggered ability's target decision, keyed by requirement index. */
    fun decisionBlockerSlots(state: GameState, decision: ChooseTargetsDecision, intents: IntentCatalog): Set<Int> {
        val suspension = state.peekContinuation() as? Suspension ?: return emptySet()
        if (suspension.question.id != decision.id) return emptySet()
        val trigger = suspension.answer as? TriggeredAbilityContinuation ?: return emptySet()
        return if (trigger.sequentialTargets != null) emptySet()
        else intents.effectBlockerSlots(trigger.effect, trigger.targetRequirements)
    }

    /**
     * [candidates] of a slot that matters only for a creature able to block ([blockerSlots]), without
     * the opposing creatures that could not block our side's attack: tapped, unable to block, or under
     * a player we are not attacking. Before attackers are declared that is a player we may not attack.
     *
     * Everything stays when it isn't our turn, once blocks are past, or when no candidate could block —
     * and in a slot that needs several targets ([minTargets]), which the blockers alone may not fill.
     */
    fun withoutNonBlockers(
        state: GameState,
        candidates: List<EntityId>,
        minTargets: Int,
        playerId: EntityId,
        intents: IntentCatalog,
    ): List<EntityId> {
        val active = state.activePlayerId ?: return candidates
        if (minTargets > 1 || state.step >= Step.DECLARE_BLOCKERS || playerId !in state.sharedTurnTeam(active)) return candidates
        val declared = state.step == Step.DECLARE_ATTACKERS
        val defenders = if (declared) CombatDefenders.defendingPlayers(state)
        else state.sharedTurnTeam(active).flatMap(state::attackableOpponents).flatMapTo(HashSet(), state::sharedTurnTeam)
        val projected = state.projectedState
        fun couldBlock(id: EntityId): Boolean {
            val controller = projected.getController(id) ?: return false
            return controller in defenders && !projected.cantBlock(id) &&
                state.getEntity(id)?.has<TappedComponent>() != true &&
                (!declared || intents.canBlockAny(state, id, CombatDefenders.blockableAttackers(state, controller)))
        }
        val theirs = candidates.filter { projected.isCreature(it) && isTheirs(state, it, playerId) }
        val nonBlockers = theirs.filterNotTo(HashSet(), ::couldBlock)
        return if (nonBlockers.size == theirs.size) candidates else candidates.filterNot(nonBlockers::contains)
    }

    /** The single Aura being attached anew, when its enchant slot takes a graveyard card; else null. */
    private fun graveyardAuraName(state: GameState, move: AttachToChosenHostContinuation, intents: IntentCatalog): String? =
        move.attachmentIds.singleOrNull()
            ?.let { state.getEntity(it)?.get<CardComponent>()?.name }
            ?.takeIf { intents.spellTakenSlots(it).isNotEmpty() }

    /**
     * For spells/abilities that require target selection, fill in heuristic
     * targets so the action can actually resolve.
     *
     * Pure stat-boosting activated abilities prefer high-value friendly creatures.
     * Other actions keep the removal-oriented ranking: high-value opposing creatures first.
     *
     * This is the cheap path — one heuristic target per requirement, no simulation. The action the
     * Strategist actually commits routes through `chooseCommittedTargets`, which refines it.
     */
    fun fillHeuristically(
        state: GameState,
        action: LegalAction,
        playerId: EntityId,
        fillPartialRequirements: Boolean,
        intents: IntentCatalog = IntentCatalog.NONE,
        /** See [ranker]'s parameter of the same name. */
        polarityFromEffect: Boolean = false,
    ): GameAction {
        action.modalEnumeration?.let {
            return fillModalHeuristically(state, action, playerId, intents)
        }
        if (!action.requiresTargets) return action.action
        // Only CastSpell and ActivateAbility carry a `targets` list the AI fills in. A targeted
        // activated ability (e.g. "{4}{R}, Sacrifice: deal 3 damage to target") that isn't handled
        // here is submitted with no target, rejected by the engine ("requires a target"), and the
        // AI re-picks it forever — an infinite loop.
        val baseAction = action.action
        if (targetsAlreadyFilled(baseAction) != false) return action.action
        val targetInfos = fillableRequirements(action, fillPartialRequirements) ?: return action.action

        val rankTarget = ranker(state, action, playerId, intents, polarityFromEffect)
        val slotPolarities = if (polarityFromEffect) polarities(state, action, intents) else emptyList()
        val taken = if (polarityFromEffect) takenSlots(state, action, intents) else emptySet()
        val blockers = if (polarityFromEffect) blockerSlots(state, action, intents) else emptySet()
        val chosenTargets = mutableListOf<ChosenTarget>()
        val chosenIds = mutableSetOf<EntityId>()
        // How many targets each slot took, kept so a slot left empty *by choice* ahead of a filled
        // one can be announced explicitly — see [applyTargets].
        val counts = mutableListOf<Int>()
        fun finish() = applyTargets(baseAction, chosenTargets, groupCountsFor(action, counts))
        for ((index, info) in targetInfos.withIndex()) {
            val candidates = info.validTargetsByPrefix?.get(chosenTargets.joinToString(",") { it.toEntityId().toString() })
                ?: if (info.validTargetsByPrefix == null) info.validTargets else emptyList()
            val available = if (info.mustDifferFromEarlier) {
                candidates.filterNot(chosenIds::contains)
            } else {
                candidates
            }
            // Nothing left for this slot. [fillableRequirements] guarantees `validTargets` is not
            // empty, so the only way here is an "other target" requirement (CR 601.2c) whose every
            // legal target was already spent on an earlier slot: Mabel's Mettle's "up to one *other*
            // target creature" with a single creature on the board. The enumerator cannot know which
            // target the earlier slot will take, so it offers that creature for both.
            //
            // Targets are submitted as one flat list sliced back by max counts, so only *trailing*
            // slots may be left empty — filling around a hole would silently re-attribute every
            // later target. When the rest is optional the prefix is a legal list; otherwise there is
            // no legal list at all and the action goes back unfilled, for the caller's simulation
            // (or the engine) to reject. Either beats `first()` on an empty list, which is what this
            // used to do — an `?: available.first()` that could only ever run when `available` was
            // empty, and so could only ever throw.
            val worth = worthTargeting(state, info, available, playerId, slotPolarities.getOrNull(index), index in taken)
                .let {
                    // A target the rules make us name (a Flagbearer) stays, able to block or not.
                    if (index in blockers && info.requiredTargets == null) withoutNonBlockers(state, it, info.minTargets, playerId, intents)
                    else it
                }
            if (worth.isEmpty() && available.isNotEmpty()) {
                // An optional slot whose every candidate is on the wrong side: leave it empty.
                counts += 0
                continue
            }
            // A required target in an earlier slot satisfies the whole announcement. An
            // optional slot may be skipped if it would force a target we don't want.
            val required = info.requiredTargets
            val slot = if (required != null && targetInfos.any { it.requiredTargets?.any(chosenIds::contains) == true })
                info.copy(requiredTargets = null) else info
            if (slot.requiredTargets != null && slot.minTargets == 0 &&
                slot.requiredTargets.orEmpty().any(available::contains) && slot.requiredTargets.orEmpty().none(worth::contains)) {
                counts += 0
                continue
            }
            val picks = pick(state, slot, worth, slotRanker(state, playerId, intents, rankTarget, slotPolarities, index))
            if (picks.isEmpty()) {
                return if (targetInfos.drop(index).all { it.minTargets == 0 }) {
                    finish()
                } else {
                    action.action
                }
            }
            // A mandatory multi-target slot the board can't fill (two creatures controlled by
            // different players, with every creature under one player) has no legal list.
            if (picks.size < info.minTargets) return action.action
            picks.forEach { chosenTargets += toChosenTarget(state, info, it, playerId) }
            chosenIds += picks
            counts += picks.size
        }
        return finish()
    }

    /**
     * The candidates worth putting in [info]'s slot. A mandatory slot keeps them all — it has to
     * take *something*, and the ranker already orders the least bad first. An **optional** slot
     * ("up to one target creature", CR 601.2c lets it hold none) of known [polarity] drops every
     * candidate on the wrong side of the table: a +1/+1 counter is not put on an opponent's
     * creature, nor a "destroy" aimed at our own permanent, just because the slot is there. Empty
     * means the slot is best left empty — Tam's Resistance cast for its Empower Jace alone.
     */
    fun worthTargeting(
        state: GameState,
        info: TargetInfo,
        candidates: List<EntityId>,
        playerId: EntityId,
        polarity: TargetPolarity?,
        /** The slot's graveyard card comes under our control whoever owns it — see [takenSlots]. */
        taken: Boolean = false,
    ): List<EntityId> {
        if (info.minTargets > 0) return candidates
        return when (polarity) {
            TargetPolarity.BENEFICIAL -> candidates.filterNot { isTheirs(state, it, playerId, taken) }
            TargetPolarity.HARMFUL -> candidates.filterNot { isOurs(state, it, playerId) }
            TargetPolarity.FLEXIBLE, TargetPolarity.UNKNOWN, null -> candidates
        }
    }

    /**
     * Explicit per-requirement target counts for [action] when [counts] leaves a slot empty ahead
     * of a filled one, else null (let the engine infer the split, as it always has). The engine
     * reads the flat target list greedily, earliest group fullest — so with "up to one target
     * creature gets +2/+2" skipped and "up to one target creature gets -2/-2" aimed at their
     * creature, an unannounced split would hand their creature the pump.
     */
    fun groupCountsFor(action: LegalAction, counts: List<Int>): List<Int>? {
        val hole = counts.withIndex().any { (i, n) -> n == 0 && counts.drop(i + 1).any { it > 0 } }
        if (!hole) return null
        val slots = targetInfosFor(action)?.size ?: return null
        return counts + List(maxOf(0, slots - counts.size)) { 0 }
    }

    private fun fillModalHeuristically(
        state: GameState,
        action: LegalAction,
        playerId: EntityId,
        intents: IntentCatalog,
    ): GameAction {
        val cast = action.action as? CastSpell ?: return action.action
        val modal = action.modalEnumeration ?: return cast
        val modes = modal.modes.filter { it.available }.take(modal.chooseCount)
        if (modes.size < modal.minChooseCount) return cast
        val orderedTargets = modes.map { mode ->
            modeTargetVariants(state, cast, mode, playerId, intents, perSide = false).firstOrNull() ?: return cast
        }
        return castWithModes(state, cast, modal, modes, orderedTargets)
    }

    /**
     * The mode selections a choose-N modal [modal] can be cast with, most modes first, at most
     * [cap] of them: every combination of its available modes (a multiset when the same mode may
     * be chosen more than once, CR 700.2d) of each size from `chooseCount` down to
     * `minChooseCount`. Choose two of four is six selections; the cap only bites on a wide
     * "choose one or more", whose smaller selections are dropped first.
     */
    fun modeSelections(modal: ModalLegalEnumeration, cap: Int): List<List<ModalEnumerationMode>> {
        val available = modal.modes.filter { it.available }
        val result = mutableListOf<List<ModalEnumerationMode>>()
        fun extend(from: Int, size: Int, prefix: List<ModalEnumerationMode>) {
            if (result.size >= cap) return
            if (prefix.size == size) {
                result += prefix
                return
            }
            for (i in from until available.size) {
                extend(if (modal.allowRepeat) i else i + 1, size, prefix + available[i])
                if (result.size >= cap) return
            }
        }
        for (size in modal.chooseCount downTo maxOf(1, modal.minChooseCount)) extend(0, size, emptyList())
        return result
    }

    /**
     * Target lists worth trying for one [mode] of [cast], best first. Each slot is ranked by the
     * polarity the mode's own effect gives it — "target player draws two cards" wants us, "deals 2
     * damage to each creature target player controls" wants them — so the first list is the
     * heuristic pick. With [perSide], a slot whose polarity can't be read also offers the best
     * candidate of the other side ([simulationCandidates]), for a simulation to tell apart.
     * Empty when a mandatory slot has nothing to take.
     */
    fun modeTargetVariants(
        state: GameState,
        cast: CastSpell,
        mode: ModalEnumerationMode,
        playerId: EntityId,
        intents: IntentCatalog,
        perSide: Boolean,
        limit: Int = MODE_TARGET_VARIANTS,
    ): List<List<ChosenTarget>> {
        val requirements = mode.targetRequirements
        val read = if (!intents.isEnabled) emptyList() else state.getEntity(cast.cardId)?.get<CardComponent>()?.name
            ?.let { intents.spellModeTargetPolarities(it, listOf(mode.index), castsTransformed(state, cast)) }
            .orEmpty()
        val polarities = read.takeIf { it.size == requirements.size }.orEmpty()
        val variants = mutableListOf<List<ChosenTarget>>()
        fun extend(index: Int, chosen: List<ChosenTarget>, chosenIds: List<EntityId>) {
            if (variants.size >= limit) return
            if (index == requirements.size) {
                variants += chosen
                return
            }
            val info = requirements[index]
            val polarity = polarities.getOrNull(index)
            val candidates = info.validTargetsByPrefix?.get(chosen.joinToString(",") { it.toEntityId().toString() })
                ?: if (info.validTargetsByPrefix == null) info.validTargets else emptyList()
            val available = if (info.mustDifferFromEarlier) candidates.filterNot(chosenIds::contains) else candidates
            if (available.isEmpty() && info.minTargets == 0) {
                extend(index + 1, chosen, chosenIds)
                return
            }
            val sign = if (polarity == TargetPolarity.BENEFICIAL) -1.0 else 1.0
            val ranked = worthTargeting(state, info, available, playerId, polarity)
                .sortedByDescending { sign * rank(state, it, playerId, intents) }
            if (ranked.isEmpty()) {
                // An optional slot whose every candidate is on the wrong side: leave it empty.
                if (info.minTargets == 0) extend(index + 1, chosen, chosenIds)
                return
            }
            // Include a required choice in modal simulations even when it is not the best
            // target in isolation. Other modes may already have covered the requirement.
            val required = info.requiredTargets?.let { matches -> ranked.firstOrNull { it in matches } }
            val tried = when {
                required == null -> if (perSide) simulationCandidates(state, ranked, 1, playerId, polarity) else ranked.take(1)
                perSide -> (listOf(required) + simulationCandidates(state, ranked, 1, playerId, polarity)).distinct()
                else -> listOf(required)
            }
            for (target in tried) {
                extend(index + 1, chosen + toChosenTarget(state, info, target, playerId), chosenIds + target)
            }
        }
        extend(0, emptyList(), emptyList())
        return variants
    }

    /**
     * [cast] with [modes] chosen and [orderedTargets] (one list per mode, in mode order) as their
     * targets, paying any non-mana escalate cost the extra modes owe.
     */
    fun castWithModes(
        state: GameState,
        cast: CastSpell,
        modal: ModalLegalEnumeration,
        modes: List<ModalEnumerationMode>,
        orderedTargets: List<List<ChosenTarget>>,
    ): CastSpell {
        val withModes = cast.copy(
            chosenModes = modes.map { it.index },
            modeTargetsOrdered = orderedTargets,
            targets = orderedTargets.flatten(),
        )
        return payEscalateCost(state, withModes, modal, modes.size)
    }

    /** How many target lists [modeTargetVariants] offers for one mode at most. */
    const val MODE_TARGET_VARIANTS = 4

    /** A land card off the battlefield, for [rank]: worth having back, less than any spell. */
    private const val OFF_BATTLEFIELD_LAND = 0.5

    /** An instant or sorcery card in a graveyard: a spell to use again beats a land. */
    private const val OFF_BATTLEFIELD_SPELL = 0.6

    /** Added to [OFF_BATTLEFIELD_SPELL] per point of mana value: a tie-break, no more. */
    private const val OFF_BATTLEFIELD_SPELL_PER_MANA = 0.01

    /**
     * Pay a non-mana escalate cost (CR 702.120a) for the modes just chosen — one cost per mode
     * beyond the first, so three modes on Collective Brutality discard two cards.
     *
     * The enumeration's cost data is for **one** extra mode; the cast handler validates the scaled
     * total, so the count has to be multiplied here. `modalEnumeration.chooseCount` is already
     * capped by what the caster can pay, so the candidate pool always covers the picks.
     */
    private fun payEscalateCost(
        state: GameState,
        cast: CastSpell,
        modal: ModalLegalEnumeration,
        chosenModeCount: Int,
    ): CastSpell {
        val info = modal.additionalCostPerExtraMode ?: return cast
        val extraModes = chosenModeCount - 1
        if (extraModes <= 0) return cast
        val existing = cast.additionalCostPayment ?: AdditionalCostPayment()
        val payment = when (info.costType) {
            // Prefer lands as discard fodder, mirroring the activated-ability discard heuristic.
            "DiscardCard" -> existing.copy(
                discardedCards = info.validDiscardTargets
                    .sortedByDescending { state.getEntity(it)?.get<CardComponent>()?.isLand == true }
                    .take(info.discardCount * extraModes)
            )
            "TapPermanents" -> existing.copy(
                tappedPermanents = info.validTapTargets.take(info.tapCount * extraModes)
            )
            "SacrificePermanent" -> existing.copy(
                sacrificedPermanents = info.validSacrificeTargets.take(info.sacrificeCount * extraModes)
            )
            "BouncePermanent" -> existing.copy(
                bouncedPermanents = info.validBounceTargets.take(info.bounceCount * extraModes)
            )
            "ExileFromGraveyard" -> existing.copy(
                exiledCards = info.validExileTargets.take(info.exileMinCount * extraModes)
            )
            // A cost shape with no picker never reaches here: the enumerator caps chooseCount at 1
            // for one, so extraModes is 0.
            else -> return cast
        }
        return cast.copy(additionalCostPayment = payment)
    }

    /**
     * Up to [count] of [ranked], best first, skipping any pick that would take the summed value over
     * [cap] ("... with total mana value 6 or less", Kairi, the Swirling Sky; "... with total power 10
     * or less", Nethroi, Apex of Death). [values] are the decision's server-computed `targetValues`.
     */
    fun underTotalCap(ranked: List<EntityId>, cap: Int, values: Map<EntityId, Int>?, count: Int): List<EntityId> {
        val picks = mutableListOf<EntityId>()
        var total = 0
        for (candidate in ranked) {
            if (picks.size == count) break
            val value = values?.get(candidate) ?: 0
            if (total + value > cap) continue
            picks += candidate
            total += value
        }
        return picks
    }

    /**
     * The heuristic picks for one requirement: the best-ranked candidate, or — when the requirement
     * demands several ("two target creatures") — the best [TargetInfo.minTargets] of them, each
     * from a controller not already used when [TargetInfo.differentControllers] is set. Returns
     * fewer than required when [available] can't supply them; empty when it is empty or an X of 0 takes none.
     */
    fun pick(
        state: GameState,
        info: TargetInfo,
        available: List<EntityId>,
        rankTarget: (EntityId) -> Double,
    ): List<EntityId> {
        // "X target lands" at X = 0 takes none. A cap of 0 that isn't X itself is only unread yet:
        // "up to twice X target cards" (Erebos's Intervention) is offered as 0 before X is known.
        if (info.maxTargets == 0 && info.xConstrainsCount) return emptyList()
        // Reserve one pick for the best required candidate compatible with the remaining picks.
        // Others, including further matches, compete at their ordinary rank.
        info.requiredTargets?.filter(available::contains)?.sortedByDescending(rankTarget)?.forEach { forced ->
            val picks = pick(state, info.copy(requiredTargets = null), available) {
                if (it == forced) Double.POSITIVE_INFINITY else rankTarget(it)
            }
            if (forced in picks && picks.size >= info.minTargets) return picks
        }
        if (info.exclusiveGroups != null || info.distinctCategories != null) return com.wingedsheep.engine.core.constrainedTargetSelection(
            available, info.minTargets, minOf(info.maxTargets, maxOf(1, info.minTargets)), info.selectionGroups,
            info.exclusiveGroups, rankTarget, info.distinctCategories)
        val needed = maxOf(1, info.minTargets)
        val picks = mutableListOf<EntityId>()
        val controllers = mutableSetOf<EntityId>()
        val grouped = info.selectionGroups?.map { group -> available.filter { it in group } }
            ?.filter { it.size >= info.minTargets }
            ?.maxByOrNull { group -> group.sortedByDescending(rankTarget).take(needed).sumOf(rankTarget) }
        val pool = if (info.selectionGroups != null) grouped.orEmpty() else available
        for (candidate in pool.sortedByDescending(rankTarget)) {
            if (picks.size == needed) break
            if (info.differentControllers) {
                val controller = state.projectedState.getController(candidate)
                if (controller != null && !controllers.add(controller)) continue
            }
            picks += candidate
        }
        return picks
    }

    /**
     * Whether [baseAction]'s targets are already filled. `null` = the action type carries no
     * AI-filled target list (only CastSpell / ActivateAbility do), `true`/`false` otherwise.
     */
    fun targetsAlreadyFilled(baseAction: GameAction): Boolean? =
        when (baseAction) {
            is CastSpell -> baseAction.targets.isNotEmpty()
            is ActivateAbility -> baseAction.targets.isNotEmpty()
            else -> null
        }

    /**
     * The target requirements the AI will actually fill, or null when it cannot build a legal
     * target list at all and should leave the action's targets alone.
     *
     * Targets are submitted as one **flat** list, which the engine slices back into requirements
     * by their max counts (`TargetValidator.validateTargets`). An unfilled slot can therefore only
     * ever be a trailing one — there is no way to say "requirement 0 got nothing, requirement 1
     * got this".
     *
     * That mattered more than it sounds. V0 bails on the *whole spell* the moment any requirement
     * has no legal target, and then submits no targets at all, which the engine rejects with "No
     * valid targets available" — Phase 1 measured that as ~0.9 rejected actions per game, 889 of
     * 945 rejections. The shape behind almost all of them is an **optional** trailing slot:
     * Conduct Electricity's "up to one target creature token" with no token on the board makes the
     * AI decline to target the mandatory creature either.
     *
     * @param fillPartial the Phase 4a fix, gated by `AiProfile.useMeaningfulFilter` — not because
     *   the old behaviour is defensible, but because `AiProfile.LEGACY_V0` is the permanent
     *   reference opponent that every published number is quoted against, and quietly making it
     *   stronger would silently rebase months of arena results.
     */
    fun fillableRequirements(action: LegalAction, fillPartial: Boolean): List<TargetInfo>? {
        val all = targetInfosFor(action) ?: return null
        val fillable = all.takeWhile { it.validTargets.isNotEmpty() }
        if (fillable.size == all.size) return all
        if (!fillPartial) return null
        val unfilled = all.drop(fillable.size)
        // A mandatory slot with no legal target means the spell cannot be cast at all, and a
        // later slot that *does* have targets cannot be reached past a skipped one.
        if (unfilled.any { it.minTargets > 0 || it.validTargets.isNotEmpty() }) return null
        return fillable
    }

    /** Normalize an action's target metadata into requirements (multi-target or single-target). */
    fun targetInfosFor(action: LegalAction): List<TargetInfo>? =
        action.targetRequirements
            ?: action.validTargets?.let { targets ->
                listOf(
                    TargetInfo(
                        index = 0,
                        description = action.targetDescription ?: "",
                        minTargets = action.minTargets,
                        maxTargets = action.targetCount,
                        validTargets = targets,
                        targetZone = null,
                        xConstrainsCount = action.xConstrainsTargetCount
                    )
                )
            }

    /** Build the right [ChosenTarget] variant for [entityId] given the requirement's zone. */
    fun toChosenTarget(
        state: GameState,
        info: TargetInfo,
        entityId: EntityId,
        playerId: EntityId
    ): ChosenTarget = when (info.targetZone) {
        "GRAVEYARD" -> {
            val ownerId = state.getEntity(entityId)?.get<OwnerComponent>()?.playerId ?: playerId
            ChosenTarget.Card(entityId, ownerId, Zone.GRAVEYARD)
        }
        "STACK" -> ChosenTarget.Spell(entityId)
        else -> {
            // `targetZone` is only populated for multi-requirement spells; a single-target
            // spell/ability (Reprieve, or Sandman's "target land card from your graveyard")
            // surfaces `validTargets` with `targetZone = null`. So fall back to authoritative
            // game state and build the variant the target's actual zone demands:
            //  - a spell or ability on the stack must become a `ChosenTarget.Spell`, not a `Permanent`
            //    (else the engine rejects the cast, "Target must be a spell on the stack");
            //  - a card in a non-battlefield zone (graveyard/exile/hand/library/command) must
            //    become a `ChosenTarget.Card` carrying that zone, not a `Permanent` (else the
            //    engine rejects it — e.g. Sandman's graveyard land — and the AI re-picks the
            //    same failing activation forever).
            // Mirrors the web client's target-payload builder (pipelinePhases.ts).
            // An activated or triggered ability on the stack ("counter target activated or
            // triggered ability", Trickbind, Tishana's Tidebinder) is a stack object too, and the
            // engine takes it as a `ChosenTarget.Spell` just the same.
            val isSpell = state.isSpellOnStack(entityId) || entityId in state.stack
            val isPlayer = state.getEntity(entityId)?.get<PlayerComponent>() != null
            val cardZone = zoneOfCardTarget(state, entityId)
            when {
                isSpell -> ChosenTarget.Spell(entityId)
                isPlayer -> ChosenTarget.Player(entityId)
                cardZone != null -> {
                    val ownerId = state.getEntity(entityId)?.get<OwnerComponent>()?.playerId
                        ?: cardZone.ownerId
                    ChosenTarget.Card(entityId, ownerId, cardZone.zoneType)
                }
                else -> ChosenTarget.Permanent(entityId)
            }
        }
    }

    /**
     * The [ZoneKey] of [entityId] when it is a card in a non-battlefield "card target" zone
     * (graveyard, exile, hand, library, command) — the zones a `ChosenTarget.Card` addresses.
     * Returns `null` for battlefield permanents and the stack, which are handled by the
     * `Permanent`/`Spell` variants. Mirrors the client's `CARD_TARGET_ZONES` set.
     */
    private fun zoneOfCardTarget(state: GameState, entityId: EntityId): ZoneKey? {
        val key = state.zones.entries.firstOrNull { entityId in it.value }?.key ?: return null
        return when (key.zoneType) {
            Zone.GRAVEYARD, Zone.EXILE, Zone.HAND, Zone.LIBRARY, Zone.COMMAND -> key
            else -> null
        }
    }

    /**
     * Return [baseAction] with its target list replaced, and — when [groupCounts] is given — the
     * per-requirement split announced with it ([CastSpell.targetGroupCounts]).
     */
    fun applyTargets(
        baseAction: GameAction,
        targets: List<ChosenTarget>,
        groupCounts: List<Int>? = null,
    ): GameAction =
        when (baseAction) {
            is CastSpell -> if (groupCounts == null) baseAction.copy(targets = targets)
                else baseAction.copy(targets = targets, targetGroupCounts = groupCounts)
            is ActivateAbility -> if (groupCounts == null) baseAction.copy(targets = targets)
                else baseAction.copy(targets = targets, targetGroupCounts = groupCounts)
            else -> baseAction
        }
}
