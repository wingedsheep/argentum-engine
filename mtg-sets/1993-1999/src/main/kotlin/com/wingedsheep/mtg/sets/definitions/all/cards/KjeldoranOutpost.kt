package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersOnlyIfPaid
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val KjeldoranOutpost = card("Kjeldoran Outpost") {
    colorIdentity = "W"
    typeLine = "Land"
    oracleText = "If this land would enter, sacrifice a Plains instead. If you do, put this land onto the " +
        "battlefield. If you don't, put it into its owner's graveyard.\n" +
        "{T}: Add {W}.\n" +
        "{1}{W}, {T}: Create a 1/1 white Soldier creature token."

    replacementEffect(EntersOnlyIfPaid(
        cost = Costs.pay.Sacrifice(GameObjectFilter.Land.withSubtype("Plains")),
        paymentOptional = false
    ))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.WHITE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}"), Costs.Tap)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, colors = setOf(Color.WHITE), creatureTypes = setOf("Soldier")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "139"
        artist = "Jeff A. Menges"
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e0769fc7-50b5-4b49-8aff-af04536288fb.jpg?1783947157"
        ruling("2004-10-04", "You have to sacrifice a plains before this card is put onto the battlefield. You have to do this no matter how it is put onto the battlefield.")
    }
}
