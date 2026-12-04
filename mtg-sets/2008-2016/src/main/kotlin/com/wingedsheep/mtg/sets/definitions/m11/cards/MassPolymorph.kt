package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Mass Polymorph
 * {5}{U}
 * Sorcery
 * Exile all creatures you control, then reveal cards from the top of your library until you reveal
 * that many creature cards. Put all creature cards revealed this way onto the battlefield, then
 * shuffle the rest of the revealed cards into your library.
 *
 * "That many" is the number of creatures actually exiled (the tracked move), not the number
 * gathered. A library short on creature cards is revealed whole. The creature cards enter together;
 * the other revealed cards never left the library, so the shuffle alone puts them back.
 */
val MassPolymorph = card("Mass Polymorph") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Exile all creatures you control, then reveal cards from the top of your library until " +
        "you reveal that many creature cards. Put all creature cards revealed this way onto the " +
        "battlefield, then shuffle the rest of the revealed cards into your library."

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature, player = Player.You)
            val exiled = moveTracked(creatures, CardDestination.ToZone(Zone.EXILE))
            val (found, revealed) = gatherUntilMatch(GameObjectFilter.Creature, count = exiled.count)
            reveal(revealed)
            move(found, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            run(Effects.ShuffleLibrary())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/13ffe61f-e52e-4d62-854b-10ac9cfbadd3.jpg?1783941823"
        ruling("2010-08-15", "If the number of creatures you exile is greater than the number of creature cards remaining in your library, you'll wind up revealing your entire library, putting all creature cards revealed that way onto the battlefield, then shuffling your library.")
        ruling("2010-08-15", "Any abilities that trigger during the resolution of Mass Polymorph (such as a creature's \"enters\" ability) will wait to be put onto the stack until Mass Polymorph finishes resolving. The player whose turn it is will put all of their triggered abilities on the stack in any order, then each other player in turn order will do the same. (The last ability put on the stack will be the first one that resolves.)")
        ruling("2010-08-15", "All creatures you put onto the battlefield with Mass Polymorph enter at the same time.")
        ruling("2010-08-15", "The creatures you exile with Mass Polymorph remain exiled for the rest of the game.")
    }
}
