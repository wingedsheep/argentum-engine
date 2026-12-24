package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells
import com.wingedsheep.sdk.scripting.predicates.CardPredicate

val ZhulodokVoidGorger = card("Zhulodok, Void Gorger") {
    manaCost = "{5}{C}"
    colorIdentity = ""
    typeLine = "Legendary Creature — Eldrazi"
    power = 7
    toughness = 4
    oracleText = "Colorless spells you cast from your hand with mana value 7 or greater have \"Cascade, cascade.\" " +
        "(When you cast one, exile cards from the top of your library until you exile a nonland card that " +
        "costs less. You may cast it without paying its mana cost. Put the exiled cards on the bottom in a " +
        "random order. Then do it again.)"

    staticAbility {
        ability = GrantKeywordToOwnSpells(
            keyword = Keyword.CASCADE,
            spellFilter = GameObjectFilter.Any.withCardPredicate(CardPredicate.IsColorless).manaValueAtLeast(7),
            fromZone = Zone.HAND
        )
    }

    staticAbility {
        ability = GrantKeywordToOwnSpells(
            keyword = Keyword.CASCADE,
            spellFilter = GameObjectFilter.Any.withCardPredicate(CardPredicate.IsColorless).manaValueAtLeast(7),
            fromZone = Zone.HAND
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "704"
        artist = "Lius Lasahido"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a015461d-4214-4feb-8b04-519c537759eb.jpg?1783915492"
        ruling("2023-07-28", "Due to a 2021 rules change to cascade, not only do you stop exiling cards if you exile a nonland card with lesser mana value than the spell with cascade, but the resulting spell you cast must also have lesser mana value. Previously, in cases where a card's mana value differed from the resulting spell, such as with some modal double-faced cards or cards with an Adventure, you could cast a spell with a higher mana value than the exiled card.")
        ruling("2023-07-28", "Once you announce that you're casting a spell, players can't take action until you've finished casting it. Causing Zhulodok, Void Gorger to leave the battlefield after you've cast a colorless spell from your hand with mana value 7 or greater won't stop that spell's cascade abilities from resolving.")
        ruling("2023-07-28", "If you cast a card \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those to cast the card.")
        ruling("2023-07-28", "Cascade triggers when you cast the spell, meaning that it resolves before that spell. If you end up casting the exiled card, it will go on the stack above the spell with cascade.")
        ruling("2023-07-28", "When the cascade ability resolves, you must exile cards. The only optional part of the ability is whether or not you cast the last card exiled.")
        ruling("2023-07-28", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2023-07-28", "If a spell with cascade is countered, the cascade ability will still resolve normally.")
        ruling("2023-07-28", "The mana value of a split card is determined by the combined mana value of its two halves. If cascade allows you to cast a split card, you may cast either half but not both halves.")
        ruling("2023-07-28", "A spell's mana value is determined only by its mana cost. Ignore any alternative costs, additional costs, cost increases, or cost reductions.")
        ruling("2023-07-28", "Each instance of cascade triggers and resolves separately. The spell you cast due to the first cascade ability will go on the stack on top of the second cascade ability. That spell will resolve before you exile cards for the second cascade ability.")
        ruling("2023-07-28", "You exile the cards face up. All players will be able to see them.")
    }
}
