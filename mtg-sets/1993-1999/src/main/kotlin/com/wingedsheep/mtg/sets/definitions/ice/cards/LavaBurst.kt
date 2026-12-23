package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val LavaBurst = card("Lava Burst") {
    manaCost = "{X}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Lava Burst deals X damage to any target. If Lava Burst would deal damage to a creature, that " +
        "damage can't be prevented or dealt instead to another permanent or player."

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(
            DynamicAmounts.xValue(), t, creatureDamageCantBePreventedOrRedirected = true
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "198"
        artist = "Tom Wänerstrand"
        flavorText = "\"Overkill? This isn't a game of Kick-the-Ouphe!\"\n—Jaya Ballard, Task Mage"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/79dc0e20-5790-4927-8432-cf0e9b7381d4.jpg?1783947487"
        ruling("2008-10-01", "Prevention and redirection effects will have no effect on damage dealt by Lava Burst to a creature. However, they will work on damage that Lava Burst would deal to a player.")
        ruling("2008-10-01", "A creature dealt damage by Lava Burst may be regenerated.")
    }
}
