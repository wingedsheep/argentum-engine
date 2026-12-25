package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion

/**
 * Anurid Scavenger — Torment #119
 * {2}{G} · Creature — Frog Beast · 3/3
 *
 * Protection from black
 * At the beginning of your upkeep, sacrifice this creature unless you put a card from your graveyard
 * on the bottom of your library.
 *
 * The card isn't targeted; it is chosen as the ability resolves. With an empty graveyard there is
 * nothing to choose (CR 608.2d), so this creature is sacrificed without a question.
 */
val AnuridScavenger = card("Anurid Scavenger") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Frog Beast"
    power = 3
    toughness = 3
    oracleText = "Protection from black\n" +
        "At the beginning of your upkeep, sacrifice this creature unless you put a card from your graveyard " +
        "on the bottom of your library."

    keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.BLACK)))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(
            Effects.IfYouDo(
                action = Effects.Pipeline {
                    val graveyard = gather(Zone.GRAVEYARD)
                    // Named: the success check below reads it from outside the pipeline.
                    val toBottom = chooseExactly(1, from = graveyard, selectedLabel = "Put on bottom", name = "toBottom")
                    toLibraryBottom(toBottom)
                },
                then = Effects.Nothing,
                successCriterion = SuccessCriterion.CollectionNonEmpty("toBottom", min = 1)
            ),
            otherwise = SacrificeSelfEffect,
            prompt = "Put a card from your graveyard on the bottom of your library? " +
                "If you don't, sacrifice Anurid Scavenger."
        )
        description = "At the beginning of your upkeep, sacrifice this creature unless you put a card " +
            "from your graveyard on the bottom of your library."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "119"
        artist = "Bob Petillo"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21a21190-3c05-40fe-9310-493ed0f9e42e.jpg?1783945144"
    }
}
