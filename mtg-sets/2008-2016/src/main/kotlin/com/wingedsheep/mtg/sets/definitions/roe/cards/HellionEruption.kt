package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Hellion Eruption — Rise of the Eldrazi #151
 * {5}{R} · Sorcery
 *
 * Sacrifice all creatures you control, then create that many 4/4 red Hellion creature tokens.
 *
 * Gather every creature you control, sacrifice them all (a real sacrifice, so sacrifice and
 * dies triggers fire), then create one Hellion per creature gathered. Sacrifice can't be prevented,
 * so the gathered count is the number sacrificed. The token art resolves from ROE's Hellion token.
 */
val HellionEruption = card("Hellion Eruption") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Sacrifice all creatures you control, then create that many 4/4 red Hellion creature tokens."

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature, player = Player.You)
            sacrifice(creatures)
            run(
                Effects.CreateToken(
                    power = 4,
                    toughness = 4,
                    colors = setOf(Color.RED),
                    creatureTypes = setOf("Hellion"),
                    count = creatures.count
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "151"
        artist = "Anthony Francisco"
        flavorText = "Just when you thought you'd be safe, in the middle of an open field with no Eldrazi " +
            "around for miles."
        imageUri = "https://cards.scryfall.io/normal/front/6/5/6529c92e-c79b-4953-8bd0-50ceae2ce261.jpg?1783941974"
    }
}
