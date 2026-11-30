package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Brink of Disaster
 * {2}{B}{B}
 * Enchantment — Aura
 * Enchant creature or land
 * When enchanted permanent becomes tapped, destroy it.
 *
 * The attachment trigger binds the enchanted permanent as the triggering entity, so "destroy it"
 * is [EffectTarget.TriggeringEntity] — the permanent that became tapped, even if the Aura has left
 * the battlefield or moved by resolution (per the ruling). The cause-agnostic `becomesTapped()`
 * fires on every tap, mana abilities included (cf. Psychic Venom).
 */
val BrinkOfDisaster = card("Brink of Disaster") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature or land\nWhen enchanted permanent becomes tapped, destroy it."
    auraTarget = TargetObject(filter = TargetFilter.CreatureOrLandPermanent)

    triggeredAbility {
        trigger = Triggers.attached.becomesTapped()
        effect = Effects.Destroy(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Alex Horley-Orlandelli"
        flavorText = "\"You always have a choice. That doesn't mean you always have a good choice.\"\n—Alubri, Guul Draz gatekeeper"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c841c3e-e0d1-49d7-bcec-3c45f73c13c5.jpg?1783942057"
        ruling(
            "2010-03-01",
            "Brink of Disaster may target and may enchant a permanent that's already tapped. It won't do anything until the enchanted permanent changes from being untapped to being tapped."
        )
        ruling(
            "2010-03-01",
            "When the enchanted permanent becomes tapped, Brink of Disaster's ability triggers. That permanent will be destroyed when the ability resolves, even if Brink of Disaster has left the battlefield or is somehow enchanting a different permanent by then."
        )
        ruling(
            "2010-03-01",
            "If the enchanted permanent is tapped as a cost to activate a mana ability, the mana ability resolves immediately, then Brink of Disaster's ability goes on the stack."
        )
    }
}
