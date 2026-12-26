package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val PlowUnder = card("Plow Under") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Put two target lands on top of their owners' libraries."

    spell {
        targets(TargetFilter.Land, 2)
        effect = Effects.Pipeline {
            val lands = gather(CardSource.ChosenTargets)
            forEachPlayer(Player.ActivePlayerFirst) {
                toLibraryTop(filter(lands, GameObjectFilter.Any.ownedByYou()))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "117"
        artist = "Edward P. Beard, Jr."
        flavorText = "To renew the land, plow the land. To destroy the land, do nothing.\n—Druids' saying"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a30735c4-7f12-4db9-972b-9b7568a8ada8.jpg?1783946059"
        ruling("2004-10-04", "The owner decides the order the two lands are stacked there.")
    }
}
