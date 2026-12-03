package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Flensermite — Mirrodin Besieged #41
 * {1}{B} · Creature — Phyrexian Gremlin · 1/1
 *
 * Infect
 * Lifelink
 *
 * Infect damage is still damage, so lifelink gains life from it (covered by the engine's InfectTest).
 */
val Flensermite = card("Flensermite") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Gremlin"
    power = 1
    toughness = 1
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "Lifelink (Damage dealt by this creature also causes you to gain that much life.)"

    keywords(Keyword.INFECT, Keyword.LIFELINK)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "41"
        artist = "Dave Allsop"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/0017de60-ee1c-4675-b04e-cdfa2c2a596e.jpg?1783941385"
    }
}
