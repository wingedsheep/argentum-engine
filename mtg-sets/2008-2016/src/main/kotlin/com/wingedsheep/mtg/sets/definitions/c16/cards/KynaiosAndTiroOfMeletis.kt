package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val KynaiosAndTiroOfMeletis = card("Kynaios and Tiro of Meletis") {
    manaCost = "{R}{G}{W}{U}"
    colorIdentity = "WURG"
    typeLine = "Legendary Creature — Human Soldier"
    power = 2
    toughness = 8
    oracleText = "At the beginning of your end step, draw a card. Each player may put a land card from their hand " +
        "onto the battlefield, then each opponent who didn't draws a card."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.Pipeline {
            run(Effects.DrawCards(1))
            val (lands, accepted) = forEachPlayerCollecting(Player.EachStartingWithYou) {
                val land = chooseUpTo(
                    1, gather(Zone.HAND, filter = GameObjectFilter.Land),
                    prompt = "Put a land from your hand onto the battlefield?",
                )
                listOf(land, storePlayer(onlyIf = whenMatches(land)))
            }
            move(lands, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
            forEachPlayer(Player.EachOpponent) {
                ifThen(Conditions.Not(Conditions.PlayerIs(Player.You, accepted.asPlayers))) { run(Effects.DrawCards(1)) }
            }
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "36"
        artist = "Willian Murai"
        flavorText = "\"Look what we fought for. Look what we built together.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97fa8615-2b6c-445a-bcaf-44a7e847bf65.jpg?1783937085"
        ruling("2016-11-08", "If the card you draw is a land card, you may choose it to put onto the battlefield.")
        ruling("2016-11-08", "Starting with you and proceeding in turn order, each player chooses a land card from their hand or chooses not to choose one, but doesn’t reveal any chosen lands yet. Once all players have made this choice, all chosen lands are revealed and enter the battlefield simultaneously.")
    }
}
