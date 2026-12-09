package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Prince of Thralls
 * {4}{U}{B}{B}{R}
 * Creature — Demon
 * 7/7
 * Whenever a permanent an opponent controls is put into a graveyard, put that card onto the
 * battlefield under your control unless that opponent pays 3 life.
 *
 * "That opponent" is the permanent's last-known controller (CR 608.2h), read through
 * `ControllerOfTriggeringEntity`. The opponent is always offered the 3 life, even when the card has
 * already left the graveyard or was a token (ruling 2008-10-01); the return itself is
 * graveyard-guarded by `PutOntoBattlefieldFromGraveyard`, so in that case nothing comes back.
 */
val PrinceOfThralls = card("Prince of Thralls") {
    manaCost = "{4}{U}{B}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Creature — Demon"
    power = 7
    toughness = 7
    oracleText = "Whenever a permanent an opponent controls is put into a graveyard, put that card " +
        "onto the battlefield under your control unless that opponent pays 3 life."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.opponentControls()).dies()
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.PayLife(3),
            suffer = Effects.PutOntoBattlefieldFromGraveyard(
                EffectTarget.TriggeringEntity,
                underYourControl = true,
            ),
            player = EffectTarget.ControllerOfTriggeringEntity,
            consequenceDescription = "let Prince of Thralls's controller put that card onto the " +
                "battlefield under their control",
        )
        description = "Whenever a permanent an opponent controls is put into a graveyard, put that " +
            "card onto the battlefield under your control unless that opponent pays 3 life."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "182"
        artist = "Paul Bonner"
        flavorText = "\"There are none alive that I cannot crush. There are none dead that I do not command.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/6/56d6e8a2-d1b0-4aae-95f5-6ecc5718d454.jpg?1783942542"
        ruling("2008-10-01", "It doesn't matter whose graveyard the permanent is put into as long as an opponent controlled it when it last existed on the battlefield.")
        ruling("2008-10-01", "If the ability triggers and your opponent chooses not to pay 3 life, you must return the card to the battlefield, even if you don't want to.")
        ruling("2008-10-01", "If the permanent that caused the ability to trigger leaves the graveyard before the ability resolves (because it's a token and it ceased to exist, or because a spell or ability removed it from the graveyard), the ability will still resolve. The opponent will have the option to pay 3 life. But whether or not that player pays the life, nothing will be returned to the battlefield.")
    }
}
