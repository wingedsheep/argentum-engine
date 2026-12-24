package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val ReleaseToMemory = card("Release to Memory") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Exile target opponent's graveyard. For each creature card exiled this way, create a 1/1 colorless " +
        "Spirit creature token."

    spell {
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            val graveyard = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.TargetPlayer))
            val exiled = moveTracked(graveyard, CardDestination.ToZone(Zone.EXILE))
            val creatures = filter(exiled, GameObjectFilter.Creature)
            run(Effects.CreateToken(
                count = creatures.count, power = 1, toughness = 1,
                creatureTypes = setOf("Spirit"),
                imageUri = "https://cards.scryfall.io/normal/front/c/a/ca20548f-6324-4858-adbe-87303ff1ca52.jpg?1783923715"
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Alayna Danner"
        flavorText = "\"Those who have passed are beyond war, beyond suffering. Mourn them, envy them, but above all, remember them.\"\n—Light-Paws, Imperial advisor"
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b45c4bbf-2c61-4d49-96c8-34a0fb0d6d02.jpg?1783923996"
    }
}
