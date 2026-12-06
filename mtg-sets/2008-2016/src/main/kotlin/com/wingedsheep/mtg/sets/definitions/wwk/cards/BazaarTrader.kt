package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.dsl.Targets

/**
 * Bazaar Trader {1}{R} — Creature — Goblin 1/1.
 *
 * "{T}: Target player gains control of target artifact, creature, or land you control."
 *
 * The control change has no duration (`Duration.Permanent`). Targeting yourself and a permanent you
 * only hold temporarily (Act of Treason) still creates a new, lasting control effect, so you keep
 * it after the temporary one ends — `GiveControlToTargetPlayerExecutor` adds the effect whenever the
 * new controller isn't the permanent's default one.
 */
val BazaarTrader = card("Bazaar Trader") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 1
    toughness = 1
    oracleText = "{T}: Target player gains control of target artifact, creature, or land you control."

    activatedAbility {
        cost = Costs.Tap
        val player = target(Targets.Player)
        val permanent = target(
            TargetFilter((GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land).youControl())
        )
        effect = Effects.GiveControl(permanent = permanent, newController = player)
        description = "Target player gains control of target artifact, creature, or land you control."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/9235ef13-a363-4cab-b69d-39093a621a5c.jpg?1783942051"

        ruling(
            "2010-03-01",
            "This effect has no duration. The targeted player retains control of the targeted permanent until " +
                "the game ends, the permanent leaves the battlefield, or an effect causes someone else to gain " +
                "control of it."
        )
        ruling(
            "2010-03-01",
            "If either the targeted player or the targeted permanent is an illegal target by the time the " +
                "ability resolves, the ability does nothing. The player won't gain control of the permanent."
        )
        ruling(
            "2010-03-01",
            "You may target yourself with Bazaar Trader's ability. Normally, this won't have any visible effect. " +
                "However, the ability would override an effect with a limited duration that gave you control of a " +
                "permanent. For example, if you temporarily gained control of a creature with Act of Treason, " +
                "targeting yourself and that creature with Bazaar Trader's ability would then cause you to gain " +
                "control of the creature indefinitely."
        )
    }
}
