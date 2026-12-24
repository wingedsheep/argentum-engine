package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LetTheGalaxyBurn = card("Let the Galaxy Burn") {
    manaCost = "{X}{5}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Cascade (When you cast this spell, exile cards from the top of your library until you exile a " +
        "nonland card that costs less. You may cast it without paying its mana cost. Put the exiled cards " +
        "on the bottom in a random order.)\n" +
        "Let the Galaxy Burn deals X plus 2 damage to each creature that didn't enter this turn."

    keywords(Keyword.CASCADE)

    // Cascade: the cast trigger the keyword abbreviates (CR 702.85a).
    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.Cascade
        description = "Cascade"
    }

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withStatePredicate(StatePredicate.Not(StatePredicate.EnteredThisTurn()))),
            Effects.DealDamage(DynamicAmounts.xValue() + 2, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Evan Shipard"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/1120636b-d28b-4226-a1ba-cb42654c5a90.jpg?1783920887"
        ruling("2022-10-07", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2022-10-07", "Due to a 2021 rules change to cascade, not only do you stop exiling cards if you exile a nonland card with lesser mana value than the spell with cascade, but the resulting spell you cast must also have lesser mana value. Previously, in cases where a card's mana value differed from the resulting spell, such as with some modal double-faced cards or cards with an Adventure, you could cast a spell with a higher mana value than the exiled card.")
        ruling("2022-10-07", "You exile the cards face up. All players will be able to see them.")
        ruling("2022-10-07", "If you cast a card \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those to cast the card.")
        ruling("2022-10-07", "Cascade triggers when you cast the spell, meaning that it resolves before that spell. If you end up casting the exiled card, it will go on the stack above the spell with cascade.")
        ruling("2022-10-07", "A spell's mana value is determined only by its mana cost. Ignore any alternative costs, additional costs, cost increases, or cost reductions.")
        ruling("2022-10-07", "Two new cards in this set give the next spell you cast cascade. This means that the next spell you cast gains cascade as you begin to cast it by putting it on the stack, and the cascade ability will trigger when you finish casting that spell.")
        ruling("2022-10-07", "If a spell with cascade is countered, the cascade ability will still resolve normally.")
        ruling("2022-10-07", "When the cascade ability resolves, you must exile cards. The only optional part of the ability is whether or not you cast the last card exiled.")
    }
}
