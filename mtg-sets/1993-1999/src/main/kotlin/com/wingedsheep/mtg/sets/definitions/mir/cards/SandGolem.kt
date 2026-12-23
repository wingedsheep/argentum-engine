package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ZoneChangeCause
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SandGolem = card("Sand Golem") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 3
    toughness = 3
    oracleText = "When a spell or ability an opponent controls causes you to discard this card, return this card " +
        "from your graveyard to the battlefield with a +1/+1 counter on it at the beginning of the next " +
        "end step."

    triggeredAbility {
        trigger = Triggers.self.isDiscarded(cause = ZoneChangeCause.DiscardedByOpponentEffect)
        effect = Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Effects.Move(
                EffectTarget.Self,
                Zone.BATTLEFIELD,
                fromZone = Zone.GRAVEYARD,
                addCounterType = CounterType.PLUS_ONE_PLUS_ONE
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "318"
        artist = "John Matson"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84e4a955-ce9a-4386-b6ac-c00fd25de882.jpg?1783947039"
    }
}
