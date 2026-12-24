package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

val NavigationOrb = card("Navigation Orb") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}, Sacrifice this artifact: Search your library for up to two basic land cards and/or Gate " +
        "cards, reveal those cards, put one onto the battlefield tapped and the other into your hand, then " +
        "shuffle."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY, Player.You), search = true)
            val found = chooseUpTo(2, library, filter = GameObjectFilter.BasicLand or GameObjectFilter.Any.withSubtype("Gate"))
            run(Effects.EmitLibrarySearched())
            reveal(found)
            val (one, other) = chooseExactlySplit(1, found)
            move(one, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped))
                    toHand(other)
            run(Effects.ShuffleLibrary())
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "329"
        artist = "Robin Olausson"
        flavorText = "Travel the world without ever leaving the comfort of home."
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d512a77e-2435-4695-9408-df8e17dd1fbd.jpg?1783922669"
    }
}
