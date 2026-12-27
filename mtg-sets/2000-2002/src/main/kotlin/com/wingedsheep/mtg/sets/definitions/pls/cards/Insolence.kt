package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Insolence = card("Insolence") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Whenever enchanted creature becomes tapped, this Aura deals 2 damage to that creature's controller."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.becomesTapped()
        effect = Effects.DealDamage(2, EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "63"
        artist = "Carl Critchlow"
        flavorText = "\"Sacrificing mortal dragons to satisfy your immortal hunger ends here.\"\n—Darigaaz, to Rith"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8009a37-f966-4a71-9a2a-469127758dc6.jpg?1783945616"
        ruling("2004-10-04", "The damaging ability triggers no matter how the creature becomes tapped.")
        ruling("2004-10-04", "It does not trigger immediately when cast targeting an already tapped creature.")
    }
}
