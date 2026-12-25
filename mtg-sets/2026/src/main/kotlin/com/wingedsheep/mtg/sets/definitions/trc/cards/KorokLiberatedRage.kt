package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val KorokLiberatedRage = card("Korok, Liberated Rage") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Artifact Creature — Klingon Borg"
    power = 2
    toughness = 2
    oracleText = "Battlefront — Whenever Korok attacks, creatures you control get +X/+X until end of turn, where X " +
        "is the number of opponents you attacked this turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Group.modifyStatsForAll(DynamicAmounts.opponentsAttackedThisTurn(), DynamicAmounts.opponentsAttackedThisTurn(), GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Ariel Orea"
        flavorText = "Freed from the Collective, the great Klingon general Korok became its most fervent enemy."
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eb2c613d-2159-4c41-b6f7-0e102fc1a5c5.jpg?1793020858"
        ruling("2026-10-07", "Battlefront abilities won't count an opponent if you attacked only planeswalkers that player controlled and/or battles that player protected and not the player themself.")
        ruling("2026-10-07", "Opponents you attacked this turn that left the game later in the turn are still counted by battlefront abilities. For example, if you attack three opponents and one of them loses the game as a result, then you cast Own the Day during your second main phase, it will cost {3} less to cast.")
    }
}
