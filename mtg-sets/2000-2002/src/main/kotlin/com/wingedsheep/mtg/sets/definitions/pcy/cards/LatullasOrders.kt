package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetObject

val LatullasOrders = card("Latulla's Orders") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Flash\n" +
        "Enchant creature\n" +
        "Whenever enchanted creature deals combat damage to defending player, you may destroy target " +
        "artifact that player controls."

    keywords(Keyword.FLASH)

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.Player(Player.DefendingPlayer))
        val t = target(TargetFilter.Artifact.controlledByTriggeringPlayer())
        effect = Effects.May(Effects.Destroy(t))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "96"
        artist = "Ben Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a56cd728-5c3c-4fd6-bb01-0bf0875508c7.jpg?1783945777"
    }
}
