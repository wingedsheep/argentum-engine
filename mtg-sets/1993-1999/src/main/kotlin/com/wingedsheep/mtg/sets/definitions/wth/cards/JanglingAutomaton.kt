package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val JanglingAutomaton = card("Jangling Automaton") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 3
    toughness = 2
    oracleText = "Whenever this creature attacks, untap all creatures defending player controls."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val defenders = gather(GameObjectFilter.Creature, player = Player.DefendingPlayer)
            run(Effects.TapCollection(defenders, tap = false))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "151"
        artist = "Adam Rex"
        flavorText = "\"We always look upon our first creations as masterpieces, no matter how awful they are.\"\n—Hanna, *Weatherlight* navigator"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e2a427b-9869-4059-aeeb-d9b97b324e4e.jpg?1783946714"
    }
}
