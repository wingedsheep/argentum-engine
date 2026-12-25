package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BoneDevourer = card("Bone Devourer") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Dragon"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "Flying\n" +
        "This creature enters with a number of +1/+1 counters on it equal to the number of creatures that " +
        "died this turn.\n" +
        "When this creature dies, you draw X cards and you lose X life, where X is the number of +1/+1 " +
        "counters on it."

    keywords(Keyword.FLASH, Keyword.FLYING)

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.creaturesDiedThisTurn(Player.Each)))

    triggeredAbility {
        trigger = Triggers.self.dies()
        val count = DynamicAmounts.lastKnownSourceCounters(CounterType.PLUS_ONE_PLUS_ONE)
        effect = Effects.DrawCards(count) then Effects.LoseLife(count, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Diana Franco"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5acb9bd4-ed86-400e-9f5d-4c26351242f2.jpg?1783907177"
        ruling("2025-04-04", "If Bone Devourer has +1/+1 counters put on it, and then enough -1/-1 counters are put on it to cause its toughness to be 0, X is equal to the number of +1/+1 counters it had at the time those -1/-1 counters were put on it.")
    }
}
