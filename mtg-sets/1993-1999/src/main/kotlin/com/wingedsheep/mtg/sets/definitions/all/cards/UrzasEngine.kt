package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UrzasEngine = card("Urza's Engine") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Juggernaut"
    power = 1
    toughness = 5
    oracleText = "Trample\n" +
        "{3}: This creature gains banding until end of turn. (Any creatures with banding, and up to one " +
        "without, can attack in a band. Bands are blocked as a group. If any creatures with banding you " +
        "control are blocking or being blocked by a creature, you divide that creature's combat damage, " +
        "not its controller, among any of the creatures it's being blocked by or is blocking.)\n" +
        "{3}: Attacking creatures banded with this creature gain trample until end of turn."

    keywords(Keyword.TRAMPLE)

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.GrantKeyword(Keyword.BANDING, EffectTarget.Self, Duration.EndOfTurn)
    }

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Patterns.Group.grantKeywordToAll(
            Keyword.TRAMPLE,
            GroupFilter(GameObjectFilter.Creature.attacking().inSameBandAsSource(), excludeSelf = true)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "135"
        artist = "Greg Simanson"
        flavorText = "\"Humans and machines working together can be fearsome indeed!\"\n—Arcum Dagsson"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/273b54c3-325b-4f2e-857b-fc1d59b6b3c5.jpg?1783947158"
        ruling("2009-10-01", "If a creature in combat has banding, its controller assigns damage for creatures blocking or blocked by it.")
        ruling("2008-10-01", "If a creature with banding attacks, it can team up with any number of other attacking creatures with banding (and up to one nonbanding creature) and attack as a unit called a \"band.\" The band can be blocked by any creature that could block a single creature in the band. Blocking any creature in a band blocks the entire band. If a creature with banding is blocked, the attacking player chooses how the blockers' damage is assigned.")
        ruling("2008-10-01", "A maximum of one nonbanding creature can join an attacking band no matter how many creatures with banding are in it.")
        ruling("2008-10-01", "Creatures in the same band must all attack the same player or planeswalker.")
    }
}
