package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Pooling Venom
 * {1}{B}
 * Enchantment — Aura
 * Enchant land
 * Whenever enchanted land becomes tapped, its controller loses 2 life.
 * {3}{B}: Destroy enchanted land.
 *
 * Psychic Venom's trigger with life loss instead of damage: the attachment trigger binds the
 * enchanted land as the triggering entity, so "its controller" is
 * [EffectTarget.ControllerOfTriggeringEntity]. The cause-agnostic `becomesTapped()` matches every
 * tap, mana abilities included (per the ruling). The activated ability is the Aura's own, so only
 * Pooling Venom's controller can activate it.
 */
val PoolingVenom = card("Pooling Venom") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\nWhenever enchanted land becomes tapped, its controller loses 2 life.\n{3}{B}: Destroy enchanted land."
    auraTarget = TargetObject(filter = TargetFilter.Land)

    triggeredAbility {
        trigger = Triggers.attached.becomesTapped()
        effect = Effects.LoseLife(2, EffectTarget.ControllerOfTriggeringEntity)
    }

    activatedAbility {
        cost = Costs.Mana("{3}{B}")
        effect = Effects.Destroy(EffectTarget.EnchantedPermanent)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "74"
        artist = "Ron Spears"
        flavorText = "The land can only hold so much poison before it begins to bite back."
        imageUri = "https://cards.scryfall.io/normal/front/0/9/0911fb8b-d27a-4afc-9114-212f3e090393.jpg?1783943112"
        ruling("2007-05-01", "The triggered ability triggers whenever the enchanted land becomes tapped, not just when it's tapped for mana.")
        ruling("2007-05-01", "Only Pooling Venom's controller can activate the activated ability.")
    }
}
