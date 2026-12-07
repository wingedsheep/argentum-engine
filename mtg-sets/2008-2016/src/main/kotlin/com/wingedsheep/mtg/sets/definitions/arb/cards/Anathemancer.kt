package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Anathemancer
 * {1}{B}{R}
 * Creature — Zombie Wizard
 * 2/2
 * When this creature enters, it deals damage to target player equal to the number of nonbasic
 * lands that player controls.
 * Unearth {5}{B}{R}
 *
 * The nonbasic lands are counted as the trigger resolves, among the lands the targeted player
 * controls at that moment.
 */
val Anathemancer = card("Anathemancer") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Zombie Wizard"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, it deals damage to target player equal to the number of " +
        "nonbasic lands that player controls.\n" +
        "Unearth {5}{B}{R} ({5}{B}{R}: Return this card from your graveyard to the battlefield. It gains " +
        "haste. Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.DealDamage(
            DynamicAmounts.count(player.asPlayer, Zone.BATTLEFIELD, GameObjectFilter.NonbasicLand),
            player
        )
    }

    unearth("{5}{B}{R}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "33"
        artist = "Richard Whitters"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab106855-bd85-4c00-b596-c46d34f8cdd0.jpg?1783942435"
    }
}
