package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersOnlyIfPaid
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val LakeOfTheDead = card("Lake of the Dead") {
    colorIdentity = "B"
    typeLine = "Land"
    oracleText = "If this land would enter, sacrifice a Swamp instead. If you do, put this land onto the " +
        "battlefield. If you don't, put it into its owner's graveyard.\n" +
        "{T}: Add {B}.\n" +
        "{T}, Sacrifice a Swamp: Add {B}{B}{B}{B}."

    replacementEffect(EntersOnlyIfPaid(
        cost = Costs.pay.Sacrifice(GameObjectFilter.Land.withSubtype("Swamp")),
        paymentOptional = false
    ))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLACK)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.Land.withSubtype("Swamp")))
        effect = Effects.AddMana(Color.BLACK, 4)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "140"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/a/e/aee806ce-effa-4244-9659-43246e944d80.jpg?1783947158"
        ruling("2004-10-04", "The tap and sacrifice counts as tapping the land for mana.")
        ruling("2004-10-04", "You have to sacrifice a swamp before this card is put onto the battlefield. And you have to do this no matter how it is put onto the battlefield.")
    }
}
