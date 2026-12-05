package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Gelatinous Genesis — Rise of the Eldrazi #183
 * {X}{X}{G} · Sorcery
 *
 * Create X X/X green Ooze creature tokens.
 *
 * Both the token count and each token's size read X at resolution.
 */
val GelatinousGenesis = card("Gelatinous Genesis") {
    manaCost = "{X}{X}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Create X X/X green Ooze creature tokens."

    spell {
        effect = Effects.CreateToken(
            count = DynamicAmounts.xValue(),
            power = 0,
            toughness = 0,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Ooze"),
            dynamicPower = DynamicAmounts.xValue(),
            dynamicToughness = DynamicAmounts.xValue(),
            imageUri = "https://cards.scryfall.io/normal/front/d/4/d49e91df-0647-4c9f-9c3e-fb8c77c4886c.jpg?1783941946",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "183"
        artist = "Daniel Ljunggren"
        flavorText = "Even as the world was left cracked and gory by the marauding Eldrazi, new life began to drip from its wounds."
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1ea40dc5-de1b-4d2b-ae0e-df8e52876647.jpg?1783941966"
        ruling("2020-08-07", "For example, if you choose for X to be 1, you pay {2}{G} and create one 1/1 Ooze. If X is 2, you pay {4}{G} and create two 2/2 Oozes. If X is 3, {6}{G} gets you three 3/3 Oozes, and so on.")
    }
}
