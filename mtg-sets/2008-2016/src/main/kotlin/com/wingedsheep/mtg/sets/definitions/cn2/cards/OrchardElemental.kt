package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OrchardElemental = card("Orchard Elemental") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental"
    power = 2
    toughness = 2
    oracleText = "Council's dilemma — When this creature enters, starting with you, each player votes for sprout or harvest. Put two +1/+1 counters on this creature for each sprout vote. You gain 3 life for each harvest vote."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val (sprout, harvest) = vote("sprout", "harvest")
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, sprout.amount * 2, EffectTarget.Self))
            run(Effects.GainLife(harvest.amount * 3))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "68"
        artist = "Christine Choi"
        flavorText = "Fruits for friends, fists for foes."
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a98ce3fa-d607-4975-89b5-6c7ed9bd1185.jpg?1783937342"
        ruling("2016-08-23", "The effects of each council’s dilemma ability happen in the stated order. First the vote occurs, then the first effect, and finally the second effect.")
        ruling("2016-08-23", "Players can’t do anything between voting and finishing the resolution of the spell or ability that included the vote.")
        ruling("2016-08-23", "If a creature with an enters-the-battlefield council’s dilemma ability leaves the battlefield before that ability resolves, players can still vote for any option that would put +1/+1 counters on that creature, even though—or perhaps especially because—those votes won’t generate an effect.")
        ruling("2016-08-23", "Unlike the will of the council cards from the original Conspiracy set, where a majority of votes determined what happened, each vote made for a council’s dilemma card adds to the ultimate effect.")
        ruling("2016-08-23", "Because the votes are made in turn order, each player will know the votes of players who voted beforehand.")
        ruling("2016-08-23", "You must vote for one of the available options. You can’t abstain.")
        ruling("2016-08-23", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
    }
}
