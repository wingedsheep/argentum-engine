package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LoamcrafterFaun = card("Loamcrafter Faun") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Satyr Druid"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, you may discard one or more land cards. When you do, return up to that " +
        "many target nonland permanent cards from your graveyard to your hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            run(Patterns.Hand.discardAnyNumber(filter = GameObjectFilter.Land, prompt = "Choose land cards to discard"))
            val discarded = Patterns.Hand.discarded
            ifNotEmpty(discarded) {
                run(Effects.ReflexiveTrigger(action = Effects.Nothing, optional = false) {
                    targets(
                        TargetFilter(GameObjectFilter.NonlandPermanent.ownedByYou(), zone = Zone.GRAVEYARD),
                        optional = true, dynamicMaxCount = discarded.count
                    )
                    effect = Effects.ForEachTarget(Effects.ReturnToHandFromGraveyard(EffectTarget.ContextTarget(0)))
                })
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Mark Zug"
        flavorText = "\"Give me just a moment. I need to grow us a new bridge.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac96f5b6-72bc-4cd5-8886-1edf2aba15d5.jpg?1783914984"
        ruling("2023-09-01", "You don't choose targets for Loamcrafter Faun's ability at the time it triggers. Rather, a second \"reflexive\" ability triggers when you discard one or more land cards this way. You choose targets for that ability as it goes on the stack. Each player may respond to this triggered ability as normal.")
    }
}
