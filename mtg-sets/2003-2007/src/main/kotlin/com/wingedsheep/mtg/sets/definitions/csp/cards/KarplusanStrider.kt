package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardsInZonesCantBeTargeted
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Karplusan Strider
 * {3}{G}
 * Creature — Yeti
 * 3/4
 * This creature can't be the target of blue or black spells.
 *
 * The targeting restriction is a [CardsInZonesCantBeTargeted] lock over the battlefield narrowed to
 * this permanent ([StatePredicate.IsSource]) and scoped to *spells* that are blue or black, from any
 * player ([Player.Each]) — its controller's own blue or black spells included. Unlike protection or
 * hexproof from those colours, abilities (even from blue or black sources) may still target it, and
 * a blue or black spell that doesn't target still affects it. It is an ability of the Strider, so it
 * goes away if the Strider loses its abilities.
 */
val KarplusanStrider = card("Karplusan Strider") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Yeti"
    power = 3
    toughness = 4
    oracleText = "This creature can't be the target of blue or black spells."

    staticAbility {
        ability = CardsInZonesCantBeTargeted(
            zones = setOf(Zone.BATTLEFIELD),
            filter = GameObjectFilter.Any.withStatePredicate(StatePredicate.IsSource),
            sourceController = Player.Each,
            spellFilter = GameObjectFilter.Any.withAnyColor(Color.BLUE, Color.BLACK)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "112"
        artist = "Dan Murayama Scott"
        flavorText = "The strider's long, loping gait is an adaptation that allows it to move quickly in deep snow."
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44d27fdf-690b-4e93-8412-4f6fb0ed43db.jpg?1783943329"
    }
}
