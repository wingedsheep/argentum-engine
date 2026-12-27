package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val RiptideIsland = card("Riptide Island") {
    colorIdentity = ""
    typeLine = "Plane — Dominaria"
    oracleText = "When you planeswalk to Riptide Island and at the beginning of your upkeep, create two 1/1 colorless Sliver creature tokens.\nWhenever chaos ensues, Slivers you control gain haste and get +X/+X until end of turn, where X is the number of Slivers you control."

    triggeredAbility {
        trigger = VariantTriggers.planeswalkTo()
        effect = Effects.CreateToken(
            1, 1, creatureTypes = setOf("Sliver"), count = 2,
            imageUri = "https://cards.scryfall.io/normal/front/5/8/586c179a-feda-475d-9e32-01b58e22c846.jpg?1783916655"
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.CreateToken(
            1, 1, creatureTypes = setOf("Sliver"), count = 2,
            imageUri = "https://cards.scryfall.io/normal/front/5/8/586c179a-feda-475d-9e32-01b58e22c846.jpg?1783916655"
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        val slivers = GameObjectFilter.Permanent.withSubtype("Sliver").youControl()
        val count = DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, slivers)
        effect = Patterns.Group.pumpAndGrantToAll(count, count, Keyword.HASTE, GroupFilter(slivers))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "64"
        artist = "Jesper Ejsing"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/618dbae8-7e3f-47ba-8f02-292047e86a05.jpg?1783917264"
        ruling("2023-04-14", "Count the number of Slivers you control as the chaos ability resolves to determine the value of X.")
    }
}
