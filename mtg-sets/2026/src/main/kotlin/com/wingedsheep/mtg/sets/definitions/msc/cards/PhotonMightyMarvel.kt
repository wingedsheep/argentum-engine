package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.AddManaOfChoiceEffect
import com.wingedsheep.sdk.scripting.effects.ManaExpiry
import com.wingedsheep.sdk.scripting.events.Recipient

val PhotonMightyMarvel = card("Photon, Mighty Marvel") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Hero"
    power = 2
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever Photon deals combat damage to a player, add that much mana of any one color. Until end " +
        "of turn, you don't lose this mana as steps and phases end."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = AddManaOfChoiceEffect(
            amount = DynamicAmounts.triggerDamageAmount(),
            expiry = ManaExpiry.KEPT_UNTIL_END_OF_TURN
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58"
        artist = "Tran Nguyen"
        flavorText = "\"I believe I can shed some light on this situation.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2b164aca-2bda-49a6-81ce-16ef4721ec63.jpg?1783903281"
    }
}
