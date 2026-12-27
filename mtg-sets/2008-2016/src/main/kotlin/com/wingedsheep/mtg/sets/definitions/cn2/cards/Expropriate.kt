package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Expropriate = card("Expropriate") {
    manaCost = "{7}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Council's dilemma — Starting with you, each player votes for time or money. For each time vote, take an extra turn after this one. For each money vote, choose a permanent owned by the voter and gain control of it. Exile Expropriate."

    spell {
        selfExile()
        effect = Effects.Pipeline {
            val (time, money) = recordVotes("time", "money")
            run(Effects.Repeat(time.count, Effects.TakeExtraTurn()))
            run(Effects.ForEachInCollection(money, Effects.Pipeline {
                val owned = gather(GameObjectFilter.Permanent.ownedBy(EffectTarget.IterationEntity))
                val choice = chooseExactly(1, owned, useTargetingUI = true)
                run(Effects.GainControl(choice.asTarget(0)))
            }))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "30"
        artist = "Zack Stella"
        flavorText = "Few things are more valuable than time or money—and Leovold has plenty of both."
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c8a2a5a-cb9b-4582-a453-085da78584f9.jpg?1783937359"
        ruling("2016-08-23", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2016-08-23", "If a creature with an enters-the-battlefield council's dilemma ability leaves the battlefield before that ability resolves, players can still vote for any option that would put +1/+1 counters on that creature, even though—or perhaps especially because—those votes won't generate an effect.")
        ruling("2016-08-23", "Players can't do anything between voting and finishing the resolution of the spell or ability that included the vote.")
        ruling("2016-08-23", "The effects of each council's dilemma ability happen in the stated order. First the vote occurs, then the first effect, and finally the second effect.")
        ruling("2016-08-23", "Unlike the will of the council cards from the original Conspiracy set, where a majority of votes determined what happened, each vote made for a council's dilemma card adds to the ultimate effect.")
        ruling("2016-08-23", "You must vote for one of the available options. You can't abstain.")
        ruling("2016-08-23", "Because the votes are made in turn order, each player will know the votes of players who voted beforehand.")
        ruling("2024-09-20", "No player votes until Expropriate resolves. Any responses to the spell must be made without knowing the outcome of the vote.")
        ruling("2024-09-20", "Each player must vote for one of the available options. They can't abstain.")
        ruling("2024-09-20", "Votes are cast in turn order, and each player will know the votes of players who voted beforehand.")
    }
}
