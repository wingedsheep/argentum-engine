package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Demonspine Whip
 * {B}{R}
 * Artifact — Equipment
 * {X}: Equipped creature gets +X/+0 until end of turn.
 * Equip {1}
 *
 * The pump is an untargeted activated ability whose [EffectTarget.EquippedCreature] is read on
 * resolution — so the bonus goes to whatever the Whip is attached to then (or, if the Whip has left
 * the battlefield, the creature it was last attached to), matching the 2009-05-01 rulings.
 */
val DemonspineWhip = card("Demonspine Whip") {
    manaCost = "{B}{R}"
    colorIdentity = "BR"
    typeLine = "Artifact — Equipment"
    oracleText = "{X}: Equipped creature gets +X/+0 until end of turn.\n" +
        "Equip {1}"

    activatedAbility {
        cost = Costs.Mana("{X}")
        effect = Effects.ModifyStats(DynamicAmounts.xValue(), DynamicAmounts.fixed(0), EffectTarget.EquippedCreature)
        description = "{X}: Equipped creature gets +X/+0 until end of turn."
    }
    equipAbility("{1}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "39"
        artist = "Mark Hyzer"
        flavorText = "Using a spine to break a slave's back appeals to the Grixis sense of irony."
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ff5a4434-0d5e-4ba8-8d10-cba9b4db5713.jpg"
        ruling("2009-05-01", "When the first ability resolves, the +X/+0 bonus is given to the creature that Demonspine Whip is attached to at that time, regardless of what creature (if any) it was attached to when the ability was activated. If Demonspine Whip is on the battlefield but not attached to a creature at this time, no creature gets the bonus.")
        ruling("2009-05-01", "Once Demonspine Whip’s ability resolves and gives the +X/+0 bonus to a creature, that bonus stays with that creature for the rest of the turn even if Demonspine Whip moves to another creature or leaves the battlefield.")
        ruling("2009-05-01", "If Demonspine Whip is no longer on the battlefield by the time its first ability resolves, the game checks whether it was attached to a creature at the time it left the battlefield. If it was, that creature gets the +X/+0 bonus. If it wasn't, no creature gets the bonus.")
    }
}
