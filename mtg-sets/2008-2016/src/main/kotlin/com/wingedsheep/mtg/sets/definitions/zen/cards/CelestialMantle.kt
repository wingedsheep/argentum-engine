package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Celestial Mantle
 * {3}{W}{W}{W}
 * Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature gets +3/+3.
 * Whenever enchanted creature deals combat damage to a player, double its controller's life total.
 *
 * "Its controller" is the controller of the creature that dealt the damage, fixed when the ability
 * triggers (per the 2009-10-01 ruling it doesn't matter what the Aura enchants on resolution), so it
 * reads [EffectTarget.DamageSource] rather than re-reading the attachment. Doubling is
 * `SetLifeTotal(lifeTotal × 2)`, which the executor applies as a real life gain (or loss, for a
 * negative total), like Beacon of Immortality.
 */
val CelestialMantle = card("Celestial Mantle") {
    manaCost = "{3}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +3/+3.\n" +
        "Whenever enchanted creature deals combat damage to a player, double its controller's life total."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(3, 3)
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.AnyPlayer)
        val creatureController = Player.ControllerOf("enchanted creature", EffectTarget.DamageSource)
        effect = Effects.SetLifeTotal(
            DynamicAmounts.lifeTotal(creatureController) * 2,
            EffectTarget.PlayerRef(creatureController)
        )
        description = "Whenever enchanted creature deals combat damage to a player, double its " +
            "controller's life total."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Steve Argyle"
        flavorText = "Upon such armor, even a mountain would break."
        imageUri = "https://cards.scryfall.io/normal/front/4/5/4599c159-386e-4b13-a386-185924333fc5.jpg?1783942176"

        ruling("2010-06-15", "In a Two-Headed Giant game, Celestial Mantle's essentially doubles the team's life total. Specifically, the triggered ability will affect one player's life total, and then the team's life total is adjusted by the amount of life the player gains as a result of this ability. Suppose a creature enchanted by Celestial Mantle deals combat damage to an opponent, and that creature's controller's team has 11 life. That player then has 11 life, so it's doubled to 22, for a net gain of 11 life. The team's life total becomes 22 (11 + 11).")
        ruling("2009-10-01", "At the time the ability triggers, determine which creature Celestial Mantle is enchanting. As the ability resolves, determine who currently controls that creature (or, if it's no longer on the battlefield, determine who controlled it when it left). That's the player whose life total is doubled. It doesn't matter who controls Celestial Mantle, who controlled the creature at the time the ability triggered, or what creature Celestial Mantle enchants at the time the ability resolves.")
        ruling("2009-10-01", "If a creature dealing combat damage at the same time as the enchanted creature has lifelink, the life gained due to lifelink happens before Celestial Mantle's triggered ability resolves.")
        ruling("2009-10-01", "If the enchanted creature's controller has a life total below 0 (which is possible if that player controls Platinum Angel, for example), Celestial Mantle's triggered ability multiplies that number by two. For example, if the player had -4 life, that player's life total becomes -8.")
        ruling("2009-10-01", "If a player's life total is doubled, that player actually gains or loses the necessary amount of life. For example, if the life total of the enchanted creature's controller is 14 when Celestial Mantle's triggered ability resolves, the ability causes that player to gain 14 life. Other cards that interact with life gain or life loss will interact with this effect accordingly.")
    }
}
