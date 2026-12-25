package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SyrixCarrierOfTheFlame = card("Syrix, Carrier of the Flame") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Phoenix"
    power = 3
    toughness = 3
    oracleText = "Flying, haste\n" +
        "At the beginning of each end step, if a creature card left your graveyard this turn, target " +
        "Phoenix you control deals damage equal to its power to any target.\n" +
        "Whenever another Phoenix you control dies, you may cast this card from your graveyard."

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.creatureCardsLeftGraveyardThisTurn(),
            ComparisonOperator.GTE, 1
        )
        val phoenix = target(TargetFilter(GameObjectFilter.Creature.youControl().withSubtype("Phoenix")))
        val victim = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.powerOf(phoenix), victim, damageSource = phoenix)
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl().withSubtype("Phoenix")).dies()
        triggerZone = Zone.GRAVEYARD
        effect = Effects.Pipeline {
            val syrix = gather(CardSource.Entity(EffectTarget.Self))
            run(Effects.CastFromCollection(syrix))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80"
        artist = "Brian Valeza"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/492d484b-9af6-4055-9893-627b56c69544.jpg?1783923345"
        ruling("2022-04-29", "The damage dealt by the target Phoenix as Syrix's first triggered ability resolves is equal to its own power, not the power of the creature card that left the graveyard this turn.")
        ruling("2022-04-29", "You must pay all costs for Syrix when you cast it using its last ability and you must cast it as the ability resolves. You may not wait and cast it later in the turn (unless of course the ability triggers and resolves again).")
        ruling("2022-04-29", "If Syrix dies at the same time as another Phoenix, its last ability won't trigger. It must be in the graveyard already at the time that the other Phoenix dies.")
    }
}
