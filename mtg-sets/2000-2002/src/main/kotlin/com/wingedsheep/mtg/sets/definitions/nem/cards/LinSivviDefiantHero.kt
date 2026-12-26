package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LinSivviDefiantHero = card("Lin Sivvi, Defiant Hero") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Rebel"
    power = 1
    toughness = 3
    oracleText = "{X}, {T}: Search your library for a Rebel permanent card with mana value X or less, put it onto " +
        "the battlefield, then shuffle.\n" +
        "{3}: Put target Rebel card from your graveyard on the bottom of your library."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Permanent.withSubtype("Rebel").manaValueAtMostX(),
            destination = SearchDestination.BATTLEFIELD
        )
    }

    activatedAbility {
        cost = Costs.Mana("{3}")
        val t = target(TargetFilter.CardInGraveyard.withSubtype("Rebel").ownedByYou())
        effect = Effects.PutOnBottomOfLibrary(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e574e522-2632-4cd4-8545-c582ac3b641f.jpg?1783945846"
        ruling("2004-10-04", "You do not have to find a Rebel card if you do not want to.")
    }
}
