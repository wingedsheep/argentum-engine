package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource

val CallOfTheWild = card("Call of the Wild") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "{2}{G}{G}: Reveal the top card of your library. If it's a creature card, put it onto the " +
        "battlefield. Otherwise, put it into your graveyard."

    activatedAbility {
        cost = Costs.Mana("{2}{G}{G}")
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1), revealed = true)
            val (creature, other) = selectAllSplit(top, filter = GameObjectFilter.Creature)
            move(creature, CardDestination.ToZone(Zone.BATTLEFIELD))
            toGraveyard(other)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "122"
        artist = "Brom"
        flavorText = "Thinking of dinner made Squee realize that the forest was probably thinking the same thing."
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a742bc7c-7f0d-4dff-b229-f16d54fe1347.jpg?1783946721"
    }
}
