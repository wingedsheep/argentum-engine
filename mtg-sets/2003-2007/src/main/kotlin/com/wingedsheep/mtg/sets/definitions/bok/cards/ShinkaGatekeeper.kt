package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShinkaGatekeeper = card("Shinka Gatekeeper") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ogre Warrior"
    power = 3
    toughness = 2
    oracleText = "Whenever this creature is dealt damage, it deals that much damage to you."

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage()
        effect = Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "117"
        artist = "Pete Venters"
        flavorText = "\"Understanding is not a virtue of the ogre. Do not seek to reason your way into Shinka Keep.\"\n—Kiku, Night's Flower"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8fdaf49b-9524-4824-807e-c40fcb381742.jpg?1783944187"
    }
}
