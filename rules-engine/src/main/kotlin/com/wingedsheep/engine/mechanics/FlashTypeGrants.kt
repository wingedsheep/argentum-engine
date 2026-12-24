package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.permanent.types.buildCardComponentForDfcFace
import com.wingedsheep.engine.handlers.effects.permanent.types.dfcBackFaceManaValue
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.permissions.activeMayPlayFor
import com.wingedsheep.engine.state.components.battlefield.ClassLevelComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.player.FlashGrant
import com.wingedsheep.engine.state.components.player.FlashGrantsComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType
import com.wingedsheep.sdk.scripting.CastSpellTypesFromTopOfLibrary
import com.wingedsheep.engine.state.components.battlefield.CastFromTopOfLibraryUsesThisTurnComponent
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.effects.FlashGrantScope
import com.wingedsheep.engine.state.components.identity.faceUpCardDefinition
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * The single source of truth for "may this card be cast as though it had flash?" — every source of
 * flash *other than* the printed [com.wingedsheep.sdk.core.Keyword.FLASH] keyword.
 *
 * Two read sites need the same answer and must never drift apart:
 *  - `CastPermissionUtils.hasGrantedFlash`, consulted while enumerating legal actions, and
 *  - `CastZoneResolver.hasGrantedFlash`, which authoritatively re-checks at cast time.
 *
 * They live in different packages and neither can see the other's private helpers, so the whole
 * decision lives here rather than being written twice. Both delegate; neither keeps a copy.
 *
 * Any one of four sources is enough:
 *
 * 1. **The card's own `conditionalFlash`** — "this spell has flash as long as …" printed on the
 *    card itself (ferocious and friends), evaluated in the caster's context. A condition over the
 *    announced X ("you may cast this spell as though it had flash if X is 3 or less", Silver
 *    Scrutiny) reads the `xValue` passed in: the cast-time re-check passes the announced X, and
 *    enumeration — which has no X yet — passes none, so the condition sees X = 0 and the offer's
 *    X ceiling is then capped by [maxFlashX].
 * 2. **Duration-bounded player grants** — `GrantFlashToSpellsEffect` writes
 *    [FlashGrantsComponent] grants onto the caster (Borne Upon a Wind, Teferi, Time Raveler).
 * 3. **[GrantFlashToSpellType] statics on battlefield permanents** — Quick Sliver, Raff Capashen,
 *    Radagast of Rhosgobel, Captain Mar-Vell.
 * 4. **A flash the card itself was given off the battlefield** — `GrantKeyword(FLASH)` over the
 *    cards a player owns (Teferi, Mage of Zhalfir). The card really has flash (CR 702.8a), so this
 *    follows its owner, not who casts it.
 *
 * ### Conditional grants ("as long as …" — the grant applies only while its condition holds)
 *
 * A battlefield grant may be wrapped in a [ConditionalStaticAbility], which is what
 * `staticAbility { condition = … }` produces for "**As long as** an opponent has cast a spell this
 * turn, you may cast spells as though they had flash" (Captain Mar-Vell, Space-Born). Flash
 * permission is read at cast-legality time and never reaches the layer system — `StaticAbilityHandler`
 * lists [GrantFlashToSpellType] among the abilities it deliberately lowers to no continuous effect —
 * so the wrapper has to be unwrapped *here* or the grant is silently inert rather than conditional.
 * [activeGrant] does that unwrapping, evaluating the gate against the granting permanent. An
 * unconditional grant passes through unchanged, so Quick Sliver et al. are unaffected.
 *
 * ### The face being cast, face-down casts and land plays
 *
 * Only the characteristics the spell will have are judged: an Adventure's (CR 716.3a), a split
 * half's (CR 709.3a) or either side of a modal double-faced card (CR 712.8c), through the `castAs`
 * definition the caller passes. A grant over creature spells so never reaches a creature card's
 * sorcery Adventure, and one over sorcery spells does.
 *
 * A card cast face down is judged by its face-down characteristics (CR 708.4), so a grant over
 * creature spells covers any morph card and one over Sliver spells covers none; its own
 * `conditionalFlash` is not among them. A land is never cast, so only a grant over *cards played*
 * ([FlashGrantScope.CARDS_PLAYED], Scout's Warning) reaches it — or flash the card itself has, which
 * covers playing it (CR 702.8a: Dryad Arbor under Teferi, Mage of Zhalfir). Both go through
 * [hasLandPlayFlash].
 *
 * The condition is evaluated with the granting permanent as the source and its **controller** as
 * `you` (CR 109.5) — the same player the [GrantFlashToSpellType.controllerOnly] check uses, so both
 * gates always agree about who the granter's controller is, and a stolen granter switches sides for
 * both at once.
 */
object FlashTypeGrants {

    /** An independent grant lets the player decline this spell's own delayed sacrifice. */
    fun hasIndependentFlash(
        state: GameState,
        cardId: EntityId,
        casterId: EntityId,
        definition: CardDefinition,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        conditionEvaluator: ConditionEvaluator
    ): Boolean = hasPrintedFlash(state, cardId, definition) ||
        hasGrantedFlash(state, cardId, casterId, cardRegistry, predicateEvaluator, conditionEvaluator,
            allowFlashSacrifice = false) ||
        state.activeMayPlayFor(cardId, casterId, conditionEvaluator, cardRegistry).any { it.asThoughFlash }


    /**
     * Whether [definition] — the face of [cardId] being cast — has a printed flash the card still has
     * where it is: a graveyard card under "Cards in graveyards lose all abilities" (Yixlid Jailer)
     * doesn't, so a permission to cast it from there gives no instant timing.
     */
    fun hasPrintedFlash(state: GameState, cardId: EntityId, definition: CardDefinition?): Boolean =
        definition != null && Keyword.FLASH in definition.keywords &&
            !state.projectedState.hasLostAbilitiesInGraveyard(cardId)

    /**
     * Whether [spellCardId] may currently be cast as though it had flash by something other than a
     * printed flash keyword. Callers `||` this with their own printed-keyword check.
     * [casterId] is explicit because the player casting a card may differ from its owner.
     * [castFaceDown] asks about casting it face down as a 2/2 creature instead, and [castAs] about
     * casting it as one of its other faces, whose definition it is.
     */
    fun hasGrantedFlash(
        state: GameState,
        spellCardId: EntityId,
        casterId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        conditionEvaluator: ConditionEvaluator,
        xValue: Int? = null,
        castFaceDown: Boolean = false,
        castAs: CardDefinition? = null,
        allowFlashSacrifice: Boolean = true,
    ): Boolean {
        // The card's own conditionalFlash (e.g. Ferocious), read off the face being cast.
        val printed = state.getEntity(spellCardId)?.get<CardComponent>()
            ?.let { cardRegistry.getCard(it.cardDefinitionId) }
        val script = if (castFaceDown) null else (castAs ?: printed)?.script
        if (allowFlashSacrifice && script?.flashSacrificeAtStep != null &&
            !state.projectedState.hasLostAbilitiesInGraveyard(spellCardId)) return true
        val conditionalFlash = script?.conditionalFlash
        if (conditionalFlash != null && !state.projectedState.hasLostAbilitiesInGraveyard(spellCardId)) {
            val effectContext = EffectContext(sourceId = spellCardId, controllerId = casterId, xValue = xValue)
            if (conditionEvaluator.evaluate(state, conditionalFlash, effectContext)) return true
        }

        val context = PredicateContext(controllerId = casterId)
        // Built on first use: most calls find no grant at all, and this runs per card per enumeration.
        val judged by lazy(LazyThreadSafetyMode.NONE) {
            when {
                castFaceDown -> FaceDownSpell.proposed(state, spellCardId)
                castAs != null -> proposedFace(state, spellCardId, printed, castAs)
                else -> state
            }
        }

        // The card was given flash (Teferi, Mage of Zhalfir), judged as the object being cast.
        if (anyCardGivenFlash(state) && wasGivenFlash(state, judged, spellCardId)) return true

        // Duration-bounded grants on the caster (Borne Upon a Wind, Teferi, Time Raveler's +1,
        // via GrantFlashToSpellsEffect → FlashGrantsComponent).
        val turnGrants = state.getEntity(casterId)?.get<FlashGrantsComponent>()
        if (turnGrants != null) {
            for (filter in turnGrants.filters) {
                if (predicateEvaluator.matches(judged, state.projectedState, spellCardId, filter, context)) {
                    return true
                }
            }
        }

        // GrantFlashToSpellType statics on battlefield permanents (every player's battlefield).
        // Controlled view, not the ownership-keyed zone map: "you" in an ability is the object's
        // controller (CR 109.5), so a stolen granter must grant to its new controller, and
        // the projection also drops phased-out permanents (CR 702.26b — a phased-out
        // permanent "is treated as though it does not exist").
        for (entityId in state.projectedState.staticAbilityHolders(state, cardRegistry)) {
            val controllerId = state.projectedState.getController(entityId) ?: continue
            val cardDef = state.getEntity(entityId)?.faceUpCardDefinition(cardRegistry) ?: continue
            val classLevel = state.getEntity(entityId)?.get<ClassLevelComponent>()?.currentLevel
            for (raw in cardDef.script.effectiveStaticAbilities(classLevel)) {
                val top = (if (raw is ConditionalStaticAbility) raw.ability else raw) as? CastSpellTypesFromTopOfLibrary
                if (top?.asThoughFlash == true && controllerId == casterId &&
                    state.getLibrary(casterId).firstOrNull() == spellCardId &&
                    (top.maxCastsPerTurn ?: Int.MAX_VALUE) >
                        (state.getEntity(entityId)?.get<CastFromTopOfLibraryUsesThisTurnComponent>()?.uses ?: 0) &&
                    (raw !is ConditionalStaticAbility || conditionEvaluator.evaluate(
                        state, raw.condition, EffectContext(sourceId = entityId, controllerId = casterId)
                    )) &&
                    predicateEvaluator.matches(judged, state.projectedState, spellCardId, top.filter, context)
                ) return true
                val ability = activeGrant(state, raw, entityId, controllerId, conditionEvaluator)
                    ?: continue
                // If controllerOnly, only the permanent's controller benefits.
                if (ability.controllerOnly && controllerId != casterId) continue
                if (ability.enchantFilter != null &&
                    (script?.auraTarget as? TargetObject)?.filter?.baseFilter != ability.enchantFilter) continue
                // "The first [type] spell you cast each turn" — the grant covers only one
                // spell per turn (Radagast of Rhosgobel).
                if (!nthGateAllows(state, casterId, ability, predicateEvaluator)) continue
                if (predicateEvaluator.matches(judged, state.projectedState, spellCardId, ability.filter, context)) {
                    return true
                }
            }
        }
        return false
    }

    /** [state] with the card carrying the characteristics of the face it is cast as — for matching only. */
    internal fun proposedFace(state: GameState, cardId: EntityId, printed: CardDefinition?, castAs: CardDefinition): GameState {
        val card = state.getEntity(cardId)?.get<CardComponent>() ?: return state
        // A transformed back keeps the front's mana value (CR 202.3b); every other face has its own.
        val manaValue = if (castAs === printed?.backFace) dfcBackFaceManaValue(printed, card.manaValue) else null
        return state.updateEntity(cardId) { it.with(buildCardComponentForDfcFace(card, castAs, manaValue)) }
    }

    /** Whether [playerId] holds any grant that could let a land be played at instant speed — the cheap pre-check. */
    fun anyLandPlayFlash(state: GameState, playerId: EntityId): Boolean =
        anyCardGivenFlash(state) || state.getEntity(playerId)?.get<FlashGrantsComponent>()
            ?.grants?.any { it.scope == FlashGrantScope.CARDS_PLAYED } == true

    /** Whether anything gives cards off the battlefield flash of their own (`GrantKeyword(FLASH)`). */
    private fun anyCardGivenFlash(state: GameState): Boolean =
        state.projectedState.offBattlefieldKeywordRules.any { it.keyword == Keyword.FLASH.name }

    /** Whether [cardId], as [judged] describes it, was given flash off the battlefield. */
    private fun wasGivenFlash(state: GameState, judged: GameState, cardId: EntityId): Boolean =
        Keyword.FLASH.name in state.projectedState.offBattlefieldGrantedKeywords(judged, cardId)

    /**
     * Whether [playerId] may play the land [landCardId] as though it had flash: any time they could
     * cast an instant (CR 702.8a), though still only on their own turn with a land play left
     * (CR 305.2b, 305.3), which the caller checks. [asBackFace] judges a modal double-faced card by
     * the land face on its back, the only face being played.
     */
    fun hasLandPlayFlash(
        state: GameState,
        landCardId: EntityId,
        playerId: EntityId,
        asBackFace: Boolean,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): Boolean {
        if (anyCardGivenFlash(state)) {
            val judged = judgedLand(state, landCardId, asBackFace, cardRegistry)
            if (judged != null && wasGivenFlash(state, judged, landCardId)) return true
        }
        val grants = state.getEntity(playerId)?.get<FlashGrantsComponent>()?.grants ?: return false
        return grants.any { landMatches(state, it, landCardId, playerId, asBackFace, cardRegistry, predicateEvaluator) }
    }

    /**
     * Spends the one-shot "next card you play" grants that playing [landCardId] uses up, whether or
     * not the play needed them. Call it while the card is still in the zone it is played from.
     */
    fun spendOnLandPlay(
        state: GameState,
        landCardId: EntityId,
        playerId: EntityId,
        asBackFace: Boolean,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): GameState = spendOneShots(state, playerId) {
        landMatches(state, it, landCardId, playerId, asBackFace, cardRegistry, predicateEvaluator)
    }

    /** Removes [playerId]'s one-shot grants that the play just made [usesUp]; lasting ones stay. */
    fun spendOneShots(state: GameState, playerId: EntityId, usesUp: (FlashGrant) -> Boolean): GameState {
        val component = state.getEntity(playerId)?.get<FlashGrantsComponent>() ?: return state
        val remaining = component.grants.filterNot { it.nextSpellOnly && usesUp(it) }
        if (remaining.size == component.grants.size) return state
        return state.updateEntity(playerId) {
            if (remaining.isEmpty()) it.without<FlashGrantsComponent>() else it.with(FlashGrantsComponent(remaining))
        }
    }

    private fun landMatches(
        state: GameState,
        grant: FlashGrant,
        landCardId: EntityId,
        playerId: EntityId,
        asBackFace: Boolean,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): Boolean {
        if (grant.scope != FlashGrantScope.CARDS_PLAYED) return false
        val judged = judgedLand(state, landCardId, asBackFace, cardRegistry) ?: return false
        return predicateEvaluator.matches(
            judged, state.projectedState, landCardId, grant.filter, PredicateContext(controllerId = playerId)
        )
    }

    /** [state] with the land carrying the face it is played as — for matching only; null when it has no such face. */
    private fun judgedLand(
        state: GameState,
        landCardId: EntityId,
        asBackFace: Boolean,
        cardRegistry: CardRegistry,
    ): GameState? {
        val card = state.getEntity(landCardId)?.get<CardComponent>() ?: return null
        if (!asBackFace) return state
        val face = ModalDfcCasts.landFace(cardRegistry.getCard(card.cardDefinitionId)) ?: return null
        return state.updateEntity(landCardId) { it.with(buildCardComponentForDfcFace(card, face)) }
    }

    /**
     * The largest X in `0..maxX` for which [spellCardId] may be cast as though it had flash, or null
     * when no X allows it. Only the card's own `conditionalFlash` can depend on X, so when another
     * source grants flash outright (or the card has no `conditionalFlash`) the ceiling is [maxX]
     * unchanged. Used by enumeration to cap an instant-speed offer's X (Silver Scrutiny: "if X is 3
     * or less"), so the client never offers an X the cast-time re-check would reject.
     */
    fun maxFlashX(
        state: GameState,
        spellCardId: EntityId,
        casterId: EntityId,
        maxX: Int,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
        conditionEvaluator: ConditionEvaluator,
    ): Int? = (maxX downTo 0).firstOrNull { x ->
        hasGrantedFlash(state, spellCardId, casterId, cardRegistry, predicateEvaluator, conditionEvaluator, xValue = x)
    }

    /**
     * The [GrantFlashToSpellType] carried by [raw] when it is currently granting, else null.
     *
     * A bare grant passes through. A grant wrapped in a [ConditionalStaticAbility] is honored only
     * while its condition holds against the granting permanent [sourceId], controlled by
     * [granterController]. Anything else (a different static ability, or a conditional wrapping one)
     * is not a flash grant and yields null.
     */
    private fun activeGrant(
        state: GameState,
        raw: StaticAbility,
        sourceId: EntityId,
        granterController: EntityId,
        conditionEvaluator: ConditionEvaluator,
    ): GrantFlashToSpellType? = when (raw) {
        is GrantFlashToSpellType -> raw
        is ConditionalStaticAbility -> {
            val inner = raw.ability as? GrantFlashToSpellType
            if (inner == null) {
                null
            } else {
                val context = EffectContext(sourceId = sourceId, controllerId = granterController)
                if (conditionEvaluator.evaluate(state, raw.condition, context)) inner else null
            }
        }
        else -> null
    }

    /**
     * Whether [ability]'s per-turn gate (if any) currently lets [casterId] cast a matching spell at
     * instant speed. Always true for an ungated grant (Quick Sliver, Raff Capashen).
     *
     * The count comes off `GameState.spellsCastThisTurnByPlayer`, the same record
     * `CostGating.NthOfTypePerTurn` uses in `CostCalculator`, and with the same convention: the spell
     * being cast is **not** yet in the list, so the gate is open exactly while the caster has already
     * cast `n - 1` matching spells this turn. That means a matching spell already cast this turn
     * closes the window even if it was countered or fizzled — matching the "you cast" wording, which
     * cares about the cast and not the resolution.
     */
    private fun nthGateAllows(
        state: GameState,
        casterId: EntityId,
        ability: GrantFlashToSpellType,
        predicateEvaluator: PredicateEvaluator,
    ): Boolean {
        val n = ability.nthOfTypePerTurn ?: return true
        val castThisTurn = state.spellsCastThisTurnByPlayer[casterId] ?: emptyList()
        return castThisTurn.count { predicateEvaluator.matchesFilter(it, ability.filter) } == n - 1
    }
}
