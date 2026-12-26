package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player

val TangleWire = card("Tangle Wire") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Fading 4 (This artifact enters with four fade counters on it. At the beginning of your upkeep, " +
        "remove a fade counter from it. If you can't, sacrifice it.)\n" +
        "At the beginning of each player's upkeep, that player taps an untapped artifact, creature, or " +
        "land they control for each fade counter on this artifact."

    keywordAbility(KeywordAbility.fading(4))

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        // The upkeep player performs the taps, which matters for abilities that trigger on tapping.
        effect = Effects.ForEachPlayer(Player.TriggeringPlayer, Effects.Pipeline {
            val eligible = GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land
            val chosen = chooseExactly(
                DynamicAmounts.countersOnSelf(CounterType.FADE),
                from = gather(eligible.untapped(), Player.You),
                prompt = "Choose an untapped artifact, creature, or land you control for each fade counter",
                useTargetingUI = true
            )
            run(Effects.TapCollection(chosen))
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "139"
        artist = "Glen Angus"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad62f313-8a8a-4ffa-ada2-b12b76288729.jpg?1783945806"
    }
}
