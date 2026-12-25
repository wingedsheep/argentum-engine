package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val DauthiWarlord = card("Dauthi Warlord") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Dauthi Soldier"
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "Dauthi Warlord's power is equal to the number of creatures on the battlefield with shadow."

    keywords(Keyword.SHADOW)

    toughness = 1

    dynamicPower(
        DynamicAmounts.count(Player.Each, Zone.BATTLEFIELD, GameObjectFilter.Creature.withKeyword(Keyword.SHADOW))
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "59"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af3ca689-482a-457d-9744-0bd79981f361.jpg?1783946518"
        ruling("2021-03-19", "Once a creature has been blocked, that creature remains blocked and will deal and be dealt combat damage even if it gains or loses shadow or if the blocking creature gains or loses shadow.")
        ruling("2021-03-19", "If an attacking creature has multiple evasion abilities, such as shadow and flying, a creature can block it only if that creature satisfies all of the appropriate evasion abilities.")
        ruling("2021-03-19", "Multiple instances of shadow on the same creature are redundant.")
        ruling("2004-10-04", "Dauthi Warlord counts creatures with the Shadow ability controlled by all players.")
    }
}
