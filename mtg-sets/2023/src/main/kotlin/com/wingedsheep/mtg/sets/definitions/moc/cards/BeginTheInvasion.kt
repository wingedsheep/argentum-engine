package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction
import com.wingedsheep.sdk.scripting.references.Player

val BeginTheInvasion = card("Begin the Invasion") {
    manaCost = "{X}{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Sorcery"
    oracleText = "Search your library for up to X battle cards with different names, put them onto the battlefield, " +
        "then shuffle."

    spell {
        effect = Effects.Pipeline {
            val battles = gather(CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Battle), search = true)
            val chosen = chooseUpTo(
                DynamicAmounts.xValue(), battles,
                restrictions = listOf(SelectionRestriction.OnePerCardName),
                prompt = "Search your library for up to X battles with different names"
            )
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
            run(Effects.ShuffleLibrary())
            run(Effects.EmitLibrarySearched())
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "79"
        artist = "Campbell White"
        flavorText = "Across many worlds, millions of eyes witnessed the same impossible horror."
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba74190d-ec90-4689-91b6-ac56cc6b7e5d.jpg?1783917246"
    }
}
