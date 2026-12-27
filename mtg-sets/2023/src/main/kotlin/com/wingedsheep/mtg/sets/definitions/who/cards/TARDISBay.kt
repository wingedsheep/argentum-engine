package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TARDISBay = card("TARDIS Bay") {
    colorIdentity = ""
    typeLine = "Plane — Gallifrey"
    oracleText = "The first spell you cast during each of your turns with mana value 2 or greater has cascade. (When you cast that spell, exile cards from the top of your library until you exile a nonland card that costs less. You may cast it without paying its mana cost. Put the exiled cards on the bottom in a random order.)\nWhen chaos ensues, gain control of target artifact. Then planeswalk."

    staticAbility {
        ability = GrantKeywordToOwnSpells(
            keyword = Keyword.CASCADE,
            spellFilter = GameObjectFilter.Any.manaValueAtLeast(2),
            firstEachTurn = true,
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.GainControl(target(TargetFilter.Artifact)) then VariantEffects.planeswalk()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "601"
        artist = "Erikas Perl"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e2d8456-6e3c-42ee-8bd4-215db5fbda98.jpg?1783914451"
        ruling("2023-10-13", "Cascade triggers when you cast the spell, meaning that it resolves before that spell. If you end up casting the exiled card, it will go on the stack above the spell with cascade.")
        ruling("2023-10-13", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2023-10-13", "If a spell has multiple instances of cascade, each one triggers separately.")
        ruling("2023-10-13", "Due to a 2021 rules change to cascade, not only do you stop exiling cards if you exile a nonland card with lesser mana value than the spell with cascade, but the resulting spell you cast must also have lesser mana value. Previously, in cases where a card's mana value differed from the resulting spell, such as with some modal double-faced cards or cards with an Adventure, you could cast a spell with a higher mana value than the exiled card.")
        ruling("2023-10-13", "You exile the cards face up. All players will be able to see them.")
        ruling("2023-10-13", "If a spell with cascade is countered, the cascade ability will still resolve normally.")
        ruling("2023-10-13", "When the cascade ability resolves, you must exile cards. The only optional part of the ability is whether or not you cast the last card exiled.")
        ruling("2023-10-13", "If you cast a card \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those to cast the card.")
        ruling("2023-10-13", "A spell's mana value is determined only by its mana cost. Ignore any alternative costs, additional costs, cost increases, or cost reductions.")
    }
}
