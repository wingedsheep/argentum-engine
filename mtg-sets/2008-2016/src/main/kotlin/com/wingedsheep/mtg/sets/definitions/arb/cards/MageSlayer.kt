package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Mage Slayer
 * {1}{R}{G}
 * Artifact — Equipment
 * Whenever equipped creature attacks, it deals damage equal to its power to the player or
 * planeswalker it's attacking.
 * Equip {3}
 *
 * `Triggers.attached.attacks()` binds the trigger to the equipped creature, which becomes the
 * triggering entity. "It" — the creature, not the Equipment — is the damage source
 * (`damageSource = TriggeringEntity`, so lifelink/infect/deathtouch apply), the amount is its
 * power read on resolution (falling back to last-known information), and the recipient is the
 * creature's own declared defender ([EffectTarget.AttackedBy]) — a planeswalker when one is
 * attacked, never redirected to its controller. Pinning the creature rather than
 * `EquippedCreature` keeps the ruling: the damage still happens if Mage Slayer has left or moved
 * to another creature by resolution.
 */
val MageSlayer = card("Mage Slayer") {
    manaCost = "{1}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Artifact — Equipment"
    oracleText = "Whenever equipped creature attacks, it deals damage equal to its power to the player or planeswalker it's attacking.\n" +
        "Equip {3}"

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        effect = Effects.DealDamage(
            amount = DynamicAmounts.powerOf(EffectTarget.TriggeringEntity),
            target = EffectTarget.AttackedBy(EffectTarget.TriggeringEntity),
            damageSource = EffectTarget.TriggeringEntity,
        )
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "57"
        artist = "Lars Grant-West"
        flavorText = "\"When the wielder is strong enough, any sword will do.\"\n—Kresh the Bloodbraided"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d0bfe8c-120c-4c4b-8709-efe40e26a35c.jpg?1783942429"
        ruling("2009-05-01", "This ability triggers and resolves in the declare attackers step. The creature will still deal its combat damage as normal later on during the combat phase.")
        ruling("2009-05-01", "When the equipped creature attacks, the first ability will trigger. When that ability resolves, that creature will deal damage equal to its power to player or planeswalker it's attacking, even if Mage Slayer has left the battlefield or is equipping a different creature by that time.")
    }
}
