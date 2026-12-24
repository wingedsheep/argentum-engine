package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val BenalishInfantry = card("Benalish Infantry") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 3
    oracleText = "Banding (Any creatures with banding, and up to one without, can attack in a band. Bands are " +
        "blocked as a group. If any creatures with banding you control are blocking or being blocked by a " +
        "creature, you divide that creature's combat damage, not its controller, among any of the " +
        "creatures it's being blocked by or is blocking.)"

    keywords(Keyword.BANDING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "8"
        artist = "Dan Frazier"
        flavorText = "\"My favorite part of getting into the infantry was getting out again.\"\n—Gerrard of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8472303-b8ee-402b-a9ea-49abe2e01152.jpg?1783946749"
        ruling("2009-10-01", "If a creature in combat has banding, its controller assigns damage for creatures blocking or blocked by it.")
        ruling("2008-10-01", "If a creature with banding attacks, it can team up with any number of other attacking creatures with banding (and up to one nonbanding creature) and attack as a unit called a \"band.\" The band can be blocked by any creature that could block a single creature in the band. Blocking any creature in a band blocks the entire band. If a creature with banding is blocked, the attacking player chooses how the blockers' damage is assigned.")
        ruling("2008-10-01", "A maximum of one nonbanding creature can join an attacking band no matter how many creatures with banding are in it.")
        ruling("2008-10-01", "Creatures in the same band must all attack the same player or planeswalker.")
    }
}
