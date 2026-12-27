package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CouncilGuardian = card("Council Guardian") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Giant Soldier"
    power = 5
    toughness = 5
    oracleText = "Will of the council — When this creature enters, starting with you, each player votes for blue, black, red, or green. This creature gains protection from each color with the most votes or tied for most votes."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val colors = listOf(Color.BLUE, Color.BLACK, Color.RED, Color.GREEN)
            val votes = vote("blue", "black", "red", "green")
            votes.forEachIndexed { index, tally ->
                val most = Conditions.All(*votes.map {
                    Conditions.CompareAmounts(tally.amount, ComparisonOperator.GTE, it.amount)
                }.toTypedArray())
                run(Effects.If(most, Effects.GrantProtectionFromColor(colors[index], EffectTarget.Self, Duration.Permanent)))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "15"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/3/3/3394ecc3-3b37-4e4a-880b-3aa62b288900.jpg?1783939378"
        ruling("2014-05-29", "The vote happens as the ability resolves. Until this happens, Council Guardian doesn't have protection from any color. Spells and abilities may target Council Guardian as normal in response to its enters-the-battlefield ability, but not in response to the vote. Once players have started voting, it's too late to respond.")
        ruling("2014-05-29", "The phrase \"the vote is tied\" refers only to when there is more than one choice that received the most votes. For example, if a 5-player vote from among three different choices ends 3 votes to 1 vote to 1 vote, the vote isn't tied.")
        ruling("2014-05-29", "You must vote for one of the available options. You can't abstain.")
        ruling("2014-05-29", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2014-05-29", "Players can't do anything after they finish voting but before the spell or ability that included the vote finishes resolving.")
        ruling("2014-05-29", "Because the votes are cast in turn order, each player will know the votes of players who voted beforehand.")
        ruling("2014-05-29", "If Council Guardian is not on the battlefield when its ability resolves, the vote will still take place; it simply won't have any effect. However, cards that care about voting (for example, Grudge Keeper) will still see the vote.")
    }
}
