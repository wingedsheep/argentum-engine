package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantProtection
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sword of Feast and Famine — Mirrodin Besieged #138
 * {3} · Artifact — Equipment · Mythic
 *
 * Equipped creature gets +2/+2 and has protection from black and from green.
 * Whenever equipped creature deals combat damage to a player, that player discards a card and you
 * untap all lands you control.
 * Equip {2}
 *
 * The trigger binds to the equipped creature ([Triggers.attached]); "that player" is the damaged
 * player ([Player.TriggeringPlayer], as on Sword of War and Peace). The untap is the Nature's Will
 * group untap over lands you control, and happens even if the player has no card to discard.
 */
val SwordOfFeastAndFamine = card("Sword of Feast and Famine") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+2 and has protection from black and from green.\n" +
        "Whenever equipped creature deals combat damage to a player, that player discards a card and " +
        "you untap all lands you control.\n" +
        "Equip {2}"

    // Equipped creature gets +2/+2 ...
    staticAbility {
        ability = ModifyStats(+2, +2, Filters.EquippedCreature)
    }
    // ... and has protection from black and from green.
    staticAbility {
        ability = GrantProtection(Color.BLACK, Filters.EquippedCreature)
    }
    staticAbility {
        ability = GrantProtection(Color.GREEN, Filters.EquippedCreature)
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Patterns.Hand.discardCards(1, EffectTarget.PlayerRef(Player.TriggeringPlayer)) then
            Patterns.Group.untapGroup(GroupFilter(GameObjectFilter.Land.youControl()))
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "138"
        artist = "Chris Rahn"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/580b4818-2a01-46ad-b4d9-7d895a625bb3.jpg?1783941362"

        ruling(
            "2020-08-07",
            "You'll untap all lands you control even if the player can't discard a card."
        )
        ruling(
            "2020-08-07",
            "You can tap your lands for mana while the triggered ability is on the stack. However, " +
                "you'll lose any mana you produce this way if you don't spend it before the end of the " +
                "current combat damage step."
        )
    }
}
