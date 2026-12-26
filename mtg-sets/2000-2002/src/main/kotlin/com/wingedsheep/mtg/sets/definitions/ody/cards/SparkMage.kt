package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SparkMage = card("Spark Mage") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dwarf Wizard"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature deals combat damage to a player, you may have this creature deal 1 damage " +
        "to target creature that player controls."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter.Creature.controlledByTriggeringPlayer())
        effect = Effects.May(Effects.DealDamage(1, t))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "222"
        artist = "Paolo Parente"
        flavorText = "The Pardic Mountains are known for their spicy cuisine."
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cff5902e-2ca1-43bb-b636-c860b3d0b3f2.jpg?1783945224"
    }
}
