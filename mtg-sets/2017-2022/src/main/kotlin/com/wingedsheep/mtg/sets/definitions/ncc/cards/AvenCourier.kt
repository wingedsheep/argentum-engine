package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AvenCourier = card("Aven Courier") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird Advisor"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Whenever this creature attacks, choose a counter on a permanent you control. Put a counter of " +
        "that kind on target permanent you control if it doesn't have a counter of that kind on it."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.PermanentYouControl)
        effect = Effects.Pipeline {
            val eligible = gather(GameObjectFilter.Permanent.youControl().withAnyCounter())
            val chosen = chooseExactly(1, eligible, prompt = "Choose a permanent with a counter", useTargetingUI = true)
            ifNotEmpty(chosen) {
                run(Effects.AddCountersOfChosenKind(target = t, chooseFrom = chosen.asTarget, onlyIfMissing = true))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Lars Grant-West"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7bb0e478-c359-4523-a1e1-ba711a8cb8e0.jpg?1783923373"
        ruling("2022-04-29", "You choose the target permanent to put a counter on as you put the triggered ability of Aven Courier on the stack. You choose the kind of counter from a permanent as that ability resolves.")
    }
}
