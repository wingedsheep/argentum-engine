package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AssignCombatDamageAsUnblocked
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gurzigost — Torment #126
 * {3}{G}{G} · Creature — Beast · 6/8
 *
 * At the beginning of your upkeep, sacrifice this creature unless you put two cards from your
 * graveyard on the bottom of your library.
 * {G}{G}, Discard a card: You may have this creature assign its combat damage this turn as though it
 * weren't blocked.
 *
 * With fewer than two cards in the graveyard the option is impossible (CR 608.2d), so this creature is
 * sacrificed and no card moves. The activated ability's choice is made as it resolves (2008-04-01
 * ruling), so the grant leaves nothing to ask at combat damage (`optional = false`), and it is stated
 * of this creature rather than being an ability it gains (CR 113.12).
 */
val Gurzigost = card("Gurzigost") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 6
    toughness = 8
    oracleText = "At the beginning of your upkeep, sacrifice this creature unless you put two cards from your " +
        "graveyard on the bottom of your library.\n" +
        "{G}{G}, Discard a card: You may have this creature assign its combat damage this turn as though " +
        "it weren't blocked."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(
            Effects.IfYouDo(
                action = Effects.Pipeline {
                    val graveyard = gather(Zone.GRAVEYARD)
                    // Named: the success check below reads it from outside the pipeline.
                    val toBottom = chooseExactly(2, from = graveyard, selectedLabel = "Put on bottom", name = "toBottom")
                    toLibraryBottom(toBottom)
                },
                then = Effects.Nothing,
                successCriterion = SuccessCriterion.CollectionNonEmpty("toBottom", min = 2)
            ),
            otherwise = SacrificeSelfEffect,
            prompt = "Put two cards from your graveyard on the bottom of your library? " +
                "If you don't, sacrifice Gurzigost."
        )
        description = "At the beginning of your upkeep, sacrifice this creature unless you put two cards " +
            "from your graveyard on the bottom of your library."
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}{G}"), Costs.DiscardCard)
        effect = Effects.May(
            Effects.GrantStaticAbility(
                AssignCombatDamageAsUnblocked(optional = false),
                EffectTarget.Self,
                Duration.EndOfTurn,
                gainsAbility = false
            ),
            prompt = "Have Gurzigost assign its combat damage this turn as though it weren't blocked?"
        )
        description = "{G}{G}, Discard a card: You may have this creature assign its combat damage this turn " +
            "as though it weren't blocked."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "126"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4e672c6-6ddc-4dd2-b4c7-5083d7566e87.jpg?1783945142"
        ruling("2008-04-01", "You decide how it will assign its damage at the time the ability resolves. This will be prior to actually assigning combat damage.")
        ruling("2008-04-01", "If this creature is attacking a planeswalker, assigning its damage as though it weren't blocked means the damage is assigned to the planeswalker, not to the defending player.")
    }
}
