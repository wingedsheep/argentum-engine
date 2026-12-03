package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Concussive Bolt
 * {3}{R}{R}
 * Sorcery
 * Concussive Bolt deals 4 damage to target player or planeswalker.
 * Metalcraft — If you control three or more artifacts, creatures controlled by that player or by
 * that planeswalker's controller can't block this turn.
 *
 * Metalcraft is checked once, as the spell resolves ([Effects.If]). The "can't block" group is live
 * for the rest of the turn (ruling: the affected set isn't locked in), the same shape as Mark for
 * Death; the recipient-or-its-controller filter is Chandra's Fury's.
 */
val ConcussiveBolt = card("Concussive Bolt") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Concussive Bolt deals 4 damage to target player or planeswalker.\n" +
        "Metalcraft — If you control three or more artifacts, creatures controlled by that player or by " +
        "that planeswalker's controller can't block this turn."

    spell {
        val recipient = target(Targets.PlayerOrPlaneswalker)
        val creatures = GameObjectFilter.Creature.targetPlayerControls(recipient) or
            GameObjectFilter.Creature.targetPlayerControls(EffectTarget.TargetController)
        effect = Effects.DealDamage(4, recipient) then Effects.If(
            Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact),
            Effects.CantBlockGroup(GroupFilter(creatures))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "60"
        artist = "Johann Bodin"
        flavorText = "Shock one, awe the rest."
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41b68e85-a381-441d-aa18-491f9e202a10.jpg?1783941380"
        ruling("2011-06-01", "The number of artifacts you control is checked only once: when Concussive Bolt resolves. If you don't control three or more artifacts at that time, creatures will be able to block that turn, even if you gain control of more artifacts later in the turn.")
        ruling("2011-06-01", "If the player is an illegal target when Concussive Bolt resolves, the spell won't resolve. None of its effects will happen, even if you control three or more artifacts.")
        ruling("2011-06-01", "If you controlled three or more artifacts as Concussive Bolt resolved, the targeted player won't be able to block with any creatures this turn. That is, the set of affected creatures isn't locked in as the spell resolves.")
    }
}
