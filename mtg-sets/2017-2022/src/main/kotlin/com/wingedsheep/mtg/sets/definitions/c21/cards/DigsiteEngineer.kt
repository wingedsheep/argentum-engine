package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val DigsiteEngineer = card("Digsite Engineer") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Dwarf Artificer"
    power = 3
    toughness = 3
    oracleText = "Whenever you cast an artifact spell, you may pay {2}. If you do, create a 0/0 colorless Construct " +
        "artifact creature token with \"This token gets +1/+1 for each artifact you control.\""

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Artifact)
        effect = Effects.MayPay(
            Effects.PayMana("{2}"),
            Effects.CreateToken(
                power = 0,
                toughness = 0,
                creatureTypes = setOf("Construct"),
                artifactToken = true,
                staticAbilities = listOf(
                    GrantDynamicStats(
                        filter = GroupFilter.source(),
                        powerBonus = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count(),
                        toughnessBonus = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count(),
                    )
                ),
                imageUri = "https://cards.scryfall.io/normal/front/0/0/008d3b2e-a5e6-4ac2-85a0-82628333b80c.jpg?1783927197",
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Zoltan Boros"
        flavorText = "\"Dig over there, you bolthead!\""
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d79b8974-796c-4f88-a0cb-5afbaf26fd24.jpg?1783927609"
        ruling("2021-04-16", "The token gets created before the artifact spell that triggered its creation resolves. Fortunately, the token counts itself, so it's at least 1/1.")
    }
}
