package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect

val JestersCap = card("Jester's Cap") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}, Sacrifice this artifact: Search target player's library for three cards and exile them. " +
        "Then that player shuffles."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY, player.asPlayer), search = true)
            val found = chooseExactly(3, library, prompt = "Search the targeted library for three cards to exile")
            exile(found, player.asPlayer)
            run(Effects.ShuffleLibrary(player))
            run(EmitLibrarySearchedEventEffect)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "324"
        artist = "Dan Frazier"
        flavorText = "\"Know your foes' strengths as well as their weaknesses.\"\n—Arcum Dagsson, Soldevi Machinist"
        imageUri = "https://cards.scryfall.io/normal/front/4/7/47ac44d0-8090-4e7b-ac47-c567294f185e.jpg?1783947458"
        ruling("2022-12-08", "As long as there are three or more cards in that library, you must find three cards and exile them. If there are fewer than three cards in the player's library, you exile all of them.")
    }
}
