package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersUntapped
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.values.LandControllerScope
import com.wingedsheep.sdk.scripting.values.ManaColorSet

val GondGate = card("Gond Gate") {
    colorIdentity = ""
    typeLine = "Land — Gate"
    oracleText = "Gates you control enter untapped.\n" +
        "{T}: Add {C}.\n" +
        "{T}: Add one mana of any color that a Gate you control could produce."

    replacementEffect(EntersUntapped(EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Land.withSubtype("Gate").youControl(), to = Zone.BATTLEFIELD)))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfChoice(ManaColorSet.LandsCouldProduce(LandControllerScope.YOU, GameObjectFilter.Land.withSubtype("Gate")))
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "353"
        artist = "Kamila Szutenberg"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/746672d9-7c6b-415e-9f34-3cc3ac557008.jpg?1783922658"
    }
}
