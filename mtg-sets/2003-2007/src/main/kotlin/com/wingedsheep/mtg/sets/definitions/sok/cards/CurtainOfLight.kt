package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CurtainOfLight = card("Curtain of Light") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Cast this spell only during combat after blockers are declared.\n" +
        "Target unblocked attacking creature becomes blocked. (This spell works on creatures that can't be blocked.)\n" +
        "Draw a card."

    spell {
        castOnlyIf(Conditions.IsInStep(
            Step.DECLARE_BLOCKERS, Step.FIRST_STRIKE_COMBAT_DAMAGE, Step.COMBAT_DAMAGE, Step.END_COMBAT,
            yoursOnly = false
        ))
        val attacker = target(TargetFilter.AttackingCreature.unblocked())
        effect = Effects.BecomeBlocked(attacker) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "6"
        artist = "Chippy"
        flavorText = "\"Paint gold upon the wind, Shape the wind into a shield, And vanish behind the brightness.\"\n—Snow-Fur, kitsune poet"
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc382831-e338-49bd-a37f-931bf611b165.jpg?1783944172"
        ruling("2005-06-01", "An attacking unblocked creature exists from the time the defending player chooses not to block that creature until the combat phase ends. Curtain of Light doesn’t have any legal targets outside of the combat phase.")
        ruling("2005-06-01", "Curtain of Light does trigger bushido abilities.")
        ruling("2005-06-01", "Curtain of Light isn’t particularly effective against creatures with trample. Since the creature with trample has no blocker to assign damage to, all the damage will be assigned to the defending player.")
        ruling("2013-09-20", "If a turn has multiple combat phases, this spell can be cast during any of them as long as it’s after the beginning of that phase’s Declare Blockers Step.")
    }
}
