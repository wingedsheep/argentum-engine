package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Prototype Portal
 * {4}
 * Artifact
 *
 * Imprint — When this artifact enters, you may exile an artifact card from your hand.
 * {X}, {T}: Create a token that's a copy of the exiled card. X is the mana value of that card.
 *
 * Soul Foundry's shape with an artifact filter: a linked exile (`linkToSource = true`) from your own
 * hand with no reveal, and `xDefinedAs` fixing the `{X}` to the linked exiled card's mana value
 * (CR 107.3c — no X prompt, the ability is offered at its resolved price).
 *
 * Unlike Soul Foundry, Prototype Portal's own ruling says the ability can't be activated with no
 * exiled card ("the value of {X} is undefined and can't be paid"), so the activation is gated on a
 * non-empty linked-exile pile. The pile is re-read at resolution: if the card has left exile by then
 * no token is created, while the Portal itself leaving play doesn't stop the token (the ability
 * reads its departed visit's retained pile).
 */
val PrototypePortal = card("Prototype Portal") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Imprint — When this artifact enters, you may exile an artifact card from your hand.\n" +
        "{X}, {T}: Create a token that's a copy of the exiled card. X is the mana value of that card."

    // Imprint — When this artifact enters, you may exile an artifact card from your hand.
    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(
            Patterns.Hand.revealHandAndExileChosen(
                target = EffectTarget.Controller,
                filter = GameObjectFilter.Artifact,
                prompt = "Choose an artifact card to exile",
                revealHand = false,
                linkToSource = true
            ),
            descriptionOverride = "You may exile an artifact card from your hand."
        )
    }

    // {X}, {T}: Create a token that's a copy of the exiled card. X is the mana value of that card.
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        xDefinedAs = DynamicAmounts.manaValueOf(EffectTarget.LinkedExiledCard())
        // With nothing exiled — declined, or the card has since left exile — X is undefined and
        // can't be paid (2011-01-01 ruling). The condition reads only cards still in exile.
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(Conditions.LinkedExiledCardMatches(GameObjectFilter.Any))
        )
        // No ability-level description: the generated label carries the resolved cost.
        effect = Effects.Pipeline(descriptionOverride = "Create a token that's a copy of the exiled card.") {
            val portalImprinted = gather(CardSource.FromLinkedExile())
            run(Effects.CreateTokenCopyOfTarget(target = portalImprinted.asTarget))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "195"
        artist = "Drew Baker"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10b264aa-303b-4982-a653-9573d39c28de.jpg?1783941698"

        ruling(
            "2011-01-01",
            "If Prototype Portal has left the battlefield by the time its second ability resolves, you'll " +
                "still put a token onto the battlefield that's a copy of the exiled card. On the other hand, " +
                "if Prototype Portal is still on the battlefield at this time but there is no exiled card " +
                "(because, perhaps, Riftsweeper's ability caused the exiled card to be put into its owner's " +
                "library), no token is created."
        )
        ruling(
            "2011-01-01",
            "You don't choose the value of {X}. Rather, the value of X is defined by the activated ability."
        )
        ruling(
            "2011-01-01",
            "If the exiled card has {X} in its mana cost (such as Chalice of the Void), that X is considered " +
                "to be 0. The {X} in Prototype Portal's activation cost takes this into account, though it may " +
                "be greater than 0 if the exiled card has other mana symbols in its mana cost (such as Riptide " +
                "Replicator)."
        )
        ruling(
            "2011-01-01",
            "You may not activate the second ability if no card has been exiled with Prototype Portal. In " +
                "that case, the value of {X} is undefined and can't be paid."
        )
        ruling(
            "2011-01-01",
            "Any \"enters\" abilities of the exiled card will trigger when the token is put onto the " +
                "battlefield. Any \"as [this permanent] enters\" or \"[this permanent] enters with\" " +
                "abilities of the exiled card will also work."
        )
    }
}
