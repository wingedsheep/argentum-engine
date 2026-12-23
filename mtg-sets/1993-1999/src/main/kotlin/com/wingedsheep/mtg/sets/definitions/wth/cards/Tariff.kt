package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.references.Player

val Tariff = card("Tariff") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Each player sacrifices the creature they control with the greatest mana value unless they pay " +
        "that creature's mana cost. If two or more creatures a player controls are tied for greatest, that " +
        "player chooses one."

    spell {
        effect = Effects.Pipeline {
            // Make the choices and payments in turn order, then sacrifice the unpaid creatures together.
            val unpaid = collectFrom(Player.ActivePlayerFirst) {
                val creatures = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Creature))
                val greatest = filter(creatures, CollectionFilter.GreatestManaValue)
                val chosen = chooseExactly(1, greatest, prompt = "Choose a creature with the greatest mana value")
                val creature = chosen.asTarget
                runCollecting({ declined ->
                    Effects.MayPay(
                        cost = Effects.PayManaCostOf(creature),
                        then = Effects.Nothing,
                        otherwise = declined,
                        subject = creature
                    )
                }) { storeEntity(creature) }
            }
            sacrifice(unpaid)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24333832-2a87-4810-9443-ec993468d103.jpg?1783946745"
        ruling("2008-04-01", "First the active player identifies the creature they control with the highest mana cost (and chooses one if there's a tie) and chooses whether to sacrifice it or pay mana. Then each other player in turn order does the same. All creatures sacrificed this way are sacrificed at the same time.")
        ruling("2008-04-01", "Although Tariff checks the mana value of the creatures on the battlefield, you need to pay the creature's actual mana cost (including color) to keep it on the battlefield.")
        ruling("2004-10-04", "The choice of creatures is made on resolution and not on announcement.")
        ruling("2004-10-04", "You can use mana abilities during the resolution of this spell if the player decides to pay the mana cost.")
        ruling("2004-10-04", "You choose whether to pay or not on resolution. If not, then you sacrifice the creature. You can choose to not pay if you control no creatures on resolution.")
    }
}
