package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersOnlyIfPaid
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val SoldeviExcavations = card("Soldevi Excavations") {
    colorIdentity = "U"
    typeLine = "Land"
    oracleText = "If this land would enter, sacrifice an untapped Island instead. If you do, put this land onto the " +
        "battlefield. If you don't, put it into its owner's graveyard.\n" +
        "{T}: Add {C}{U}.\n" +
        "{1}, {T}: Scry 1."

    replacementEffect(EntersOnlyIfPaid(
        cost = Costs.pay.Sacrifice(GameObjectFilter.Land.withSubtype("Island").untapped()),
        paymentOptional = false
    ))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1) then Effects.AddMana(Color.BLUE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.Scry(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "143"
        artist = "Liz Danforth"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8dbda146-ed0a-4bf6-b99d-dc6d59bd9447.jpg?1783947158"
        ruling("2004-10-04", "This card produces two different types of mana. If an effect adds one mana of the same type as the mana produced by this card, you choose which of the two types it produces.")
    }
}
