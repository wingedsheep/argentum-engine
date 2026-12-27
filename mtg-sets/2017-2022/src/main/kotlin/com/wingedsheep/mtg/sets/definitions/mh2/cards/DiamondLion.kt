package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DiamondLion = card("Diamond Lion") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Cat"
    power = 2
    toughness = 2
    oracleText = "{T}, Discard your hand, Sacrifice this creature: Add three mana of any one color. Activate only as an instant."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.DiscardHand, Costs.SacrificeSelf)
        manaAbility = true
        requiresPriority = true
        effect = Effects.AddAnyColorMana(3)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "225"
        artist = "Howard Lyon"
        flavorText = "\"The merchant asked for riches no one had ever dreamed of. The djinn, smiling, granted his wish.\"\n—Afari, *Tales*"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/317a8ed5-1ec2-4a5d-a606-8c6ba781c8a3.jpg?1783926805"
        ruling("2021-06-18", "You can't cast an instant (or activate an ability as an instant) while casting a spell. Therefore, much like Lion's Eye Diamond, you can't activate the ability intending to use the mana to cast a spell from your hand.")
        ruling("2021-06-18", "Even though you can only activate this as an instant, it is still a mana ability. It doesn't use the stack and cannot be responded to.")
    }
}
