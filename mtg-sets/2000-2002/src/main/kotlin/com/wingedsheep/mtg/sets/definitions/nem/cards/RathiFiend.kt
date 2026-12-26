package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RathiFiend = card("Rathi Fiend") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Horror Mercenary"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, each player loses 3 life.\n" +
        "{3}, {T}: Search your library for a Mercenary permanent card with mana value 3 or less, put it " +
        "onto the battlefield, then shuffle."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachPlayer(Player.Each, Effects.LoseLife(3, EffectTarget.Controller))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Permanent.withSubtype("Mercenary").manaValueAtMost(3),
            destination = SearchDestination.BATTLEFIELD
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "68"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07ca1184-ade0-4d6d-87f9-ad17f37679b3.jpg?1783945825"
        ruling("2004-10-04", "Because the “search” requires you to find a card with certain characteristics, you don’t have to find the card if you don’t want to.")
    }
}
