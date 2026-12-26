package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ChamberOfManipulation = card("Chamber of Manipulation") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land has \"{T}, Discard a card: Gain control of target creature until end of turn.\""

    auraTarget = TargetObject(filter = TargetFilter.Land)

    staticAbility {
        ability = GrantActivatedAbility(grantedActivatedAbility {
            cost = Costs.Composite(Costs.Tap, Costs.DiscardCard)
            val t = target(TargetFilter.Creature)
            effect = Effects.GainControl(t, Duration.EndOfTurn)
        })
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "76"
        artist = "Wayne England"
        flavorText = "Politics is just a subtle form of mind control—and cephalids are master politicians."
        imageUri = "https://cards.scryfall.io/normal/front/5/0/50496069-0f55-4dfe-8b1e-7fc4f649f2f1.jpg?1783945263"
        ruling("2004-10-04", "Remember that the creature does not gain Haste, so you can’t attack with that creature or use any ability with {T} in the activation cost during the turn you take control of it.")
        ruling("2004-10-04", "The creature does not untap if it is tapped.")
    }
}
