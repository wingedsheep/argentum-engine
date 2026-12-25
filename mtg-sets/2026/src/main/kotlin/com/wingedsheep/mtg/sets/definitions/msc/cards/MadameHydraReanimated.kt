package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MadameHydraReanimated = card("Madame Hydra, Reanimated") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Horror Villain"
    power = 2
    toughness = 2
    oracleText = "Menace (This creature can't be blocked except by two or more creatures.)\n" +
        "Madame Hydra gets +1/+1 for each creature card in your graveyard.\n" +
        "Whenever Madame Hydra enters or attacks, mill two cards. (Put the top two cards of your library " +
        "into your graveyard.)"

    keywords(Keyword.MENACE)

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = DynamicAmounts.creatureCardsInYourGraveyard(),
            toughnessBonus = DynamicAmounts.creatureCardsInYourGraveyard()
        )
    }

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Patterns.Library.mill(2)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "538"
        artist = "Jennifer Hrabota Lesser"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c831bdda-06a9-465a-bec5-2b380d28d82a.jpg?1783903101"
    }
}
