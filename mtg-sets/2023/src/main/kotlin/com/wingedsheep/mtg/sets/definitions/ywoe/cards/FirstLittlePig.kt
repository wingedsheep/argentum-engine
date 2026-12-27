package com.wingedsheep.mtg.sets.definitions.ywoe.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FirstLittlePig = card("First Little Pig") {
    manaCost = "{1}{G/W}"
    colorIdentity = "GW"
    typeLine = "Creature — Boar"
    power = 2
    toughness = 2
    oracleText = "{1}{G/W}: Exile target artifact or enchantment. Activate only once."

    activatedAbility {
        cost = Costs.Mana("{1}{G/W}")
        restrictions = listOf(ActivationRestriction.Once)
        val t = target(TargetFilter.ArtifactOrEnchantment)
        effect = Effects.Exile(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "18"
        artist = "Josiah \"Jo\" Cameron"
        imageUri = "https://cards.scryfall.io/normal/front/e/d/edefa124-d1ad-42ae-b173-4802a09e0aec.jpg?1783914729"
    }
}
