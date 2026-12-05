package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Tuktuk the Explorer
 * {2}{R}
 * Legendary Creature — Goblin
 * 1/1
 *
 * Haste
 * When Tuktuk the Explorer dies, create Tuktuk the Returned, a legendary 5/5 colorless
 * Goblin Golem artifact creature token.
 *
 * The token is named "Tuktuk the Returned" (not after its creature types) and is legendary,
 * so [Effects.CreateToken] gets `name`, `legendary` and `artifactToken` explicitly. Its art is
 * ROE's own token printing (`troe`).
 */
val TuktukTheExplorer = card("Tuktuk the Explorer") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Goblin"
    oracleText = "Haste\n" +
        "When Tuktuk the Explorer dies, create Tuktuk the Returned, a legendary 5/5 colorless " +
        "Goblin Golem artifact creature token."
    power = 1
    toughness = 1

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.CreateToken(
            power = 5,
            toughness = 5,
            creatureTypes = setOf("Goblin", "Golem"),
            name = "Tuktuk the Returned",
            legendary = true,
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/1/1/11f55fa2-bb6f-4609-85ec-72703638fbd9.jpg?1783941946"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "169"
        artist = "Volkan Baǵa"
        flavorText = "Remade by Eldrazi magic, Tuktuk inspired an entire clan of misguided goblins."
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd23ab54-1eec-4bb4-81ce-b5cbe83fa940.jpg?1783941970"
        ruling(
            "2010-06-15",
            "Both Tuktuk the Explorer and Tuktuk the Returned are legendary creatures. However, since " +
                "they have different names, one of each may coexist without being affected by the \"legend rule.\""
        )
    }
}
