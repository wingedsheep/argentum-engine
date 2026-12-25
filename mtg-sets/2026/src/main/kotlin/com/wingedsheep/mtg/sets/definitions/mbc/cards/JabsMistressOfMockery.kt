package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AdditionalSourceTriggers
import com.wingedsheep.sdk.scripting.GameObjectFilter

val JabsMistressOfMockery = card("Jabs, Mistress of Mockery") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Rogue"
    power = 2
    toughness = 3
    oracleText = "If a triggered ability of a permanent you control but don't own triggers, that ability triggers " +
        "an additional time."

    staticAbility {
        ability = AdditionalSourceTriggers(
            sourceFilter = GameObjectFilter.Permanent.youDontOwn(),
            excludeSelf = false,
            description = "If a triggered ability of a permanent you control but don't own triggers, it triggers an additional time"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Leanna Crossan"
        flavorText = "All her shows have a captive audience."
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97ef5bee-81d8-4dc2-9ad8-7b6a8fac5026.jpg?1792739897"
    }
}
