package com.wingedsheep.mtg.sets.definitions.v10.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantProtection
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sword of Body and Mind — From the Vault: Relics #14 (earliest printing; Scars of Mirrodin #208 is a
 * `Printing` row)
 * {3} · Artifact — Equipment · Mythic
 *
 * Equipped creature gets +2/+2 and has protection from green and from blue.
 * Whenever equipped creature deals combat damage to a player, you create a 2/2 green Wolf creature
 * token and that player mills ten cards.
 * Equip {2}
 *
 * The trigger binds to the equipped creature ([Triggers.attached]); "that player" is the damaged
 * player ([Player.TriggeringPlayer]), as on the other Swords.
 */
val SwordOfBodyAndMind = card("Sword of Body and Mind") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+2 and has protection from green and from blue.\n" +
        "Whenever equipped creature deals combat damage to a player, you create a 2/2 green Wolf " +
        "creature token and that player mills ten cards.\n" +
        "Equip {2}"

    // Equipped creature gets +2/+2 ...
    staticAbility {
        ability = ModifyStats(+2, +2, Filters.EquippedCreature)
    }
    // ... and has protection from green and from blue.
    staticAbility {
        ability = GrantProtection(Color.GREEN, Filters.EquippedCreature)
    }
    staticAbility {
        ability = GrantProtection(Color.BLUE, Filters.EquippedCreature)
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.CreateToken(
            power = 2,
            toughness = 2,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Wolf"),
            imageUri = "https://cards.scryfall.io/normal/front/5/c/5cde8b3e-c006-41fd-a926-8746c794e149.jpg?1783941681",
        ) then Patterns.Library.mill(10, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "14"
        artist = "Chris Rahn"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5bc29686-a89c-46e6-b32c-a70733aba389.jpg?1783941773"

        ruling(
            "2011-01-01",
            "If there are fewer than ten cards in that player's library, that player puts all the cards " +
                "from their library into their graveyard."
        )
    }
}
