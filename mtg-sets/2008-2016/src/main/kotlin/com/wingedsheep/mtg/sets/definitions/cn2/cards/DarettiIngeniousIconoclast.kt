package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DarettiIngeniousIconoclast = card("Daretti, Ingenious Iconoclast") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Planeswalker — Daretti"
    oracleText = "+1: Create a 1/1 colorless Construct artifact creature token with defender.\n" +
        "−1: You may sacrifice an artifact. If you do, destroy target artifact or creature.\n" +
        "−6: Choose target artifact card in a graveyard or artifact on the battlefield. Create three tokens that are copies of it."

    startingLoyalty = 3

    loyaltyAbility(1) {
        description = "Create a 1/1 colorless Construct artifact creature token with defender."
        effect = Effects.CreateToken(
            power = 1, toughness = 1,
            colors = emptySet(), creatureTypes = setOf("Construct"),
            keywords = setOf(Keyword.DEFENDER), artifactToken = true
        )
    }

    loyaltyAbility(-1) {
        description = "You may sacrifice an artifact. If you do, destroy target artifact or creature."
        val t = target(TargetFilter.Artifact.or(TargetFilter.Creature))
        effect = Effects.MayPay(Effects.SacrificeOwn(GameObjectFilter.Artifact), then = Effects.Destroy(t))
    }

    loyaltyAbility(-6) {
        description = "Choose target artifact card in a graveyard or artifact on the battlefield. Create three tokens that are copies of it."
        val t = target(TargetFilter.Artifact.or(TargetFilter(GameObjectFilter.Artifact, zone = Zone.GRAVEYARD)))
        effect = Effects.CreateTokenCopyOfTarget(t, count = 3)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "74"
        artist = "Victor Adame Minguez"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad30aec2-cb67-4c92-9694-d33bef1884ee.jpg?1783937339"
        ruling("2016-08-23", "For the second ability, you choose the target artifact or creature as you activate the ability. You choose whether to sacrifice an artifact and which artifact to sacrifice as the ability resolves.")
        ruling("2016-08-23", "For the last ability, if you choose an artifact on the battlefield as the target, and that artifact is no longer on the battlefield as the ability tries to resolve, the ability won’t resolve and none of its effects will happen. You won’t get any tokens. This is true even if the card that represented that artifact is now in a graveyard. That card will be a different object than it was on the battlefield.")
    }
}
