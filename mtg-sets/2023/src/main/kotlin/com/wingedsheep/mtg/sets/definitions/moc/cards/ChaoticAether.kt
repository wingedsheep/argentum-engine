package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ChaoticAether = card("Chaotic Aether") {
    colorIdentity = ""
    typeLine = "Phenomenon"
    oracleText = "When you encounter Chaotic Aether, each blank roll of the planar die is a {CHAOS} roll until a player planeswalks away from a plane. (Then planeswalk away from this phenomenon.)"

    triggeredAbility {
        trigger = VariantTriggers.encounter()
        effect = VariantEffects.blanksAreChaos()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "141"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e6632cd1-aa23-46d0-8e72-0850de4873e1.jpg?1783917226"
        ruling("2012-06-01", "While Chaotic Aether's effect applies, rolling any blank face of the planar die will cause chaos abilities to trigger.")
        ruling("2012-06-01", "Planeswalking away from a phenomenon (as you do when resolving Chaotic Aether's ability) doesn't cause Chaotic Aether's effect to expire.")
    }
}
