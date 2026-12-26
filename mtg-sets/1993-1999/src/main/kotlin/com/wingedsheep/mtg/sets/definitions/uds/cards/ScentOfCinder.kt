package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val ScentOfCinder = card("Scent of Cinder") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Reveal any number of red cards in your hand. Scent of Cinder deals X damage to any target, where " +
        "X is the number of cards revealed this way."

    spell {
        val t = target(Targets.Any)
        effect = Effects.Pipeline {
            val cards = gather(Zone.HAND, Player.You, GameObjectFilter.Any.withColor(Color.RED))
            val revealed = chooseAnyNumber(
                from = cards, prompt = "Reveal any number of red cards from your hand"
            )
            reveal(revealed)
            run(Effects.DealDamage(revealed.count, t))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "96"
        artist = "Marc Fishman"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c030eca0-bc5f-403b-8600-1f295fc85fee.jpg?1783946065"
        ruling("2004-10-04", "You reveal cards, and thereby set the value of X, on resolution.")
    }
}
