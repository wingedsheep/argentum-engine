package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SawbackManticore = card("Sawback Manticore") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Manticore"
    power = 2
    toughness = 4
    oracleText = "{4}: This creature gains flying until end of turn.\n" +
        "{1}: This creature deals 2 damage to target attacking or blocking creature. Activate only if this " +
        "creature is attacking or blocking and only once each turn."

    activatedAbility {
        cost = Costs.Mana("{4}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{1}")
        val t = target(TargetFilter.AttackingOrBlockingCreature)
        effect = Effects.DealDamage(2, t)
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(Conditions.SourceMatches(GameObjectFilter.Any.attackingOrBlocking())),
            ActivationRestriction.OncePerTurn
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "281"
        artist = "Martin McKenna"
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c24e74e9-ce88-48af-a113-b4fe76f963d4.jpg?1783947048"
    }
}
