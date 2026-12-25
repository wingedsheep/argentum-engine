package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player

val SmolderingStagecoach = card("Smoldering Stagecoach") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Artifact — Vehicle"
    toughness = 5
    oracleText = "Smoldering Stagecoach's power is equal to the number of instant and sorcery cards in your " +
        "graveyard.\n" +
        "Whenever this Vehicle attacks, the next instant spell and the next sorcery spell you cast this " +
        "turn each have cascade.\n" +
        "Crew 2"

    dynamicPower(DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.InstantOrSorcery))

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.GrantNextSpellKeyword(Keyword.CASCADE, GameObjectFilter.Instant) then
            Effects.GrantNextSpellKeyword(Keyword.CASCADE, GameObjectFilter.Sorcery)
    }

    keywordAbility(KeywordAbility.crew(2))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Billy Christian"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a39d6484-6530-4237-84b9-68ab8a056e7c.jpg?1783911964"
        ruling("2024-04-12", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2024-04-12", "The ability that defines Smoldering Stagecoach's power works in all zones, not just the battlefield.")
        ruling("2024-04-12", "Cascade triggers when you cast the spell, meaning that it resolves before that spell. If you end up casting the exiled card, it will go on the stack above the spell with cascade.")
        ruling("2024-04-12", "You exile the cards face up. All players will be able to see them.")
        ruling("2024-04-12", "If you cast a spell \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the spell has any mandatory additional costs, you must pay those to cast the card.")
        ruling("2024-04-12", "If a spell with cascade is countered, the cascade ability will still resolve normally.")
        ruling("2024-04-12", "Due to a 2021 rules change to cascade, not only do you stop exiling cards if you exile a nonland card with lesser mana value than the spell with cascade, but the resulting spell you cast must also have lesser mana value. Previously, in cases where a card's mana value differed from the resulting spell, such as with some modal double-faced cards or cards with an Adventure, you could cast a spell with a higher mana value than the exiled card.")
        ruling("2024-04-12", "The mana value of a split card is determined by the combined mana cost of its two halves. If cascade allows you to cast a split card, you may cast either half but not both halves.")
        ruling("2024-04-12", "When the cascade ability resolves, you must exile cards. The only optional part of the ability is whether you cast the last card exiled.")
        ruling("2024-04-12", "\"Cascade\" means \"When you cast this spell, exile cards from the top of your library until you exile a nonland card whose mana value is less than this spell's mana value. You may cast that card without paying its mana cost if the resulting spell's mana value is less than this spell's mana value. Then put all cards exiled this way that weren't cast on the bottom of your library in a random order.\"")
        ruling("2024-04-12", "A spell's mana value is determined only by its mana cost. Ignore any alternative costs, additional costs, cost increases, or cost reductions.")
    }
}
