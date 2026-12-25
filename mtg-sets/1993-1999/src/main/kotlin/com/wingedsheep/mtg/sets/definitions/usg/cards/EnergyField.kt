package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EnergyField = card("Energy Field") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Prevent all damage that would be dealt to you by sources you don't control.\n" +
        "When a card is put into your graveyard from anywhere, sacrifice this enchantment."

    replacementEffect(PreventDamage(
        appliesTo = EventPattern.DamageEvent(recipient = Recipient.You, source = GameObjectFilter.Any.opponentControls())
    ))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.nontoken().ownedByYou()).changesZone(to = Zone.GRAVEYARD)
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "John Matson"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81ff5770-b207-41e1-97b7-b9347c72b407.jpg?1783946361"
        ruling("2004-10-04", "Buyback causes a spell to go to your hand instead of your graveyard, so using Buyback will avoid triggering this card to be sacrificed.")
        ruling("2004-10-04", "Discarding does trigger this.")
    }
}
