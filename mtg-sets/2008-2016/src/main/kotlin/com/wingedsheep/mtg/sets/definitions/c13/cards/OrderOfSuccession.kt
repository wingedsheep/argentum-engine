package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.references.SeatDirection
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OrderOfSuccession = card("Order of Succession") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Choose left or right. Starting with you and proceeding in the chosen direction, each player " +
        "chooses a creature controlled by the next player in that direction. Each player gains control of " +
        "the creature they chose."

    spell {
        effect = Effects.ChooseAction(
            SeatDirection.entries.map { side ->
                EffectChoice(
                    side.label,
                    Effects.Pipeline {
                        val chosen = collectFrom(Player.EachStartingWithYou, side) {
                            val creatures = gather(GameObjectFilter.Creature, player = Player.Neighbor(side))
                            chooseExactly(
                                1, creatures,
                                prompt = "Choose a creature controlled by the player to your ${side.label.lowercase()}",
                                useTargetingUI = true,
                            )
                        }
                        // Each chosen creature goes to its controller's neighbor on the other side.
                        val recipient = Player.Neighbor(side.opposite, from = Player.ControllerOfIterationEntity)
                        run(
                            Effects.ForEachInCollection(
                                chosen,
                                Effects.GiveControl(EffectTarget.IterationEntity, EffectTarget.PlayerRef(recipient)),
                            )
                        )
                    }
                )
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Magali Villeneuve"
        flavorText = "\"Long live . . . me.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/1/11f68867-a46c-447f-9061-2bc4dbdde206.jpg?1783939681"
        ruling("2013-10-17", "Order of Succession doesn’t target any players or creatures. You can choose and gain control of a creature with protection from blue, for example.")
        ruling("2013-10-17", "It doesn’t matter whether the next player is a teammate or an opponent.")
        ruling("2013-10-17", "If the next player in the chosen direction controls no creatures, you won’t gain control of anything.")
        ruling("2013-10-17", "All players will gain control of the creatures they chose simultaneously.")
    }
}
