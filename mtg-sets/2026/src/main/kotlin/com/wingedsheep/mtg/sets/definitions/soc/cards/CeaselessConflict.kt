package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.inCollection
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MoveType

val CeaselessConflict = card("Ceaseless Conflict") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Destroy all creatures. Then create a 3/2 red and white Spirit creature token for each nontoken " +
        "creature you controlled that was destroyed this way."

    spell {
        effect = Effects.Pipeline {
            val yours = gather(GameObjectFilter.Creature.youControl().nontoken())
            val destroyed = moveTracked(
                gather(GameObjectFilter.Creature), CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy
            )
            val fallen = filter(destroyed, GameObjectFilter.Any.inCollection(yours))
            run(Effects.CreateToken(
                count = fallen.count,
                power = 3, toughness = 2,
                colors = setOf(Color.RED, Color.WHITE),
                creatureTypes = setOf("Spirit"),
                imageUri = "https://cards.scryfall.io/normal/front/5/a/5a9c5b21-c770-4fc0-b205-d96862e6be3e.jpg?1783903567"
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Liiga Smilshkalne"
        flavorText = "\"War begets war. We may hope for peace, but it is only ever a brief interlude between bloody ages.\"\n—Plargg, dean of chaos"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0e18f74-7fa6-4e3a-bc80-390a25055205.jpg?1783903866"
    }
}
