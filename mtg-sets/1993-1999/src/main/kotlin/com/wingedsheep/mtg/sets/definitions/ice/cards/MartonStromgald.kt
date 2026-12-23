package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MartonStromgald = card("Márton Stromgald") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Knight"
    power = 1
    toughness = 1
    oracleText = "Whenever Márton Stromgald attacks, other attacking creatures get +1/+1 until end of turn for each " +
        "attacking creature other than Márton Stromgald.\n" +
        "Whenever Márton Stromgald blocks, other blocking creatures get +1/+1 until end of turn for each " +
        "blocking creature other than Márton Stromgald."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val others = GameObjectFilter.Creature.attacking()
        val amount = DynamicAmounts.battlefield(Player.Each, others, excludeSelf = true).count()
        effect = Effects.ForEachInGroup(
            GroupFilter(others, excludeSelf = true),
            Effects.ModifyStats(amount, amount, EffectTarget.IterationEntity)
        )
    }

    triggeredAbility {
        trigger = Triggers.self.blocks()
        val others = GameObjectFilter.Creature.blocking()
        val amount = DynamicAmounts.battlefield(Player.Each, others, excludeSelf = true).count()
        effect = Effects.ForEachInGroup(
            GroupFilter(others, excludeSelf = true),
            Effects.ModifyStats(amount, amount, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "199"
        artist = "Mark Poole"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/7880e815-53e7-43e0-befd-e368f00a75d8.jpg?1783947487"
    }
}
