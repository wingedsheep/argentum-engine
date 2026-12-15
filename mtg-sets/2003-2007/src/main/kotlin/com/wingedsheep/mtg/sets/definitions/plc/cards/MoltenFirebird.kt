package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Molten Firebird — Planar Chaos #117
 * {4}{R} · Creature — Phoenix · 2/2 · Rare
 *
 * Flying
 * When this creature dies, return it to the battlefield under its owner's control at the
 * beginning of the next end step and you skip your next draw step.
 * {4}{R}: Exile this creature.
 *
 * Only the return is delayed: the dies trigger schedules a next-end-step trigger that moves the
 * card from the graveyard (Phytotitan's / The Scarab God's shape — a card put onto the
 * battlefield from a graveyard enters under its owner's control, and one that has left the
 * graveyard by then stays where it is), and on the same resolution arms the one-shot
 * draw-step skip for the trigger's controller — the player who controlled the Firebird when it
 * died — so the skip happens whether or not the Firebird ever comes back (ruling).
 */
val MoltenFirebird = card("Molten Firebird") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phoenix"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "When this creature dies, return it to the battlefield under its owner's control at the " +
        "beginning of the next end step and you skip your next draw step.\n" +
        "{4}{R}: Exile this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Effects.Move(EffectTarget.Self, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD),
        ) then Effects.SkipNextStepOrPhase(TurnPart.DRAW_STEP, EffectTarget.Controller)
        description = "When this creature dies, return it to the battlefield under its owner's " +
            "control at the beginning of the next end step and you skip your next draw step."
    }

    activatedAbility {
        cost = Costs.Mana("{4}{R}")
        effect = Effects.Exile(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "117"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dddda66c-2df4-452e-8eca-7e100213fd98.jpg?1783943143"
        ruling(
            "2007-02-01",
            "The player who controlled Molten Firebird when it was put into a graveyard will skip their " +
                "next draw step even if Molten Firebird is returned to the battlefield under a different " +
                "player’s control (because it’s owned by someone else) or isn’t returned to the battlefield " +
                "at all (because it left the graveyard before the end of the turn, for example)."
        )
        ruling("2007-02-01", "The second ability can be activated only if Molten Firebird is on the battlefield.")
    }
}
