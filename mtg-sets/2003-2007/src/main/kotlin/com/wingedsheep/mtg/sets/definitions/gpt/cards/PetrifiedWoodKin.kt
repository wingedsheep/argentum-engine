package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.references.Player

val PetrifiedWoodKin = card("Petrified Wood-Kin") {
    manaCost = "{6}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental Warrior"
    power = 3
    toughness = 3
    oracleText = "This spell can't be countered.\n" +
        "Bloodthirst X (This creature enters with X +1/+1 counters on it, where X is the damage dealt to your opponents this turn.)\n" +
        "Protection from instants"

    cantBeCountered = true
    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.damageReceivedThisTurn(Player.EachOpponent)))
    keywordAbility(KeywordAbility.Protection(ProtectionScope.CardType("Instant")))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "91"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a56fbf32-f08f-4882-b8d4-41ccb60cba63.jpg"
        ruling("2006-02-01", "Protection from instants works only while Petrified Wood-Kin is on the battlefield. It can be targeted by instant spells or abilities of instant cards while it's on the stack or in any other zone but on the battlefield.")
        ruling("2006-02-01", "\"Protection from instants\" means instant spells can't target it, damage that would be dealt to it by instant sources is prevented, and it can't be the target of abilities of instants (such as Haunt).")
    }
}
