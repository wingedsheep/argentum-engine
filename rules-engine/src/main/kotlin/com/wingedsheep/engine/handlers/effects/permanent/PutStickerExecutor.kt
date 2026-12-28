package com.wingedsheep.engine.handlers.effects.permanent

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.StickerPlacedEvent
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.mechanics.ObjectNames
import com.wingedsheep.engine.mechanics.cost.PlayerCounterPayment
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.*
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.model.StickerSheets
import com.wingedsheep.sdk.scripting.effects.ChooseActionEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.effects.PutStickerEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Choose the object without targeting, then the sticker. Reuse the pipeline's ordinary selections
 * so nested choices retain named targets, X and the enclosing effect's remaining instructions.
 * The controller, which may be someone other than the owner, chooses a name's position.
 */
class PutStickerExecutor(
    private val recurse: (GameState, Effect, EffectContext) -> EffectResult,
    private val amounts: DynamicAmountEvaluator,
) : EffectExecutor<PutStickerEffect> {
    override val effectType = PutStickerEffect::class

    override fun execute(state: GameState, effect: PutStickerEffect, context: EffectContext): EffectResult {
        val owner = context.controllerId
        val sheets = state.stickerSheets[owner].orEmpty()
        val limit = effect.freeUpTo?.let { amounts.evaluate(state, it, context) }
        val tickets = if (state.projectedState.canRemoveCounters(owner, CounterType.TICKET))
            PlayerCounterPayment.available(state, owner, CounterType.TICKET) else 0
        // A sticker on a card in a game this subgame interrupted is still on that card.
        val used = generateSequence(state) { it.mainGame }.flatMap { it.entities.values }
            .filter { it.get<CardComponent>()?.ownerId == owner }
            .flatMap { it.get<StickersComponent>()?.placed.orEmpty() }
            .map { it.sheetIndex to it.slot }.toSet()
        val options = sheets.flatMapIndexed { index, number ->
            StickerSheets.all.getValue(number).stickers.mapIndexedNotNull { slot, sticker ->
                if ((effect.kind != null && effect.kind != sticker.kind) || sticker.cost > (limit ?: tickets) ||
                    (index to slot) in used
                ) null else PlacedSticker(number, index, slot, state.timestamp)
            }
        }
        fun outputs(vowels: Int) = effect.storeVowelsAs?.let { mapOf(it to vowels) }.orEmpty()
        fun skip() = EffectResult(state, updatedStoredNumbers = outputs(0))
        if (options.isEmpty()) return skip()
        val recipient = effect.recipient
        if (recipient == null) {
            val selection = Effects.Pipeline {
                val filter = effect.filter.ownedByYou()
                val eligible = if (effect.zone == Zone.BATTLEFIELD) gather(filter) else gather(effect.zone, filter = filter)
                val chosen = chooseUpTo(1, eligible, prompt = "Choose an object to sticker, or skip")
                run(effect.copy(recipient = chosen.asTarget))
            }
            return recurse(state, selection, context)
        }

        if (context.isUnavailableBattlefieldSource(recipient, state)) return skip()
        val id = context.resolveTarget(recipient, state) ?: return skip()
        val container = state.getEntity(id) ?: return skip()
        if (container.get<CardComponent>()?.ownerId != owner) return skip()
        val placement = options.find { it.sheetIndex == effect.sheetIndex && it.slot == effect.slot }
        val projected = state.projectedState
        val name = ObjectNames.of(container, projected.getName(id))
        if (placement == null) {
            val choices = options.map {
                EffectChoice("${it.sticker.label} · Sheet ${it.number}", effect.copy(sheetIndex = it.sheetIndex, slot = it.slot))
            } + EffectChoice("Skip sticker", effect.storeVowelsAs?.let { Effects.StoreNumber(it, DynamicAmounts.fixed(0)) }
                ?: Effects.Nothing)
            return recurse(state, ChooseActionEffect(
                choices, prompt = "Choose a sticker for ${name ?: "this object"} · $tickets tickets"
            ), context)
        }

        val sticker = placement.sticker
        if (sticker.kind == StickerKind.NAME && effect.position == null) {
            val choices = (0..wordsOf(name).size).map { position ->
                EffectChoice(insertName(name, sticker.text, position), effect.copy(position = position))
            }
            val controller = projected.getController(id) ?: container.get<SpellOnStackComponent>()?.casterId ?: owner
            return recurse(state, ChooseActionEffect(
                choices, player = EffectTarget.SpecificEntity(controller), prompt = "Choose the new name"
            ), context)
        }

        val cost = if (limit == null) sticker.cost else 0
        val (paid, events) = PlayerCounterPayment.pay(state, owner, CounterType.TICKET, cost) ?: return skip()
        val next = paid.tick().updateEntity(id) {
            val previous = it.get<StickersComponent>()?.placed.orEmpty()
            it.with(StickersComponent(previous + placement.copy(position = effect.position ?: 0)))
        }
        val vowelCount = sticker.text.uppercase().filter { it in "AEIOUY" }.toSet().size
        val event = StickerPlacedEvent(owner, id, sticker.kind, sticker.text, id in state.getBattlefield() && projected.isCreature(id))
        effect.whenPlaced?.let { followUp ->
            val stored = context.pipeline.storedNumbers + outputs(vowelCount)
            val result = recurse(next, followUp, context.copy(pipeline = context.pipeline.copy(storedNumbers = stored)))
            return result.copy(events = events + event + result.events,
                updatedStoredNumbers = outputs(vowelCount) + result.updatedStoredNumbers)
        }
        return EffectResult(next, events + event, updatedStoredNumbers = outputs(vowelCount))
    }
}
