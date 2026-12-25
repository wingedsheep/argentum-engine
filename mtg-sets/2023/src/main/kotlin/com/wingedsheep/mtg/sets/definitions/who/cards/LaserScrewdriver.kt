package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LaserScrewdriver = card("Laser Screwdriver") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Add one mana of any color.\n" +
        "{1}, {T}: Tap target artifact.\n" +
        "{2}, {T}: Surveil 1. (Look at the top card of your library. You may put that card into your " +
        "graveyard.)\n" +
        "{3}, {T}: Goad target creature. (Until your next turn, it attacks each combat if able and attacks " +
        "a player other than you if able.)"

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val t = target(TargetFilter.Artifact)
        effect = Effects.Tap(t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.Surveil(1)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.Goad(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "178"
        artist = "Hector Ortiz"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e646af0-1a7a-4e2c-83ba-78e748737846.jpg?1783914615"
    }
}
