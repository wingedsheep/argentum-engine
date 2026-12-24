package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CallForthTheTempest = card("Call Forth the Tempest") {
    manaCost = "{5}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Cascade, cascade (When you cast this spell, exile cards from the top of your library until you " +
        "exile a nonland card that costs less. You may cast it without paying its mana cost. Put the " +
        "exiled cards on the bottom of your library in a random order. Then do it again.)\n" +
        "Call Forth the Tempest deals damage to each creature your opponents control equal to the total " +
        "mana value of other spells you've cast this turn."

    keywords(Keyword.CASCADE)

    repeat(2) {
        triggeredAbility {
            trigger = Triggers.self.isCast()
            effect = Effects.Cascade
            description = "Cascade"
        }
    }

    spell {
        effect = Patterns.Group.dealDamageToAll(
            DynamicAmounts.totalManaValueOfSpellsCastThisTurn(excludeSelf = true),
            GroupFilter(GameObjectFilter.Creature.opponentControls())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "509"
        artist = "Campbell White"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81d6b979-251a-4736-86f0-35a6c8b492c9.jpg?1783914194"
        ruling("2023-11-03", "You exile the cards face up. All players will be able to see them.")
        ruling("2023-11-03", "When the cascade ability resolves, you must exile cards. The only optional part of the ability is whether or not you cast the last card exiled.")
        ruling("2023-11-03", "Count the mana values of all other spells you've cast this turn before Call Forth the Tempest resolved, including any spells that you've cast due to Call Forth the Tempest's cascade abilities. It doesn't matter whether those spells resolved; you only need to have cast them. Conversely, if you copy a spell without casting it, you won't include that copy's mana value in the amount of damage Call Forth the Tempest deals.")
        ruling("2023-11-03", "Due to a 2021 rules change to cascade, not only do you stop exiling cards if you exile a nonland card with lesser mana value than the spell with cascade, but the resulting spell you cast must also have lesser mana value. Previously, in cases where a card's mana value differed from the resulting spell, such as with some modal double-faced cards or cards with an Adventure, you could cast a spell with a higher mana value than the exiled card.")
        ruling("2023-11-03", "If you cast a card \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those to cast the card.")
        ruling("2023-11-03", "If a spell with cascade is countered, the cascade ability will still resolve normally.")
        ruling("2023-11-03", "No matter what spell you cast with the first cascade ability (or with any cascade abilities that result from casting that spell), the second cascade ability will look for a card with mana value less than Call Forth the Tempest's mana value of 8.")
        ruling("2023-11-03", "Cascade triggers when you cast the spell, meaning that it resolves before that spell. If you end up casting the exiled card, it will go on the stack above the spell with cascade.")
        ruling("2023-11-03", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2023-11-03", "Each instance of cascade triggers and resolves separately. The spell you cast due to the first cascade ability will go on the stack on top of the second cascade ability. That spell will resolve before you exile cards for the second cascade ability.")
        ruling("2023-11-03", "A spell's mana value is determined only by its mana cost. Ignore any alternative costs, additional costs, cost increases, or cost reductions.")
    }
}
