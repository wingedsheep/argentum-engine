package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Dystopia = card("Dystopia") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep—Pay 1 life. (At the beginning of your upkeep, put an age counter on this " +
        "permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "At the beginning of each player's upkeep, that player sacrifices a green or white permanent of " +
        "their choice."

    keywords(Keyword.CUMULATIVE_UPKEEP)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.SourceInZone(Zone.BATTLEFIELD)
        effect = Effects.AddCounters(CounterType.AGE, 1, EffectTarget.Self) then
            Effects.PayOrSuffer(
                cost = Costs.pay.PayDynamicLife(DynamicAmounts.countersOnSelf(CounterType.AGE)),
                suffer = SacrificeSelfEffect
            )
        description = "Cumulative upkeep—Pay 1 life."
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.Sacrifice(
            filter = GameObjectFilter.Permanent.withColor(Color.GREEN) or
                GameObjectFilter.Permanent.withColor(Color.WHITE),
            target = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Ruth Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f8bb451-706d-44ff-bbad-9ddc6f9f786a.jpg?1783947188"
        ruling("2004-10-04", "The permanent is chosen and sacrificed during resolution.")
    }
}
