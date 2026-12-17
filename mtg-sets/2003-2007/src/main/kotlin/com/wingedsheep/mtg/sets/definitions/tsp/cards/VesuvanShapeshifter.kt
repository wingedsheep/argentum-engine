package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Vesuvan Shapeshifter
 * {3}{U}{U}
 * Creature — Shapeshifter
 * 0/0
 *
 * As this creature enters or is turned face up, you may choose another creature on the
 * battlefield. If you do, until this creature is turned face down, it becomes a copy of that
 * creature, except it has "At the beginning of your upkeep, you may turn this creature face down."
 * Morph {1}{U}
 *
 * One [EntersAsCopy] asked at both moments ([EntersAsCopy.alsoAsTurnedFaceUp]), lasting
 * [Duration.UntilTurnedFaceDown]. The upkeep trigger is a copy exception, so it is a copiable
 * value: a creature that copies the Shapeshifter gets it too, but not the Shapeshifter's morph.
 */
val VesuvanShapeshifter = card("Vesuvan Shapeshifter") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter"
    power = 0
    toughness = 0
    oracleText = "As this creature enters or is turned face up, you may choose another creature on the " +
        "battlefield. If you do, until this creature is turned face down, it becomes a copy of that creature, " +
        "except it has \"At the beginning of your upkeep, you may turn this creature face down.\"\n" +
        "Morph {1}{U} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time " +
        "for its morph cost.)"

    val turnFaceDown = grantedTriggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        description = "At the beginning of your upkeep, you may turn this creature face down."
        effect = Effects.May(
            Effects.TurnFaceDown(EffectTarget.Self),
            sourceRequiredZone = Zone.BATTLEFIELD,
            descriptionOverride = description,
        )
    }
    replacementEffect(
        EntersAsCopy(
            optional = true,
            copyFilter = GameObjectFilter.Creature,
            exceptions = CopyExceptions(addedTriggeredAbilities = listOf(turnFaceDown)),
            duration = Duration.UntilTurnedFaceDown,
            alsoAsTurnedFaceUp = true,
        )
    )

    morph = "{1}{U}"

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "90"
        artist = "Quinton Hoover"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/458031cc-238d-45f0-9a81-b52e82286e0f.jpg?1783943237"
        ruling("2021-03-19", "Vesuvan Shapeshifter copies exactly what is printed on the creature it's copying and nothing else (unless it's copying a creature that's copying something else or that's a token; see below). It doesn't copy whether a creature is tapped or untapped, whether it has any counters on it or Auras and/or Equipment attached to it, or any non-copy effects that changed its power, toughness, types, color, and so on. Most notably, if it copies a creature that's not normally a creature, it won't be a creature.")
        ruling("2021-03-19", "If a copied creature has {X} in its mana cost, X is 0.")
        ruling("2021-03-19", "If a copied creature is copying something else, Vesuvan Shapeshifter uses the copiable values of that creature. In most cases, Vesuvan Shapeshifter will copy whatever that creature is copying.")
        ruling("2021-03-19", "If a copied creature is a token that isn't a copy of something else, Vesuvan Shapeshifter copies the original characteristics of that token as stated by the effect that created it. Vesuvan Shapeshifter isn't a token in this case.")
        ruling("2021-03-19", "Any enters-the-battlefield abilities of the copied creature will trigger if Vesuvan Shapeshifter is entering the battlefield. Any \"As [this creature] enters the battlefield\" or \"[This creature] enters the battlefield with\" abilities of the copied creature will also work. If a Vesuvan Shapeshifter becomes a copy of a creature after it's already on the battlefield, these abilities won't apply as Vesuvan Shapeshifter becomes a copy since it's not entering the battlefield; instead, any \"As [this creature] is turned face up\" or \"When [this creature] is turned face up\" abilities will apply.")
        ruling("2021-03-19", "If something copies Vesuvan Shapeshifter, the new copy will also have the triggered ability to turn it face down. However, once face-down, it won't have Vesuvan Shapeshifter's morph ability, so it can't be turned face up unless whatever it's copying also has a morph ability.")
    }
}
