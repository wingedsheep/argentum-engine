package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SorayaTheFalconer = card("Soraya the Falconer") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human"
    power = 2
    toughness = 2
    oracleText = "Bird creatures get +1/+1.\n" +
        "{1}{W}: Target Bird creature gains banding until end of turn. (Any creatures with banding, and up " +
        "to one without, can attack in a band. Bands are blocked as a group. If any creatures with banding " +
        "a player controls are blocking or being blocked by a creature, that player divides that " +
        "creature's combat damage, not its controller, among any of the creatures it's being blocked by or " +
        "is blocking.)"

    val birds = GameObjectFilter.Creature.withSubtype(Subtype.BIRD)
    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(birds))
    }

    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        val bird = target(TargetFilter(birds))
        effect = Effects.GrantKeyword(Keyword.BANDING, bird)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Dennis Detwiller"
        flavorText = "\"Soraya speaks with the hunters of the air, as do all of her family line.\"\n—Autumn Willow"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19fb3ce2-a660-4829-9af4-330cfd612f06.jpg?1783947300"
        ruling("2009-10-01", "If a creature in combat has banding, its controller assigns damage for creatures blocking or blocked by it.")
        ruling("2008-10-01", "If a creature with banding attacks, it can team up with any number of other attacking creatures with banding (and up to one nonbanding creature) and attack as a unit called a \"band.\" The band can be blocked by any creature that could block a single creature in the band. Blocking any creature in a band blocks the entire band. If a creature with banding is blocked, the attacking player chooses how the blockers' damage is assigned.")
        ruling("2008-10-01", "A maximum of one nonbanding creature can join an attacking band no matter how many creatures with banding are in it.")
        ruling("2008-10-01", "Creatures in the same band must all attack the same player or planeswalker.")
    }
}
