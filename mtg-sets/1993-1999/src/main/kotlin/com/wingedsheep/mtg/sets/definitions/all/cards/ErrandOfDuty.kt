package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ErrandOfDuty = card("Errand of Duty") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Create a 1/1 white Knight creature token with banding. (Any creatures with banding, and up to one " +
        "without, can attack in a band. Bands are blocked as a group. If any creatures with banding you " +
        "control are blocking or being blocked by a creature, you divide that creature's combat damage, " +
        "not its controller, among any of the creatures it's being blocked by or is blocking.)"

    spell {
        effect = Effects.CreateToken(
            power = 1, toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Knight"),
            keywords = setOf(Keyword.BANDING)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "2a"
        artist = "Julie Baroh"
        flavorText = "\"Call every able sword to our side. Kjeldor will stand triumphant!\"\n—King Darien of Kjeldor"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d3c539b-4039-45c2-8d43-80648d946e91.jpg?1783947204"
        ruling("2009-10-01", "If a creature in combat has banding, its controller assigns damage for creatures blocking or blocked by it.")
        ruling("2008-10-01", "If a creature with banding attacks, it can team up with any number of other attacking creatures with banding (and up to one nonbanding creature) and attack as a unit called a \"band.\" The band can be blocked by any creature that could block a single creature in the band. Blocking any creature in a band blocks the entire band. If a creature with banding is blocked, the attacking player chooses how the blockers' damage is assigned.")
        ruling("2008-10-01", "A maximum of one nonbanding creature can join an attacking band no matter how many creatures with banding are in it.")
        ruling("2008-10-01", "Creatures in the same band must all attack the same player or planeswalker.")
    }
}
