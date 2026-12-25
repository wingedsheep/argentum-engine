package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CaptainJanewayEndgame = card("Captain Janeway, Endgame") {
    manaCost = "{1}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Human Officer"
    power = 3
    toughness = 3
    oracleText = "Whenever one or more Officers you control deal combat damage to a player, you draw a card and " +
        "create a 1/1 red Officer creature token.\n" +
        "{2}, Tap an untapped creature you control: Captain Janeway can't be blocked this turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withSubtype("Officer")).dealsCombatDamage(Recipient.AnyPlayer, batch = true)
        effect = Effects.DrawCards(1) then Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Officer"),
            colors = setOf(Color.RED),
            imageUri = "https://cards.scryfall.io/normal/front/0/1/012b04de-d9a5-4b12-afc8-cdf54bc42fc9.jpg?1793364763"
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.TapPermanents(1, GameObjectFilter.Creature))
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "84"
        artist = "Jason Pastrana"
        flavorText = "\"Hold on, even when you think you can't.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1fc05320-c8f8-4acd-8bac-86c4156352d2.jpg?1794300064"
        ruling("2026-10-07", "Once Captain Janeway has been blocked, activating her last ability won't cause her to become unblocked.")
        ruling("2026-10-07", "You can tap any untapped creature you control to activate Captain Janeway's last ability, including Captain Janeway herself or one you haven't controlled continuously since the beginning of your most recent turn.")
    }
}
