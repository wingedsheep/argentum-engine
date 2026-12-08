package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Banewasp Affliction — Shards of Alara #65
 * {1}{B} · Enchantment — Aura
 *
 * Enchant creature
 * When enchanted creature dies, that creature's controller loses life equal to its toughness.
 *
 * Creature Bond's shape with life loss instead of damage. The toughness and the controller are
 * the dying creature's last-known values, read off the zone-change trigger context by
 * [DynamicAmounts.triggeringToughness] and [EffectTarget.ControllerOfTriggeringEntity].
 */
val BanewaspAffliction = card("Banewasp Affliction") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When enchanted creature dies, that creature's controller loses life equal to its toughness."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.LoseLife(DynamicAmounts.triggeringToughness(), EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "65"
        artist = "Dave Allsop"
        flavorText = "The consuming undeath of Grixis terrifies the survivors of Vithia, but its fauna is just as fearsome."
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fef85030-d591-407d-8045-c595326dd6fa.jpg?1783942569"
        ruling(
            "2008-10-01",
            "The player who loses life is the player who controlled the creature when it was put into a graveyard. " +
                "This may not be the player whose graveyard it was put into. That player loses life equal to the " +
                "creature's toughness as it last existed on the battlefield."
        )
    }
}
