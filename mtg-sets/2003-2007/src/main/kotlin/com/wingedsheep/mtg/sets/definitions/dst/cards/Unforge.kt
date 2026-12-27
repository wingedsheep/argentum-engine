package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val Unforge = card("Unforge") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Destroy target Equipment. If that Equipment was attached to a creature, Unforge deals 2 damage to " +
        "that creature."

    spell {
        val t = target(TargetFilter.Permanent.withSubtype("Equipment"))
        effect = Effects.Pipeline {
            val equipment = GameObjectFilter.Permanent.withStatePredicate(StatePredicate.IsEntity(t))
            val host = gather(GroupFilter(GameObjectFilter.Creature.hasAttached(equipment)))
            run(Effects.Destroy(t))
            ifNotEmpty(host) {
                run(Effects.DealDamage(2, host.asTarget))
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "71"
        artist = "Kev Walker"
        flavorText = "Compared to the fire of the forge, the strength of steel is nothing."
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d369a3da-3424-4984-a50a-59fd9c3d689e.jpg?1783944437"
        ruling("2004-12-01", "Unforge deals damage only to the creature that the Equipment was attached to when the Equipment was destroyed. It doesn’t deal damage to creatures that the Equipment had previously equipped.")
    }
}
