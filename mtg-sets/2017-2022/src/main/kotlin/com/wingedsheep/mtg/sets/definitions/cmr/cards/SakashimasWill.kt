package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetOpponent

val SakashimasWill = card("Sakashima's Will") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Choose one. If you control a commander as you cast this spell, you may choose both instead.\n" +
        "• Target opponent chooses a creature they control. You gain control of it.\n" +
        "• Choose a creature you control. Each other creature you control becomes a copy of that creature " +
        "until end of turn."

    spell {
        effect = Effects.Modal(
            modes = listOf(
                Mode.withTarget(
                    effect = Effects.Pipeline {
                        val creatures = gather(GameObjectFilter.Creature, Player.TargetOpponent)
                        val chosen = chooseExactly(1, from = creatures, chooser = Chooser.TargetPlayer, useTargetingUI = true)
                        run(Effects.GainControl(chosen.asTarget(0)))
                    },
                    target = Targets.Opponent,
                ),
                Mode.noTarget(
                    Effects.Pipeline {
                        val creatures = gather(GameObjectFilter.Creature, Player.You)
                        val chosen = chooseExactly(1, from = creatures, useTargetingUI = true)
                        run(Effects.EachPermanentBecomesCopyOfTarget(
                            target = chosen.asTarget(0),
                            filter = GroupFilter.AllCreaturesYouControl,
                            duration = Duration.EndOfTurn,
                            excludeTarget = true,
                        ))
                    },
                ),
            ),
            dynamicChooseCount = DynamicAmounts.conditional(Conditions.YouControl(GameObjectFilter.Permanent.commander()), 2, 1),
            dynamicMinChooseCount = DynamicAmounts.fixed(1),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "91"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca9fd318-ffb2-40d0-b1e0-e951d7735f78.jpg?1783928852"
        ruling("2020-11-10", "Choosing a token won't cause other nontoken creatures you control to become tokens. If you choose a nontoken creature, other creature tokens you control won't stop being tokens.")
        ruling("2020-11-10", "Sakashima's Will copies the printed values of the chosen creature. It won't copy any counters on that creature or any effects that have changed its power, toughness, types, color, and so on. Notably, it won't copy effects that made the chosen creature become a creature if it isn't normally a creature. For example, if you choose a land that's become a creature, all your other creatures will become noncreature lands until end of turn.")
        ruling("2020-11-10", "Once you've chosen both modes for the spell, it doesn't matter whether you continue to control a commander. This is true even if you somehow no longer control a commander as you finish casting the spell.")
        ruling("2020-11-10", "If the chosen creature is copying something else, other creatures you control become copies of whatever the chosen creature is copying.")
        ruling("2020-11-10", "Once you've announced that you're casting a spell, players can't take any actions until you've finished doing so. Notably, opponents can't try to remove your commander to change how many modes you may choose.")
        ruling("2020-11-10", "The second mode doesn't target any creature. You choose the creature that will be copied as Sakashima's Will resolves. If you chose both modes, the creature you gained control of because of the first mode can be chosen for your other creatures to copy.")
        ruling("2020-11-10", "There's no extra bonus if you control more than one commander.")
        ruling("2020-11-10", "The commander you control doesn't have to be your commander.")
        ruling("2020-11-10", "Even though the card is named after a specific character, controlling any commander will satisfy its condition.")
    }
}
