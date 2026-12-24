package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction

val QuinjetTechnician = card("Quinjet Technician") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Artificer"
    power = 2
    toughness = 1
    oracleText = "{T}: Add {R}.\n" +
        "{T}: Add {R}{R}. Spend this mana only to activate power-up abilities."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.RED)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.RED, 2, restriction = ManaRestriction.PowerUpOnly)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "703"
        artist = "Vlad Petruchik"
        flavorText = "\"We're powered up here, folks. And I added a few toys I think you're really going to like.\"\n—Fabian Stankiewicz"
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a65b9024-fcca-497d-afb9-5ce9466d796f.jpg?1783903046"
    }
}
