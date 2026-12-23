package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SnowFortress = card("Snow Fortress") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Wall"
    power = 0
    toughness = 4
    oracleText = "Defender (This creature can't attack.)\n" +
        "{1}: This creature gets +1/+0 until end of turn.\n" +
        "{1}: This creature gets +0/+1 until end of turn.\n" +
        "{3}: This creature deals 1 damage to target creature without flying that's attacking you."

    keywords(Keyword.DEFENDER)

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.ModifyStats(0, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{3}")
        val creature = target(TargetFilter(
            GameObjectFilter.Creature.attackingPlayer(EffectTarget.Controller).withoutKeyword(Keyword.FLYING)
        ))
        effect = Effects.DealDamage(1, creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "337"
        artist = "Jeff A. Menges"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c480e07-fb26-4760-865f-47985f7447bb.jpg?1783947456"
    }
}
