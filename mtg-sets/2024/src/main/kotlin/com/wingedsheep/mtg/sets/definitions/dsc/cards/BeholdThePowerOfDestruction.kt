package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val BeholdThePowerOfDestruction = card("Behold the Power of Destruction") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, destroy all nonland permanents target opponent controls."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        val opponent = target(Targets.Opponent)
        effect = Effects.DestroyAll(GameObjectFilter.NonlandPermanent.targetPlayerControls(opponent))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "328"
        artist = "Alix Branwyn"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c539d952-5c3d-4351-b682-db966348f862.jpg?1783909565"
    }
}
