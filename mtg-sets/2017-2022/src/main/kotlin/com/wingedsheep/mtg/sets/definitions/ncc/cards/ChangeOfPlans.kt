package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ChangeOfPlans = card("Change of Plans") {
    manaCost = "{X}{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Each of X target creatures you control connive. You may have any number of them phase out. (To " +
        "have a creature connive, draw a card, then discard a card. If you discarded a nonland card, put a " +
        "+1/+1 counter on that creature. Treat phased-out permanents and anything attached to them as " +
        "though they don't exist until their controller's next turn.)"

    spell {
        target = TargetObject(
            filter = TargetFilter.CreatureYouControl,
            dynamicMaxCount = DynamicAmounts.xValue(),
            dynamicMinCount = DynamicAmounts.xValue()
        )
        effect = Effects.Pipeline {
            val chosen = gather(CardSource.ChosenTargets)
            run(Effects.ForEachInCollection(chosen, Effects.Connive(EffectTarget.IterationEntity)))
            val phasing = chooseAnyNumber(chosen, prompt = "Choose any number of those creatures to phase out")
            run(Effects.PhaseOutCollection(phasing))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Campbell White"
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7cc7f675-3e56-4e5a-9618-9a9ba8e0310d.jpg?1783923372"
        ruling("2022-04-29", "If a resolving spell or ability instructs a specific creature to connive but that creature has left the battlefield, the creature still connives. If you discard a nonland card this way, you won't put a +1/+1 counter on anything. Abilities that trigger “when [that creature] connives” will trigger.")
        ruling("2022-04-29", "Once an ability that causes a creature to connive begins to resolve, no player may take any other actions until it's done. Notably, opponents can't try to remove the conniving creature after you discard a nonland card but before it receives a counter.")
        ruling("2022-04-29", "If multiple creatures are instructed to connive simultaneously, they connive one at a time in the order of their controller's choice.")
        ruling("2022-04-29", "If no card is discarded, most likely because that player's hand is empty and an effect says they can't draw cards, the conniving creature does not receive a +1/+1 counter.")
        ruling("2022-04-29", "You choose which creatures to phase out after all of those creatures have connived.")
    }
}
