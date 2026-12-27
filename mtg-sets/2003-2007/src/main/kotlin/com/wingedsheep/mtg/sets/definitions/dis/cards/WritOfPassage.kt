package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.forecast
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val WritOfPassage = card("Writ of Passage") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Whenever enchanted creature attacks, if its power is 2 or less, it can't be blocked this turn.\n" +
        "Forecast — {1}{U}, Reveal this card from your hand: Target creature with power 2 or less can't be " +
        "blocked this turn. (Activate only during your upkeep and only once each turn.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    // "It" is the attacker, so the ability still works if the Aura leaves before it resolves.
    triggeredAbility {
        trigger = Triggers.attached.attacks()
        interveningIf = Conditions.EntityMatches(
            EffectTarget.TriggeringEntity,
            GameObjectFilter.Any.powerAtMost(2)
        )
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.TriggeringEntity)
    }

    forecast("{1}{U}") {
        val creature = target(TargetFilter.Creature.powerAtMost(2))
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "37"
        artist = "Luca Zontini"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/abd58eee-1108-49be-9ae7-da179fb081c2.jpg?1783943433"
    }
}
