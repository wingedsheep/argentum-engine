package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EntersOnlyIfPaid
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HeartOfYavimaya = card("Heart of Yavimaya") {
    colorIdentity = "G"
    typeLine = "Land"
    oracleText = "If this land would enter, sacrifice a Forest instead. If you do, put this land onto the " +
        "battlefield. If you don't, put it into its owner's graveyard.\n" +
        "{T}: Add {G}.\n" +
        "{T}: Target creature gets +1/+1 until end of turn."

    replacementEffect(EntersOnlyIfPaid(
        cost = Costs.pay.Sacrifice(GameObjectFilter.Land.withSubtype("Forest")),
        paymentOptional = false
    ))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.GREEN)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 1, creature, Duration.EndOfTurn)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "138"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/4/0/40c59cb9-559b-4716-9bd7-c818b3f46f1d.jpg?1783947158"
        ruling("2004-10-04", "You have to sacrifice a forest before this card is put onto the battlefield, and no matter how it is put onto the battlefield.")
    }
}
