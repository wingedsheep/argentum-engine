package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpatialBinding = card("Spatial Binding") {
    manaCost = "{U}{B}"
    colorIdentity = "UB"
    typeLine = "Enchantment"
    oracleText = "Pay 1 life: Until your next upkeep, target permanent can't phase out."

    activatedAbility {
        cost = Costs.PayLife(1)
        val t = target(TargetFilter.Permanent)
        effect = Effects.GrantKeyword(AbilityFlag.CANT_PHASE_OUT, t, Duration.UntilYourNextUpkeep)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "284"
        artist = "Dom!"
        flavorText = "Time is the one shackle you can't break.\n—Zhalfirin aphorism"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/176d625f-1410-4ad6-a279-9a184fac6507.jpg?1783947047"
        ruling("2012-07-01", "If used on an Aura and the permanent enchanted by that Aura phases out, the Aura will not phase out. It will stay on the battlefield and then immediately be put into the graveyard since the permanent it was enchanting is phased out.")
    }
}
