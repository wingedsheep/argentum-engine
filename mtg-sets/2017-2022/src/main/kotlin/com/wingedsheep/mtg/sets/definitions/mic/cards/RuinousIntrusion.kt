package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RuinousIntrusion = card("Ruinous Intrusion") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Exile target artifact or enchantment. Put X +1/+1 counters on target creature you control, where " +
        "X is the mana value of the permanent exiled this way."

    spell {
        val permanent = target(TargetFilter.ArtifactOrEnchantment)
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.Pipeline {
            val manaValue = storeNumber(DynamicAmounts.manaValueOf(permanent))
            val exiled = moveTracked(storeEntity(permanent), CardDestination.ToZone(Zone.EXILE))
            ifNotEmpty(exiled) {
                run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, manaValue.amount, creature))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Johann Bodin"
        flavorText = "The gourd carving was supposed to take place *after* the feast."
        imageUri = "https://cards.scryfall.io/normal/front/8/4/842bbf88-f579-4f98-a08f-17ae60a6784b.jpg?1783925373"
        ruling("2021-09-24", "Use the permanent's characteristics as it last existed on the battlefield to determine the value of X.")
    }
}
