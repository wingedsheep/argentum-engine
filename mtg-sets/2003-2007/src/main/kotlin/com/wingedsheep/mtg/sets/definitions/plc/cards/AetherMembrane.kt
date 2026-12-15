package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Aether Membrane
 * {1}{R}{R}
 * Creature — Wall
 * 0/5
 * Defender; reach
 * Whenever this creature blocks a creature, return that creature to its owner's hand at end of combat.
 *
 * The filtered `blocks` trigger fires once per blocked attacker with that attacker as
 * `TriggeringEntity`; a delayed end-of-combat trigger bounces it. `fromZone = BATTLEFIELD` keeps the
 * return from reaching a creature that died or otherwise left combat (the 2007 ruling); the delayed
 * trigger doesn't care whether Aether Membrane is still around.
 */
val AetherMembrane = card("Aether Membrane") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Wall"
    power = 0
    toughness = 5
    oracleText = "Defender; reach (This creature can block creatures with flying.)\n" +
        "Whenever this creature blocks a creature, return that creature to its owner's hand at end of combat."

    keywords(Keyword.DEFENDER, Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.blocks(GameObjectFilter.Creature)
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.Move(EffectTarget.TriggeringEntity, Zone.HAND, fromZone = Zone.BATTLEFIELD),
        )
        description = "Whenever this creature blocks a creature, return that creature to its owner's hand " +
            "at end of combat."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "93"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/7767264f-926f-48eb-a5a1-c56b027e645f.jpg?1783943150"
        ruling("2007-02-01", "The blocked creature is returned to its owner's hand at end of combat only if the blocked creature is still on the battlefield. It doesn't matter whether Aether Membrane is on the battlefield.")
    }
}
