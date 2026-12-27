package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheCrowdGoesWild = card("The Crowd Goes Wild") {
    manaCost = "{X}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Assist (Another player can pay up to {X} of this spell's cost. You choose the value of X.)\n" +
        "Support X. (Put a +1/+1 counter on each of up to X target creatures.)\n" +
        "Each creature with a +1/+1 counter on it gains trample until end of turn."

    keywords(Keyword.ASSIST)

    spell {
        targets(TargetFilter.Creature, optional = true, dynamicMaxCount = DynamicAmounts.xValue())
        effect = Effects.ForEachTarget(
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.ContextTarget(0))
        ) then Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withCounter(CounterType.PLUS_ONE_PLUS_ONE)),
            Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.IterationEntity),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "68"
        artist = "Mike Burns"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94ae9160-5bc0-4162-8ea6-ef11c387c195.jpg?1783934853"
        ruling("2018-06-08", "You can cast The Crowd Goes Wild with 0 as the value of X. The spell won’t target any creatures, and creatures with +1/+1 counters on them will gain trample.")
        ruling("2018-06-08", "You may reveal a card with assist and discuss how to pay for it before you begin to cast the spell. Targets are chosen for that spell before you choose another player to help you pay for it and before that player has committed any mana to doing so.")
        ruling("2018-06-08", "If some, but not all, targets for a spell become illegal, the remaining targets are affected as appropriate. If all of a spell’s targets become illegal, that spell doesn’t resolve.")
        ruling("2018-06-08", "You can’t put more than one +1/+1 counter on any one target using the support action.")
        ruling("2018-06-08", "Assist allows another player to pay for any amount of generic mana. If an effect changes the cost of the spell, the amount that player may pay will be more or less than the amount in the spell’s reminder text.")
        ruling("2018-06-08", "If a spell with support has other abilities that target creatures, those abilities and the support ability can target the same creature.")
        ruling("2018-06-08", "Support can target a creature another player controls.")
        ruling("2018-06-08", "If The Crowd Goes Wild has any targets and each of those targets is illegal as it tries to resolve, the spell doesn’t resolve. No creatures gain trample. The crowd falls silent.")
        ruling("2018-06-08", "The final ability of The Crowd Goes Wild affects only creatures with a +1/+1 counter on them at the time it’s applied. Creatures that get a +1/+1 counter later in the turn won’t gain trample, and creatures that lose their +1/+1 counters later in the turn won’t lose trample.")
        ruling("2018-06-08", "Only the generic mana portion of a spell’s cost can be paid with assist. Any colored mana costs must be paid by the spell’s controller, even if the assisting player paid mana of that color.")
        ruling("2018-06-08", "If an effect allows a player to cast a spell spending mana “as though it were mana of any color” or “of any type,” that player must still pay for the colored mana in that spell’s total cost. That cost doesn’t become generic.")
    }
}
