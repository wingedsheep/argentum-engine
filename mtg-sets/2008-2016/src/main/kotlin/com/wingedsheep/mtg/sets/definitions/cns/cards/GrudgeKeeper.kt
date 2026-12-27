package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.IterationSpace
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GrudgeKeeper = card("Grudge Keeper") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Wizard"
    power = 2
    toughness = 1
    oracleText = "Whenever players finish voting, each opponent who voted for a choice you didn't vote for loses 2 life."

    triggeredAbility {
        trigger = Triggers.votingFinished()
        effect = Effects.LoseLife(2, EffectTarget.PlayerRef(CollectionSlot(IterationSpace.VOTED_DIFFERENTLY).asPlayers))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "28"
        artist = "Ryan Barger"
        flavorText = "\"Your defiance is noted.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cf00b8d3-30bb-44b8-8531-4bfd018acc0c.jpg?1783939375"
        ruling("2014-05-29", "The spell or ability that caused you to vote will finish resolving before Grudge Keeper’s ability is put on the stack. The ability will be put on the stack even if the results of the vote cause Grudge Keeper to leave the battlefield.")
        ruling("2014-05-29", "Grudge Keeper’s ability considers only the vote that caused it to trigger, not any previous votes, even if they were caused by the same permanent.")
        ruling("2014-05-29", "If one of your opponents has additional votes because of Brago’s Representative, and that player votes for more than one choice you didn’t vote for, that player will lose only 2 life.")
        ruling("2014-05-29", "If you have additional votes because of Brago’s Representative, and you vote for more than one choice, an opponent will lose 2 life only if they voted for none of those choices.")
    }
}
