package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OrcishFarmer = card("Orcish Farmer") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Orc"
    power = 2
    toughness = 2
    oracleText = "{T}: Target land becomes a Swamp until its controller's next untap step."

    activatedAbility {
        cost = Costs.Tap
        val land = target(TargetFilter.Land)
        effect = Effects.SetLandType(
            landType = "Swamp",
            target = land,
            duration = Duration.UntilAfterAffectedControllersNextUntap(beforeUntap = true)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "207"
        artist = "Dan Frazier"
        flavorText = "\"Yes, the Farmers keep our soldiers fed. But why do they have to make every battlefield a pigpen?\"\n—Toothlicker Harj, Orcish Captain"
        imageUri = "https://cards.scryfall.io/normal/front/e/f/efa5beef-d609-4809-a813-621b0b4cff7f.jpg?1783947484"
        ruling("2008-10-01", "This ability changes the targeted land’s land types. It doesn’t affect its name, its supertypes (such as whether or not it’s legendary, snow, or basic), or its other types (if it’s also a creature, for example). The ability will cause the land to lose all of its printed abilities and gain the ability “{T}: Add {B}.”")
    }
}
