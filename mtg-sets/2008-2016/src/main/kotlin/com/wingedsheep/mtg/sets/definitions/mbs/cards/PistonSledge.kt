package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Piston Sledge — Mirrodin Besieged #124
 * {3} · Artifact — Equipment
 *
 * When this Equipment enters, attach it to target creature you control.
 * Equipped creature gets +3/+1.
 * Equip—Sacrifice an artifact.
 *
 * "Equip—Sacrifice an artifact" is a non-mana equip cost, hand-rolled with `isEquipAbility = true`
 * like Demonmail Hauberk. The cost may sacrifice Piston Sledge itself (legal per the rules; the
 * ability then does nothing), so it is `Costs.Sacrifice`, not `SacrificeAnother`.
 */
val PistonSledge = card("Piston Sledge") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "When this Equipment enters, attach it to target creature you control.\n" +
        "Equipped creature gets +3/+1.\n" +
        "Equip—Sacrifice an artifact."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(TargetFilter.Creature.youControl())
        effect = Effects.AttachEquipment(creature)
    }

    staticAbility {
        ability = ModifyStats(3, 1, Filters.EquippedCreature)
    }

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Artifact)
        isEquipAbility = true
        timing = TimingRule.SorcerySpeed
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.AttachEquipment(creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "124"
        artist = "Pete Venters"
        flavorText = "Only the goblins could make a simple machine so complex."
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cf6a88da-0b51-42d1-aa63-8c4b5e5c03c3.jpg?1783941365"
    }
}
