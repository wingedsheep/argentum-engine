package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.partnerWith
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val RegnaTheRedeemer = card("Regna, the Redeemer") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Angel"
    power = 4
    toughness = 4
    oracleText = "Partner with Krav, the Unredeemed (When this creature enters, target player may put Krav into their hand from their library, then shuffle.)\n" +
        "Flying\n" +
        "At the beginning of each end step, if your team gained life this turn, create two 1/1 white Warrior creature tokens."

    partnerWith("Krav, the Unredeemed")

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.Any(
            Conditions.YouGainedLifeThisTurn,
            Conditions.CompareAmounts(
                DynamicAmounts.lifeGainedThisTurn(Player.EachTeammate),
                ComparisonOperator.GT,
                DynamicAmounts.fixed(0)
            )
        )
        effect = Effects.CreateToken(
            count = 2,
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Warrior"),
            imageUri = "https://cards.scryfall.io/normal/front/d/3/d36e3c0e-a759-4adc-aa2f-61b13c0f786d.jpg"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Randy Vargas"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c2bf475-9845-40ed-9f55-669325fb6183.jpg?1783934878"
        ruling("2018-06-08", "The second ability represented by the \"partner with [name]\" keyword modifies the rules for deck construction in the Commander variant and has no function outside of that variant. If a legendary creature card with \"partner with [name]\" is designated as your commander, the named legendary creature card can also be designated as your commander. For more information on the Commander variant, please visit Wizards.com/Commander.")
        ruling("2018-06-08", "If your team didn't gain life during the turn before the end step begins, Regna's last ability won't trigger at all. Gaining life during the end step won't cause the ability to trigger.")
        ruling("2018-06-08", "Note that the target player searches their library (which may be affected by effects such as that of Stranglehold) and that the card they find is revealed, even though these words aren't included in the ability's reminder text.")
        ruling("2018-06-08", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Khorvath and Sylvia are your commanders, your deck may contain cards with red and/or white in their color identity, but not blue, black, or green.")
        ruling("2018-06-08", "Regna's last ability checks if any player on your team gained life at any point during the turn. It doesn't matter if the player also lost life or whether the team's life total is greater than it was at the beginning of the turn. It also doesn't matter whether Regna was on the battlefield when the life gain happened.")
        ruling("2018-06-08", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2018-06-08", "The triggered ability of the \"partner with\" keyword still triggers in a Commander game. If your other commander has somehow ended up in your library, you can find it. You can also target another player who might have that card in their library.")
        ruling("2018-06-08", "Regna's last ability has you create two tokens, regardless of which player on your team gained life, how many players on your team gained life, or how much life was gained.")
        ruling("2018-06-08", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from one of them, not from both of them combined. Command Beacon's effect puts one into your hand from the command zone, not both.")
        ruling("2018-06-08", "\"Partner with [name]\" represents two abilities. The first is a triggered ability: \"When this permanent enters the battlefield, target player may search their library for a card named [name], reveal it, put it into their hand, then shuffle their library.\"")
        ruling("2018-06-08", "Both commanders start in the command zone, and the remaining 98 cards of your deck are shuffled to become your library.")
        ruling("2018-06-08", "To have two commanders, both must have the partner ability (featured in the Magic: The Gathering—Commander™ (2016 Edition) set) or corresponding \"partner with\" abilities as the game begins. A creature with a \"partner with\" ability can't partner with any creature other than its designated partner. Losing a partner ability during the game doesn't cause either to cease to be your commander.")
    }
}
