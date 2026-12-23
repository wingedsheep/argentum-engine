package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BattleCry = card("Battle Cry") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Untap all white creatures you control.\n" +
        "Whenever a creature blocks this turn, it gets +0/+1 until end of turn."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl().withColor(Color.WHITE)),
            Effects.Untap(EffectTarget.IterationEntity)
        ) then Effects.CreateDelayedTrigger(
            trigger = Triggers.a(GameObjectFilter.Creature).blocks(),
            effect = Effects.ModifyStats(0, 1, EffectTarget.TriggeringEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "5"
        artist = "Douglas Shuler"
        flavorText = "\"In the thick of battle, you must keep your wits about you. Yelling a lot helps, too.\"\n—General Jarkeld, the Arctic Fox"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c558a8c4-035c-464e-9ff8-c188c1bb619e.jpg?1783947530"
    }
}
