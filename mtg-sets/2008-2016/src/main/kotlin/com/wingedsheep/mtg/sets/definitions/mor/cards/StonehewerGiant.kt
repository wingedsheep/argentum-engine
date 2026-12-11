package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Stonehewer Giant — MOR #24
 * {3}{W}{W} · Creature — Giant Warrior 4/4
 *
 * Vigilance
 * {1}{W}, {T}: Search your library for an Equipment card, put it onto the battlefield, attach it to
 * a creature you control, then shuffle.
 *
 * The same search-then-attach shape as Quest for the Holy Relic: `moveTracked` records the Equipment
 * that actually entered, and [Effects.AttachToChosenHost] onto a creature you control picks the host
 * at resolution — not targeted, so shroud/hexproof don't matter, but protection from artifacts does
 * (CR 701.3a). With no legal host the Equipment simply stays on the battlefield unattached.
 */
val StonehewerGiant = card("Stonehewer Giant") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Giant Warrior"
    power = 4
    toughness = 4
    oracleText = "Vigilance\n" +
        "{1}{W}, {T}: Search your library for an Equipment card, put it onto the battlefield, attach it " +
        "to a creature you control, then shuffle."

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}"), Costs.Tap)
        effect = Effects.Pipeline {
            val equipment = gather(
                CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Any.withSubtype(Subtype.EQUIPMENT.value)),
                search = true,
            )
            val found = chooseUpTo(
                1,
                from = equipment,
                prompt = "Search your library for an Equipment card to put onto the battlefield",
            )
            val entered = moveTracked(found, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            ifNotEmpty(entered) {
                run(Effects.AttachToChosenHost(entered.asTarget, GameObjectFilter.Creature.youControl()))
            }
            run(Effects.ShuffleLibrary())
            run(EmitLibrarySearchedEventEffect)
        }
        description = "{1}{W}, {T}: Search your library for an Equipment card, put it onto the battlefield, " +
            "attach it to a creature you control, then shuffle."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Steve Prescott"
        flavorText = "\"No matter how strong, an unarmed fighter is no more than a fool.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/6/363c51c5-b0fc-4c84-b3d6-8cc17c2387a4.jpg?1783942802"
        ruling(
            "2020-08-07",
            "Stonehewer Giant's ability doesn't target a creature. However, the creature must be able to be legally equipped by the Equipment. For example, you could attach the Equipment to a creature with shroud, but not to one with protection from artifacts.",
        )
        ruling(
            "2020-08-07",
            "If there is no legal creature for you to attach the Equipment to, it remains on the battlefield unattached.",
        )
    }
}
