package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Shyft = card("Shyft") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter"
    power = 4
    toughness = 2
    oracleText = "At the beginning of your upkeep, you may have this creature become the color or colors of your " +
        "choice. (This effect lasts indefinitely.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(
            Effects.ChooseColorsThen(Effects.ChangeColorToChosen(EffectTarget.Self, Duration.Permanent))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "96"
        artist = "Richard Thomas"
        flavorText = "\"Capturing this specimen was not easy. Study it well, that you someday might be as versatile.\"\n—Gerda Äagesdotter, Archmage of the Unseen"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/99a60c33-b641-42c4-870d-95d07bc975dc.jpg?1783947510"
        ruling("2008-10-01", "Shyft’s ability won’t let you make it colorless. Colorless is not a color.")
        ruling("2008-10-01", "The ability’s effect has no duration. Shyft will remain the chosen color or colors until the game ends, it leaves the battlefield, or some other effect (such as the next time its ability resolves) changes its colors.")
    }
}
