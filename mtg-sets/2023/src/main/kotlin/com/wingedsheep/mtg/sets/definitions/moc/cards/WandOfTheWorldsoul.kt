package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule

val WandOfTheWorldsoul = card("Wand of the Worldsoul") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Artifact"
    oracleText = "This artifact enters tapped.\n" +
        "{T}: Add {W}.\n" +
        "{T}: The next spell you cast this turn has convoke."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.WHITE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.GrantNextSpellKeyword(Keyword.CONVOKE)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Alessandra Pisano"
        flavorText = "\"May Mat'Selesnya bind our hearts as one.\"\n—Selesnya prayer"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3ef9fb7d-1fd5-4dce-afda-6743dec3bbc1.jpg?1783917288"
        ruling("2023-04-14", "If the next spell you cast after Wand of the Worldsoul's ability resolves already has convoke, giving it convoke again doesn't have any real benefit. Tapping a creature you control will still pay for only {1} or one mana of that creature's color.")
        ruling("2024-01-12", "Because convoke isn't an alternative cost, it can be used in conjunction with alternative costs.")
        ruling("2024-01-12", "If a creature you control has a mana ability with {T} in the cost, activating that ability while casting a spell with convoke will result in the creature being tapped before you pay the spell's costs. You won't be able to tap it again for convoke. Similarly, if you sacrifice a creature to activate a mana ability while casting a spell with convoke, that creature won't be on the battlefield when you pay the spell's costs, so you won't be able to tap it for convoke.")
        ruling("2024-01-12", "You can tap any untapped creature you control to convoke a spell, even one you haven't controlled continuously since the beginning of your most recent turn.")
        ruling("2024-01-12", "Tapping a multicolored creature using convoke will pay for {1} or one mana of your choice of any of that creature's colors.")
        ruling("2024-01-12", "When calculating a spell's total cost, include any alternative costs, additional costs, or anything else that increases or reduces the cost to cast the spell. Convoke applies after the total cost is calculated. Convoke doesn't change a spell's mana cost or mana value.")
        ruling("2024-01-12", "Tapping an untapped creature that's attacking or blocking to convoke a spell won't cause that creature to stop attacking or blocking.")
    }
}
