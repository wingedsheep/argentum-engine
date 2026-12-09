package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Fire-Lit Thicket
 * Land
 * {T}: Add {C}.
 * {R/G}, {T}: Add {R}{R}, {R}{G}, or {G}{G}.
 */
val FireLitThicket = card("Fire-Lit Thicket") {
    manaCost = ""
    colorIdentity = "RG"
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n{R/G}, {T}: Add {R}{R}, {R}{G}, or {G}{G}."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R/G}"), Costs.Tap)
        effect = Effects.AddMana(Color.RED, 2)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R/G}"), Costs.Tap)
        effect = Effects.AddMana(Color.RED) then Effects.AddMana(Color.GREEN)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R/G}"), Costs.Tap)
        effect = Effects.AddMana(Color.GREEN, 2)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "271"
        artist = "Ralph Horsley"
        flavorText = "Occupancy of the den changes from night to night as boggart gangs fight for control of a place they aren't willing to simply eat."
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0ab9d6ad-f819-4a1e-b4ff-8dc00791f0fd.jpg"
    }
}
