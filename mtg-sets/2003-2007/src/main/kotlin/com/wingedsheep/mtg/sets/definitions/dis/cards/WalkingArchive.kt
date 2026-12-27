package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WalkingArchive = card("Walking Archive") {
    manaCost = "{3}"
    colorIdentity = "WU"
    typeLine = "Artifact Creature — Golem"
    power = 1
    toughness = 1
    oracleText = "Defender (This creature can't attack.)\n" +
        "This creature enters with a +1/+1 counter on it.\n" +
        "At the beginning of each player's upkeep, that player draws a card for each +1/+1 counter on this creature.\n" +
        "{2}{W}{U}: Put a +1/+1 counter on this creature."

    keywords(Keyword.DEFENDER)

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, count = 1, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.DrawCards(
            DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE),
            EffectTarget.PlayerRef(Player.TriggeringPlayer)
        )
    }

    activatedAbility {
        cost = Costs.Mana("{2}{W}{U}")
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "169"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c390e074-bd30-4564-a39a-176af7df79f4.jpg?1783943379"
    }
}
