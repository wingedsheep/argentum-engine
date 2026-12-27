package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val HuddleUp = card("Huddle Up") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Assist (Another player can pay up to {2} of this spell's cost.)\n" +
        "Two target players each draw a card."

    keywords(Keyword.ASSIST)

    spell {
        target(TargetPlayer(count = 2))
        effect = Effects.Pipeline {
            // Draw in turn order, regardless of the order in which the targets were chosen.
            val players = collectFrom(Player.EachTargetedPlayer) { storePlayer() }
            forEachPlayer(players.asPlayers) { run(Effects.DrawCards(1)) }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "36"
        artist = "Magali Villeneuve"
        flavorText = "\"Are you sure this is going to work?\" asked Will. \"No,\" said Rowan. \"But if it does, it's going to be spectacular.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/0/202e69fd-fdf6-4b40-815b-107049e19edf.jpg?1783934865"
        ruling("2018-06-08", "Only the generic mana portion of a spell’s cost can be paid with assist. Any colored mana costs must be paid by the spell’s controller, even if the assisting player paid mana of that color.")
        ruling("2018-06-08", "You can’t target the same player twice to have them draw two cards.")
        ruling("2018-06-08", "You may reveal a card with assist and discuss how to pay for it before you begin to cast the spell. Targets are chosen for that spell before you choose another player to help you pay for it and before that player has committed any mana to doing so.")
        ruling("2018-06-08", "Assist allows another player to pay for any amount of generic mana. If an effect changes the cost of the spell, the amount that player may pay will be more or less than the amount in the spell’s reminder text.")
        ruling("2018-06-08", "If an effect allows a player to cast a spell spending mana “as though it were mana of any color” or “of any type,” that player must still pay for the colored mana in that spell’s total cost. That cost doesn’t become generic.")
    }
}
