package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UndiscoveredParadise = card("Undiscovered Paradise") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}: Add one mana of any color. During your next untap step, as you untap your permanents, return " +
        "this land to its owner's hand."

    activatedAbility {
        cost = Costs.Tap
        manaAbility = true
        timing = TimingRule.ManaAbility
        effect = Effects.AddAnyColorMana() then
            Effects.ReturnToHand(EffectTarget.Self, duringNextUntapOf = EffectTarget.Controller)
        description = "{T}: Add one mana of any color. During your next untap step, " +
            "as you untap your permanents, return this land to its owner's hand."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "167"
        artist = "David O'Connor"
        flavorText = "Jolrael's choice of homes was far better than her choice of allies."
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f6e8830-5e62-4945-8b73-60f0628d38e7.jpg?1783946969"
        ruling("2004-10-04", "It will return even if some effect prevents you from untapping it. The ability is not replacing the untapping of the land in any way.")
        ruling("2004-10-04", "Only returns to owner’s hand if it is still on the battlefield at the beginning of its controller’s next untap.")
    }
}
