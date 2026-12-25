package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RainOfFilth = card("Rain of Filth") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Until end of turn, lands you control gain \"Sacrifice this land: Add {B}.\""

    spell {
        effect = Effects.GrantActivatedAbilityToGroup(
            ability = grantedActivatedAbility {
                cost = Costs.SacrificeSelf
                effect = Effects.AddMana(Color.BLACK)
                manaAbility = true
                timing = TimingRule.ManaAbility
            },
            filter = GroupFilter(GameObjectFilter.Land.youControl())
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "151"
        artist = "Stephen Daniele"
        flavorText = "\"When I say it rained, it was not small drops, but a thick, greasy drool pouring from the heavens.\"\n—Urza, journal"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1cf07d5a-6618-48e2-a9f0-669b75bb6e85.jpg?1783946340"
        ruling("2004-10-04", "The granted ability can be used while the land is tapped.")
        ruling("2004-10-04", "Only grants the ability to lands you control when this ability resolves.")
    }
}
