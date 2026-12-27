package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MessengerJays = card("Messenger Jays") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "Council's dilemma — When this creature enters, starting with you, each player votes for feather or quill. Put a +1/+1 counter on this creature for each feather vote and draw a card for each quill vote. For each card drawn this way, discard a card."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val (feather, quill) = vote("feather", "quill")
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, feather.amount, EffectTarget.Self))
            val before = storeNumber(DynamicAmounts.cardsDrawnThisTurn(Player.You))
            run(Effects.DrawCards(quill.amount))
            run(Effects.Discard(DynamicAmounts.cardsDrawnThisTurn(Player.You) - before.amount))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "35"
        artist = "Lars Grant-West"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1fe7a4f0-d677-4ae2-883c-eb46d0999584.jpg?1783937357"
        ruling("2016-08-23", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2016-08-23", "If a creature with an enters-the-battlefield council’s dilemma ability leaves the battlefield before that ability resolves, players can still vote for any option that would put +1/+1 counters on that creature, even though—or perhaps especially because—those votes won’t generate an effect.")
        ruling("2016-08-23", "Unlike the will of the council cards from the original Conspiracy set, where a majority of votes determined what happened, each vote made for a council’s dilemma card adds to the ultimate effect.")
        ruling("2016-08-23", "You must vote for one of the available options. You can’t abstain.")
        ruling("2016-08-23", "Because the votes are made in turn order, each player will know the votes of players who voted beforehand.")
        ruling("2016-08-23", "Players can’t do anything between voting and finishing the resolution of the spell or ability that included the vote.")
        ruling("2016-08-23", "The effects of each council’s dilemma ability happen in the stated order. First the vote occurs, then the first effect, and finally the second effect.")
    }
}
