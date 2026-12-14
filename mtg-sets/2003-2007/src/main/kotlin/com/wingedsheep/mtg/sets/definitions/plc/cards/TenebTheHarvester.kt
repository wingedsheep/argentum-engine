package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Teneb, the Harvester
 * {3}{W}{B}{G}
 * Legendary Creature — Dragon
 * 6/6
 * Flying
 * Whenever Teneb deals combat damage to a player, you may pay {2}{B}. If you do, put target creature card from a
 * graveyard onto the battlefield under your control.
 */
val TenebTheHarvester = card("Teneb, the Harvester") {
    manaCost = "{3}{W}{B}{G}"
    colorIdentity = "WBG"
    typeLine = "Legendary Creature — Dragon"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "Whenever Teneb deals combat damage to a player, you may pay {2}{B}. If you do, put target creature card " +
        "from a graveyard onto the battlefield under your control."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val creatureCard = target(TargetFilter.CreatureInGraveyard)
        effect = Effects.MayPay(
            cost = Effects.PayMana("{2}{B}"),
            then = Effects.PutOntoBattlefieldFromGraveyard(creatureCard, underYourControl = true)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "163"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3c1b26c-97f0-4e7e-8744-8497a83a11ab.jpg?1783943132"
        ruling(
            "2007-02-01",
            "You choose the target when the ability is put on the stack, and you choose whether to pay when it resolves."
        )
    }
}
