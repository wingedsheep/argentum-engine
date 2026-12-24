package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val FieryEncore = card("Fiery Encore") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Discard a card, then draw a card. When you discard a nonland card this way, Fiery Encore deals " +
        "damage equal to that card's mana value to target creature or planeswalker.\n" +
        "Storm (When you cast this spell, copy it for each spell cast before it this turn.)"

    keywords(Keyword.STORM)

    spell {
        effect = Effects.Pipeline {
            val card = chooseExactly(1, gather(Zone.HAND), prompt = "Discard a card")
            ifNotEmpty(card, GameObjectFilter.Nonland) {
                val value = storeNumber(DynamicAmounts.manaValueOf(card))
                run(Effects.ReflexiveTrigger(
                    action = Effects.Pipeline { discard(card) },
                    optional = false,
                ) {
                    val victim = target(Targets.CreatureOrPlaneswalker)
                    effect = Effects.DealDamage(value.amount, victim)
                })
            } orElse {
                discard(card)
            }
            run(Effects.DrawCards(1))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "Justyna Dura"
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae544d03-2d12-4994-b573-424c41ecc91d.jpg?1783927594"
        ruling("2021-04-16", "Each copy you create because of storm will cause your magecraft abilities to trigger.")
        ruling("2021-04-16", "Each copy will resolve one at a time. As each copy resolves, if you discarded a nonland card, the reflexive triggered ability triggers and you pick a target to be dealt damage. That ability will resolve before you deal with the next copy of Fiery Encore.")
        ruling("2021-04-16", "If you have no cards in hand as Fiery Encore resolves, you won’t be able to discard a card, but you will draw a card. No damage will be dealt.")
    }
}
