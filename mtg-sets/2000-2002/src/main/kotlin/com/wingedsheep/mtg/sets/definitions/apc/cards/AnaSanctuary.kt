package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AnaSanctuary = card("Ana Sanctuary") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, if you control a blue or black permanent, target creature gets " +
        "+1/+1 until end of turn. If you control a blue permanent and a black permanent, that creature " +
        "gets +5/+5 until end of turn instead."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val first = Conditions.YouControl(GameObjectFilter.Permanent.withColor(Color.BLUE))
        val second = Conditions.YouControl(GameObjectFilter.Permanent.withColor(Color.BLACK))
        interveningIf = Conditions.Any(first, second)
        val t = target(TargetFilter.Creature)
        effect = Effects.If(Conditions.All(first, second),
            Effects.ModifyStats(5, 5, t),
            Effects.ModifyStats(1, 1, t)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "74"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d1599bb-4f43-4ab3-985a-8be5219f2195.jpg?1783945342"
        ruling("2004-10-04", "The creature either gets +1/+1 or +5/+5, never +6/+6.")
    }
}
