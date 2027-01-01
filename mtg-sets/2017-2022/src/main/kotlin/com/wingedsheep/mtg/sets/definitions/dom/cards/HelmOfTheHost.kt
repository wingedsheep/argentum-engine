package com.wingedsheep.mtg.sets.definitions.dom.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Helm of the Host
 * {4}
 * Legendary Artifact — Equipment
 * At the beginning of combat on your turn, create a token that's a copy of equipped
 * creature, except the token isn't legendary. That token gains haste.
 * Equip {5}
 *
 * Haste is granted to the token rather than copied onto it: a copy of the token doesn't have it.
 */
val HelmOfTheHost = card("Helm of the Host") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Equipment"
    oracleText = "At the beginning of combat on your turn, create a token that's a copy of equipped creature, except the token isn't legendary. That token gains haste.\nEquip {5}"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.CreateTokenCopyOfTarget(
            EffectTarget.EquippedCreature,
            removedSupertypes = setOf(Supertype.LEGENDARY)
        ) then Effects.ForEachInCollection(
            CollectionSlot.CreatedTokens,
            Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity, Duration.Permanent)
        )
    }

    equipAbility("{5}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "217"
        artist = "Igor Kieryluk"
        flavorText = "Forged out of flowstone for the queen of Vesuva."
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d65d20c-09e5-4139-838b-7e0e48eb2b2b.jpg?1666094567"
    }
}
