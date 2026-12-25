package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val MajesticGenesis = card("Majestic Genesis") {
    manaCost = "{6}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Reveal the top X cards of your library, where X is the greatest mana value of a commander you own " +
        "on the battlefield or in the command zone. You may put any number of permanent cards from among " +
        "them onto the battlefield. Put the rest on the bottom of your library in a random order."

    spell {
        effect = Effects.Pipeline {
            val shown = gather(CardSource.TopOfLibrary(DynamicAmounts.max(DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Permanent.commander().ownedByYou()).maxManaValue(), DynamicAmounts.zone(Player.You, Zone.COMMAND, GameObjectFilter.Any.commander()).maxManaValue()), Player.You), revealed = true)
            val (permanents, rest) = chooseAnyNumberSplit(shown, filter = GameObjectFilter.Permanent)
            move(permanents, CardDestination.ToZone(Zone.BATTLEFIELD))
            toLibraryBottom(rest, order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "240"
        artist = "Alayna Danner"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/eaadb067-4a77-4d6e-931d-447bd0c06594.jpg?1783922711"
        ruling("2022-06-10", "If your commander is under the control of another player as Majestic Genesis resolves, it is still on the battlefield and will still be used to determine the value of X.")
    }
}
