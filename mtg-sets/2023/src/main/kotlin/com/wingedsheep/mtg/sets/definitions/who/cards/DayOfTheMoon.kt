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

    sagaChapter(1) {
        effect = Effects.ChooseCardName(pool = CardNamePool.CREATURE, storeAs = "named", sourceSlot = ChoiceSlot.CARD_NAME) then
            Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.namedFromVariable("named") or
                    GameObjectFilter.Creature.namedFromChosenComponent(ChoiceSlot.CARD_NAME)),
                Effects.Goad(EffectTarget.IterationEntity)
            )
    }

    sagaChapter(2) {
        effect = Effects.ChooseCardName(pool = CardNamePool.CREATURE, storeAs = "named", sourceSlot = ChoiceSlot.SECOND_CARD_NAME) then
            Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.namedFromVariable("named") or
                    GameObjectFilter.Creature.namedFromChosenComponent(ChoiceSlot.CARD_NAME) or
                    GameObjectFilter.Creature.namedFromChosenComponent(ChoiceSlot.SECOND_CARD_NAME)),
                Effects.Goad(EffectTarget.IterationEntity)
            )
    }

    sagaChapter(3) {
        effect = Effects.ChooseCardName(pool = CardNamePool.CREATURE, storeAs = "named", sourceSlot = ChoiceSlot.THIRD_CARD_NAME) then
            Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.namedFromVariable("named") or
                    GameObjectFilter.Creature.namedFromChosenComponent(ChoiceSlot.CARD_NAME) or
                    GameObjectFilter.Creature.namedFromChosenComponent(ChoiceSlot.SECOND_CARD_NAME) or
                    GameObjectFilter.Creature.namedFromChosenComponent(ChoiceSlot.THIRD_CARD_NAME)),
                Effects.Goad(EffectTarget.IterationEntity)
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Skinnyelbows"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/adc53534-f362-4871-a594-9855a4923cd0.jpg?1783914658"
    }
}
