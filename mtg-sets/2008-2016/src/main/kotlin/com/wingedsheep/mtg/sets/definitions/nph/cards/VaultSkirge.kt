package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Vault Skirge
 * {1}{B/P}
 * Artifact Creature — Phyrexian Imp
 * 1/1
 * ({B/P} can be paid with either {B} or 2 life.)
 * Flying
 * Lifelink (Damage dealt by this creature also causes you to gain that much life.)
 */
val VaultSkirge = card("Vault Skirge") {
    manaCost = "{1}{B/P}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Phyrexian Imp"
    power = 1
    toughness = 1
    oracleText = "({B/P} can be paid with either {B} or 2 life.)\n" +
        "Flying\n" +
        "Lifelink (Damage dealt by this creature also causes you to gain that much life.)"

    keywords(Keyword.FLYING, Keyword.LIFELINK)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "76"
        artist = "Brad Rigney"
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f254239c-c07a-4c41-98f7-8f4de539c73e.jpg?1783941310"
    }
}
