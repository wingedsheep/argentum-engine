package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MinionOfTeveshSzat = card("Minion of Tevesh Szat") {
    manaCost = "{4}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon Minion"
    power = 4
    toughness = 4
    oracleText = "At the beginning of your upkeep, this creature deals 2 damage to you unless you pay {B}{B}.\n" +
        "{T}: Target creature gets +3/-2 until end of turn."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{B}{B}"),
            suffer = Effects.DealDamage(2, EffectTarget.Controller)
        )
    }

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(3, -2, creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "151"
        artist = "Julie Baroh"
        flavorText = "\"A minion given over to Tevesh Szat is a stronger minion gained.\"\n—Lim-Dûl, the Necromancer"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ea9f3ab5-6a31-47db-b8bf-4c56a7ff19d1.jpg?1783947498"
    }
}
