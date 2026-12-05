package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Eldrazi Conscription — Rise of the Eldrazi #3 (canonical printing)
 * {8} · Kindred Enchantment — Eldrazi Aura
 *
 * Enchant creature
 * Enchanted creature gets +10/+10 and has trample and annihilator 2.
 *
 * Annihilator is a display-only keyword in the engine, so the granted "annihilator 2" is the
 * trigger it abbreviates, granted to the enchanted creature (the Contaminated Bond shape): whenever
 * that creature attacks, the defending player sacrifices two permanents of their choice. Being an
 * ability of the creature, it's controlled by the creature's controller and reads that creature's
 * defending player.
 */
val EldraziConscription = card("Eldrazi Conscription") {
    manaCost = "{8}"
    colorIdentity = ""
    typeLine = "Kindred Enchantment — Eldrazi Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +10/+10 and has trample and annihilator 2. " +
        "(Whenever it attacks, defending player sacrifices two permanents of their choice.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(10, 10)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE)
    }

    // "... and annihilator 2."
    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.attacks(),
                effect = Effects.Sacrifice(
                    GameObjectFilter.Permanent,
                    2,
                    EffectTarget.PlayerRef(Player.DefendingPlayer)
                ),
                descriptionOverride = "Annihilator 2",
            ),
            filter = Filters.EnchantedCreature,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Jaime Jones"
        flavorText = "The barest taste of Eldrazi power shatters both realms and identities."
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28f26fb7-43cc-4a3b-8ba3-b90101c8ee3a.jpg?1783942013"
        ruling("2010-06-15", "Eldrazi Conscription is an Eldrazi. However, it doesn't turn the enchanted creature into an Eldrazi.")
        ruling("2010-06-15", "Annihilator abilities trigger and resolve during the declare attackers step. The defending player chooses and sacrifices the required number of permanents before they declare blockers. Any creatures sacrificed this way won't be able to block.")
        ruling("2010-06-15", "If a creature with annihilator is attacking a planeswalker, and the defending player chooses to sacrifice that planeswalker, the attacking creature continues to attack. It may be blocked. If it isn't blocked, it simply won't deal combat damage to anything.")
        ruling("2018-12-07", "If a creature has multiple instances of annihilator, each triggers separately when that creature attacks.")
    }
}
