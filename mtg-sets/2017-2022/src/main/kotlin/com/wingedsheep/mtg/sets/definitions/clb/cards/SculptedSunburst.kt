package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val SculptedSunburst = card("Sculpted Sunburst") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Choose a creature you control, then each opponent chooses a creature they control with equal or " +
        "lesser power. If you chose a creature this way, exile each creature not chosen by any player this " +
        "way."

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature)
            val first = chooseExactly(1, creatures, filter = GameObjectFilter.Creature.youControl(), useTargetingUI = true)
            ifThen(Conditions.CompareAmounts(first.count, ComparisonOperator.GTE, DynamicAmounts.fixed(1))) {
                val others = collectFrom(Player.EachOpponent) { chooseExactly(1, gather(GameObjectFilter.Creature.youControl().powerAtMostDynamic(DynamicAmounts.powerOf(first.asTarget))), useTargetingUI = true) }
                move(exclude(exclude(creatures, first), others), CardDestination.ToZone(Zone.EXILE))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Evyn Fong"
        flavorText = "A searing light that spares only the chosen."
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d16d8fe-a770-4bbd-bf20-447c0165de5a.jpg?1783922803"
        ruling("2022-06-10", "Sculpted Sunburst doesn't target any of the chosen creatures. All of the choices are made as Sculpted Sunburst resolves.")
        ruling("2022-06-10", "If you do not choose a creature, most likely because you don't control any, no creatures will be exiled.")
    }
}
