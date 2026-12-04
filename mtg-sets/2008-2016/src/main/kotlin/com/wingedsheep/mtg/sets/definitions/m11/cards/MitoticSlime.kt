package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TriggeredAbility

/**
 * Mitotic Slime — Magic 2011 #185 (canonical printing)
 * {4}{G} · Creature — Ooze · 4/4
 *
 * When this creature dies, create two 2/2 green Ooze creature tokens. They have "When this token
 * dies, create two 1/1 green Ooze creature tokens."
 *
 * Same nested-token shape as Reef Worm: the 2/2s carry their own dies trigger in
 * `triggeredAbilities`; the 1/1s are vanilla. The 2/2s take their art from the printing set's
 * token rows (sourced off Mitotic Slime). The 1/1s are created by a 2/2 token that has already
 * left the game, so no printing set is reachable from their source — their M11 art is pinned here.
 */
val MitoticSlime = card("Mitotic Slime") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ooze"
    power = 4
    toughness = 4
    oracleText = "When this creature dies, create two 2/2 green Ooze creature tokens. They have " +
        "\"When this token dies, create two 1/1 green Ooze creature tokens.\""

    val smallOozes = Effects.CreateToken(
        power = 1,
        toughness = 1,
        colors = setOf(Color.GREEN),
        creatureTypes = setOf("Ooze"),
        count = 2,
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24edd312-ef8e-48a0-8532-13e072daa00f.jpg?1783941779",
    )
    val mediumOozes = Effects.CreateToken(
        power = 2,
        toughness = 2,
        colors = setOf(Color.GREEN),
        creatureTypes = setOf("Ooze"),
        count = 2,
        triggeredAbilities = listOf(
            TriggeredAbility.create(trigger = Triggers.self.dies(), effect = smallOozes),
        ),
    )

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = mediumOozes
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "185"
        artist = "Raymond Swanland"
        imageUri = "https://cards.scryfall.io/normal/front/9/6/967c8cfa-76b8-4a17-be63-947490b64d85.jpg?1783941795"
    }
}
