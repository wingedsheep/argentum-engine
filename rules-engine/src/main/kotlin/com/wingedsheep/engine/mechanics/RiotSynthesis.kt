package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.state.components.identity.functioningCardDefinition
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.EntryCharacteristics
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.RIOT_MODE_OPTIONS
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.KeywordGrantReach

/**
 * Granted-Riot synthesis. Riot (CR 702.136) is composed at authoring time into an
 * [EntersWithChoice]`(MODE, [counter, haste])` + mode-gated counter / haste (see the `riot()` DSL).
 * Those printed replacement/static abilities are only read from a card's own definition, so a
 * permanent that merely has RIOT *granted* ("Other Spiders you control have riot" — Spider-Punk)
 * gets no enters-with choice. This object counts the granted instances and synthesizes that choice
 * for the entry seams (spell resolution, token/land entry); the choice resumer then applies the
 * chosen branch directly (a granted permanent has no printed `EntersWithCounters`/haste static to
 * fall back on).
 *
 * Per CR 702.136b each instance of riot works separately, so a permanent granted riot by multiple
 * lords is offered one choice per lord ([grantedRiotInstanceCount]); the resumer loops over them.
 */
object RiotSynthesis {

    /** The synthesized Riot MODE choice — identical to the one the `riot()` DSL prints. */
    val RIOT_CHOICE = EntersWithChoice(choiceType = ChoiceType.MODE, modeOptions = RIOT_MODE_OPTIONS)

    /**
     * The number of **granted** Riot instances on [entityId] — one per battlefield
     * `GrantKeyword(RIOT)` lord whose filter matches it (CR 702.136b: each instance works
     * separately). Honors each lord's `excludeSelf` (a granter never grants riot to itself) and
     * reads the lord's **projected** controller, so "Spiders you control" tracks control changes.
     *
     * Works uniformly for a spell still on the stack (judged as it would enter) and for a permanent already on the battlefield (token / land).
     * Two granter shapes count: printed battlefield `GrantKeyword(RIOT)` statics (Spider-Punk, Rhythm
     * of the Wild), and riot frozen onto the resolving spell's
     * [SpellOnStackComponent.entryKeywordGrants] — a mana rider's "if that mana is spent on a creature
     * spell, it gains riot" (Domri, Chaos Bringer) or a cast trigger's keyword grant. The spell has
     * riot as it resolves, so its enters-with choice is offered like a printed one (CR 702.136a).
     * On a spell that also asks a printed choice first (printed riot, a creature-type choice), the
     * spell-resolution resumer asks these granted instances once that printed chain passes MODE.
     */
    fun grantedRiotInstanceCount(
        state: GameState,
        entityId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): Int = grantedKeywordInstanceCount(state, entityId, Keyword.RIOT, cardRegistry, predicateEvaluator) +
        spellGrantedRiotCount(state, entityId) +
        grantedKeywordInstanceCount(state, entityId, Keyword.UNLEASH, cardRegistry, predicateEvaluator)

    /**
     * Whether anything on the battlefield grants a keyword that asks something as a permanent enters:
     * the cheap test before counting, for a batch of tokens, what each of them was granted.
     */
    fun anyEntryChoiceGranted(state: GameState, cardRegistry: CardRegistry): Boolean =
        state.getBattlefield().any { sourceId ->
            state.functioningCardDefinition(sourceId, cardRegistry)?.staticAbilities.orEmpty().any {
                it is GrantKeyword && it.reach == KeywordGrantReach.PERMANENTS && it.keyword in ENTRY_CHOICE_KEYWORDS
            }
        }

    private val ENTRY_CHOICE_KEYWORDS = setOf(Keyword.RIOT.name, Keyword.UNLEASH.name, Keyword.READ_AHEAD.name)

    /** Unleash and riot share the per-instance entry prompt. Ask all riot choices first. */
    fun grantedChoice(
        state: GameState, entityId: EntityId, registry: CardRegistry, predicates: PredicateEvaluator, remaining: Int
    ): EntersWithChoice {
        val unleash = grantedKeywordInstanceCount(state, entityId, Keyword.UNLEASH, registry, predicates)
        return if (remaining <= unleash) EntersWithChoice(
            choiceType = ChoiceType.MODE, modeOptions = com.wingedsheep.sdk.dsl.UNLEASH_MODE_OPTIONS,
        ) else RIOT_CHOICE
    }

    /** Riot instances frozen onto [entityId] while it was a spell on the stack (zero for a permanent). */
    private fun spellGrantedRiotCount(state: GameState, entityId: EntityId): Int =
        state.getEntity(entityId)?.get<SpellOnStackComponent>()
            ?.entryKeywordGrants?.count { it.keyword == Keyword.RIOT.name } ?: 0

    /**
     * The number of battlefield `GrantKeyword([keyword])` statics whose filter matches [entityId] —
     * the shared scan behind granted riot and granted read ahead
     * ([ReadAheadSynthesis]). Honors each granter's `excludeSelf` and reads its **projected**
     * controller, so "you control" filters track control changes.
     */
    fun grantedKeywordInstanceCount(
        state: GameState,
        entityId: EntityId,
        keyword: Keyword,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): Int {
        var count = 0
        // Judged as it would exist on the battlefield (CR 614.12): a spell on the stack is a Spider to
        // Spider-Punk when Xenograft will make it one.
        val projected by lazy {
            if (entityId in state.getBattlefield()) state.projectedState
            else EntryCharacteristics.projectedAsEntering(
                state, entityId,
                controllerId = state.getEntity(entityId)?.get<SpellOnStackComponent>()?.casterId,
                entryCopy = null, cardRegistry, predicateEvaluator
            ) ?: state.projectedState
        }
        for (sourceId in state.getBattlefield()) {
            val def = state.functioningCardDefinition(sourceId, cardRegistry) ?: continue
            val srcController = state.projectedState.getController(sourceId) ?: continue
            for (ability in def.staticAbilities.withTextChangesOf(state, sourceId)) {
                if (ability !is GrantKeyword || ability.reach != KeywordGrantReach.PERMANENTS || ability.keyword != keyword.name) continue
                if (predicateEvaluator.matchesStaticGroup(state, projected, sourceId, entityId, ability.filter, srcController)) {
                    count++
                }
            }
        }
        return count
    }
}
