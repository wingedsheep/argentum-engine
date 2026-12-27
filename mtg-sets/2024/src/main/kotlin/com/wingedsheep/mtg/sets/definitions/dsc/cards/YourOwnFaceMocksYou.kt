package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val YourOwnFaceMocksYou = card("Your Own Face Mocks You") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, choose up to two target creatures your opponents control. For each one, create a token that's a copy of it. If you created fewer than two tokens this way, create a number of 4/4 colorless Scarecrow artifact creature tokens with vigilance equal to the difference."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        targets(TargetFilter.CreatureOpponentControls, count = 2, optional = true)
        effect = Effects.Pipeline {
            val creatures = gather(CardSource.ChosenTargets)
            val copies = forEachInCollectionAccumulating(creatures) {
                run(Effects.CreateTokenCopyOfTarget(EffectTarget.IterationEntity))
                CollectionSlot.CreatedTokens
            }
            run(Effects.CreateToken(
                count = DynamicAmounts.nonNegative(2 - copies.count),
                power = 4,
                toughness = 4,
                creatureTypes = setOf("Scarecrow"),
                artifactToken = true,
                keywords = setOf(Keyword.VIGILANCE)
            ))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "366"
        artist = "Dominik Mayer"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0f3acdc-6bd5-41c4-bd61-91a564e10c55.jpg?1783909530"
        ruling("2024-09-20", "If the copied creature has {X} in its mana cost, X is 0.")
        ruling("2024-09-20", "Any enters abilities of the copied creature will trigger when the token enters. Any \"as [this creature] enters\" or \"[this creature] enters with\" abilities of the copied creature will also work.")
        ruling("2024-09-20", "If the copied creature is copying something else, then the token enters as whatever that creature copied.")
        ruling("2024-09-20", "Each of the tokens created copies exactly what was printed on the original creature and nothing else (unless that creature is copying something else or is a token; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2024-09-20", "If the copied creature is a token, the token that's created copies the original characteristics of that token as stated by the effect that created that token.")
    }
}
