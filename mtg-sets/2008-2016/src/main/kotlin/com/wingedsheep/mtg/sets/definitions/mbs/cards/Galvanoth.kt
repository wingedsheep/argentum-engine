package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Galvanoth
 * {3}{R}{R}
 * Creature — Beast
 * 3/3
 * At the beginning of your upkeep, you may look at the top card of your library. You may cast it
 * without paying its mana cost if it's an instant or sorcery spell.
 *
 * A private look at the top card (gather defaults to the controller's look, nothing revealed),
 * narrowed to instants and sorceries, then an up-to-one pick to cast it free during resolution.
 * A land or creature on top leaves nothing to choose and simply stays where it is.
 */
val Galvanoth = card("Galvanoth") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Beast"
    power = 3
    toughness = 3
    oracleText = "At the beginning of your upkeep, you may look at the top card of your library. " +
        "You may cast it without paying its mana cost if it's an instant or sorcery spell."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(count = 1, player = Player.You))
            val castable = filter(top, GameObjectFilter.InstantOrSorcery)
            val chosen = chooseUpTo(
                1,
                from = castable,
                selectedLabel = "Cast without paying its mana cost",
            )
            run(Effects.CastFromCollectionWithoutPayingCost(chosen))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Kev Walker"
        flavorText = "It chews open Mirrodin's husk and feeds on the outpouring of energy."
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc1a696b-642a-419f-bd43-09af39a9401b.jpg?1783941380"
        ruling(
            "2011-06-01",
            "If the card you look at isn't an instant or sorcery card, it remains on top of your library. " +
                "You don't reveal it."
        )
        ruling("2011-06-01", "You may pay additional costs, such as kicker costs, of the instant or sorcery card.")
        ruling(
            "2011-06-01",
            "If the card has any mandatory additional costs, as Kuldotha Rebirth does, you must pay them in " +
                "order to cast the spell."
        )
        ruling("2011-06-01", "If the card has an X in its mana cost, you must choose 0 as its value.")
    }
}
