package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Greatbow Doyen — Morningtide #125 (canonical printing)
 * {4}{G} · Creature — Elf Archer · 2/4
 *
 * Other Archer creatures you control get +1/+1.
 * Whenever an Archer you control deals damage to a creature, that Archer deals that much damage to
 * that creature's controller.
 *
 * The trigger is an observer whose source filter is an Archer *permanent* you control (the ruling:
 * an Archer spell dealing damage doesn't count), so the Archer is the [EffectTarget.TriggeringEntity]
 * and deals the new damage by last-known information even if it died in the same combat. "That
 * creature's controller" is the controller of [EffectTarget.DamageRecipient] — read live while the
 * creature is still on the battlefield, else as it was when it was dealt the damage, so a creature
 * the Archer just killed still sends the damage to the player who controlled it.
 */
val GreatbowDoyen = card("Greatbow Doyen") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Archer"
    power = 2
    toughness = 4
    oracleText = "Other Archer creatures you control get +1/+1.\n" +
        "Whenever an Archer you control deals damage to a creature, that Archer deals that much damage " +
        "to that creature's controller."

    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.ARCHER).youControl(), excludeSelf = true)
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype(Subtype.ARCHER).youControl())
            .dealsDamage(Recipient.Object(GameObjectFilter.Creature))
        effect = Effects.DealDamage(
            amount = DynamicAmounts.triggerDamageAmount(),
            target = EffectTarget.PlayerRef(Player.ControllerOf("that creature", EffectTarget.DamageRecipient)),
            damageSource = EffectTarget.TriggeringEntity
        )
        description = "Whenever an Archer you control deals damage to a creature, that Archer deals that " +
            "much damage to that creature's controller."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "125"
        artist = "Steven Belledin"
        flavorText = "\"My arrows will ever find you.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0f64e8a-2775-4f64-8728-36e7d613f54c.jpg?1783942779"
        ruling("2008-04-01", "The second ability triggers only when an Archer permanent you control deals damage to a creature. It won't trigger when an Archer spell you control deals damage.")
        ruling("2008-04-01", "The ability will trigger whether the damage is combat damage or not.")
    }
}
