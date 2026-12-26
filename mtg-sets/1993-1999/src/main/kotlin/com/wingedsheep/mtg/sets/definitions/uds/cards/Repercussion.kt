package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Repercussion = card("Repercussion") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature is dealt damage, this enchantment deals that much damage to that creature's " +
        "controller."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).isDealtDamage()
        effect = Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "95"
        artist = "Michael Sutfin"
        flavorText = "Not all Keld's warriors are found on the battlefield."
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0f3c78e-16c0-4fbc-8ef4-fbf610f9d464.jpg?1783946065"
    }
}
