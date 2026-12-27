package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DynamicHint
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChoiceOfDamnations = card("Choice of Damnations") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery — Arcane"
    oracleText = "Target opponent chooses a number. You may have that player lose that much life. If you don't, that player sacrifices all but that many permanents of their choice."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.ForEachPlayer(
            opponent.asPlayer,
            Effects.ChooseNumberThen(
                maxValue = 1_000_000_000,
                then = Effects.May(
                    decisionMaker = EffectTarget.PlayerRef(Player.ControllerOfSource),
                    prompt = "Have that player lose the chosen amount of life?",
                    dynamicHint = DynamicHint("They chose {n}.", DynamicAmounts.xValue()),
                    effect = Effects.LoseLife(DynamicAmounts.xValue(), EffectTarget.Controller),
                    otherwise = Effects.Pipeline {
                        val permanents = gather(GameObjectFilter.Permanent, player = Player.You)
                        val (_, rest) = chooseExactlySplit(
                            DynamicAmounts.xValue(),
                            from = permanents,
                            prompt = "Choose permanents to keep",
                            useTargetingUI = true
                        )
                        sacrifice(rest)
                    }
                )
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Greg Hildebrandt"
        flavorText = "\"Life is a series of choices between bad and worse.\"\n—Toshiro Umezawa"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05939f15-2d95-47df-b66f-131c3e7ea95f.jpg?1783944159"
        ruling("2005-06-01", "After the opponent chooses a number, Choice of Damnations’ controller may choose to make that opponent either lose that much life or make that opponent sacrifice permanents.")
        ruling("2005-06-01", "If the opponent must sacrifice all but a number of permanents, that opponent chooses that many permanents and then sacrifices the rest. If the number chosen is greater than the number of permanents the opponent controls, the player sacrifices nothing.")
    }
}
