package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UugguuTheOmniplasm = card("Uugguu, the Omniplasm") {
    manaCost = "{B}{G}{U}"
    colorIdentity = "UBG"
    typeLine = "Legendary Creature — Ooze"
    power = 2
    toughness = 2
    oracleText = "Whenever another nontoken Ooze creature you control dies, create two tokens that are copies of " +
        "that creature, except they're 2/2 and they aren't legendary."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl().withSubtype("Ooze").nontoken()).dies()
        effect = Effects.CreateTokenCopyOfTarget(
            EffectTarget.TriggeringEntity,
            count = 2,
            overridePower = 2, overrideToughness = 2,
            removedSupertypes = setOf(Supertype.LEGENDARY)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "54"
        artist = "Franz Vohwinkel"
        flavorText = "It doesn't hunt. It doesn't hunger. It simply waits as all oozes eventually find their way back to it."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/caa3e9e4-e1d9-4896-9a66-493e7446aca0.jpg?1792741800"
    }
}
