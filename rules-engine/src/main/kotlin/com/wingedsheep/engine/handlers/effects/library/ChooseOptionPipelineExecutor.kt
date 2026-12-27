package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.ChooserResolution
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.notedCardNamesOf
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.effects.ChooseOptionEffect
import com.wingedsheep.sdk.scripting.effects.OptionType
import kotlin.reflect.KClass

/**
 * Executor for ChooseOptionEffect.
 *
 * Presents a ChooseOptionDecision with options determined by the OptionType.
 * When the player responds, the chosen value is stored in the pipeline's
 * EffectContext.chosenValues (via ChooseOptionPipelineContinuation) for
 * subsequent effects.
 *
 * For [OptionType.CARD_NAME] ("name a card") the option list is every card name the
 * [cardRegistry] knows about, sorted alphabetically — the client renders a searchable
 * list, so there is no free-text entry. Names that no card uses can't be matched by
 * anything in a zone anyway, so restricting to the registry loses nothing in practice.
 * [ChooseOptionEffect.cardNamePool] narrows the list ("choose a nonland card name") through
 * [CardRegistry.cardNamesIn], the same mapping `EntersWithChoice` naming uses.
 *
 * The decision goes to the player [ChooserResolution] derives from [ChooseOptionEffect.chooser]
 * ("target player chooses a card name" — Petra Sphinx); the chosen value still lands in the
 * resolving pipeline's `chosenValues`, so the controller's later steps read it as usual.
 */
class ChooseOptionPipelineExecutor(
    private val cardRegistry: CardRegistry
) : EffectExecutor<ChooseOptionEffect> {

    override val effectType: KClass<ChooseOptionEffect> = ChooseOptionEffect::class

    override fun execute(
        state: GameState,
        effect: ChooseOptionEffect,
        context: EffectContext
    ): EffectResult {
        val deciderId = when (val outcome = ChooserResolution.resolve(state, effect.chooser, context)) {
            is ChooserResolution.Outcome.Resolved -> outcome.playerId
            is ChooserResolution.Outcome.NeedsOpponentPick -> return ChooserResolution.pauseForOpponentPick(
                state, outcome.opponents, effect, context,
                prompt = "Choose which opponent makes the choice"
            )
            is ChooserResolution.Outcome.Unresolvable ->
                return EffectResult.error(state, "ChooseOption chooser: ${outcome.reason}")
        }
        val sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name }

        val allOptions = when (effect.optionType) {
            OptionType.CREATURE_TYPE -> Subtype.ALL_CREATURE_TYPES
            OptionType.COLOR -> listOf("White", "Blue", "Black", "Red", "Green")
            OptionType.BASIC_LAND_TYPE -> Subtype.ALL_BASIC_LAND_TYPES.toList()
            OptionType.LAND_TYPE -> Subtype.ALL_LAND_TYPES.sorted()
            OptionType.CARD_TYPE -> CardType.CHOOSABLE_TYPE_NAMES
            OptionType.CARD_NAME -> if (effect.unusedCardNames.isEmpty()) {
                cardRegistry.cardNamesIn(effect.cardNamePool).sorted()
            } else {
                val source = context.sourceId ?: return EffectResult.success(state)
                val used = if (context.objectReferences.isCurrent(context.objectReferences.source, state) &&
                    source in state.getBattlefield()
                ) notedCardNamesOf(state, source)
                else context.lastKnownSourceSnapshot?.takeIf { it.entityId == source }?.notedCardNames.orEmpty()
                effect.unusedCardNames.filterNot { it in used }
            }
        }

        val excludedLower = effect.excludedOptions.map { it.lowercase() }.toSet()
        val options = allOptions.filter { it.lowercase() !in excludedLower }

        if (options.isEmpty()) return EffectResult.success(state)

        val prompt = effect.prompt ?: when (effect.optionType) {
            OptionType.CREATURE_TYPE -> "Choose a creature type"
            OptionType.COLOR -> "Choose a color"
            OptionType.BASIC_LAND_TYPE -> "Choose a basic land type"
            OptionType.LAND_TYPE -> "Choose a land type"
            OptionType.CARD_TYPE -> "Choose a card type"
            OptionType.CARD_NAME -> if (effect.cardNamePool == CardNamePool.ANY) "Name a card" else effect.cardNamePool.prompt
        }

        val decision = { decisionId: String -> ChooseOptionDecision(
            id = decisionId,
            playerId = deciderId,
            prompt = prompt,
            context = DecisionContext(
                sourceId = context.sourceId,
                sourceName = sourceName,
                phase = DecisionPhase.RESOLUTION
            ),
            options = options
        ) }

        val continuation = ChooseOptionPipelineContinuation(
            controllerId = deciderId,
            sourceId = context.sourceId,
            objectReferences = context.objectReferences,
            sourceName = sourceName,
            storeAs = effect.storeAs,
            options = options,
            noteCardName = effect.unusedCardNames.isNotEmpty(),
            recordSlot = effect.sourceSlot ?: if (effect.recordOnSource) effect.optionType.recordSlot else null
        )

        return EffectResult.from(state.suspendForDecision(decision, continuation))
    }
}
