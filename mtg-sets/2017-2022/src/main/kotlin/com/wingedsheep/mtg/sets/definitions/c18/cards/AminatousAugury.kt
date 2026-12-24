package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource

val AminatousAugury = card("Aminatou's Augury") {
    manaCost = "{6}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Exile the top eight cards of your library. You may put a land card from among them onto the " +
        "battlefield. Until end of turn, for each nonland card type, you may cast a spell of that type " +
        "from among the exiled cards without paying its mana cost."

    spell {
        effect = Effects.Pipeline {
            val exiled = moveTracked(gather(CardSource.TopOfLibrary(8)), CardDestination.ToZone(Zone.EXILE))
            val land = chooseUpTo(
                1, from = exiled, filter = GameObjectFilter.Land,
                prompt = "You may put a land card onto the battlefield",
            )
            move(land, CardDestination.ToZone(Zone.BATTLEFIELD))
            val spells = exclude(exiled, land)
            run(Effects.GrantMayPlayFromExile(spells, nonLandOnly = true, onePerCardType = true))
            run(Effects.GrantPlayWithoutPayingCost(spells))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Seb McKinnon"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee3bc0e6-5e47-4a04-af15-faea70f3983a.jpg?1783934343"
        ruling("2018-07-13", "Casting an exiled card causes it to leave exile. You can't cast it multiple times.")
        ruling("2018-07-13", "If a nonland card has multiple types, such as an artifact creature, you may cast it as either of those types. For example, you could cast one artifact creature as your artifact card and another artifact creature as your creature card.")
        ruling("2018-07-13", "If you exile a land with another card type, you can't play it later in the turn. You can only put it onto the battlefield at the time Aminatou's Augury instructs you to.")
        ruling("2018-07-13", "You must follow the normal timing permissions and restrictions of each spell you cast.")
        ruling("2018-07-13", "If you cast a card \"without paying its mana cost,\" you can't choose to cast it for any alternative costs, such as evoke costs. You can, however, pay additional costs. If the card has any mandatory additional costs, such as that of Tormenting Voice, those must be paid to cast the card.")
        ruling("2018-07-13", "If you wish to put a land card onto the battlefield, you do so while Aminatou's Augury is resolving, before you're allowed to cast any of the other cards. You may do this even if you've already played a land this turn.")
        ruling("2018-07-13", "If a spell has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
    }
}
