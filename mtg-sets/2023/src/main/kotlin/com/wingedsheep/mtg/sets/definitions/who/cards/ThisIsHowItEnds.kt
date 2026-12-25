package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThisIsHowItEnds = card("This Is How It Ends") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Target creature's owner shuffles it into their library, then faces a villainous choice — They " +
        "lose 5 life, or they shuffle another creature they own into their library."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ShuffleIntoLibrary(t) then Effects.VillainousChoice(listOf(
            EffectChoice("Lose 5 life", Effects.LoseLife(5, EffectTarget.PlayerRef(Player.OwnerOf("target creature", t)))),
            EffectChoice("Shuffle another creature into your library", Effects.ForEachPlayer(
                Player.OwnerOf("target creature", t),
                Effects.Pipeline {
                    val other = chooseExactly(1, gather(GameObjectFilter.Creature.ownedByYou()), useTargetingUI = true)
                    ifNotEmpty(other) { run(Effects.ShuffleIntoLibrary(other.asTarget)) }
                }
            ))
        ), player = EffectTarget.PlayerRef(Player.OwnerOf("target creature", t)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "70"
        artist = "Eliz Roxs"
        flavorText = "\"There's a gravestone here for someone with the same name as me.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/5/250f6265-c0c8-4f51-bea8-408caf0a58d8.jpg?1783914657"
        ruling("2023-10-13", "If a spell or ability requires multiple players to face a villainous choice, the result is a little different from other effects in Magic. In that case, the first player in turn order makes their choice and the action for that choice is performed before the next player makes their choice. Then each of the remaining players repeat this process in turn order.")
        ruling("2023-10-13", "A player facing a villainous choice can always choose either option, even if one or both of the options are impossible. For example, if one of the options is to sacrifice a creature, a player who controls no creatures can still choose that option.")
        ruling("2023-10-13", "When a player faces a villainous choice, they first choose one of the two options, then all actions in the chosen option are performed.")
    }
}
