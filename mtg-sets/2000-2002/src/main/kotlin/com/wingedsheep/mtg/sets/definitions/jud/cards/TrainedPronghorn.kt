package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TrainedPronghorn = card("Trained Pronghorn") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Antelope"
    power = 1
    toughness = 1
    oracleText = "Discard a card: Prevent all damage that would be dealt to this creature this turn."

    activatedAbility {
        cost = Costs.Discard()
        effect = Effects.PreventDamage(target = EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30"
        artist = "John Matson"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/720ec745-226c-4211-974f-e04a4f9e1902.jpg"
    }
}
