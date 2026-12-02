package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Arm with Aether
 * {2}{U}
 * Sorcery
 * Until end of turn, creatures you control gain "Whenever this creature deals damage to an opponent,
 * you may return target creature that player controls to its owner's hand."
 *
 * The group is locked in at resolution: `ForEachInGroup` grants the trigger to each creature you
 * control then, so creatures you gain control of later in the turn get nothing (ruling). The granted
 * trigger belongs to the creature, so its controller at damage time is "you" — a creature stolen
 * this turn that hits the original caster triggers and targets the caster's creature (ruling).
 * The trigger reads any damage, not just combat damage (`dealsDamage` with the default
 * `DamageType.Any`), and fires once per damaged opponent (no batching), so two opponents hit at
 * once trigger it twice (ruling).
 * "That player" is the damaged opponent ([Player.TriggeringPlayer]); "you may" is a resolution-time
 * yes/no (`optional = true`).
 */
val ArmWithAether = card("Arm with Aether") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Until end of turn, creatures you control gain \"Whenever this creature deals damage to an " +
        "opponent, you may return target creature that player controls to its owner's hand.\""

    val bounceOnDamage = grantedTriggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.Opponent)
        optional = true
        val creature = target(
            TargetFilter(
                GameObjectFilter.Creature.targetPlayerControls(
                    EffectTarget.PlayerRef(Player.TriggeringPlayer),
                ),
            ),
        )
        effect = Effects.ReturnToHand(creature)
        description = "Whenever this creature deals damage to an opponent, you may return target creature " +
            "that player controls to its owner's hand."
    }

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesYouControl,
            Effects.GrantTriggeredAbility(bounceOnDamage, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "28"
        artist = "Austin Hsu"
        flavorText = "\"Anything we can do to hurt the Phyrexian invaders is worth dying for.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0878b20-315d-49fa-a4d7-232ba1ed6b0d.jpg?1783941322"
        ruling(
            "2011-06-01",
            "Only creatures you control on the battlefield when Arm with Aether resolves gain the ability. " +
                "Creatures you gain control of later in the turn won't be affected.",
        )
        ruling(
            "2011-06-01",
            "The affected creatures keep the ability even if another player gains control of them that turn. " +
                "If such a creature deals damage to you, the ability will trigger, targeting a creature you control.",
        )
        ruling(
            "2011-06-01",
            "The granted ability triggers on all damage dealt by the creature to one of your opponents, not just combat damage.",
        )
        ruling(
            "2011-06-01",
            "In a multiplayer game, if an affected creature deals damage to two of your opponents simultaneously, " +
                "the ability will trigger twice.",
        )
    }
}
