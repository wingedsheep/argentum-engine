package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val DeterminedIteration = card("Determined Iteration") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of combat on your turn, populate. The token created this way gains haste. " +
        "Sacrifice it at the beginning of the next end step. (To populate, create a token that's a copy of " +
        "a creature token you control.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.Pipeline {
            val tokens = gather(GameObjectFilter.Creature.token().youControl())
            val chosen = chooseExactly(1, tokens, prompt = "Choose a creature token to populate", useTargetingUI = true)
            run(Effects.CreateTokenCopyOfTarget(
                chosen.asTarget, addedKeywords = setOf(Keyword.HASTE), sacrificeAtStep = Step.END
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "Zoltan Boros"
        flavorText = "\"Only a fool believes they have nothing left to learn.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6c3d8fc5-bef5-4625-8832-43afa997dbe3.jpg?1783923361"
        ruling("2024-01-12", "The new creature token copies the characteristics of the original token as stated by the effect that created the original token.")
        ruling("2024-01-12", "Any enters-the-battlefield abilities of the copied token will trigger when the new token enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the copied token will also work.")
        ruling("2024-01-12", "If you control no creature tokens when you populate, nothing will happen.")
        ruling("2024-01-12", "The new token doesn't copy whether the original token is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any noncopy effects that have changed its power, toughness, color, and so on.")
        ruling("2024-01-12", "If you choose to copy a creature token that's a copy of another creature, the new creature token will copy the characteristics of whatever the original token is copying.")
        ruling("2024-01-12", "Populate doesn't target the creature token you're copying. You choose that creature token as you're taking the populate action. You can choose any creature token you control. If a spell or ability causes you to create a creature token and then instructs you to populate, you may choose to copy the token you just created, or you may choose to copy another creature token you control.")
    }
}
