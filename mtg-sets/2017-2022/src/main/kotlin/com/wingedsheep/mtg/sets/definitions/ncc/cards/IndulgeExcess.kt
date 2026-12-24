package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.TurnTracker

val IndulgeExcess = card("Indulge // Excess") {
    colorIdentity = "R"
    layout = CardLayout.SPLIT

    face("Indulge") {
        manaCost = "{2}{R}"
        typeLine = "Sorcery"
        oracleText = "Whenever a creature you control attacks this turn, create a 1/1 green and white Citizen creature token that's tapped and attacking."

        spell {
            effect = Effects.CreateDelayedTrigger(
                trigger = Triggers.a(GameObjectFilter.Creature.youControl()).attacks(),
                effect = Effects.CreateToken(
                    power = 1, toughness = 1, creatureTypes = setOf("Citizen"),
                    colors = setOf(Color.GREEN, Color.WHITE), tapped = true, attacking = true, attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
                    imageUri = "https://cards.scryfall.io/normal/front/f/8/f801903a-5db6-4566-ad33-2c1de8ac4287.jpg?1793363573"
                )
            )
        }
    }

    face("Excess") {
        manaCost = "{1}{R}"
        typeLine = "Sorcery"
        oracleText = "Aftermath (Cast this spell only from your graveyard. Then exile it.)\nCreate a Treasure token for each creature you controlled that dealt combat damage to a player this turn."

        keywords(Keyword.AFTERMATH)

        spell {
            effect = Effects.CreateTreasure(DynamicAmount.TurnTracking(Player.You, TurnTracker.CREATURES_DEALT_COMBAT_DAMAGE_TO_PLAYER))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Gaboleps"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d653b755-1e09-45c4-8d44-8a950151ca51.jpg?1783923360"
        ruling("2022-04-29", "All split cards have two card faces on a single card, and you put a split card onto the stack with only the half you're casting. The characteristics of the half you didn't cast are ignored while the spell is on the stack.")
        ruling("2022-04-29", "Each split card has two names. If an effect instructs you to choose a card name, you may choose one, but not both.")
        ruling("2022-04-29", "Once you've started to cast a spell with aftermath from your graveyard, the card is immediately moved to the stack. Opponents can't try to stop the ability by exiling the card with another effect.")
        ruling("2022-04-29", "Each split card is a single card. For example, if you discard one, you've discarded one card, not two. If an effect counts the number of sorcery cards in your graveyard, Indulge /// Excess counts once, not twice.")
        ruling("2022-04-29", "A spell with aftermath cast from a graveyard will always be exiled afterward, whether it resolves, it's countered, or it leaves the stack in some other way.")
        ruling("2022-04-29", "Excess counts the number of creatures you controlled that dealt combat damage to a player even if you no longer control one or more of those creatures as it resolves.")
        ruling("2022-04-29", "If another effect allows you to cast a split card with aftermath from any zone other than a graveyard, you can't cast the half with aftermath.")
        ruling("2022-04-29", "If another effect allows you to cast a split card with aftermath from a graveyard, you may cast either half. If you cast the half that has aftermath, you'll exile the card if it would leave the stack.")
        ruling("2022-04-29", "While not on the stack, the characteristics of a split card are the combination of its two halves. For example, Indulge /// Excess has a mana value of 5.")
        ruling("2022-04-29", "If you cast the first half of a split card with aftermath during your turn, you'll have priority immediately after it resolves. You can cast the half with aftermath from your graveyard before any player can take any other action if it's legal for you to do so.")
    }
}
