package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MedicineBag = card("Medicine Bag") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{1}, {T}, Discard a card: Regenerate target creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.Discard())
        val t = target(TargetFilter.Creature)
        effect = Effects.Regenerate(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "133"
        artist = "DiTerlizzi"
        flavorText = "\"My medicine bag and I have treated countless wounds and illnesses. But never have I seen so many made so sick for so long. We will *never* eat Squee's cooking again.\"\n—Orim, journal"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/399c06d5-af2a-47a1-9239-ff14224a026b.jpg?1783946500"
    }
}
