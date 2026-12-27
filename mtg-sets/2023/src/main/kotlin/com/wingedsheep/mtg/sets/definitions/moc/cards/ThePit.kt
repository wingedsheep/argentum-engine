package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val ThePit = card("The Pit") {
    colorIdentity = ""
    typeLine = "Plane — The Abyss"
    oracleText = "When you planeswalk to The Pit, each player creates their choice of a 3/3 white Angel creature token with flying or a 6/6 black Demon creature token with flying, trample, and \"At the beginning of your upkeep, sacrifice another creature. If you can't, this token deals 6 damage to you.\"\nWhenever chaos ensues, each player sacrifices a nonartifact creature of their choice."

    triggeredAbility {
        trigger = VariantTriggers.planeswalkTo()
        fun angel(count: DynamicAmount) = Effects.CreateToken(
            count, 3, 3, setOf(Color.WHITE), setOf("Angel"), setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/e/c/ecba3428-716d-4dab-b2ee-baf8d9bf5ec8.jpg?1783916655"
        )
        fun demon(count: DynamicAmount) = Effects.CreateToken(
            count, 6, 6, setOf(Color.BLACK), setOf("Demon"), setOf(Keyword.FLYING, Keyword.TRAMPLE),
            triggeredAbilities = listOf(TriggeredAbility.create(
                trigger = Triggers.you.beginningOf(Step.UPKEEP),
                effect = Effects.IfYouDo(
                    action = Effects.SacrificeOwn(GameObjectFilter.Creature, excludeSource = true),
                    then = Effects.Nothing,
                    otherwise = Effects.DealDamage(6, EffectTarget.Controller),
                    successCriterion = SuccessCriterion.PermanentsSacrificed
                )
            )),
            imageUri = "https://cards.scryfall.io/normal/front/5/9/598e58b8-d26f-4bbf-a002-a93cac642a17.jpg?1783916649"
        )
        // Every player chooses, in turn order, before any token is created; then all enter together.
        effect = Effects.Pipeline {
            val angels = collectFrom(Player.ActivePlayerFirst) {
                runStoringCollection { choseAngel ->
                    Effects.ChooseAction(listOf(
                        EffectChoice("Create a 3/3 Angel", Effects.StorePlayerIn(choseAngel)),
                        EffectChoice("Create a 6/6 Demon", Effects.Nothing)
                    ))
                }
            }
            val angelCount = DynamicAmounts.tallyIn(angels)
            forEachPlayer(Player.ActivePlayerFirst) {
                run(Effects.CreateTokensTogether(angel(angelCount), demon(1 - angelCount)))
            }
        }
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.Sacrifice(GameObjectFilter.Creature.nonartifact(), target = EffectTarget.PlayerRef(Player.Each))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "63"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd571dc7-b0b0-49a2-938a-d4336efe5e76.jpg?1783917264"
        ruling("2023-04-14", "To resolve the first ability, starting with you and proceeding in turn order, each player chooses which creature token they're creating. Then all creature tokens are created and enter the battlefield at the same time.")
    }
}
