package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource

val YennettCrypticSovereign = card("Yennett, Cryptic Sovereign") {
    manaCost = "{2}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Sphinx"
    power = 3
    toughness = 5
    oracleText = "Flying, vigilance, menace\n" +
        "Whenever Yennett attacks, reveal the top card of your library. You may cast it without paying its " +
        "mana cost if its mana value is odd. If you don't cast it, draw a card."

    keywords(Keyword.FLYING, Keyword.VIGILANCE, Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1), revealed = true)
            val spell = chooseSpell(
                filter(top, GameObjectFilter.Any.manaValueIsOdd()),
                prompt = "You may cast the revealed card without paying its mana cost",
            )
            val cast = runStoringCollection { Effects.CastFromCollectionWithoutPayingCost(spell, storeCastTo = it) }
            run(Effects.If(Conditions.CompareAmounts(cast.count, ComparisonOperator.EQ, 0), Effects.DrawCards(1)))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "51"
        artist = "Chris Rahn"
        flavorText = "She talks using riddles her disciples alone can unravel."
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb51b2a8-035c-44e6-92db-2e2385066470.jpg?1783934325"
        ruling("2018-07-13", "Because all attackers are chosen at once, a spell cast this way can't affect which creatures you can attack with, but it can affect which creatures will be able to block.")
        ruling("2018-07-13", "If the revealed card doesn't have an odd mana value or if that card does but you choose not to cast it, you draw a card. Keep in mind that revealing a card doesn't cause it to change zones. This means that the card you draw will be the card you revealed.")
        ruling("2018-07-13", "If a spell has {X} in its mana cost, you must choose 0 as the value of X if you cast it without paying its mana cost.")
        ruling("2018-07-13", "If you wish to cast the revealed card without paying its mana cost, you must cast it while Yennett's triggered ability is resolving; you can't cast for free it later in the turn.")
        ruling("2018-07-13", "If you cast a card \"without paying its mana cost,\" you can't choose to cast it for any alternative costs, such as evoke costs. You can, however, pay additional costs. If the card has any mandatory additional costs, such as that of Tormenting Voice, those must be paid to cast it.")
    }
}
