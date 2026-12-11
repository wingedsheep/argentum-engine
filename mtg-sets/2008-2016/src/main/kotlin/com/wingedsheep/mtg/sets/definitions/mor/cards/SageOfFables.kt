package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Sage of Fables — Morningtide #47
 * {2}{U} · Creature — Merfolk Wizard · 2/2
 *
 * Each other Wizard creature you control enters with an additional +1/+1 counter on it.
 * {2}, Remove a +1/+1 counter from a creature you control: Draw a card.
 *
 * The first line is Bramblewood Paragon's `otherOnly` [EntersWithCounters] replacement narrowed to
 * Wizard creatures — a non-creature Wizard gets nothing, `otherOnly` keeps the Sage (itself a Wizard)
 * from countering its own entry, and a Wizard entering simultaneously with it gets nothing (ruling).
 * The second is Zameck Guildmage's remove-a-+1/+1-counter-from-a-creature-you-control cost.
 */
val SageOfFables = card("Sage of Fables") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Wizard"
    power = 2
    toughness = 2
    oracleText = "Each other Wizard creature you control enters with an additional +1/+1 counter on it.\n" +
        "{2}, Remove a +1/+1 counter from a creature you control: Draw a card."

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            count = 1,
            otherOnly = true,
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Creature.withSubtype(Subtype.WIZARD).youControl(),
                to = Zone.BATTLEFIELD,
            ),
        )
    )

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}"),
            Costs.RemovePlusOnePlusOneCounters(GameObjectFilter.Creature.youControl(), 1),
        )
        effect = Effects.DrawCards(1)
        description = "Draw a card."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "47"
        artist = "Shelly Wan"
        flavorText = "\"There is no secret that cannot be sold.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/7/37b3e46e-7a65-4c2a-989b-b626b20e1b14.jpg?1783942796"
        ruling(
            "2008-04-01",
            "If a Wizard would normally enter with a certain number of +1/+1 counters on it, it " +
                "enters with that many +1/+1 counters plus one on it instead. If a Wizard would " +
                "normally enter with no +1/+1 counters on it, it enters with one +1/+1 counter on it instead."
        )
        ruling(
            "2008-04-01",
            "The effects from more than one Sage of Fables are cumulative. That is, if you have two " +
                "Sage of Fables on the battlefield, Wizard creatures you control enter with two " +
                "additional +1/+1 counters on them."
        )
        ruling(
            "2008-04-01",
            "The creature gets the counter if it would enter under your control. It doesn't matter " +
                "who owns the creature or what zone it enters from (such as your opponent's " +
                "graveyard, for example)."
        )
        ruling(
            "2008-04-01",
            "If Sage of Fables enters at the same time as another Wizard (due to Living End, for " +
                "example), that creature doesn't get a +1/+1 counter."
        )
    }
}
