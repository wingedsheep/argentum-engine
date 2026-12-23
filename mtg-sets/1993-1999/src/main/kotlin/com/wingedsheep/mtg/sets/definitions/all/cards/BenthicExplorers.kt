package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.values.ManaColorSet

val BenthicExplorers = card("Benthic Explorers") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Scout"
    power = 2
    toughness = 4
    oracleText = "{T}, Untap a tapped land an opponent controls: Add one mana of any type that land could produce."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.UntapPermanents(1, GameObjectFilter.Land.opponentControls()))
        manaAbility = true
        effect = Effects.AddManaOfChoice(ManaColorSet.UntappedLand(includeColorless = true))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "24a"
        artist = "Greg Simanson"
        flavorText = "The rising oceans brought new lakes—and new terrors—to Terisiare. The Explorers found their ancient enemies spawning everywhere."
        imageUri = "https://cards.scryfall.io/normal/front/1/4/146eb650-92c8-48a9-a40d-e7bba6545f36.jpg?1783947196"
        ruling("2009-10-01", "Untapping a tapped land an opponent controls is part of the cost of Benthic Explorers's ability. If no opponent controls a tapped land, the ability can't be activated.")
        ruling("2009-10-01", "The types of mana are white, blue, black, red, green, and colorless.")
        ruling("2009-10-01", "Benthic Explorers checks the effects of all mana-producing abilities of the land untapped to pay its cost, but it doesn't check the costs of those abilities. For example, Vivid Crag has the ability \"{T}, Remove a charge counter from Vivid Crag: Add one mana of any color.\" If you untap a tapped Vivid Crag an opponent controls while paying for Benthic Explorers's ability, you can add one mana of any color. It doesn't matter whether that Vivid Crag has a charge counter on it.")
        ruling("2009-10-01", "When determining what types of mana an opponent's land could produce, take into account any applicable replacement effects that would apply to that land's mana abilities (such as Contamination's effect, for example). If there is more than one, consider them in any possible order.")
        ruling("2009-10-01", "Benthic Explorers doesn't care about any restrictions or riders an opponent's land (such as Ancient Ziggurat or Hall of the Bandit Lord) puts on the mana it produces. It just cares about types of mana.")
        ruling("2004-10-04", "This ability is not targeted any more.")
    }
}
