package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BreyasApprentice = card("Breya's Apprentice") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Artifact Creature — Human Artificer"
    power = 2
    toughness = 3
    oracleText = "When this creature enters, create a 1/1 colorless Thopter artifact creature token with flying.\n" +
        "{T}, Sacrifice an artifact: Choose one —\n" +
        "• Exile the top card of your library. Until the end of your next turn, you may play that card.\n" +
        "• Target creature gets +2/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 1, toughness = 1,
            creatureTypes = setOf("Thopter"),
            keywords = setOf(Keyword.FLYING),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/1/e/1e542094-8d95-463c-ae6c-8f2cd56434b2.jpg?1783926585"
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.Artifact))
        effect = ModalEffect.chooseOne(
            Mode.noTarget(
                Patterns.Exile.impulse(1, MayPlayExpiry.UntilEndOfNextTurn),
                "Exile the top card of your library. You may play it until the end of your next turn"
            ),
            mode("Target creature gets +2/+0 until end of turn") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.ModifyStats(2, 0, creature)
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "117"
        artist = "Aleksi Briclot"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c32b5b2e-dabf-4672-b476-4873781f636e.jpg?1783926848"
        ruling("2021-06-18", "You can sacrifice any artifact, not just a Thopter.")
        ruling("2021-06-18", "If you choose the first mode, you must still pay any costs and follow any timing restrictions to play the card.")
        ruling("2021-06-18", "The exiled card is exiled face up.")
    }
}
