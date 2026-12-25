package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells

val ImotiCelebrantOfBounty = card("Imoti, Celebrant of Bounty") {
    manaCost = "{3}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Snake Druid"
    power = 3
    toughness = 1
    oracleText = "Cascade (When you cast this spell, exile cards from the top of your library until you exile a " +
        "nonland card that costs less. You may cast it without paying its mana cost. Put the exiled cards " +
        "on the bottom in a random order.)\n" +
        "Spells you cast with mana value 6 or greater have cascade."

    keywords(Keyword.CASCADE)

    // Cascade: the cast trigger the keyword abbreviates (CR 702.85a).
    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.Cascade
        description = "Cascade"
    }

    staticAbility {
        ability = GrantKeywordToOwnSpells(Keyword.CASCADE, GameObjectFilter.Any.manaValueAtLeast(6))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "280"
        artist = "Ekaterina Burmak"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8afceb13-877a-4256-9ba6-851b6924ffd9.jpg?1783928775"
        ruling("2020-11-10", "Once you announce that you're casting a spell, players can't take actions until you've finished casting it. Causing Imoti, Celebrant of Bounty to leave the battlefield after a spell with mana value 6 or greater has been cast won't stop that spell's cascade ability from resolving.")
        ruling("2020-11-10", "In some unusual situations, you may lose control of Imoti during the process of casting a spell with mana value 6 or greater. In those situations, that spell won't have cascade.")
        ruling("2021-06-18", "The mana value of a split card is determined by the combined mana cost of its two halves. If cascade allows you to cast a split card, you may cast either half but not both halves.")
        ruling("2021-06-18", "Due to a 2021 rules change to cascade, not only do you stop exiling cards if you exile a nonland card with lesser mana value than the spell with cascade, but the resulting spell you cast must also have lesser mana value. Previously, in cases where a card's mana value differed from the resulting spell, such as with some modal double-faced cards or cards with an Adventure, you could cast a spell with a higher mana value than the exiled card.")
        ruling("2021-06-18", "When the cascade ability resolves, you must exile cards. The only optional part of the ability is whether or not you cast the last card exiled.")
        ruling("2021-06-18", "A spell's mana value is determined only by its mana cost. Ignore any alternative costs, additional costs, cost increases, or cost reductions.")
        ruling("2021-06-18", "You exile the cards face up. All players will be able to see them.")
        ruling("2021-06-18", "Cascade triggers when you cast the spell, meaning that it resolves before that spell. If you end up casting the exiled card, it will go on the stack above the spell with cascade.")
        ruling("2021-06-18", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2021-06-18", "If you cast a card \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those to cast the card.")
        ruling("2021-06-18", "If a spell with cascade is countered, the cascade ability will still resolve normally.")
    }
}
