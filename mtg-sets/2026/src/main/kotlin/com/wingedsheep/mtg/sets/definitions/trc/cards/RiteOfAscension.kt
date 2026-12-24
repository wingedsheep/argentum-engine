package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender

val RiteOfAscension = card("Rite of Ascension") {
    manaCost = "{2}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Enchantment"
    oracleText = "Battlefront — Whenever you attack, for each opponent you attacked this turn, create a tapped and " +
        "attacking 2/1 red Klingon Warrior creature token with haste."

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Effects.CreateToken(
            power = 2, toughness = 1, count = DynamicAmounts.opponentsAttackedThisTurn(),
            creatureTypes = setOf("Klingon", "Warrior"),
            colors = setOf(Color.RED),
            keywords = setOf(Keyword.HASTE),
            tapped = true, attacking = true, attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
            imageUri = "https://cards.scryfall.io/normal/front/b/7/b7897f31-509e-4099-b9b4-c6214b80f29d.jpg?1793364577"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "103"
        artist = "Lordigan"
        flavorText = "During the Second Rite of Ascension, painsticks test a warrior's endurance and resolve. The initiate can collapse, so long as they rise again."
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03932c24-ffdc-4593-b223-342d68a1533c.jpg?1793197423"
        ruling("2026-10-07", "Battlefront abilities won't count an opponent if you attacked only planeswalkers that player controlled and/or battles that player protected and not the player themself.")
        ruling("2026-10-07", "Opponents you attacked this turn that left the game later in the turn are still counted by battlefront abilities. For example, if you attack three opponents and one of them loses the game as a result, then you cast Own the Day during your second main phase, it will cost {3} less to cast.")
    }
}
