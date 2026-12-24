package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SanctumOfEternity = card("Sanctum of Eternity") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{2}, {T}: Return target commander you own from the battlefield to your hand. Activate only during " +
        "your turn."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val t = target(TargetFilter(GameObjectFilter.Permanent.commander().ownedByYou()))
        effect = Effects.ReturnToHand(t)
        restrictions = listOf(ActivationRestriction.OnlyDuringYourTurn)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Daniel Ljunggren"
        flavorText = "Come and rest here, beyond the constraints of space and time."
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a680cc6d-9c31-4f5d-808f-dace92bf4346.jpg?1783932791"
        ruling("2019-08-23", "The “commander tax” increases based on how many times a commander was cast from the command zone. Casting a commander from your hand doesn’t require that additional cost, and it doesn’t increase what the cost will be the next time you cast that commander from the command zone.")
        ruling("2019-08-23", "If your commander isn’t on the battlefield (or if you’re not playing the Commander variant), Sanctum of Eternity’s second ability does nothing.")
    }
}
