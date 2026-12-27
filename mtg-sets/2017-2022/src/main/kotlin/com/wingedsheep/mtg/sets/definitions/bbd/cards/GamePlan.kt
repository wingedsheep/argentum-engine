package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

val GamePlan = card("Game Plan") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Assist (Another player can pay up to {5} of this spell's cost.)\n" +
        "Each player shuffles their hand and graveyard into their library, then draws seven cards. Exile Game Plan."

    keywords(Keyword.ASSIST)

    spell {
        selfExile()
        effect = Effects.ForEachPlayer(Player.ActivePlayerFirst, Effects.Pipeline {
            val cards = gather(CardSource.FromMultipleZones(zones = listOf(Zone.HAND, Zone.GRAVEYARD), player = Player.You))
            move(cards, CardDestination.ToZone(Zone.LIBRARY, Player.You, ZonePlacement.Shuffled))
        }) then Effects.ForEachPlayer(Player.ActivePlayerFirst, Effects.DrawCards(7))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Seb McKinnon"
        flavorText = "Plan for victory, or prepare for defeat."
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bc068891-c251-4eee-b5ca-342d9df33bdc.jpg?1783934867"
        ruling("2018-06-08", "You may reveal a card with assist and discuss how to pay for it before you begin to cast the spell. Targets are chosen for that spell before you choose another player to help you pay for it and before that player has committed any mana to doing so.")
        ruling("2018-06-08", "If an effect allows a player to cast a spell spending mana “as though it were mana of any color” or “of any type,” that player must still pay for the colored mana in that spell’s total cost. That cost doesn’t become generic.")
        ruling("2018-06-08", "Only the generic mana portion of a spell’s cost can be paid with assist. Any colored mana costs must be paid by the spell’s controller, even if the assisting player paid mana of that color.")
        ruling("2018-06-08", "Assist allows another player to pay for any amount of generic mana. If an effect changes the cost of the spell, the amount that player may pay will be more or less than the amount in the spell’s reminder text.")
    }
}
