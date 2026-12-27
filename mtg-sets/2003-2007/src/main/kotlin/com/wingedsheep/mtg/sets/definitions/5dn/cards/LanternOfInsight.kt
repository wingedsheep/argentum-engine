package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.PlayersRevealTopOfLibrary

val LanternOfInsight = card("Lantern of Insight") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Players play with the top card of their libraries revealed.\n" +
        "{T}, Sacrifice this artifact: Target player shuffles."

    staticAbility {
        ability = PlayersRevealTopOfLibrary
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        val t = target(Targets.Player)
        effect = Effects.ShuffleLibrary(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "135"
        artist = "Greg Hildebrandt"
        flavorText = "Each eye sees a different possibility for tomorrow."
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb0e4c78-75fe-4692-b177-974b148f0614.jpg?1783944378"
        ruling("2013-04-15", "The top card of your library isn't in your hand, so you can't suspend it, cycle it, discard it, or activate any of its activated abilities.")
        ruling("2013-04-15", "If the top card of your library changes while you're casting a spell, playing a land, or activating an ability, the new top card won't be revealed until you finish doing so.")
        ruling("2013-04-15", "When playing with the top card of your library revealed, if an effect tells you to draw several cards, reveal each one before you draw it.")
    }
}
