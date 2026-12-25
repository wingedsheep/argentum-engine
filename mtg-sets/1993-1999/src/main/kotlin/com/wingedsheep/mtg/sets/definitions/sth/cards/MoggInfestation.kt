package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val MoggInfestation = card("Mogg Infestation") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Destroy all creatures target player controls. For each creature that died this way, that player " +
        "creates two 1/1 red Goblin creature tokens."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val destroyed = runStoringCollection {
                Effects.DestroyAll(GameObjectFilter.Creature.targetPlayerControls(), storeDestroyedAs = it)
            }
            // A creature exiled instead (Rest in Peace) was destroyed but didn't die.
            val died = filter(destroyed, GameObjectFilter.Any.currentlyIn(Zone.GRAVEYARD))
            run(Effects.ForEachInCollection(
                died,
                Effects.CreateToken(1, 1, setOf(Color.RED), setOf("Goblin"), count = 2, controller = t)
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "93"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a91aa6f-cb2f-4aad-9415-bba4eb9b76ca.jpg?1783946554"
    }
}
