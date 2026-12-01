package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Druidic Satchel — Magic 2012 #207
 * {3} · Artifact
 * {2}, {T}: Reveal the top card of your library. If it's a creature card, create a 1/1 green
 * Saproling creature token. If it's a land card, put that card onto the battlefield under your
 * control. If it's a noncreature, nonland card, you gain 2 life.
 *
 * The three checks are independent, so a creature land (Dryad Arbor) makes a Saproling *and*
 * enters the battlefield. Only a land leaves the library; anything else stays on top
 * (rulings 2011-09-22). Same reveal-then-branch shape as the Kamigawa Deceivers plus Nissa,
 * Sage Animist's land drop.
 */
val DruidicSatchel = card("Druidic Satchel") {
    manaCost = "{3}"
    typeLine = "Artifact"
    oracleText = "{2}, {T}: Reveal the top card of your library. If it's a creature card, create a 1/1 " +
        "green Saproling creature token. If it's a land card, put that card onto the battlefield under " +
        "your control. If it's a noncreature, nonland card, you gain 2 life."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1), revealed = true)
            run(Effects.If(
                condition = whenMatches(top, GameObjectFilter.Creature),
                then = Effects.CreateToken(
                    power = 1,
                    toughness = 1,
                    colors = setOf(Color.GREEN),
                    creatureTypes = setOf("Saproling"),
                ),
            ))
            run(Effects.If(
                condition = whenMatches(top, GameObjectFilter.Noncreature and GameObjectFilter.Nonland),
                then = Effects.GainLife(2),
            ))
            val land = filter(top, GameObjectFilter.Land)
            move(land, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
        description = "{2}, {T}: Reveal the top card of your library. If it's a creature card, create a " +
            "1/1 green Saproling creature token. If it's a land card, put that card onto the battlefield " +
            "under your control. If it's a noncreature, nonland card, you gain 2 life."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "207"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fddb054f-0617-4afb-8ed1-a067f234f8e7.jpg?1783941050"

        ruling("2011-09-22", "If the revealed card is both a creature and a land (such as Dryad Arbor), you'll put a Saproling creature token and that card onto the battlefield.")
        ruling("2011-09-22", "If the card is not a land card, it will remain on top of your library.")
    }
}
