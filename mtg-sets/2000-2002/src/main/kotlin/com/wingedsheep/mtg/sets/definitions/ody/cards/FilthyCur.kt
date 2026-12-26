package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FilthyCur = card("Filthy Cur") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Dog"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature is dealt damage, you lose that much life."

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage()
        effect = Effects.LoseLife(DynamicAmounts.triggerDamageAmount(), EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "136"
        artist = "Adam Rex"
        flavorText = "Some things even fleas won't bite."
        imageUri = "https://cards.scryfall.io/normal/front/6/3/634b2b46-b213-4eb0-81d8-0e9dd161b85f.jpg?1783945247"
    }
}
