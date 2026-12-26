package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Dehydration — Mercadian Masques #73
 * {3}{U} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature doesn't untap during its controller's untap step.
 *
 * Sleep Magic's lock without the tap-on-entry or the release: a [GrantKeyword] of
 * [AbilityFlag.DOESNT_UNTAP] onto the enchanted creature. It only bites on a creature that is
 * already tapped (typically after it attacked).
 */
val Dehydration = card("Dehydration") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature (Target a creature as you cast this. This card enters attached to that creature.)\n" +
        "Enchanted creature doesn't untap during its controller's untap step."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "73"
        artist = "Val Mayerik"
        flavorText = "\"You say Saprazzo is a city built on water? I hope they have enough to wash the dust from my throat.\"\n—Sisay"
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2c9e4043-e7a6-4c68-aa03-ef2f88e46451.jpg?1783945968"
    }
}
