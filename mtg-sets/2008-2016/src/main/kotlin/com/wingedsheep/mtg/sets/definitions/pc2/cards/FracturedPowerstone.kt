package com.wingedsheep.mtg.sets.definitions.pc2.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val FracturedPowerstone = card("Fractured Powerstone") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Add {C}.\n" +
        "{T}: Roll the planar die. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.RollPlanarDie()
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "111"
        artist = "Rob Alexander"
        flavorText = "The Thran learned to capture mana, but power inevitably escapes its bonds."
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b18bdf58-99b7-4307-b6a5-186ff1594fbb.jpg?1783940590"
        ruling("2012-06-01", "In non-Planechase games, Fractured Powerstone's second ability will have no effect.")
        ruling("2012-06-01", "Rolling the planar die this way doesn't count when determining the cost of the special action of rolling the planar die. For example, if you roll the planar die twice in a turn, then activate Fractured Powerstone to roll it a third time, rolling the planar die again that turn will cost {2}.")
    }
}
