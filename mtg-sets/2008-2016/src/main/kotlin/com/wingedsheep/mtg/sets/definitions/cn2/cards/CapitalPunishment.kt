package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CapitalPunishment = card("Capital Punishment") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Council's dilemma — Starting with you, each player votes for death or taxes. Each opponent sacrifices a creature of their choice for each death vote and discards a card for each taxes vote."

    spell {
        effect = Effects.Pipeline {
            val (death, taxes) = vote("death", "taxes")
            run(Effects.Sacrifice(GameObjectFilter.Creature, death.amount, EffectTarget.PlayerRef(Player.EachOpponent)))
            run(Effects.EachOpponentDiscards(taxes.amount))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Lake Hurwitz"
        flavorText = "\"I did offer them a choice . . .\"\n—Queen Marchesa"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/051830bb-1baa-4c11-9177-efcd908fbcaf.jpg?1783937353"
        ruling("2016-08-23", "If a creature with an enters-the-battlefield council’s dilemma ability leaves the battlefield before that ability resolves, players can still vote for any option that would put +1/+1 counters on that creature, even though—or perhaps especially because—those votes won’t generate an effect.")
        ruling("2016-08-23", "The effects of each council’s dilemma ability happen in the stated order. First the vote occurs, then the first effect, and finally the second effect.")
        ruling("2016-08-23", "If an opponent controls fewer creatures or has fewer cards in hand than the number of appropriate votes, all those creatures are sacrificed or all those cards are discarded, as applicable.")
        ruling("2016-08-23", "Each opponent chooses an appropriate number of creatures to sacrifice in turn order, then all of those creatures are sacrificed simultaneously. After that is complete, each opponent sets aside an appropriate number of cards to discard in turn order, then all cards are revealed and discarded simultaneously.")
        ruling("2016-08-23", "You must vote for one of the available options. You can’t abstain.")
        ruling("2016-08-23", "Unlike the will of the council cards from the original Conspiracy set, where a majority of votes determined what happened, each vote made for a council’s dilemma card adds to the ultimate effect.")
        ruling("2016-08-23", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2016-08-23", "Players can’t do anything between voting and finishing the resolution of the spell or ability that included the vote.")
        ruling("2016-08-23", "Because the votes are made in turn order, each player will know the votes of players who voted beforehand.")
    }
}
