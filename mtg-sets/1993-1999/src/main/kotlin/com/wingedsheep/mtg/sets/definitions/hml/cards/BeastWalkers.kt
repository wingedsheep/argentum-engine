package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BeastWalkers = card("Beast Walkers") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "WG"
    typeLine = "Creature — Human Beast Soldier"
    power = 2
    toughness = 2
    oracleText = "{G}: This creature gains banding until end of turn. (Any creatures with banding, and up to one " +
        "without, can attack in a band. Bands are blocked as a group. If any creatures with banding you " +
        "control are blocking or being blocked by a creature, you divide that creature's combat damage, " +
        "not its controller, among any of the creatures it's being blocked by or is blocking.)"

    activatedAbility {
        cost = Costs.Mana("{G}")
        effect = Effects.GrantKeyword(Keyword.BANDING, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Heather Hudson"
        flavorText = "\"The Beast Walkers do a great service to Aysen. As humans or as beasts, their heart is yet to Serra true.\"\n—Baris, Serra Inquisitor"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/99b42f6c-5c7e-4ba8-b0fb-ac8564aaf825.jpg?1783947303"
        ruling("2009-10-01", "If a creature in combat has banding, its controller assigns damage for creatures blocking or blocked by it.")
        ruling("2008-10-01", "If a creature with banding attacks, it can team up with any number of other attacking creatures with banding (and up to one nonbanding creature) and attack as a unit called a \"band.\" The band can be blocked by any creature that could block a single creature in the band. Blocking any creature in a band blocks the entire band. If a creature with banding is blocked, the attacking player chooses how the blockers' damage is assigned.")
        ruling("2008-10-01", "A maximum of one nonbanding creature can join an attacking band no matter how many creatures with banding are in it.")
        ruling("2008-10-01", "Creatures in the same band must all attack the same player or planeswalker.")
    }
}
