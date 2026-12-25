package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Paroxysm = card("Paroxysm") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "At the beginning of the upkeep of enchanted creature's controller, that player reveals the top " +
        "card of their library. If that card is a land card, destroy that creature. Otherwise, it gets " +
        "+3/+3 until end of turn."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, Player.TriggeringPlayer), revealed = true)
            run(Effects.If(
                whenMatches(top, GameObjectFilter.Land),
                Effects.Destroy(EffectTarget.EnchantedCreature),
                Effects.ModifyStats(3, 3, EffectTarget.EnchantedCreature)
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "Scott Kirschner"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/53320321-4f02-40ee-8171-2375b1d4ed66.jpg?1783946510"
        ruling("2004-10-04", "The ability is not optional.")
    }
}
