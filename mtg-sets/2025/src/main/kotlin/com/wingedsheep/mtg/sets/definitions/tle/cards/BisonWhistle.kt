package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val BisonWhistle = card("Bison Whistle") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Artifact"
    oracleText = "{1}, {T}: Look at the top card of your library. If it's a Bison card, you may put it onto the " +
        "battlefield. If it's a creature card, you may reveal it and put it into your hand. Otherwise, you " +
        "may put it into your graveyard."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, Player.You))
            val (bison, rest) = chooseUpToSplit(1, top, filter = GameObjectFilter.Any.withSubtype("Bison"),
                prompt = "You may put a Bison onto the battlefield", showAllCards = true)
            move(bison, CardDestination.ToZone(Zone.BATTLEFIELD))
            val (creatures, others) = selectAllSplit(rest, filter = GameObjectFilter.Creature)
            toHand(chooseUpTo(1, creatures, prompt = "You may reveal this card and put it into your hand"), revealed = true)
            toGraveyard(chooseUpTo(1, others, prompt = "You may put this card into your graveyard"))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "131"
        artist = "Brandon L. Hunt"
        flavorText = "\"I knew a bison whistle would come in handy.\"\n—Aang"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/32d4a2b1-5f39-49a2-b067-e74d2dc31b30.jpg?1783904816"
    }
}
