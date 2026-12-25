package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TimeLordRegeneration = card("Time Lord Regeneration") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Until end of turn, target Time Lord you control gains \"When this creature dies, reveal cards from " +
        "the top of your library until you reveal a Time Lord creature card. Put that card onto the " +
        "battlefield and the rest on the bottom of your library in a random order.\""

    spell {
        val t = target(TargetFilter(GameObjectFilter.Creature.youControl().withSubtype("Time Lord")))
        effect = Effects.GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.dies(),
                effect = Effects.Pipeline {
                    val (hit, seen) = gatherUntilMatch(GameObjectFilter.Creature.withSubtype("Time Lord"))
                    reveal(seen)
                    move(hit, CardDestination.ToZone(Zone.BATTLEFIELD))
                    toLibraryBottom(exclude(seen, hit), order = CardOrder.Random)
                }
            ),
            target = t
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "59"
        artist = "Elizabeth Peiró"
        flavorText = "\"Time to say goodbye.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2aeba907-5dc7-4dbb-b5a4-c86e8151f2ec.jpg?1783914664"
    }
}
