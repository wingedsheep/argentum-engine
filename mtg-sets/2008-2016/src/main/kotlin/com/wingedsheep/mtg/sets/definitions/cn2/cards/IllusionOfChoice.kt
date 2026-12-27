package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IllusionOfChoice = card("Illusion of Choice") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "You choose how each player votes this turn.\n" +
        "Draw a card."

    spell {
        effect = Effects.GrantStaticAbility(
            GrantKeyword(AbilityFlag.CONTROL_VOTES.name, GroupFilter.source()),
            EffectTarget.Controller
        ) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "31"
        artist = "John Severin Brassell"
        flavorText = "\"Please vote with a clear head and vigilant heart, knowing each voice is meaningful regardless of the outcome.\"\n—Ottavio d'Oro, Electoral Committee Speaker of Paliano"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab54f283-92b6-4738-b2cd-fecb43750a4d.jpg?1783937358"
        ruling("2016-08-23", "If multiple players cast Illusion of Choice during the same turn, the controller of the one that resolved most recently will choose how each player votes that turn.")
        ruling("2016-08-23", "If another player controls Ballot Broker, that player first takes their “normal” vote with you choosing the result, then that player decides whether they are taking the additional vote. If there is an additional vote, you again choose the result.")
    }
}
