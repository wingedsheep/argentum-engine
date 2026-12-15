package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Jedit Ojanen of Efrava — Planar Chaos #131
 * {3}{G}{G}{G} · Legendary Creature — Cat Warrior · 5/5
 *
 * Forestwalk
 * Whenever Jedit Ojanen attacks or blocks, create a 2/2 green Cat Warrior creature token with forestwalk.
 *
 * "Attacks or blocks" is two triggers sharing one effect (Savvy Hunter's shape). The token art is
 * Commander 2017's Cat Warrior — the forestwalk token Jedit's C17 reprint makes; Planar Chaos
 * printed no tokens.
 */
private val catWarriorToken = Effects.CreateToken(
    power = 2,
    toughness = 2,
    colors = setOf(Color.GREEN),
    creatureTypes = setOf("Cat", "Warrior"),
    keywords = setOf(Keyword.FORESTWALK),
    imageUri = "https://cards.scryfall.io/normal/front/2/9/29c4e4f2-0040-4490-b357-660d729ad9cc.jpg?1783935828",
)

val JeditOjanenOfEfrava = card("Jedit Ojanen of Efrava") {
    manaCost = "{3}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Cat Warrior"
    power = 5
    toughness = 5
    oracleText = "Forestwalk (This creature can't be blocked as long as defending player controls a Forest.)\n" +
        "Whenever Jedit Ojanen attacks or blocks, create a 2/2 green Cat Warrior creature token with forestwalk."

    keywords(Keyword.FORESTWALK)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = catWarriorToken
        description = "Whenever Jedit Ojanen attacks, create a 2/2 green Cat Warrior creature token with forestwalk."
    }

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = catWarriorToken
        description = "Whenever Jedit Ojanen blocks, create a 2/2 green Cat Warrior creature token with forestwalk."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "131"
        artist = "Carl Critchlow"
        flavorText = "The cat warriors recognized this Jedit's face, but not his fierce loyalty to Efrava."
        imageUri = "https://cards.scryfall.io/normal/front/1/6/1685676c-19be-4220-993f-494c53f60499.jpg?1783943141"
        ruling("2007-02-01", "If Jedit Ojanen of Efrava attacks or blocks and a token is created, it will be too late for that token to be declared as an attacker (if it somehow gets haste) or a blocker during that combat phase.")
    }
}
