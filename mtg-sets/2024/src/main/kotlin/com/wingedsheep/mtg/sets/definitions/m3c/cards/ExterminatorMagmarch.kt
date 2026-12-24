package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ExterminatorMagmarch = card("Exterminator Magmarch") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Artifact Creature — Phyrexian Construct"
    power = 5
    toughness = 3
    oracleText = "Whenever you cast an instant or sorcery spell that targets only a single nonland permanent an " +
        "opponent controls, if another opponent controls one or more nonland permanents that spell could " +
        "target, choose one of those permanents. Copy that spell. The copy targets the chosen permanent.\n" +
        "{1}{B}: Regenerate this creature."

    val permanents = GameObjectFilter.NonlandPermanent.opponentControls()

    triggeredAbility {
        trigger = Triggers.you.casts(
            GameObjectFilter.InstantOrSorcery,
            requires = setOf(
                SpellCastPredicate.TargetsMatching(permanents, only = true),
                SpellCastPredicate.CouldTargetOther(permanents, differentController = true),
            )
        )
        // TargetsMatching(only = true) already requires a single distinct target. Like
        // Beamsplitter Mage, the copy checks for legal alternatives again on resolution.
        effect = Effects.CopyForChosenOtherPossibleTarget(permanents, differentController = true)
    }

    activatedAbility {
        cost = Costs.Mana("{1}{B}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Monztre"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3c7f177-1a21-4e35-b3bb-88a7b63e6bbe.jpg?1783911417"
        ruling("2024-06-07", "The controller of a copy can't choose to pay any additional costs for the copy. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copy too. For example, if the spell you copy was kicked, the copies will also be kicked.")
        ruling("2024-06-07", "If a spell has multiple targets but all of them are the same nonland permanent an opponent controls, Exterminator Magmarch's ability will trigger as long as another opponent controls one or more nonland permanents that spell could target. The copy will target only the chosen permanent and no other permanents.")
        ruling("2024-06-07", "Exterminator Magmarch's first ability won't trigger if no other opponent controls any nonland permanents that spell could target. If the ability does trigger but no other opponent controls any nonland permanents the spell could target by the time the ability resolves, the ability won't do anything.")
        ruling("2024-06-07", "The copy that Exterminator Magmarch's ability creates is created on the stack, so it's not \"cast.\" Other abilities that trigger when a player casts a spell won't trigger.")
        ruling("2024-06-07", "If the spell that's copied has an X whose value was determined as it was cast, the copy has the same value of X.")
        ruling("2024-06-07", "If the spell that's copied is modal (that is, it says \"Choose one —\" or the like), the copy will have the same modes. You can't choose different ones.")
        ruling("2024-06-07", "The copy is created even if the spell that caused the ability to trigger has been countered by the time the ability resolves. The copy resolves before the original spell.")
    }
}
