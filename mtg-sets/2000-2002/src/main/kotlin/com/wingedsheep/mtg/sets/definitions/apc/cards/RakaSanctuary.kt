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

val RakaSanctuary = card("Raka Sanctuary") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, if you control a white or blue permanent, this enchantment deals " +
        "1 damage to target creature. If you control a white permanent and a blue permanent, this " +
        "enchantment deals 3 damage instead."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val first = Conditions.YouControl(GameObjectFilter.Permanent.withColor(Color.WHITE))
        val second = Conditions.YouControl(GameObjectFilter.Permanent.withColor(Color.BLUE))
        interveningIf = Conditions.Any(first, second)
        val t = target(TargetFilter.Creature)
        effect = Effects.If(Conditions.All(first, second),
            Effects.DealDamage(3, t),
            Effects.DealDamage(1, t)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "67"
        artist = "David Martin"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62cab0be-589c-42a0-a297-1faaec46c73f.jpg?1783945343"
        ruling("2004-10-04", "It can deal 1 or 3 damage, but never 4.")
    }
}
