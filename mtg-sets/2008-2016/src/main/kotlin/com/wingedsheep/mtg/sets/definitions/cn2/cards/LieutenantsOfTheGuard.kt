package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LieutenantsOfTheGuard = card("Lieutenants of the Guard") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 2
    oracleText = "Council's dilemma — When this creature enters, starting with you, each player votes for strength or numbers. Put a +1/+1 counter on this creature for each strength vote and create a 1/1 white Soldier creature token for each numbers vote."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val (strength, numbers) = vote("strength", "numbers")
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, strength.amount, EffectTarget.Self))
            run(Effects.CreateToken(
                power = 1, toughness = 1,
                colors = setOf(Color.WHITE), creatureTypes = setOf("Soldier"),
                count = numbers.amount
            ))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "16"
        artist = "Johannes Voss"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71bf4f19-802d-466a-85f1-2062ae3656a1.jpg?1783937365"
        ruling("2016-08-23", "Unlike the will of the council cards from the original Conspiracy set, where a majority of votes determined what happened, each vote made for a council’s dilemma card adds to the ultimate effect.")
        ruling("2016-08-23", "Players can’t do anything between voting and finishing the resolution of the spell or ability that included the vote.")
        ruling("2016-08-23", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2016-08-23", "You must vote for one of the available options. You can’t abstain.")
        ruling("2016-08-23", "Because the votes are made in turn order, each player will know the votes of players who voted beforehand.")
        ruling("2016-08-23", "If a creature with an enters-the-battlefield council’s dilemma ability leaves the battlefield before that ability resolves, players can still vote for any option that would put +1/+1 counters on that creature, even though—or perhaps especially because—those votes won’t generate an effect.")
        ruling("2016-08-23", "The effects of each council’s dilemma ability happen in the stated order. First the vote occurs, then the first effect, and finally the second effect.")
    }
}
