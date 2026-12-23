package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GangrenousZombies = card("Gangrenous Zombies") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 2
    toughness = 2
    oracleText = "{T}, Sacrifice this creature: This creature deals 1 damage to each creature and each player. If " +
        "you control a snow Swamp, this creature deals 2 damage to each creature and each player instead."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        val snowSwamp = GameObjectFilter.Land.snow().withSubtype(Subtype.SWAMP)
        effect = Effects.Pipeline {
            val damage = storeNumber(DynamicAmounts.conditional(
                Conditions.YouControl(snowSwamp),
                DynamicAmounts.fixed(2),
                DynamicAmounts.fixed(1)
            ))
            run(Effects.ForEachInGroup(
                GroupFilter.AllCreatures, Effects.DealDamage(damage.amount, EffectTarget.IterationEntity)
            ))
            run(Effects.ForEachPlayer(
                Player.Each, listOf(Effects.DealDamage(damage.amount, EffectTarget.Controller))
            ))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "127"
        artist = "Brian Snõddy"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08be4d83-99be-4360-90f1-104dee1c3c2f.jpg?1783947502"
        ruling("2004-10-04", "Whether it does 1 or 2 damage is checked on resolution.")
    }
}
