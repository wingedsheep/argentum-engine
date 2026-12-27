package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MarchOfSouls = card("March of Souls") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Destroy all creatures. They can't be regenerated. For each creature destroyed this way, its " +
        "controller creates a 1/1 white Spirit creature token with flying."

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature)
            val controllers = captureControllers(creatures)
            val destroyed = moveTracked(
                creatures, CardDestination.ToZone(Zone.GRAVEYARD),
                moveType = MoveType.Destroy, noRegenerate = true
            )
            forEachCaptured(destroyed, creatures, controllers) { count ->
                run(
                    Effects.CreateToken(
                        count = count.amount,
                        power = 1,
                        toughness = 1,
                        colors = setOf(Color.WHITE),
                        creatureTypes = setOf("Spirit"),
                        keywords = setOf(Keyword.FLYING),
                        controller = EffectTarget.Controller
                    )
                )
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Marc Fishman"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f07dd0f1-b80b-4af0-ae76-907ec55ec7d5.jpg?1783945629"
    }
}
