package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Last Laugh — Torment #68
 * {2}{B}{B} · Enchantment
 *
 * Whenever a permanent other than this enchantment is put into a graveyard from the battlefield,
 * this enchantment deals 1 damage to each creature and each player.
 * When no creatures are on the battlefield, sacrifice this enchantment.
 *
 * The first ability triggers once for each permanent, tokens and lands included, whoever controls
 * it, and also for those that leave at the same time as this enchantment (CR 603.10a). The two
 * damage steps stay adjacent so the engine deals them as one simultaneous instruction.
 *
 * The second is a state trigger (CR 603.8), not an intervening "if": a creature that arrives while
 * it is on the stack doesn't save the enchantment.
 */
val LastLaugh = card("Last Laugh") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever a permanent other than this enchantment is put into a graveyard from the " +
        "battlefield, this enchantment deals 1 damage to each creature and each player.\n" +
        "When no creatures are on the battlefield, sacrifice this enchantment."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Permanent).dies()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature),
            Effects.DealDamage(1, EffectTarget.IterationEntity),
        ) then
            Effects.ForEachPlayer(Player.Each, Effects.DealDamage(1, EffectTarget.Controller))
        description = "Whenever a permanent other than this enchantment is put into a graveyard from the " +
            "battlefield, this enchantment deals 1 damage to each creature and each player."
    }

    stateTriggeredAbility {
        condition = Conditions.NoCreaturesOnBattlefield
        effect = Effects.SacrificeTarget(EffectTarget.Self)
        description = "When no creatures are on the battlefield, sacrifice this enchantment."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "John Matson"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d4c05f2a-b844-42b3-af91-65694b4211dd.jpg?1783945155"
    }
}
