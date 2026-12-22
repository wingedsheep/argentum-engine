package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KyscuDrake = card("Kyscu Drake") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Drake"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "{G}: This creature gets +0/+1 until end of turn. Activate only once each turn.\n" +
        "Sacrifice this creature and a creature named Spitting Drake: Search your library for a card named " +
        "Viashivan Dragon, put that card onto the battlefield, then shuffle."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{G}")
        effect = Effects.ModifyStats(0, 1, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OncePerTurn)
        description = "{G}: This creature gets +0/+1 until end of turn. Activate only once each turn."
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.SacrificeSelf,
            Costs.Sacrifice(GameObjectFilter.Creature.named("Spitting Drake"))
        )
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.named("Viashivan Dragon"),
            destination = SearchDestination.BATTLEFIELD
        )
        description = "Sacrifice this creature and a creature named Spitting Drake: Search your library for a card " +
            "named Viashivan Dragon, put that card onto the battlefield, then shuffle."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "111"
        artist = "Geofrey Darrow & I. Rabarot"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6f14bbe-2436-4a5a-8e2a-8066b740b715.jpg?1783946982"
        ruling("2004-10-04", "Because the \"search\" requires you to find a card with certain characteristics, you don't have to find the card if you don't want to.")
    }
}
