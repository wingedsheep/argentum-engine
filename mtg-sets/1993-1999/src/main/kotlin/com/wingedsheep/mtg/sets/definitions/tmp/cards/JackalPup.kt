package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JackalPup = card("Jackal Pup") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Jackal"
    power = 2
    toughness = 1
    oracleText = "Whenever this creature is dealt damage, it deals that much damage to you."

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage()
        effect = Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "183"
        artist = "Susan Van Camp"
        flavorText = "The first morning after acquiring her familiar, the wizard awoke with fleabites and mange."
        imageUri = "https://cards.scryfall.io/normal/front/3/7/3707ab74-9aec-4d30-86e0-ffa5f72d5b4f.jpg?1783946629"
    }
}
