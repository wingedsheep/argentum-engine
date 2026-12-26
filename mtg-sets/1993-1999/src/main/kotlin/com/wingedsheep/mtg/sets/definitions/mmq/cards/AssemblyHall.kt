package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val AssemblyHall = card("Assembly Hall") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{4}, {T}: Reveal a creature card in your hand. Search your library for a card with the same name " +
        "as that card, reveal it, put it into your hand, then shuffle."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        effect = Effects.Pipeline {
            val creatures = gather(Zone.HAND, Player.You, GameObjectFilter.Creature)
            val shown = chooseExactly(1, creatures, prompt = "Reveal a creature card from your hand")
            reveal(shown)
            run(Patterns.Library.searchLibrary(GameObjectFilter.Any.sharingNameWith(shown.asTarget), reveal = true))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "286"
        artist = "Val Mayerik"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/1676ccbb-91d2-4f26-b3a5-ccb1a21bdebf.jpg?1783945916"
        ruling("2004-10-04", "You do not have to find a card if you do not want to.")
    }
}
