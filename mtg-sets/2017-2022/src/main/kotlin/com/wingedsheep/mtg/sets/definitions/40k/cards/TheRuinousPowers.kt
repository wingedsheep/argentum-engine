package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheRuinousPowers = card("The Ruinous Powers") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, choose an opponent at random. Exile the top card of that " +
        "player's library. Until end of turn, you may play that card and you may spend mana as though it " +
        "were mana of any color to cast it. When you cast a spell this way, its owner loses life equal to " +
        "its mana value."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.ChooseOpponent(random = true) then Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, Player.ChosenOpponent))
            exile(top, Player.ChosenOpponent)
            run(Effects.GrantMayPlayFromExile(
                from = top, withAnyManaColor = true,
                onPlayRider = Effects.LoseLife(
                    DynamicAmounts.triggeringManaValue(), EffectTarget.PlayerRef(Player.OwnerOfTriggeringEntity)
                )
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "139★"
        artist = "Lie Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b30dde6c-9bc6-45bf-97e4-9c08be79d506.jpg?1783920836"
        ruling("2022-10-07", "Use the mana value of the spell as it exists on the stack (or last existed on the stack, if it's been removed) to determine how much life is lost. If there is an {X} in that spell's cost, include the value chosen for X to determine its mana value.")
        ruling("2022-10-07", "You must follow all normal timing rules when casting a spell or playing a land using the permission granted by Ruinous Powers.")
    }
}
