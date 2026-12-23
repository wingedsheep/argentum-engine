package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val GorillaWarCry = card("Gorilla War Cry") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Cast this spell only during combat before blockers are declared.\n" +
        "All creatures gain menace until end of turn. (They can't be blocked except by two or more " +
        "creatures.)\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        castOnlyIf(Conditions.IsInStep(Step.BEGIN_COMBAT, Step.DECLARE_ATTACKERS, yoursOnly = false))
        effect = Patterns.Group.grantKeywordToAll(Keyword.MENACE, GroupFilter.AllCreatures) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "73a"
        artist = "Bryon Wackwitz"
        flavorText = "\"The only 'art' these beasts possess is the art of noise!\"\n—Jaya Ballard"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/613762ea-6111-4f74-bea2-c13b76e0751c.jpg?1783947177"
        ruling("2013-09-20", "If a turn has multiple combat phases, this spell can be cast during any of them as long as it's before the beginning of that phase's Declare Blockers Step.")
    }
}
