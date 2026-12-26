package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ForgottenHarvest = card("Forgotten Harvest") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, you may exile a land card from your graveyard. If you do, put a " +
        "+1/+1 counter on target creature."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val creature = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val lands = gather(CardSource.FromZone(Zone.GRAVEYARD, filter = GameObjectFilter.Land))
            val chosen = chooseUpTo(1, from = lands, prompt = "You may exile a land card to put a +1/+1 counter on the creature")
            ifNotEmpty(chosen) {
                exile(chosen)
                run(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "114"
        artist = "DiTerlizzi"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9fefbace-03cb-43db-a221-0be2b8784357.jpg?1783945773"
    }
}
