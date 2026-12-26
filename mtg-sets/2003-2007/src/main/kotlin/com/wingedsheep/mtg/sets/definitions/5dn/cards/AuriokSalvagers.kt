package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AuriokSalvagers = card("Auriok Salvagers") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 4
    oracleText = "{1}{W}: Return target artifact card with mana value 1 or less from your graveyard to your hand."

    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        val artifact = target(TargetFilter.ArtifactInYourGraveyard.manaValueAtMost(1))
        effect = Effects.ReturnToHand(artifact)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "4"
        artist = "Randy Gallegos"
        flavorText = "\"Memnarch or the vedalken salvage most of the large machines, leaving us only scraps. Scraps are enough.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/9/09c9cd1b-9260-4f98-ac7a-25bb5ae3e06d.jpg?1783944411"
        ruling("2020-08-07", "If a card in a player's graveyard has {X} in its mana cost, X is considered to be 0.")
    }
}
