package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Spellbinder = card("Spellbinder") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Imprint — When this Equipment enters, you may exile an instant card from your hand.\n" +
        "Whenever equipped creature deals combat damage to a player, you may copy the exiled card. If you " +
        "do, you may cast the copy without paying its mana cost.\n" +
        "Equip {4}"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(
            Patterns.Hand.revealHandAndExileChosen(
                target = EffectTarget.Controller,
                filter = GameObjectFilter.Instant,
                prompt = "Choose an instant card to exile",
                revealHand = false,
                linkToSource = true
            ),
            descriptionOverride = "You may exile an instant card from your hand."
        )
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.May(
            Effects.Pipeline {
                val imprinted = gather(CardSource.FromLinkedExile())
                val copies = copyCards(imprinted)
                run(Effects.CastFromCollectionWithoutPayingCost(copies))
            },
            descriptionOverride = "You may copy the exiled card and cast the copy without paying its mana cost."
        )
    }

    equipAbility("{4}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "143"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d193d4f-1beb-4938-b3fb-b2e96d0c9ec4.jpg?1783944418"
        ruling("2005-03-01", "The creation of the copy and then the casting of the copy are both optional.")
        ruling("2004-12-01", "Spellbinder's second ability allows you to create a copy of the imprinted instant card in the Exile zone (that's where the imprinted instant card is) and then cast it without paying its mana cost.")
        ruling("2004-12-01", "You don't pay the spell's mana cost. If the spell has X in its mana cost, X is 0. You do pay any additional costs for that spell. You can't use any alternative costs.")
        ruling("2004-12-01", "If the copied card is a split card, you choose which one side of it to cast, but you can't cast both sides. You can choose the other side later in the game, though.")
        ruling("2004-12-01", "Spellbinder imprints a card only once, when it enters. Attaching Spellbinder to a creature doesn't trigger its \"enters\" ability.")
    }
}
