package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DayOfTheMoon = card("Day of the Moon") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I, II, III — Choose a creature card name, then goad all creatures with a name chosen for this " +
        "enchantment. (Until your next turn, they attack each combat if able and attack a player other " +
        "than you if able.)"

    val slots = listOf(ChoiceSlot.CARD_NAME, ChoiceSlot.SECOND_CARD_NAME, ChoiceSlot.THIRD_CARD_NAME)
    slots.forEachIndexed { index, slot ->
        sagaChapter(index + 1) {
            effect = Effects.Pipeline {
                val named = chooseCardName(pool = CardNamePool.CREATURE, sourceSlot = slot)
                // The name just chosen counts even if this enchantment has left and can't record it.
                val chosenForThis = slots.take(index + 1).map { GameObjectFilter.Creature.namedFromChosenComponent(it) }
                run(Effects.ForEachInGroup(
                    GroupFilter(chosenForThis.fold(GameObjectFilter.Creature.namedFromVariable(named)) { all, one -> all or one }),
                    Effects.Goad(EffectTarget.IterationEntity),
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Skinnyelbows"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/adc53534-f362-4871-a594-9855a4923cd0.jpg?1783914658"
    }
}
