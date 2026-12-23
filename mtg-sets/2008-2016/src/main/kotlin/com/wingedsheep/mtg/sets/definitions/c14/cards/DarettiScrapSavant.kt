package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DarettiScrapSavant = card("Daretti, Scrap Savant") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Planeswalker — Daretti"
    oracleText = "+2: Discard up to two cards, then draw that many cards.\n" +
        "−2: Sacrifice an artifact. If you do, return target artifact card from your graveyard to the " +
        "battlefield.\n" +
        "−10: You get an emblem with \"Whenever an artifact is put into your graveyard from the " +
        "battlefield, return that card to the battlefield at the beginning of the next end step.\"\n" +
        "Daretti, Scrap Savant can be your commander."

    startingLoyalty = 3

    loyaltyAbility(+2) {
        effect = Patterns.Hand.discardUpToThenDraw(2)
        description = "Discard up to two cards, then draw that many cards."
    }

    loyaltyAbility(-2) {
        val artifact = target(TargetFilter.ArtifactInYourGraveyard)
        effect = Effects.IfYouDo(
            action = Effects.SacrificeOwn(GameObjectFilter.Artifact),
            then = Effects.Move(artifact, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD),
            successCriterion = SuccessCriterion.PermanentsSacrificed,
        )
        description = "Sacrifice an artifact. If you do, return target artifact card from your graveyard to the battlefield."
    }

    loyaltyAbility(-10) {
        val emblem = "Whenever an artifact is put into your graveyard from the battlefield, " +
            "return that card to the battlefield at the beginning of the next end step."
        effect = Effects.CreateGlobalTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.a(GameObjectFilter.Artifact.ownedByYou()).dies()
                effect = Effects.CreateDelayedTrigger(
                    step = Step.END,
                    effect = Effects.Move(EffectTarget.TriggeringEntity, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD),
                )
                description = emblem
            },
            descriptionOverride = emblem,
            emblem = true,
        )
        description = "You get an emblem with \"$emblem\""
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "33"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cda40e31-ba99-4565-ad92-7c687ff44bd9.jpg?1783938867"
        ruling("2014-11-07", "The ability of Daretti’s emblem will return the artifact card only if it’s still in your graveyard when the delayed triggered ability resolves at the beginning of the next end step. If the artifact card left your graveyard before that point (even if it was put back into your graveyard), the ability won’t return it to the battlefield.")
        ruling("2014-11-07", "You choose which artifact to sacrifice as the second ability resolves. You must sacrifice an artifact if you control at least one at that time. For example, if you control two artifacts when you activate the second ability, but the artifact you intended to sacrifice is destroyed in response, you must sacrifice the other artifact as the ability resolves.")
        ruling("2014-11-07", "You may choose to discard zero cards as the first ability resolves. In that case, you won’t draw any cards.")
    }
}
