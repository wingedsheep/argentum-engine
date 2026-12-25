package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.RollAdditionalDice
import com.wingedsheep.sdk.scripting.TimingRule

val IchorElixir = card("Ichor Elixir") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "If you would roll one or more planar dice, instead roll that many planar dice plus one and ignore " +
        "one.\n" +
        "{T}: Add {C}{C}."

    staticAbility {
        ability = RollAdditionalDice(planarOnly = true)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(2)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Warren Mahy"
        flavorText = "The corrupted essence of Kaldheim's World Tree became the seed from which New Phyrexia's Realmbreaker grew."
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5ff34beb-9a69-4e15-91d3-be2100b73797.jpg?1783917270"
    }
}
