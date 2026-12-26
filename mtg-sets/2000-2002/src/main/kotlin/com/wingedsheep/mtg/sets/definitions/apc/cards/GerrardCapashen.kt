package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GerrardCapashen = card("Gerrard Capashen") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Soldier"
    power = 3
    toughness = 4
    oracleText = "At the beginning of your upkeep, you gain 1 life for each card in target opponent's hand.\n" +
        "{3}{W}: Tap target creature. Activate only if Gerrard Capashen is attacking."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val t = target(Targets.Opponent)
        effect = Effects.GainLife(DynamicAmounts.count(t.asPlayer, Zone.HAND))
    }

    activatedAbility {
        cost = Costs.Mana("{3}{W}")
        val t = target(TargetFilter.Creature)
        effect = Effects.Tap(t)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.SourceIsAttacking))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Brom"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/ccca800f-e850-4bec-95d0-70280b51b7a7.jpg?1783945356"
    }
}
