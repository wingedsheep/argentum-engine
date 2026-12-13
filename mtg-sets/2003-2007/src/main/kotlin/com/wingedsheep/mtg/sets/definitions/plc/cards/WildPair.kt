package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

/**
 * Wild Pair — Planar Chaos #144
 * {4}{G}{G} · Enchantment
 *
 * Whenever a creature enters, if you cast it from your hand, you may search your library for a
 * creature card with the same total power and toughness, put it onto the battlefield, then shuffle.
 *
 * Modeling notes:
 *  - The trigger names *any* creature; "you" is the caster, so a creature spell an opponent took
 *    from you on the stack still counts and one you took from them doesn't.
 *  - The entering creature's total is read as the ability resolves — a pump in response counts —
 *    or as it last existed if it has left (rulings). Library cards are read as printed.
 */
val WildPair = card("Wild Pair") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature enters, if you cast it from your hand, you may search your library for a " +
        "creature card with the same total power and toughness, put it onto the battlefield, then shuffle."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).enters()
        interveningIf = Conditions.YouCastTriggeringEntity(Zone.HAND)
        effect = Effects.May(
            Effects.Pipeline {
                val searchable = gather(
                    CardSource.FromZone(
                        Zone.LIBRARY,
                        Player.You,
                        GameObjectFilter.Creature.compareNumericProperty(
                            CardNumericProperty.TOTAL_POWER_AND_TOUGHNESS,
                            ComparisonOperator.EQ,
                            DynamicAmounts.triggeringPower() + DynamicAmounts.triggeringToughness()
                        )
                    ),
                    search = true
                )
                val found = chooseUpTo(
                    1,
                    from = searchable,
                    prompt = "Search your library for a creature card with the same total power and toughness " +
                        "as the creature that entered",
                    selectedLabel = "Put onto the battlefield"
                )
                move(found, CardDestination.ToZone(Zone.BATTLEFIELD))
                run(Effects.ShuffleLibrary())
                // CR 701.23 — the search happened whether or not anything was found.
                run(EmitLibrarySearchedEventEffect)
            },
            descriptionOverride = "You may search your library for a creature card with the same total power " +
                "and toughness, put it onto the battlefield, then shuffle."
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "144"
        artist = "Mark Brill"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38385d7a-fff2-4fe4-90ae-b9c58ad3b1f5.jpg?1783943138"
        ruling(
            "2007-02-01",
            "If you cast a 2/2 Grizzly Bears, for example, you may then search for any creature with total " +
                "power and toughness 4. It can be 0/4, 1/3, 2/2, or 3/1."
        )
        ruling(
            "2007-02-01",
            "The game checks the power and toughness of the creature that just entered as it exists on the " +
                "battlefield. That might mean it's impossible to get another copy of that same card. For " +
                "example, a Triskelion on the battlefield is 4/4, but a Triskelion in your library is 1/1. The " +
                "power and toughness might also have been affected while the triggered ability was on the stack " +
                "(such as with Giant Growth, Sudden Death, or Ovinize)."
        )
        ruling(
            "2007-02-01",
            "If the creature that entered has left the battlefield by the time the ability resolves, use the" +
                " power and toughness of that creature as it last appeared before leaving the battlefield."
        )
    }
}
