package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val LostInMemories = card("Lost in Memories") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Flash\n" +
        "Enchant creature you control\n" +
        "Enchanted creature gets +1/+1 and has \"Whenever this creature deals combat damage to a player, " +
        "target instant or sorcery card in your graveyard gains flashback until end of turn. The flashback " +
        "cost is equal to its mana cost.\" (You may cast that card from your graveyard for its flashback " +
        "cost. Then exile it.)"

    keywords(Keyword.FLASH)

    auraTarget = TargetObject(filter = TargetFilter.CreatureYouControl)

    staticAbility {
        ability = ModifyStats(1, 1)
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
                val t = target(TargetFilter.InstantOrSorceryInYourGraveyard)
                effect = Effects.GrantFlashback(t)
            },
            filter = Filters.EnchantedCreature
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "121"
        artist = "Tubaki Halsame"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00cc4de5-f9b2-4a46-a410-b39446a9eaee.jpg?1783904819"
        ruling("2025-10-02", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
        ruling("2025-10-02", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2025-10-02", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2025-10-02", "\"Flashback [cost]\" means \"You may cast this card from your graveyard by paying [cost] rather than paying its mana cost\" and \"If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.\"")
        ruling("2025-10-02", "If a card with flashback is put into your graveyard during your turn, you can cast it if it's legal to do so before any other player can take any actions.")
        ruling("2025-10-02", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
    }
}
