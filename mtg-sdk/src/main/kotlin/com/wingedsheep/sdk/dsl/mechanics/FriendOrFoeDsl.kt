package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * The spell's controller labels everyone before either group acts. The labels belong to
 * this resolution only. Iterating the returned groups visits their members in turn order.
 */
fun PipelineBuilder.chooseFriendsAndFoes(): Pair<Player, Player> {
    val friends = collectFrom(Player.EachStartingWithYou) {
        runStoringCollection { key ->
            Effects.ChooseAction(
                choices = listOf(
                    EffectChoice("{player} is a friend", Effects.StorePlayerIn(key)),
                    EffectChoice("{player} is a foe", Effects.Nothing)
                ),
                player = EffectTarget.PlayerRef(Player.ControllerOfSource)
            )
        }
    }
    val foes = exclude(collectFrom(Player.Each) { storePlayer() }, friends)
    return friends.asPlayers to foes.asPlayers
}
