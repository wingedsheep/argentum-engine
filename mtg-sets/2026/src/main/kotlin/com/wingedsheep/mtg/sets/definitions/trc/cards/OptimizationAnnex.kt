package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyCounterPlacement
import com.wingedsheep.sdk.scripting.events.Recipient

val OptimizationAnnex = card("Optimization Annex") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Borg"
    power = 1
    toughness = 3
    oracleText = "If one or more charge counters would be put on an artifact you control, that many plus one charge " +
        "counters are put on it instead."

    replacementEffect(
        ModifyCounterPlacement(
            modifier = 1,
            appliesTo = EventPattern.CounterPlacementEvent(
                counterType = CounterType.CHARGE,
                recipient = Recipient.Object(GameObjectFilter.Artifact.youControl())
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Filipe Pagliuso"
        flavorText = "The Borg had no notion of \"quaint,\" but the simplicity of Federation technology was reassuring."
        imageUri = "https://cards.scryfall.io/normal/front/6/8/68024cc0-7728-470f-86d3-3440724717f3.jpg?1793020929"
        ruling("2026-10-07", "If two or more effects attempt to modify how many counters would be put onto a permanent you control, you choose the order to apply those effects, no matter who controls the sources of those effects.")
        ruling("2026-10-07", "If an artifact you control would enter with a number of charge counters on it, it enters with that many charge counters plus one instead.")
        ruling("2026-10-07", "If you control two Optimization Annexes, the number of charge counters put on an artifact you control is increased by two. If you control three Optimization Annexes, the number is increased by three, and so on.")
    }
}
