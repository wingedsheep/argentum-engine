package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Semblance Anvil
 * {3}
 * Artifact
 *
 * Imprint — When this artifact enters, you may exile a nonland card from your hand.
 * Spells you cast that share a card type with the exiled card cost {2} less to cast.
 *
 * The imprint is a linked-exile pile ([ChromeMox]'s shape). The reduction is a flat {2} gated by
 * `CardPredicate.SharesCardTypeWithLinkedExile` on the spell filter — flat, not per shared type
 * (the card's ruling: an artifact creature spell against an exiled artifact creature card is still
 * only {2} cheaper), which is what separates it from Cemetery Prowler's
 * `CostReductionSource.SharedCardTypesWithLinkedExile`. Declining the imprint leaves an empty pile,
 * and an empty pile shares nothing.
 */
val SemblanceAnvil = card("Semblance Anvil") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Imprint — When this artifact enters, you may exile a nonland card from your hand.\n" +
        "Spells you cast that share a card type with the exiled card cost {2} less to cast."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(
            Patterns.Hand.revealHandAndExileChosen(
                target = EffectTarget.Controller,
                filter = GameObjectFilter.Nonland,
                prompt = "Choose a nonland card to exile",
                revealHand = false,
                linkToSource = true
            )
        )
    }

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.sharingCardTypeWithLinkedExile()),
            modification = CostModification.ReduceGeneric(2),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "201"
        artist = "Dan Murayama Scott"
        flavorText = "Forged from what it forges."
        imageUri = "https://cards.scryfall.io/normal/front/0/3/0380b46d-1660-404d-9d11-705d8809ea46.jpg?1783941697"
        ruling(
            "2011-01-01",
            "Spells you cast that share multiple card types with the exiled card still cost just {2} less to cast. They don't get a greater cost reduction."
        )
        ruling(
            "2011-01-01",
            "Semblance Anvil won't affect the part of a spell's cost represented by colored mana symbols. For example, a spell that normally costs {1}{U} to cast would cost {U} if it shared a card type with the exiled card."
        )
        ruling("2011-01-01", "Semblance Anvil's cost reduction effect is mandatory.")
    }
}
