package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity

val VolunteerReserves = card("Volunteer Reserves") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 4
    oracleText = "Banding (Any creatures with banding, and up to one without, can attack in a band. Bands are " +
        "blocked as a group. If any creatures with banding you control are blocking or being blocked by a " +
        "creature, you divide that creature's combat damage, not its controller, among any of the " +
        "creatures it's being blocked by or is blocking.)\n" +
        "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)"

    keywords(Keyword.BANDING)
    cumulativeUpkeep(ManaCost.parse("{1}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "29"
        artist = "Kev Walker"
        flavorText = "\"I'm always a little leery of anyone who offers to kill other people for free.\"\n—Gerrard of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/5344911f-25e8-45ce-87b9-607e42db0139.jpg?1783946745"
        ruling("2009-10-01", "If a creature in combat has banding, its controller assigns damage for creatures blocking or blocked by it.")
        ruling("2008-10-01", "If a creature with banding attacks, it can team up with any number of other attacking creatures with banding (and up to one nonbanding creature) and attack as a unit called a \"band.\" The band can be blocked by any creature that could block a single creature in the band. Blocking any creature in a band blocks the entire band. If a creature with banding is blocked, the attacking player chooses how the blockers' damage is assigned.")
        ruling("2008-10-01", "A maximum of one nonbanding creature can join an attacking band no matter how many creatures with banding are in it.")
        ruling("2008-10-01", "Creatures in the same band must all attack the same player or planeswalker.")
        ruling("2008-10-01", "Paying cumulative upkeep is always optional. If it's not paid, the permanent with cumulative upkeep is sacrificed. Partial payments of the total cumulative upkeep cost can't be made. For example, if a permanent with \"cumulative upkeep {1}\" has three age counters on it when its cumulative upkeep ability triggers, it gets another age counter and then its controller chooses to either pay {4} or sacrifice the permanent.")
    }
}
