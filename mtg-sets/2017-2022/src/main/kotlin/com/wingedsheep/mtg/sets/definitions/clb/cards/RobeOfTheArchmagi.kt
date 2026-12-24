package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RobeOfTheArchmagi = card("Robe of the Archmagi") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Artifact — Equipment"
    oracleText = "Whenever equipped creature deals combat damage to a player, you draw that many cards.\n" +
        "Equip {4}\n" +
        "Equip Shaman, Warlock, or Wizard {1}"

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(DynamicAmounts.triggerDamageAmount())
    }

    equipAbility("{4}")

    equipAbility("{1}", quality = "Shaman, Warlock, or Wizard",
        targetFilter = TargetFilter((GameObjectFilter.Any.withSubtype("Shaman") or GameObjectFilter.Any.withSubtype("Warlock") or GameObjectFilter.Any.withSubtype("Wizard")).youControl()))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "91"
        artist = "Dallas Williams"
        flavorText = "It offers the power to shape worlds and the elegance to do so with style."
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74feb29b-5169-44d7-bded-c2c94718e61f.jpg?1783922779"
    }
}
