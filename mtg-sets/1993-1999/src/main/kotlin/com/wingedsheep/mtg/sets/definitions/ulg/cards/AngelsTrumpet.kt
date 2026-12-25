package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AngelsTrumpet = card("Angel's Trumpet") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "All creatures have vigilance.\n" +
        "At the beginning of each player's end step, tap all untapped creatures that player controls that " +
        "didn't attack this turn. This artifact deals damage to the player equal to the number of " +
        "creatures tapped this way."

    staticAbility {
        ability = GrantKeyword(Keyword.VIGILANCE, GroupFilter.AllCreatures)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.Pipeline {
            val idle = gather(GameObjectFilter.Creature.controlledByActivePlayer().untapped().didntAttackThisTurn())
            run(Effects.TapCollection(idle))
            run(Effects.DealDamage(idle.count, EffectTarget.PlayerRef(Player.ActivePlayer)))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "121"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c7b248a-3c74-4592-b357-47989568298c.jpg?1783946225"
        ruling("2004-10-04", "Angel's Trumpet affects creatures with Defender and other creatures that can't attack for some reason.")
        ruling("2004-10-04", "It does not affect creatures which did not attack, but which are already tapped at the time the ability resolves.")
    }
}
