package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution
import com.wingedsheep.sdk.scripting.targets.TargetObject

val VronosMaskedInquisitor = card("Vronos, Masked Inquisitor") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Planeswalker — Vronos"
    oracleText = "+1: Up to two other target planeswalkers you control phase out at the beginning of the next end " +
        "step. (Treat them and anything attached to them as though they don't exist until your next turn.)\n" +
        "−2: For each opponent, return up to one target nonland permanent that player controls to its " +
        "owner's hand.\n" +
        "−7: Target artifact you control becomes a 9/9 Construct artifact creature and gains vigilance, " +
        "indestructible, and \"This creature can't be blocked.\""

    startingLoyalty = 5

    loyaltyAbility(1) {
        targets(TargetFilter.Planeswalker.youControl().other(), count = 2, optional = true)
        effect = Effects.Pipeline {
            val walkers = gather(CardSource.ChosenTargets)
            run(Effects.CreateDelayedTrigger(
                step = Step.END, carry = listOf(walkers),
                effect = Effects.PhaseOutCollection(walkers)
            ))
        }
    }

    loyaltyAbility(-2) {
        target = TargetObject(
            filter = TargetFilter.NonlandPermanentOpponentControls,
            ownerDistribution = OwnerDistribution.UP_TO_ONE,
            distributeByController = true
        )
        effect = Effects.ForEachTarget(Effects.ReturnToHand(EffectTarget.ContextTarget(0)))
    }

    loyaltyAbility(-7) {
        val t = target(TargetFilter.Artifact.youControl())
        effect = Effects.BecomeCreature(
            target = t, power = 9, toughness = 9, creatureTypes = setOf("Construct"),
            keywords = setOf(Keyword.VIGILANCE, Keyword.INDESTRUCTIBLE),
            duration = Duration.Permanent
        ) then Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t, Duration.Permanent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "729"
        artist = "Ekaterina Burmak"
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fdd2504b-ff9b-464c-9595-7dffab3bc5b9.jpg?1783915483"
        ruling("2023-07-28", "Vronos, Masked Inquisitor's last ability causes the target artifact to lose any other creature types it has. It retains any other types, subtypes, and supertypes.")
        ruling("2023-07-28", "If the artifact affected by Vronos, Masked Inquisitor's last ability is attached to another permanent, it becomes unattached. If an Equipment without reconfigure becomes an artifact creature, it can't be attached to another creature.")
        ruling("2023-07-28", "If the artifact affected by Vronos, Masked Inquisitor's last ability was already a creature, its base power and toughness will become 9/9. This overwrites any previous effects that set its base power and/or toughness to specific values. Any power- or toughness-setting effects that start to apply after Vronos, Masked Inquisitor's last ability resolves will overwrite this effect.")
        ruling("2023-07-28", "Phasing out doesn't cause any \"leaves the battlefield\" abilities to trigger. Similarly, phasing in won't cause any \"enters the battlefield\" abilities to trigger.")
        ruling("2023-07-28", "Vronos, Masked Inquisitor's last ability doesn't remove any abilities the target artifact has.")
        ruling("2023-07-28", "Effects that modify a creature's power and/or toughness, such as the one created by Giant Growth or a +1/+1 counter, will apply to the creature no matter when they started to take effect.")
        ruling("2023-07-28", "Permanents phase back in during their controller's untap step, immediately before that player untaps their permanents. Creatures that phase in this way are able to attack and pay a cost of {T} during that turn. If a permanent had counters on it when it phased out, it will have those counters when it phases back in.")
        ruling("2023-07-28", "Choices made for permanents as they entered the battlefield are remembered when they phase in.")
        ruling("2023-07-28", "Phased-out permanents are treated as though they don't exist. They can't be the target of spells or abilities, their static abilities have no effect on the game, their triggered abilities can't trigger, they can't attack or block, and so on.")
        ruling("2023-07-28", "Any continuous effects with a \"for as long as\" duration, such as that of Extraction Specialist, ignore phased-out objects. If ignoring those objects causes the effect's conditions to no longer be met, the duration will expire.")
        ruling("2023-07-28", "The resulting artifact creature will be able to attack on your turn if it's been under your control continuously since the turn began. It doesn't matter how long it's been a creature, just how long it's been on the battlefield.")
    }
}
