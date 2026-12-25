package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KurnSonOfMogh = card("Kurn, Son of Mogh") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Klingon Warrior Officer"
    power = 2
    toughness = 3
    oracleText = "Deathtouch\n" +
        "Battlefront — Whenever Kurn attacks, you draw X cards and lose X life, where X is the number of " +
        "opponents you attacked this turn."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.DrawCards(DynamicAmounts.opponentsAttackedThisTurn()) then Effects.LoseLife(DynamicAmounts.opponentsAttackedThisTurn(), EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Kieran Yanner"
        flavorText = "\"A Klingon's honor means more to him than his life.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03fcc84d-45cc-4894-ab35-6d5a799b21ef.jpg?1793196909"
        ruling("2026-10-07", "Battlefront abilities won't count an opponent if you attacked only planeswalkers that player controlled and/or battles that player protected and not the player themself.")
        ruling("2026-10-07", "Opponents you attacked this turn that left the game later in the turn are still counted by battlefront abilities. For example, if you attack three opponents and one of them loses the game as a result, then you cast Own the Day during your second main phase, it will cost {3} less to cast.")
    }
}
