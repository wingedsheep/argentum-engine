package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Shunt — Darksteel #68 (canonical printing)
 * {1}{R}{R} · Instant
 *
 * Change the target of target spell with a single target.
 *
 * Swerve's shape: "with a single target" is the targeting restriction `withSingleTarget()`, and
 * [Effects.ChangeTarget] asks for the new target on resolution — leaving it unchanged when there
 * is no other legal target (ruling).
 */
val Shunt = card("Shunt") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Change the target of target spell with a single target."

    spell {
        target(TargetFilter.SpellOnStack.withSingleTarget())
        effect = Effects.ChangeTarget()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Greg Hildebrandt"
        flavorText = "\"You might want to work on your aim.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44ee290e-c22b-4fad-bf99-0630a2b89d68.jpg?1783944438"
        ruling("2007-07-15", "If a spell targets multiple things, you can't target it with Shunt, even if all but one of those targets has become illegal.")
        ruling("2007-07-15", "If a spell targets the same player or object multiple times, you can't target it with Shunt.")
        ruling("2004-10-04", "You can't make a spell which is on the stack target itself.")
        ruling("2004-10-04", "You choose the spell to target on announcement, but you pick the new target for that spell on resolution.")
        ruling("2004-10-04", "If there is no other legal target for the spell, this does not change the target.")
        ruling("2004-10-04", "This only targets the spell being changed, not the original or new target of the spell it is affecting.")
    }
}
