package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Formation = card("Formation") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target creature gains banding until end of turn. (Any creatures with banding, and up to one " +
        "without, can attack in a band. Bands are blocked as a group. If any creatures with banding a " +
        "player controls are blocking or being blocked by a creature, that player divides that creature's " +
        "combat damage, not its controller, among any of the creatures it's being blocked by or is " +
        "blocking.)\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.BANDING, creature) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Ken Meyer, Jr."
        flavorText = "\"I have been a warrior for over four hundred years, and yet each generation of Kjeldorans teaches me new tricks. There can be no better allies.\"\n—Taaveti of Kelsinko, Elvish Hunter"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78446ead-61b0-485f-a5a9-b3e72d8075a7.jpg?1783947526"
        ruling("2009-10-01", "If a creature in combat has banding, its controller assigns damage for creatures blocking or blocked by it.")
        ruling("2008-10-01", "If a creature with banding attacks, it can team up with any number of other attacking creatures with banding (and up to one nonbanding creature) and attack as a unit called a \"band.\" The band can be blocked by any creature that could block a single creature in the band. Blocking any creature in a band blocks the entire band. If a creature with banding is blocked, the attacking player chooses how the blockers' damage is assigned.")
        ruling("2008-10-01", "A maximum of one nonbanding creature can join an attacking band no matter how many creatures with banding are in it.")
        ruling("2008-10-01", "Creatures in the same band must all attack the same player or planeswalker.")
    }
}
