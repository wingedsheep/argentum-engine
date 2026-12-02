package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Cathedral Membrane
 * {1}{W/P}
 * Artifact Creature — Phyrexian Wall
 * 0/3
 * ({W/P} can be paid with either {W} or 2 life.)
 * Defender
 * When this creature dies during combat, it deals 6 damage to each creature it blocked this combat.
 *
 * "During combat" is a trigger-time restriction (any player's combat phase — the Membrane blocks on
 * the opponent's turn), so the ruling's "no matter why it's put into a graveyard during the combat
 * phase" holds. "Each creature it blocked this combat" reads the attackers' combat-scoped block
 * record, which outlives the Membrane leaving the battlefield and either creature being removed
 * from combat; the damage comes from the Membrane's last-known information.
 */
val CathedralMembrane = card("Cathedral Membrane") {
    manaCost = "{1}{W/P}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Phyrexian Wall"
    power = 0
    toughness = 3
    oracleText = "({W/P} can be paid with either {W} or 2 life.)\nDefender\n" +
        "When this creature dies during combat, it deals 6 damage to each creature it blocked this combat."

    keywords(Keyword.DEFENDER)

    triggeredAbility {
        trigger = Triggers.self.dies()
        triggerRestriction = Conditions.IsInPhase(Phase.COMBAT, yoursOnly = false)
        effect = Patterns.Group.dealDamageToAll(
            6,
            GroupFilter(GameObjectFilter.Creature.wasBlockedByThisCombat(EffectTarget.Self))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "5"
        artist = "Richard Whitters"
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07592731-68be-4218-bb2c-c2523c5a27f1.jpg?1783941327"
    }
}
