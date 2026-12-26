package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionDirection
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ImpulsiveManeuvers = card("Impulsive Maneuvers") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature attacks, flip a coin. If you win the flip, the next time that creature would " +
        "deal combat damage this turn, it deals double that damage instead. If you lose the flip, the next " +
        "time that creature would deal combat damage this turn, prevent that damage."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).attacks()
        effect = Effects.FlipCoin(
            wonEffect = Effects.DoubleNextDamageFrom(EffectTarget.TriggeringEntity, DamageType.Combat),
            lostEffect = Effects.PreventDamage(
                target = EffectTarget.TriggeringEntity,
                direction = PreventionDirection.FromTarget,
                combatOnly = true,
                nextInstanceOnly = true
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "197"
        artist = "Dave Dorman"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9b404c0-9ce1-4491-82fd-6dba7e6895cd.jpg?1783945228"
        ruling("2004-10-04", "You flip a coin for each creature that attacks, not once per attack.")
    }
}
