package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SaheeliTheGifted = card("Saheeli, the Gifted") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Planeswalker — Saheeli"
    oracleText = "+1: Create a 1/1 colorless Servo artifact creature token.\n" +
        "+1: The next spell you cast this turn has affinity for artifacts. (It costs {1} less to cast for " +
        "each artifact you control as you cast it.)\n" +
        "−7: For each artifact you control, create a token that's a copy of it. Those tokens gain haste. " +
        "Exile those tokens at the beginning of the next end step.\n" +
        "Saheeli, the Gifted can be your commander."

    startingLoyalty = 4

    loyaltyAbility(+1) {
        effect = Effects.CreateToken(
            power = 1, toughness = 1,
            creatureTypes = setOf("Servo"),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/6/e/6ec42fab-86b8-4479-90f2-a1690318d6d4.jpg?1783934348",
        )
    }

    loyaltyAbility(+1) {
        effect = Effects.GrantNextSpellAffinity(GameObjectFilter.Any, CardType.ARTIFACT)
    }

    loyaltyAbility(-7) {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Artifact.youControl()),
            Effects.CreateTokenCopyOfTarget(EffectTarget.IterationEntity, exileAtStep = Step.END) then
                Effects.ForEachInCollection(
                    CollectionSlot.CreatedTokens,
                    Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity, Duration.Permanent),
                ),
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "44"
        artist = "Ryan Pancoast"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca095559-ac77-4186-8d9b-b75ce0607582.jpg?1783934329"
        ruling("2018-07-13", "Any enters-the-battlefield abilities of a copied artifact will trigger when the token enters the battlefield. Any \"as [this artifact] enters the battlefield\" or \"[this artifact] enters the battlefield with\" abilities of the artifact will also work.")
        ruling("2018-07-13", "If a copied artifact is a token, the token that's created copies the original characteristics of that token as stated by the effect that created the token.")
        ruling("2018-07-13", "If a copied artifact has {X} in its mana cost, X is considered to be 0.")
        ruling("2018-07-13", "If a copied artifact is copying something else (for example, if the copied artifact is a Sculpting Steel), then the token enters the battlefield as whatever that artifact copied.")
        ruling("2018-07-13", "Saheeli's second ability reduces only generic mana in the cost of the next spell you cast.")
        ruling("2018-07-13", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases, then apply any cost reductions (such as that of Saheeli's second ability). The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
        ruling("2018-07-13", "While resolving Saheeli's third ability, each token copies exactly what was printed on the original artifact and nothing else (unless that artifact is copying something else or is a token; see below). It doesn't copy whether that artifact is tapped or untapped, whether it has any counters on it or Auras attached to it, or any non-copy effects that have changed its types, color, or so on.")
        ruling("2018-07-13", "The total cost to cast a spell is locked in before you pay that cost. For example, if you control three artifacts, including one you can sacrifice to add {C}, Saheeli's second ability will reduce the cost of a spell you cast by {3}. Then you can sacrifice the artifact when you activate mana abilities just before paying the cost, and it remains reduced by {3}.")
    }
}
