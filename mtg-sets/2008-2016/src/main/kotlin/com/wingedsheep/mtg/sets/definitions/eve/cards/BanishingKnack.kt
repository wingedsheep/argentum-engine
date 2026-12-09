package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Banishing Knack
 * {U}
 * Instant
 * Until end of turn, target creature gains "{T}: Return target nonland permanent to its owner's hand."
 */
val BanishingKnack = card("Banishing Knack") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Until end of turn, target creature gains \"{T}: Return target nonland permanent to its owner's hand.\""

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantActivatedAbility(
            ability = ActivatedAbility(
                id = AbilityId.next(),
                cost = Costs.Tap,
                effect = Effects.ReturnToHand(EffectTarget.BoundVariable("target")),
                targetRequirements = listOf(
                    TargetObject(filter = TargetFilter.NonlandPermanent, id = "target")
                )
            ),
            target = creature
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "17"
        artist = "Howard Lyon"
        flavorText = "Suddenly he realized that everything was connected by invisible strings, strings that could be pulled—or cut."
        imageUri = "https://cards.scryfall.io/normal/front/3/7/371a769a-ddae-47f6-b2c2-957de5c18417.jpg?1783942692"
        ruling("2008-08-01", "The targeted creature's controller, not Banishing Knack's controller, is the one who can activate the creature's new ability.")
        ruling("2008-08-01", "\"Summoning sickness\" applies. The new ability can't be activated unless the targeted creature has been under its controller's control since the beginning of that player's most recent turn or it has haste.")
    }
}
