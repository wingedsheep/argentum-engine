package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BasaltGolem = card("Basalt Golem") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 2
    toughness = 4
    oracleText = "This creature can't be blocked by artifact creatures.\n" +
        "Whenever this creature becomes blocked by a creature, that creature's controller sacrifices it at " +
        "end of combat. If the player does, they create a 0/2 colorless Wall artifact creature token with " +
        "defender."

    staticAbility { ability = CantBeBlockedBy(GameObjectFilter.ArtifactCreature) }

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked(by = GameObjectFilter.Creature)
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            watchedTarget = EffectTarget.TriggeringEntity,
            effect = Effects.IfYouDo(
                action = Effects.SacrificeTarget(EffectTarget.TriggeringEntity, sacrificedByItsController = true),
                successCriterion = SuccessCriterion.PermanentsSacrificed,
                then = Effects.CreateToken(
                    power = 0,
                    toughness = 2,
                    creatureTypes = setOf("Wall"),
                    artifactToken = true,
                    keywords = setOf(Keyword.DEFENDER),
                    controller = EffectTarget.ControllerOfTriggeringEntity
                )
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "294"
        artist = "Scott Kirschner"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5ff538f9-10b4-4327-aea6-a86759daf488.jpg?1783947045"
        ruling("2005-11-01", "The token creature is put onto the battlefield at the end of combat only if the blocking creature is sacrificed during the resolution of the triggered ability.")
    }
}
