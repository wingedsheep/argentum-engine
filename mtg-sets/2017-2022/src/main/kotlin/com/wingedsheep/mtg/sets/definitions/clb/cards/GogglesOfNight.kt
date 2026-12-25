package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient

val GogglesOfNight = card("Goggles of Night") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Artifact — Equipment"
    oracleText = "Whenever equipped creature deals combat damage to a player, scry 1, then draw a card. (To scry 1, " +
        "look at the top card of your library, then you may put that card on the bottom.)\n" +
        "Equip {2} ({2}: Attach to target creature you control. Equip only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Scry(1) then Effects.DrawCards(1)
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "74"
        artist = "Forrest Imel"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/deb2aa14-4b8d-4f33-856d-296bc59a0ade.jpg?1783922787"
    }
}
