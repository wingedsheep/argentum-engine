package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersOnlyIfPaid
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BalduvianTradingPost = card("Balduvian Trading Post") {
    colorIdentity = "R"
    typeLine = "Land"
    oracleText = "If this land would enter, sacrifice an untapped Mountain instead. If you do, put this land onto " +
        "the battlefield. If you don't, put it into its owner's graveyard.\n" +
        "{T}: Add {C}{R}.\n" +
        "{1}, {T}: This land deals 1 damage to target attacking creature."

    replacementEffect(EntersOnlyIfPaid(
        cost = Costs.pay.Sacrifice(GameObjectFilter.Land.withSubtype("Mountain").untapped()),
        paymentOptional = false
    ))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1) then Effects.AddMana(Color.RED)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val attacker = target(TargetFilter(GameObjectFilter.Creature.attacking()))
        effect = Effects.DealDamage(1, attacker)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "Tom Wänerstrand"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a329ff98-36fd-44c3-b037-dcc6e78ee61e.jpg?1783947157"
        ruling("2004-10-04", "You sacrifice the Mountain before this card is put onto the battlefield, and do so no matter how it is put onto the battlefield.")
        ruling("2004-10-04", "This card produces two different types of mana. If an effect adds one mana of the same type as the mana produced by this card, you choose which of the two types it produces.")
    }
}
