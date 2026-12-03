package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantProtection
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sword of War and Peace — New Phyrexia #161
 * {3} · Artifact — Equipment · Mythic
 *
 * Equipped creature gets +2/+2 and has protection from red and from white.
 * Whenever equipped creature deals combat damage to a player, this Equipment deals damage to that
 * player equal to the number of cards in their hand and you gain 1 life for each card in your hand.
 * Equip {2}
 *
 * The trigger binds to the equipped creature ([Triggers.attached]); "that player" is the damaged
 * player ([Player.TriggeringPlayer], the Vorpal Sword spelling). The damage's source is the Sword
 * itself (the ability's source — no `damageSource` override). Both hand counts are
 * [DynamicAmounts] read when the ability resolves, as the ruling requires.
 */
val SwordOfWarAndPeace = card("Sword of War and Peace") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+2 and has protection from red and from white.\n" +
        "Whenever equipped creature deals combat damage to a player, this Equipment deals damage to " +
        "that player equal to the number of cards in their hand and you gain 1 life for each card " +
        "in your hand.\n" +
        "Equip {2}"

    // Equipped creature gets +2/+2 ...
    staticAbility {
        ability = ModifyStats(+2, +2, Filters.EquippedCreature)
    }
    // ... and has protection from red and from white.
    staticAbility {
        ability = GrantProtection(Color.RED, Filters.EquippedCreature)
    }
    staticAbility {
        ability = GrantProtection(Color.WHITE, Filters.EquippedCreature)
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DealDamage(
            amount = DynamicAmounts.zone(Player.TriggeringPlayer, Zone.HAND).count(),
            target = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        ) then Effects.GainLife(DynamicAmounts.cardsInYourHand())
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "161"
        artist = "Chris Rahn"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fab5bc6c-8943-4078-866a-5d02f9be0eef.jpg?1783941290"

        ruling("2011-06-01", "You count the cards in the each player's hand when the triggered ability resolves.")
    }
}
