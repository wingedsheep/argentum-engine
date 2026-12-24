package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val GallifreyStands = card("Gallifrey Stands") {
    manaCost = "{4}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Enchantment"
    oracleText = "When Gallifrey Stands enters, return all Doctor cards from your graveyard to your hand.\n" +
        "At the beginning of your upkeep, you may put a Doctor creature card from your hand onto the " +
        "battlefield. Then if you control thirteen or more Doctors, you win the game."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val doctors = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Any.withSubtype("Doctor"))
            toHand(doctors)
        }
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Patterns.Hand.putFromHand(filter = GameObjectFilter.Creature.withSubtype("Doctor")) then
            Effects.If(Conditions.CompareAmounts(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Doctor")).count(), ComparisonOperator.GTE, 13), Effects.WinGame())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "132"
        artist = "Alexander Gering"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dd1f865e-759e-4303-81b5-74a558d270ec.jpg?1783914633"
    }
}
