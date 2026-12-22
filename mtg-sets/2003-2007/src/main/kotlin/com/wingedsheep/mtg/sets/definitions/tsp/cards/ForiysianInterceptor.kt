package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanBlockAdditionalForCreatureGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Foriysian Interceptor — Time Spiral #18
 * {3}{W} · Creature — Human Soldier · 0/5 · Common
 *
 * Flash
 * Defender
 * This creature can block an additional creature each combat.
 */
val ForiysianInterceptor = card("Foriysian Interceptor") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 0
    toughness = 5
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)\n" +
        "Defender\n" +
        "This creature can block an additional creature each combat."

    keywords(Keyword.FLASH, Keyword.DEFENDER)

    staticAbility {
        ability = CanBlockAdditionalForCreatureGroup(
            count = 1,
            filter = GroupFilter.source(),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "18"
        artist = "Anson Maddocks"
        flavorText = "A focal point for time rifts, Foriys contends simultaneously with foes both new and old."
        imageUri = "https://cards.scryfall.io/normal/front/8/3/833a3622-9f24-47a3-816f-1732c0e077d0.jpg?1783943255"
        ruling("2006-09-25", "The third ability normally lets Foriysian Interceptor block two creatures. If another effect also lets it block an additional creature, the effects are cumulative.")
        ruling("2006-09-25", "If an effect says Foriysian Interceptor can't block, then it can't block any creatures.")
    }
}
