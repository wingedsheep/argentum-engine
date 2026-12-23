package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val KjeldoranEscort = card("Kjeldoran Escort") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 3
    oracleText = "Banding (Any creatures with banding, and up to one without, can attack in a band. Bands are " +
        "blocked as a group. If any creatures with banding you control are blocking or being blocked by a " +
        "creature, you divide that creature's combat damage, not its controller, among any of the " +
        "creatures it's being blocked by or is blocking.)"

    keywords(Keyword.BANDING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "7a"
        artist = "Bryon Wackwitz"
        flavorText = "\"We willingly trade with Kjeldor, but the peace we build must come from both our lands.\"\n—Lovisa Coldeyes, Balduvian Chieftain"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0fd7536a-5417-4de0-9a48-82a5f82d9af4.jpg?1783947203"
        ruling("2009-10-01", "If a creature in combat has banding, its controller assigns damage for creatures blocking or blocked by it.")
        ruling("2008-10-01", "If a creature with banding attacks, it can team up with any number of other attacking creatures with banding (and up to one nonbanding creature) and attack as a unit called a \"band.\" The band can be blocked by any creature that could block a single creature in the band. Blocking any creature in a band blocks the entire band. If a creature with banding is blocked, the attacking player chooses how the blockers' damage is assigned.")
        ruling("2008-10-01", "A maximum of one nonbanding creature can join an attacking band no matter how many creatures with banding are in it.")
        ruling("2008-10-01", "Creatures in the same band must all attack the same player or planeswalker.")
    }
}
