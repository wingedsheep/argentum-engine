package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Shrine of Limitless Power
 * {3}
 * Artifact
 * At the beginning of your upkeep and whenever you cast a black spell, put a charge counter on this
 * artifact.
 * {4}, {T}, Sacrifice this artifact: Target player discards a card for each charge counter on this
 * artifact.
 */
val ShrineOfLimitlessPower = card("Shrine of Limitless Power") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep and whenever you cast a black spell, put a charge counter on this artifact.\n" +
        "{4}, {T}, Sacrifice this artifact: Target player discards a card for each charge counter on this artifact."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.BLACK))
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap, Costs.SacrificeSelf)
        val player = target(Targets.Player)
        // The sacrifice cost moves the Shrine first; the self counter count reads its last-known
        // counters, as Shrine of Burning Rage's damage does.
        effect = Effects.Discard(DynamicAmounts.countersOnSelf(CounterType.CHARGE), player)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "154"
        artist = "Min Yum"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61873223-f378-4478-9cf3-f1326eb76834.jpg?1783941292"
        ruling("2011-06-01", "Unlike most abilities that force a player to discard cards, this ability may be activated whenever you could cast an instant, including during your opponent’s draw step after they have drawn a card.")
    }
}
