package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val BarrelDownSokenzan = card("Barrel Down Sokenzan") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant — Arcane"
    oracleText = "Sweep — Return any number of Mountains you control to their owner's hand. Barrel Down Sokenzan deals damage to target creature equal to twice the number of Mountains returned this way."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val lands = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Land.withSubtype("Mountain")))
            val chosen = chooseAnyNumber(
                from = lands,
                prompt = "Return any number of Mountains you control to their owners' hands",
                useTargetingUI = true
            )
            val returned = moveTracked(chosen, CardDestination.ToZone(Zone.HAND))
            run(Effects.DealDamage(returned.count * 2, t))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "94"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/0/2/02c52e00-ad17-42aa-9f5f-38fb52dad5ea.jpg?1783944149"
        ruling("2005-06-01", "The lands are returned on resolution; this is not a cost of casting the spell.")
    }
}
