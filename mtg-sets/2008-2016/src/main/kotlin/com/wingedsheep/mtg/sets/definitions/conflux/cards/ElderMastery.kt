package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Elder Mastery
 * {3}{U}{B}{R}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature gets +3/+3 and has flying.
 * Whenever enchanted creature deals damage to a player, that player discards two cards.
 *
 * The trigger is the Aura's own (not granted), watching the attached creature through
 * [Triggers.attached] with [Recipient.AnyPlayer] — any damage, combat or not (as on Sigil of
 * Sleep). The damaged player is the triggering player, so "that player" is
 * [Player.TriggeringPlayer] (as on Sword of Feast and Famine).
 */
val ElderMastery = card("Elder Mastery") {
    manaCost = "{3}{U}{B}{R}"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +3/+3 and has flying.\n" +
        "Whenever enchanted creature deals damage to a player, that player discards two cards."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(3, 3)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING)
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsDamage(Recipient.AnyPlayer)
        effect = Patterns.Hand.discardCards(2, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "104"
        artist = "Dave Allsop"
        flavorText = "Taste his power, hunger for his command."
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b4dfa8c-9068-4373-a9ae-fd0c63eeda44.jpg?1783942470"

        ruling("2009-02-01", "The last ability triggers from any damage dealt by the enchanted creature, not just combat damage.")
    }
}
