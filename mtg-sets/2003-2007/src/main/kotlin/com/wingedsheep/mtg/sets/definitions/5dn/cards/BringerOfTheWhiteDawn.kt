package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BringerOfTheWhiteDawn = card("Bringer of the White Dawn") {
    manaCost = "{7}{W}{W}"
    colorIdentity = "WUBRG"
    typeLine = "Creature — Bringer"
    power = 5
    toughness = 5
    oracleText = "You may pay {W}{U}{B}{R}{G} rather than pay this spell's mana cost.\n" +
        "Trample\n" +
        "At the beginning of your upkeep, you may return target artifact card from your graveyard to the " +
        "battlefield."

    selfAlternativeCost = SelfAlternativeCost(ManaCost.parse("{W}{U}{B}{R}{G}"))

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val artifact = target(TargetFilter.ArtifactInYourGraveyard)
        effect = Effects.May(Effects.PutOntoBattlefieldFromGraveyard(artifact))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e5a7117-b1e2-46bd-873e-baf9d9fac009.jpg?1783944410"
    }
}
