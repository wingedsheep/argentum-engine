package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val OKagachiVengefulKami = card("O-Kagachi, Vengeful Kami") {
    manaCost = "{1}{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Creature — Dragon Spirit"
    power = 6
    toughness = 6
    oracleText = "Flying, trample\n" +
        "Whenever O-Kagachi deals combat damage to a player, if that player attacked you during their last " +
        "turn, exile target nonland permanent that player controls."

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        interveningIf = Conditions.PlayerAttackedDuringLastTurn(Player.TriggeringPlayer)
        val t = target(TargetFilter(GameObjectFilter.NonlandPermanent.controlledByTriggeringPlayer()))
        effect = Effects.Exile(t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "45"
        artist = "Daarken"
        flavorText = "At his behest the Kami War began to regain That Which Was Taken."
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d8a5329-2512-407b-aa35-e83dd56dc26a.jpg?1783935934"
        ruling("2017-08-25", "If O-Kagachi deals lethal damage to a blocking creature and also deals damage to its controller, that blocking creature is destroyed before a target is selected for O-Kagachi's last ability. It can't be exiled.")
        ruling("2017-08-25", "A player attacked you if that player declared a creature as an attacking creature and that creature is attacking you. If that player attacked only planeswalkers you control, that player didn't attack you. If that player's creatures were attacking you only because they were put onto the battlefield attacking or only because you were reselected as the player they were attacking, that player didn't attack you.")
        ruling("2017-08-25", "O-Kagachi's last ability exiles only one nonland permanent, no matter how many creatures attacked you or how many times that player attacked you during their last turn.")
    }
}
